package com.example.transactions.api.dto;

import com.example.transactions.persistence.entity.TransactionEntity;
import com.example.transactions.transaction.model.TransactionChannel;
import com.example.transactions.transaction.model.TransactionStatus;
import com.example.transactions.transaction.model.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransactionResponse(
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
        TransactionChannel transactionChannel,
        TransactionStatus status
) {
    public static TransactionResponse from(TransactionEntity entity) {
        return new TransactionResponse(
                entity.getTransactionId(),
                entity.getAccountId(),
                entity.getCardId(),
                entity.getMerchantId(),
                entity.getMerchantCategory(),
                entity.getAmount(),
                entity.getOccurredAt(),
                entity.getLatitude(),
                entity.getLongitude(),
                entity.getCountry(),
                entity.getTransactionType(),
                entity.getTransactionChannel(),
                entity.getStatus()
        );
    }
}
