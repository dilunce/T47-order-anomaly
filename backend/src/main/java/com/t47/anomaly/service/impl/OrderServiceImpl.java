package com.t47.anomaly.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.t47.anomaly.auth.CurrentUser;
import com.t47.anomaly.auth.LoginUser;
import com.t47.anomaly.common.BizException;
import com.t47.anomaly.common.PageResult;
import com.t47.anomaly.common.ResultCode;
import com.t47.anomaly.dto.OrderCreateDTO;
import com.t47.anomaly.dto.OrderQueryDTO;
import com.t47.anomaly.dto.OrderUpdateDTO;
import com.t47.anomaly.entity.AiAnomalyResult;
import com.t47.anomaly.entity.BizOrder;
import com.t47.anomaly.entity.OrderHandleRecord;
import com.t47.anomaly.entity.OrderStatusLog;
import com.t47.anomaly.entity.OrderVerifyRecord;
import com.t47.anomaly.entity.SysUser;
import com.t47.anomaly.enums.OrderStatus;
import com.t47.anomaly.enums.RoleCode;
import com.t47.anomaly.mapper.AiAnomalyResultMapper;
import com.t47.anomaly.mapper.OrderHandleRecordMapper;
import com.t47.anomaly.mapper.OrderMapper;
import com.t47.anomaly.mapper.OrderStatusLogMapper;
import com.t47.anomaly.mapper.OrderVerifyRecordMapper;
import com.t47.anomaly.mapper.SysUserMapper;
import com.t47.anomaly.service.OrderService;
import com.t47.anomaly.service.StatusLogService;
import com.t47.anomaly.service.support.OrderStateMachine;
import com.t47.anomaly.vo.AnomalyVO;
import com.t47.anomaly.vo.HandleRecordVO;
import com.t47.anomaly.vo.OrderDetailVO;
import com.t47.anomaly.vo.OrderVO;
import com.t47.anomaly.vo.StatusLogVO;
import com.t47.anomaly.vo.VerifyRecordVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 订单服务实现。
 */
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private static final DateTimeFormatter ORDER_NO_FORMAT = DateTimeFormatter.ofPattern("yyMMddHHmmss");
    private static final SecureRandom RANDOM = new SecureRandom();

    private final OrderMapper orderMapper;
    private final SysUserMapper userMapper;
    private final AiAnomalyResultMapper anomalyMapper;
    private final OrderVerifyRecordMapper verifyMapper;
    private final OrderHandleRecordMapper handleMapper;
    private final OrderStatusLogMapper statusLogMapper;
    private final StatusLogService statusLogService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO create(OrderCreateDTO dto) {
        LoginUser current = CurrentUser.require();
        BizOrder order = new BizOrder();
        order.setOrderNo(generateOrderNo());
        order.setCustomerId(current.userId());
        order.setItemName(dto.getItemName());
        order.setAmount(dto.getAmount());
        order.setReceiverName(dto.getReceiverName());
        order.setReceiverPhone(dto.getReceiverPhone());
        order.setReceiverAddress(dto.getReceiverAddress());
        order.setStatus(OrderStatus.CREATED.name());
        order.setAnomalyFlag(0);
        order.setRiskScore(0);
        order.setVersion(0);
        order.setDeleted(0);
        order.setRemark(dto.getRemark());
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.insert(order);

        statusLogService.record(order.getId(), null, OrderStatus.CREATED,
                current.userId(), current.roleCode(), "用户下单");

        OrderVO vo = new OrderVO();
        BeanUtils.copyProperties(order, vo);
        vo.setCustomerName(current.realName());
        return vo;
    }

    @Override
    public PageResult<OrderVO> page(OrderQueryDTO query) {
        LambdaQueryWrapper<BizOrder> wrapper = buildWrapper(query);
        // 客户只能查询自己的订单，防止水平越权
        if (RoleCode.CUSTOMER.name().equals(CurrentUser.requireRoleCode())) {
            wrapper.eq(BizOrder::getCustomerId, CurrentUser.requireUserId());
        }
        return doPage(query, wrapper);
    }

    @Override
    public PageResult<OrderVO> my(OrderQueryDTO query) {
        LambdaQueryWrapper<BizOrder> wrapper = buildWrapper(query);
        wrapper.eq(BizOrder::getCustomerId, CurrentUser.requireUserId());
        return doPage(query, wrapper);
    }

    @Override
    public OrderDetailVO detail(Long id) {
        OrderVO orderVO = orderMapper.selectDetail(id);
        if (orderVO == null) {
            throw new BizException(ResultCode.NOT_FOUND, "订单不存在");
        }
        BizOrder order = requireOrder(id);
        checkOwner(order);

        OrderDetailVO detail = new OrderDetailVO();
        detail.setOrder(orderVO);
        detail.setAnomalies(anomalyMapper.selectList(new LambdaQueryWrapper<AiAnomalyResult>()
                        .eq(AiAnomalyResult::getOrderId, id)
                        .orderByDesc(AiAnomalyResult::getScore))
                .stream().map(this::toAnomalyVO).toList());

        OrderVerifyRecord verify = verifyMapper.selectOne(new LambdaQueryWrapper<OrderVerifyRecord>()
                .eq(OrderVerifyRecord::getOrderId, id));
        detail.setVerify(verify == null ? null : toVerifyVO(verify));

        detail.setHandles(handleMapper.selectList(new LambdaQueryWrapper<OrderHandleRecord>()
                        .eq(OrderHandleRecord::getOrderId, id)
                        .orderByAsc(OrderHandleRecord::getId))
                .stream().map(this::toHandleVO).toList());

        detail.setLogs(listLogs(id));
        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long id) {
        BizOrder order = requireOrder(id);
        checkOwner(order);
        OrderStateMachine.assertCanTransit(OrderStatus.valueOf(order.getStatus()), OrderStatus.CANCELED);

        int rows = orderMapper.update(null, new LambdaUpdateWrapper<BizOrder>()
                .eq(BizOrder::getId, id)
                .eq(BizOrder::getStatus, OrderStatus.CREATED.name())
                .set(BizOrder::getStatus, OrderStatus.CANCELED.name())
                .set(BizOrder::getUpdatedAt, LocalDateTime.now()));
        if (rows == 0) {
            // 条件更新影响 0 行：说明状态已被其他请求改掉（并发/重复提交）
            throw new BizException(ResultCode.CONFLICT, "订单状态已变化，请刷新后重试");
        }
        statusLogService.record(id, OrderStatus.CREATED, OrderStatus.CANCELED,
                CurrentUser.requireUserId(), CurrentUser.requireRoleCode(), "用户取消订单");
    }

    @Override
    public List<StatusLogVO> logs(Long id) {
        BizOrder order = requireOrder(id);
        checkOwner(order);
        return listLogs(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO update(Long id, OrderUpdateDTO dto) {
        BizOrder order = requireOrder(id);
        checkOwner(order);
        if (!OrderStatus.CREATED.name().equals(order.getStatus())) {
            throw new BizException(ResultCode.ILLEGAL_STATUS, "只有待识别（CREATED）状态的订单可以修改");
        }
        if (StringUtils.hasText(dto.getReceiverName())) {
            order.setReceiverName(dto.getReceiverName());
        }
        if (StringUtils.hasText(dto.getReceiverPhone())) {
            order.setReceiverPhone(dto.getReceiverPhone());
        }
        if (StringUtils.hasText(dto.getReceiverAddress())) {
            order.setReceiverAddress(dto.getReceiverAddress());
        }
        if (dto.getRemark() != null) {
            order.setRemark(dto.getRemark());
        }
        order.setUpdatedAt(LocalDateTime.now());
        // 乐观锁：带上 version 更新，并发修改时影响行数为 0
        if (orderMapper.updateById(order) == 0) {
            throw new BizException(ResultCode.CONFLICT, "订单已被他人修改，请刷新后重试");
        }
        SysUser customer = userMapper.selectById(order.getCustomerId());
        OrderVO vo = new OrderVO();
        BeanUtils.copyProperties(order, vo);
        vo.setCustomerName(customer == null ? null : customer.getRealName());
        return vo;
    }

    // ------------------------------------------------------------------
    // 私有工具
    // ------------------------------------------------------------------

    private PageResult<OrderVO> doPage(OrderQueryDTO query, LambdaQueryWrapper<BizOrder> wrapper) {
        Page<BizOrder> page = orderMapper.selectPage(
                new Page<>(query.getCurrent(), query.getSize()), wrapper);
        return new PageResult<>(page.getTotal(), page.getPages(), page.getCurrent(),
                page.getSize(), toVOList(page.getRecords()));
    }

    private LambdaQueryWrapper<BizOrder> buildWrapper(OrderQueryDTO query) {
        LambdaQueryWrapper<BizOrder> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w.like(BizOrder::getOrderNo, query.getKeyword())
                    .or().like(BizOrder::getItemName, query.getKeyword())
                    .or().like(BizOrder::getReceiverName, query.getKeyword()));
        }
        if (StringUtils.hasText(query.getStatus())) {
            wrapper.eq(BizOrder::getStatus, parseStatus(query.getStatus()).name());
        }
        if (query.getMinAmount() != null) {
            wrapper.ge(BizOrder::getAmount, query.getMinAmount());
        }
        if (query.getMaxAmount() != null) {
            wrapper.le(BizOrder::getAmount, query.getMaxAmount());
        }
        if (query.getStartDate() != null) {
            wrapper.ge(BizOrder::getCreatedAt, query.getStartDate().atStartOfDay());
        }
        if (query.getEndDate() != null) {
            wrapper.lt(BizOrder::getCreatedAt, query.getEndDate().plusDays(1).atStartOfDay());
        }
        wrapper.orderByDesc(BizOrder::getCreatedAt).orderByDesc(BizOrder::getId);
        return wrapper;
    }

    private OrderStatus parseStatus(String status) {
        try {
            return OrderStatus.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BizException(ResultCode.PARAM_ERROR, "状态取值不合法：" + status);
        }
    }

    private List<OrderVO> toVOList(List<BizOrder> orders) {
        if (orders.isEmpty()) {
            return List.of();
        }
        // 批量查客户姓名，避免在循环里逐条查询（N+1）
        Set<Long> customerIds = orders.stream().map(BizOrder::getCustomerId).collect(Collectors.toSet());
        Map<Long, SysUser> userMap = userMapper.selectBatchIds(customerIds).stream()
                .collect(Collectors.toMap(SysUser::getId, Function.identity()));
        return orders.stream().map(order -> {
            OrderVO vo = new OrderVO();
            BeanUtils.copyProperties(order, vo);
            SysUser user = userMap.get(order.getCustomerId());
            vo.setCustomerName(user == null ? null : user.getRealName());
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

    /** 客户只能操作自己的订单 */
    private void checkOwner(BizOrder order) {
        LoginUser current = CurrentUser.require();
        if (RoleCode.CUSTOMER.name().equals(current.roleCode())
                && !order.getCustomerId().equals(current.userId())) {
            throw new BizException(ResultCode.FORBIDDEN);
        }
    }

    private List<StatusLogVO> listLogs(Long orderId) {
        return statusLogMapper.selectList(new LambdaQueryWrapper<OrderStatusLog>()
                        .eq(OrderStatusLog::getOrderId, orderId)
                        .orderByAsc(OrderStatusLog::getId))
                .stream().map(log -> {
                    StatusLogVO vo = new StatusLogVO();
                    BeanUtils.copyProperties(log, vo);
                    return vo;
                }).toList();
    }

    private AnomalyVO toAnomalyVO(AiAnomalyResult result) {
        AnomalyVO vo = new AnomalyVO();
        BeanUtils.copyProperties(result, vo);
        return vo;
    }

    private VerifyRecordVO toVerifyVO(OrderVerifyRecord record) {
        VerifyRecordVO vo = new VerifyRecordVO();
        BeanUtils.copyProperties(record, vo);
        return vo;
    }

    private HandleRecordVO toHandleVO(OrderHandleRecord record) {
        HandleRecordVO vo = new HandleRecordVO();
        BeanUtils.copyProperties(record, vo);
        return vo;
    }

    private String generateOrderNo() {
        return "T47" + LocalDateTime.now().format(ORDER_NO_FORMAT)
                + String.format("%04d", RANDOM.nextInt(10000));
    }
}
