package com.wallet.account;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;
import java.util.Collection;
import java.util.List;
public interface WalletAccountRepository
        extends JpaRepository<WalletAccount, UUID> {

    Optional<WalletAccount> findByUser_Id(UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT w
            FROM WalletAccount w
            WHERE w.user.id = :userId
            """)
    Optional<WalletAccount> findByUserIdForUpdate(
            @Param("userId") UUID userId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT w
        FROM WalletAccount w
        WHERE w.user.id IN :userIds
        ORDER BY w.id ASC
        """)
    List<WalletAccount> findAllByUserIdsForUpdate(
            @Param("userIds") Collection<UUID> userIds
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT w
        FROM WalletAccount w
        WHERE w.id = :walletId
        """)
    Optional<WalletAccount> findByIdForUpdate(
            @Param("walletId") UUID walletId
    );
}