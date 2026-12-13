package com.t47.anomaly.controller;

import com.t47.anomaly.auth.RequireRole;
import com.t47.anomaly.common.PageResult;
import com.t47.anomaly.common.Result;
import com.t47.anomaly.dto.OrderQueryDTO;
import com.t47.anomaly.enums.RoleCode;
import com.t47.anomaly.enums.RuleCode;
import com.t47.anomaly.service.AnomalyService;
import com.t47.anomaly.vo.AnomalyVO;
import com.t47.anomaly.vo.OrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * AI 标注接口。
 */
@Tag(name = "04-AI标注")
@Validated
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AnomalyController {

    private final AnomalyService anomalyService;

    @Operation(summary = "对订单执行 AI 扫描", description = "规则引擎打分，达到阈值则转为 FLAGGED")
    @RequireRole({RoleCode.AUDITOR, RoleCode.ADMIN})
    @PostMapping("/orders/{id}/ai-scan")
    public Result<OrderVO> scan(@PathVariable Long id) {
        return Result.success(anomalyService.scan(id));
    }

    @Operation(summary = "订单异常标注明细", description = "返回命中的规则与理由")
    @GetMapping("/orders/{id}/anomalies")
    public Result<List<AnomalyVO>> anomalies(@PathVariable Long id) {
        return Result.success(anomalyService.listByOrder(id));
    }

    @Operation(summary = "待核实列表", description = "状态为 FLAGGED 的订单，按风险分倒序")
    @RequireRole({RoleCode.AUDITOR, RoleCode.ADMIN})
    @GetMapping("/anomalies/todo")
    public Result<PageResult<OrderVO>> todo(@Valid OrderQueryDTO query) {
        return Result.success(anomalyService.todo(query));
    }

    @Operation(summary = "规则字典", description = "返回所有异常识别规则编码与名称，供前端展示筛选条件")
    @GetMapping("/rules")
    public Result<List<Map<String, String>>> rules() {
        return Result.success(Arrays.stream(RuleCode.values())
                .map(rule -> Map.of("code", rule.name(), "name", rule.getRuleName()))
                .toList());
    }
}
