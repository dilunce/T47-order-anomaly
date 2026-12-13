package com.t47.anomaly.enums;

/**
 * 订单处理动作。
 */
public enum HandleAction {
    /** 退款 */
    REFUND,
    /** 拦截发货 */
    BLOCK,
    /** 放行 */
    RELEASE
}
