package com.example.transactions.persistence.repository;

import com.example.transactions.persistence.entity.ProcessedMessageEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProcessedMessageRepository extends JpaRepository<ProcessedMessageEntity, UUID> {
    boolean existsByTransactionId(UUID transactionId);

    Optional<ProcessedMessageEntity> findByTransactionId(UUID transactionId);
}
