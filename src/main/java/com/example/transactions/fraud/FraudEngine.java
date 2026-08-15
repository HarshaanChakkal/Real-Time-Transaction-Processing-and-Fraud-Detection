package com.example.transactions.fraud;

import com.example.transactions.kafka.TransactionSubmittedEvent;
import com.example.transactions.redis.RecentTransactionState;
import com.example.transactions.redis.TransactionStateStore;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class FraudEngine {
    private final List<FraudRule> rules;
    private final TransactionStateStore stateStore;

    public FraudEngine(List<FraudRule> rules, TransactionStateStore stateStore) {
        this.rules = rules;
        this.stateStore = stateStore;
    }

    public FraudDecision evaluate(TransactionSubmittedEvent event) {
        RecentTransactionState state = stateStore.loadState(event);
        List<RuleResult> triggeredRules = rules.stream()
                .map(rule -> rule.evaluate(event, state))
                .filter(RuleResult::triggered)
                .sorted(Comparator.comparingInt(RuleResult::score).reversed())
                .toList();

        int score = Math.min(100, triggeredRules.stream().mapToInt(RuleResult::score).sum());
        DecisionStatus status = score >= 90
                ? DecisionStatus.DECLINED
                : score >= 50 ? DecisionStatus.FLAGGED : DecisionStatus.APPROVED;
        String explanation = triggeredRules.isEmpty()
                ? "No fraud rules were triggered."
                : triggeredRules.stream().map(RuleResult::description).reduce((a, b) -> a + " " + b).orElse("");

        return new FraudDecision(status, score, triggeredRules, explanation);
    }

    public void record(TransactionSubmittedEvent event) {
        stateStore.record(event);
    }
}
