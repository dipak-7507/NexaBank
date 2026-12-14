package com.nexbank.transaction.dto;

import java.math.BigDecimal;

public record BalanceChangeRequest(BigDecimal amount, String description) {

}
