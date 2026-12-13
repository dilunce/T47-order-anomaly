package com.t47.anomaly.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 人工核实入参。
 */
@Data
public class VerifyDTO {

    @NotBlank(message = "核实结论不能为空")
    @Pattern(regexp = "CONFIRMED|FALSE_POSITIVE", message = "核实结论只能是 CONFIRMED 或 FALSE_POSITIVE")
    private String result;

    @Size(max = 255, message = "备注过长")
    private String remark;
}
