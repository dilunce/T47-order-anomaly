package com.t47.anomaly.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 人工核实记录，对应 order_verify_record 表（一单只能核实一次）。
 */
@Data
@TableName("order_verify_record")
public class OrderVerifyRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;

    private Long auditorId;

    private String result;

    private String remark;

    private LocalDateTime createdAt;
}
