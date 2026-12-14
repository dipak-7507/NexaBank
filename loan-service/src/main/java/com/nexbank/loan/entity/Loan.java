package com.nexbank.loan.entity;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

@Entity
@Table(name = "loans")
public class Loan extends BaseEntity {

    @Column(nullable = false)
    private UUID userId;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private int months;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal annualInterestPercent;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal emi;

    @Column(nullable = false, length = 200)
    private String purpose;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private LoanStatus status = LoanStatus.PENDING;

    @Column(length = 300)
    private String reviewNote;

    protected Loan() {
    }

    public Loan(UUID userId, BigDecimal amount, int months, BigDecimal annualInterestPercent,
                BigDecimal emi, String purpose) {
        this.userId = userId;
        this.amount = amount;
        this.months = months;
        this.annualInterestPercent = annualInterestPercent;
        this.emi = emi;
        this.purpose = purpose;
    }

    public void decide(LoanStatus status, String note) {
        this.status = status;
        this.reviewNote = note;
    }

    public UUID getUserId() { return userId; }
    public BigDecimal getAmount() { return amount; }
    public int getMonths() { return months; }
    public BigDecimal getAnnualInterestPercent() { return annualInterestPercent; }
    public BigDecimal getEmi() { return emi; }
    public String getPurpose() { return purpose; }
    public LoanStatus getStatus() { return status; }
    public String getReviewNote() { return reviewNote; }
}