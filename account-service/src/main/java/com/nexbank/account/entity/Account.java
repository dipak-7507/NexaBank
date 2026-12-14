package com.nexbank.account.entity;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "accounts")
public class Account extends BaseEntity {

    @Column(nullable = false, unique = true, length = 12)
    private String accountNumber;

    // Owner: user id from auth-service (JWT subject)
    @Column(nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private AccountType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private AccountStatus status = AccountStatus.ACTIVE;

    // Money is always BigDecimal with 2 decimals, never float/double
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO.setScale(2);

    // Optimistic locking: a concurrent update on the same row fails instead of overwriting
    @Version
    private long version;

    protected Account() {
    }

    public Account(String accountNumber, UUID userId, AccountType type) {
        this.accountNumber = accountNumber;
        this.userId = userId;
        this.type = type;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public UUID getUserId() {
        return userId;
    }

    public AccountType getType() {
        return type;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public long getVersion() {
        return version;
    }

    public void credit(BigDecimal amount){
        this.balance = this.balance.add(amount);
    }
    public void debit(BigDecimal amount){
        if(this.balance.compareTo(amount)< 0) {
            throw new IllegalStateException("Insufficient balance");
        }
        this.balance = this.balance.subtract(amount);
    }
}
