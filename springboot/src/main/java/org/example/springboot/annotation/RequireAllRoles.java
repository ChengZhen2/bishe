package org.example.springboot.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 多角色权限注解（需要所有角色）
 * 
 * 用于标记需要同时拥有多个角色才能访问的方法或类
 * 示例：@RequireAllRoles({"ADMIN", "SELLER"}) 表示需要同时是管理员和商家
 * 
 * 注意：此注解在实际业务中较少使用，因为一个用户通常只有一个角色
 * 主要用于支持未来可能的动态权限扩展
 * 
 * @author system
 * @date 2025-01-27
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireAllRoles {
    /**
     * 需要的角色列表（需要同时拥有所有角色）
     * @return 角色名称数组，如 {"ADMIN", "SELLER"}
     */
    String[] value();
}
