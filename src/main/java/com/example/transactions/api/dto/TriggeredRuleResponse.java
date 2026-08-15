package com.example.transactions.api.dto;

import com.example.transactions.persistence.entity.TriggeredRuleEntity;

public record TriggeredRuleResponse(String ruleName, int score, String description) {
    public static TriggeredRuleResponse from(TriggeredRuleEntity entity) {
        return new TriggeredRuleResponse(entity.getRuleName(), entity.getScore(), entity.getDescription());
    }
}
