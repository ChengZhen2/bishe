import { defineStore } from 'pinia'
import { sellerApi } from '@/api/seller'

// 安全的localStorage操作工具
const storage = {
  get(key) {
    try {
      const item = localStorage.getItem(key)
      return item ? JSON.parse(item) : null
    } catch (error) {
      console.warn(`Failed to parse localStorage item: ${key}`, error)
      localStorage.removeItem(key)
      return null
    }
  },

  set(key, value) {
    try {
      localStorage.setItem(key, JSON.stringify(value))
    } catch (error) {
      console.error(`Failed to set localStorage item: ${key}`, error)
    }
  },

  remove(key) {
    try {
      localStorage.removeItem(key)
    } catch (error) {
      console.error(`Failed to remove localStorage item: ${key}`, error)
    }
  }
}

export const useSellerStore = defineStore('seller', {
  state: () => ({
    sellerInfo: storage.get('sellerInfo'),
    shopInfo: storage.get('shopInfo'),
    productList: storage.get('sellerProductList') || [],
    productListCacheTime: storage.get('sellerProductListCacheTime') || null
  }),

  getters: {
    // 判断是否有商家信息
    hasSellerInfo: (state) => !!state.sellerInfo,

    // 判断是否有店铺信息
    hasShopInfo: (state) => !!state.shopInfo,

    // 获取店铺名称
    shopName: (state) => state.shopInfo?.name || '未设置店铺名称',

    // 获取商家ID
    sellerId: (state) => state.sellerInfo?.id || null
  },

  actions: {
    // 设置商家信息
    setSellerInfo(data) {
      this.sellerInfo = data
      storage.set('sellerInfo', data)
    },

    // 设置店铺信息
    setShopInfo(data) {
      this.shopInfo = data
      storage.set('shopInfo', data)
    },

    // 更新店铺信息
    updateShopInfo(data) {
      this.shopInfo = { ...this.shopInfo, ...data }
      storage.set('shopInfo', this.shopInfo)
    },

    // 缓存商品列表
    cacheProductList(products) {
      this.productList = products
      this.productListCacheTime = Date.now()
      storage.set('sellerProductList', products)
      storage.set('sellerProductListCacheTime', this.productListCacheTime)
    },

    // 清除商品列表缓存
    clearProductListCache() {
      this.productList = []
      this.productListCacheTime = null
      storage.remove('sellerProductList')
      storage.remove('sellerProductListCacheTime')
    },

    // 检查缓存是否过期（5分钟）
    isProductListCacheValid() {
      if (!this.productListCacheTime) return false
      return Date.now() - this.productListCacheTime < 5 * 60 * 1000
    },

    // 清除所有商家数据
    clearAll() {
      this.sellerInfo = null
      this.shopInfo = null
      this.clearProductListCache()
      storage.remove('sellerInfo')
      storage.remove('shopInfo')
    },

    // ========== API集成方法 ==========

    /**
     * 获取商家个人信息
     */
    async fetchProfile() {
      try {
        const data = await sellerApi.getProfile()
        this.setSellerInfo(data)
        return data
      } catch (error) {
        console.error('获取商家信息失败:', error)
        throw error
      }
    },
    // 设置加载状态
    setLoading(loading) {
      this.loading = loading
    },
    /**
     * 更新商家个人信息
     */
    async updateProfile(data) {
      try {
        const result = await sellerApi.updateProfile(data, {
          successMsg: '更新成功'
        })
        this.setSellerInfo({ ...this.sellerInfo, ...data })
        return result
      } catch (error) {
        console.error('更新商家信息失败:', error)
        throw error
      }
    },

    /**
     * 获取店铺信息
     */
    async fetchShopInfo() {
      try {
        const data = await sellerApi.getShopInfo()
        this.setShopInfo(data)
        return data
      } catch (error) {
        console.error('获取店铺信息失败:', error)
        throw error
      }
    },

    /**
     * 保存店铺信息
     */
    async saveShopInfo(data) {
      try {
        const result = await sellerApi.saveShopInfo(data, {
          successMsg: '保存成功'
        })
        this.setShopInfo(result)
        return result
      } catch (error) {
        console.error('保存店铺信息失败:', error)
        throw error
      }
    }
  }
})
