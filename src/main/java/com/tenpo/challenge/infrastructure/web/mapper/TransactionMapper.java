package com.tenpo.challenge.infrastructure.web.mapper;

import com.tenpo.challenge.domain.model.Transaction;
import com.tenpo.challenge.infrastructure.persistence.TransactionEntity;
import com.tenpo.challenge.infrastructure.web.dto.TransactionRequestDto;
import com.tenpo.challenge.infrastructure.web.dto.TransactionResponseDto;

public class TransactionMapper {

    public static Transaction toDomain(TransactionRequestDto dto) {
        return new Transaction(
                dto.transactionId(),
                dto.amount(),
                dto.merchant(),
                dto.tenpistaName(),
                dto.transactionDate()
        );
    }

    public static TransactionResponseDto toResponse(TransactionEntity entity) {
        return new TransactionResponseDto(
                entity.getId(),
                entity.getTransactionId(),
                entity.getAmount(),
                entity.getMerchant(),
                entity.getTenpistaName(),
                entity.getTransactionDate(),
                entity.getCreatedAt()
        );
    }
}
