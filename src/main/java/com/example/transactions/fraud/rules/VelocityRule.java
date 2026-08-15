package com.example.transactions.fraud.rules;

import com.example.transactions.fraud.FraudRule;
import com.example.transactions.fraud.RuleResult;
import com.example.transactions.kafka.TransactionSubmittedEvent;
import com.example.transactions.redis.RecentTransactionState;
import org.springframework.stereotype.Component;

@Component
public class VelocityRule implements FraudRule {
    private static final String NAME = "VELOCITY_1_MINUTE";

    @Override
    public RuleResult evaluate(TransactionSubmittedEvent event, RecentTransactionState state) {
        if (state.transactionsLastMinute() >= 5) {
            return new RuleResult(NAME, 35,
                    "Card has %d recent transactions in the last minute.".formatted(state.transactionsLastMinute()));
        }
        return RuleResult.notTriggered(NAME);
    }
}
