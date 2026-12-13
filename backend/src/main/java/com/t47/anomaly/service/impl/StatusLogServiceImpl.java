package com.t47.anomaly.service.impl;

import com.t47.anomaly.entity.OrderStatusLog;
import com.t47.anomaly.enums.OrderStatus;
import com.t47.anomaly.mapper.OrderStatusLogMapper;
import com.t47.anomaly.service.StatusLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 状态日志服务实现。
 */
@Service
@RequiredArgsConstructor
public class StatusLogServiceImpl implements StatusLogService {

    private final OrderStatusLogMapper logMapper;

    @Override
    public void record(Long orderId, OrderStatus from, OrderStatus to,
                       Long operatorId, String operatorRole, String remark) {
        OrderStatusLog log = new OrderStatusLog();
        log.setOrderId(orderId);
        log.setFromStatus(from == null ? null : from.name());
        log.setToStatus(to.name());
        log.setOperatorId(operatorId);
        log.setOperatorRole(operatorRole);
        log.setRemark(remark);
        log.setCreatedAt(LocalDateTime.now());
        logMapper.insert(log);
    }
}
