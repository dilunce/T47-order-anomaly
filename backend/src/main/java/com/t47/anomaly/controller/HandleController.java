package com.t47.anomaly.controller;

import com.t47.anomaly.auth.RequireRole;
import com.t47.anomaly.common.Result;
import com.t47.anomaly.dto.CloseDTO;
import com.t47.anomaly.dto.HandleDTO;
import com.t47.anomaly.enums.RoleCode;
import com.t47.anomaly.service.HandleService;
import com.t47.anomaly.vo.HandleRecordVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 处理与关闭接口。
 */
@Tag(name = "06-处理与关闭")
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class HandleController {

    private final HandleService handleService;

    @Operation(summary = "处理订单", description = "REFUND 退款 / BLOCK 拦截 / RELEASE 放行，CONFIRMED → PROCESSED")
    @RequireRole({RoleCode.AUDITOR, RoleCode.ADMIN})
    @PostMapping("/{id}/handle")
    public Result<Void> handle(@PathVariable Long id, @Valid @RequestBody HandleDTO dto) {
        handleService.handle(id, dto);
        return Result.success();
    }

    @Operation(summary = "处理记录")
    @GetMapping("/{id}/handle-records")
    public Result<List<HandleRecordVO>> records(@PathVariable Long id) {
        return Result.success(handleService.records(id));
    }

    @Operation(summary = "关闭订单", description = "PROCESSED / DISMISSED → CLOSED")
    @RequireRole({RoleCode.AUDITOR, RoleCode.ADMIN})
    @PostMapping("/{id}/close")
    public Result<Void> close(@PathVariable Long id, @RequestBody(required = false) CloseDTO dto) {
        handleService.close(id, dto);
        return Result.success();
    }
}
