import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'
import BackendLayout from '@/layouts/BackendLayout.vue'

/**
 * 角色常量定义
 */
export const ROLES = {
  ADMIN: 'ADMIN',  // 管理员
  USER: 'USER',    // 普通用户
  SELLER: 'SELLER' // 商家
}

/**
 * 后台路由配置
 * meta.roles: 允许访问的角色数组，不设置则所有已登录用户都可访问
 * meta.hidden: 是否在菜单中隐藏
 * meta.permission: 按钮级权限标识
 */
export const backendRoutes = [
  {
    path: '/back',
    component: BackendLayout,
    redirect: '/back/dashboard',
    meta: { 
      requiresAuth: true,
      roles: [ROLES.ADMIN] // 只有管理员可以访问后台
    },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/backend/Dashboard.vue'),
        meta: { 
          title: '管理员中心', 
          icon: 'HomeFilled',
          roles: [ROLES.ADMIN]
        }
      },
      {
        path: 'user',
        name: 'UserManagement',
        component: () => import('@/views/backend/user/index.vue'),
        meta: { 
          title: '用户管理', 
          icon: 'User',
          roles: [ROLES.ADMIN],
          permission: 'user:manage'
        }
      },
      {
        path: 'heritage',
        name: 'HeritageManagement',
        component: () => import('@/views/backend/heritage/index.vue'),
        meta: { 
          title: '非遗作品管理', 
          icon: 'Collection',
          roles: [ROLES.ADMIN],
          permission: 'heritage:manage'
        }
      },
      {
        path: 'heritage/detail/:id',
        name: 'HeritageDetail',
        component: () => import('@/views/backend/heritage/detail.vue'),
        meta: { 
          title: '作品详情', 
          hidden: true,
          roles: [ROLES.ADMIN]
        }
      },
      {
        path: 'inheritor',
        name: 'InheritorManagement',
        component: () => import('@/views/backend/inheritor/index.vue'),
        meta: { 
          title: '传承人管理', 
          icon: 'User',
          roles: [ROLES.ADMIN],
          permission: 'inheritor:manage'
        }
      },
      {
        path: 'activity',
        name: 'ActivityManagement',
        component: () => import('@/views/backend/activity/index.vue'),
        meta: { 
          title: '活动管理', 
          icon: 'Calendar',
          roles: [ROLES.ADMIN],
          permission: 'activity:manage'
        }
      },
      {
        path: 'course',
        name: 'CourseManagement',
        component: () => import('@/views/backend/course/index.vue'),
        meta: { 
          title: '课程管理', 
          icon: 'ReadOutlined',
          roles: [ROLES.ADMIN],
          permission: 'course:manage'
        }
      },
      {
        path: 'shop/category',
        name: 'ShopCategoryManagement',
        component: () => import('@/views/backend/shop/category/index.vue'),
        meta: { 
          title: '商品分类管理', 
          icon: 'AppstoreOutlined',
          roles: [ROLES.ADMIN],
          permission: 'shop:category:manage'
        }
      },
      {
        path: 'shop/product',
        name: 'ShopProductManagement',
        component: () => import('@/views/backend/shop/product/index.vue'),
        meta: { 
          title: '商品管理', 
          icon: 'ShoppingOutlined',
          roles: [ROLES.ADMIN],
          permission: 'shop:product:manage'
        }
      },
      {
        path: 'shop/orders',
        name: 'ShopOrderManagement',
        component: () => import('@/views/backend/OrderManage.vue'),
        meta: { 
          title: '订单管理', 
          icon: 'OrderedListOutlined',
          roles: [ROLES.ADMIN],
          permission: 'shop:order:manage'
        }
      },
      {
        path: 'profile',
        name: 'BackendProfile',
        component: () => import('@/views/profile/index.vue'),
        meta: { 
          title: '个人信息', 
          icon: 'UserFilled',
          roles: [ROLES.ADMIN]
        }
      }
    ]
  }
]

/**
 * 商家端路由配置
 */
export const sellerRoutes = [
  {
    path: '/seller',
    component: () => import('@/layouts/SellerLayout.vue'),
    redirect: '/seller/dashboard',
    meta: { 
      requiresAuth: true,
      roles: [ROLES.SELLER] // 只有商家可以访问
    },
    children: [
      {
        path: 'dashboard',
        name: 'SellerDashboard',
        component: () => import('@/views/seller/Dashboard.vue'),
        meta: { 
          title: '商家中心', 
          icon: 'Dashboard',
          roles: [ROLES.SELLER]
        }
      },
      {
        path: 'products',
        name: 'SellerProducts',
        component: () => import('@/views/seller/ProductList.vue'),
        meta: { 
          title: '商品管理', 
          icon: 'Goods',
          roles: [ROLES.SELLER]
        }
      },
      {
        path: 'products/create',
        name: 'SellerProductCreate',
        component: () => import('@/views/seller/ProductForm.vue'),
        meta: { 
          title: '发布商品', 
          hidden: true,
          roles: [ROLES.SELLER]
        }
      },
      {
        path: 'products/edit/:id',
        name: 'SellerProductEdit',
        component: () => import('@/views/seller/ProductForm.vue'),
        meta: { 
          title: '编辑商品', 
          hidden: true,
          roles: [ROLES.SELLER]
        }
      },
      {
        path: 'orders',
        name: 'SellerOrders',
        component: () => import('@/views/seller/OrderList.vue'),
        meta: { 
          title: '订单管理', 
          icon: 'List',
          roles: [ROLES.SELLER]
        }
      },
      {
        path: 'orders/:id',
        name: 'SellerOrderDetail',
        component: () => import('@/views/seller/OrderDetail.vue'),
        meta: { 
          title: '订单详情', 
          hidden: true,
          roles: [ROLES.SELLER]
        }
      },
      {
        path: 'profile',
        name: 'SellerProfile',
        component: () => import('@/views/seller/Profile.vue'),
        meta: { 
          title: '店铺设置', 
          icon: 'Shop',
          roles: [ROLES.SELLER]
        }
      }
    ]
  }
]

/**
 * 前台路由配置
 */
const frontendRoutes = [
  {
    path: '/',
    redirect: '/home',
    component: () => import('@/layouts/FrontendLayout.vue'),
    children: [
      {
        path: '/home',
        name: 'Home',
        component: () => import('@/views/frontend/Home.vue'),
        meta: { title: '首页' }
      },
      {
        path: '/heritage',
        name: 'HeritageList',
        component: () => import('@/views/frontend/heritage/index.vue'),
        meta: { title: '非遗作品' }
      },
      {
        path: '/heritage/:id',
        name: 'HeritageItemDetail',
        component: () => import('@/views/frontend/heritage/detail.vue'),
        meta: { title: '作品详情' }
      },
      {
        path: '/inheritor',
        name: 'InheritorList',
        component: () => import('@/views/frontend/inheritor/index.vue'),
        meta: { title: '非遗传承人' }
      },
      {
        path: '/inheritor/:id',
        name: 'InheritorDetail',
        component: () => import('@/views/frontend/inheritor/detail.vue'),
        meta: { title: '传承人详情' }
      },
      {
        path: '/activity',
        name: 'ActivityList',
        component: () => import('@/views/frontend/activity/index.vue'),
        meta: { title: '活动中心' }
      },
      {
        path: '/activity/:id',
        name: 'ActivityDetail',
        component: () => import('@/views/frontend/activity/detail.vue'),
        meta: { title: '活动详情' }
      },
      {
        path: '/course',
        name: 'CourseList',
        component: () => import('@/views/frontend/course/index.vue'),
        meta: { title: '在线课程' }
      },
      {
        path: '/course/:id',
        name: 'CourseDetail',
        component: () => import('@/views/frontend/course/detail.vue'),
        meta: { title: '课程详情' }
      },
      {
        path: '/shop',
        name: 'ShopList',
        component: () => import('@/views/frontend/shop/index.vue'),
        meta: { title: '非遗手办商城' }
      },
      {
        path: '/ai-chat',
        name: 'AiChat',
        component: () => import('@/views/frontend/AiChat.vue'),
        meta: { 
          title: 'AI智能助手', 
          requiresAuth: true,
          roles: [ROLES.USER, ROLES.ADMIN] // 登录用户都可以访问
        }
      },
      {
        path: '/shop/:id',
        name: 'ShopProductDetail',
        component: () => import('@/views/frontend/shop/detail.vue'),
        meta: { title: '商品详情' }
      },
      {
        path: '/order/confirm',
        name: 'OrderConfirm',
        component: () => import('@/views/frontend/OrderConfirm.vue'),
        meta: { 
          title: '确认订单', 
          requiresAuth: true,
          roles: [ROLES.USER, ROLES.ADMIN]
        }
      },
      {
        path: '/orders',
        name: 'UserOrders',
        component: () => import('@/views/frontend/UserOrders.vue'),
        meta: { 
          title: '我的订单', 
          requiresAuth: true,
          roles: [ROLES.USER, ROLES.ADMIN]
        }
      },
      {
        path: '/orders/:id',
        name: 'OrderDetail',
        component: () => import('@/views/frontend/OrderDetail.vue'),
        meta: { 
          title: '订单详情', 
          requiresAuth: true,
          roles: [ROLES.USER, ROLES.ADMIN]
        }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/index.vue'),
        meta: { 
          title: '个人中心', 
          requiresAuth: true,
          roles: [ROLES.USER, ROLES.ADMIN]
        }
      }
    ] 
  },
  // 认证相关路由使用专门的认证布局
  {
    path: '/auth',
    component: () => import('@/layouts/AuthLayout.vue'),
    children: [
      {
        path: 'login',
        name: 'Login',
        component: () => import('@/views/auth/Login.vue'),
        meta: { title: '登录' }
      },
      {
        path: 'register',
        name: 'Register',
        component: () => import('@/views/auth/Register.vue'),
        meta: { title: '注册' }
      },
      {
        path: 'forgot-password',
        name: 'ForgotPassword',
        component: () => import('@/views/auth/ForgotPassword.vue'),
        meta: { title: '找回密码' }
      }
    ]
  },
  // 兼容旧路由
  {
    path: '/login',
    redirect: '/auth/login'
  },
  {
    path: '/register',
    redirect: '/auth/register'
  }
]

// 错误页面路由
const errorRoutes = [
  {
    path: '/404',
    name: '404',
    component: () => import('@/views/error/404.vue'),
    meta: { title: '404' }
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/404'
  }
]

/**
 * 权限检查工具函数
 */
function hasPermission(userRole, routeRoles) {
  // 如果没有设置角色限制，则允许访问
  if (!routeRoles || routeRoles.length === 0) {
    return true
  }
  // 检查用户角色是否在允许的角色列表中
  return routeRoles.includes(userRole)
}

/**
 * 根据用户角色过滤路由
 * @param {Array} routes - 路由配置数组
 * @param {String} userRole - 用户角色
 * @returns {Array} 过滤后的路由
 */
function filterRoutesByRole(routes, userRole) {
  return routes.filter(route => {
    // 检查路由本身的权限
    if (route.meta && route.meta.roles) {
      if (!hasPermission(userRole, route.meta.roles)) {
        return false
      }
    }

    // 如果有子路由，递归过滤
    if (route.children && route.children.length > 0) {
      route.children = filterRoutesByRole(route.children, userRole)
      // 如果所有子路由都被过滤掉，则隐藏父路由
      if (route.children.length === 0) {
        return false
      }
    }

    return true
  })
}

// 标记是否已添加动态路由
let dynamicRoutesAdded = false

/**
 * 动态添加路由
 * @param {String} userRole - 用户角色
 */
export function addDynamicRoutes(userRole) {
  // 如果已经添加过，不再重复添加
  if (dynamicRoutesAdded) {
    return
  }

  // 根据角色过滤并添加路由
  if (userRole === ROLES.ADMIN) {
    // 管理员：添加后台路由
    const filteredBackendRoutes = filterRoutesByRole(backendRoutes, userRole)
    filteredBackendRoutes.forEach(route => {
      router.addRoute(route)
    })
    console.log('管理员路由已添加')
  } else if (userRole === ROLES.SELLER) {
    // 商家：添加商家端路由
    const filteredSellerRoutes = filterRoutesByRole(sellerRoutes, userRole)
    filteredSellerRoutes.forEach(route => {
      router.addRoute(route)
    })
    console.log('商家路由已添加')
  }

  dynamicRoutesAdded = true
}

/**
 * 移除动态路由（退出登录时调用）
 */
export function removeDynamicRoutes() {
  dynamicRoutesAdded = false
  // 注意：Vue Router 4 没有直接移除路由的方法
  // 可以通过重新创建router实例或者使用router.removeRoute（如果路由有name）
  // 这里简化处理，在下次登录时会重新添加
}

/**
 * 检查路由权限
 * @param {Object} route - 路由对象
 * @param {String} userRole - 用户角色
 * @returns {Boolean}
 */
function checkRoutePermission(route, userRole) {
  // 检查路由及其所有父路由的权限
  const matched = route.matched || []
  
  for (const record of matched) {
    if (record.meta && record.meta.roles) {
      if (!hasPermission(userRole, record.meta.roles)) {
        return false
      }
    }
  }
  
  return true
}

// 路由配置
const router = createRouter({
  history: createWebHistory(),
  routes: [
    ...frontendRoutes,
    ...errorRoutes
    // 后台路由将在登录后动态添加
  ]
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  if (to.meta && to.meta.title) {
    document.title = `${to.meta.title} - 非遗传承系统`
  }

  const userStore = useUserStore()
  const userRole = userStore.userType
  const isLoggedIn = userStore.isLoggedIn

  // 检查是否需要登录权限
  if (to.matched.some(record => record.meta.requiresAuth) && !isLoggedIn) {
    next({
      path: '/auth/login',
      query: { redirect: to.fullPath }
    })
    return
  }

  // 已登录用户
  if (isLoggedIn) {
    // 动态添加路由（管理员或商家角色）
    if (userRole === ROLES.ADMIN && !dynamicRoutesAdded) {
      // 管理员：添加后台路由
      addDynamicRoutes(userRole)
      // 如果访问后台路由，重新导航以确保路由已加载
      if (to.path.startsWith('/back')) {
        next({ ...to, replace: true })
        return
      }
    } else if (userRole === ROLES.SELLER && !dynamicRoutesAdded) {
      // 商家：添加商家端路由
      addDynamicRoutes(userRole)
      // 如果访问商家端路由，重新导航以确保路由已加载
      if (to.path.startsWith('/seller')) {
        next({ ...to, replace: true })
        return
      }
    }

    // 检查路由权限
    if (!checkRoutePermission(to, userRole)) {
      // 没有权限访问该路由
      next({
        path: '/404',
        replace: true
      })
      return
    }

    // 处理登录/注册页面访问（已登录用户重定向）
    if (to.path.startsWith('/auth/login') || to.path.startsWith('/auth/register')) {
      if (userRole === ROLES.ADMIN) {
        next('/back/dashboard')
      } else if (userRole === ROLES.SELLER) {
        next('/seller/dashboard')
      } else {
        next('/home')
      }
      return
    }

    // 角色路由控制
    if (userRole === ROLES.ADMIN) {
      // 管理员：可以访问后台，访问前台时重定向到后台
      if (to.path.startsWith('/back')) {
        // 确保动态路由已添加
        if (!dynamicRoutesAdded) {
          addDynamicRoutes(userRole)
          next({ ...to, replace: true })
          return
        }
        next()
      } else if (to.path === '/home' || to.path === '/') {
        next('/back/dashboard')
      } else if (to.path.startsWith('/seller')) {
        next('/back/dashboard')
      } else {
        // 允许访问前台其他页面（如查看详情等）
        next()
      }
      return
    } else if (userRole === ROLES.SELLER) {
      // 商家：可以访问商家端和前台，访问后台时重定向到商家端
      if (to.path.startsWith('/seller')) {
        // 确保动态路由已添加
        if (!dynamicRoutesAdded) {
          addDynamicRoutes(userRole)
          next({ ...to, replace: true })
          return
        }
        next()
      } else if (to.path.startsWith('/back')) {
        next('/seller/dashboard')
      } else if (to.path === '/home' || to.path === '/') {
        // 商家访问前台首页时，重定向到商家端
        next('/seller/dashboard')
      } else {
        // 允许访问前台其他页面（如查看详情等）
        next()
      }
      return
    } else if (userRole === ROLES.USER) {
      // 普通用户：只能访问前台，访问后台或商家端时重定向到前台
      if (to.path.startsWith('/back') || to.path.startsWith('/seller')) {
        next('/home')
      } else {
        next()
      }
      return
    }
  } else {
    // 未登录用户
    // 禁止访问后台路由和商家端路由
    if (to.path.startsWith('/back') || to.path.startsWith('/seller')) {
      next({
        path: '/auth/login',
        query: { redirect: to.fullPath }
      })
      return
    }
  }

  next()
})

export default router
