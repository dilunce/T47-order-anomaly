package com.t47.anomaly.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.t47.anomaly.entity.BizOrder;
import com.t47.anomaly.vo.OrderVO;
import com.t47.anomaly.vo.TrendVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单 Mapper。
 *
 * <p>单表增删改查用 BaseMapper；多表关联与聚合查询用注解 SQL。</p>
 */
@Mapper
public interface OrderMapper extends BaseMapper<BizOrder> {

    /**
     * 订单详情：biz_order JOIN sys_user，一次查出客户姓名（多表关联查询返回 VO）。
     */
    @Select("""
            SELECT o.id, o.order_no, o.customer_id, u.real_name AS customer_name,
                   o.item_name, o.amount, o.receiver_name, o.receiver_phone, o.receiver_address,
                   o.status, o.anomaly_flag, o.risk_score, o.remark, o.created_at, o.updated_at
            FROM biz_order o
            LEFT JOIN sys_user u ON u.id = o.customer_id
            WHERE o.id = #{id} AND o.deleted = 0
            """)
    OrderVO selectDetail(@Param("id") Long id);

    /**
     * 按天统计订单数与异常订单数（聚合 + 分组）。
     */
    @Select("""
            SELECT DATE_FORMAT(created_at, '%Y-%m-%d') AS day,
                   COUNT(*) AS total,
                   SUM(CASE WHEN anomaly_flag = 1 THEN 1 ELSE 0 END) AS anomaly_count
            FROM biz_order
            WHERE deleted = 0 AND created_at >= #{start}
            GROUP BY DATE_FORMAT(created_at, '%Y-%m-%d')
            ORDER BY day
            """)
    List<TrendVO> selectTrend(@Param("start") LocalDateTime start);

    /** 该用户的平均订单金额（排除当前订单） */
    @Select("""
            SELECT AVG(amount) FROM biz_order
            WHERE customer_id = #{cid} AND deleted = 0 AND id <> #{excludeId}
            """)
    BigDecimal selectAvgAmount(@Param("cid") Long cid, @Param("excludeId") Long excludeId);

    /** 该用户在指定时间之后的下单数（频率规则用） */
    @Select("""
            SELECT COUNT(*) FROM biz_order
            WHERE customer_id = #{cid} AND deleted = 0 AND created_at >= #{since}
            """)
    long selectCountSince(@Param("cid") Long cid, @Param("since") LocalDateTime since);

    /** 该用户最常用的收货地址 */
    @Select("""
            SELECT receiver_address FROM biz_order
            WHERE customer_id = #{cid} AND deleted = 0
            GROUP BY receiver_address
            ORDER BY COUNT(*) DESC
            LIMIT 1
            """)
    String selectCommonAddress(@Param("cid") Long cid);
}
