package org.example.springboot.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.common.Result;
import org.example.springboot.util.JwtTokenUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 测试控制器
 * 用于测试登录和权限验证
 * 
 * @author system
 * @date 2025-01-27
 */
@Tag(name = "测试接口")
@RestController
@RequestMapping("/test")
@Slf4j
public class TestController {

    /**
     * 测试登录状态
     */
    @Operation(summary = "测试登录状态", description = "测试当前用户是否已登录")
    @GetMapping("/auth")
    public Result<?> testAuth() {
        try {
            var currentUser = JwtTokenUtils.getCurrentUser();
            if (currentUser != null) {
                return Result.success("已登录", currentUser);
            } else {
                return Result.error("未登录");
            }
        } catch (Exception e) {
            log.error("测试登录状态失败", e);
            return Result.error("测试失败: " + e.getMessage());
        }
    }

    /**
     * 测试健康检查
     */
    @Operation(summary = "健康检查", description = "测试服务是否正常运行")
    @GetMapping("/health")
    public Result<String> health() {
        return Result.success("服务正常运行");
    }
}
