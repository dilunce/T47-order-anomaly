package com.t47.anomaly.enums;

import java.util.Map;
import java.util.Set;

/**
 * 订单状态机。
 *
 * <p>把"哪些状态能流转到哪些状态"固化在枚举里，
 * 业务层只调用 {@link #canTransitTo(OrderStatus)}，非法流转统一拒绝。</p>
 */
public enum OrderStatus {

    /** 已下单 */
    CREATED,
    /** AI 标注异常，待核实 */
    FLAGGED,
    /** 人工核实确认异常 */
    CONFIRMED,
    /** 已处理（退款/拦截/放行） */
    PROCESSED,
    /** 误报已驳回 */
    DISMISSED,
    /** 客户取消 */
    CANCELED,
    /** 已关闭 */
    CLOSED;

    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED = Map.of(
            CREATED, Set.of(FLAGGED, CANCELED),
            FLAGGED, Set.of(CONFIRMED, DISMISSED),
            CONFIRMED, Set.of(PROCESSED),
            PROCESSED, Set.of(CLOSED),
            DISMISSED, Set.of(CLOSED),
            CANCELED, Set.of(),
            CLOSED, Set.of()
    );

    public boolean canTransitTo(OrderStatus target) {
        return ALLOWED.getOrDefault(this, Set.of()).contains(target);
    }
}
