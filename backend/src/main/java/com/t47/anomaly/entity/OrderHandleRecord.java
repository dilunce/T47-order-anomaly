package com.t47.anomaly.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 处理记录，对应 order_handle_record 表（同一订单可多次处理）。
 */
@Data
@TableName("order_handle_record")
public class OrderHandleRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;

    private Long handlerId;

    private String action;

    private String remark;

    private LocalDateTime createdAt;
}
