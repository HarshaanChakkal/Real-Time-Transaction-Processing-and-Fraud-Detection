package com.example.transactions.api.dto;

import com.example.transactions.fraud.DecisionStatus;
import com.example.transactions.persistence.entity.FraudDecisionEntity;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record FraudDecisionResponse(
        UUID decisionId,
        UUID transactionId,
        DecisionStatus status,
        int riskScore,
        String explanation,
        Instant createdAt,
        List<TriggeredRuleResponse> triggeredRules
) {
    public static FraudDecisionResponse from(FraudDecisionEntity entity) {
        return new FraudDecisionResponse(
                entity.getDecisionId(),
                entity.getTransactionId(),
                entity.getStatus(),
                entity.getRiskScore(),
                entity.getExplanation(),
                entity.getCreatedAt(),
                entity.getTriggeredRules().stream().map(TriggeredRuleResponse::from).toList()
        );
    }
}
