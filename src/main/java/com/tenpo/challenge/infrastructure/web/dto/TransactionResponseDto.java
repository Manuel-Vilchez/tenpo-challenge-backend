package com.tenpo.challenge.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponseDto(
        Long id,
        Integer transactionId,
        BigDecimal amount,
        String merchant,
        String tenpistaName,
        LocalDateTime transactionDate,
        LocalDateTime createdAt
) {}
