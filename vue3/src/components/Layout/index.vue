<template>
  <div class="layout-container" :class="{ 'is-mobile': isMobile }">
    <!-- 侧边栏 -->
    <Sidebar :theme="sidebarTheme" />

    <!-- 主内容区 -->
    <div class="main-container" :style="{ marginLeft: sidebarMarginLeft }">
      <!-- 顶部栏 -->
      <Header />

      <!-- 内容区域 -->
      <div class="content-wrapper">
        <AppMain />
      </div>
    </div>

    <!-- 移动端遮罩 -->
    <div
      v-if="isMobile && !isCollapsed"
      class="mobile-mask"
      @click="toggleSidebar"
    ></div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted } from 'vue'
import { useAppStore } from '@/store/app'
import { useUserStore } from '@/store/user'
import Sidebar from './Sidebar.vue'
import Header from './Header.vue'
import AppMain from './AppMain.vue'

const props = defineProps({
  sidebarTheme: {
    type: String,
    default: 'light'
  }
})

const appStore = useAppStore()
const userStore = useUserStore()

// 响应式状态
const isMobile = ref(false)

// 计算属性
const isCollapsed = computed(() => appStore.sidebarCollapsed)

// 侧边栏左边距（用于主内容区）
const sidebarMarginLeft = computed(() => {
  if (isMobile.value) {
    return '0'
  }
  return isCollapsed.value ? '64px' : '220px'
})

// 切换侧边栏
const toggleSidebar = () => {
  appStore.toggleSidebar()
}

// 检测移动端
const checkMobile = () => {
  isMobile.value = window.innerWidth < 768
  if (isMobile.value) {
    // 移动端默认收起侧边栏
    if (!appStore.sidebarCollapsed) {
      appStore.toggleSidebar()
    }
  }
}

// 窗口大小变化监听
const handleResize = () => {
  checkMobile()
}

// 监听用户角色变化，可以在这里处理路由动态添加等逻辑
watch(() => userStore.userType, (newRole) => {
  // 角色变化时的处理逻辑
  console.log('用户角色变化:', newRole)
}, { immediate: true })

onMounted(() => {
  checkMobile()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
})
</script>

<style lang="scss" scoped>
.layout-container {
  position: relative;
  height: 100vh;
  width: 100%;
  overflow: hidden;
  background: var(--layout-bg, #f5f7fa);

  &.is-mobile {
    .main-container {
      margin-left: 0 !important;
    }
  }

  .main-container {
    height: 100vh;
    transition: margin-left 0.3s cubic-bezier(0.4, 0, 0.2, 1);
    display: flex;
    flex-direction: column;
    overflow: hidden;
  }

  .content-wrapper {
    flex: 1;
    position: relative;
    overflow: hidden;
    padding: 16px;
    overflow-y: auto;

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

  .mobile-mask {
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: rgba(0, 0, 0, 0.45);
    z-index: 999;
    transition: opacity 0.3s;
  }
}

// CSS变量定义（可在全局样式中覆盖）
:root {
  --sidebar-width: 220px;
  --sidebar-collapsed-width: 64px;
  --header-height: 60px;
  --primary-color: #8b4513;
  --sidebar-bg: #fff;
  --header-bg: #fff;
  --main-bg: #f5f7fa;
  --layout-bg: #f5f7fa;
  --text-color: #2c2c2c;
  --text-color-secondary: #999;
  --border-color: #e8e8e8;
  --menu-hover-bg: rgba(139, 69, 19, 0.08);
  --menu-active-bg: rgba(139, 69, 19, 0.15);
  --menu-active-color: #8b4513;
  --hover-bg: rgba(139, 69, 19, 0.08);
  --logo-bg: rgba(139, 69, 19, 0.02);
}

// 响应式
@media (max-width: 768px) {
  .layout-container {
    .content-wrapper {
      padding: 12px;
    }
  }
}
</style>
