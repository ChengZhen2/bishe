package org.example.springboot.constant;

/**
 * 角色权限常量类
 * 
 * 用于统一管理系统中所有角色和权限相关的常量
 * 支持未来扩展动态权限加载
 * 
 * @author system
 * @date 2025-01-27
 */
public class RoleConstants {
    
    /**
     * 角色定义
     */
    public static final String ROLE_USER = "USER";
    public static final String ROLE_SELLER = "SELLER";
    public static final String ROLE_ADMIN = "ADMIN";
    
    /**
     * Spring Security角色前缀
     */
    public static final String ROLE_PREFIX = "ROLE_";
    
    /**
     * 完整的角色名称（带前缀）
     */
    public static final String ROLE_USER_FULL = ROLE_PREFIX + ROLE_USER;
    public static final String ROLE_SELLER_FULL = ROLE_PREFIX + ROLE_SELLER;
    public static final String ROLE_ADMIN_FULL = ROLE_PREFIX + ROLE_ADMIN;
    
    /**
     * 权限不足错误消息
     */
    public static final String ACCESS_DENIED_MESSAGE = "权限不足，无法访问该资源";
    public static final String UNAUTHORIZED_MESSAGE = "未登录或登录已过期，请重新登录";
    
    /**
     * 私有构造函数，防止实例化
     */
    private RoleConstants() {
        throw new UnsupportedOperationException("常量类不允许实例化");
    }
}
