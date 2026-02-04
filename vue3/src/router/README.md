# 路由和权限系统说明

## 功能概述

已实现完整的Vue3路由和权限守卫系统，包括：

### ✅ 已完成功能

1. **基于角色的动态路由加载**
   - 根据用户角色（ADMIN/USER）动态加载路由
   - 管理员登录后自动加载后台管理路由
   - 普通用户只能访问前台路由

2. **路由守卫检查用户角色**
   - 完善的 `beforeEach` 路由守卫
   - 自动检查路由的 `meta.roles` 权限
   - 未授权访问自动跳转到404页面
   - 未登录用户访问需要登录的路由时跳转到登录页

3. **动态菜单根据角色显示**
   - Sidebar组件根据路由配置动态生成菜单
   - 只显示当前用户有权限访问的菜单项
   - 支持子菜单（如商城管理）
   - 自动根据路由meta信息显示图标和标题

4. **按钮级权限控制指令**
   - `v-permission`: 根据权限标识控制显示
   - `v-role`: 根据角色控制显示
   - `v-auth`: 根据登录状态控制显示

## 文件结构

```
src/
├── router/
│   ├── index.js              # 路由配置和守卫
│   └── README.md             # 本文档
├── utils/
│   ├── permission.js         # 权限工具函数
│   └── permission-usage.md   # 使用指南
├── directives/
│   └── permission.js         # 权限指令
├── store/
│   └── user.js               # 用户状态管理（已更新）
└── components/
    └── backend/
        └── Sidebar.vue       # 动态菜单组件（已更新）
```

## 路由配置说明

### 角色常量

```javascript
export const ROLES = {
  ADMIN: 'ADMIN',  // 管理员
  USER: 'USER'     // 普通用户
}
```

### 路由元信息

路由配置中的 `meta` 字段支持以下属性：

- `title`: 页面标题
- `icon`: 图标名称（用于菜单显示）
- `roles`: 允许访问的角色数组，如 `[ROLES.ADMIN]`
- `hidden`: 是否在菜单中隐藏（true/false）
- `permission`: 按钮级权限标识，如 `'user:manage'`
- `requiresAuth`: 是否需要登录（true/false）

### 示例

```javascript
{
  path: 'user',
  name: 'UserManagement',
  component: () => import('@/views/backend/user/index.vue'),
  meta: { 
    title: '用户管理', 
    icon: 'User',
    roles: [ROLES.ADMIN],        // 只有管理员可以访问
    permission: 'user:manage'    // 按钮级权限标识
  }
}
```

## 权限指令使用

### v-permission

```vue
<!-- 单个权限 -->
<el-button v-permission="'user:manage'">用户管理</el-button>

<!-- 多个权限（或关系） -->
<el-button v-permission="['user:manage', 'user:delete']">操作</el-button>
```

### v-role

```vue
<!-- 单个角色 -->
<el-button v-role="'ADMIN'">管理员功能</el-button>

<!-- 多个角色 -->
<el-button v-role="['ADMIN', 'SUPER_ADMIN']">高级功能</el-button>
```

### v-auth

```vue
<!-- 只有登录用户才能看到 -->
<el-button v-auth>需要登录</el-button>
```

## 权限工具函数

```javascript
import { hasRole, hasPermission, isAdmin, isUser, isAuthenticated } from '@/utils/permission'

// 检查角色
if (hasRole('ADMIN')) { ... }
if (hasRole(['ADMIN', 'SUPER_ADMIN'])) { ... }

// 检查权限
if (hasPermission('user:manage')) { ... }

// 检查登录状态
if (isAuthenticated()) { ... }

// 检查角色
if (isAdmin()) { ... }
if (isUser()) { ... }
```

## 路由守卫逻辑

1. **未登录用户**
   - 可以访问前台公开页面
   - 访问需要登录的页面 → 跳转到登录页
   - 访问后台路由 → 跳转到登录页

2. **普通用户（USER）**
   - 可以访问前台所有页面
   - 访问后台路由 → 跳转到前台首页
   - 访问登录/注册页 → 跳转到前台首页

3. **管理员（ADMIN）**
   - 可以访问后台所有管理页面
   - 访问前台首页 → 跳转到后台仪表盘
   - 可以访问前台其他页面（如查看详情）
   - 访问登录/注册页 → 跳转到后台仪表盘

## 动态路由加载

- 管理员登录后，首次访问后台路由时自动加载
- 应用启动时，如果用户已登录且是管理员，自动加载动态路由
- 退出登录时，重置动态路由标记

## 注意事项

1. 权限指令会直接移除DOM元素，而不是隐藏
2. 动态路由在首次访问后台时加载
3. 路由权限检查在路由守卫中自动进行
4. 菜单根据路由配置自动生成，无需手动维护

## 扩展说明

如需添加新角色或权限：

1. 在 `src/utils/permission.js` 中添加角色常量
2. 在路由配置中添加 `meta.roles` 和 `meta.permission`
3. 在 `src/store/user.js` 中添加角色判断逻辑
4. 更新路由守卫中的权限检查逻辑

详细使用说明请参考：`src/utils/permission-usage.md`
