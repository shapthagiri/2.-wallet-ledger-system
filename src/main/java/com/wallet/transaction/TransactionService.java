package com.wallet.transaction;

import com.wallet.user.UserRepository;
import com.wallet.account.WalletAccount;
import com.wallet.account.WalletAccountRepository;
import com.wallet.account.WalletNotFoundException;
import com.wallet.account.WalletStatus;
import com.wallet.transaction.dto.DepositRequest;
import com.wallet.transaction.dto.DepositResponse;
import com.wallet.transaction.dto.WithdrawRequest;
import com.wallet.transaction.dto.WithdrawalResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.wallet.transaction.dto.TransferRequest;
import com.wallet.transaction.dto.TransferResponse;
import com.wallet.transaction.dto.TransactionHistoryItem;
import com.wallet.transaction.dto.TransactionHistoryResponse;
import com.wallet.user.User;
import java.util.Locale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import java.util.UUID;
import java.util.List;
import com.wallet.account.WalletAccount;
import com.wallet.user.User;
import com.wallet.ledger.LedgerService;
import com.wallet.idempotency.IdempotencyService;
import com.wallet.idempotency.RequestHashService;
import tools.jackson.databind.ObjectMapper;
import com.wallet.idempotency.IdempotencyOperation;
@Service
public class TransactionService {

    private final WalletAccountRepository walletAccountRepository;
    private final TransactionRepository transactionRepository;
    private final IdempotencyService idempotencyService;
    private final RequestHashService requestHashService;
    private final tools.jackson.databind.ObjectMapper objectMapper;
    private final UserRepository userRepository;
    private final LedgerService ledgerService;

    public TransactionService(
            WalletAccountRepository walletAccountRepository,
            TransactionRepository transactionRepository,
            IdempotencyService idempotencyService,
            RequestHashService requestHashService,
            tools.jackson.databind.ObjectMapper objectMapper,
            UserRepository userRepository,
            LedgerService ledgerService
    ) {
        this.walletAccountRepository = walletAccountRepository;
        this.transactionRepository = transactionRepository;
        this.idempotencyService = idempotencyService;
        this.requestHashService = requestHashService;
        this.objectMapper = objectMapper;
        this.userRepository = userRepository;
        this.ledgerService = ledgerService;
    }

    @Transactional
    public DepositResponse deposit(
            UUID userId,
            String idempotencyKey,
            DepositRequest request
    ) {
        validateIdempotencyKey(idempotencyKey);

        String requestHash = requestHashService.generateHash(
                request,
                objectMapper
        );

        return idempotencyService.execute(
                userId,
                IdempotencyOperation.DEPOSIT,
                idempotencyKey,
                requestHash,
                200,
                DepositResponse.class,
                () -> performDeposit(userId, request)
        );
    }

    private DepositResponse performDeposit(
            UUID userId,
            DepositRequest request
    ) {
        WalletAccount wallet = walletAccountRepository
                .findByUserIdForUpdate(userId)
                .orElseThrow(() ->
                        new WalletNotFoundException("Wallet not found")
                );

        if (wallet.getStatus() != WalletStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot deposit into an inactive wallet"
            );
        }

        wallet.credit(request.amount());

        Transaction transaction = new Transaction();

        transaction.setWallet(wallet);
        transaction.setType(TransactionType.DEPOSIT);
        transaction.setAmount(request.amount());
        transaction.setStatus(TransactionStatus.SUCCESS);
        transaction.setDescription(request.description());

        Transaction savedTransaction =
                transactionRepository.save(transaction);
        ledgerService.recordDeposit(savedTransaction, wallet);
        return new DepositResponse(
                savedTransaction.getId(),
                savedTransaction.getType(),
                savedTransaction.getAmount(),
                savedTransaction.getStatus(),
                savedTransaction.getDescription(),
                savedTransaction.getCreatedAt(),
                wallet.getBalance()
        );
    }

    public TransactionHistoryResponse getMyTransactions(
            UUID userId,
            int page,
            int size
    ) {

        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page number cannot be negative"
            );
        }

        if (size < 1 || size > 50) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page size must be between 1 and 50"
            );
        }

        Pageable pageable = PageRequest.of(page, size);

        Page<Transaction> transactions =
                transactionRepository
                        .findByWallet_User_IdOrderByCreatedAtDesc(
                                userId,
                                pageable
                        );

        List<TransactionHistoryItem> content =
                transactions.getContent()
                        .stream()
                        .map(transaction -> new TransactionHistoryItem(
                                transaction.getId(),
                                transaction.getType(),
                                transaction.getAmount(),
                                transaction.getStatus(),
                                transaction.getDescription(),
                                transaction.getCreatedAt()
                        ))
                        .toList();

        return new TransactionHistoryResponse(
                content,
                transactions.getNumber(),
                transactions.getSize(),
                transactions.getTotalElements(),
                transactions.getTotalPages(),
                transactions.isLast()
        );
    }

    @Transactional
    public WithdrawalResponse withdraw(
            UUID userId,
            String idempotencyKey,
            WithdrawRequest request
    ) {
        validateIdempotencyKey(idempotencyKey);

        String requestHash = requestHashService.generateHash(
                request,
                objectMapper
        );

        return idempotencyService.execute(
                userId,
                IdempotencyOperation.WITHDRAWAL,
                idempotencyKey,
                requestHash,
                200,
                WithdrawalResponse.class,
                () -> performWithdrawal(userId, request)
        );
    }

    private WithdrawalResponse performWithdrawal(
            UUID userId,
            WithdrawRequest request
    ) {
        WalletAccount wallet = walletAccountRepository
                .findByUserIdForUpdate(userId)
                .orElseThrow(() ->
                        new WalletNotFoundException("Wallet not found")
                );

        if (wallet.getStatus() != WalletStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot withdraw from an inactive wallet"
            );
        }

        if (wallet.getBalance().compareTo(request.amount()) < 0) {
            throw new InsufficientBalanceException(
                    "Insufficient wallet balance"
            );
        }

        wallet.debit(request.amount());

        Transaction transaction = new Transaction();

        transaction.setWallet(wallet);
        transaction.setType(TransactionType.WITHDRAWAL);
        transaction.setAmount(request.amount());
        transaction.setStatus(TransactionStatus.SUCCESS);
        transaction.setDescription(request.description());

        Transaction savedTransaction =
                transactionRepository.save(transaction);

        ledgerService.recordWithdrawal(savedTransaction, wallet);

        return new WithdrawalResponse(
                savedTransaction.getId(),
                savedTransaction.getType(),
                savedTransaction.getAmount(),
                savedTransaction.getStatus(),
                savedTransaction.getDescription(),
                savedTransaction.getCreatedAt(),
                wallet.getBalance()
        );
    }

    private void validateIdempotencyKey(String key) {
        if (key == null || key.isBlank() || key.length() > 255) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Idempotency-Key must contain between 1 and 255 characters"
            );
        }
    }

    @Transactional
    public TransferResponse transfer(
            UUID userId,
            String idempotencyKey,
            TransferRequest request
    ) {
        validateIdempotencyKey(idempotencyKey);

        String requestHash = requestHashService.generateHash(
                request,
                objectMapper
        );

        return idempotencyService.execute(
                userId,
                IdempotencyOperation.TRANSFER,
                idempotencyKey,
                requestHash,
                200,
                TransferResponse.class,
                () -> performTransfer(userId, request)
        );
    }

    private User findRecipient(UUID senderId, String recipientEmail) {

        String normalizedEmail = recipientEmail
                .trim()
                .toLowerCase(Locale.ROOT);

        User recipient = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Recipient not found"
                ));

        if (recipient.getId().equals(senderId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "You cannot transfer money to yourself"
            );
        }

        return recipient;
    }

    private TransferResponse performTransfer(
            UUID senderId,
            TransferRequest request
    ) {
        // 1. Find and validate the recipient
        User recipient = findRecipient(
                senderId,
                request.recipientEmail()
        );

        // 2. Lock both wallets in a consistent order
        List<WalletAccount> wallets =
                walletAccountRepository.findAllByUserIdsForUpdate(
                        List.of(senderId, recipient.getId())
                );

        // 3. Ensure both wallets exist
        if (wallets.size() != 2) {
            throw new WalletNotFoundException(
                    "Sender or recipient wallet not found"
            );
        }

        // 4. Identify the sender's wallet
        WalletAccount senderWallet = wallets.stream()
                .filter(wallet ->
                        wallet.getUser().getId().equals(senderId))
                .findFirst()
                .orElseThrow(() ->
                        new WalletNotFoundException(
                                "Sender wallet not found"
                        ));

        // 5. Identify the recipient's wallet
        WalletAccount receiverWallet = wallets.stream()
                .filter(wallet ->
                        wallet.getUser().getId().equals(recipient.getId()))
                .findFirst()
                .orElseThrow(() ->
                        new WalletNotFoundException(
                                "Recipient wallet not found"
                        ));

        // 6. Validate sender wallet status
        if (senderWallet.getStatus() != WalletStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Sender wallet is inactive"
            );
        }

        // 7. Validate recipient wallet status
        if (receiverWallet.getStatus() != WalletStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Recipient wallet is inactive"
            );
        }

        // 8. Validate currency compatibility
        if (!senderWallet.getCurrency().equals(
                receiverWallet.getCurrency())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Wallet currencies do not match"
            );
        }

        // 9. Check sender's balance
        if (senderWallet.getBalance().compareTo(request.amount()) < 0) {
            throw new InsufficientBalanceException(
                    "Insufficient wallet balance"
            );
        }

        // 10. Debit sender and credit recipient
        senderWallet.debit(request.amount());
        receiverWallet.credit(request.amount());

        // 11. Generate a common transfer reference
        UUID transferReference = UUID.randomUUID();

        // 12. Create sender-side transaction
        Transaction senderTransaction = new Transaction();

        senderTransaction.setWallet(senderWallet);
        senderTransaction.setType(TransactionType.TRANSFER_OUT);
        senderTransaction.setAmount(request.amount());
        senderTransaction.setStatus(TransactionStatus.SUCCESS);
        senderTransaction.setDescription(request.description());
        senderTransaction.setTransferReference(transferReference);

        // 13. Create recipient-side transaction
        Transaction receiverTransaction = new Transaction();

        receiverTransaction.setWallet(receiverWallet);
        receiverTransaction.setType(TransactionType.TRANSFER_IN);
        receiverTransaction.setAmount(request.amount());
        receiverTransaction.setStatus(TransactionStatus.SUCCESS);
        receiverTransaction.setDescription(request.description());
        receiverTransaction.setTransferReference(transferReference);

        // 14. Save both transaction records
        Transaction savedSenderTransaction =
                transactionRepository.save(senderTransaction);

        Transaction savedReceiverTransaction =
                transactionRepository.save(receiverTransaction);

// Create one journal for the entire transfer.
        ledgerService.recordTransfer(
                savedSenderTransaction,
                senderWallet,
                receiverWallet
        );

        // 15. Return the sender's transfer response
        return new TransferResponse(
                savedSenderTransaction.getId(),
                transferReference,
                TransactionType.TRANSFER_OUT,
                recipient.getEmail(),
                request.amount(),
                TransactionStatus.SUCCESS,
                request.description(),
                savedSenderTransaction.getCreatedAt(),
                senderWallet.getBalance()
        );
    }
}