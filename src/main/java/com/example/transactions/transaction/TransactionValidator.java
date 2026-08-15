package com.example.transactions.transaction;

import com.example.transactions.kafka.TransactionSubmittedEvent;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;

@Component
public class TransactionValidator {
    public Optional<String> validate(TransactionSubmittedEvent event) {
        if (event.amount() == null || event.amount().compareTo(BigDecimal.ZERO) <= 0) {
            return Optional.of("Transaction amount must be positive.");
        }
        if (event.country() == null || event.country().length() != 2) {
            return Optional.of("Country must be a two-character ISO code.");
        }
        if (event.latitude() != null && event.latitude().abs().compareTo(new BigDecimal("90")) > 0) {
            return Optional.of("Latitude is outside the valid range.");
        }
        if (event.longitude() != null && event.longitude().abs().compareTo(new BigDecimal("180")) > 0) {
            return Optional.of("Longitude is outside the valid range.");
        }
        return Optional.empty();
    }
}
