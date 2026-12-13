package com.t47.anomaly.vo;

import lombok.Data;

import java.util.List;

/**
 * 订单详情出参：订单主体 + AI 标注明细 + 核实记录 + 处理记录 + 状态日志。
 *
 * <p>订单主体由多表 JOIN 查询（biz_order + sys_user）返回，
 * 其余明细各查一次，固定 5 次查询，不随记录数增长（避免 N+1）。</p>
 */
@Data
public class OrderDetailVO {

    private OrderVO order;

    private List<AnomalyVO> anomalies;

    private VerifyRecordVO verify;

    private List<HandleRecordVO> handles;

    private List<StatusLogVO> logs;
}
