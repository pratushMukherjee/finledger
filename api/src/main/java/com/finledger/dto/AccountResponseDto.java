package com.finledger.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AccountResponseDto(
        Long id,
        String accountNumber,
        String accountType,
        String holderName,
        BigDecimal balance,
        String status,
        LocalDateTime createdAt
) {
}
