package com.finledger.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record TransactionCreateDto(
        Long accountId,

        @NotBlank(message = "Transaction type is required")
        String transactionType,

        @NotNull(message = "Amount is required")
        @Positive(message = "Amount must be positive")
        BigDecimal amount,

        String description,

        String category,

        @NotBlank(message = "Channel is required")
        String channel
) {
}
