package com.nexbank.customer.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record KycDecisionRequest(
        @NotNull
        Boolean approve,
        @Size(max = 300)
        String note) {

}
