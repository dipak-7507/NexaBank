package com.nexbank.account.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.nexbank.account.dto.AccountResponse;
import com.nexbank.account.dto.OpenAccountRequest;
import com.nexbank.account.dto.StatementEntry;
import com.nexbank.account.service.AccountService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<AccountResponse> open(Authentication auth,
            @Valid @RequestBody OpenAccountRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(accountService.open(UUID.fromString(auth.getName()), request));
    }

    @GetMapping
    public List<AccountResponse> mine(Authentication auth) {
        return accountService.myAccounts(UUID.fromString(auth.getName()));
    }

    @GetMapping("/{id}")
    public AccountResponse one(Authentication auth, @PathVariable UUID id) {
        return accountService.get(UUID.fromString(auth.getName()), id);
    }

    @GetMapping("/{id}/statement")
    public List<StatementEntry> statement(Authentication auth, @PathVariable UUID id,
            @RequestParam(defaultValue = "10") int limit) {
        return accountService.miniStatement(UUID.fromString(auth.getName()), id, limit);
    }
}
