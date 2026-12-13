package com.t47.anomaly.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.t47.anomaly.auth.CurrentUser;
import com.t47.anomaly.common.BizException;
import com.t47.anomaly.common.PageResult;
import com.t47.anomaly.common.ResultCode;
import com.t47.anomaly.dto.OrderQueryDTO;
import com.t47.anomaly.engine.AnomalyEngine;
import com.t47.anomaly.engine.DetectContext;
import com.t47.anomaly.engine.RuleHit;
import com.t47.anomaly.entity.AiAnomalyResult;
import com.t47.anomaly.entity.BizOrder;
import com.t47.anomaly.entity.SysUser;
import com.t47.anomaly.enums.OrderStatus;
import com.t47.anomaly.enums.RiskLevel;
import com.t47.anomaly.enums.RoleCode;
import com.t47.anomaly.mapper.AiAnomalyResultMapper;
import com.t47.anomaly.mapper.OrderMapper;
import com.t47.anomaly.mapper.SysUserMapper;
import com.t47.anomaly.service.AnomalyService;
import com.t47.anomaly.service.StatusLogService;
import com.t47.anomaly.vo.AnomalyVO;
import com.t47.anomaly.vo.OrderVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * AI 标注服务实现：规则引擎打分 + 落库 + 状态流转。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AnomalyServiceImpl implements AnomalyService {

    private final OrderMapper orderMapper;
    private final SysUserMapper userMapper;
    private final AiAnomalyResultMapper anomalyMapper;
    private final AnomalyEngine anomalyEngine;
    private final StatusLogService statusLogService;

    @Value("${t47.anomaly.flag-threshold:60}")
    private int flagThreshold;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO scan(Long orderId) {
        BizOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException(ResultCode.NOT_FOUND, "订单不存在");
        }
        // 只有"已下单"的订单可以扫描，已流转的订单重复扫描会破坏流程
        if (!OrderStatus.CREATED.name().equals(order.getStatus())) {
            throw new BizException(ResultCode.ILLEGAL_STATUS,
                    "只有待识别（CREATED）状态的订单可以执行 AI 扫描");
        }

        SysUser customer = userMapper.selectById(order.getCustomerId());
        DetectContext context = new DetectContext(
                order,
                orderMapper.selectAvgAmount(order.getCustomerId(), orderId),
                orderMapper.selectCountSince(order.getCustomerId(), LocalDateTime.now().minusMinutes(10)),
                customer == null ? null : customer.getPhone(),
                orderMapper.selectCommonAddress(order.getCustomerId()));

        List<RuleHit> hits = anomalyEngine.detect(context);
        int totalScore = AnomalyEngine.totalScore(hits);

        // 先清理旧标注，保证重复扫描幂等（唯一索引 order_id + rule_code 兜底）
        anomalyMapper.delete(new LambdaQueryWrapper<AiAnomalyResult>()
                .eq(AiAnomalyResult::getOrderId, orderId));

        for (RuleHit hit : hits) {
            AiAnomalyResult result = new AiAnomalyResult();
            result.setOrderId(orderId);
            result.setRuleCode(hit.ruleCode().name());
            result.setRuleName(hit.ruleCode().getRuleName());
            result.setScore(hit.score());
            result.setLevel(RiskLevel.of(hit.score()).name());
            result.setReason(hit.reason());
            result.setModelVersion("rule-engine-v1");
            result.setCreatedAt(LocalDateTime.now());
            anomalyMapper.insert(result);
        }

        order.setRiskScore(totalScore);
        if (totalScore >= flagThreshold) {
            // 条件更新：只有仍是 CREATED 才能流转，防止并发下重复标注
            int rows = orderMapper.update(null, new LambdaUpdateWrapper<BizOrder>()
                    .eq(BizOrder::getId, orderId)
                    .eq(BizOrder::getStatus, OrderStatus.CREATED.name())
                    .set(BizOrder::getStatus, OrderStatus.FLAGGED.name())
                    .set(BizOrder::getAnomalyFlag, 1)
                    .set(BizOrder::getRiskScore, totalScore)
                    .set(BizOrder::getUpdatedAt, LocalDateTime.now()));
            if (rows == 0) {
                throw new BizException(ResultCode.CONFLICT, "订单状态已变化，请刷新后重试");
            }
            statusLogService.record(orderId, OrderStatus.CREATED, OrderStatus.FLAGGED, null, "SYSTEM",
                    "AI 规则引擎命中异常，综合分 " + totalScore);
            order.setStatus(OrderStatus.FLAGGED.name());
            order.setAnomalyFlag(1);
            log.info("AI 标注异常: orderId={}, score={}, hits={}", orderId, totalScore, hits.size());
        } else {
            orderMapper.update(null, new LambdaUpdateWrapper<BizOrder>()
                    .eq(BizOrder::getId, orderId)
                    .set(BizOrder::getRiskScore, totalScore));
            log.info("AI 扫描通过: orderId={}, score={}", orderId, totalScore);
        }

        return toOrderVO(order, customer);
    }

    @Override
    public PageResult<OrderVO> todo(OrderQueryDTO query) {
        LambdaQueryWrapper<BizOrder> wrapper = new LambdaQueryWrapper<BizOrder>()
                .eq(BizOrder::getStatus, OrderStatus.FLAGGED.name());
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w.like(BizOrder::getOrderNo, query.getKeyword())
                    .or().like(BizOrder::getItemName, query.getKeyword()));
        }
        wrapper.orderByDesc(BizOrder::getRiskScore).orderByAsc(BizOrder::getCreatedAt);

        Page<BizOrder> page = orderMapper.selectPage(
                new Page<>(query.getCurrent(), query.getSize()), wrapper);

        Set<Long> customerIds = page.getRecords().stream()
                .map(BizOrder::getCustomerId).collect(Collectors.toSet());
        Map<Long, SysUser> userMap = customerIds.isEmpty() ? Map.of() :
                userMapper.selectBatchIds(customerIds).stream()
                        .collect(Collectors.toMap(SysUser::getId, Function.identity()));

        List<OrderVO> records = page.getRecords().stream()
                .map(order -> toOrderVO(order, userMap.get(order.getCustomerId())))
                .toList();
        return new PageResult<>(page.getTotal(), page.getPages(), page.getCurrent(), page.getSize(), records);
    }

    @Override
    public List<AnomalyVO> listByOrder(Long orderId) {
        BizOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException(ResultCode.NOT_FOUND, "订单不存在");
        }
        if (RoleCode.CUSTOMER.name().equals(CurrentUser.requireRoleCode())
                && !order.getCustomerId().equals(CurrentUser.requireUserId())) {
            throw new BizException(ResultCode.FORBIDDEN);
        }
        return anomalyMapper.selectList(new LambdaQueryWrapper<AiAnomalyResult>()
                        .eq(AiAnomalyResult::getOrderId, orderId)
                        .orderByDesc(AiAnomalyResult::getScore))
                .stream().map(result -> {
                    AnomalyVO vo = new AnomalyVO();
                    BeanUtils.copyProperties(result, vo);
                    return vo;
                }).toList();
    }

    private OrderVO toOrderVO(BizOrder order, SysUser customer) {
        OrderVO vo = new OrderVO();
        BeanUtils.copyProperties(order, vo);
        vo.setCustomerName(customer == null ? null : customer.getRealName());
        return vo;
    }

    /** 预留：批量扫描时可用 */
    public BigDecimal avgOf(Long customerId) {
        return orderMapper.selectAvgAmount(customerId, -1L);
    }
}
