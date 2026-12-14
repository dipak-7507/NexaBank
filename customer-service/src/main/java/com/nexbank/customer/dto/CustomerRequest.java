package com.nexbank.customer.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CustomerRequest(
        @NotBlank
        @Size(max = 100)
        String fullName,
        @NotBlank
        @Pattern(regexp = "^[6-9][0-9]{9}$", message = "must be a valid 10 digit Indian mobile number")
        String phone,
        @NotNull
        @Past
        LocalDate dateOfBirth,
        @NotBlank
        @Size(max = 300)
        String address) {

}
