package com.t47.anomaly.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 订单多条件分页查询入参（全部可选）。
 */
@Data
public class OrderQueryDTO {

    /** 关键字：订单号 / 商品名 / 收货人 */
    private String keyword;

    /** 状态，见 OrderStatus */
    private String status;

    private BigDecimal minAmount;

    private BigDecimal maxAmount;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    @Min(value = 1, message = "页码从 1 开始")
    private long current = 1;

    @Min(value = 1, message = "每页至少 1 条")
    @Max(value = 100, message = "每页最多 100 条")
    private long size = 10;
}
