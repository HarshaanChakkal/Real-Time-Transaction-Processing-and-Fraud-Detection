package com.example.transactions.persistence.repository;

import com.example.transactions.persistence.entity.FraudDecisionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface FraudDecisionRepository extends JpaRepository<FraudDecisionEntity, UUID> {
    Optional<FraudDecisionEntity> findByTransactionId(UUID transactionId);
}
