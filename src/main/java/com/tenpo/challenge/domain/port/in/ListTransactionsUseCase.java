package com.tenpo.challenge.domain.port.in;

import com.tenpo.challenge.domain.model.Transaction;

import java.util.List;

public interface ListTransactionsUseCase {
    List<Transaction> listAll();
}

