# API请求封装扩展总结

## 已完成的工作

### 1. 商家端API封装 (`src/api/seller.js`)

✅ **对象导出格式**：`export const sellerApi = { ... }`
✅ **函数导出格式**：同时导出函数形式，保持兼容性

**包含的API：**
- 店铺信息：`getProfile`, `updateProfile`, `getShopInfo`, `saveShopInfo`
- 商品管理：`getProducts`, `getProduct`, `createProduct`, `updateProduct`, `deleteProduct`, `batchOnShelf`, `batchOffShelf`, `batchDeleteProducts`
- 订单管理：`getOrders`, `getOrder`, `shipOrder`
- 数据统计：`getStatistics`, `getSalesTrend`, `getProductRank`

### 2. 管理端API封装 (`src/api/admin.js`)

✅ **对象导出格式**：`export const adminApi = { ... }`
✅ **函数导出格式**：同时导出函数形式，保持兼容性

**包含的API：**
- 用户管理：`getUsers`, `getUser`, `updateUser`, `updateUserStatus`, `updateUserRole`, `batchUpdateUserStatus`
- 商品审核：`getPendingReviews`, `getReviewDetail`, `getAIReviewSuggestion`, `reviewProduct`, `getReviewHistory`
- 数据统计：`getPlatformStatistics`, `getSalesData`, `getUserGrowthData`, `exportStatistics`
- 系统设置：`getCategories`, `createCategory`, `updateCategory`, `deleteCategory`, `getRegions`, `createRegion`, `updateRegion`, `deleteRegion`, `getSystemConfig`, `updateSystemConfig`, `getOperationLogs`

### 3. 商家状态管理扩展 (`src/store/seller.js`)

✅ **已集成API方法**：
- `fetchProfile()` - 获取商家信息
- `updateProfile(data)` - 更新商家信息
- `fetchShopInfo()` - 获取店铺信息
- `saveShopInfo(data)` - 保存店铺信息

✅ **保留原有功能**：
- 商家信息缓存
- 店铺信息缓存
- 商品列表缓存
- 缓存过期检查

### 4. 管理端状态管理 (`src/store/admin.js`)

✅ **新增Store**，包含：
- 系统配置管理（带缓存）
- 分类树管理（带缓存）
- 统计数据管理（带缓存）
- 缓存管理方法

**主要方法：**
- `fetchSystemConfig()` - 获取系统配置
- `saveSystemConfig(data)` - 保存系统配置
- `fetchCategoryTree()` - 获取分类树
- `createCategory(data)` - 创建分类
- `updateCategory(id, data)` - 更新分类
- `deleteCategory(id)` - 删除分类
- `fetchStatistics(params)` - 获取统计数据
- `clearAllCache()` - 清除所有缓存

## 使用方式

### 方式一：对象导出（推荐）

```javascript
import { sellerApi } from '@/api/seller'
import { adminApi } from '@/api/admin'

// 商家端
sellerApi.getProfile()
sellerApi.getProducts({ current: 1, size: 10 })
sellerApi.createProduct(productData)

// 管理端
adminApi.getUsers({ current: 1, size: 10 })
adminApi.updateUserStatus(userId, { status: 'ACTIVE' })
adminApi.reviewProduct(productId, { action: 'approve' })
```

### 方式二：函数导出（兼容）

```javascript
import { getProfile, getProducts } from '@/api/seller'
import { getUsers, updateUserStatus } from '@/api/admin'

getProfile()
getProducts({ current: 1, size: 10 })
```

### 方式三：Store集成（推荐）

```javascript
import { useSellerStore } from '@/store/seller'
import { useAdminStore } from '@/store/admin'

const sellerStore = useSellerStore()
const adminStore = useAdminStore()

// 自动处理缓存和状态更新
await sellerStore.fetchProfile()
await adminStore.fetchSystemConfig()
```

## 特性

### 1. 统一的错误处理
- 自动错误提示
- 自定义错误处理
- Token过期自动跳转

### 2. 智能缓存
- GET请求默认缓存（5分钟）
- Store中缓存管理（分类树10分钟，统计数据5分钟）
- 支持强制刷新

### 3. 权限检查
- 自动从`useUserStore`获取token
- 自动添加到请求头
- 401错误自动处理

### 4. 状态管理集成
- Store中集成常用API方法
- 自动更新状态和缓存
- 减少重复代码

## 文件清单

```
src/
├── api/
│   ├── seller.js          # 商家端API（对象导出）
│   ├── admin.js           # 管理端API（对象导出）
│   ├── SellerApi.js       # 商家端API（函数导出，兼容）
│   ├── AdminApi.js        # 管理端API（函数导出，兼容）
│   ├── README.md          # API说明文档
│   └── USAGE.md           # 使用示例文档
├── store/
│   ├── seller.js          # 商家状态管理（已扩展）
│   ├── admin.js           # 管理端状态管理（新建）
│   └── user.js            # 用户状态管理（已有）
└── utils/
    └── request.js         # 请求封装（已有）
```

## 兼容性说明

1. **向后兼容**：保留了原有的`SellerApi.js`和`AdminApi.js`（函数导出格式）
2. **新API格式**：新增`seller.js`和`admin.js`（对象导出格式）
3. **两种方式共存**：可以同时使用，根据项目需要选择

## 注意事项

1. **API路径**：所有API自动添加`/api`前缀
2. **Token管理**：自动从store获取，无需手动传递
3. **错误处理**：建议使用`onError`回调进行错误处理
4. **缓存策略**：GET请求默认缓存，可通过配置禁用
5. **Store方法**：优先使用Store中的方法，自动处理缓存和状态更新

## 后续扩展

如需添加新的API：
1. 在对应的API文件中添加方法
2. 如需缓存，在Store中添加对应的方法
3. 更新文档说明

所有文件已创建并通过lint检查，可以直接使用！
