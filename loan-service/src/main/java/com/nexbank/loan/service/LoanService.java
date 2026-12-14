package com.nexbank.loan.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nexbank.loan.config.LoanProperties;
import com.nexbank.loan.dto.LoanDecisionRequest;
import com.nexbank.loan.dto.LoanRequest;
import com.nexbank.loan.dto.LoanResponse;
import com.nexbank.loan.dto.ScheduleEntry;
import com.nexbank.loan.entity.Loan;
import com.nexbank.loan.entity.LoanStatus;
import com.nexbank.loan.exception.ApiException;
import com.nexbank.loan.repository.LoanRepository;

@Service
public class LoanService {

    private final LoanRepository repository;
    private final EmiCalculator calculator;
    private final LoanProperties props;

    public LoanService(LoanRepository repository, EmiCalculator calculator, LoanProperties props) {
        this.repository = repository;
        this.calculator = calculator;
        this.props = props;
    }

    public BigDecimal emi(BigDecimal amount, int months) {
        validate(amount, months);
        return calculator.emi(amount, props.getAnnualInterestPercent(), months);
    }

    @Transactional
    public LoanResponse apply(UUID userId, LoanRequest request) {
        BigDecimal amount = request.amount().setScale(2, java.math.RoundingMode.HALF_UP);
        validate(amount, request.months());
        BigDecimal emi = calculator.emi(amount, props.getAnnualInterestPercent(), request.months());
        Loan loan = repository.save(new Loan(userId, amount, request.months(),
                props.getAnnualInterestPercent(), emi, request.purpose().trim()));
        return toResponse(loan);
    }

    @Transactional(readOnly = true)
    public List<LoanResponse> mine(UUID userId) {
        return repository.findByUserIdOrderByCreatedAtDesc(userId).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ScheduleEntry> schedule(UUID userId, UUID loanId) {
        Loan loan = repository.findByIdAndUserId(loanId, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Loan not found"));
        if (loan.getStatus() != LoanStatus.APPROVED) {
            throw new ApiException(HttpStatus.CONFLICT, "Schedule is available only for approved loans");
        }
        return calculator.schedule(loan.getAmount(), loan.getAnnualInterestPercent(),
                loan.getMonths(), loan.getUpdatedAt().atZone(java.time.ZoneId.systemDefault()).toLocalDate());
    }

    @Transactional(readOnly = true)
    public List<LoanResponse> pending() {
        return repository.findByStatusOrderByCreatedAtAsc(LoanStatus.PENDING).stream()
                .map(this::toResponse).toList();
    }

    @Transactional
    public LoanResponse decide(UUID loanId, LoanDecisionRequest request) {
        Loan loan = repository.findById(loanId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Loan not found"));
        if (loan.getStatus() != LoanStatus.PENDING) {
            throw new ApiException(HttpStatus.CONFLICT, "This loan is already reviewed");
        }
        if (!request.approve() && (request.note() == null || request.note().isBlank())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "A reason is required to reject");
        }
        loan.decide(request.approve() ? LoanStatus.APPROVED : LoanStatus.REJECTED, request.note());
        return toResponse(loan);
    }

    private void validate(BigDecimal amount, int months) {
        if (amount.compareTo(props.getMinAmount()) < 0 || amount.compareTo(props.getMaxAmount()) > 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Amount must be between " + props.getMinAmount() + " and " + props.getMaxAmount());
        }
        if (months < props.getMinMonths() || months > props.getMaxMonths()) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Months must be between " + props.getMinMonths() + " and " + props.getMaxMonths());
        }
    }

    private LoanResponse toResponse(Loan l) {
        return new LoanResponse(l.getId(), l.getAmount(), l.getMonths(), l.getAnnualInterestPercent(),
                l.getEmi(), l.getPurpose(), l.getStatus().name(), l.getReviewNote());
    }
}
