package com.example.transactions.fraud.rules;

import com.example.transactions.fraud.FraudRule;
import com.example.transactions.fraud.RuleResult;
import com.example.transactions.kafka.TransactionSubmittedEvent;
import com.example.transactions.redis.LastLocation;
import com.example.transactions.redis.RecentTransactionState;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Duration;

@Component
public class ImpossibleTravelRule implements FraudRule {
    private static final String NAME = "IMPOSSIBLE_TRAVEL";
    private static final double MAX_REASONABLE_KMH = 900.0;

    @Override
    public RuleResult evaluate(TransactionSubmittedEvent event, RecentTransactionState state) {
        LastLocation previous = state.lastLocation();
        if (previous == null || event.latitude() == null || event.longitude() == null) {
            return RuleResult.notTriggered(NAME);
        }

        long minutes = Math.max(1, Duration.between(previous.timestamp(), event.timestamp()).toMinutes());
        double distanceKm = distanceKm(previous.latitude(), previous.longitude(), event.latitude(), event.longitude());
        double speedKmh = distanceKm / (minutes / 60.0);

        if (speedKmh > MAX_REASONABLE_KMH) {
            return new RuleResult(NAME, 60,
                    "Transaction implies %.0f km/h travel from the previous card location.".formatted(speedKmh));
        }
        return RuleResult.notTriggered(NAME);
    }

    private double distanceKm(BigDecimal lat1, BigDecimal lon1, BigDecimal lat2, BigDecimal lon2) {
        double earthRadiusKm = 6371.0;
        double dLat = Math.toRadians(lat2.doubleValue() - lat1.doubleValue());
        double dLon = Math.toRadians(lon2.doubleValue() - lon1.doubleValue());
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1.doubleValue()))
                * Math.cos(Math.toRadians(lat2.doubleValue()))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return earthRadiusKm * c;
    }
}
