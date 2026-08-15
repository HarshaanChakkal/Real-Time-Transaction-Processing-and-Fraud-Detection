package com.example.transactions.kafka;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.kafka")
public record KafkaTopics(
        String rawTopic,
        String processedTopic,
        String flaggedTopic,
        String dlqTopic
) {
}
