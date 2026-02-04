package org.example.springboot.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.annotation.RequireRole;
import org.example.springboot.common.Result;
import org.example.springboot.dto.command.UserUpdateCommandDTO;
import org.example.springboot.dto.response.UserDetailResponseDTO;
import org.example.springboot.service.UserService;
import org.example.springboot.util.JwtTokenUtils;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 商家店铺信息控制器
 */
@Tag(name = "商家店铺信息", description = "商家店铺信息管理接口")
@RestController
@RequestMapping("/seller/shop")
@Slf4j
@RequireRole("SELLER")
public class SellerShopController {

    @Resource
    private UserService userService;

    /**
     * 获取店铺信息
     */
    @Operation(summary = "获取店铺信息", description = "获取当前登录商家的店铺信息")
    @GetMapping
    public Result<Map<String, Object>> getShopInfo() {
        try {
            UserDetailResponseDTO currentUser = JwtTokenUtils.getCurrentUser();
            if (currentUser == null) {
                return Result.error("未登录或登录已过期");
            }
            
            log.info("获取店铺信息: userId={}", currentUser.getId());
            
            // 从用户信息中提取店铺信息
            Map<String, Object> shopInfo = new HashMap<>();
            shopInfo.put("id", currentUser.getId());
            shopInfo.put("name", currentUser.getName() != null ? currentUser.getName() : "未设置店铺名称");
            shopInfo.put("description", ""); // 可以从用户表的其他字段获取
            shopInfo.put("phone", currentUser.getPhone());
            shopInfo.put("status", true);
            
            return Result.success(shopInfo);
        } catch (Exception e) {
            log.error("获取店铺信息失败", e);
            return Result.error("获取店铺信息失败");
        }
    }

    /**
     * 保存店铺信息
     */
    @Operation(summary = "保存店铺信息", description = "保存或更新当前登录商家的店铺信息")
    @PostMapping
    public Result<Map<String, Object>> saveShopInfo(@RequestBody Map<String, Object> shopData) {
        try {
            UserDetailResponseDTO currentUser = JwtTokenUtils.getCurrentUser();
            if (currentUser == null) {
                return Result.error("未登录或登录已过期");
            }
            
            log.info("保存店铺信息: userId={}", currentUser.getId());
            
            // 更新用户信息中的店铺相关字段
            UserUpdateCommandDTO updateDTO = new UserUpdateCommandDTO();
            if (shopData.containsKey("name")) {
                updateDTO.setName((String) shopData.get("name"));
            }
            if (shopData.containsKey("phone")) {
                updateDTO.setPhone((String) shopData.get("phone"));
            }
            
            userService.updateUser(currentUser.getId(), updateDTO);
            
            // 返回更新后的店铺信息
            Map<String, Object> shopInfo = new HashMap<>();
            shopInfo.put("id", currentUser.getId());
            shopInfo.put("name", shopData.get("name"));
            shopInfo.put("description", shopData.get("description"));
            shopInfo.put("phone", shopData.get("phone"));
            shopInfo.put("status", shopData.get("status"));
            
            return Result.success("保存成功", shopInfo);
        } catch (Exception e) {
            log.error("保存店铺信息失败", e);
            return Result.error("保存店铺信息失败: " + e.getMessage());
        }
    }
}
