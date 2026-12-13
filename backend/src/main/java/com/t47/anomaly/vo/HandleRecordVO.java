package com.t47.anomaly.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 处理记录出参。
 */
@Data
public class HandleRecordVO {

    private Long orderId;

    private Long handlerId;

    /** REFUND / BLOCK / RELEASE */
    private String action;

    private String remark;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
