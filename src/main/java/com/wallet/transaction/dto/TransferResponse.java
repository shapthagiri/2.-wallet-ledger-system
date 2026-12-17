package com.wallet.transaction.dto;

import com.wallet.transaction.TransactionStatus;
import com.wallet.transaction.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransferResponse(

        UUID transactionId,

        UUID transferReference,

        TransactionType type,

        String recipientEmail,

        BigDecimal amount,

        TransactionStatus status,

        String description,

        Instant createdAt,

        BigDecimal remainingBalance

) {}