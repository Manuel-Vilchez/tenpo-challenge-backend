package com.tenpo.challenge.application;

import com.tenpo.challenge.domain.model.Transaction;
import com.tenpo.challenge.domain.port.in.CreateTransactionUseCase;
import com.tenpo.challenge.domain.port.in.ListTransactionsUseCase;
import com.tenpo.challenge.domain.port.out.TransactionRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TransactionService implements CreateTransactionUseCase, ListTransactionsUseCase {

    private final TransactionRepositoryPort repositoryPort;

    public TransactionService(TransactionRepositoryPort repositoryPort) {
        this.repositoryPort = repositoryPort;
    }

    @Override
    @Transactional
    public Transaction create(Transaction transaction) {
        return repositoryPort.save(transaction);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Transaction> listAll() {
        return repositoryPort.findAll();
    }
}
