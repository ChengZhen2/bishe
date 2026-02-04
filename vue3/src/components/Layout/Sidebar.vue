<template>
  <div class="sidebar-container" :class="{ 'is-collapsed': isCollapsed, 'is-mobile': isMobile }">
    <!-- Logo区域 -->
    <div class="logo">
      <img :src="logoIcon" alt="Logo" class="logo-icon" />
      <transition name="fade">
        <span class="logo-text" v-show="!isCollapsed">{{ logoText }}</span>
      </transition>
    </div>

    <!-- 菜单区域 -->
    <div class="menu-wrapper">
      <a-menu
        v-model:selectedKeys="selectedKeys"
        v-model:openKeys="openKeys"
        :inline-collapsed="isCollapsed"
        mode="inline"
        class="sidebar-menu"
        :theme="theme"
      >
        <template v-for="menuItem in menuItems" :key="menuItem.key">
          <!-- 子菜单 -->
          <a-sub-menu v-if="menuItem.children && menuItem.children.length > 0" :key="menuItem.key">
            <template #icon>
              <i :class="menuItem.icon"></i>
            </template>
            <template #title>
              <span>{{ menuItem.title }}</span>
            </template>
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

    <!-- 折叠按钮 -->
    <div class="collapse-trigger" @click="toggleCollapse">
      <i :class="isCollapsed ? 'fas fa-angle-right' : 'fas fa-angle-left'"></i>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { useAppStore } from '@/store/app'
import { getMenuByRole, getMenuIcon } from '@/config/menu'
import siteConfig from '@/config/site'

const props = defineProps({
  theme: {
    type: String,
    default: 'light' // light | dark
  }
})

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const appStore = useAppStore()

// 响应式状态
const isMobile = ref(false)
const isCollapsed = computed(() => appStore.sidebarCollapsed)
const selectedKeys = ref([route.path])
const openKeys = ref([])

// Logo配置
const logoIcon = computed(() => {
  const role = userStore.userType
  if (role === 'ADMIN') {
    return siteConfig.admin?.logo?.icon || '/logo.png'
  } else if (role === 'SELLER') {
    return siteConfig.seller?.logo?.icon || '/logo.png'
  }
  return siteConfig.admin?.logo?.icon || '/logo.png'
})

const logoText = computed(() => {
  const role = userStore.userType
  if (role === 'ADMIN') {
    return siteConfig.admin?.logo?.text || '管理后台'
  } else if (role === 'SELLER') {
    return siteConfig.seller?.logo?.text || '商家中心'
  }
  return '系统'
})

// 根据角色获取菜单
const menuItems = computed(() => {
  const role = userStore.userType
  const menuConfig = getMenuByRole(role)
  
  return menuConfig.map(item => ({
    key: item.path,
    path: item.path,
    title: item.title,
    icon: getMenuIcon(item.icon),
    children: item.children?.map(child => ({
      key: child.path,
      path: child.path,
      title: child.title,
      icon: getMenuIcon(child.icon)
    }))
  }))
})

// 监听路由变化
watch(() => route.path, (newPath) => {
  selectedKeys.value = [newPath]
  // 自动展开包含当前路由的父菜单
  const currentItem = menuItems.value.find(item => {
    if (item.path === newPath) return true
    return item.children?.some(child => child.path === newPath)
  })
  if (currentItem && currentItem.children) {
    openKeys.value = [currentItem.key]
  }
}, { immediate: true })

// 监听菜单项变化，更新选中状态
watch(menuItems, () => {
  selectedKeys.value = [route.path]
}, { immediate: true })

// 菜单点击处理
const handleMenuClick = (path) => {
  if (path === route.path) return
  router.push(path)
  
  // 移动端点击后自动收起侧边栏
  if (isMobile.value) {
    appStore.toggleSidebar()
  }
}

// 切换折叠
const toggleCollapse = () => {
  appStore.toggleSidebar()
}

// 检测移动端
const checkMobile = () => {
  isMobile.value = window.innerWidth < 768
  if (isMobile.value) {
    // 移动端默认收起
    if (!appStore.sidebarCollapsed) {
      appStore.toggleSidebar()
    }
  }
}

// 窗口大小变化监听
const handleResize = () => {
  checkMobile()
}

onMounted(() => {
  checkMobile()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
})
</script>

<style lang="scss" scoped>
.sidebar-container {
  position: fixed;
  left: 0;
  top: 0;
  height: 100vh;
  width: var(--sidebar-width, 220px);
  background: var(--sidebar-bg, #fff);
  display: flex;
  flex-direction: column;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.08);
  z-index: 1000;
  overflow: hidden;

  &.is-collapsed {
    width: var(--sidebar-collapsed-width, 64px);

    .logo-text {
      opacity: 0;
      width: 0;
    }

    :deep(.ant-menu-item),
    :deep(.ant-menu-submenu-title) {
      padding-left: 20px !important;
    }
  }

  &.is-mobile {
    transform: translateX(-100%);
    z-index: 1001;

    &:not(.is-collapsed) {
      transform: translateX(0);
    }
  }

  .logo {
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 0 16px;
    border-bottom: 1px solid var(--border-color, #e8e8e8);
    background: var(--logo-bg, rgba(139, 69, 19, 0.02));
    transition: all 0.3s;

    .logo-icon {
      width: 32px;
      height: 32px;
      object-fit: contain;
      flex-shrink: 0;
    }

    .logo-text {
      margin-left: 12px;
      font-size: 18px;
      font-weight: 600;
      color: var(--text-color, #2c2c2c);
      white-space: nowrap;
      overflow: hidden;
      transition: all 0.3s;
    }
  }

  .menu-wrapper {
    flex: 1;
    overflow-y: auto;
    overflow-x: hidden;
    padding: 8px 0;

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

  .sidebar-menu {
    border: none;
    background: transparent;

    :deep(.ant-menu-item),
    :deep(.ant-menu-submenu-title) {
      margin: 4px 8px;
      border-radius: 6px;
      height: 40px;
      line-height: 40px;
      transition: all 0.3s;

      &:hover {
        background: var(--menu-hover-bg, rgba(139, 69, 19, 0.08));
      }

      i {
        font-size: 16px;
        margin-right: 12px;
      }
    }

    :deep(.ant-menu-item-selected) {
      background: var(--menu-active-bg, rgba(139, 69, 19, 0.15));
      color: var(--menu-active-color, #8b4513);
      font-weight: 600;

      &::after {
        display: none;
      }
    }

    :deep(.ant-menu-submenu-title) {
      &:hover {
        background: var(--menu-hover-bg, rgba(139, 69, 19, 0.08));
      }
    }

    :deep(.ant-menu-submenu-open) {
      .ant-menu-submenu-title {
        color: var(--menu-active-color, #8b4513);
      }
    }
  }

  .collapse-trigger {
    height: 48px;
    display: flex;
    align-items: center;
    justify-content: center;
    border-top: 1px solid var(--border-color, #e8e8e8);
    cursor: pointer;
    color: var(--text-color-secondary, #999);
    transition: all 0.3s;

    &:hover {
      background: var(--menu-hover-bg, rgba(139, 69, 19, 0.08));
      color: var(--text-color, #2c2c2c);
    }

    i {
      font-size: 16px;
      transition: transform 0.3s;
    }
  }
}

// 淡入淡出动画
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

// 移动端遮罩
.sidebar-container.is-mobile:not(.is-collapsed)::before {
  content: '';
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.45);
  z-index: -1;
}
</style>
