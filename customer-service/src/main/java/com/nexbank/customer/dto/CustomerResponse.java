package com.nexbank.customer.dto;

import java.time.LocalDate;
import java.util.UUID;

public record CustomerResponse(
        UUID id,
        UUID userId,
        String fullName,
        String phone,
        LocalDate dateOfBirth,
        String address,
        String kycStatus) {

}
