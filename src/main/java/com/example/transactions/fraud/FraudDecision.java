package com.example.transactions.fraud;

import java.util.List;

public record FraudDecision(
        DecisionStatus status,
        int riskScore,
        List<RuleResult> triggeredRules,
        String explanation
) {
}
