import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import { createPinia } from 'pinia'
import Antd from 'ant-design-vue'
import 'ant-design-vue/dist/reset.css'

// 导入Font Awesome
import '@fortawesome/fontawesome-free/css/all.css'

// 导入权限指令
import { permission, role, auth } from '@/directives/permission'
// 导入路由初始化
import { addDynamicRoutes } from './router'
import { useUserStore } from './store/user'

const app = createApp(App)
const pinia = createPinia()

app.use(pinia)
app.use(router)
app.use(Antd)

// 注册全局指令
app.directive('permission', permission)
app.directive('role', role)
app.directive('auth', auth)

// 应用启动时初始化路由
router.isReady().then(() => {
  const userStore = useUserStore()
  // 如果用户已登录且是管理员或商家，加载动态路由
  if (userStore.isLoggedIn && (userStore.isAdmin || userStore.userType === 'SELLER')) {
    addDynamicRoutes(userStore.userType)
  }
})

// 添加全局错误处理器来抑制ResizeObserver警告
const originalConsoleError = console.error
console.error = (...args) => {
  if (args[0] && args[0].includes && args[0].includes('ResizeObserver loop')) {
    return
  }
  originalConsoleError(...args)
}

app.mount('#app')
