package com.example.transactions.fraud.rules;

import com.example.transactions.fraud.FraudRule;
import com.example.transactions.fraud.RuleResult;
import com.example.transactions.kafka.TransactionSubmittedEvent;
import com.example.transactions.redis.RecentTransactionState;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class RollingSpendRule implements FraudRule {
    private static final String NAME = "ROLLING_SPEND_10_MINUTES";
    private static final BigDecimal THRESHOLD = new BigDecimal("5000.00");

    @Override
    public RuleResult evaluate(TransactionSubmittedEvent event, RecentTransactionState state) {
        BigDecimal projectedSpend = state.spendLastTenMinutes().add(event.amount());
        if (projectedSpend.compareTo(THRESHOLD) >= 0) {
            return new RuleResult(NAME, 40,
                    "Projected card spend in 10 minutes is %s.".formatted(projectedSpend));
        }
        return RuleResult.notTriggered(NAME);
    }
}
