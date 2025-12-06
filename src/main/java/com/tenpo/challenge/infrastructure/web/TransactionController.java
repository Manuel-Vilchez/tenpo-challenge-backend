package com.tenpo.challenge.infrastructure.web;

import com.tenpo.challenge.application.TransactionService;
import com.tenpo.challenge.domain.model.Transaction;
import com.tenpo.challenge.infrastructure.persistence.TransactionEntity;
import com.tenpo.challenge.infrastructure.persistence.TransactionJpaRepository;
import com.tenpo.challenge.infrastructure.web.dto.TransactionRequestDto;
import com.tenpo.challenge.infrastructure.web.dto.TransactionResponseDto;
import com.tenpo.challenge.infrastructure.web.mapper.TransactionMapper;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private final TransactionService transactionService;
    private final TransactionJpaRepository jpaRepository;

    public TransactionController(TransactionService transactionService,
                                 TransactionJpaRepository jpaRepository) {
        this.transactionService = transactionService;
        this.jpaRepository = jpaRepository;
    }

    @Operation(summary = "Create a new transaction")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponseDto create(@Valid @RequestBody TransactionRequestDto request) {
        Transaction domain = TransactionMapper.toDomain(request);
        Transaction created = transactionService.create(domain);

        TransactionEntity entity = jpaRepository.findAll().stream()
                .filter(e -> e.getTransactionId().equals(created.getTransactionId()))
                .findFirst()
                .orElseThrow();

        return TransactionMapper.toResponse(entity);
    }

    @Operation(summary = "List all transactions")
    @GetMapping
    public List<TransactionResponseDto> listAll() {
        return jpaRepository.findAll().stream()
                .map(TransactionMapper::toResponse)
                .toList();
    }
}
