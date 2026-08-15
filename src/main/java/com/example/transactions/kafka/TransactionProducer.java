package com.example.transactions.kafka;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class TransactionProducer {
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final KafkaTopics topics;

    public TransactionProducer(KafkaTemplate<String, Object> kafkaTemplate, KafkaTopics topics) {
        this.kafkaTemplate = kafkaTemplate;
        this.topics = topics;
    }

    public void publishRaw(TransactionSubmittedEvent event) {
        kafkaTemplate.send(topics.rawTopic(), event.cardId().toString(), event);
    }

    public void publishProcessed(ProcessedTransactionEvent event) {
        kafkaTemplate.send(topics.processedTopic(), event.cardId().toString(), event);
        if (event.status().name().equals("FLAGGED") || event.status().name().equals("DECLINED")) {
            kafkaTemplate.send(topics.flaggedTopic(), event.cardId().toString(), event);
        }
    }
}
