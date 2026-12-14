package com.nexbank.account.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.nexbank.account.entity.AccountTransaction;

public interface AccountTransactionRepository extends JpaRepository<AccountTransaction, UUID> {

    List<AccountTransaction> findByAccountIdOrderByOccurredAtDesc(UUID accountId, Pageable pageable);
}
