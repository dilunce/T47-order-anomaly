package com.t47.anomaly.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体，对应 biz_order 表。
 */
@Data
@TableName("biz_order")
public class BizOrder {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单号，唯一索引 uk_order_no，防重复下单 */
    private String orderNo;

    private Long customerId;

    private String itemName;

    private BigDecimal amount;

    private String receiverName;

    private String receiverPhone;

    private String receiverAddress;

    /** 状态，取值见 OrderStatus */
    private String status;

    /** 是否被 AI 标注为异常：1 是，0 否 */
    private Integer anomalyFlag;

    /** 综合风险分 0-100 */
    private Integer riskScore;

    /** 乐观锁版本号 */
    @Version
    private Integer version;

    private String remark;

    /** 逻辑删除标记 */
    private Integer deleted;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
