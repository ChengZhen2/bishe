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
import org.example.springboot.dto.command.UserCreateDTO;
import org.example.springboot.dto.command.UserUpdateCommandDTO;
import org.example.springboot.dto.query.UserListQueryDTO;
import org.example.springboot.dto.response.UserDetailResponseDTO;
import org.example.springboot.service.AdminUserService;
import org.example.springboot.service.UserService;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员用户管理控制器
 * 
 * 功能：
 * 1. 分页查询用户列表
 * 2. 获取用户详情
 * 3. 更新用户信息
 * 4. 禁用/启用用户
 * 5. 修改用户角色
 * 6. 删除用户
 * 
 * 权限：仅ADMIN角色可访问
 * 
 * @author system
 * @date 2025-01-27
 */
@Tag(name = "管理员-用户管理", description = "管理员用户管理接口")
@RestController
@RequestMapping("/admin/user")
@Slf4j
@RequireRole("ADMIN")
public class AdminUserController {

    @Resource
    private UserService userService;

    @Resource
    private AdminUserService adminUserService;

    /**
     * 创建用户
     */
    @Operation(summary = "创建用户", description = "管理员创建新用户，支持创建普通用户、商家和管理员")
    @PostMapping
    public Result<UserDetailResponseDTO> createUser(@Valid @RequestBody UserCreateDTO createDTO) {
        log.info("管理员创建用户: username={}, userType={}", createDTO.getUsername(), createDTO.getUserType());
        UserDetailResponseDTO response = adminUserService.createUser(createDTO);
        return Result.success("用户创建成功", response);
    }

    /**
     * 分页查询用户列表
     */
    @Operation(summary = "分页查询用户列表", description = "管理员分页查询用户列表，支持多条件筛选")
    @GetMapping("/page")
    public Result<Page<UserDetailResponseDTO>> getUserPage(
            @Parameter(description = "用户名") @RequestParam(required = false) String username,
            @Parameter(description = "邮箱") @RequestParam(required = false) String email,
            @Parameter(description = "姓名") @RequestParam(required = false) String name,
            @Parameter(description = "用户类型") @RequestParam(required = false) String userType,
            @Parameter(description = "用户状态") @RequestParam(required = false) Integer status,
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Integer currentPage,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size) {
        
        log.info("管理员查询用户列表: page={}, size={}, userType={}, status={}", 
                currentPage, size, userType, status);
        
        UserListQueryDTO queryDTO = new UserListQueryDTO();
        queryDTO.setUsername(username);
        queryDTO.setEmail(email);
        queryDTO.setName(name);
        queryDTO.setUserType(userType);
        queryDTO.setStatus(status);
        queryDTO.setCurrentPage(currentPage);
        queryDTO.setSize(size);
        
        Page<UserDetailResponseDTO> response = userService.getUserPage(queryDTO);
        return Result.success(response);
    }

    /**
     * 获取用户详情
     */
    @Operation(summary = "获取用户详情", description = "管理员获取指定用户的详细信息")
    @GetMapping("/{id}")
    public Result<UserDetailResponseDTO> getUserDetail(
            @Parameter(description = "用户ID") @PathVariable Long id) {
        log.info("管理员获取用户详情: userId={}", id);
        UserDetailResponseDTO user = userService.getUserById(id);
        return Result.success(user);
    }

    /**
     * 更新用户信息
     */
    @Operation(summary = "更新用户信息", description = "管理员更新用户信息，包括角色、状态等")
    @PutMapping("/{id}")
    public Result<UserDetailResponseDTO> updateUser(
            @Parameter(description = "用户ID") @PathVariable Long id,
            @Valid @RequestBody UserUpdateCommandDTO updateDTO) {
        log.info("管理员更新用户信息: userId={}", id);
        UserDetailResponseDTO response = userService.updateUser(id, updateDTO);
        return Result.success("更新成功", response);
    }

    /**
     * 禁用用户
     */
    @Operation(summary = "禁用用户", description = "管理员禁用指定用户账号")
    @PutMapping("/{id}/disable")
    public Result<Void> disableUser(
            @Parameter(description = "用户ID") @PathVariable Long id) {
        log.info("管理员禁用用户: userId={}", id);
        userService.updateUserStatus(id, 0);
        return Result.<Void>success();
    }

    /**
     * 启用用户
     */
    @Operation(summary = "启用用户", description = "管理员启用指定用户账号")
    @PutMapping("/{id}/enable")
    public Result<Void> enableUser(
            @Parameter(description = "用户ID") @PathVariable Long id) {
        log.info("管理员启用用户: userId={}", id);
        userService.updateUserStatus(id, 1);
        return Result.<Void>success();
    }

    /**
     * 修改用户角色
     */
    @Operation(summary = "修改用户角色", description = "管理员修改用户角色（USER/SELLER/ADMIN）")
    @PutMapping("/{id}/role")
    public Result<Void> updateUserRole(
            @Parameter(description = "用户ID") @PathVariable Long id,
            @Parameter(description = "用户角色") @RequestParam String userType) {
        log.info("管理员修改用户角色: userId={}, userType={}", id, userType);
        userService.updateUserRole(id, userType);
        return Result.<Void>success();
    }

    /**
     * 删除用户
     */
    @Operation(summary = "删除用户", description = "管理员删除指定用户（不能删除管理员账号）")
    @DeleteMapping("/{id}")
    public Result<Void> deleteUser(
            @Parameter(description = "用户ID") @PathVariable Long id) {
        log.info("管理员删除用户: userId={}", id);
        userService.deleteUser(id);
        return Result.<Void>success();
    }
}
