package com.t47.anomaly.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class RuleStatVO {

    private String ruleCode;

    private String ruleName;

    /** 命中次数 */
    private Long hitCount;

    /** 平均分 */
    private BigDecimal avgScore;
}
