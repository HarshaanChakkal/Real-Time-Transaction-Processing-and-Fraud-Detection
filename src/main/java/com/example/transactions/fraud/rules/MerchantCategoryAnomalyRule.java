package com.example.transactions.fraud.rules;

import com.example.transactions.fraud.FraudRule;
import com.example.transactions.fraud.RuleResult;
import com.example.transactions.kafka.TransactionSubmittedEvent;
import com.example.transactions.redis.RecentTransactionState;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Set;

@Component
public class MerchantCategoryAnomalyRule implements FraudRule {
    private static final String NAME = "UNUSUAL_MERCHANT_CATEGORY";
    private static final Set<String> HIGH_RISK_CATEGORIES = Set.of("CRYPTO", "GAMBLING", "WIRE_TRANSFER", "GIFT_CARD");

    @Override
    public RuleResult evaluate(TransactionSubmittedEvent event, RecentTransactionState state) {
        String category = event.merchantCategory().trim().toUpperCase();
        if (!state.merchantCategorySeen() && HIGH_RISK_CATEGORIES.contains(category)
                && event.amount().compareTo(new BigDecimal("250.00")) >= 0) {
            return new RuleResult(NAME, 30,
                    "Card is being used in a new high-risk merchant category: %s.".formatted(category));
        }
        return RuleResult.notTriggered(NAME);
    }
}
