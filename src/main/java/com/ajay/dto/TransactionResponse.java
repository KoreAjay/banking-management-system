package com.ajay.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(

        Long id,
        String transactionReference,
        String fromAccountNumber,
        String toAccountNumber,
        BigDecimal amount,
        String transactionType,
        String status,
        String description,
        LocalDateTime createdAt
) {
}
