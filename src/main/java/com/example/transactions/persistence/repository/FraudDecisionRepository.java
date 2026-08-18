package com.example.transactions.persistence.repository;

import com.example.transactions.persistence.entity.FraudDecisionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.Optional;
import java.util.UUID;

public interface FraudDecisionRepository extends JpaRepository<FraudDecisionEntity, UUID> {
    @EntityGraph(attributePaths = "triggeredRules")
    Optional<FraudDecisionEntity> findByTransactionId(UUID transactionId);
}
