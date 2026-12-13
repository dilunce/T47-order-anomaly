package com.t47.anomaly.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 订单处理入参。
 */
@Data
public class HandleDTO {

    @NotBlank(message = "处理动作不能为空")
    @Pattern(regexp = "REFUND|BLOCK|RELEASE", message = "处理动作只能是 REFUND、BLOCK 或 RELEASE")
    private String action;

    @Size(max = 255, message = "备注过长")
    private String remark;
}
