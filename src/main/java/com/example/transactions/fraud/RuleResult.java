package com.example.transactions.fraud;

public record RuleResult(String ruleName, int score, String description) {
    public boolean triggered() {
        return score > 0;
    }

    public static RuleResult notTriggered(String ruleName) {
        return new RuleResult(ruleName, 0, "Rule not triggered");
    }
}
