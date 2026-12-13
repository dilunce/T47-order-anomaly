package com.t47.anomaly.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 修改订单入参（仅 CREATED 状态可改，且只能改收货信息与备注）。
 */
@Data
public class OrderUpdateDTO {

    @Size(max = 64, message = "收货人过长")
    private String receiverName;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "收货电话格式不正确")
    private String receiverPhone;

    @Size(max = 255, message = "收货地址过长")
    private String receiverAddress;

    @Size(max = 255, message = "备注过长")
    private String remark;
}
