# 多角色布局组件说明

## 概述

已创建完整的多角色布局系统，支持用户端、商家端和管理端，根据用户角色动态显示不同的侧边栏菜单。

## 组件结构

```
components/Layout/
├── index.vue          # 主布局组件
├── Sidebar.vue        # 侧边栏（动态菜单）
├── Header.vue         # 顶部栏
├── Breadcrumb.vue     # 面包屑导航
├── AppMain.vue        # 主要内容区
└── README.md          # 本文档
```

## 菜单配置

菜单配置在 `src/config/menu.js` 中：

```javascript
import { getMenuByRole, menuConfig } from '@/config/menu'

// 根据角色获取菜单
const menu = getMenuByRole('ADMIN') // USER | SELLER | ADMIN

// 或直接使用配置对象
const userMenu = menuConfig.user
const sellerMenu = menuConfig.seller
const adminMenu = menuConfig.admin
```

## 使用方式

### 在路由中使用

```javascript
// router/index.js
import Layout from '@/components/Layout/index.vue'

{
  path: '/admin',
  component: Layout,
  children: [
    {
      path: 'dashboard',
      component: () => import('@/views/admin/Dashboard.vue')
    }
  ]
}
```

### 在组件中使用

```vue
<template>
  <Layout :sidebar-theme="'light'">
    <!-- 内容会自动通过router-view渲染 -->
  </Layout>
</template>

<script setup>
import Layout from '@/components/Layout/index.vue'
</script>
```

## 功能特性

### 1. 动态菜单
- ✅ 根据用户角色（USER/SELLER/ADMIN）自动显示对应菜单
- ✅ 支持子菜单
- ✅ 菜单项自动高亮当前路由
- ✅ 自动展开包含当前路由的父菜单

### 2. 响应式布局
- ✅ 移动端自动适配
- ✅ 侧边栏可折叠
- ✅ 移动端侧边栏抽屉式显示
- ✅ 移动端遮罩层

### 3. 顶部栏功能
- ✅ 侧边栏切换按钮
- ✅ 面包屑导航
- ✅ 全屏切换
- ✅ 消息通知（可扩展）
- ✅ 用户信息下拉菜单
- ✅ 角色标签显示
- ✅ 退出登录

### 4. 面包屑导航
- ✅ 自动根据路由生成
- ✅ 根据用户角色显示不同的首页
- ✅ 支持路由跳转

### 5. 动画效果
- ✅ 菜单展开/收起动画
- ✅ 页面切换动画
- ✅ 侧边栏折叠动画

## 组件说明

### Layout/index.vue - 主布局

**Props:**
- `sidebarTheme`: 侧边栏主题 ('light' | 'dark')，默认 'light'

**功能:**
- 管理整体布局结构
- 响应式适配
- 移动端遮罩处理

### Sidebar.vue - 侧边栏

**Props:**
- `theme`: 主题 ('light' | 'dark')，默认 'light'

**功能:**
- 动态菜单生成
- 菜单折叠/展开
- 路由高亮
- 移动端适配

### Header.vue - 顶部栏

**功能:**
- 侧边栏切换
- 面包屑导航
- 全屏切换
- 消息通知
- 用户信息菜单

### Breadcrumb.vue - 面包屑

**功能:**
- 自动生成面包屑
- 根据角色显示首页
- 路由跳转支持

### AppMain.vue - 主内容区

**功能:**
- 路由视图渲染
- 页面切换动画
- 滚动处理

## CSS变量

布局使用CSS变量统一管理主题色，可在全局样式中覆盖：

```css
:root {
  --sidebar-width: 220px;
  --sidebar-collapsed-width: 64px;
  --header-height: 60px;
  --primary-color: #8b4513;
  --sidebar-bg: #fff;
  --header-bg: #fff;
  --main-bg: #f5f7fa;
  --text-color: #2c2c2c;
  --text-color-secondary: #999;
  --border-color: #e8e8e8;
  --menu-hover-bg: rgba(139, 69, 19, 0.08);
  --menu-active-bg: rgba(139, 69, 19, 0.15);
  --menu-active-color: #8b4513;
}
```

## 菜单配置扩展

### 添加新菜单项

在 `src/config/menu.js` 中添加：

```javascript
export const userMenuConfig = [
  // ... 现有菜单
  {
    path: '/user/new-page',
    title: '新页面',
    icon: 'star',
    meta: { title: '新页面' }
  }
]
```

### 添加子菜单

```javascript
{
  path: '/user',
  title: '用户中心',
  icon: 'user',
  children: [
    {
      path: '/user/profile',
      title: '个人资料',
      icon: 'profile'
    },
    {
      path: '/user/settings',
      title: '账户设置',
      icon: 'setting'
    }
  ]
}
```

## 响应式断点

- **桌面端**: >= 768px - 侧边栏固定显示
- **移动端**: < 768px - 侧边栏抽屉式显示

## 状态管理

布局组件使用以下Store：
- `useUserStore` - 用户信息和角色
- `useAppStore` - 侧边栏折叠状态

## 注意事项

1. **路由配置**: 确保路由的 `meta.title` 字段已设置，用于面包屑显示
2. **图标配置**: 菜单图标使用Font Awesome，确保已引入
3. **角色检查**: 菜单根据 `userStore.userType` 自动切换
4. **移动端**: 移动端会自动收起侧边栏，点击遮罩可关闭

## 自定义主题

可以通过覆盖CSS变量来自定义主题：

```css
.layout-container {
  --primary-color: #1890ff;
  --sidebar-bg: #001529;
  --header-bg: #fff;
}
```

## 扩展功能

### 添加消息通知

在 `Header.vue` 中扩展：

```javascript
const loadNotifications = async () => {
  // 加载通知数据
  notifications.value = await getNotifications()
  unreadCount.value = notifications.value.filter(n => !n.read).length
}
```

### 添加菜单权限

在 `menu.js` 中添加权限字段：

```javascript
{
  path: '/admin/users',
  title: '用户管理',
  icon: 'users',
  permission: 'user:manage' // 权限标识
}
```

然后在 `Sidebar.vue` 中过滤：

```javascript
const menuItems = computed(() => {
  const role = userStore.userType
  const menuConfig = getMenuByRole(role)
  
  return menuConfig
    .filter(item => hasPermission(item.permission))
    .map(item => ({ ... }))
})
```

所有组件已创建完成，可以直接使用！
