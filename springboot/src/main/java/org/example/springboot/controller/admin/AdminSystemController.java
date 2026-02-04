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
import org.example.springboot.dto.command.ShopCategoryCreateDTO;
import org.example.springboot.dto.command.ShopCategoryUpdateDTO;
import org.example.springboot.dto.response.ShopCategoryResponseDTO;
import org.example.springboot.service.ShopCategoryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理员系统设置控制器
 * 
 * 功能：
 * 1. 分类管理（商品分类的增删改查）
 * 2. 地区管理（待实现）
 * 3. 参数配置（待实现）
 * 
 * 权限：仅ADMIN角色可访问
 * 
 * @author system
 * @date 2025-01-27
 */
@Tag(name = "管理员-系统设置", description = "管理员系统设置接口")
@RestController
@RequestMapping("/admin/system")
@Slf4j
@RequireRole("ADMIN")
public class AdminSystemController {

    @Resource
    private ShopCategoryService shopCategoryService;

    // ========== 分类管理 ==========

    /**
     * 分页查询分类列表
     */
    @Operation(summary = "分页查询分类列表", description = "管理员分页查询商品分类列表")
    @GetMapping("/category/page")
    public Result<Page<ShopCategoryResponseDTO>> getCategoryPage(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "分类名称") @RequestParam(required = false) String name,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        
        log.info("管理员查询分类列表: current={}, size={}", current, size);
        Page<ShopCategoryResponseDTO> result = shopCategoryService.getCategoryPage(current, size, name, status);
        return Result.success(result);
    }

    /**
     * 获取所有分类列表
     */
    @Operation(summary = "获取所有分类列表", description = "管理员获取所有商品分类列表")
    @GetMapping("/category/list")
    public Result<List<ShopCategoryResponseDTO>> getAllCategories() {
        log.info("管理员获取所有分类列表");
        List<ShopCategoryResponseDTO> categories = shopCategoryService.getAllCategories();
        return Result.success(categories);
    }

    /**
     * 获取分类详情
     */
    @Operation(summary = "获取分类详情", description = "管理员获取分类详情")
    @GetMapping("/category/{id}")
    public Result<ShopCategoryResponseDTO> getCategoryById(
            @Parameter(description = "分类ID") @PathVariable Long id) {
        log.info("管理员获取分类详情: categoryId={}", id);
        ShopCategoryResponseDTO category = shopCategoryService.getCategoryById(id);
        return Result.success(category);
    }

    /**
     * 创建分类
     */
    @Operation(summary = "创建分类", description = "管理员创建商品分类")
    @PostMapping("/category")
    public Result<Void> createCategory(@Valid @RequestBody ShopCategoryCreateDTO dto) {
        log.info("管理员创建分类: {}", dto.getName());
        shopCategoryService.createCategory(dto);
        return Result.<Void>success();
    }

    /**
     * 更新分类
     */
    @Operation(summary = "更新分类", description = "管理员更新商品分类")
    @PutMapping("/category")
    public Result<Void> updateCategory(@Valid @RequestBody ShopCategoryUpdateDTO dto) {
        log.info("管理员更新分类: categoryId={}", dto.getId());
        shopCategoryService.updateCategory(dto);
        return Result.<Void>success();
    }

    /**
     * 删除分类
     */
    @Operation(summary = "删除分类", description = "管理员删除商品分类")
    @DeleteMapping("/category/{id}")
    public Result<Void> deleteCategory(
            @Parameter(description = "分类ID") @PathVariable Long id) {
        log.info("管理员删除分类: categoryId={}", id);
        shopCategoryService.deleteCategory(id);
        return Result.<Void>success();
    }

    /**
     * 更新分类状态
     */
    @Operation(summary = "更新分类状态", description = "管理员更新分类启用/禁用状态")
    @PutMapping("/category/{id}/status")
    public Result<Void> updateCategoryStatus(
            @Parameter(description = "分类ID") @PathVariable Long id,
            @Parameter(description = "状态 0禁用 1启用") @RequestParam Integer status) {
        log.info("管理员更新分类状态: categoryId={}, status={}", id, status);
        shopCategoryService.updateCategoryStatus(id, status);
        return Result.<Void>success();
    }

    /**
     * 批量更新分类状态
     */
    @Operation(summary = "批量更新分类状态", description = "管理员批量更新分类状态")
    @PutMapping("/category/batch/status")
    public Result<Void> batchUpdateCategoryStatus(
            @Parameter(description = "分类ID列表") @RequestParam List<Long> ids,
            @Parameter(description = "状态 0禁用 1启用") @RequestParam Integer status) {
        log.info("管理员批量更新分类状态: count={}, status={}", ids.size(), status);
        shopCategoryService.batchUpdateStatus(ids, status);
        return Result.<Void>success();
    }

    // ========== 地区管理（待实现） ==========

    /**
     * 获取地区列表
     */
    @Operation(summary = "获取地区列表", description = "管理员获取地区列表（待实现）")
    @GetMapping("/region/list")
    public Result<?> getRegionList() {
        log.info("管理员查询地区列表");
        // TODO: 实现地区管理
        return Result.error("地区管理功能待实现");
    }

    // ========== 参数配置（待实现） ==========

    /**
     * 获取系统参数
     */
    @Operation(summary = "获取系统参数", description = "管理员获取系统参数配置（待实现）")
    @GetMapping("/config")
    public Result<?> getSystemConfig() {
        log.info("管理员查询系统参数");
        // TODO: 实现参数配置
        return Result.error("参数配置功能待实现");
    }

    /**
     * 更新系统参数
     */
    @Operation(summary = "更新系统参数", description = "管理员更新系统参数配置（待实现）")
    @PutMapping("/config")
    public Result<Void> updateSystemConfig(@RequestBody Object config) {
        log.info("管理员更新系统参数");
        // TODO: 实现参数配置更新
        return Result.error("参数配置功能待实现");
    }
}
