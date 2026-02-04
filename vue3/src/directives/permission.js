/**
 * 权限指令
 * 用于按钮级权限控制
 * 
 * 使用方式：
 * v-permission="'user:manage'" - 单个权限
 * v-permission="['user:manage', 'user:delete']" - 多个权限（或关系）
 * v-role="'ADMIN'" - 单个角色
 * v-role="['ADMIN', 'SUPER_ADMIN']" - 多个角色（或关系）
 */

import { hasRole, hasPermission, isAuthenticated } from '@/utils/permission'

/**
 * 权限指令
 * v-permission="'user:manage'"
 * v-permission="['user:manage', 'user:delete']"
 */
export const permission = {
  mounted(el, binding) {
    const { value } = binding

    if (!value) {
      // 如果没有传入权限值，默认显示
      return
    }

    // 检查权限
    const hasAuth = hasPermission(value)

    if (!hasAuth) {
      // 没有权限，移除元素
      el.parentNode && el.parentNode.removeChild(el)
    }
  },
  updated(el, binding) {
    const { value } = binding

    if (!value) {
      return
    }

    const hasAuth = hasPermission(value)

    if (!hasAuth) {
      // 没有权限，移除元素
      if (el.parentNode) {
        el.parentNode.removeChild(el)
      }
    } else {
      // 有权限，确保元素存在
      if (!el.parentNode) {
        // 如果元素已被移除，需要重新插入
        // 这里简化处理，实际场景可能需要更复杂的逻辑
        console.warn('Element was removed but needs to be restored. This may require manual handling.')
      }
    }
  }
}

/**
 * 角色指令
 * v-role="'ADMIN'"
 * v-role="['ADMIN', 'SUPER_ADMIN']"
 */
export const role = {
  mounted(el, binding) {
    const { value } = binding

    if (!value) {
      return
    }

    // 检查角色
    const hasAuth = hasRole(value)

    if (!hasAuth) {
      // 没有权限，移除元素
      el.parentNode && el.parentNode.removeChild(el)
    }
  },
  updated(el, binding) {
    const { value } = binding

    if (!value) {
      return
    }

    const hasAuth = hasRole(value)

    if (!hasAuth) {
      // 没有权限，移除元素
      if (el.parentNode) {
        el.parentNode.removeChild(el)
      }
    }
  }
}

/**
 * 认证指令
 * v-auth - 只有登录用户才能看到
 */
export const auth = {
  mounted(el, binding) {
    const isAuth = isAuthenticated()

    if (!isAuth) {
      // 未登录，移除元素
      el.parentNode && el.parentNode.removeChild(el)
    }
  },
  updated(el, binding) {
    const isAuth = isAuthenticated()

    if (!isAuth) {
      // 未登录，移除元素
      if (el.parentNode) {
        el.parentNode.removeChild(el)
      }
    }
  }
}
