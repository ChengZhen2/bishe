package org.example.springboot.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.annotation.RequireRole;
import org.example.springboot.common.Result;
import org.example.springboot.dto.command.ProductReviewCommandDTO;
import org.example.springboot.dto.query.ShopProductListQueryDTO;
import org.example.springboot.dto.response.ShopProductDetailResponseDTO;
import org.example.springboot.dto.response.ShopProductListResponseDTO;
import org.example.springboot.service.ShopProductService;
import org.example.springboot.util.JwtTokenUtils;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员商品审核控制器
 * 
 * 功能：
 * 1. 分页查询待审核商品列表
 * 2. 获取商品详情（用于审核）
 * 3. 审核通过商品
 * 4. 审核拒绝商品
 * 5. 查询审核历史
 * 
 * 权限：仅ADMIN角色可访问
 * 
 * @author system
 * @date 2025-01-27
 */
@Tag(name = "管理员-商品审核", description = "管理员商品审核管理接口")
@RestController
@RequestMapping("/admin/reviews")
@Slf4j
@RequireRole("ADMIN")
public class AdminReviewController {

    @Resource
    private ShopProductService shopProductService;

    /**
     * 分页查询待审核商品列表
     * 

     */
    @Operation(summary = "分页查询待审核商品列表", description = "管理员分页查询待审核的商品列表")
    @GetMapping("/pending/page")
    public Result<Page<ShopProductListResponseDTO>> getPendingReviewPage(
            @Parameter(description = "商品标题") @RequestParam(required = false) String title,
            @Parameter(description = "分类ID") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer pageSize) {
        
        log.info("管理员查询待审核商品列表: page={}, pageSize={}", page, pageSize);
        
        ShopProductListQueryDTO queryDTO = new ShopProductListQueryDTO();
        queryDTO.setTitle(title);
        queryDTO.setCategoryId(categoryId);
        queryDTO.setPage(page);
        queryDTO.setPageSize(pageSize);
        // 查询下架状态的商品（假设为待审核）
        queryDTO.setStatus(0);
        
        Page<ShopProductListResponseDTO> result = shopProductService.getProductPage(queryDTO);
        return Result.success(result);
    }

    /**
     * 获取商品详情（用于审核）
     */
    @Operation(summary = "获取商品详情", description = "管理员获取商品详情用于审核")
    @GetMapping("/product/{id}")
    public Result<ShopProductDetailResponseDTO> getProductDetail(
            @Parameter(description = "商品ID") @PathVariable String id) {
        log.info("管理员获取商品详情用于审核: productId={}", id);
        ShopProductDetailResponseDTO product = shopProductService.getProductDetailById(id);
        return Result.success(product);
    }

    /**
     * 审核通过商品
     */
    @Operation(summary = "审核通过商品", description = "管理员审核通过商品，商品将上架")
    @PutMapping("/product/{id}/approve")
    public Result<Void> approveProduct(
            @Parameter(description = "商品ID") @PathVariable String id,
            @Valid @RequestBody ProductReviewCommandDTO reviewDTO) {
        Long adminId = JwtTokenUtils.getCurrentUserId();
        log.info("管理员审核通过商品: adminId={}, productId={}, comment={}", 
                adminId, id, reviewDTO.getReviewComment());
        
        // 审核通过，商品上架
        shopProductService.onShelfProduct(id);
        
        // TODO: 记录审核日志
        // auditLogService.recordProductReview(id, adminId, 1, reviewDTO.getReviewComment());
        
        return Result.<Void>success();
    }

    /**
     * 审核拒绝商品
     */
    @Operation(summary = "审核拒绝商品", description = "管理员审核拒绝商品，商品保持下架状态")
    @PutMapping("/product/{id}/reject")
    public Result<Void> rejectProduct(
            @Parameter(description = "商品ID") @PathVariable String id,
            @Valid @RequestBody ProductReviewCommandDTO reviewDTO) {
        Long adminId = JwtTokenUtils.getCurrentUserId();
        log.info("管理员审核拒绝商品: adminId={}, productId={}, comment={}", 
                adminId, id, reviewDTO.getReviewComment());
        
        // 审核拒绝，商品保持下架状态
        // 商品已经是下架状态，不需要额外操作
        
        // TODO: 记录审核日志
        // auditLogService.recordProductReview(id, adminId, 2, reviewDTO.getReviewComment());
        
        return Result.<Void>success();
    }

    /**
     * 查询审核历史
     * 
     * 注意：需要审核日志表支持，当前为占位方法
     */
    @Operation(summary = "查询审核历史", description = "管理员查询商品审核历史记录")
    @GetMapping("/history/page")
    public Result<Page<?>> getReviewHistoryPage(
            @Parameter(description = "商品ID") @RequestParam(required = false) String productId,
            @Parameter(description = "审核结果") @RequestParam(required = false) Integer reviewResult,
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer pageSize) {
        
        log.info("管理员查询审核历史: page={}, pageSize={}, productId={}", page, pageSize, productId);
        
        // TODO: 实现审核历史查询
        // Page<ReviewHistoryResponseDTO> result = auditLogService.getReviewHistoryPage(...);
        // return Result.success(result);
        
        return Result.error("审核历史功能待实现");
    }
}
