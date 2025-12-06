package com.tenpo.challenge.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class TransactionTest {

    @Test
    void shouldCreateTransactionWithValidData() {
        LocalDateTime nowOrPast = LocalDateTime.now().minusMinutes(1);

        Transaction transaction = new Transaction(
                1,
                new BigDecimal("100.50"),
                "Supermercado",
                "Manuel Vilchez",
                nowOrPast
        );

        assertEquals(1, transaction.getTransactionId());
        assertEquals(new BigDecimal("100.50"), transaction.getAmount());
        assertEquals("Supermercado", transaction.getMerchant());
        assertEquals("Manuel Vilchez", transaction.getTenpistaName());
        assertEquals(nowOrPast, transaction.getTransactionDate());
    }

    @Test
    void shouldThrowWhenAmountIsNull() {
        LocalDateTime nowOrPast = LocalDateTime.now().minusMinutes(1);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> new Transaction(
                        1,
                        null,
                        "Supermercado",
                        "Manuel",
                        nowOrPast
                )
        );

        assertEquals("Amount must be positive", ex.getMessage());
    }

    @Test
    void shouldThrowWhenAmountIsZero() {
        LocalDateTime nowOrPast = LocalDateTime.now().minusMinutes(1);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> new Transaction(
                        1,
                        BigDecimal.ZERO,
                        "Supermercado",
                        "Manuel",
                        nowOrPast
                )
        );

        assertEquals("Amount must be positive", ex.getMessage());
    }

    @Test
    void shouldThrowWhenAmountIsNegative() {
        LocalDateTime nowOrPast = LocalDateTime.now().minusMinutes(1);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> new Transaction(
                        1,
                        new BigDecimal("-10.00"),
                        "Supermercado",
                        "Manuel",
                        nowOrPast
                )
        );

        assertEquals("Amount must be positive", ex.getMessage());
    }

    @Test
    void shouldThrowWhenTransactionDateIsNull() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> new Transaction(
                        1,
                        new BigDecimal("100.00"),
                        "Supermercado",
                        "Manuel",
                        null
                )
        );

        assertEquals("Transaction date cannot be in the future", ex.getMessage());
    }

    @Test
    void shouldThrowWhenTransactionDateIsInTheFuture() {
        LocalDateTime future = LocalDateTime.now().plusMinutes(5);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> new Transaction(
                        1,
                        new BigDecimal("100.00"),
                        "Supermercado",
                        "Manuel",
                        future
                )
        );

        assertEquals("Transaction date cannot be in the future", ex.getMessage());
    }
}
