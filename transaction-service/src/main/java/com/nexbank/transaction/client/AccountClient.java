package com.nexbank.transaction.client;

import java.util.UUID;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.nexbank.transaction.dto.AccountSummary;
import com.nexbank.transaction.dto.BalanceChangeRequest;

@FeignClient(name = "account-service")
public interface AccountClient {

    // Returns 404 if the account does not belong to the caller
    @GetMapping("/api/v1/accounts/{id}")
    AccountSummary get(@PathVariable("id") UUID id);

    @PostMapping("/internal/accounts/{id}/credit")
    AccountSummary credit(@PathVariable("id") UUID id, @RequestBody BalanceChangeRequest request);

    @PostMapping("/internal/accounts/{id}/debit")
    AccountSummary debit(@PathVariable("id") UUID id, @RequestBody BalanceChangeRequest request);
}
