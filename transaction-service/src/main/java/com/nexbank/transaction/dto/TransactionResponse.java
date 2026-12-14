package com.nexbank.transaction.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record TransactionResponse(
        UUID id,
        UUID accountId,
        String type,
        BigDecimal amount,
        String status,
        String failureReason) {

}
