<template>
  <div class="not-found">
    <div class="content">
      <h1>404</h1>
      <h2>页面未找到</h2>
      <p>抱歉，您访问的页面不存在</p>
      <a-button type="primary" @click="handleBackHome" class="back-home">
        返回首页
      </a-button>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const handleBackHome = () => {
  if (userStore.isAdmin) {
    router.push('/back/dashboard')
  } else if (userStore.isSeller) {
    router.push('/seller/dashboard')
  } else {
    router.push('/home')
  }
}
</script>

<style scoped>

</style> 