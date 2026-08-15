package com.example.transactions.api.dto;

import com.example.transactions.transaction.model.TransactionStatus;

import java.util.UUID;

public record TransactionSubmittedResponse(UUID transactionId, TransactionStatus status) {
}
