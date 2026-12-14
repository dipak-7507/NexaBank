package com.nexbank.loan.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record LoanResponse(
        UUID id,
        BigDecimal amount,
        int months,
        BigDecimal annualInterestPercent,
        BigDecimal emi,
        String purpose,
        String status,
        String reviewNote) {
}