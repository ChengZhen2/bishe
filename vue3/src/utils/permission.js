/**
 * 权限管理工具函数
 * 用于路由权限、按钮权限等权限检查
 */

import { useUserStore } from '@/store/user'

/**
 * 角色常量
 */
export const ROLES = {
  ADMIN: 'ADMIN',
  USER: 'USER'
}

/**
 * 检查用户是否有指定角色
 * @param {String|Array} roles - 允许的角色（单个角色字符串或角色数组）
 * @returns {Boolean}
 */
export function hasRole(roles) {
  const userStore = useUserStore()
  const userRole = userStore.userType

  if (!userRole) {
    return false
  }

  // 如果传入的是数组，检查用户角色是否在数组中
  if (Array.isArray(roles)) {
    return roles.includes(userRole)
  }

  // 如果传入的是单个角色字符串
  return userRole === roles
}

/**
 * 检查用户是否有指定权限
 * @param {String|Array} permissions - 权限标识（单个权限字符串或权限数组）
 * @returns {Boolean}
 */
export function hasPermission(permissions) {
  const userStore = useUserStore()
  
  if (!userStore.isLoggedIn) {
    return false
  }

  // 管理员拥有所有权限
  if (userStore.isAdmin) {
    return true
  }

  // 这里可以根据实际需求扩展权限检查逻辑
  // 例如从用户信息中获取权限列表进行匹配
  // 当前简化处理：普通用户默认有基本权限
  
  if (Array.isArray(permissions)) {
    // 可以根据用户权限列表进行匹配
    // const userPermissions = userStore.userInfo?.permissions || []
    // return permissions.some(permission => userPermissions.includes(permission))
    return true // 简化处理
  }

  return true // 简化处理
}

/**
 * 检查用户是否已登录
 * @returns {Boolean}
 */
export function isAuthenticated() {
  const userStore = useUserStore()
  return userStore.isLoggedIn
}

/**
 * 检查用户是否是管理员
 * @returns {Boolean}
 */
export function isAdmin() {
  const userStore = useUserStore()
  return userStore.isAdmin
}

/**
 * 检查用户是否是普通用户
 * @returns {Boolean}
 */
export function isUser() {
  const userStore = useUserStore()
  return userStore.isUser
}

/**
 * 获取当前用户角色
 * @returns {String|null}
 */
export function getCurrentRole() {
  const userStore = useUserStore()
  return userStore.userType || null
}
