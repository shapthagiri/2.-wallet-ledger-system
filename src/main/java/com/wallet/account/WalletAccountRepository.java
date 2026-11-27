
package com.wallet.account;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface WalletAccountRepository
        extends JpaRepository<WalletAccount, UUID> {

    Optional<WalletAccount> findByUser_Id(UUID userId);
}
