package com.nexbank.transaction.entity;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "transactions", uniqueConstraints = @UniqueConstraint(columnNames = {"userId", "idempotencyKey"}))
public class Transaction extends BaseEntity {

    @Column(nullable = false)
    private UUID userId;

    @Column(nullable = false)
    private UUID accountId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TransactionType type;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TransactionStatus status = TransactionStatus.PENDING;

    @Column(length = 200)
    private String description;

    @Column(length = 200)
    private String failureReason;

    @Column(length = 100)
    private String idempotencyKey; 

    @Column
    private UUID targetAccountId;

    protected Transaction() {
    }

    public Transaction(UUID userId, UUID accountId, TransactionType type,
            BigDecimal amount, String description, String idempotencyKey) {
        this.userId = userId;
        this.accountId = accountId;
        this.type = type;
        this.amount = amount;
        this.description = description;
        this.idempotencyKey = idempotencyKey;
    }

    public void complete() {
        this.status = TransactionStatus.COMPLETED;
    }

    public void fail(String reason) {
        this.status = TransactionStatus.FAILED;
        this.failureReason = reason;
    }

     public void setTargetAccountId(UUID targetAccountId) {
         this.targetAccountId = targetAccountId; 
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getAccountId() {
        return accountId;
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

    public String getFailureReason() {
        return failureReason;
    }

    public String getIdempotencyKey() { 
        return idempotencyKey; 
    }

    public UUID getTargetAccountId(){
        return targetAccountId;
    }
}
