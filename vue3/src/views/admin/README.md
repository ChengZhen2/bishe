# 管理端页面组件说明

## 概述

已创建完整的管理端Vue3页面组件，使用Ant Design Vue组件库，实现系统管理功能。

## 已创建的文件

### 1. API文件
- `src/api/AdminApi.js` - 管理端API接口封装

### 2. 页面组件

#### 用户管理
- `src/views/admin/UserList.vue` - 用户管理页面
  - 用户列表（分页、搜索、筛选）
  - 用户详情查看
  - 用户状态切换（启用/禁用/封禁）
  - 用户角色修改（USER/SELLER/ADMIN）
  - 批量操作（批量启用/禁用）

#### 商品审核
- `src/views/admin/ReviewList.vue` - 商品审核列表页面
  - 待审核商品列表
  - 审核状态筛选
  - 商品信息展示
  
- `src/views/admin/ReviewDetail.vue` - 商品审核详情页面
  - 商品详细信息展示
  - AI审核建议（合规性评分、建议、风险提示）
  - 审核操作（通过/驳回）
  - 审核历史记录

#### 数据监控
- `src/views/admin/Statistics.vue` - 数据监控页面
  - 数据统计卡片（用户数、订单数、销售额、商品数）
  - 销售数据趋势图（ECharts双轴图表）
  - 用户增长趋势图（ECharts折线图）
  - 订单状态分布图（ECharts饼图）
  - 商品分类分布图（ECharts环形图）
  - 数据导出功能

#### 系统设置
- `src/views/admin/SystemConfig.vue` - 系统设置页面
  - 分类管理（树形结构展示和编辑）
  - 地区管理（表格形式）
  - 系统参数配置（系统名称、Logo、客服信息、公告）
  - 操作日志查看（分页、搜索、日期筛选）

## 功能特性

### 1. 用户管理功能
- ✅ 用户列表分页展示
- ✅ 多条件搜索（用户名、邮箱、类型、状态）
- ✅ 用户详情查看
- ✅ 用户信息编辑
- ✅ 用户状态切换（开关形式）
- ✅ 用户角色修改
- ✅ 用户封禁/解封
- ✅ 批量启用/禁用

### 2. 商品审核功能
- ✅ 待审核商品列表
- ✅ 审核状态筛选
- ✅ 商品详情展示
- ✅ AI审核建议展示
  - 合规性评分（进度条）
  - 审核建议
  - 风险提示
- ✅ 审核操作（通过/驳回）
- ✅ 审核意见填写
- ✅ 审核历史记录（时间线展示）

### 3. 数据监控功能
- ✅ 数据统计卡片
- ✅ 销售数据趋势图（柱状图+折线图双轴）
- ✅ 用户增长趋势图（面积折线图）
- ✅ 订单状态分布图（饼图）
- ✅ 商品分类分布图（环形图）
- ✅ 日期范围选择
- ✅ 数据导出（Excel）

### 4. 系统设置功能
- ✅ 分类管理
  - 树形结构展示
  - 新增/编辑/删除分类
  - 父分类选择
  - 排序设置
  - 状态管理
- ✅ 地区管理
  - 表格展示
  - 新增/编辑/删除地区
  - 地区代码管理
  - 父地区关联
- ✅ 系统参数配置
  - 系统名称
  - 系统Logo上传
  - 客服电话/邮箱
  - 系统公告
- ✅ 操作日志
  - 分页展示
  - 日期范围筛选
  - 操作人搜索
  - 操作类型标签

## 技术实现

### 组件库
- 使用 Ant Design Vue 4.x
- 表格、表单、树形控件等组件

### 图表
- 使用 ECharts 6.x
- 支持多种图表类型（折线图、柱状图、饼图、环形图）

### 响应式布局
- 使用 Ant Design Vue 的栅格系统
- 支持移动端适配

### 样式设计
- 复用新中式配色方案（#8b4513棕色主题）
- 统一的卡片、按钮、表格样式
- 渐变按钮效果

## API接口

所有API使用前缀：`/api/admin/`

### 用户管理
- `GET /admin/user/page` - 分页查询用户列表
- `GET /admin/user/:id` - 获取用户详情
- `PUT /admin/user/:id` - 更新用户信息
- `PUT /admin/user/:id/status` - 更新用户状态
- `PUT /admin/user/:id/role` - 更新用户角色
- `PUT /admin/user/batch/status` - 批量更新用户状态

### 商品审核
- `GET /admin/product/review/page` - 分页查询待审核商品
- `GET /admin/product/review/:id` - 获取审核商品详情
- `GET /admin/product/review/:id/ai-suggestion` - 获取AI审核建议
- `PUT /admin/product/review/:id/approve` - 审核通过
- `PUT /admin/product/review/:id/reject` - 审核驳回
- `GET /admin/product/review/:id/history` - 获取审核历史

### 数据监控
- `GET /admin/statistics` - 获取统计数据
- `GET /admin/statistics/sales` - 获取销售数据
- `GET /admin/statistics/user-growth` - 获取用户增长数据
- `GET /admin/statistics/export` - 导出数据

### 系统设置
- `GET /admin/system/category/tree` - 获取分类树
- `POST /admin/system/category` - 创建分类
- `PUT /admin/system/category/:id` - 更新分类
- `DELETE /admin/system/category/:id` - 删除分类
- `GET /admin/system/region/list` - 获取地区列表
- `POST /admin/system/region` - 创建地区
- `PUT /admin/system/region/:id` - 更新地区
- `DELETE /admin/system/region/:id` - 删除地区
- `GET /admin/system/config` - 获取系统配置
- `PUT /admin/system/config` - 更新系统配置
- `GET /admin/system/operation-logs` - 获取操作日志

## 使用示例

### 路由配置

```javascript
{
  path: '/admin',
  component: AdminLayout,
  children: [
    {
      path: 'users',
      name: 'AdminUserList',
      component: () => import('@/views/admin/UserList.vue')
    },
    {
      path: 'review',
      name: 'AdminReviewList',
      component: () => import('@/views/admin/ReviewList.vue')
    },
    {
      path: 'review/:id',
      name: 'AdminReviewDetail',
      component: () => import('@/views/admin/ReviewDetail.vue')
    },
    {
      path: 'statistics',
      name: 'AdminStatistics',
      component: () => import('@/views/admin/Statistics.vue')
    },
    {
      path: 'system',
      name: 'AdminSystemConfig',
      component: () => import('@/views/admin/SystemConfig.vue')
    }
  ]
}
```

## 注意事项

1. **日期处理**：使用原生Date对象，不依赖dayjs库
2. **文件上传**：系统Logo上传使用统一的文件上传接口
3. **ECharts图表**：需要在组件卸载时销毁图表实例，避免内存泄漏
4. **树形控件**：分类管理使用Ant Design Vue的Tree组件，支持展开/折叠
5. **响应式设计**：所有页面都支持移动端响应式布局

## 依赖要求

- Vue 3
- Ant Design Vue 4.x
- ECharts 6.x
- Pinia
- Vue Router 4

## 后续扩展

如需扩展功能，可以：
1. 在`AdminApi.js`中添加新的API接口
2. 创建新的页面组件复用现有样式
3. 添加更多图表类型和数据分析功能
