package com.t47.anomaly.controller;

import com.t47.anomaly.auth.RequireRole;
import com.t47.anomaly.common.Result;
import com.t47.anomaly.dto.VerifyDTO;
import com.t47.anomaly.enums.RoleCode;
import com.t47.anomaly.service.VerifyService;
import com.t47.anomaly.vo.VerifyRecordVO;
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

/**
 * 人工核实接口。
 */
@Tag(name = "05-人工核实")
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class VerifyController {

    private final VerifyService verifyService;

    @Operation(summary = "核实订单", description = "CONFIRMED 确认异常 / FALSE_POSITIVE 误报驳回")
    @RequireRole({RoleCode.AUDITOR, RoleCode.ADMIN})
    @PostMapping("/{id}/verify")
    public Result<Void> verify(@PathVariable Long id, @Valid @RequestBody VerifyDTO dto) {
        verifyService.verify(id, dto);
        return Result.success();
    }

    @Operation(summary = "查询核实记录")
    @RequireRole({RoleCode.AUDITOR, RoleCode.ADMIN})
    @GetMapping("/{id}/verify-record")
    public Result<VerifyRecordVO> record(@PathVariable Long id) {
        return Result.success(verifyService.recordOf(id));
    }
}
