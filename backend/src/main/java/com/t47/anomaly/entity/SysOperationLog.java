package com.t47.anomaly.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统操作日志，对应 sys_operation_log 表。
 */
@Data
@TableName("sys_operation_log")
public class SysOperationLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String module;

    private String action;

    private String method;

    private String uri;

    private String ip;

    private Integer costMs;

    /** 1 成功，0 失败 */
    private Integer success;

    private String errorMsg;

    private LocalDateTime createdAt;
}
