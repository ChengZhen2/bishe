package org.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.annotation.RequireRole;
import org.example.springboot.common.Result;
import org.example.springboot.dto.response.OrderListResponseDTO;
import org.example.springboot.dto.response.OrderResponseDTO;
import org.example.springboot.service.OrderService;
import org.example.springboot.util.JwtTokenUtils;
import org.springframework.web.bind.annotation.*;

/**
 * 商家订单管理控制器
 * 
 * 功能：
 * 1. 获取订单详情
 * 2. 分页查询商家订单列表
 * 3. 发货（商家）
 * 4. 查看订单统计
 * 
 * 权限：仅SELLER角色可访问
 * 注意：商家只能管理包含自己商品的订单
 * 
 * @author system
 * @date 2025-01-27
 */
@Tag(name = "商家订单管理", description = "商家订单管理接口")
@RestController
@RequestMapping("/seller/order")
@Slf4j
@RequireRole("SELLER")
public class SellerOrderController {

    @Resource
    private OrderService orderService;

    /**
     * 获取订单详情
     */
    @Operation(summary = "获取订单详情", description = "商家获取包含自己商品的订单详情")
    @GetMapping("/{id}")
    public Result<OrderResponseDTO> getOrderDetail(@Parameter(description = "订单ID") @PathVariable Long id) {
        log.info("商家获取订单详情:  orderId={}",  id);

        OrderResponseDTO result = orderService.getOrderDetail(id, null, true);
        return Result.success(result);
    }

    /**
     * 分页查询商家订单列表
     */
    @Operation(summary = "分页查询商家订单列表", description = "商家分页查询包含自己商品的订单列表")
    @GetMapping("/page")
    public Result<Page<OrderListResponseDTO>> getOrderPage(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "订单状态") @RequestParam(required = false) Integer status,
            @Parameter(description = "订单号") @RequestParam(required = false) String orderNo) {
        log.info("商家分页查询订单列表: page={}, size={}, status={}, orderNo={}",
                 current, size, status, orderNo);
        
        Page<OrderListResponseDTO> result = orderService.getSellerOrderPage(current, size, status, orderNo);
        return Result.success(result);
    }

    /**
     * 发货（商家）
     */
    @Operation(summary = "订单发货", description = "商家对包含自己商品的订单进行发货")
    @PutMapping("/{id}/ship")
    public Result<Void> shipOrder(
            @Parameter(description = "订单ID") @PathVariable Long id,
            @Parameter(description = "物流单号") @RequestParam String logisticsNo) {
//        Long sellerId = JwtTokenUtils.getCurrentUserId();
        log.info("商家订单发货: orderId={}, logisticsNo={}", id, logisticsNo);
        
        // 验证订单是否包含当前商家的商品
//        orderService.verifyOrderSeller(id, sellerId);
        
        orderService.shipOrder(id, logisticsNo);
        return Result.<Void>success();
    }
}
