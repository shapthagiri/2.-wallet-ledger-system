package com.wallet.transaction;

import com.wallet.transaction.dto.DepositRequest;
import com.wallet.transaction.dto.DepositResponse;
import com.wallet.transaction.dto.TransactionHistoryResponse;
import org.springframework.web.bind.annotation.RequestParam;
import jakarta.validation.Valid;
import com.wallet.transaction.dto.WithdrawRequest;
import com.wallet.transaction.dto.WithdrawalResponse;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestHeader;
import com.wallet.transaction.dto.TransferRequest;
import com.wallet.transaction.dto.TransferResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(
            TransactionService transactionService
    ) {
        this.transactionService = transactionService;
    }

    @PostMapping("/deposit")
    public DepositResponse deposit(
            Authentication authentication,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody DepositRequest request) {

        UUID userId = UUID.fromString(authentication.getName());

        return transactionService.deposit(
                userId,
                idempotencyKey,
                request
        );
    }

    @GetMapping
    public TransactionHistoryResponse getMyTransactions(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        UUID userId = UUID.fromString(authentication.getName());

        return transactionService.getMyTransactions(
                userId,
                page,
                size
        );
    }

    @PostMapping("/withdraw")
    public WithdrawalResponse withdraw(
            Authentication authentication,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody WithdrawRequest request) {

        UUID userId = UUID.fromString(authentication.getName());

        return transactionService.withdraw(
                userId,
                idempotencyKey,
                request
        );
    }

    @PostMapping("/transfer")
    public TransferResponse transfer(
            Authentication authentication,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody TransferRequest request
    ) {
        UUID userId = UUID.fromString(authentication.getName());

        return transactionService.transfer(
                userId,
                idempotencyKey,
                request
        );
    }
}