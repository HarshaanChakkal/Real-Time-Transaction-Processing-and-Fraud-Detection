package com.example.transactions.redis;

import java.math.BigDecimal;
import java.time.Instant;

public record LastLocation(BigDecimal latitude, BigDecimal longitude, String country, Instant timestamp) {
}
