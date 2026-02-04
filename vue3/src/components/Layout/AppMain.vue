<template>
  <section class="app-main">
    <transition name="fade-transform" mode="out-in">
      <router-view v-slot="{ Component, route: routeInfo }">
        <keep-alive :include="cachedViews">
          <component :is="Component" :key="routeInfo.path" />
        </keep-alive>
      </router-view>
    </transition>
  </section>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()

// 需要缓存的视图（根据路由meta中的keepAlive字段）
const cachedViews = computed(() => {
  // 这里可以根据实际需求配置需要缓存的组件名称
  return []
})
</script>

<style lang="scss" scoped>
.app-main {
  position: relative;
  width: 100%;
  height: 100%;
  overflow: hidden;
  background: var(--main-bg, #f5f7fa);
}

// 页面切换动画
.fade-transform-leave-active,
.fade-transform-enter-active {
  transition: all 0.3s;
}

.fade-transform-enter-from {
  opacity: 0;
  transform: translateX(30px);
}

.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(-30px);
}
</style>
