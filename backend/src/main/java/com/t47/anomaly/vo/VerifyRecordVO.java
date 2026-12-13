package com.t47.anomaly.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 核实记录出参。
 */
@Data
public class VerifyRecordVO {

    private Long orderId;

    private Long auditorId;

    /** CONFIRMED 或 FALSE_POSITIVE */
    private String result;

    private String remark;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
