package com.example.transactions.api.dto;

import com.example.transactions.alert.AlertSeverity;
import com.example.transactions.alert.AlertStatus;
import com.example.transactions.persistence.entity.FraudAlertEntity;

import java.time.Instant;
import java.util.UUID;

public record FraudAlertResponse(
        UUID alertId,
        UUID transactionId,
        UUID accountId,
        UUID cardId,
        AlertSeverity severity,
        AlertStatus status,
        String reason,
        Instant createdAt
) {
    public static FraudAlertResponse from(FraudAlertEntity entity) {
        return new FraudAlertResponse(
                entity.getAlertId(),
                entity.getTransactionId(),
                entity.getAccountId(),
                entity.getCardId(),
                entity.getSeverity(),
                entity.getStatus(),
                entity.getReason(),
                entity.getCreatedAt()
        );
    }
}
