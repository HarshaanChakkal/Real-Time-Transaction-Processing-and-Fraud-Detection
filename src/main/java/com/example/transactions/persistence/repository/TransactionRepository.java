package com.example.transactions.persistence.repository;

import com.example.transactions.persistence.entity.TransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<TransactionEntity, UUID> {
    List<TransactionEntity> findTop100ByAccountIdOrderByOccurredAtDesc(UUID accountId);
}
