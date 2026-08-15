# Real-time transaction processing and fraud detection

Production-style backend project for demonstrating event-driven transaction ingestion, real-time processing, Kafka-based workflows, Redis-backed state management, PostgreSQL persistence, idempotency, retry handling, fault tolerance, and testable distributed-system behavior.

## Project goal

This project is primarily a real-time transaction processing platform. Fraud detection is the domain use case used to demonstrate stateful stream processing, rolling-window decisions, duplicate-event protection, and operational reliability.

The system should be realistic for one backend engineer to build and explain in interviews. It should avoid unnecessary microservices while still showing professional architecture and production-minded tradeoffs.

## Core flow

```text
Transaction API / Generator
        |
        v
      Kafka
        |
        v
Transaction Processor
        |
        v
Validation + Deduplication
        |
        v
Redis-backed Fraud Detection
        |
        v
APPROVED / FLAGGED / DECLINED
        |
        v
Kafka Events
        |
        v
PostgreSQL + Fraud Alerts
```

## Technology stack

- Java
- Spring Boot
- Apache Kafka
- Redis
- PostgreSQL
- Docker
- Flyway
- JUnit
- Testcontainers

## Proposed repository structure

```text
real-time-fraud-platform/
  docker-compose.yml
  README.md
  pom.xml

  src/main/java/com/example/transactions/
    TransactionPlatformApplication.java

    api/
      TransactionController.java
      AlertController.java
      dto/

    transaction/
      TransactionCommandService.java
      TransactionQueryService.java
      TransactionValidator.java
      model/

    kafka/
      TransactionProducer.java
      TransactionConsumer.java
      ProcessedTransactionProducer.java
      KafkaTopics.java
      KafkaErrorHandlingConfig.java

    fraud/
      FraudEngine.java
      FraudRule.java
      FraudEvaluationContext.java
      FraudDecisionService.java
      rules/
        VelocityRule.java
        RollingSpendRule.java
        ImpossibleTravelRule.java
        LargeAmountAnomalyRule.java
        MerchantCategoryAnomalyRule.java

    redis/
      RedisTransactionStateStore.java
      RedisKeys.java

    persistence/
      entity/
      repository/

    idempotency/
      IdempotencyService.java
      ProcessedMessageRepository.java

    alert/
      FraudAlertService.java

    generator/
      TransactionGeneratorRunner.java
      TransactionScenario.java

    config/
      KafkaConfig.java
      RedisConfig.java
      ClockConfig.java

  src/main/resources/
    application.yml
    db/migration/
      V1__init_schema.sql
      V2__indexes.sql

  src/test/java/com/example/transactions/
    fraud/
    kafka/
    redis/
    persistence/
    idempotency/
    integration/

  load-test/
    k6/
      transaction-load-test.js
    scenarios/
      normal.json
      burst.json
      fraud-patterns.json
```

## Kafka design

Topics:

- `transactions.raw`
- `transactions.processed`
- `transactions.flagged`
- `transactions.dlq`

Message key:

- `cardId`

Using `cardId` keeps all events for a card on the same Kafka partition, preserving useful ordering for velocity checks, rolling spend windows, merchant/category behavior, and impossible travel detection.

Kafka is used for asynchronous ingestion, buffering, replayability, consumer groups, partition-based ordering, and realistic failure recovery.

## Redis usage

Redis stores recent, mutable state needed by fraud rules:

- `card:{cardId}:recent-transactions`
- `card:{cardId}:rolling-spend:{window}`
- `card:{cardId}:last-location`
- `card:{cardId}:merchant-categories`
- `card:{cardId}:recent-amounts`
- `transaction:{transactionId}:processing-lock`

Recommended Redis structures:

- Sorted sets for rolling time windows.
- Hashes for latest card/account state.
- Sets for recently seen merchant categories.
- Short-TTL keys for processing locks and duplicate protection.

Redis is used because fraud rules need low-latency access to recent transactional state. PostgreSQL remains the durable source of truth.

## PostgreSQL schema

Core tables:

- `transactions`
- `fraud_decisions`
- `triggered_rules`
- `fraud_alerts`
- `processed_messages`

Important constraints:

- `transactions.transaction_id` is unique.
- `fraud_decisions.transaction_id` is unique.
- `fraud_alerts.transaction_id` is unique.
- `processed_messages.transaction_id` is unique.

Important indexes:

- `transactions(account_id, timestamp desc)`
- `transactions(card_id, timestamp desc)`
- `fraud_alerts(status, created_at desc)`
- `fraud_decisions(status, created_at desc)`

Flyway should own all schema creation and migrations.

## Transaction lifecycle

1. Client or simulator submits a transaction to `POST /api/v1/transactions`.
2. API performs request-shape validation.
3. API writes an initial transaction row with status `RECEIVED`.
4. API publishes `TransactionSubmittedEvent` to `transactions.raw`.
5. API returns quickly with the transaction ID and `RECEIVED` status.
6. Kafka consumer receives the event.
7. Processor checks idempotency using `transactionId`.
8. Processor performs deeper transaction validation.
9. Fraud engine loads recent card/account state from Redis.
10. Fraud rules run independently.
11. Fraud engine produces `APPROVED`, `FLAGGED`, or `DECLINED`.
12. Processor persists the decision, triggered rules, and alert if applicable.
13. Processor updates Redis state for future decisions.
14. Processor publishes to `transactions.processed`.
15. If flagged or declined, processor also publishes to `transactions.flagged`.

Eventual consistency is acceptable because submission and decisioning are separate stages. Clients can query the transaction decision after submission.

## Idempotency and retry strategy

Idempotency is based on `transactionId`.

Processing strategy:

1. Check `processed_messages` for the transaction ID.
2. If already processed, acknowledge the Kafka message and skip writes.
3. If not processed, run validation and fraud detection.
4. Persist transaction status, decision, triggered rules, alert if needed, and processed-message record.
5. Commit database transaction.
6. Acknowledge Kafka offset.

If Kafka redelivers a message, unique database constraints prevent duplicate decisions, alerts, and processed-message records.

Retry strategy:

- Transient failures retry with backoff.
- Poison messages go to `transactions.dlq`.
- Duplicate messages are treated as successful no-op processing.

DLQ events should include original topic, partition, offset, transaction ID, error type, error message, failure time, and original payload.

## Ordering and concurrency

The system should not require global ordering.

Ordering guarantee:

```text
Same cardId -> same Kafka partition -> ordered processing
Different cardIds -> concurrent processing
```

This allows scalable processing while preserving the ordering needed by fraud rules for a single card.

## Current implementation

The project now includes a Spring Boot backend, Kafka topics and producers/consumers, Redis-backed fraud state, PostgreSQL persistence with Flyway migrations, Docker Compose infrastructure, a transaction simulator, k6 load-test script, and focused unit tests. See QUICKSTART.md for local run and sample-data instructions.
