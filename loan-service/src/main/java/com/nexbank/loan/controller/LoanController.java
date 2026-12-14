package com.nexbank.loan.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.nexbank.loan.dto.LoanDecisionRequest;
import com.nexbank.loan.dto.LoanRequest;
import com.nexbank.loan.dto.LoanResponse;
import com.nexbank.loan.dto.ScheduleEntry;
import com.nexbank.loan.service.LoanService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/loans")
public class LoanController {

    private final LoanService service;

    public LoanController(LoanService service) {
        this.service = service;
    }

    @GetMapping("/emi")
    public java.util.Map<String, BigDecimal> emi(@RequestParam BigDecimal amount, @RequestParam int months) {
        return java.util.Map.of("emi", service.emi(amount, months));
    }

    @PostMapping
    public ResponseEntity<LoanResponse> apply(Authentication auth, @Valid @RequestBody LoanRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.apply(UUID.fromString(auth.getName()), request));
    }

    @GetMapping
    public List<LoanResponse> mine(Authentication auth) {
        return service.mine(UUID.fromString(auth.getName()));
    }

    @GetMapping("/{id}/schedule")
    public List<ScheduleEntry> schedule(Authentication auth, @PathVariable UUID id) {
        return service.schedule(UUID.fromString(auth.getName()), id);
    }

    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public List<LoanResponse> pending() {
        return service.pending();
    }

    @PatchMapping("/{id}/decision")
    @PreAuthorize("hasRole('ADMIN')")
    public LoanResponse decide(@PathVariable UUID id, @Valid @RequestBody LoanDecisionRequest request) {
        return service.decide(id, request);
    }
}
