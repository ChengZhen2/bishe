package org.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.annotation.RequireRole;
import org.example.springboot.common.Result;
import org.example.springboot.dto.command.ShopProductCreateCommandDTO;
import org.example.springboot.dto.command.ShopProductUpdateCommandDTO;
import org.example.springboot.dto.query.ShopProductListQueryDTO;
import org.example.springboot.dto.response.ShopProductDetailResponseDTO;
import org.example.springboot.dto.response.ShopProductListResponseDTO;
import org.example.springboot.service.ShopProductService;
import org.example.springboot.util.JwtTokenUtils;
import org.springframework.web.bind.annotation.*;

/**
 * 商家商品管理控制器
 * 
 * 功能：
 * 1. 创建商品
 * 2. 更新商品
 * 3. 删除商品
 * 4. 获取商品详情
 * 5. 分页查询商家商品列表
 * 6. 上架/下架商品
 * 7. 更新商品库存
 * 
 * 权限：仅SELLER角色可访问
 * 注意：商家只能管理自己的商品
 * 
 * @author system
 * @date 2025-01-27
 */
@Tag(name = "商家商品管理", description = "商家商品管理接口")
@RestController
@RequestMapping("/seller/product")
@Slf4j
@RequireRole("SELLER")
public class SellerProductController {

    @Resource
    private ShopProductService shopProductService;

    /**
     * 创建商品
     */
    @Operation(summary = "创建商品", description = "商家创建新商品")
    @PostMapping
    public Result<ShopProductDetailResponseDTO> createProduct(@Valid @RequestBody ShopProductCreateCommandDTO dto) {
        Long sellerId = JwtTokenUtils.getCurrentUserId();
        log.info("商家创建商品: sellerId={}, title={}", sellerId, dto.getTitle());
        ShopProductDetailResponseDTO result = shopProductService.createProduct(dto);
        return Result.success("商品创建成功", result);
    }

    /**
     * 更新商品
     */
    @Operation(summary = "更新商品", description = "商家更新自己的商品信息")
    @PutMapping("/{id}")
    public Result<ShopProductDetailResponseDTO> updateProduct(
            @Parameter(description = "商品ID") @PathVariable String id,
            @Valid @RequestBody ShopProductUpdateCommandDTO dto) {
        Long sellerId = JwtTokenUtils.getCurrentUserId();
        log.info("商家更新商品: sellerId={}, productId={}", sellerId, id);
        
//        // 验证商品是否属于当前商家（需要在Service中实现）
//        shopProductService.verifyProductOwner(id, sellerId);
//
        ShopProductDetailResponseDTO result = shopProductService.updateProduct(id, dto);
        return Result.success("商品更新成功", result);
    }

    /**
     * 删除商品
     */
    @Operation(summary = "删除商品", description = "商家删除自己的商品")
    @DeleteMapping("/{id}")
    public Result<Void> deleteProduct(@Parameter(description = "商品ID") @PathVariable String id) {
        log.info("商家删除商品:  productId={}",  id);
        shopProductService.deleteProduct(id);
        return Result.<Void>success();
    }

    /**
     * 获取商品详情
     */
    @Operation(summary = "获取商品详情", description = "商家获取自己商品的详细信息")
    @GetMapping("/{id}")
    public Result<ShopProductDetailResponseDTO> getProductDetail(
            @Parameter(description = "商品ID") @PathVariable String id) {
        Long sellerId = JwtTokenUtils.getCurrentUserId();
        log.info("商家获取商品详情: sellerId={}, productId={}", sellerId, id);
        
        // 验证商品是否属于当前商家
        shopProductService.verifyProductOwner(id, sellerId);
        
        ShopProductDetailResponseDTO result = shopProductService.getProductDetailById(id);
        return Result.success(result);
    }

    /**
     * 分页查询商家商品列表
     */
    @Operation(summary = "分页查询商家商品列表", description = "商家分页查询自己的商品列表")
    @GetMapping("/page")
    public Result<Page<ShopProductListResponseDTO>> getProductPage(@Valid ShopProductListQueryDTO queryDTO) {
        Long sellerId = JwtTokenUtils.getCurrentUserId();
        log.info("商家分页查询商品列表: sellerId={}, page={}, pageSize={}", 
                sellerId, queryDTO.getPage(), queryDTO.getPageSize());
        
        Page<ShopProductListResponseDTO> result = shopProductService.getSellerProductPage(queryDTO, sellerId);
        return Result.success(result);
    }

    /**
     * 上架商品
     */
    @Operation(summary = "上架商品", description = "商家上架自己的商品")
    @PutMapping("/{id}/on-shelf")
    public Result<Void> onShelfProduct(@Parameter(description = "商品ID") @PathVariable String id) {
        log.info("商家上架商品:,productId={}", id);
        

        
        shopProductService.onShelfProduct(id);
        return Result.<Void>success();
    }

    /**
     * 下架商品
     */
    @Operation(summary = "下架商品", description = "商家下架自己的商品")
    @PutMapping("/{id}/off-shelf")
    public Result<Void> offShelfProduct(@Parameter(description = "商品ID") @PathVariable String id) {

        log.info("商家下架商品: productId={}",  id);
        
        // 验证商品是否属于当前商家

        
        shopProductService.offShelfProduct(id);
        return Result.<Void>success();
    }

    /**
     * 更新商品库存
     */
    @Operation(summary = "更新商品库存", description = "商家更新自己商品的库存数量")
    @PutMapping("/{id}/stock")
    public Result<Void> updateStock(
            @Parameter(description = "商品ID") @PathVariable String id,
            @Parameter(description = "库存数量") @RequestParam Integer quantity) {
        Long sellerId = JwtTokenUtils.getCurrentUserId();
        log.info("商家更新商品库存: sellerId={}, productId={}, quantity={}", sellerId, id, quantity);
        
        // 验证商品是否属于当前商家
        shopProductService.verifyProductOwner(id, sellerId);
        
        shopProductService.updateStock(id, quantity);
        return Result.<Void>success();
    }
}
