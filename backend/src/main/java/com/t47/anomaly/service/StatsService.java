package com.t47.anomaly.service;

import com.t47.anomaly.vo.OverviewVO;
import com.t47.anomaly.vo.RuleStatVO;
import com.t47.anomaly.vo.TrendVO;

import java.util.List;

/**
 * 统计服务。
 */
public interface StatsService {

    /** 概览：异常订单数、待核实、误报率等 */
    OverviewVO overview();

    /** 按天趋势 */
    List<TrendVO> trend(int days);

    /** 规则命中分布 */
    List<RuleStatVO> rules();
}
