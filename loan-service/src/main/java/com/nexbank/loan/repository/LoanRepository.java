package com.nexbank.loan.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.nexbank.loan.entity.Loan;
import com.nexbank.loan.entity.LoanStatus;

public interface LoanRepository extends JpaRepository<Loan, UUID> {

    List<Loan> findByUserIdOrderByCreatedAtDesc(UUID userId);

    Optional<Loan> findByIdAndUserId(UUID id, UUID userId);

    List<Loan> findByStatusOrderByCreatedAtAsc(LoanStatus status);
}