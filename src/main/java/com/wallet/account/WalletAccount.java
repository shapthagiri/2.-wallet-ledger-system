package com.wallet.account;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.Column;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import com.wallet.user.User;
import java.util.UUID;
import java.math.BigDecimal;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.time.Instant;
import java.util.Objects;

@Entity  //tells JPA that this Java class represents a database entity that can be stored and retrieved.
@Table(name = "wallet_accounts") // explicitly maps this class to the wallet_accounts table created by our Flyway migration.
public class WalletAccount {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            unique = true
    )
    private User user;

    @Column(name = "balance", nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private WalletStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;


    //JPA requires a no-argument constructor to create entity objects when retrieving records from the database.
    //
    //We make it protected so application code doesn't casually create incomplete wallet objects.
    protected WalletAccount() {

    }

    public WalletAccount(User user){
        this.id = UUID.randomUUID();
        this.user = Objects.requireNonNull(user, "User must not be null");
        this.balance = new BigDecimal("0.00");
        this.currency = "INR";
        this.status = WalletStatus.ACTIVE;

        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }
    public UUID getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public String getCurrency() {
        return currency;
    }

    public WalletStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void credit(BigDecimal amount) {

        Objects.requireNonNull(amount, "Amount must not be null");

        if (amount.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Credit amount must be greater than zero"
            );
        }

        if (status != WalletStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Cannot credit an inactive wallet"
            );
        }

        this.balance = this.balance.add(amount);
        this.updatedAt = Instant.now();
    }

    public void debit(BigDecimal amount) {

        Objects.requireNonNull(amount, "Amount must not be null");

        if (amount.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Debit amount must be greater than zero"
            );
        }

        if (status != WalletStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Cannot debit an inactive wallet"
            );
        }

        if (this.balance.compareTo(amount) < 0) {
            throw new IllegalStateException(
                    "Insufficient wallet balance"
            );
        }

        this.balance = this.balance.subtract(amount);
        this.updatedAt = Instant.now();
    }

    public void changeStatus(WalletStatus newStatus) {
        Objects.requireNonNull(newStatus, "Wallet status must not be null");

        if (this.status == WalletStatus.CLOSED
                && newStatus != WalletStatus.CLOSED) {

            throw new WalletStateConflictException(
                    "A closed wallet cannot be reactivated"
            );
        }

        this.status = newStatus;
        this.updatedAt = Instant.now();
    }
}
