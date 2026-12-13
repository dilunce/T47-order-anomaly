package com.t47.anomaly.enums;

/**
 * 风险等级。
 */
public enum RiskLevel {
    HIGH, MEDIUM, LOW;

    public static RiskLevel of(int score) {
        if (score >= 80) {
            return HIGH;
        }
        if (score >= 60) {
            return MEDIUM;
        }
        return LOW;
    }
}
