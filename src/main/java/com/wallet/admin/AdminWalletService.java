package com.wallet.admin;

import com.wallet.account.WalletAccount;
import com.wallet.account.WalletAccountRepository;
import com.wallet.account.dto.WalletStatusUpdateRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminWalletService {

    private final WalletAccountRepository walletAccountRepository;

    public AdminWalletService(
            WalletAccountRepository walletAccountRepository
    ) {
        this.walletAccountRepository = walletAccountRepository;
    }

    @Transactional
    public void updateWalletStatus(
            java.util.UUID walletId,
            WalletStatusUpdateRequest request
    ) {

        WalletAccount wallet = walletAccountRepository.findByIdForUpdate(walletId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Wallet not found"
                        )
                );

        wallet.changeStatus(request.status());

        walletAccountRepository.save(wallet);
    }
}