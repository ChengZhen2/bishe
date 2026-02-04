package org.example.springboot.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 多角色权限注解（任意一个角色即可）
 * 
 * 用于标记需要多个角色中任意一个即可访问的方法或类
 * 示例：@RequireAnyRole({"ADMIN", "SELLER"}) 表示管理员或商家都可以访问
 * 
 * @author system
 * @date 2025-01-27
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireAnyRole {
    /**
     * 需要的角色列表（满足任意一个即可）
     * @return 角色名称数组，如 {"ADMIN", "SELLER"}
     */
    String[] value();
}
