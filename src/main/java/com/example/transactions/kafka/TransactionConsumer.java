package com.example.transactions.kafka;

import com.example.transactions.fraud.FraudDecision;
import com.example.transactions.fraud.FraudDecisionService;
import com.example.transactions.fraud.FraudEngine;
import com.example.transactions.idempotency.IdempotencyService;
import com.example.transactions.transaction.TransactionValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class TransactionConsumer {
    private static final Logger log = LoggerFactory.getLogger(TransactionConsumer.class);

    private final IdempotencyService idempotencyService;
    private final TransactionValidator transactionValidator;
    private final FraudEngine fraudEngine;
    private final FraudDecisionService fraudDecisionService;
    private final KafkaTopics topics;
    private final String consumerGroup;

    public TransactionConsumer(IdempotencyService idempotencyService,
                               TransactionValidator transactionValidator,
                               FraudEngine fraudEngine,
                               FraudDecisionService fraudDecisionService,
                               KafkaTopics topics,
                               @Value("${spring.kafka.consumer.group-id}") String consumerGroup) {
        this.idempotencyService = idempotencyService;
        this.transactionValidator = transactionValidator;
        this.fraudEngine = fraudEngine;
        this.fraudDecisionService = fraudDecisionService;
        this.topics = topics;
        this.consumerGroup = consumerGroup;
    }

    @Transactional
    @KafkaListener(topics = "${app.kafka.raw-topic}", groupId = "${spring.kafka.consumer.group-id}")
    public void consume(TransactionSubmittedEvent event) {
        if (idempotencyService.alreadyProcessed(event.transactionId())) {
            log.info("Skipping duplicate transaction event {}", event.transactionId());
            return;
        }

        try {
            transactionValidator.validate(event)
                    .ifPresentOrElse(
                            reason -> fraudDecisionService.declineInvalid(event, reason),
                            () -> {
                                FraudDecision decision = fraudEngine.evaluate(event);
                                fraudDecisionService.persistAndPublish(event, decision);
                                fraudEngine.record(event);
                            }
                    );
            idempotencyService.markProcessed(event.transactionId(), topics.rawTopic(), consumerGroup);
        } catch (DataIntegrityViolationException duplicate) {
            log.info("Duplicate transaction side effect prevented for {}", event.transactionId());
        }
    }
}
