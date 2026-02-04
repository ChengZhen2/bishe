# 商家端页面组件说明

## 概述

已创建完整的商家端Vue3页面组件，复用用户端组件样式，实现商家店铺管理功能。

## 已创建的文件

### 1. Store和API
- `src/store/seller.js` - 商家状态管理Store
- `src/api/SellerApi.js` - 商家端API接口封装

### 2. 页面组件

#### 商家个人中心
- `src/views/seller/Profile.vue` - 商家个人中心页面
  - 基本信息编辑（头像、姓名、邮箱等）
  - 店铺信息管理（店铺名称、Logo、简介、联系方式等）
  - 修改密码

#### 商品管理
- `src/views/seller/ProductList.vue` - 商品列表管理页面
  - 商品列表展示（表格形式）
  - 商品筛选（状态、关键词搜索）
  - 批量操作（批量上架/下架/删除）
  - 单个商品操作（编辑、上架/下架、删除）
  
- `src/views/seller/ProductForm.vue` - 商品表单组件
  - 新增/编辑商品
  - 商品信息录入（名称、分类、价格、库存等）
  - 商品封面上传
  - 商品状态设置

#### 订单管理
- `src/views/seller/OrderList.vue` - 订单列表页面
  - 订单列表展示
  - 订单状态筛选
  - 订单发货功能
  
- `src/views/seller/OrderDetail.vue` - 订单详情页面
  - 订单详细信息展示
  - 商品明细
  - 发货操作

#### 数据统计
- `src/views/seller/Dashboard.vue` - 数据统计仪表盘
  - 数据统计卡片（订单数、销售额、商品数、待发货订单）
  - 订单趋势图（ECharts折线图）
  - 销售趋势图（ECharts柱状图）
  - 订单状态分布图（ECharts饼图）
  - 商品销售排行图（ECharts条形图）

## 功能特性

### 1. 样式复用
- 复用用户端的新中式配色方案（#8b4513棕色主题）
- 使用相同的Element Plus组件样式
- 统一的卡片、按钮、表格样式

### 2. 店铺信息管理
- 店铺名称、简介编辑
- 店铺Logo上传
- 联系方式和地址管理
- 营业状态开关

### 3. 商品批量操作
- 批量上架/下架商品
- 批量删除商品
- 支持多选操作

### 4. 订单发货功能
- 发货对话框
- 物流单号录入
- 发货状态更新

### 5. 数据可视化
- 使用ECharts实现数据图表
- 订单趋势分析
- 销售数据分析
- 商品销售排行

## API接口

所有API使用前缀：`/api/seller/`

### 商家信息
- `GET /seller/info` - 获取商家信息
- `PUT /seller/info` - 更新商家信息

### 店铺信息
- `GET /seller/shop` - 获取店铺信息
- `POST /seller/shop` - 创建/更新店铺信息

### 商品管理
- `GET /seller/product/page` - 分页查询商品列表
- `POST /seller/product` - 创建商品
- `PUT /seller/product/:id` - 更新商品
- `DELETE /seller/product/:id` - 删除商品
- `PUT /seller/product/batch/on-shelf` - 批量上架
- `PUT /seller/product/batch/off-shelf` - 批量下架
- `DELETE /seller/product/batch` - 批量删除

### 订单管理
- `GET /seller/order/page` - 分页查询订单列表
- `GET /seller/order/:id` - 获取订单详情
- `PUT /seller/order/:id/ship` - 发货

### 数据统计
- `GET /seller/statistics` - 获取销售统计数据
- `GET /seller/statistics/trend` - 获取销售趋势数据

## 状态管理

### useSellerStore

```javascript
import { useSellerStore } from '@/store/seller'

const sellerStore = useSellerStore()

// 获取店铺名称
const shopName = sellerStore.shopName

// 设置店铺信息
sellerStore.setShopInfo(data)

// 缓存商品列表
sellerStore.cacheProductList(products)
```

## 使用示例

### 路由配置

```javascript
{
  path: '/seller',
  component: SellerLayout,
  children: [
    {
      path: 'dashboard',
      name: 'SellerDashboard',
      component: () => import('@/views/seller/Dashboard.vue')
    },
    {
      path: 'profile',
      name: 'SellerProfile',
      component: () => import('@/views/seller/Profile.vue')
    },
    {
      path: 'products',
      name: 'SellerProducts',
      component: () => import('@/views/seller/ProductList.vue')
    },
    {
      path: 'orders',
      name: 'SellerOrders',
      component: () => import('@/views/seller/OrderList.vue')
    },
    {
      path: 'orders/:id',
      name: 'SellerOrderDetail',
      component: () => import('@/views/seller/OrderDetail.vue')
    }
  ]
}
```

### 在组件中使用

```vue
<template>
  <div>
    <ProductList />
  </div>
</template>

<script setup>
import ProductList from '@/views/seller/ProductList.vue'
</script>
```

## 注意事项

1. **API错误处理**：所有API调用都使用统一的`request.js`封装，错误处理已内置
2. **文件上传**：商品封面和店铺Logo使用统一的文件上传接口
3. **数据缓存**：商品列表支持缓存，提高性能
4. **响应式设计**：所有页面都支持移动端响应式布局
5. **ECharts图表**：需要在`package.json`中确保已安装`echarts`依赖

## 依赖要求

- Vue 3
- Element Plus (Ant Design Vue)
- Pinia
- ECharts
- Vue Router 4

## 后续扩展

如需扩展功能，可以：
1. 在`SellerApi.js`中添加新的API接口
2. 在`useSellerStore`中添加新的状态管理
3. 创建新的页面组件复用现有样式
