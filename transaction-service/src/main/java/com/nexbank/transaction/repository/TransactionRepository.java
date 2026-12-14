package com.nexbank.transaction.repository;

import java.util.List;
import java.util.UUID;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.nexbank.transaction.entity.Transaction;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {

    List<Transaction> findByUserIdOrderByCreatedAtDesc(UUID userId, Pageable pageable);
    Optional<Transaction> findByUserIdAndIdempotencyKey(UUID userId, String idempotencyKey);
}
