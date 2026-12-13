package com.t47.anomaly.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单列表 / 详情出参（详情由多表 JOIN 查询返回）。
 */
@Data
public class OrderVO {

    private Long id;

    private String orderNo;

    private Long customerId;

    /** 客户姓名，来自 sys_user 表 JOIN */
    private String customerName;

    private String itemName;

    private BigDecimal amount;

    private String receiverName;

    private String receiverPhone;

    private String receiverAddress;

    private String status;

    private Integer anomalyFlag;

    private Integer riskScore;

    private String remark;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}
