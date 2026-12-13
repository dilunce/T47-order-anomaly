package com.t47.anomaly.service;

import com.t47.anomaly.common.PageResult;
import com.t47.anomaly.dto.OrderQueryDTO;
import com.t47.anomaly.vo.AnomalyVO;
import com.t47.anomaly.vo.OrderVO;

import java.util.List;

/**
 * AI 标注服务。
 */
public interface AnomalyService {

    /** 对单个订单执行规则引擎扫描，命中阈值则转为 FLAGGED */
    OrderVO scan(Long orderId);

    /** 待核实列表（FLAGGED） */
    PageResult<OrderVO> todo(OrderQueryDTO query);

    /** 某订单的标注明细 */
    List<AnomalyVO> listByOrder(Long orderId);
}
