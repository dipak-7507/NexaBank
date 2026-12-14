package com.nexbank.customer.controller;

import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.nexbank.customer.dto.CustomerRequest;
import com.nexbank.customer.dto.CustomerResponse;
import com.nexbank.customer.service.CustomerService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping("/me")
    public CustomerResponse save(Authentication auth, @Valid @RequestBody CustomerRequest request) {
        return customerService.saveProfile(UUID.fromString(auth.getName()), request);
    }

    @GetMapping("/me")
    public CustomerResponse me(Authentication auth) {
        return customerService.getProfile(UUID.fromString(auth.getName()));
    }
}
