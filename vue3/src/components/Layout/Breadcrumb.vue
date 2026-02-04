<template>
  <a-breadcrumb class="breadcrumb-container" separator="/">
    <a-breadcrumb-item v-for="(item, index) in breadcrumbList" :key="index">
      <router-link v-if="index < breadcrumbList.length - 1 && item.path" :to="item.path">
        {{ item.title }}
      </router-link>
      <span v-else>{{ item.title }}</span>
    </a-breadcrumb-item>
  </a-breadcrumb>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'

const route = useRoute()
const userStore = useUserStore()

// 生成面包屑列表
const breadcrumbList = computed(() => {
  const list = []
  const matched = route.matched.filter(item => item.meta && item.meta.title)

  // 根据用户角色添加首页
  const role = userStore.userType
  let homePath = '/'
  let homeTitle = '首页'

  if (role === 'ADMIN') {
    homePath = '/admin/dashboard'
    homeTitle = '数据概览'
  } else if (role === 'SELLER') {
    homePath = '/seller/dashboard'
    homeTitle = '商家中心'
  } else if (role === 'USER') {
    homePath = '/home'
    homeTitle = '首页'
  }

  // 添加首页
  if (route.path !== homePath) {
    list.push({
      path: homePath,
      title: homeTitle
    })
  }

  // 添加路由匹配项
  matched.forEach((item, index) => {
    // 跳过隐藏的路由
    if (item.meta.hidden) return

    const title = item.meta.title
    const path = item.path

    // 避免重复添加首页
    if (path === homePath && list.length > 0) return

    list.push({
      path: path,
      title: title
    })
  })

  return list
})
</script>

<style lang="scss" scoped>
.breadcrumb-container {
  :deep(.ant-breadcrumb-link) {
    color: var(--text-color-secondary, #999);
    transition: color 0.3s;

    a {
      color: var(--text-color-secondary, #999);
      text-decoration: none;

      &:hover {
        color: var(--primary-color, #8b4513);
      }
    }
  }

  :deep(.ant-breadcrumb-separator) {
    color: var(--text-color-secondary, #999);
    margin: 0 8px;
  }

  :deep(.ant-breadcrumb-item:last-child) {
    .ant-breadcrumb-link {
      color: var(--text-color, #2c2c2c);
      font-weight: 500;
    }
  }
}
</style>
