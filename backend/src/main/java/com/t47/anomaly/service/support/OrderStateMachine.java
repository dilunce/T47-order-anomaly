package com.t47.anomaly.service.support;

import com.t47.anomaly.common.BizException;
import com.t47.anomaly.common.ResultCode;
import com.t47.anomaly.enums.OrderStatus;

/**
 * 订单状态机校验工具。
 *
 * <p>所有状态变更前都调用一次，非法流转（如 CLOSED → CONFIRMED）直接抛业务异常，
 * 返回 HTTP 409 + 明确提示。</p>
 */
public final class OrderStateMachine {

    private OrderStateMachine() {
    }

    public static void assertCanTransit(OrderStatus from, OrderStatus to) {
        if (!from.canTransitTo(to)) {
            throw new BizException(ResultCode.ILLEGAL_STATUS,
                    "订单状态不允许从 " + from + " 变更为 " + to);
        }
    }
}
