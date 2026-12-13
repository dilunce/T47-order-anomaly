package com.t47.anomaly.controller;

import com.t47.anomaly.auth.RequireRole;
import com.t47.anomaly.common.Result;
import com.t47.anomaly.enums.RoleCode;
import com.t47.anomaly.service.StatsService;
import com.t47.anomaly.vo.OverviewVO;
import com.t47.anomaly.vo.RuleStatVO;
import com.t47.anomaly.vo.TrendVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 统计接口。
 */
@Tag(name = "07-统计")
@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
@RequireRole({RoleCode.AUDITOR, RoleCode.ADMIN})
public class StatsController {

    private final StatsService statsService;

    @Operation(summary = "统计概览", description = "异常订单数、待核实、误报率、处理与关闭数")
    @GetMapping("/overview")
    public Result<OverviewVO> overview() {
        return Result.success(statsService.overview());
    }

    @Operation(summary = "按天趋势", description = "默认近 7 天，按天分组统计订单数与异常订单数")
    @GetMapping("/trend")
    public Result<List<TrendVO>> trend(@RequestParam(defaultValue = "7") int days) {
        return Result.success(statsService.trend(days));
    }

    @Operation(summary = "规则命中分布", description = "按规则分组统计命中次数与平均分")
    @GetMapping("/rules")
    public Result<List<RuleStatVO>> rules() {
        return Result.success(statsService.rules());
    }
}
