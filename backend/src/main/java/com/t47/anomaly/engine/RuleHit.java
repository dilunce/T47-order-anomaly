package com.t47.anomaly.engine;

import com.t47.anomaly.enums.RuleCode;

/**
 * 单条规则的命中结果。
 *
 * @param ruleCode 规则编码
 * @param score    该规则给出的风险分 0-100
 * @param reason   命中理由（可解释性，写入 ai_anomaly_result.reason）
 */
public record RuleHit(RuleCode ruleCode, int score, String reason) {
}
