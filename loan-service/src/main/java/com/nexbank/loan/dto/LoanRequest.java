package com.nexbank.loan.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LoanRequest(
        @NotNull BigDecimal amount,
        @NotNull Integer months,
        @NotBlank @Size(max = 200) String purpose) {
}