package com.example.transactions.transaction;

import com.example.transactions.api.dto.SubmitTransactionRequest;
import com.example.transactions.kafka.TransactionProducer;
import com.example.transactions.kafka.TransactionSubmittedEvent;
import com.example.transactions.persistence.entity.TransactionEntity;
import com.example.transactions.persistence.repository.TransactionRepository;
import com.example.transactions.transaction.model.TransactionStatus;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

@Service
public class TransactionCommandService {
    private final TransactionRepository transactionRepository;
    private final TransactionProducer transactionProducer;
    private final Clock clock;

    public TransactionCommandService(TransactionRepository transactionRepository,
                                     TransactionProducer transactionProducer,
                                     Clock clock) {
        this.transactionRepository = transactionRepository;
        this.transactionProducer = transactionProducer;
        this.clock = clock;
    }

    @Transactional
    public UUID submit(SubmitTransactionRequest request) {
        UUID transactionId = request.transactionId() == null ? UUID.randomUUID() : request.transactionId();
        if (transactionRepository.existsById(transactionId)) {
            return transactionId;
        }

        Instant now = Instant.now(clock);
        Instant occurredAt = request.timestamp() == null ? now : request.timestamp();
        TransactionEntity entity = new TransactionEntity();
        entity.setTransactionId(transactionId);
        entity.setAccountId(request.accountId());
        entity.setCardId(request.cardId());
        entity.setMerchantId(request.merchantId());
        entity.setMerchantCategory(request.merchantCategory());
        entity.setAmount(request.amount());
        entity.setOccurredAt(occurredAt);
        entity.setLatitude(request.latitude());
        entity.setLongitude(request.longitude());
        entity.setCountry(request.country());
        entity.setTransactionType(request.transactionType());
        entity.setTransactionChannel(request.transactionChannel());
        entity.setStatus(TransactionStatus.RECEIVED);
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);

        try {
            transactionRepository.saveAndFlush(entity);
        } catch (DataIntegrityViolationException duplicate) {
            return transactionId;
        }

        transactionProducer.publishRaw(toEvent(entity));
        return transactionId;
    }

    private TransactionSubmittedEvent toEvent(TransactionEntity entity) {
        return new TransactionSubmittedEvent(
                entity.getTransactionId(),
                entity.getAccountId(),
                entity.getCardId(),
                entity.getMerchantId(),
                entity.getMerchantCategory(),
                entity.getAmount(),
                entity.getOccurredAt(),
                entity.getLatitude(),
                entity.getLongitude(),
                entity.getCountry(),
                entity.getTransactionType(),
                entity.getTransactionChannel()
        );
    }
}
