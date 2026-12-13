package com.t47.anomaly.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 创建订单入参。
 */
@Data
public class OrderCreateDTO {

    @NotBlank(message = "商品名称不能为空")
    @Size(max = 128, message = "商品名称过长")
    private String itemName;

    @NotNull(message = "金额不能为空")
    @DecimalMin(value = "0.01", message = "金额必须大于 0")
    @Digits(integer = 10, fraction = 2, message = "金额格式不正确")
    private BigDecimal amount;

    @NotBlank(message = "收货人不能为空")
    @Size(max = 64, message = "收货人过长")
    private String receiverName;

    @NotBlank(message = "收货电话不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "收货电话格式不正确")
    private String receiverPhone;

    @NotBlank(message = "收货地址不能为空")
    @Size(max = 255, message = "收货地址过长")
    private String receiverAddress;

    @Size(max = 255, message = "备注过长")
    private String remark;
}
