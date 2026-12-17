package com.wallet.ledger;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface LedgerAccountRepository
        extends JpaRepository<LedgerAccount, UUID> {

    Optional<LedgerAccount> findByWallet_Id(UUID walletId);

    Optional<LedgerAccount> findByAccountCode(String accountCode);
}