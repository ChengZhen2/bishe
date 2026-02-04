package org.example.springboot.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.annotation.RequireAllRoles;
import org.example.springboot.annotation.RequireAnyRole;
import org.example.springboot.annotation.RequireRole;
import org.example.springboot.constant.RoleConstants;
import org.example.springboot.exception.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;
import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 角色权限拦截器
 * 
 * 功能：
 * 1. 基于JWT Token的角色验证
 * 2. 支持方法级和类级别的权限控制
 * 3. 支持三种权限注解：@RequireRole, @RequireAnyRole, @RequireAllRoles
 * 4. 动态权限加载（支持未来扩展）
 * 
 * 工作流程：
 * 1. 在请求处理前拦截
 * 2. 检查HandlerMethod上的权限注解
 * 3. 从Spring Security上下文获取当前用户角色
 * 4. 验证用户角色是否满足要求
 * 5. 权限不足时抛出AccessDeniedException
 * 
 * @author system
 * @date 2025-01-27
 */
@Slf4j
@Component
public class RoleInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 只处理HandlerMethod类型的handler（Controller方法）
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        
        // 获取当前用户认证信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        // 如果未认证，跳过权限检查（由Spring Security处理）
        if (authentication == null || !authentication.isAuthenticated() || 
            "anonymousUser".equals(authentication.getPrincipal())) {
            log.debug("用户未认证，跳过权限检查");
            return true;
        }

        // 获取用户角色集合
        Set<String> userRoles = getUserRoles(authentication);
        log.debug("当前用户角色: {}", userRoles);

        // 检查方法级别的注解（优先级高于类级别）
        if (checkMethodAnnotations(handlerMethod, userRoles)) {
            return true;
        }

        // 检查类级别的注解
        checkClassAnnotations(handlerMethod, userRoles);

        return true;
    }

    /**
     * 从Spring Security认证对象中获取用户角色
     * 
     * @param authentication Spring Security认证对象
     * @return 用户角色集合（去除ROLE_前缀）
     */
    private Set<String> getUserRoles(Authentication authentication) {
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        
        return authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.startsWith(RoleConstants.ROLE_PREFIX))
                .map(authority -> authority.substring(RoleConstants.ROLE_PREFIX.length()))
                .collect(Collectors.toSet());
    }

    /**
     * 检查方法级别的权限注解
     * 
     * @param handlerMethod 处理方法
     * @param userRoles 用户角色集合
     * @return 如果方法上有注解且已通过验证返回true，否则返回false
     */
    private boolean checkMethodAnnotations(HandlerMethod handlerMethod, Set<String> userRoles) {
        // 检查 @RequireRole
        RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);
        if (requireRole != null) {
            checkRequireRole(requireRole.value(), userRoles);
            return true;
        }

        // 检查 @RequireAnyRole
        RequireAnyRole requireAnyRole = handlerMethod.getMethodAnnotation(RequireAnyRole.class);
        if (requireAnyRole != null) {
            checkRequireAnyRole(requireAnyRole.value(), userRoles);
            return true;
        }

        // 检查 @RequireAllRoles
        RequireAllRoles requireAllRoles = handlerMethod.getMethodAnnotation(RequireAllRoles.class);
        if (requireAllRoles != null) {
            checkRequireAllRoles(requireAllRoles.value(), userRoles);
            return true;
        }

        return false;
    }

    /**
     * 检查类级别的权限注解
     * 
     * @param handlerMethod 处理方法
     * @param userRoles 用户角色集合
     */
    private void checkClassAnnotations(HandlerMethod handlerMethod, Set<String> userRoles) {
        Class<?> controllerClass = handlerMethod.getBeanType();

        // 检查 @RequireRole
        RequireRole requireRole = controllerClass.getAnnotation(RequireRole.class);
        if (requireRole != null) {
            checkRequireRole(requireRole.value(), userRoles);
            return;
        }

        // 检查 @RequireAnyRole
        RequireAnyRole requireAnyRole = controllerClass.getAnnotation(RequireAnyRole.class);
        if (requireAnyRole != null) {
            checkRequireAnyRole(requireAnyRole.value(), userRoles);
            return;
        }

        // 检查 @RequireAllRoles
        RequireAllRoles requireAllRoles = controllerClass.getAnnotation(RequireAllRoles.class);
        if (requireAllRoles != null) {
            checkRequireAllRoles(requireAllRoles.value(), userRoles);
        }
    }

    /**
     * 检查单角色权限
     * 
     * @param requiredRole 需要的角色
     * @param userRoles 用户角色集合
     */
    private void checkRequireRole(String requiredRole, Set<String> userRoles) {
        if (!userRoles.contains(requiredRole)) {
            log.warn("权限不足：需要角色 {}，当前用户角色: {}", requiredRole, userRoles);
            throw new AccessDeniedException(
                    RoleConstants.ACCESS_DENIED_MESSAGE + "，需要角色: " + requiredRole,
                    requiredRole
            );
        }
        log.debug("权限验证通过：用户拥有角色 {}", requiredRole);
    }

    /**
     * 检查多角色权限（任意一个即可）
     * 
     * @param requiredRoles 需要的角色数组
     * @param userRoles 用户角色集合
     */
    private void checkRequireAnyRole(String[] requiredRoles, Set<String> userRoles) {
        boolean hasAnyRole = Arrays.stream(requiredRoles)
                .anyMatch(userRoles::contains);

        if (!hasAnyRole) {
            log.warn("权限不足：需要角色 {} 中的任意一个，当前用户角色: {}", 
                    Arrays.toString(requiredRoles), userRoles);
            throw new AccessDeniedException(
                    RoleConstants.ACCESS_DENIED_MESSAGE + "，需要角色: " + Arrays.toString(requiredRoles) + " 中的任意一个",
                    Arrays.toString(requiredRoles)
            );
        }
        log.debug("权限验证通过：用户拥有角色 {} 中的至少一个", Arrays.toString(requiredRoles));
    }

    /**
     * 检查多角色权限（需要所有角色）
     * 
     * @param requiredRoles 需要的角色数组
     * @param userRoles 用户角色集合
     */
    private void checkRequireAllRoles(String[] requiredRoles, Set<String> userRoles) {
        Set<String> requiredSet = Arrays.stream(requiredRoles).collect(Collectors.toSet());
        boolean hasAllRoles = userRoles.containsAll(requiredSet);

        if (!hasAllRoles) {
            Set<String> missingRoles = requiredSet.stream()
                    .filter(role -> !userRoles.contains(role))
                    .collect(Collectors.toSet());
            
            log.warn("权限不足：需要所有角色 {}，当前用户角色: {}，缺少角色: {}", 
                    Arrays.toString(requiredRoles), userRoles, missingRoles);
            throw new AccessDeniedException(
                    RoleConstants.ACCESS_DENIED_MESSAGE + "，需要所有角色: " + Arrays.toString(requiredRoles) + 
                    "，缺少角色: " + missingRoles,
                    Arrays.toString(requiredRoles)
            );
        }
        log.debug("权限验证通过：用户拥有所有角色 {}", Arrays.toString(requiredRoles));
    }
}
