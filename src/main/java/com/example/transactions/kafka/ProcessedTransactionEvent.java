package com.example.transactions.kafka;

import com.example.transactions.fraud.DecisionStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ProcessedTransactionEvent(
        UUID transactionId,
        UUID accountId,
        UUID cardId,
        DecisionStatus status,
        int riskScore,
        List<String> triggeredRules,
        String explanation,
        Instant processedAt
) {
}
