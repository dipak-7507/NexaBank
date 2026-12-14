package com.nexbank.customer.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.nexbank.customer.dto.KycDecisionRequest;
import com.nexbank.customer.dto.KycResponse;
import com.nexbank.customer.service.CustomerService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/kyc")
public class KycController {

    private final CustomerService customerService;

    public KycController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<KycResponse> submit(Authentication auth,
            @RequestParam String documentType,
            @RequestPart("file") MultipartFile file) {
        KycResponse body = customerService.submitKyc(UUID.fromString(auth.getName()), documentType, file);
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public List<KycResponse> pending() {
        return customerService.pendingKyc();
    }

    @PatchMapping("/{id}/decision")
    @PreAuthorize("hasRole('ADMIN')")
    public KycResponse decide(@PathVariable UUID id, @Valid @RequestBody KycDecisionRequest request) {
        return customerService.decide(id, request);
    }
}
