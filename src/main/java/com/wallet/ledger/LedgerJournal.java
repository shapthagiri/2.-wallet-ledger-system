package com.wallet.ledger;

import com.wallet.transaction.Transaction;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "ledger_journals")
public class LedgerJournal {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "transaction_id",
            unique = true
    )
    private Transaction transaction;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected LedgerJournal() {
    }

    public LedgerJournal(Transaction transaction) {
        this.id = UUID.randomUUID();
        this.transaction = transaction;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public Transaction getTransaction() {
        return transaction;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}