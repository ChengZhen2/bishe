package org.example.springboot.exception;

import lombok.Getter;

/**
 * 权限不足异常
 * 
 * 当用户尝试访问没有权限的资源时抛出此异常
 * 与Spring Security的AccessDeniedException区分开，避免命名冲突
 * 
 * @author system
 * @date 2025-01-27
 */
@Getter
public class AccessDeniedException extends RuntimeException {
    
    private final String code;
    private final String requiredRole;
    
    /**
     * 构造函数
     * @param message 错误消息
     */
    public AccessDeniedException(String message) {
        super(message);
        this.code = "ACCESS_DENIED";
        this.requiredRole = null;
    }
    
    /**
     * 构造函数
     * @param message 错误消息
     * @param requiredRole 需要的角色
     */
    public AccessDeniedException(String message, String requiredRole) {
        super(message);
        this.code = "ACCESS_DENIED";
        this.requiredRole = requiredRole;
    }
    
    /**
     * 构造函数
     * @param code 错误代码
     * @param message 错误消息
     * @param requiredRole 需要的角色
     */
    public AccessDeniedException(String code, String message, String requiredRole) {
        super(message);
        this.code = code;
        this.requiredRole = requiredRole;
    }
}
