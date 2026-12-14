package com.nexbank.transaction.service;

import java.util.List;
import java.util.UUID;
import java.time.Instant;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.nexbank.transaction.client.AccountClient;
import com.nexbank.transaction.dto.BalanceChangeRequest;
import com.nexbank.transaction.dto.MoneyRequest;
import com.nexbank.transaction.dto.TransactionResponse;
import com.nexbank.transaction.dto.TransferRequest;
import com.nexbank.transaction.entity.Transaction;
import com.nexbank.transaction.entity.TransactionType;
import com.nexbank.transaction.exception.ApiException;
import com.nexbank.transaction.repository.TransactionRepository;
import com.nexbank.transaction.event.TransferEvent;
import com.nexbank.transaction.event.TransferEventPublisher;

import feign.FeignException;

@Service
public class TransactionService {

    private final TransactionRepository repository;
    private final AccountClient accountClient;
    private final TransferEventPublisher publisher;

    public TransactionService(TransactionRepository repository, AccountClient accountClient,
            TransferEventPublisher publisher) {
        this.repository = repository;
        this.accountClient = accountClient;
        this.publisher = publisher;

    }

    public TransactionResponse deposit(UUID userId, MoneyRequest request, String key) {
        return execute(userId, request, TransactionType.DEPOSIT, key);
    }

    public TransactionResponse withdraw(UUID userId, MoneyRequest request, String key) {
        return execute(userId, request, TransactionType.WITHDRAW, key);
    }

    private TransactionResponse execute(UUID userId, MoneyRequest request,
            TransactionType type, String key) {
        if (key == null || key.isBlank() || key.length() > 100) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Idempotency-Key header is required");
        }
        // Same key seen before: return the old result, do NOT repeat the money movement
        var existing = repository.findByUserIdAndIdempotencyKey(userId, key);
        if (existing.isPresent()) {
            return toResponse(existing.get());
        }

        try {
            accountClient.get(request.accountId());
        } catch (FeignException.NotFound e) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Account not found");
        }

        Transaction tx;
        try {
            tx = repository.saveAndFlush(new Transaction(userId, request.accountId(), type,
                    request.amount(), request.description(), key));
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            // Two identical requests arrived at the same time; the other one won
            return toResponse(repository.findByUserIdAndIdempotencyKey(userId, key).orElseThrow());
        }

        BalanceChangeRequest change = new BalanceChangeRequest(request.amount(), request.description());
        try {
            if (type == TransactionType.DEPOSIT) {
                accountClient.credit(request.accountId(), change);
            } else {
                accountClient.debit(request.accountId(), change);
            }
            tx.complete();
        } catch (FeignException e) {
            tx.fail(e.status() == 422 ? "Insufficient balance" : "Account service error");
        }
        repository.save(tx);
        return toResponse(tx);
    }

    public TransactionResponse transfer(UUID userId, TransferRequest request, String key) {
        if (key == null || key.isBlank() || key.length() > 100) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Idempotency-Key header is required");
        }
        if (request.fromAccountId().equals(request.toAccountId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Source and target accounts must differ");
        }
        var existing = repository.findByUserIdAndIdempotencyKey(userId, key);
        if (existing.isPresent()) {
            return toResponse(existing.get());
        }

        // Ownership check of both accounts (404 if either is not the caller's)
        try {
            accountClient.get(request.fromAccountId());
            accountClient.get(request.toAccountId());
        } catch (FeignException.NotFound e) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Account not found");
        }

        Transaction tx;
        try {
            tx = new Transaction(userId, request.fromAccountId(), TransactionType.TRANSFER,
                    request.amount(), request.description(), key);
            tx.setTargetAccountId(request.toAccountId());
            tx = repository.saveAndFlush(tx);
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            return toResponse(repository.findByUserIdAndIdempotencyKey(userId, key).orElseThrow());
        }

        BalanceChangeRequest debit = new BalanceChangeRequest(request.amount(), "Transfer out");
        BalanceChangeRequest credit = new BalanceChangeRequest(request.amount(), "Transfer in");

        // Step 1: debit the source
        try {
            accountClient.debit(request.fromAccountId(), debit);
        } catch (FeignException e) {
            tx.fail(e.status() == 422 ? "Insufficient balance" : "Debit failed");
            repository.save(tx);
            return toResponse(tx);
        }

        // Step 2: credit the target; if it fails, COMPENSATE by refunding the source
        try {
            accountClient.credit(request.toAccountId(), credit);
            tx.complete();
        } catch (FeignException e) {
            try {
                accountClient.credit(request.fromAccountId(),
                        new BalanceChangeRequest(request.amount(), "Transfer refund"));
                tx.fail("Credit failed, amount refunded");
            } catch (FeignException refundError) {
                tx.fail("Credit failed AND refund failed, manual review needed");
            }
        }
        repository.save(tx);
        publisher.publish(new TransferEvent(tx.getId(), userId, tx.getAccountId(),
                tx.getTargetAccountId(), tx.getAmount(), tx.getStatus().name(), Instant.now()));
        return toResponse(tx);
    }

    public List<TransactionResponse> history(UUID userId, int limit) {
        int size = Math.min(Math.max(limit, 1), 50);
        return repository.findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(0, size))
                .stream().map(this::toResponse).toList();
    }

    private TransactionResponse toResponse(Transaction t) {
        return new TransactionResponse(t.getId(), t.getAccountId(), t.getType().name(),
                t.getAmount(), t.getStatus().name(), t.getFailureReason());
    }

}
