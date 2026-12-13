package com.t47.anomaly.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 统计概览出参。
 */
@Data
public class OverviewVO {

    /** 订单总数 */
    private long totalOrders;

    /** 被 AI 标注为异常的订单数 */
    private long anomalyOrders;

    /** 待核实（FLAGGED） */
    private long pendingVerify;

    /** 已核实总数 */
    private long verifiedCount;

    /** 误报数 */
    private long falsePositive;

    /** 误报率（百分比，保留 2 位小数） */
    private BigDecimal misreportRate;

    /** 已处理 */
    private long processedCount;

    /** 已关闭 */
    private long closedCount;
}
