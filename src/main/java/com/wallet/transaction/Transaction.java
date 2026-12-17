
package com.wallet.transaction;

import com.wallet.account.WalletAccount;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "wallet_id", nullable = false)
    private WalletAccount wallet;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private TransactionType type;

    @Column(name = "amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private TransactionStatus status;

    @Column(name = "description", length = 255)
    private String description;

    @Column(name = "transfer_reference")
    private UUID transferReference;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    // Automatically set the creation timestamp before inserting.
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }

        if (status == null) {
            status = TransactionStatus.PENDING;
        }
    }

    // Getters

    public UUID getId() {
        return id;
    }

    public WalletAccount getWallet() {
        return wallet;
    }

    public TransactionType getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public String getDescription() {
        return description;
    }

    public UUID getTransferReference() {
        return transferReference;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    // Setters

    public void setWallet(WalletAccount wallet) {
        this.wallet = wallet;
    }

    public void setType(TransactionType type) {
        this.type = type;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void setStatus(TransactionStatus status) {
        this.status = status;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setTransferReference(UUID transferReference) {
        this.transferReference = transferReference;
    }
}
