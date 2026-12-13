package com.t47.anomaly.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 状态变更日志，对应 order_status_log 表。
 */
@Data
@TableName("order_status_log")
public class OrderStatusLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;

    /** 原状态，NULL 表示创建 */
    private String fromStatus;

    private String toStatus;

    /** 操作人，NULL 表示系统自动 */
    private Long operatorId;

    private String operatorRole;

    private String remark;

    private LocalDateTime createdAt;
}
