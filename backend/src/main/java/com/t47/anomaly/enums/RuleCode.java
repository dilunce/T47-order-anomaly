package com.t47.anomaly.enums;

import lombok.Getter;

/**
 * AI 异常识别规则编码。
 */
@Getter
public enum RuleCode {

    R1_AMOUNT("金额异常"),
    R2_ADDRESS("收货地址异常"),
    R3_FREQUENCY("下单频率异常"),
    R4_CONTACT("收货信息不一致"),
    R5_LOGIC("订单逻辑异常");

    private final String ruleName;

    RuleCode(String ruleName) {
        this.ruleName = ruleName;
    }
}
