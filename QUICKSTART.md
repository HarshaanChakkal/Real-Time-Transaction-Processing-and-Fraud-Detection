# Quickstart

## Prerequisites

Install these locally:

- Java 21 or newer
- Maven
- Docker Desktop

Optional:

- k6, if you want to run the load test outside Docker

## Start infrastructure

```bash
docker compose up -d postgres redis kafka
```

## Run the application

```bash
mvn spring-boot:run
```

The API starts on:

```text
http://localhost:8080
```

Health check:

```bash
curl http://localhost:8080/actuator/health
```

## Submit a normal transaction

```bash
curl -i -X POST http://localhost:8080/api/v1/transactions \
  -H 'Content-Type: application/json' \
  -d '{
    "transactionId": "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1",
    "accountId": "11111111-1111-1111-1111-111111111111",
    "cardId": "22222222-2222-2222-2222-222222222222",
    "merchantId": "33333333-3333-3333-3333-333333333333",
    "merchantCategory": "GROCERY",
    "amount": "42.50",
    "timestamp": "2026-08-15T18:00:00Z",
    "latitude": 40.7128,
    "longitude": -74.0060,
    "country": "US",
    "transactionType": "PURCHASE",
    "transactionChannel": "ONLINE"
  }'
```

## Query the transaction and decision

Kafka processing is asynchronous, so wait a second after submitting.

```bash
curl http://localhost:8080/api/v1/transactions/aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1
curl http://localhost:8080/api/v1/transactions/aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1/decision
```

## Trigger velocity fraud

Submit several transactions quickly with the same `cardId`.

```bash
for i in 1 2 3 4 5 6; do
  curl -s -X POST http://localhost:8080/api/v1/transactions \
    -H 'Content-Type: application/json' \
    -d "{
      \"transactionId\": \"aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaab$i\",
      \"accountId\": \"11111111-1111-1111-1111-111111111111\",
      \"cardId\": \"22222222-2222-2222-2222-222222222222\",
      \"merchantId\": \"33333333-3333-3333-3333-33333333333$i\",
      \"merchantCategory\": \"GROCERY\",
      \"amount\": \"25.00\",
      \"timestamp\": \"2026-08-15T18:01:0${i}Z\",
      \"latitude\": 40.7128,
      \"longitude\": -74.0060,
      \"country\": \"US\",
      \"transactionType\": \"PURCHASE\",
      \"transactionChannel\": \"ONLINE\"
    }"
done
```

Check alerts:

```bash
curl http://localhost:8080/api/v1/alerts
```

## Trigger impossible travel

```bash
curl -s -X POST http://localhost:8080/api/v1/transactions \
  -H 'Content-Type: application/json' \
  -d '{
    "transactionId": "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaac1",
    "accountId": "11111111-1111-1111-1111-111111111111",
    "cardId": "99999999-9999-9999-9999-999999999999",
    "merchantId": "33333333-3333-3333-3333-333333333333",
    "merchantCategory": "GROCERY",
    "amount": "80.00",
    "timestamp": "2026-08-15T18:05:00Z",
    "latitude": 40.7128,
    "longitude": -74.0060,
    "country": "US",
    "transactionType": "PURCHASE",
    "transactionChannel": "ONLINE"
  }'

curl -s -X POST http://localhost:8080/api/v1/transactions \
  -H 'Content-Type: application/json' \
  -d '{
    "transactionId": "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaac2",
    "accountId": "11111111-1111-1111-1111-111111111111",
    "cardId": "99999999-9999-9999-9999-999999999999",
    "merchantId": "44444444-4444-4444-4444-444444444444",
    "merchantCategory": "GROCERY",
    "amount": "90.00",
    "timestamp": "2026-08-15T18:20:00Z",
    "latitude": 35.6762,
    "longitude": 139.6503,
    "country": "JP",
    "transactionType": "PURCHASE",
    "transactionChannel": "ONLINE"
  }'
```

## Test duplicate idempotency

Submit the same transaction twice:

```bash
curl -s -X POST http://localhost:8080/api/v1/transactions \
  -H 'Content-Type: application/json' \
  -d '{
    "transactionId": "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaad1",
    "accountId": "11111111-1111-1111-1111-111111111111",
    "cardId": "22222222-2222-2222-2222-222222222222",
    "merchantId": "33333333-3333-3333-3333-333333333333",
    "merchantCategory": "GROCERY",
    "amount": "15.00",
    "timestamp": "2026-08-15T18:30:00Z",
    "latitude": 40.7128,
    "longitude": -74.0060,
    "country": "US",
    "transactionType": "PURCHASE",
    "transactionChannel": "ONLINE"
  }'

curl -s -X POST http://localhost:8080/api/v1/transactions \
  -H 'Content-Type: application/json' \
  -d '{
    "transactionId": "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaad1",
    "accountId": "11111111-1111-1111-1111-111111111111",
    "cardId": "22222222-2222-2222-2222-222222222222",
    "merchantId": "33333333-3333-3333-3333-333333333333",
    "merchantCategory": "GROCERY",
    "amount": "15.00",
    "timestamp": "2026-08-15T18:30:00Z",
    "latitude": 40.7128,
    "longitude": -74.0060,
    "country": "US",
    "transactionType": "PURCHASE",
    "transactionChannel": "ONLINE"
  }'
```

Only one transaction row and one decision row should exist because `transaction_id` is unique and the consumer records processed messages.

## Run simulator scenarios

```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--app.generator.enabled=true --scenario=NORMAL --tps=5 --seconds=20"
mvn spring-boot:run -Dspring-boot.run.arguments="--app.generator.enabled=true --scenario=FRAUD_HIGH_SPEND --tps=5 --seconds=20"
mvn spring-boot:run -Dspring-boot.run.arguments="--app.generator.enabled=true --scenario=FRAUD_IMPOSSIBLE_TRAVEL --tps=2 --seconds=20"
mvn spring-boot:run -Dspring-boot.run.arguments="--app.generator.enabled=true --scenario=DUPLICATES --tps=5 --seconds=20"
```

## Run unit tests

```bash
mvn test
```

## Run load test

With Docker:

```bash
TPS=25 DURATION=1m docker compose --profile load-test run --rm k6
```

With local k6:

```bash
TPS=25 DURATION=1m k6 run load-test/k6/transaction-load-test.js
```

Use k6 output for real measured throughput, average latency, p95, p99, and error rate. Do not put invented benchmark numbers in the resume; run the benchmark on your machine and report the measured results.
