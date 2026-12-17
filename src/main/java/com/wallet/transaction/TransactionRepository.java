
package com.wallet.transaction;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository
        extends JpaRepository<Transaction, UUID> {

    // Retrieve a wallet's transaction history, newest first.
    Page<Transaction> findByWallet_IdOrderByCreatedAtDesc(
            UUID walletId,
            Pageable pageable
    );

    // Retrieve a transaction only if it belongs to the given wallet.
    Optional<Transaction> findByIdAndWallet_Id(
            UUID transactionId,
            UUID walletId
    );

    Page<Transaction> findByWallet_User_IdOrderByCreatedAtDesc(
            UUID userId,
            Pageable pageable
    );
}
