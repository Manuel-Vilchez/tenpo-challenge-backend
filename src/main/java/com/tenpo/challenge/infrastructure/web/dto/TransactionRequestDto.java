package com.tenpo.challenge.infrastructure.web.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionRequestDto(
        @NotNull
        Integer transactionId,

        @NotNull
        @DecimalMin(value = "0.01", message = "Amount must be positive")
        @Digits(integer = 8, fraction = 2)
        BigDecimal amount,

        @NotBlank
        String merchant,

        @NotBlank
        String tenpistaName,

        @NotNull
        LocalDateTime transactionDate
) {}
