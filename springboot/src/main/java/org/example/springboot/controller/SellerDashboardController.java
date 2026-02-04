package org.example.springboot.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.annotation.RequireRole;
import org.example.springboot.common.Result;
import org.example.springboot.dto.response.SellerStatisticsResponseDTO;
import org.example.springboot.service.SellerDashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商家数据统计控制器
 * 
 * 功能：
 * 1. 获取商家统计数据（商品、订单、销售额等）
 * 2. 获取订单状态分布
 * 3. 获取近7天订单和销售趋势
 * 
 * 权限：仅SELLER角色可访问
 * 
 * @author system
 * @date 2025-01-27
 */
@Tag(name = "商家数据统计", description = "商家数据统计接口")
@RestController
@RequestMapping("/seller/dashboard")
@Slf4j
@RequireRole("SELLER")
public class SellerDashboardController {

    @Resource
    private SellerDashboardService sellerDashboardService;

    /**
     * 获取商家统计数据
     */
    @Operation(summary = "获取商家统计数据", description = "获取商家各项数据统计信息，包括商品、订单、销售额等")
    @GetMapping("/statistics")
    public Result<SellerStatisticsResponseDTO> getStatistics() {
        log.info("获取商家统计数据");
        SellerStatisticsResponseDTO statistics = sellerDashboardService.getStatistics();
        return Result.success(statistics);
    }

    /**
     * 获取销售趋势数据
     */
    @Operation(summary = "获取销售趋势数据", description = "获取近N天的订单和销售趋势数据")
    @GetMapping("/trend")
    public Result<SellerStatisticsResponseDTO> getTrend(
            @org.springframework.web.bind.annotation.RequestParam(defaultValue = "7") Integer days) {
        log.info("获取销售趋势数据: days={}", days);
        SellerStatisticsResponseDTO statistics = sellerDashboardService.getStatistics();
        // 趋势数据已包含在统计数据中
        return Result.success(statistics);
    }
}
