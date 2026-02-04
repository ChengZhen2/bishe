# 权限系统使用指南

## 概述

本系统实现了完整的基于角色的权限控制（RBAC），包括：
- 基于角色的动态路由加载
- 路由守卫检查用户角色
- 动态菜单根据角色显示
- 按钮级权限控制指令

## 角色定义

系统支持两种角色：
- `ADMIN`: 管理员，拥有所有后台管理权限
- `USER`: 普通用户，只能访问前台功能

## 路由权限配置

### 1. 路由元信息配置

在路由配置中，通过 `meta` 字段配置权限：

```javascript
{
  path: 'user',
  name: 'UserManagement',
  component: () => import('@/views/backend/user/index.vue'),
  meta: { 
    title: '用户管理', 
    icon: 'User',
    roles: [ROLES.ADMIN],  // 只有管理员可以访问
    permission: 'user:manage'  // 按钮级权限标识
  }
}
```

### 2. 路由权限字段说明

- `meta.roles`: 允许访问的角色数组，不设置则所有已登录用户都可访问
- `meta.hidden`: 是否在菜单中隐藏（true/false）
- `meta.permission`: 按钮级权限标识，用于按钮级权限控制
- `meta.requiresAuth`: 是否需要登录（true/false）

## 权限指令使用

### 1. v-permission 指令

用于根据权限标识控制元素的显示/隐藏：

```vue
<template>
  <!-- 单个权限 -->
  <el-button v-permission="'user:manage'">用户管理</el-button>
  
  <!-- 多个权限（或关系，满足任一即可） -->
  <el-button v-permission="['user:manage', 'user:delete']">操作按钮</el-button>
</template>
```

### 2. v-role 指令

用于根据角色控制元素的显示/隐藏：

```vue
<template>
  <!-- 单个角色 -->
  <el-button v-role="'ADMIN'">管理员功能</el-button>
  
  <!-- 多个角色（或关系） -->
  <el-button v-role="['ADMIN', 'SUPER_ADMIN']">高级功能</el-button>
</template>
```

### 3. v-auth 指令

用于控制只有登录用户才能看到的元素：

```vue
<template>
  <el-button v-auth>需要登录的功能</el-button>
</template>
```

## 权限工具函数

### 1. hasRole(roles)

检查用户是否有指定角色：

```javascript
import { hasRole } from '@/utils/permission'

// 检查是否是管理员
if (hasRole('ADMIN')) {
  // 管理员逻辑
}

// 检查是否是管理员或超级管理员
if (hasRole(['ADMIN', 'SUPER_ADMIN'])) {
  // 高级管理员逻辑
}
```

### 2. hasPermission(permissions)

检查用户是否有指定权限：

```javascript
import { hasPermission } from '@/utils/permission'

// 检查是否有用户管理权限
if (hasPermission('user:manage')) {
  // 执行用户管理操作
}
```

### 3. isAuthenticated()

检查用户是否已登录：

```javascript
import { isAuthenticated } from '@/utils/permission'

if (isAuthenticated()) {
  // 已登录用户逻辑
}
```

### 4. isAdmin() / isUser()

检查用户角色：

```javascript
import { isAdmin, isUser } from '@/utils/permission'

if (isAdmin()) {
  // 管理员逻辑
}

if (isUser()) {
  // 普通用户逻辑
}
```

## 动态路由

系统会根据用户角色动态加载路由：

- 管理员登录后，会自动加载所有后台管理路由
- 普通用户登录后，只能访问前台路由
- 路由在登录时自动添加，退出登录时自动清理

## 动态菜单

侧边栏菜单会根据用户角色动态生成：

- 只显示当前用户有权限访问的菜单项
- 菜单项从路由配置中自动读取
- 支持子菜单（如商城管理）

## 使用示例

### 示例1：按钮权限控制

```vue
<template>
  <div>
    <!-- 只有管理员可以看到的按钮 -->
    <el-button v-role="'ADMIN'" @click="deleteUser">删除用户</el-button>
    
    <!-- 有用户管理权限才能看到的按钮 -->
    <el-button v-permission="'user:manage'" @click="editUser">编辑用户</el-button>
    
    <!-- 登录用户才能看到的按钮 -->
    <el-button v-auth @click="viewProfile">查看个人资料</el-button>
  </div>
</template>
```

### 示例2：条件渲染

```vue
<template>
  <div>
    <template v-if="isAdmin()">
      <AdminPanel />
    </template>
    <template v-else>
      <UserPanel />
    </template>
  </div>
</template>

<script setup>
import { isAdmin } from '@/utils/permission'
</script>
```

### 示例3：路由权限检查

路由权限会在路由守卫中自动检查，无需手动处理。如果用户没有权限访问某个路由，会自动跳转到404页面。

## 注意事项

1. **权限指令会直接移除DOM元素**：使用 `v-permission`、`v-role`、`v-auth` 时，如果没有权限，元素会被从DOM中移除，而不是隐藏。

2. **动态路由加载时机**：动态路由在管理员登录后首次访问后台路由时自动加载。

3. **权限标识命名规范**：建议使用 `模块:操作` 的格式，如 `user:manage`、`user:delete`、`shop:order:manage`。

4. **角色检查**：系统会自动检查路由的 `meta.roles` 字段，确保用户有权限访问。

## 扩展权限系统

如果需要扩展权限系统（如添加更多角色或权限），可以：

1. 在 `src/utils/permission.js` 中添加新的角色常量
2. 在路由配置中添加相应的 `meta.roles` 和 `meta.permission`
3. 在 `src/store/user.js` 中添加角色判断逻辑
4. 更新 `src/router/index.js` 中的权限检查逻辑
