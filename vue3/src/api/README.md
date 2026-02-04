# API请求封装说明

## 概述

项目使用统一的API请求封装，支持用户端、商家端和管理端。

## 文件结构

```
src/api/
├── user.js              # 用户端API（函数导出）
├── seller.js            # 商家端API（对象导出 + 函数导出）
├── admin.js             # 管理端API（对象导出 + 函数导出）
├── SellerApi.js         # 商家端API（函数导出，兼容旧代码）
├── AdminApi.js          # 管理端API（函数导出，兼容旧代码）
└── README.md            # 本文档
```

## 使用方式

### 方式一：对象导出（推荐）

```javascript
import { sellerApi } from '@/api/seller'
import { adminApi } from '@/api/admin'

// 商家端API
sellerApi.getProfile()
sellerApi.getProducts({ current: 1, size: 10 })
sellerApi.createProduct(productData)

// 管理端API
adminApi.getUsers({ current: 1, size: 10 })
adminApi.updateUserStatus(userId, { status: 'ACTIVE' })
adminApi.reviewProduct(productId, { action: 'approve' })
```

### 方式二：函数导出（兼容）

```javascript
import { getProfile, getProducts, createProduct } from '@/api/seller'
import { getUsers, updateUserStatus, reviewProduct } from '@/api/admin'

// 商家端API
getProfile()
getProducts({ current: 1, size: 10 })
createProduct(productData)

// 管理端API
getUsers({ current: 1, size: 10 })
updateUserStatus(userId, { status: 'ACTIVE' })
reviewProduct(productId, { action: 'approve' })
```

### 方式三：使用配置对象（支持回调）

```javascript
import { sellerApi } from '@/api/seller'

// 带配置的请求
sellerApi.getProducts(
  { current: 1, size: 10 },
  {
    successMsg: '获取成功',
    onSuccess: (data) => {
      console.log('商品列表:', data)
    },
    onError: (error) => {
      console.error('获取失败:', error)
    }
  }
)
```

## API分类

### 商家端API (seller.js)

#### 店铺信息
- `getProfile()` - 获取商家个人信息
- `updateProfile(data)` - 更新商家个人信息
- `getShopInfo()` - 获取店铺信息
- `saveShopInfo(data)` - 创建/更新店铺信息

#### 商品管理
- `getProducts(params)` - 分页查询商品列表
- `getProduct(id)` - 获取商品详情
- `createProduct(data)` - 创建商品
- `updateProduct(id, data)` - 更新商品
- `deleteProduct(id)` - 删除商品
- `batchOnShelf(ids)` - 批量上架
- `batchOffShelf(ids)` - 批量下架
- `batchDeleteProducts(ids)` - 批量删除

#### 订单管理
- `getOrders(params)` - 分页查询订单列表
- `getOrder(id)` - 获取订单详情
- `shipOrder(id, data)` - 订单发货

#### 数据统计
- `getStatistics(params)` - 获取销售统计数据
- `getSalesTrend(params)` - 获取销售趋势数据
- `getProductRank(params)` - 获取商品销售排行

### 管理端API (admin.js)

#### 用户管理
- `getUsers(params)` - 分页查询用户列表
- `getUser(id)` - 获取用户详情
- `updateUser(id, data)` - 更新用户信息
- `updateUserStatus(id, data)` - 更新用户状态
- `updateUserRole(id, data)` - 更新用户角色
- `batchUpdateUserStatus(data)` - 批量更新用户状态

#### 商品审核
- `getPendingReviews(params)` - 分页查询待审核商品
- `getReviewDetail(id)` - 获取审核商品详情
- `getAIReviewSuggestion(id)` - 获取AI审核建议
- `reviewProduct(id, data)` - 审核商品（通过/驳回）
- `getReviewHistory(id)` - 获取审核历史记录

#### 数据统计
- `getPlatformStatistics(params)` - 获取平台统计数据
- `getSalesData(params)` - 获取销售数据
- `getUserGrowthData(params)` - 获取用户增长数据
- `exportStatistics(params)` - 导出统计数据

#### 系统设置
- `getCategories()` - 获取分类树
- `createCategory(data)` - 创建分类
- `updateCategory(id, data)` - 更新分类
- `deleteCategory(id)` - 删除分类
- `getRegions(params)` - 获取地区列表
- `createRegion(data)` - 创建地区
- `updateRegion(id, data)` - 更新地区
- `deleteRegion(id)` - 删除地区
- `getSystemConfig()` - 获取系统配置
- `updateSystemConfig(data)` - 更新系统配置
- `getOperationLogs(params)` - 获取操作日志

## 状态管理集成

### 商家状态管理 (store/seller.js)

```javascript
import { useSellerStore } from '@/store/seller'

const sellerStore = useSellerStore()

// 获取商家信息
await sellerStore.fetchProfile()

// 更新商家信息
await sellerStore.updateProfile({ name: '新名称' })

// 获取店铺信息
await sellerStore.fetchShopInfo()

// 保存店铺信息
await sellerStore.saveShopInfo(shopData)
```

### 管理端状态管理 (store/admin.js)

```javascript
import { useAdminStore } from '@/store/admin'

const adminStore = useAdminStore()

// 获取系统配置
await adminStore.fetchSystemConfig()

// 保存系统配置
await adminStore.saveSystemConfig(configData)

// 获取分类树
await adminStore.fetchCategoryTree()

// 创建分类
await adminStore.createCategory({ name: '新分类' })

// 获取统计数据
await adminStore.fetchStatistics({ startDate: '2024-01-01' })
```

## 错误处理

所有API请求都使用统一的错误处理机制：

1. **自动错误提示**：默认显示错误消息
2. **自定义错误处理**：通过`onError`回调自定义处理
3. **错误类型**：支持业务错误、网络错误、超时错误等
4. **Token过期处理**：自动跳转到登录页

## 请求配置

所有API方法都支持配置对象：

```javascript
{
  successMsg: '操作成功',        // 成功提示消息
  errorMsg: '操作失败',          // 错误提示消息
  showDefaultMsg: true,          // 是否显示默认提示
  onSuccess: (data) => {},       // 成功回调
  onError: (error) => {},        // 错误回调
  enableCache: false,            // 是否启用缓存（GET请求默认true）
  enableRetry: false,            // 是否启用重试
  retryCount: 3                  // 重试次数
}
```

## 权限检查

API请求会自动：
1. 从`useUserStore`获取token
2. 在请求头中添加`Authorization: Bearer ${token}`
3. 处理401错误并自动跳转登录页

## 缓存机制

- GET请求默认启用缓存（5分钟）
- 可通过`enableCache: false`禁用缓存
- 可通过`request.clearCache()`清理缓存

## 注意事项

1. **API前缀**：所有API自动添加`/api`前缀
2. **Token管理**：自动从store获取token，无需手动传递
3. **错误处理**：建议使用`onError`回调进行错误处理
4. **缓存策略**：GET请求默认缓存，POST/PUT/DELETE不缓存
5. **状态管理**：Store中已集成常用API方法，可直接使用

## 迁移指南

### 从旧API迁移到新API

**旧方式（SellerApi.js）：**
```javascript
import { getSellerProductPage } from '@/api/SellerApi'

getSellerProductPage(params, {
  onSuccess: (data) => { ... }
})
```

**新方式（seller.js）：**
```javascript
import { sellerApi } from '@/api/seller'

sellerApi.getProducts(params, {
  onSuccess: (data) => { ... }
})
```

两种方式都可以使用，新方式更符合对象导出的规范。
