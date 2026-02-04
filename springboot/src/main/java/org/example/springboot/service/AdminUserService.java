package org.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.dto.command.UserCreateDTO;
import org.example.springboot.dto.response.UserDetailResponseDTO;
import org.example.springboot.entity.User;
import org.example.springboot.enums.UserStatus;
import org.example.springboot.enums.UserType;
import org.example.springboot.exception.BusinessException;
import org.example.springboot.mapper.UserMapper;
import org.example.springboot.service.convert.UserConvert;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 管理员用户管理业务逻辑层
 * 
 * @author system
 * @date 2025-01-27
 */
@Slf4j
@Service
public class AdminUserService {

    @Resource
    private UserMapper userMapper;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 批量禁用用户
     * 
     * @param userIds 用户ID列表
     */
    @Transactional(rollbackFor = Exception.class)
    public void batchDisableUsers(List<Long> userIds) {
        log.info("批量禁用用户: count={}", userIds.size());
        
        for (Long userId : userIds) {
            User user = userMapper.selectById(userId);
            if (user == null) {
                log.warn("用户不存在，跳过: userId={}", userId);
                continue;
            }
            
            // 防止禁用管理员
            if (user.isAdmin()) {
                log.warn("不能禁用管理员，跳过: userId={}", userId);
                continue;
            }
            
            user.setStatus(0);
            user.setUpdatedAt(LocalDateTime.now());
            userMapper.updateById(user);
        }
        
        log.info("批量禁用用户完成");
    }

    /**
     * 批量启用用户
     * 
     * @param userIds 用户ID列表
     */
    @Transactional(rollbackFor = Exception.class)
    public void batchEnableUsers(List<Long> userIds) {
        log.info("批量启用用户: count={}", userIds.size());
        
        for (Long userId : userIds) {
            User user = userMapper.selectById(userId);
            if (user == null) {
                log.warn("用户不存在，跳过: userId={}", userId);
                continue;
            }
            
            user.setStatus(1);
            user.setUpdatedAt(LocalDateTime.now());
            userMapper.updateById(user);
        }
        
        log.info("批量启用用户完成");
    }

    /**
     * 批量修改用户角色
     * 
     * @param userIds 用户ID列表
     * @param userType 目标角色
     */
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateUserRoles(List<Long> userIds, String userType) {
        log.info("批量修改用户角色: count={}, userType={}", userIds.size(), userType);
        
        // 验证用户类型
        if (!UserType.isValidCode(userType)) {
            throw new BusinessException("无效的用户类型");
        }
        
        for (Long userId : userIds) {
            User user = userMapper.selectById(userId);
            if (user == null) {
                log.warn("用户不存在，跳过: userId={}", userId);
                continue;
            }
            
            // 防止修改管理员角色
            if (user.isAdmin() && !UserType.ADMIN.getCode().equals(userType)) {
                log.warn("不能修改管理员角色，跳过: userId={}", userId);
                continue;
            }
            
            user.setUserType(userType);
            user.setUpdatedAt(LocalDateTime.now());
            userMapper.updateById(user);
        }
        
        log.info("批量修改用户角色完成");
    }

    /**
     * 查询用户统计信息
     * 
     * @return 用户统计信息
     */
    public java.util.Map<String, Object> getUserStatistics() {
        log.info("查询用户统计信息");
        
        java.util.Map<String, Object> statistics = new java.util.HashMap<>();
        
        // 总用户数
        Long totalUsers = userMapper.selectCount(null);
        statistics.put("totalUsers", totalUsers);
        
        // 各角色用户数
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUserType, UserType.USER.getCode());
        Long userCount = userMapper.selectCount(wrapper);
        statistics.put("userCount", userCount);
        
        wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUserType, UserType.SELLER.getCode());
        Long sellerCount = userMapper.selectCount(wrapper);
        statistics.put("sellerCount", sellerCount);
        
        wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUserType, UserType.ADMIN.getCode());
        Long adminCount = userMapper.selectCount(wrapper);
        statistics.put("adminCount", adminCount);
        
        // 正常用户数
        wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getStatus, 1);
        Long activeUsers = userMapper.selectCount(wrapper);
        statistics.put("activeUsers", activeUsers);
        
        // 禁用用户数
        wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getStatus, 0);
        Long disabledUsers = userMapper.selectCount(wrapper);
        statistics.put("disabledUsers", disabledUsers);
        
        return statistics;
    }

    /**
     * 创建用户（管理员功能）
     * 
     * @param createDTO 用户创建DTO
     * @return 创建的用户信息
     */
    @Transactional(rollbackFor = Exception.class)
    public UserDetailResponseDTO createUser(UserCreateDTO createDTO) {
        log.info("管理员创建用户: username={}, userType={}", createDTO.getUsername(), createDTO.getUserType());
        
        // 验证用户类型
        if (!UserType.isValidCode(createDTO.getUserType())) {
            throw new BusinessException("无效的用户类型");
        }
        
        // 检查用户名是否存在
        LambdaQueryWrapper<User> usernameQuery = new LambdaQueryWrapper<>();
        usernameQuery.eq(User::getUsername, createDTO.getUsername());
        if (userMapper.selectCount(usernameQuery) > 0) {
            throw new BusinessException("用户名已存在");
        }
        
        // 检查邮箱是否存在
        LambdaQueryWrapper<User> emailQuery = new LambdaQueryWrapper<>();
        emailQuery.eq(User::getEmail, createDTO.getEmail());
        if (userMapper.selectCount(emailQuery) > 0) {
            throw new BusinessException("邮箱已被注册");
        }
        
        // 创建用户
        String encodedPassword = passwordEncoder.encode(createDTO.getPassword());
        User user = User.builder()
                .username(createDTO.getUsername())
                .password(encodedPassword)
                .email(createDTO.getEmail())
                .phone(createDTO.getPhone())
                .name(createDTO.getNickname())
                .sex(createDTO.getSex())
                .userType(createDTO.getUserType())
                .role(createDTO.getUserType()) // 同时设置role字段，保持与userType一致
                .status(createDTO.getStatus() != null ? createDTO.getStatus() : UserStatus.NORMAL.getCode())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        
        userMapper.insert(user);
        log.info("管理员创建用户成功: userId={}, username={}", user.getId(), user.getUsername());
        
        return UserConvert.entityToDetailResponse(user);
    }

}
