package com.nexbank.transaction.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransferEvent(
        UUID transactionId,
        UUID userId,
        UUID fromAccountId,
        UUID toAccountId,
        BigDecimal amount,
        String status,
        Instant occurredAt) {
}