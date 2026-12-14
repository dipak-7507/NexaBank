package com.nexbank.notification.dto;

import java.math.BigDecimal;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record TransferEventMessage(
        UUID transactionId,
        UUID userId,
        UUID fromAccountId,
        UUID toAccountId,
        BigDecimal amount,
        String status) {

}
