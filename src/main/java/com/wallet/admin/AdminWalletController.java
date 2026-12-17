package com.wallet.admin;

import com.wallet.account.dto.WalletStatusUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/v1/admin/wallets")
public class AdminWalletController {

    private final AdminWalletService adminWalletService;

    public AdminWalletController(
            AdminWalletService adminWalletService
    ) {
        this.adminWalletService = adminWalletService;
    }

    @PatchMapping("/{walletId}/status")
    public ResponseEntity<Void> updateWalletStatus(
            @PathVariable UUID walletId,
            @Valid @RequestBody WalletStatusUpdateRequest request
    ) {

        adminWalletService.updateWalletStatus(walletId, request);

        return ResponseEntity.noContent().build();
    }
}