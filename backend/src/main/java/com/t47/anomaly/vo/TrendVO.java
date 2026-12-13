package com.t47.anomaly.vo;

import lombok.Data;

@Data
public class TrendVO {

    /** 日期 yyyy-MM-dd */
    private String day;

    /** 当天订单数 */
    private Long total;

    /** 当天异常订单数 */
    private Long anomalyCount;
}
