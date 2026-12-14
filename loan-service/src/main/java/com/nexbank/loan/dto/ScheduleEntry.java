package com.nexbank.loan.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ScheduleEntry(
        int installment,
        LocalDate dueDate,
        BigDecimal emi,
        BigDecimal principal,
        BigDecimal interest,
        BigDecimal balance) {
}