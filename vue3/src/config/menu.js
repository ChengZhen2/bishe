/**
 * 多角色菜单配置
 * 根据用户角色动态生成菜单
 */

// 图标映射表
export const iconMap = {
  // 用户端图标
  user: 'fas fa-user',
  order: 'fas fa-shopping-cart',
  star: 'fas fa-star',
  heart: 'fas fa-heart',
  
  // 商家端图标
  shop: 'fas fa-store',
  goods: 'fas fa-box',
  list: 'fas fa-list',
  chart: 'fas fa-chart-line',
  dashboard: 'fas fa-tachometer-alt',
  
  // 管理端图标
  audit: 'fas fa-clipboard-check',
  monitor: 'fas fa-desktop',
  setting: 'fas fa-cog',
  users: 'fas fa-users',
  
  // 通用图标
  home: 'fas fa-home',
  profile: 'fas fa-user-circle',
  default: 'fas fa-circle'
}

/**
 * 用户端菜单配置
 */
export const userMenuConfig = [
  {
    path: '/user/profile',
    title: '个人中心',
    icon: 'user',
    meta: { title: '个人中心' }
  },
  {
    path: '/user/orders',
    title: '我的订单',
    icon: 'order',
    meta: { title: '我的订单' }
  },
  {
    path: '/user/favorites',
    title: '我的收藏',
    icon: 'star',
    meta: { title: '我的收藏' }
  },
  {
    path: '/user/addresses',
    title: '收货地址',
    icon: 'home',
    meta: { title: '收货地址' }
  }
]

/**
 * 商家端菜单配置
 */
export const sellerMenuConfig = [
  {
    path: '/seller/dashboard',
    title: '商家中心',
    icon: 'dashboard',
    meta: { title: '商家中心' }
  },
  {
    path: '/seller/products',
    title: '商品管理',
    icon: 'goods',
    meta: { title: '商品管理' }
  },
  {
    path: '/seller/orders',
    title: '订单管理',
    icon: 'list',
    meta: { title: '订单管理' }
  },
  {
    path: '/seller/statistics',
    title: '数据统计',
    icon: 'chart',
    meta: { title: '数据统计' }
  },
  {
    path: '/seller/profile',
    title: '店铺设置',
    icon: 'shop',
    meta: { title: '店铺设置' }
  }
]

/**
 * 管理端菜单配置
 */
export const adminMenuConfig = [
  {
    path: '/admin/dashboard',
    title: '数据概览',
    icon: 'dashboard',
    meta: { title: '数据概览' }
  },
  {
    path: '/admin/users',
    title: '用户管理',
    icon: 'users',
    meta: { title: '用户管理' }
  },
  {
    path: '/admin/reviews',
    title: '内容审核',
    icon: 'audit',
    meta: { title: '内容审核' }
  },
  {
    path: '/admin/statistics',
    title: '数据监控',
    icon: 'monitor',
    meta: { title: '数据监控' }
  },
  {
    path: '/admin/system',
    title: '系统设置',
    icon: 'setting',
    meta: { title: '系统设置' }
  }
]

/**
 * 根据角色获取菜单配置
 * @param {string} role - 用户角色 (USER | SELLER | ADMIN)
 * @returns {Array} 菜单配置数组
 */
export function getMenuByRole(role) {
  const menuMap = {
    USER: userMenuConfig,
    SELLER: sellerMenuConfig,
    ADMIN: adminMenuConfig
  }
  return menuMap[role] || []
}

/**
 * 获取菜单图标
 * @param {string} iconKey - 图标键名
 * @returns {string} 图标类名
 */
export function getMenuIcon(iconKey) {
  return iconMap[iconKey] || iconMap.default
}

/**
 * 菜单配置对象（用于兼容）
 */
export const menuConfig = {
  user: userMenuConfig,
  seller: sellerMenuConfig,
  admin: adminMenuConfig
}
