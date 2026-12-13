package com.t47.anomaly.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.t47.anomaly.entity.BizOrder;
import com.t47.anomaly.enums.OrderStatus;
import com.t47.anomaly.enums.VerifyResult;
import com.t47.anomaly.mapper.AiAnomalyResultMapper;
import com.t47.anomaly.mapper.OrderMapper;
import com.t47.anomaly.mapper.OrderVerifyRecordMapper;
import com.t47.anomaly.service.StatsService;
import com.t47.anomaly.vo.OverviewVO;
import com.t47.anomaly.vo.RuleStatVO;
import com.t47.anomaly.vo.TrendVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 统计服务实现。
 */
@Service
@RequiredArgsConstructor
public class StatsServiceImpl implements StatsService {

    private final OrderMapper orderMapper;
    private final OrderVerifyRecordMapper verifyMapper;
    private final AiAnomalyResultMapper anomalyMapper;

    @Override
    public OverviewVO overview() {
        OverviewVO vo = new OverviewVO();
        vo.setTotalOrders(safeCount(orderMapper.selectCount(null)));
        vo.setAnomalyOrders(safeCount(orderMapper.selectCount(
                new LambdaQueryWrapper<BizOrder>().eq(BizOrder::getAnomalyFlag, 1))));
        vo.setPendingVerify(safeCount(orderMapper.selectCount(
                new LambdaQueryWrapper<BizOrder>().eq(BizOrder::getStatus, OrderStatus.FLAGGED.name()))));
        vo.setProcessedCount(safeCount(orderMapper.selectCount(
                new LambdaQueryWrapper<BizOrder>().eq(BizOrder::getStatus, OrderStatus.PROCESSED.name()))));
        vo.setClosedCount(safeCount(orderMapper.selectCount(
                new LambdaQueryWrapper<BizOrder>().eq(BizOrder::getStatus, OrderStatus.CLOSED.name()))));

        long verified = safeCount(verifyMapper.selectCount(null));
        long falsePositive = verifyMapper.countByResult(VerifyResult.FALSE_POSITIVE.name());
        vo.setVerifiedCount(verified);
        vo.setFalsePositive(falsePositive);
        vo.setMisreportRate(verified == 0
                ? BigDecimal.ZERO
                : BigDecimal.valueOf(falsePositive * 100.0 / verified).setScale(2, RoundingMode.HALF_UP));
        return vo;
    }

    @Override
    public List<TrendVO> trend(int days) {
        int safeDays = Math.min(Math.max(days, 1), 90);
        LocalDateTime start = LocalDate.now().minusDays(safeDays - 1L).atStartOfDay();
        return orderMapper.selectTrend(start);
    }

    @Override
    public List<RuleStatVO> rules() {
        return anomalyMapper.selectRuleStats();
    }

    private long safeCount(Long count) {
        return count == null ? 0L : count;
    }
}
