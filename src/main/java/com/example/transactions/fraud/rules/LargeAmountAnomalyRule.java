package com.example.transactions.fraud.rules;

import com.example.transactions.fraud.FraudRule;
import com.example.transactions.fraud.RuleResult;
import com.example.transactions.kafka.TransactionSubmittedEvent;
import com.example.transactions.redis.RecentTransactionState;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class LargeAmountAnomalyRule implements FraudRule {
    private static final String NAME = "LARGE_AMOUNT_ANOMALY";

    @Override
    public RuleResult evaluate(TransactionSubmittedEvent event, RecentTransactionState state) {
        if (state.recentAmounts().size() < 3 || state.averageRecentAmount().compareTo(BigDecimal.ZERO) == 0) {
            return RuleResult.notTriggered(NAME);
        }
        BigDecimal ratio = event.amount().divide(state.averageRecentAmount(), 4, java.math.RoundingMode.HALF_UP);
        if (ratio.compareTo(new BigDecimal("5.0")) >= 0 && event.amount().compareTo(new BigDecimal("500.00")) >= 0) {
            return new RuleResult(NAME, 35,
                    "Transaction amount is %sx the recent average for this card.".formatted(ratio.stripTrailingZeros().toPlainString()));
        }
        return RuleResult.notTriggered(NAME);
    }
}
