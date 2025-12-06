package com.tenpo.challenge.infrastructure.persistence;

import com.tenpo.challenge.domain.model.Transaction;
import com.tenpo.challenge.domain.port.out.TransactionRepositoryPort;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class TransactionPersistenceAdapter implements TransactionRepositoryPort {

    private final TransactionJpaRepository jpaRepository;

    public TransactionPersistenceAdapter(TransactionJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Transaction save(Transaction transaction) {
        TransactionEntity entity = toEntity(transaction);
        entity.setCreatedAt(LocalDateTime.now());
        TransactionEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public List<Transaction> findAll() {
        return jpaRepository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    private TransactionEntity toEntity(Transaction t) {
        TransactionEntity e = new TransactionEntity();
        e.setTransactionId(t.getTransactionId());
        e.setAmount(t.getAmount());
        e.setMerchant(t.getMerchant());
        e.setTenpistaName(t.getTenpistaName());
        e.setTransactionDate(t.getTransactionDate());
        return e;
    }

    private Transaction toDomain(TransactionEntity e) {
        return new Transaction(
                e.getTransactionId(),
                e.getAmount(),
                e.getMerchant(),
                e.getTenpistaName(),
                e.getTransactionDate()
        );
    }
}
