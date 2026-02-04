<template>
  <AuthForm
    title="欢迎回来"
    :fields="loginFields"
    :form-data="loginForm"
    :rules="rules"
    :loading="loading"
    submit-text="登录"
    :links="authLinks"
    @submit="handleLogin"
  />
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { login } from '@/api/user'
import { addDynamicRoutes } from '@/router'
import { UserOutlined, LockOutlined } from '@ant-design/icons-vue'
import AuthForm from '@/components/AuthForm.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

// 表单字段配置
const loginFields = [
  {
    prop: 'username',
    placeholder: '请输入用户名',
    icon: UserOutlined
  },
  {
    prop: 'password',
    type: 'password',
    placeholder: '请输入密码',
    icon: LockOutlined
  }
]

// 表单验证规则
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

// 底部链接配置
const authLinks = [
  { text: '忘记密码？', to: '/auth/forgot-password' },
  { text: '还没有账号？立即注册', to: '/auth/register' }
]

const handleLogin = async () => {
  loading.value = true
  try {
    // 使用API接口进行登录
    await login(loginForm, {
      successMsg: "登录成功",
      showDefaultMsg: true,
      onSuccess: async (data) => {
        userStore.setUserInfo(data)

        // 等待路由准备就绪
        await router.isReady()

        // 获取用户角色（优先使用userInfo.userType，其次使用roleType）
        // 注意：需要从store中获取，因为setUserInfo可能已经处理了数据结构
        const userInfo = data.userInfo || data
        const userRole = userInfo?.userType || data.roleType || userStore.userType || 'USER'
        
        console.log('登录成功，用户角色:', userRole, '用户信息:', userInfo)

        // 根据角色添加动态路由
        if (userRole === 'ADMIN' || userRole === 'SELLER') {
          addDynamicRoutes(userRole)
          // 等待一下，确保路由已添加
          await new Promise(resolve => setTimeout(resolve, 200))
        }

        // 根据角色决定跳转路径
        let redirectPath = route.query.redirect
        if (!redirectPath) {
          if (userRole === 'ADMIN') {
            redirectPath = '/back/dashboard'
          } else if (userRole === 'SELLER') {
            redirectPath = '/seller/dashboard'
          } else {
            redirectPath = '/home'
          }
        }

        // 使用replace而不是push，避免在历史记录中留下登录页
        try {
          await router.push(redirectPath)
        } catch (err) {
          // 如果路由不存在，跳转到404页面
          console.error('路由跳转失败:', err)
          router.push('/404')
        }
      },
      onError: (error) => {
        console.error('登录失败:', error)
      }
    })
  } finally {
    loading.value = false
  }
}
</script>

