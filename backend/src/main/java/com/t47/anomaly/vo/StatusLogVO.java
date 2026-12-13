package com.t47.anomaly.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 状态日志出参。
 */
@Data
public class StatusLogVO {

    private String fromStatus;

    private String toStatus;

    private Long operatorId;

    private String operatorRole;

    private String remark;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
