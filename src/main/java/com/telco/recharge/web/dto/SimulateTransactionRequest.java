package com.telco.recharge.web.dto;

import com.telco.recharge.domain.TransactionType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * @param transactionType billable unit to simulate
 * @param quantity         minutes, number of SMS or megabytes
 */
public record SimulateTransactionRequest(
        @NotNull(message = "transactionType is required") TransactionType transactionType,
        // Error 4 (validaciones): antes solo exigia no nulo y aceptaba 0 o negativos.
        @NotNull(message = "quantity is required")
        @Positive(message = "quantity must be positive") BigDecimal quantity) {
}
