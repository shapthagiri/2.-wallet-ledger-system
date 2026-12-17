
package com.wallet.transaction.dto;

import com.wallet.transaction.TransactionStatus;
import com.wallet.transaction.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record DepositResponse(

        UUID transactionId,

        TransactionType type,

        BigDecimal amount,

        TransactionStatus status,

        String description,

        Instant createdAt,

        BigDecimal walletBalance

) {
}
