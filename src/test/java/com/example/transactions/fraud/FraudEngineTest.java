package com.example.transactions.fraud;

import com.example.transactions.kafka.TransactionSubmittedEvent;
import com.example.transactions.redis.RecentTransactionState;
import com.example.transactions.redis.TransactionStateStore;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class FraudEngineTest {
    @Test
    void aggregatesRuleScoresIntoDecisionStatus() {
        TransactionStateStore store = new StaticStateStore(FraudRuleTestSupport.state(0, BigDecimal.ZERO, BigDecimal.ZERO, null, true));
        FraudRule ruleA = (event, state) -> new RuleResult("A", 35, "A triggered.");
        FraudRule ruleB = (event, state) -> new RuleResult("B", 20, "B triggered.");
        FraudEngine engine = new FraudEngine(List.of(ruleA, ruleB), store);

        FraudDecision decision = engine.evaluate(FraudRuleTestSupport.event(new BigDecimal("10.00"), Instant.now(), null, null, "GROCERY"));

        assertThat(decision.status()).isEqualTo(DecisionStatus.FLAGGED);
        assertThat(decision.riskScore()).isEqualTo(55);
        assertThat(decision.triggeredRules()).hasSize(2);
    }

    private record StaticStateStore(RecentTransactionState state) implements TransactionStateStore {
        @Override
        public RecentTransactionState loadState(TransactionSubmittedEvent event) {
            return state;
        }

        @Override
        public void record(TransactionSubmittedEvent event) {
        }
    }
}
