package com.example.transactions.config;

import com.example.transactions.kafka.KafkaTopics;
import com.example.transactions.kafka.TransactionFailedEvent;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.ConsumerRecordRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

import java.time.Instant;
import java.util.UUID;

@Configuration
@EnableConfigurationProperties(KafkaTopics.class)
public class KafkaConfig {
    @Bean
    NewTopic rawTopic(KafkaTopics topics) {
        return TopicBuilder.name(topics.rawTopic()).partitions(6).replicas(1).build();
    }

    @Bean
    NewTopic processedTopic(KafkaTopics topics) {
        return TopicBuilder.name(topics.processedTopic()).partitions(6).replicas(1).build();
    }

    @Bean
    NewTopic flaggedTopic(KafkaTopics topics) {
        return TopicBuilder.name(topics.flaggedTopic()).partitions(6).replicas(1).build();
    }

    @Bean
    NewTopic dlqTopic(KafkaTopics topics) {
        return TopicBuilder.name(topics.dlqTopic()).partitions(6).replicas(1).build();
    }

    @Bean
    DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<String, Object> kafkaTemplate, KafkaTopics topics) {
        ConsumerRecordRecoverer recoverer = (record, ex) -> {
            Object payload = record.value();
            UUID transactionId = payload instanceof com.example.transactions.kafka.TransactionSubmittedEvent event
                    ? event.transactionId()
                    : null;
            TransactionFailedEvent failed = new TransactionFailedEvent(
                    record.topic(),
                    record.partition(),
                    record.offset(),
                    transactionId,
                    ex.getClass().getSimpleName(),
                    ex.getMessage(),
                    Instant.now(),
                    payload
            );
            kafkaTemplate.send(topics.dlqTopic(), (String) record.key(), failed);
        };
        return new DefaultErrorHandler(recoverer, new FixedBackOff(1_000L, 3L));
    }
}
