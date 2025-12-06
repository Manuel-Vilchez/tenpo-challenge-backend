package com.tenpo.challenge.domain.port.out;

import com.tenpo.challenge.domain.model.Transaction;

import java.util.List;

public interface TransactionRepositoryPort {

    Transaction save(Transaction transaction);

    List<Transaction> findAll();
}
