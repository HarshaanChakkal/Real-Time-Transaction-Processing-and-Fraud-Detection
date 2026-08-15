package com.example.transactions.fraud;

import com.example.transactions.kafka.TransactionSubmittedEvent;
import com.example.transactions.redis.LastLocation;
import com.example.transactions.redis.RecentTransactionState;
import com.example.transactions.transaction.model.TransactionChannel;
import com.example.transactions.transaction.model.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

final class FraudRuleTestSupport {
    private FraudRuleTestSupport() {
    }

    static TransactionSubmittedEvent event(BigDecimal amount, Instant timestamp, BigDecimal latitude, BigDecimal longitude, String category) {
        return new TransactionSubmittedEvent(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                category,
                amount,
                timestamp,
                latitude,
                longitude,
                "US",
                TransactionType.PURCHASE,
                TransactionChannel.ONLINE
        );
    }

    static RecentTransactionState state(long count, BigDecimal spend, BigDecimal average, LastLocation lastLocation, boolean seen) {
        return new RecentTransactionState(count, spend, average, lastLocation, seen, List.of(new BigDecimal("20"), new BigDecimal("30"), new BigDecimal("40")));
    }
}
