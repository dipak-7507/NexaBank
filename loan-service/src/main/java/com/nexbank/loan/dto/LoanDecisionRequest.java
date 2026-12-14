package com.nexbank.loan.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LoanDecisionRequest(@NotNull Boolean approve, @Size(max = 300) String note) {
}