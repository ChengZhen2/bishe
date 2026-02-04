# API使用示例

## 商家端API使用示例

### 基础使用

```javascript
import { sellerApi } from '@/api/seller'

// 获取商家信息
const profile = await sellerApi.getProfile()

// 获取商品列表
const products = await sellerApi.getProducts({
  current: 1,
  size: 10,
  status: 1
})

// 创建商品
await sellerApi.createProduct({
  title: '商品名称',
  categoryId: 1,
  price: 99.00,
  stock: 100
}, {
  successMsg: '商品创建成功'
})
```

### 在组件中使用

```vue
<script setup>
import { ref, onMounted } from 'vue'
import { sellerApi } from '@/api/seller'
import { useSellerStore } from '@/store/seller'

const sellerStore = useSellerStore()
const products = ref([])
const loading = ref(false)

// 方式1：直接使用API
const loadProducts = async () => {
  loading.value = true
  try {
    const data = await sellerApi.getProducts({
      current: 1,
      size: 10
    }, {
      onSuccess: (data) => {
        products.value = data.records || []
      },
      onError: (error) => {
        console.error('加载失败:', error)
      }
    })
  } finally {
    loading.value = false
  }
}

// 方式2：使用Store中的方法
const loadProfile = async () => {
  await sellerStore.fetchProfile()
}
</script>
```

## 管理端API使用示例

### 基础使用

```javascript
import { adminApi } from '@/api/admin'

// 获取用户列表
const users = await adminApi.getUsers({
  current: 1,
  size: 10,
  userType: 'USER'
})

// 更新用户状态
await adminApi.updateUserStatus(userId, {
  status: 'ACTIVE'
}, {
  successMsg: '状态更新成功'
})

// 审核商品
await adminApi.reviewProduct(productId, {
  action: 'approve',
  comment: '审核通过'
}, {
  successMsg: '审核完成'
})
```

### 在组件中使用

```vue
<script setup>
import { ref, onMounted } from 'vue'
import { adminApi } from '@/api/admin'
import { useAdminStore } from '@/store/admin'

const adminStore = useAdminStore()
const users = ref([])

// 方式1：直接使用API
const loadUsers = async () => {
  try {
    const data = await adminApi.getUsers({
      current: 1,
      size: 10
    })
    users.value = data.records || []
  } catch (error) {
    console.error('加载失败:', error)
  }
}

// 方式2：使用Store中的方法
const loadSystemConfig = async () => {
  await adminStore.fetchSystemConfig()
}
</script>
```

## 错误处理示例

```javascript
import { sellerApi } from '@/api/seller'

// 完整错误处理
sellerApi.getProducts(params, {
  onSuccess: (data) => {
    console.log('成功:', data)
    // 处理成功逻辑
  },
  onError: (error) => {
    console.error('错误类型:', error.type)
    console.error('错误消息:', error.message)
    console.error('错误代码:', error.code)
    
    // 根据错误类型处理
    switch(error.type) {
      case 'network':
        // 网络错误处理
        break
      case 'business':
        // 业务错误处理
        break
      case 'timeout':
        // 超时错误处理
        break
    }
  }
})
```

## 批量操作示例

```javascript
import { sellerApi } from '@/api/seller'

// 批量上架商品
await sellerApi.batchOnShelf([1, 2, 3], {
  successMsg: '批量上架成功'
})

// 批量删除商品
await sellerApi.batchDeleteProducts([1, 2, 3], {
  successMsg: '批量删除成功'
})
```

## 数据统计示例

```javascript
import { sellerApi } from '@/api/seller'

// 获取统计数据
const statistics = await sellerApi.getStatistics({
  startDate: '2024-01-01',
  endDate: '2024-01-31'
})

// 获取销售趋势
const trend = await sellerApi.getSalesTrend({
  days: 7
})
```

## Store集成示例

### 商家Store

```javascript
import { useSellerStore } from '@/store/seller'

const sellerStore = useSellerStore()

// 获取并缓存商家信息
await sellerStore.fetchProfile()

// 更新商家信息（自动更新store）
await sellerStore.updateProfile({
  name: '新名称',
  email: 'new@example.com'
})

// 获取并缓存店铺信息
await sellerStore.fetchShopInfo()

// 保存店铺信息（自动更新store）
await sellerStore.saveShopInfo({
  name: '店铺名称',
  description: '店铺描述'
})
```

### 管理端Store

```javascript
import { useAdminStore } from '@/store/admin'

const adminStore = useAdminStore()

// 获取系统配置（带缓存）
const config = await adminStore.fetchSystemConfig()

// 保存系统配置（自动更新store和缓存）
await adminStore.saveSystemConfig({
  systemName: '系统名称',
  servicePhone: '400-xxx-xxxx'
})

// 获取分类树（带缓存）
const categories = await adminStore.fetchCategoryTree()

// 创建分类（自动刷新分类树）
await adminStore.createCategory({
  name: '新分类',
  parentId: null,
  sort: 0
})

// 获取统计数据（带缓存）
const stats = await adminStore.fetchStatistics({
  startDate: '2024-01-01',
  endDate: '2024-01-31'
})
```

## 权限检查

所有API请求自动进行权限检查：

1. 自动从`useUserStore`获取token
2. 自动添加到请求头
3. Token过期自动跳转登录页

无需手动处理权限，只需确保用户已登录。

## 缓存管理

```javascript
import request from '@/utils/request'

// 清理所有缓存
request.clearCache()

// 清理特定接口缓存
request.clearCache('/seller/products')

// 获取缓存信息
const cacheInfo = request.getCacheInfo()
console.log('缓存数量:', cacheInfo.size)
```

## 最佳实践

1. **优先使用Store方法**：Store中已集成常用API，自动处理缓存和状态更新
2. **统一错误处理**：使用`onError`回调统一处理错误
3. **合理使用缓存**：GET请求默认缓存，POST/PUT/DELETE不缓存
4. **批量操作**：使用批量API提高性能
5. **类型安全**：建议使用TypeScript增强类型检查
