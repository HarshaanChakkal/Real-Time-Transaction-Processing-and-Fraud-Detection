package com.example.transactions.persistence.entity;

import com.example.transactions.fraud.DecisionStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "fraud_decisions")
public class FraudDecisionEntity {
    @Id
    private UUID decisionId;
    private UUID transactionId;
    @Enumerated(EnumType.STRING)
    private DecisionStatus status;
    private int riskScore;
    private String explanation;
    private Instant createdAt;
    @OneToMany(mappedBy = "decision", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TriggeredRuleEntity> triggeredRules = new ArrayList<>();

    public UUID getDecisionId() {
        return decisionId;
    }

    public void setDecisionId(UUID decisionId) {
        this.decisionId = decisionId;
    }

    public UUID getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(UUID transactionId) {
        this.transactionId = transactionId;
    }

    public DecisionStatus getStatus() {
        return status;
    }

    public void setStatus(DecisionStatus status) {
        this.status = status;
    }

    public int getRiskScore() {
        return riskScore;
    }

    public void setRiskScore(int riskScore) {
        this.riskScore = riskScore;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public List<TriggeredRuleEntity> getTriggeredRules() {
        return triggeredRules;
    }

    public void addTriggeredRule(TriggeredRuleEntity rule) {
        rule.setDecision(this);
        triggeredRules.add(rule);
    }
}
