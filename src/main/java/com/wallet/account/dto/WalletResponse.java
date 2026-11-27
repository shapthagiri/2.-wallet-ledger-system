
package com.wallet.account.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record WalletResponse(
        UUID walletId,
        BigDecimal balance,
        String currency,
        String status,
        Instant createdAt
) {}
