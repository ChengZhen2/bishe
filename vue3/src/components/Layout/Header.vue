<template>
  <div class="header-container">
    <div class="header-left">
      <!-- 侧边栏切换按钮 -->
      <div class="hamburger" @click="toggleSidebar">
        <i :class="isCollapsed ? 'fas fa-bars' : 'fas fa-times'"></i>
      </div>

      <!-- 面包屑导航 -->
      <Breadcrumb />
    </div>

    <div class="header-right">
      <!-- 全屏按钮 -->
      <div class="header-item" @click="toggleFullscreen" v-if="!isMobile">
        <i :class="isFullscreen ? 'fas fa-compress' : 'fas fa-expand'"></i>
      </div>

      <!-- 消息通知 -->
      <a-dropdown :trigger="['click']" v-if="!isMobile">
        <div class="header-item notification">
          <a-badge :count="unreadCount" :offset="[8, 0]">
            <i class="fas fa-bell"></i>
          </a-badge>
        </div>
        <template #overlay>
          <a-menu class="notification-menu">
            <a-menu-item v-for="item in notifications" :key="item.id">
              <div class="notification-item">
                <div class="notification-title">{{ item.title }}</div>
                <div class="notification-time">{{ formatTime(item.createTime) }}</div>
              </div>
            </a-menu-item>
            <a-menu-item v-if="notifications.length === 0" disabled>
              <div class="notification-empty">暂无通知</div>
            </a-menu-item>
          </a-menu>
        </template>
      </a-dropdown>

      <!-- 用户信息下拉菜单 -->
      <a-dropdown :trigger="['click']">
        <div class="user-info">
          <a-avatar :size="32" :src="avatarUrl" class="user-avatar">
            {{ displayName.charAt(0) }}
          </a-avatar>
          <div class="user-details" v-if="!isMobile">
            <div class="user-name">{{ displayName }}</div>
            <div class="user-role">
              <a-tag :color="getRoleColor(userRole)" size="small">
                {{ getRoleLabel(userRole) }}
              </a-tag>
            </div>
          </div>
          <i class="fas fa-chevron-down dropdown-icon"></i>
        </div>
        <template #overlay>
          <a-menu class="user-menu">
            <a-menu-item key="profile" @click="goToProfile">
              <i class="fas fa-user"></i>
              <span>个人中心</span>
            </a-menu-item>
            <a-menu-item key="settings" @click="goToSettings">
              <i class="fas fa-cog"></i>
              <span>账户设置</span>
            </a-menu-item>
            <a-menu-divider />
            <a-menu-item key="logout" @click="handleLogout" danger>
              <i class="fas fa-sign-out-alt"></i>
              <span>退出登录</span>
            </a-menu-item>
          </a-menu>
        </template>
      </a-dropdown>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { useAppStore } from '@/store/app'
import { Modal } from 'ant-design-vue'
import Breadcrumb from './Breadcrumb.vue'

const router = useRouter()
const userStore = useUserStore()
const appStore = useAppStore()

// 响应式状态
const isMobile = ref(false)
const isFullscreen = ref(false)
const unreadCount = ref(0)
const notifications = ref([])

// 计算属性
const isCollapsed = computed(() => appStore.sidebarCollapsed)
const userInfo = computed(() => userStore.userInfo)
const userRole = computed(() => userStore.userType)
const displayName = computed(() => userStore.displayName)
const avatarUrl = computed(() => userStore.avatar)

// 切换侧边栏
const toggleSidebar = () => {
  appStore.toggleSidebar()
}

// 切换全屏
const toggleFullscreen = () => {
  if (!document.fullscreenElement) {
    document.documentElement.requestFullscreen()
    isFullscreen.value = true
  } else {
    if (document.exitFullscreen) {
      document.exitFullscreen()
      isFullscreen.value = false
    }
  }
}

// 全屏状态监听
const fullscreenChangeHandler = () => {
  isFullscreen.value = !!document.fullscreenElement
}

// 跳转到个人中心
const goToProfile = () => {
  const role = userRole.value
  if (role === 'ADMIN') {
    router.push('/admin/profile')
  } else if (role === 'SELLER') {
    router.push('/seller/profile')
  } else {
    router.push('/user/profile')
  }
}

// 跳转到设置
const goToSettings = () => {
  const role = userRole.value
  if (role === 'ADMIN') {
    router.push('/admin/system')
  } else if (role === 'SELLER') {
    router.push('/seller/profile')
  } else {
    router.push('/user/profile')
  }
}

// 退出登录
const handleLogout = () => {
  Modal.confirm({
    title: '确认退出',
    content: '确定要退出登录吗？',
    okText: '确定',
    cancelText: '取消',
    onOk: async () => {
      await userStore.logout()
      router.push('/auth/login')
    }
  })
}

// 工具函数
const getRoleLabel = (role) => {
  const map = {
    ADMIN: '管理员',
    SELLER: '商家',
    USER: '用户'
  }
  return map[role] || role
}

const getRoleColor = (role) => {
  const map = {
    ADMIN: 'red',
    SELLER: 'blue',
    USER: 'green'
  }
  return map[role] || 'default'
}

const formatTime = (timeStr) => {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  const now = new Date()
  const diff = now - date
  const minutes = Math.floor(diff / 60000)
  
  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  const hours = Math.floor(minutes / 60)
  if (hours < 24) return `${hours}小时前`
  return date.toLocaleDateString('zh-CN')
}

// 检测移动端
const checkMobile = () => {
  isMobile.value = window.innerWidth < 768
}

// 窗口大小变化监听
const handleResize = () => {
  checkMobile()
}

onMounted(() => {
  checkMobile()
  window.addEventListener('resize', handleResize)
  document.addEventListener('fullscreenchange', fullscreenChangeHandler)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  document.removeEventListener('fullscreenchange', fullscreenChangeHandler)
})
</script>

<style lang="scss" scoped>
.header-container {
  height: var(--header-height, 60px);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 16px;
  background: var(--header-bg, #fff);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  z-index: 999;
  position: relative;

  .header-left {
    display: flex;
    align-items: center;
    gap: 16px;
    flex: 1;
    min-width: 0;

    .hamburger {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 40px;
      height: 40px;
      cursor: pointer;
      border-radius: 6px;
      color: var(--text-color, #2c2c2c);
      transition: all 0.3s;

      &:hover {
        background: var(--hover-bg, rgba(139, 69, 19, 0.08));
        color: var(--primary-color, #8b4513);
      }

      i {
        font-size: 18px;
      }
    }
  }

  .header-right {
    display: flex;
    align-items: center;
    gap: 8px;

    .header-item {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 40px;
      height: 40px;
      cursor: pointer;
      border-radius: 6px;
      color: var(--text-color-secondary, #666);
      transition: all 0.3s;

      &:hover {
        background: var(--hover-bg, rgba(139, 69, 19, 0.08));
        color: var(--primary-color, #8b4513);
      }

      i {
        font-size: 16px;
      }

      &.notification {
        position: relative;
      }
    }

    .user-info {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 4px 12px;
      cursor: pointer;
      border-radius: 6px;
      transition: all 0.3s;

      &:hover {
        background: var(--hover-bg, rgba(139, 69, 19, 0.08));
      }

      .user-avatar {
        flex-shrink: 0;
      }

      .user-details {
        display: flex;
        flex-direction: column;
        gap: 2px;
        min-width: 0;

        .user-name {
          font-size: 14px;
          font-weight: 500;
          color: var(--text-color, #2c2c2c);
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
        }

        .user-role {
          line-height: 1;
        }
      }

      .dropdown-icon {
        font-size: 12px;
        color: var(--text-color-secondary, #999);
        transition: transform 0.3s;
      }
    }
  }
}

// 通知菜单样式
:deep(.notification-menu) {
  width: 320px;
  max-height: 400px;
  overflow-y: auto;

  .notification-item {
    padding: 8px 0;

    .notification-title {
      font-size: 14px;
      color: var(--text-color, #2c2c2c);
      margin-bottom: 4px;
    }

    .notification-time {
      font-size: 12px;
      color: var(--text-color-secondary, #999);
    }
  }

  .notification-empty {
    text-align: center;
    padding: 20px;
    color: var(--text-color-secondary, #999);
  }
}

// 用户菜单样式
:deep(.user-menu) {
  min-width: 160px;

  .ant-menu-item {
    display: flex;
        align-items: center;
        gap: 8px;

    i {
      width: 16px;
      text-align: center;
    }
  }
}

// 响应式
@media (max-width: 768px) {
  .header-container {
    padding: 0 12px;

    .header-left {
      gap: 8px;
    }

    .header-right {
      gap: 4px;
    }
  }
}
</style>
