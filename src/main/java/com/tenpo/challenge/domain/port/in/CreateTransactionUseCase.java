package com.tenpo.challenge.domain.port.in;

import com.tenpo.challenge.domain.model.Transaction;


public interface CreateTransactionUseCase {
    Transaction create(Transaction transaction);
}