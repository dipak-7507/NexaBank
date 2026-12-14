package com.nexbank.account.service;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nexbank.account.client.CustomerClient;
import com.nexbank.account.dto.AccountResponse;
import com.nexbank.account.dto.CustomerSummary;
import com.nexbank.account.dto.OpenAccountRequest;
import com.nexbank.account.dto.StatementEntry;
import com.nexbank.account.entity.Account;
import com.nexbank.account.repository.AccountRepository;
import com.nexbank.account.repository.AccountTransactionRepository;
import com.nexbank.account.exception.ApiException;

import com.nexbank.account.entity.AccountStatus;
import com.nexbank.account.entity.AccountTransaction;

@Service
public class AccountService {

    private static final int MAX_ACCOUNTS_PER_USER = 5;

    private final AccountRepository accountRepository;
    private final AccountTransactionRepository transactionRepository;
    private final CustomerClient customerClient;
    private final SecureRandom random = new SecureRandom();

    public AccountService(AccountRepository accountRepository,
            AccountTransactionRepository transactionRepository,
            CustomerClient customerClient) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.customerClient = customerClient;
    }

    @Transactional
    public AccountResponse open(UUID userId, OpenAccountRequest request) {
        // KYC must be approved before any account can be opened
        CustomerSummary customer = customerClient.me();
        if (!"APPROVED".equals(customer.kycStatus())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "KYC must be approved before opening an account");
        }
        if (accountRepository.findByUserIdOrderByCreatedAtAsc(userId).size() >= MAX_ACCOUNTS_PER_USER) {
            throw new ApiException(HttpStatus.CONFLICT, "Maximum number of accounts reached");
        }
        Account account = accountRepository.save(new Account(newAccountNumber(), userId, request.type()));
        return toResponse(account);
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> myAccounts(UUID userId) {
        return accountRepository.findByUserIdOrderByCreatedAtAsc(userId).stream()
                .map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public AccountResponse get(UUID userId, UUID accountId) {
        return toResponse(owned(userId, accountId));
    }

    @Transactional(readOnly = true)
    public List<StatementEntry> miniStatement(UUID userId, UUID accountId, int limit) {
        Account account = owned(userId, accountId);
        int size = Math.min(Math.max(limit, 1), 50);
        return transactionRepository
                .findByAccountIdOrderByOccurredAtDesc(account.getId(), PageRequest.of(0, size))
                .stream()
                .map(t -> new StatementEntry(t.getOccurredAt(), t.getDirection(), t.getAmount(),
                        t.getBalanceAfter(), t.getDescription()))
                .toList();
    }

    @Transactional
    public AccountResponse credit(UUID accountId, BigDecimal amount, String description) {
        Account account = activeAccount(accountId);
        account.credit(amount);
        transactionRepository.save(new AccountTransaction(
                account, "CREDIT", amount, account.getBalance(), description));

        return toResponse(account);
    }

    @Transactional
    public AccountResponse debit(UUID accountId, BigDecimal amount, String description) {
        Account account = activeAccount(accountId);
        if (account.getBalance().compareTo(amount) < 0) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "Insufficient Balance");
        }
        account.debit(amount);
        transactionRepository.save(new AccountTransaction(
                account, "DEBIT", amount, account.getBalance(), description));

        return toResponse(account);
    }

    private Account activeAccount(UUID accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Account not found"));

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new ApiException(HttpStatus.CONFLICT, "Account is not active");
        }
        return account;
    }

    // Ownership check: another user's account looks like "not found" (no information leak)
    private Account owned(UUID userId, UUID accountId) {
        return accountRepository.findByIdAndUserId(accountId, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Account not found"));
    }

    private String newAccountNumber() {
        String number;
        do {
            StringBuilder sb = new StringBuilder();
            sb.append(random.nextInt(9) + 1);
            for (int i = 0; i < 11; i++) {
                sb.append(random.nextInt(10));
            }
            number = sb.toString();
        } while (accountRepository.existsByAccountNumber(number));
        return number;
    }

    private AccountResponse toResponse(Account a) {
        return new AccountResponse(a.getId(), a.getAccountNumber(), a.getType().name(),
                a.getStatus().name(), a.getBalance());
    }
}
