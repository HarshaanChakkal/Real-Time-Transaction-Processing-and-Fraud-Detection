package com.example.transactions.redis;

import com.example.transactions.kafka.TransactionSubmittedEvent;

public interface TransactionStateStore {
    RecentTransactionState loadState(TransactionSubmittedEvent event);

    void record(TransactionSubmittedEvent event);
}
