package com.ajay.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
public record TransactionRequest(

        String fromAccountNumber,

        String toAccountNumber,

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01",
                message = "Amount must be greater than zero")
        @Digits(integer = 13, fraction = 2)
        BigDecimal amount,

        String description

) {
}
