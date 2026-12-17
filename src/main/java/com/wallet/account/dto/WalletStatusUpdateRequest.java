package com.wallet.account.dto;

import com.wallet.account.WalletStatus;
import jakarta.validation.constraints.NotNull;

public record WalletStatusUpdateRequest(

        @NotNull(message = "Wallet status is required")
        WalletStatus status

) {
}