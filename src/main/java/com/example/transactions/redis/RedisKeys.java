package com.example.transactions.redis;

import java.util.UUID;

public final class RedisKeys {
    private RedisKeys() {
    }

    public static String recentTransactions(UUID cardId) {
        return "card:%s:recent-transactions".formatted(cardId);
    }

    public static String rollingSpend(UUID cardId) {
        return "card:%s:rolling-spend".formatted(cardId);
    }

    public static String lastLocation(UUID cardId) {
        return "card:%s:last-location".formatted(cardId);
    }

    public static String merchantCategories(UUID cardId) {
        return "card:%s:merchant-categories".formatted(cardId);
    }

    public static String recentAmounts(UUID cardId) {
        return "card:%s:recent-amounts".formatted(cardId);
    }
}
