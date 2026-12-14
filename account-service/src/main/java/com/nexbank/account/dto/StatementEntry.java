package com.nexbank.account.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record StatementEntry(
        Instant occurredAt,
        String direction,
        BigDecimal amount,
        BigDecimal balanceAfter,
        String description) {

}
