package com.example.transactions.redis;

import com.example.transactions.kafka.TransactionSubmittedEvent;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Component
public class RedisTransactionStateStore implements TransactionStateStore {
    private static final Duration RETENTION = Duration.ofHours(24);
    private final StringRedisTemplate redis;

    public RedisTransactionStateStore(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public RecentTransactionState loadState(TransactionSubmittedEvent event) {
        UUID cardId = event.cardId();
        long now = event.timestamp().toEpochMilli();
        long oneMinuteAgo = now - Duration.ofMinutes(1).toMillis();
        long tenMinutesAgo = now - Duration.ofMinutes(10).toMillis();

        long transactionsLastMinute = redis.opsForZSet()
                .count(RedisKeys.recentTransactions(cardId), oneMinuteAgo, now);

        BigDecimal spendLastTenMinutes = sumZSetAmounts(RedisKeys.rollingSpend(cardId), tenMinutesAgo, now);
        List<BigDecimal> recentAmounts = readRecentAmounts(cardId);
        BigDecimal averageRecentAmount = average(recentAmounts);
        LastLocation lastLocation = readLastLocation(cardId);
        Boolean seen = redis.opsForSet().isMember(RedisKeys.merchantCategories(cardId), event.merchantCategory());

        return new RecentTransactionState(
                transactionsLastMinute,
                spendLastTenMinutes,
                averageRecentAmount,
                lastLocation,
                Boolean.TRUE.equals(seen),
                recentAmounts
        );
    }

    @Override
    public void record(TransactionSubmittedEvent event) {
        UUID cardId = event.cardId();
        long score = event.timestamp().toEpochMilli();
        redis.opsForZSet().add(RedisKeys.recentTransactions(cardId), event.transactionId().toString(), score);
        redis.opsForZSet().add(RedisKeys.rollingSpend(cardId), event.transactionId() + ":" + event.amount(), score);
        redis.opsForZSet().add(RedisKeys.recentAmounts(cardId), event.transactionId() + ":" + event.amount(), score);
        redis.opsForSet().add(RedisKeys.merchantCategories(cardId), event.merchantCategory());

        if (event.latitude() != null && event.longitude() != null) {
            redis.opsForHash().putAll(RedisKeys.lastLocation(cardId), Map.of(
                    "latitude", event.latitude().toPlainString(),
                    "longitude", event.longitude().toPlainString(),
                    "country", event.country(),
                    "timestamp", event.timestamp().toString()
            ));
        }

        expireAll(cardId);
        cleanupOldEntries(cardId, score - RETENTION.toMillis());
    }

    private BigDecimal sumZSetAmounts(String key, long min, long max) {
        Set<String> members = redis.opsForZSet().rangeByScore(key, min, max);
        if (members == null) {
            return BigDecimal.ZERO;
        }
        return members.stream()
                .map(this::amountFromMember)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private List<BigDecimal> readRecentAmounts(UUID cardId) {
        Set<String> members = redis.opsForZSet().reverseRange(RedisKeys.recentAmounts(cardId), 0, 19);
        if (members == null) {
            return List.of();
        }
        return members.stream().map(this::amountFromMember).filter(Objects::nonNull).toList();
    }

    private BigDecimal amountFromMember(String member) {
        int index = member.lastIndexOf(':');
        if (index < 0 || index == member.length() - 1) {
            return null;
        }
        return new BigDecimal(member.substring(index + 1));
    }

    private BigDecimal average(List<BigDecimal> values) {
        if (values.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal sum = values.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(values.size()), 4, java.math.RoundingMode.HALF_UP);
    }

    private LastLocation readLastLocation(UUID cardId) {
        Map<Object, Object> values = redis.opsForHash().entries(RedisKeys.lastLocation(cardId));
        if (values.isEmpty()) {
            return null;
        }
        return new LastLocation(
                new BigDecimal(values.get("latitude").toString()),
                new BigDecimal(values.get("longitude").toString()),
                values.get("country").toString(),
                Instant.parse(values.get("timestamp").toString())
        );
    }

    private void expireAll(UUID cardId) {
        redis.expire(RedisKeys.recentTransactions(cardId), RETENTION);
        redis.expire(RedisKeys.rollingSpend(cardId), RETENTION);
        redis.expire(RedisKeys.recentAmounts(cardId), RETENTION);
        redis.expire(RedisKeys.merchantCategories(cardId), RETENTION);
        redis.expire(RedisKeys.lastLocation(cardId), RETENTION);
    }

    private void cleanupOldEntries(UUID cardId, long minScore) {
        redis.opsForZSet().removeRangeByScore(RedisKeys.recentTransactions(cardId), 0, minScore);
        redis.opsForZSet().removeRangeByScore(RedisKeys.rollingSpend(cardId), 0, minScore);
        redis.opsForZSet().removeRangeByScore(RedisKeys.recentAmounts(cardId), 0, minScore);
    }
}
