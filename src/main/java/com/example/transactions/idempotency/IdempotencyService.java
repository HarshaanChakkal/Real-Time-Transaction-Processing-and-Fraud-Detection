package com.example.transactions.idempotency;

import com.example.transactions.persistence.entity.ProcessedMessageEntity;
import com.example.transactions.persistence.repository.ProcessedMessageRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

@Service
public class IdempotencyService {
    private final ProcessedMessageRepository processedMessageRepository;
    private final Clock clock;

    public IdempotencyService(ProcessedMessageRepository processedMessageRepository, Clock clock) {
        this.processedMessageRepository = processedMessageRepository;
        this.clock = clock;
    }

    public boolean alreadyProcessed(UUID transactionId) {
        return processedMessageRepository.existsByTransactionId(transactionId);
    }

    public void markProcessed(UUID transactionId, String topic, String consumerGroup) {
        ProcessedMessageEntity entity = new ProcessedMessageEntity();
        entity.setMessageId(UUID.randomUUID());
        entity.setTransactionId(transactionId);
        entity.setTopic(topic);
        entity.setConsumerGroup(consumerGroup);
        entity.setProcessedAt(Instant.now(clock));
        processedMessageRepository.save(entity);
    }
}
