package org.example.springboot.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 单角色权限注解
 * 
 * 用于标记需要特定角色才能访问的方法或类
 * 示例：@RequireRole("ADMIN") 表示只有管理员可以访问
 * 
 * @author system
 * @date 2025-01-27
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireRole {
    /**
     * 需要的角色
     * @return 角色名称，如 "ADMIN", "USER", "SELLER"
     */
    String value();
}
