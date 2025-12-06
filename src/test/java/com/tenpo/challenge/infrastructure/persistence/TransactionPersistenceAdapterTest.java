package com.tenpo.challenge.infrastructure.persistence;

import com.tenpo.challenge.domain.model.Transaction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionPersistenceAdapterTest {

    @Mock
    private TransactionJpaRepository jpaRepository;

    @InjectMocks
    private TransactionPersistenceAdapter adapter;

    @Test
    void saveShouldMapDomainToEntityAndBack() {
        LocalDateTime txDate = LocalDateTime.now().minusMinutes(1);

        Transaction domain = new Transaction(
                123,
                new BigDecimal("500.25"),
                "Supermercado",
                "Manuel",
                txDate
        );

        when(jpaRepository.save(any(TransactionEntity.class))).thenAnswer(invocation -> {
            TransactionEntity e = invocation.getArgument(0);
            e.setId(1L);
            e.setCreatedAt(LocalDateTime.now());
            return e;
        });

        Transaction result = adapter.save(domain);

        ArgumentCaptor<TransactionEntity> captor = ArgumentCaptor.forClass(TransactionEntity.class);
        verify(jpaRepository).save(captor.capture());

        TransactionEntity savedEntity = captor.getValue();

        assertThat(savedEntity.getTransactionId()).isEqualTo(domain.getTransactionId());
        assertThat(savedEntity.getAmount()).isEqualTo(domain.getAmount());
        assertThat(savedEntity.getMerchant()).isEqualTo(domain.getMerchant());
        assertThat(savedEntity.getTenpistaName()).isEqualTo(domain.getTenpistaName());
        assertThat(savedEntity.getTransactionDate()).isEqualTo(domain.getTransactionDate());
        assertThat(savedEntity.getCreatedAt()).isNotNull();

        assertThat(result.getTransactionId()).isEqualTo(domain.getTransactionId());
        assertThat(result.getAmount()).isEqualTo(domain.getAmount());
        assertThat(result.getMerchant()).isEqualTo(domain.getMerchant());
        assertThat(result.getTenpistaName()).isEqualTo(domain.getTenpistaName());
        assertThat(result.getTransactionDate()).isEqualTo(domain.getTransactionDate());
    }

    @Test
    void findAllShouldMapEntitiesToDomain() {
        LocalDateTime txDate1 = LocalDateTime.now().minusMinutes(1);
        LocalDateTime txDate2 = LocalDateTime.now().minusMinutes(2);

        TransactionEntity e1 = new TransactionEntity();
        e1.setId(1L);
        e1.setTransactionId(10);
        e1.setAmount(new BigDecimal("100.00"));
        e1.setMerchant("Supermercado");
        e1.setTenpistaName("Manuel");
        e1.setTransactionDate(txDate1);
        e1.setCreatedAt(LocalDateTime.now().minusMinutes(1));

        TransactionEntity e2 = new TransactionEntity();
        e2.setId(2L);
        e2.setTransactionId(11);
        e2.setAmount(new BigDecimal("200.50"));
        e2.setMerchant("Restaurante");
        e2.setTenpistaName("Ana");
        e2.setTransactionDate(txDate2);
        e2.setCreatedAt(LocalDateTime.now().minusMinutes(2));

        when(jpaRepository.findAll()).thenReturn(List.of(e1, e2));

        List<Transaction> result = adapter.findAll();

        assertThat(result).hasSize(2);

        Transaction t1 = result.get(0);
        Transaction t2 = result.get(1);

        assertThat(t1.getTransactionId()).isEqualTo(10);
        assertThat(t1.getAmount()).isEqualTo(new BigDecimal("100.00"));
        assertThat(t1.getMerchant()).isEqualTo("Supermercado");
        assertThat(t1.getTenpistaName()).isEqualTo("Manuel");
        assertThat(t1.getTransactionDate()).isEqualTo(txDate1);

        assertThat(t2.getTransactionId()).isEqualTo(11);
        assertThat(t2.getAmount()).isEqualTo(new BigDecimal("200.50"));
        assertThat(t2.getMerchant()).isEqualTo("Restaurante");
        assertThat(t2.getTenpistaName()).isEqualTo("Ana");
        assertThat(t2.getTransactionDate()).isEqualTo(txDate2);
    }
}
