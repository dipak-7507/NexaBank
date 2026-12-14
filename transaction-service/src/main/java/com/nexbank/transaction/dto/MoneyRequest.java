package com.nexbank.transaction.dto;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MoneyRequest(
        @NotNull
        UUID accountId,
        @NotNull
        @DecimalMin(value = "0.01")
        @Digits(integer = 15, fraction = 15)
        BigDecimal amount,
        @Size(max = 200)
        String description) {

}
