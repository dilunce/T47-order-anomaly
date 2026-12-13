package com.t47.anomaly.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI 异常标注结果，对应 ai_anomaly_result 表。
 */
@Data
@TableName("ai_anomaly_result")
public class AiAnomalyResult {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;

    private String ruleCode;

    private String ruleName;

    private Integer score;

    private String level;

    private String reason;

    private String modelVersion;

    private LocalDateTime createdAt;
}
