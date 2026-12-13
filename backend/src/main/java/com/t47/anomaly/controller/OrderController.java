package com.t47.anomaly.controller;

import com.t47.anomaly.auth.RequireRole;
import com.t47.anomaly.common.PageResult;
import com.t47.anomaly.common.Result;
import com.t47.anomaly.dto.OrderCreateDTO;
import com.t47.anomaly.dto.OrderQueryDTO;
import com.t47.anomaly.dto.OrderUpdateDTO;
import com.t47.anomaly.enums.RoleCode;
import com.t47.anomaly.service.OrderService;
import com.t47.anomaly.vo.OrderDetailVO;
import com.t47.anomaly.vo.OrderVO;
import com.t47.anomaly.vo.StatusLogVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 订单接口。
 */
@Tag(name = "03-订单")
@Validated
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "创建订单", description = "创建后状态为 CREATED，等待 AI 扫描")
    @RequireRole({RoleCode.CUSTOMER, RoleCode.ADMIN})
    @PostMapping
    public Result<OrderVO> create(@Valid @RequestBody OrderCreateDTO dto) {
        return Result.success(orderService.create(dto));
    }

    @Operation(summary = "订单多条件分页查询", description = "关键字/状态/金额区间/日期区间，客户只能看到自己的订单")
    @RequireRole({RoleCode.AUDITOR, RoleCode.ADMIN})
    @GetMapping
    public Result<PageResult<OrderVO>> page(@Valid OrderQueryDTO query) {
        return Result.success(orderService.page(query));
    }

    @Operation(summary = "查询我的订单")
    @GetMapping("/my")
    public Result<PageResult<OrderVO>> my(@Valid OrderQueryDTO query) {
        return Result.success(orderService.my(query));
    }

    @Operation(summary = "订单详情", description = "多表关联 + 标注明细 + 核实 + 处理 + 状态日志")
    @GetMapping("/{id}")
    public Result<OrderDetailVO> detail(@PathVariable Long id) {
        return Result.success(orderService.detail(id));
    }

    @Operation(summary = "修改订单", description = "仅 CREATED 状态、仅本人，可修改收货信息与备注")
    @PutMapping("/{id}")
    public Result<OrderVO> update(@PathVariable Long id, @Valid @RequestBody OrderUpdateDTO dto) {
        return Result.success(orderService.update(id, dto));
    }

    @Operation(summary = "取消订单", description = "仅 CREATED 状态、仅本人订单")
    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        orderService.cancel(id);
        return Result.success();
    }

    @Operation(summary = "订单状态日志")
    @GetMapping("/{id}/logs")
    public Result<List<StatusLogVO>> logs(@PathVariable Long id) {
        return Result.success(orderService.logs(id));
    }
}
