package com.nexbank.customer.dto;

import java.util.UUID;

public record KycResponse(
        UUID id,
        UUID customerId,
        String customerName,
        String documentType,
        String status,
        String reviewNote) {

}
