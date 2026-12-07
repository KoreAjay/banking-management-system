package com.ajay.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AccountResponse(

        Long id,
        String name,
        String accountNumber,
        BigDecimal balance,
        LocalDateTime createdAt

) {
}
