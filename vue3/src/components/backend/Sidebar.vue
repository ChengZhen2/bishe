<template>
  <div class="sidebar-container" :class="{ 'is-collapsed': isCollapsed }">
    <div class="logo">
      <img :src="siteConfig.admin.logo.icon" alt="Logo" class="logo-icon" />
      <span class="logo-text" v-show="!isCollapsed">{{ siteConfig.admin.logo.text }}</span>
    </div>
    <div class="menu-wrapper">
      <a-menu 
        v-model:selectedKeys="selectedKeys" 
        :inline-collapsed="isCollapsed" 
        mode="inline" 
        class="sidebar-menu"
      >
        <!-- 动态生成菜单项 -->
        <template v-for="menuItem in menuItems" :key="menuItem.key">
          <!-- 子菜单 -->
          <a-sub-menu v-if="menuItem.children && menuItem.children.length > 0" :key="menuItem.key">
            <template #icon>
              <i :class="menuItem.icon"></i>
            </template>
            <template #title>{{ menuItem.title }}</template>
            <a-menu-item 
              v-for="child in menuItem.children" 
              :key="child.key"
              @click="handleMenuClick(child.path)"
            >
              <template #icon>
                <i :class="child.icon"></i>
              </template>
              <span>{{ child.title }}</span>
            </a-menu-item>
          </a-sub-menu>
          
          <!-- 普通菜单项 -->
          <a-menu-item v-else :key="menuItem.key" @click="handleMenuClick(menuItem.path)">
            <template #icon>
              <i :class="menuItem.icon"></i>
            </template>
            <span>{{ menuItem.title }}</span>
          </a-menu-item>
        </template>
      </a-menu>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAppStore } from '@/store/app'
import { useUserStore } from '@/store/user'
import { backendRoutes, sellerRoutes } from '@/router'
import { hasRole } from '@/utils/permission'
import siteConfig from '@/config/site'

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()
const userStore = useUserStore()

const isCollapsed = computed(() => appStore.sidebarCollapsed)

// 当前激活的菜单
const selectedKeys = ref([route.path])

// 监听路由变化更新选中的菜单
watch(() => route.path, (newPath) => {
  selectedKeys.value = [newPath]
})

// 图标映射表（根据meta.icon或路径映射到Font Awesome图标）
const iconMap = {
  'HomeFilled': 'fas fa-house',
  'User': 'fas fa-user',
  'Collection': 'fas fa-landmark',
  'Calendar': 'fas fa-calendar-alt',
  'ReadOutlined': 'fas fa-graduation-cap',
  'AppstoreOutlined': 'fas fa-tags',
  'ShoppingOutlined': 'fas fa-box',
  'OrderedListOutlined': 'fas fa-shopping-cart',
  'UserFilled': 'fas fa-user',
  // 默认图标
  'default': 'fas fa-circle'
}

// 获取图标类名
function getIconClass(metaIcon, path) {
  if (metaIcon && iconMap[metaIcon]) {
    return iconMap[metaIcon]
  }
  // 根据路径推断图标
  if (path.includes('shop')) return 'fas fa-store'
  if (path.includes('user')) return 'fas fa-user'
  if (path.includes('heritage')) return 'fas fa-landmark'
  if (path.includes('inheritor')) return 'fas fa-user-tie'
  if (path.includes('activity')) return 'fas fa-calendar-alt'
  if (path.includes('course')) return 'fas fa-graduation-cap'
  if (path.includes('profile')) return 'fas fa-user'
  return iconMap.default
}

// 将商家路由配置转换为菜单项
function transformSellerRoutesToMenu() {
  const menuItems = []
  
  // 找到商家路由配置
  const sellerRoute = sellerRoutes.find(route => route.path === '/seller')
  if (!sellerRoute || !sellerRoute.children) {
    return menuItems
  }

  // 处理商家路由
  sellerRoute.children.forEach(child => {
    // 跳过隐藏的路由
    if (child.meta && child.meta.hidden) {
      return
    }

    // 检查角色权限
    if (child.meta && child.meta.roles) {
      if (!hasRole(child.meta.roles)) {
        return
      }
    }

    menuItems.push({
      key: `/seller/${child.path}`,
      path: `/seller/${child.path}`,
      title: child.meta?.title || child.name,
      icon: getIconClass(child.meta?.icon, child.path)
    })
  })

  return menuItems
}

// 将路由配置转换为菜单项
function transformRoutesToMenu(routes, userRole) {
  const menuItems = []
  
  // 找到后台路由配置
  const backendRoute = routes.find(route => route.path === '/back')
  if (!backendRoute || !backendRoute.children) {
    return menuItems
  }

  // 处理商城管理子菜单（需要特殊处理）
  const shopRoutes = []
  const otherRoutes = []

  backendRoute.children.forEach(child => {
    // 跳过隐藏的路由
    if (child.meta && child.meta.hidden) {
      return
    }

    // 检查角色权限
    if (child.meta && child.meta.roles) {
      if (!hasRole(child.meta.roles)) {
        return
      }
    }

    // 分离商城相关路由
    if (child.path.startsWith('shop/')) {
      shopRoutes.push(child)
    } else {
      otherRoutes.push(child)
    }
  })

  // 添加其他路由
  otherRoutes.forEach(route => {
    menuItems.push({
      key: `/back/${route.path}`,
      path: `/back/${route.path}`,
      title: route.meta?.title || route.name,
      icon: getIconClass(route.meta?.icon, route.path)
    })
  })

  // 如果有商城路由，创建子菜单
  if (shopRoutes.length > 0) {
    const shopChildren = shopRoutes.map(route => ({
      key: `/back/${route.path}`,
      path: `/back/${route.path}`,
      title: route.meta?.title || route.name,
      icon: getIconClass(route.meta?.icon, route.path)
    }))

    menuItems.push({
      key: 'shop',
      title: '商城管理',
      icon: 'fas fa-store',
      children: shopChildren
    })
  }

  return menuItems
}

// 计算菜单项（根据用户角色动态生成）
const menuItems = computed(() => {
  if (!userStore.isLoggedIn) {
    return []
  }
  
  const userRole = userStore.userType
  
  // 如果是商家，生成商家端菜单
  if (userRole === 'SELLER') {
    return transformSellerRoutesToMenu()
  }
  
  // 如果是管理员，生成后台菜单
  if (userRole === 'ADMIN') {
    return transformRoutesToMenu(backendRoutes, userRole)
  }
  
  return []
})

// 处理菜单点击
const handleMenuClick = (path) => {
  router.push(path)
}
</script>

<style lang="scss" scoped>
.sidebar-container {
  height: 100%; 
  min-height: 100vh;
  background:rgb(255, 255, 255);
  display: flex;
  flex-direction: column;
  width: 220px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  
  &.is-collapsed {
    width: 64px;
    
    .logo {
      padding: 0;
      justify-content: center;
      
      .logo-icon {
        margin: 0;
      }
    }

    :deep(.ant-menu) {
      // 只隐藏文字，不隐藏图标
      .ant-menu-submenu-title > span:not(.anticon),
      .ant-menu-item > span:not(.anticon) {
        opacity: 0;
        transition: opacity 0.2s;
      }
    }
  }
  
  .logo {
    height: 60px;
    flex-shrink: 0;
    line-height: 60px;
    text-align: center;
    background: rgba(255, 255, 255, 0.05);
    backdrop-filter: blur(10px);
    border-bottom: 1px solid rgba(255, 255, 255, 0.05);
    display: flex;
    align-items: center;
    padding: 0 16px;
    overflow: hidden;
    transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
    
    .logo-icon {
      width: 32px;
      height: 32px;
      margin-right: 8px;
      object-fit: contain;
      transition: margin 0.3s cubic-bezier(0.4, 0, 0.2, 1);
    }
    
    .logo-text {
      color:rgb(0, 0, 0);
      font-size: 18px;
      font-weight: 600;
      white-space: nowrap;
      opacity: 1;
      transition: opacity 0.2s;
    }
  }

  .menu-wrapper {
    flex: 1;
    overflow-y: auto;
    overflow-x: hidden;
    width: 100%;

    &::-webkit-scrollbar {
      width: 6px;
    }

    &::-webkit-scrollbar-thumb {
      background: rgba(0, 0, 0, 0.2);
      border-radius: 3px;
    }

    &::-webkit-scrollbar-track {
      background: transparent;
    }
  }

  :deep(.sidebar-menu) {
    border: none;
    width: 100% !important;
  }
}
</style> 