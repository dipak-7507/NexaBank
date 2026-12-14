package com.nexbank.account.controller;

import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.nexbank.account.dto.AccountResponse;
import com.nexbank.account.dto.BalanceChangeRequest;
import com.nexbank.account.service.AccountService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/internal/accounts")
public class InternalAccountController{

    private final AccountService accountService;

    public InternalAccountController(AccountService accountService){
       
        this.accountService = accountService;
    }
    
    @PostMapping("/{id}/credit")
    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    public AccountResponse credit(@PathVariable UUID id, @Valid @RequestBody BalanceChangeRequest request){
       return accountService.credit(id, request.amount(),request.description());

    }
    @PostMapping("/{id}/debit")
    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    public AccountResponse debit(@PathVariable UUID id,@Valid @RequestBody BalanceChangeRequest request){
      return accountService.debit(id,request.amount(),request.description());  
    }
}