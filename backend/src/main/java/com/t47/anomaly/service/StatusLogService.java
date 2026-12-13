package com.t47.anomaly.service;

import com.t47.anomaly.enums.OrderStatus;

/**
 * 状态变更日志服务：每次流转都写一条 order_status_log。
 */
public interface StatusLogService {

    void record(Long orderId, OrderStatus from, OrderStatus to,
                Long operatorId, String operatorRole, String remark);
}
