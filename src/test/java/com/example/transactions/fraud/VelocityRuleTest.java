package com.example.transactions.fraud;

import com.example.transactions.fraud.rules.VelocityRule;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class VelocityRuleTest {
    @Test
    void triggersWhenTooManyTransactionsHappenInOneMinute() {
        VelocityRule rule = new VelocityRule();

        RuleResult result = rule.evaluate(
                FraudRuleTestSupport.event(new BigDecimal("25.00"), Instant.now(), null, null, "GROCERY"),
                FraudRuleTestSupport.state(5, BigDecimal.ZERO, BigDecimal.ZERO, null, true)
        );

        assertThat(result.triggered()).isTrue();
        assertThat(result.score()).isEqualTo(35);
    }
}
