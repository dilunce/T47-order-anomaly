package com.t47.anomaly.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.t47.anomaly.auth.CurrentUser;
import com.t47.anomaly.common.BizException;
import com.t47.anomaly.common.ResultCode;
import com.t47.anomaly.dto.VerifyDTO;
import com.t47.anomaly.entity.BizOrder;
import com.t47.anomaly.entity.OrderVerifyRecord;
import com.t47.anomaly.enums.OrderStatus;
import com.t47.anomaly.enums.VerifyResult;
import com.t47.anomaly.mapper.OrderMapper;
import com.t47.anomaly.mapper.OrderVerifyRecordMapper;
import com.t47.anomaly.service.StatusLogService;
import com.t47.anomaly.service.VerifyService;
import com.t47.anomaly.service.support.OrderStateMachine;
import com.t47.anomaly.vo.VerifyRecordVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 人工核实服务实现。
 *
 * <p>一个事务内完成：更新订单状态 + 写核实记录 + 写状态日志。
 * 任一步失败整体回滚，不会出现"状态变了但没有日志"。</p>
 */
@Service
@RequiredArgsConstructor
public class VerifyServiceImpl implements VerifyService {

    private final OrderMapper orderMapper;
    private final OrderVerifyRecordMapper verifyMapper;
    private final StatusLogService statusLogService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void verify(Long orderId, VerifyDTO dto) {
        BizOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException(ResultCode.NOT_FOUND, "订单不存在");
        }

        OrderStatus target = VerifyResult.CONFIRMED.name().equals(dto.getResult())
                ? OrderStatus.CONFIRMED : OrderStatus.DISMISSED;
        OrderStateMachine.assertCanTransit(OrderStatus.valueOf(order.getStatus()), target);

        // 条件更新：WHERE status = 'FLAGGED'，并发下只有一个人能成功
        int rows = orderMapper.update(null, new LambdaUpdateWrapper<BizOrder>()
                .eq(BizOrder::getId, orderId)
                .eq(BizOrder::getStatus, OrderStatus.FLAGGED.name())
                .set(BizOrder::getStatus, target.name())
                .set(BizOrder::getUpdatedAt, LocalDateTime.now())
                .set(BizOrder::getVersion, order.getVersion() + 1));
        if (rows == 0) {
            throw new BizException(ResultCode.CONFLICT, "订单已被其他审核员处理，请刷新");
        }

        OrderVerifyRecord record = new OrderVerifyRecord();
        record.setOrderId(orderId);
        record.setAuditorId(CurrentUser.requireUserId());
        record.setResult(dto.getResult());
        record.setRemark(dto.getRemark());
        record.setCreatedAt(LocalDateTime.now());
        verifyMapper.insert(record);

        statusLogService.record(orderId, OrderStatus.FLAGGED, target,
                CurrentUser.requireUserId(), CurrentUser.requireRoleCode(),
                dto.getRemark() == null ? "人工核实" : dto.getRemark());
    }

    @Override
    public VerifyRecordVO recordOf(Long orderId) {
        OrderVerifyRecord record = verifyMapper.selectOne(new LambdaQueryWrapper<OrderVerifyRecord>()
                .eq(OrderVerifyRecord::getOrderId, orderId));
        if (record == null) {
            return null;
        }
        VerifyRecordVO vo = new VerifyRecordVO();
        BeanUtils.copyProperties(record, vo);
        return vo;
    }
}
