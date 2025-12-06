package com.tenpo.challenge.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transaction {

    private final Integer transactionId;
    private final BigDecimal amount;
    private final String merchant;
    private final String tenpistaName;
    private final LocalDateTime transactionDate;

    public Transaction(Integer transactionId,
                       BigDecimal amount,
                       String merchant,
                       String tenpistaName,
                       LocalDateTime transactionDate) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        if (transactionDate == null || transactionDate.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Transaction date cannot be in the future");
        }

        this.transactionId = transactionId;
        this.amount = amount;
        this.merchant = merchant;
        this.tenpistaName = tenpistaName;
        this.transactionDate = transactionDate;
    }

    public Integer getTransactionId() { return transactionId; }
    public BigDecimal getAmount() { return amount; }
    public String getMerchant() { return merchant; }
    public String getTenpistaName() { return tenpistaName; }
    public LocalDateTime getTransactionDate() { return transactionDate; }
}
