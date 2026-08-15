package com.example.transactions.kafka;

import java.time.Instant;
import java.util.UUID;

public record TransactionFailedEvent(
        String originalTopic,
        Integer originalPartition,
        Long originalOffset,
        UUID transactionId,
        String errorType,
        String errorMessage,
        Instant failedAt,
        Object payload
) {
}
