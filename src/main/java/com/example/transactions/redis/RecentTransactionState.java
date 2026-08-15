package com.example.transactions.redis;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record RecentTransactionState(
        long transactionsLastMinute,
        BigDecimal spendLastTenMinutes,
        BigDecimal averageRecentAmount,
        LastLocation lastLocation,
        boolean merchantCategorySeen,
        List<BigDecimal> recentAmounts
) {
}
