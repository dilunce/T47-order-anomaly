package com.t47.anomaly.engine;

import com.t47.anomaly.entity.BizOrder;

import java.math.BigDecimal;

/**
 * 规则引擎的输入上下文。
 *
 * <p>由 Service 从数据库准备好数据后传入，规则类只做纯计算，不访问数据库。</p>
 *
 * @param order           待检测订单
 * @param avgAmount       该用户历史订单平均金额（可为 null）
 * @param countIn10Min    该用户最近 10 分钟下单数
 * @param registeredPhone 用户注册手机号
 * @param commonAddress   用户最常用的收货地址（可为 null）
 */
public record DetectContext(
        BizOrder order,
        BigDecimal avgAmount,
        long countIn10Min,
        String registeredPhone,
        String commonAddress
) {
}
