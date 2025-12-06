package com.tenpo.challenge.application;

import com.tenpo.challenge.domain.model.Transaction;
import com.tenpo.challenge.domain.port.out.TransactionRepositoryPort;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepositoryPort repositoryPort;

    @InjectMocks
    private TransactionService transactionService;

    @Test
    void createShouldDelegateToRepositoryAndReturnResult() {
        Transaction input = new Transaction(
                1,
                new BigDecimal("100.50"),
                "Supermercado",
                "Manuel",
                LocalDateTime.now().minusMinutes(1)
        );

        Transaction saved = new Transaction(
                1,
                new BigDecimal("100.50"),
                "Supermercado",
                "Manuel",
                input.getTransactionDate()
        );

        when(repositoryPort.save(any(Transaction.class))).thenReturn(saved);

        Transaction result = transactionService.create(input);

        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
        verify(repositoryPort).save(captor.capture());

        Transaction captured = captor.getValue();
        assertThat(captured).isEqualTo(input);
        assertThat(result).isEqualTo(saved);
    }

    @Test
    void listAllShouldReturnAllTransactionsFromRepository() {
        Transaction t1 = new Transaction(
                1,
                new BigDecimal("100.00"),
                "Supermercado",
                "Manuel",
                LocalDateTime.now().minusMinutes(1)
        );
        Transaction t2 = new Transaction(
                2,
                new BigDecimal("200.00"),
                "Restaurante",
                "Ana",
                LocalDateTime.now().minusMinutes(2)
        );

        when(repositoryPort.findAll()).thenReturn(List.of(t1, t2));

        List<Transaction> result = transactionService.listAll();

        verify(repositoryPort).findAll();
        assertThat(result).containsExactly(t1, t2);
    }
}
