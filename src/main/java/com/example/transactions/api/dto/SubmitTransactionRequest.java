package com.example.transactions.api.dto;

import com.example.transactions.transaction.model.TransactionChannel;
import com.example.transactions.transaction.model.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record SubmitTransactionRequest(
        UUID transactionId,
        @NotNull UUID accountId,
        @NotNull UUID cardId,
        @NotNull UUID merchantId,
        @NotBlank String merchantCategory,
        @NotNull @DecimalMin(value = "0.01") BigDecimal amount,
        Instant timestamp,
        BigDecimal latitude,
        BigDecimal longitude,
        @NotBlank String country,
        @NotNull TransactionType transactionType,
        @NotNull TransactionChannel transactionChannel
) {
}
