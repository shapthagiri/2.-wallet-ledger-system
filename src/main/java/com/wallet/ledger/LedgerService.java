package com.wallet.ledger;

import com.wallet.account.WalletAccount;
import com.wallet.transaction.Transaction;
import com.wallet.transaction.TransactionStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
@Service
public class LedgerService {
    private final LedgerAccountRepository ledgerAccountRepository;
    private final LedgerJournalRepository ledgerJournalRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private static final String SYSTEM_CLEARING_ACCOUNT_CODE =
            "SYSTEM-CLEARING-INR";
    public LedgerService(
            LedgerAccountRepository ledgerAccountRepository,
            LedgerJournalRepository ledgerJournalRepository,
            LedgerEntryRepository ledgerEntryRepository) {

        this.ledgerAccountRepository = ledgerAccountRepository;
        this.ledgerJournalRepository = ledgerJournalRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
    }

    private LedgerAccount getSystemClearingAccount() {
        return ledgerAccountRepository
                .findByAccountCode(SYSTEM_CLEARING_ACCOUNT_CODE)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "System clearing account not found"));
    }

    private LedgerAccount getWalletLedgerAccount(WalletAccount wallet) {
        return ledgerAccountRepository
                .findByWallet_Id(wallet.getId())
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Ledger account not found for wallet: "
                                        + wallet.getId()));
    }

    private void createJournal(
            Transaction transaction,
            LedgerAccount debitAccount,
            LedgerAccount creditAccount,
            BigDecimal amount) {

        // 1. Only successful transactions can be journaled.
        if (transaction.getStatus() != TransactionStatus.SUCCESS) {
            throw new IllegalStateException(
                    "Only successful transactions can be journaled");
        }

        // 2. Validate the amount.
        if (amount == null
                || amount.signum() <= 0
                || transaction.getAmount() == null
                || amount.compareTo(transaction.getAmount()) != 0) {

            throw new IllegalArgumentException(
                    "Invalid ledger transaction amount");
        }

        // 3. Validate currency consistency.
        if (!debitAccount.getCurrency()
                .equals(creditAccount.getCurrency())) {

            throw new IllegalArgumentException(
                    "Ledger account currencies must match");
        }

        // 4. Prevent duplicate journals for the same transaction.
        if (ledgerJournalRepository
                .findByTransaction_Id(transaction.getId())
                .isPresent()) {

            throw new IllegalStateException(
                    "Journal already exists for this transaction");
        }

        // 5. Create and save the journal.
        LedgerJournal journal = new LedgerJournal(transaction);
        LedgerJournal savedJournal =
                ledgerJournalRepository.save(journal);

        // 6. Create debit and credit entries.
        LedgerEntry debitEntry = new LedgerEntry(
                savedJournal,
                debitAccount,
                LedgerEntrySide.DEBIT,
                amount
        );

        LedgerEntry creditEntry = new LedgerEntry(
                savedJournal,
                creditAccount,
                LedgerEntrySide.CREDIT,
                amount
        );

        // 7. Save both entries.
        ledgerEntryRepository.saveAll(
                List.of(debitEntry, creditEntry)
        );
    }

    @Transactional
    public void recordDeposit(
            Transaction transaction,
            WalletAccount wallet) {

        LedgerAccount clearingAccount =
                getSystemClearingAccount();

        LedgerAccount walletAccount =
                getWalletLedgerAccount(wallet);

        createJournal(
                transaction,
                clearingAccount,
                walletAccount,
                transaction.getAmount()
        );
    }

    @Transactional
    public void recordWithdrawal(
            Transaction transaction,
            WalletAccount wallet) {

        LedgerAccount clearingAccount =
                getSystemClearingAccount();

        LedgerAccount walletAccount =
                getWalletLedgerAccount(wallet);

        createJournal(
                transaction,
                walletAccount,
                clearingAccount,
                transaction.getAmount()
        );
    }

    @Transactional
    public void recordTransfer(
            Transaction senderTransaction,
            WalletAccount senderWallet,
            WalletAccount receiverWallet) {

        LedgerAccount senderLedgerAccount =
                getWalletLedgerAccount(senderWallet);

        LedgerAccount receiverLedgerAccount =
                getWalletLedgerAccount(receiverWallet);

        createJournal(
                senderTransaction,
                senderLedgerAccount,
                receiverLedgerAccount,
                senderTransaction.getAmount()
        );
    }
}
