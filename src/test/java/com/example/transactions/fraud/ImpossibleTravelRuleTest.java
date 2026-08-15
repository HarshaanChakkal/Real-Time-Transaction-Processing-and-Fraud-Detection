package com.example.transactions.fraud;

import com.example.transactions.fraud.rules.ImpossibleTravelRule;
import com.example.transactions.redis.LastLocation;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class ImpossibleTravelRuleTest {
    @Test
    void triggersWhenLocationsAreTooFarApartForElapsedTime() {
        Instant previousTime = Instant.parse("2026-08-15T12:00:00Z");
        Instant currentTime = Instant.parse("2026-08-15T12:20:00Z");
        LastLocation newYork = new LastLocation(new BigDecimal("40.712800"), new BigDecimal("-74.006000"), "US", previousTime);
        ImpossibleTravelRule rule = new ImpossibleTravelRule();

        RuleResult result = rule.evaluate(
                FraudRuleTestSupport.event(new BigDecimal("100.00"), currentTime, new BigDecimal("35.676200"), new BigDecimal("139.650300"), "GROCERY"),
                FraudRuleTestSupport.state(1, BigDecimal.ZERO, BigDecimal.ZERO, newYork, true)
        );

        assertThat(result.triggered()).isTrue();
        assertThat(result.score()).isEqualTo(60);
    }
}
