package com.t47.anomaly.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 关闭订单入参（备注可选）。
 */
@Data
public class CloseDTO {

    @Size(max = 255, message = "备注过长")
    private String remark;
}
