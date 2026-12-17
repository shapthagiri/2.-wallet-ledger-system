package com.wallet.ledger;

import com.wallet.account.WalletAccount;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "ledger_accounts")
public class LedgerAccount {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "account_code", nullable = false, unique = true, length = 50)
    private String accountCode;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", nullable = false, length = 20)
    private LedgerAccountType accountType;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "wallet_id", unique = true)
    private WalletAccount wallet;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected LedgerAccount() {
    }

    public LedgerAccount(
            String accountCode,
            String name,
            LedgerAccountType accountType,
            String currency,
            WalletAccount wallet
    ) {
        this.id = UUID.randomUUID();
        this.accountCode = accountCode;
        this.name = name;
        this.accountType = accountType;
        this.currency = currency;
        this.wallet = wallet;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getAccountCode() {
        return accountCode;
    }

    public String getName() {
        return name;
    }

    public LedgerAccountType getAccountType() {
        return accountType;
    }

    public String getCurrency() {
        return currency;
    }

    public WalletAccount getWallet() {
        return wallet;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}