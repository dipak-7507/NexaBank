package com.nexbank.transaction.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.nexbank.transaction.dto.MoneyRequest;
import com.nexbank.transaction.dto.TransactionResponse;
import com.nexbank.transaction.dto.TransferRequest;
import com.nexbank.transaction.service.TransactionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private final TransactionService service;

    public TransactionController(TransactionService service) {
        this.service = service;
    }

    @PostMapping("/deposit")
    public ResponseEntity<TransactionResponse> deposit(Authentication auth,
            @RequestHeader(value = "Idempotency-Key", required = false) String key,
            @Valid @RequestBody MoneyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.deposit(UUID.fromString(auth.getName()), request, key));
    }

    @PostMapping("/withdraw")
    public ResponseEntity<TransactionResponse> withdraw(Authentication auth,
            @RequestHeader(value = "Idempotency-Key", required = false) String key,
            @Valid @RequestBody MoneyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.withdraw(UUID.fromString(auth.getName()), request, key));
    }

    @PostMapping("/transfer")
    public ResponseEntity<TransactionResponse> transfer(Authentication auth,
            @RequestHeader(value = "Idempotency-Key", required = false) String key,
            @Valid @RequestBody TransferRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.transfer(UUID.fromString(auth.getName()), request, key));
    }

    @GetMapping
    public List<TransactionResponse> history(Authentication auth,
            @RequestParam(defaultValue = "10") int limit) {
        return service.history(UUID.fromString(auth.getName()), limit);
    }
}
