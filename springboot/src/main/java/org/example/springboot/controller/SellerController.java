package org.example.springboot.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.annotation.RequireRole;
import org.example.springboot.common.Result;
import org.example.springboot.dto.command.UserPasswordUpdateCommandDTO;
import org.example.springboot.dto.command.UserUpdateCommandDTO;
import org.example.springboot.dto.response.UserDetailResponseDTO;
import org.example.springboot.service.UserService;
import org.example.springboot.util.JwtTokenUtils;
import org.springframework.web.bind.annotation.*;

/**
 * 商家个人中心控制器
 * 
 * 功能：
 * 1. 获取商家个人信息
 * 2. 更新商家个人信息
 * 3. 修改密码
 * 
 * 权限：仅SELLER角色可访问
 * 
 * @author system
 * @date 2025-01-27
 */
@Tag(name = "商家个人中心", description = "商家个人信息管理接口")
@RestController
@RequestMapping("/seller/profile")
@Slf4j
@RequireRole("SELLER")
public class SellerController {

    @Resource
    private UserService userService;

    /**
     * 获取当前商家信息
     */
    @Operation(summary = "获取当前商家信息", description = "获取当前登录商家的详细信息")
    @GetMapping("/current")
    public Result<UserDetailResponseDTO> getCurrentSeller() {
        try {
            UserDetailResponseDTO currentUser = JwtTokenUtils.getCurrentUser();
            if (currentUser == null) {
                return Result.error("未登录或登录已过期");
            }
            log.info("获取当前商家信息: {}", currentUser.getUsername());
            return Result.success(currentUser);
        } catch (Exception e) {
            log.error("获取当前商家信息失败", e);
            return Result.error("获取商家信息失败");
        }
    }

    /**
     * 更新商家信息
     */
    @Operation(summary = "更新商家信息", description = "更新当前登录商家的个人信息")
    @PutMapping
    public Result<UserDetailResponseDTO> updateSeller(@Valid @RequestBody UserUpdateCommandDTO updateDTO) {
        try {
            UserDetailResponseDTO currentUser = JwtTokenUtils.getCurrentUser();
            if (currentUser == null) {
                return Result.error("未登录或登录已过期");
            }
            
            log.info("更新商家信息: userId={}", currentUser.getId());
            UserDetailResponseDTO response = userService.updateUser(currentUser.getId(), updateDTO);
            return Result.success("更新成功", response);
        } catch (Exception e) {
            log.error("更新商家信息失败", e);
            return Result.error("更新失败: " + e.getMessage());
        }
    }

    /**
     * 修改商家密码
     */
    @Operation(summary = "修改商家密码", description = "修改当前登录商家的密码")
    @PutMapping("/password")
    public Result<Void> updatePassword(@Valid @RequestBody UserPasswordUpdateCommandDTO passwordDTO) {
        try {
            UserDetailResponseDTO currentUser = JwtTokenUtils.getCurrentUser();
            if (currentUser == null) {
                return Result.error("未登录或登录已过期");
            }
            
            log.info("修改商家密码: userId={}", currentUser.getId());
            userService.updatePassword(currentUser.getId(), passwordDTO);
            return Result.<Void>success();
        } catch (Exception e) {
            log.error("修改商家密码失败", e);
            return Result.error("密码修改失败: " + e.getMessage());
        }
    }
}

