package com.nexbank.loan.service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.nexbank.loan.dto.ScheduleEntry;

@Component
public class EmiCalculator {

    private static final MathContext MC = new MathContext(20, RoundingMode.HALF_UP);
    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final BigDecimal TWELVE = new BigDecimal("12");

    /**
     * EMI = P * r * (1+r)^n / ((1+r)^n - 1), r = annual% / 12 / 100
     */
    public BigDecimal emi(BigDecimal principal, BigDecimal annualPercent, int months) {
        BigDecimal r = annualPercent.divide(TWELVE, MC).divide(HUNDRED, MC);
        if (r.signum() == 0) {
            return principal.divide(BigDecimal.valueOf(months), 2, RoundingMode.HALF_UP);
        }
        BigDecimal pow = BigDecimal.ONE.add(r).pow(months, MC);
        BigDecimal emi = principal.multiply(r).multiply(pow).divide(pow.subtract(BigDecimal.ONE), MC);
        return emi.setScale(2, RoundingMode.HALF_UP);
    }

    public List<ScheduleEntry> schedule(BigDecimal principal, BigDecimal annualPercent,
            int months, LocalDate start) {
        BigDecimal r = annualPercent.divide(TWELVE, MC).divide(HUNDRED, MC);
        BigDecimal emi = emi(principal, annualPercent, months);
        BigDecimal balance = principal;
        List<ScheduleEntry> list = new ArrayList<>();

        for (int i = 1; i <= months; i++) {
            BigDecimal interest = balance.multiply(r).setScale(2, RoundingMode.HALF_UP);
            BigDecimal principalPart = emi.subtract(interest);
            BigDecimal payment = emi;
            if (i == months) {
                // Last installment clears the remaining balance (absorbs rounding)
                principalPart = balance;
                payment = balance.add(interest);
            }
            balance = balance.subtract(principalPart);
            list.add(new ScheduleEntry(i, start.plusMonths(i), payment, principalPart, interest, balance));
        }
        return list;
    }
}
