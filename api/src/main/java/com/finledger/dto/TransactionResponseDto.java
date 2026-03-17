package com.finledger.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponseDto(
        Long id,
        Long accountId,
        String accountNumber,
        String transactionType,
        BigDecimal amount,
        String description,
        String category,
        String referenceNumber,
        String channel,
        String status,
        LocalDateTime postedAt,
        LocalDateTime reconciledAt
) {
}
