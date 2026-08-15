package com.example.transactions.fraud;

import com.example.transactions.kafka.TransactionSubmittedEvent;
import com.example.transactions.redis.RecentTransactionState;

public interface FraudRule {
    RuleResult evaluate(TransactionSubmittedEvent event, RecentTransactionState state);
}
