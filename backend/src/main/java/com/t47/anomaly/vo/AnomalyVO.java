package com.t47.anomaly.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI 标注明细出参。
 */
@Data
public class AnomalyVO {

    private Long orderId;

    private String ruleCode;

    private String ruleName;

    private Integer score;

    private String level;

    private String reason;

    private String modelVersion;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
