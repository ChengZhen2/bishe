package org.example.springboot.util;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.entity.User;
import org.example.springboot.enums.UserStatus;
import org.example.springboot.enums.UserType;
import org.example.springboot.mapper.UserMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;

/**
 * 管理员账号初始化工具
 * 应用启动时自动检查并创建默认管理员账号
 * 
 * @author system
 * @date 2025-01-27
 */
@Slf4j
@Component
public class AdminInitializer implements CommandLineRunner {

    @Resource
    private UserMapper userMapper;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public void run(String... args) throws Exception {
        initializeAdminAccount();
    }

    /**
     * 初始化管理员账号
     */
    private void initializeAdminAccount() {
        try {
            // 检查管理员账号是否存在
            LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(User::getUsername, "admin")
                    .or()
                    .eq(User::getUserType, UserType.ADMIN.getCode());
            
            User existingAdmin = userMapper.selectOne(queryWrapper);
            
            if (existingAdmin == null) {
                // 创建默认管理员账号
                User admin = User.builder()
                        .username("admin")
                        .password(passwordEncoder.encode("123456"))  // 默认密码：123456
                        .email("admin@example.com")
                        .name("系统管理员")
                        .userType(UserType.ADMIN.getCode())
                        .status(UserStatus.NORMAL.getCode())
                        .createdAt(LocalDateTime.now())
                        .updatedAt(LocalDateTime.now())
                        .build();
                
                userMapper.insert(admin);
                log.info("默认管理员账号创建成功: username=admin, password=123456");
            } else {
                // 如果管理员存在但密码不是123456，则更新密码
                if (!passwordEncoder.matches("123456", existingAdmin.getPassword())) {
                    existingAdmin.setPassword(passwordEncoder.encode("123456"));
                    existingAdmin.setUpdatedAt(LocalDateTime.now());
                    userMapper.updateById(existingAdmin);
                    log.info("管理员密码已重置为默认密码: username={}, password=123456", existingAdmin.getUsername());
                } else {
                    log.info("管理员账号已存在: username={}", existingAdmin.getUsername());
                }
            }
        } catch (Exception e) {
            log.error("初始化管理员账号失败", e);
        }
    }
}
