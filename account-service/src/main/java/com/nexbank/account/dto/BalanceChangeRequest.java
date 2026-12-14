package com.nexbank.account.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BalanceChangeRequest(
    @NotNull @DecimalMin(value = "0.01", message = "amount must be at least 0.01")
    @Digits (integer = 15 , fraction = 2) BigDecimal amount,
    @Size(max = 200) String description) {
    
}
