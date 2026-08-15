package com.example.transactions.transaction;

import com.example.transactions.persistence.entity.TransactionEntity;
import com.example.transactions.persistence.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class TransactionQueryService {
    private final TransactionRepository transactionRepository;

    public TransactionQueryService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public TransactionEntity get(UUID transactionId) {
        return transactionRepository.findById(transactionId)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found: " + transactionId));
    }

    public List<TransactionEntity> getAccountTransactions(UUID accountId) {
        return transactionRepository.findTop100ByAccountIdOrderByOccurredAtDesc(accountId);
    }
}
