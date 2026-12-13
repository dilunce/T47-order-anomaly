package com.t47.anomaly.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.t47.anomaly.auth.CurrentUser;
import com.t47.anomaly.common.BizException;
import com.t47.anomaly.common.ResultCode;
import com.t47.anomaly.dto.CloseDTO;
import com.t47.anomaly.dto.HandleDTO;
import com.t47.anomaly.entity.BizOrder;
import com.t47.anomaly.entity.OrderHandleRecord;
import com.t47.anomaly.enums.HandleAction;
import com.t47.anomaly.enums.OrderStatus;
import com.t47.anomaly.enums.RoleCode;
import com.t47.anomaly.mapper.OrderHandleRecordMapper;
import com.t47.anomaly.mapper.OrderMapper;
import com.t47.anomaly.service.HandleService;
import com.t47.anomaly.service.StatusLogService;
import com.t47.anomaly.service.support.OrderStateMachine;
import com.t47.anomaly.vo.HandleRecordVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单处理与关闭服务实现。
 */
@Service
@RequiredArgsConstructor
public class HandleServiceImpl implements HandleService {

    private final OrderMapper orderMapper;
    private final OrderHandleRecordMapper handleMapper;
    private final StatusLogService statusLogService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(Long orderId, HandleDTO dto) {
        BizOrder order = requireOrder(orderId);
        OrderStatus from = OrderStatus.valueOf(order.getStatus());
        OrderStateMachine.assertCanTransit(from, OrderStatus.PROCESSED);

        HandleAction action;
        try {
            action = HandleAction.valueOf(dto.getAction());
        } catch (IllegalArgumentException e) {
            throw new BizException(ResultCode.PARAM_ERROR, "处理动作不合法：" + dto.getAction());
        }

        int rows = orderMapper.update(null, new LambdaUpdateWrapper<BizOrder>()
                .eq(BizOrder::getId, orderId)
                .eq(BizOrder::getStatus, OrderStatus.CONFIRMED.name())
                .set(BizOrder::getStatus, OrderStatus.PROCESSED.name())
                .set(BizOrder::getUpdatedAt, LocalDateTime.now())
                .set(BizOrder::getVersion, order.getVersion() + 1));
        if (rows == 0) {
            throw new BizException(ResultCode.CONFLICT, "订单已被他人处理，请刷新");
        }

        OrderHandleRecord record = new OrderHandleRecord();
        record.setOrderId(orderId);
        record.setHandlerId(CurrentUser.requireUserId());
        record.setAction(action.name());
        record.setRemark(dto.getRemark());
        record.setCreatedAt(LocalDateTime.now());
        handleMapper.insert(record);

        statusLogService.record(orderId, OrderStatus.CONFIRMED, OrderStatus.PROCESSED,
                CurrentUser.requireUserId(), CurrentUser.requireRoleCode(),
                "处理动作：" + action.name() + (dto.getRemark() == null ? "" : "；" + dto.getRemark()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void close(Long orderId, CloseDTO dto) {
        BizOrder order = requireOrder(orderId);
        OrderStatus from = OrderStatus.valueOf(order.getStatus());
        // 只有"已处理"或"误报驳回"的订单可以关闭
        if (from != OrderStatus.PROCESSED && from != OrderStatus.DISMISSED) {
            throw new BizException(ResultCode.ILLEGAL_STATUS,
                    "订单当前状态为 " + from + "，不允许关闭");
        }
        OrderStateMachine.assertCanTransit(from, OrderStatus.CLOSED);

        int rows = orderMapper.update(null, new LambdaUpdateWrapper<BizOrder>()
                .eq(BizOrder::getId, orderId)
                .eq(BizOrder::getStatus, from.name())
                .set(BizOrder::getStatus, OrderStatus.CLOSED.name())
                .set(BizOrder::getUpdatedAt, LocalDateTime.now())
                .set(BizOrder::getVersion, order.getVersion() + 1));
        if (rows == 0) {
            throw new BizException(ResultCode.CONFLICT, "订单状态已变化，请刷新");
        }

        statusLogService.record(orderId, from, OrderStatus.CLOSED,
                CurrentUser.requireUserId(), CurrentUser.requireRoleCode(),
                dto == null || dto.getRemark() == null ? "处理完成，关闭订单" : dto.getRemark());
    }

    @Override
    public List<HandleRecordVO> records(Long orderId) {
        BizOrder order = requireOrder(orderId);
        if (RoleCode.CUSTOMER.name().equals(CurrentUser.requireRoleCode())
                && !order.getCustomerId().equals(CurrentUser.requireUserId())) {
            throw new BizException(ResultCode.FORBIDDEN);
        }
        return handleMapper.selectList(new LambdaQueryWrapper<OrderHandleRecord>()
                        .eq(OrderHandleRecord::getOrderId, orderId)
                        .orderByAsc(OrderHandleRecord::getId))
                .stream().map(record -> {
                    HandleRecordVO vo = new HandleRecordVO();
                    BeanUtils.copyProperties(record, vo);
                    return vo;
                }).toList();
    }

    private BizOrder requireOrder(Long id) {
        BizOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BizException(ResultCode.NOT_FOUND, "订单不存在");
        }
        return order;
    }
}
