
package com.wallet.account;

import com.wallet.account.dto.WalletResponse;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AccountService {

    private final WalletAccountRepository walletAccountRepository;

    public AccountService(WalletAccountRepository walletAccountRepository) {
        this.walletAccountRepository = walletAccountRepository;
    }

    public WalletResponse getMyWallet(UUID userId) {

        WalletAccount wallet = walletAccountRepository
                .findByUser_Id(userId)
                .orElseThrow(() ->
                        new WalletNotFoundException("Wallet not found")
                );

        return new WalletResponse(
                wallet.getId(),
                wallet.getBalance(),
                wallet.getCurrency(),
                wallet.getStatus().name(),
                wallet.getCreatedAt()
        );
    }


}
