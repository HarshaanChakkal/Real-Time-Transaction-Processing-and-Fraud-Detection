package com.example.transactions.fraud;

import com.example.transactions.alert.AlertSeverity;
import com.example.transactions.alert.AlertStatus;
import com.example.transactions.kafka.ProcessedTransactionEvent;
import com.example.transactions.kafka.TransactionProducer;
import com.example.transactions.kafka.TransactionSubmittedEvent;
import com.example.transactions.persistence.entity.FraudAlertEntity;
import com.example.transactions.persistence.entity.FraudDecisionEntity;
import com.example.transactions.persistence.entity.TransactionEntity;
import com.example.transactions.persistence.entity.TriggeredRuleEntity;
import com.example.transactions.persistence.repository.FraudAlertRepository;
import com.example.transactions.persistence.repository.FraudDecisionRepository;
import com.example.transactions.persistence.repository.TransactionRepository;
import com.example.transactions.transaction.model.TransactionStatus;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

@Service
public class FraudDecisionService {
    private final FraudDecisionRepository fraudDecisionRepository;
    private final FraudAlertRepository fraudAlertRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionProducer transactionProducer;
    private final Clock clock;

    public FraudDecisionService(FraudDecisionRepository fraudDecisionRepository,
                                FraudAlertRepository fraudAlertRepository,
                                TransactionRepository transactionRepository,
                                TransactionProducer transactionProducer,
                                Clock clock) {
        this.fraudDecisionRepository = fraudDecisionRepository;
        this.fraudAlertRepository = fraudAlertRepository;
        this.transactionRepository = transactionRepository;
        this.transactionProducer = transactionProducer;
        this.clock = clock;
    }

    public FraudDecisionEntity getByTransactionId(UUID transactionId) {
        return fraudDecisionRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new IllegalArgumentException("Decision not found yet: " + transactionId));
    }

    public void persistAndPublish(TransactionSubmittedEvent event, FraudDecision decision) {
        Instant now = Instant.now(clock);

        TransactionEntity transaction = transactionRepository.findById(event.transactionId())
                .orElseThrow(() -> new IllegalStateException("Transaction row missing: " + event.transactionId()));
        transaction.setStatus(TransactionStatus.valueOf(decision.status().name()));
        transaction.setUpdatedAt(now);
        transactionRepository.save(transaction);

        FraudDecisionEntity entity = new FraudDecisionEntity();
        entity.setDecisionId(UUID.randomUUID());
        entity.setTransactionId(event.transactionId());
        entity.setStatus(decision.status());
        entity.setRiskScore(decision.riskScore());
        entity.setExplanation(decision.explanation());
        entity.setCreatedAt(now);

        for (RuleResult rule : decision.triggeredRules()) {
            TriggeredRuleEntity triggeredRule = new TriggeredRuleEntity();
            triggeredRule.setRuleName(rule.ruleName());
            triggeredRule.setScore(rule.score());
            triggeredRule.setDescription(rule.description());
            entity.addTriggeredRule(triggeredRule);
        }
        fraudDecisionRepository.save(entity);

        if (decision.status() == DecisionStatus.FLAGGED || decision.status() == DecisionStatus.DECLINED) {
            fraudAlertRepository.save(toAlert(event, decision, now));
        }

        ProcessedTransactionEvent processed = new ProcessedTransactionEvent(
                event.transactionId(),
                event.accountId(),
                event.cardId(),
                decision.status(),
                decision.riskScore(),
                decision.triggeredRules().stream().map(RuleResult::ruleName).toList(),
                decision.explanation(),
                now
        );
        transactionProducer.publishProcessed(processed);
    }

    public void declineInvalid(TransactionSubmittedEvent event, String reason) {
        persistAndPublish(event, new FraudDecision(DecisionStatus.DECLINED, 100, java.util.List.of(
                new RuleResult("TRANSACTION_VALIDATION", 100, reason)
        ), reason));
    }

    private FraudAlertEntity toAlert(TransactionSubmittedEvent event, FraudDecision decision, Instant now) {
        FraudAlertEntity alert = new FraudAlertEntity();
        alert.setAlertId(UUID.randomUUID());
        alert.setTransactionId(event.transactionId());
        alert.setAccountId(event.accountId());
        alert.setCardId(event.cardId());
        alert.setSeverity(decision.status() == DecisionStatus.DECLINED ? AlertSeverity.CRITICAL : AlertSeverity.HIGH);
        alert.setStatus(AlertStatus.OPEN);
        alert.setReason(decision.explanation());
        alert.setCreatedAt(now);
        return alert;
    }
}
