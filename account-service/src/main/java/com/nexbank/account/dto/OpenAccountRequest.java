package com.nexbank.account.dto;

import com.nexbank.account.entity.AccountType;

import jakarta.validation.constraints.NotNull;

public record OpenAccountRequest(@NotNull
        AccountType type) {

}
