package com.example.transactions.kafka;

import com.example.transactions.transaction.model.TransactionChannel;
import com.example.transactions.transaction.model.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransactionSubmittedEvent(
        UUID transactionId,
        UUID accountId,
        UUID cardId,
        UUID merchantId,
        String merchantCategory,
        BigDecimal amount,
        Instant timestamp,
        BigDecimal latitude,
        BigDecimal longitude,
        String country,
        TransactionType transactionType,
        TransactionChannel transactionChannel
) {
}
