import { defineStore } from 'pinia'
import { adminApi } from '@/api/admin'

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

export const useAdminStore = defineStore('admin', {
  state: () => ({
    // 系统配置缓存
    systemConfig: storage.get('adminSystemConfig'),
    configCacheTime: storage.get('adminConfigCacheTime') || null,

    // 分类树缓存
    categoryTree: storage.get('adminCategoryTree'),
    categoryTreeCacheTime: storage.get('adminCategoryTreeCacheTime') || null,

    // 统计数据缓存
    statistics: storage.get('adminStatistics'),
    statisticsCacheTime: storage.get('adminStatisticsCacheTime') || null
  }),

  getters: {
    // 判断是否有系统配置
    hasSystemConfig: (state) => !!state.systemConfig,

    // 判断分类树缓存是否有效（10分钟）
    isCategoryTreeCacheValid: (state) => {
      if (!state.categoryTreeCacheTime) return false
      return Date.now() - state.categoryTreeCacheTime < 10 * 60 * 1000
    },

    // 判断统计数据缓存是否有效（5分钟）
    isStatisticsCacheValid: (state) => {
      if (!state.statisticsCacheTime) return false
      return Date.now() - state.statisticsCacheTime < 5 * 60 * 1000
    }
  },

  actions: {
    // ========== 系统配置管理 ==========

    /**
     * 设置系统配置
     */
    setSystemConfig(data) {
      this.systemConfig = data
      this.configCacheTime = Date.now()
      storage.set('adminSystemConfig', data)
      storage.set('adminConfigCacheTime', this.configCacheTime)
    },

    /**
     * 更新系统配置
     */
    updateSystemConfig(data) {
      this.systemConfig = { ...this.systemConfig, ...data }
      this.configCacheTime = Date.now()
      storage.set('adminSystemConfig', this.systemConfig)
      storage.set('adminConfigCacheTime', this.configCacheTime)
    },

    /**
     * 获取系统配置
     */
    async fetchSystemConfig(forceRefresh = false) {
      // 如果缓存有效且不强制刷新，直接返回缓存
      if (!forceRefresh && this.hasSystemConfig && this.configCacheTime) {
        const cacheAge = Date.now() - this.configCacheTime
        if (cacheAge < 10 * 60 * 1000) { // 10分钟缓存
          return this.systemConfig
        }
      }

      try {
        const data = await adminApi.getSystemConfig()
        this.setSystemConfig(data)
        return data
      } catch (error) {
        console.error('获取系统配置失败:', error)
        throw error
      }
    },

    /**
     * 保存系统配置
     */
    async saveSystemConfig(data) {
      try {
        const result = await adminApi.updateSystemConfig(data, {
          successMsg: '保存成功'
        })
        this.updateSystemConfig(result)
        return result
      } catch (error) {
        console.error('保存系统配置失败:', error)
        throw error
      }
    },

    // ========== 分类管理 ==========

    /**
     * 设置分类树
     */
    setCategoryTree(data) {
      this.categoryTree = data
      this.categoryTreeCacheTime = Date.now()
      storage.set('adminCategoryTree', data)
      storage.set('adminCategoryTreeCacheTime', this.categoryTreeCacheTime)
    },

    /**
     * 获取分类树
     */
    async fetchCategoryTree(forceRefresh = false) {
      // 如果缓存有效且不强制刷新，直接返回缓存
      if (!forceRefresh && this.isCategoryTreeCacheValid) {
        return this.categoryTree
      }

      try {
        const data = await adminApi.getCategories()
        this.setCategoryTree(data)
        return data
      } catch (error) {
        console.error('获取分类树失败:', error)
        throw error
      }
    },

    /**
     * 创建分类
     */
    async createCategory(data) {
      try {
        const result = await adminApi.createCategory(data, {
          successMsg: '创建成功'
        })
        // 刷新分类树
        await this.fetchCategoryTree(true)
        return result
      } catch (error) {
        console.error('创建分类失败:', error)
        throw error
      }
    },

    /**
     * 更新分类
     */
    async updateCategory(id, data) {
      try {
        const result = await adminApi.updateCategory(id, data, {
          successMsg: '更新成功'
        })
        // 刷新分类树
        await this.fetchCategoryTree(true)
        return result
      } catch (error) {
        console.error('更新分类失败:', error)
        throw error
      }
    },

    /**
     * 删除分类
     */
    async deleteCategory(id) {
      try {
        await adminApi.deleteCategory(id, {
          successMsg: '删除成功'
        })
        // 刷新分类树
        await this.fetchCategoryTree(true)
      } catch (error) {
        console.error('删除分类失败:', error)
        throw error
      }
    },

    // ========== 统计数据管理 ==========

    /**
     * 设置统计数据
     */
    setStatistics(data) {
      this.statistics = data
      this.statisticsCacheTime = Date.now()
      storage.set('adminStatistics', data)
      storage.set('adminStatisticsCacheTime', this.statisticsCacheTime)
    },

    /**
     * 获取平台统计数据
     */
    async fetchStatistics(params = {}, forceRefresh = false) {
      // 如果缓存有效且不强制刷新，直接返回缓存
      if (!forceRefresh && this.isStatisticsCacheValid) {
        return this.statistics
      }

      try {
        const data = await adminApi.getPlatformStatistics(params)
        this.setStatistics(data)
        return data
      } catch (error) {
        console.error('获取统计数据失败:', error)
        throw error
      }
    },

    /**
     * 清除统计数据缓存
     */
    clearStatisticsCache() {
      this.statistics = null
      this.statisticsCacheTime = null
      storage.remove('adminStatistics')
      storage.remove('adminStatisticsCacheTime')
    },

    // ========== 缓存管理 ==========

    /**
     * 清除所有缓存
     */
    clearAllCache() {
      this.systemConfig = null
      this.configCacheTime = null
      this.categoryTree = null
      this.categoryTreeCacheTime = null
      this.statistics = null
      this.statisticsCacheTime = null

      storage.remove('adminSystemConfig')
      storage.remove('adminConfigCacheTime')
      storage.remove('adminCategoryTree')
      storage.remove('adminCategoryTreeCacheTime')
      storage.remove('adminStatistics')
      storage.remove('adminStatisticsCacheTime')
    }
  }
})
