import request from '@/utils/request'

/**
 * 管理端API
 * API前缀：/api/admin/
 */

export const adminApi = {
  // ========== 用户管理 ==========

  /**
   * 分页查询用户列表
   * @param {object} params - 查询参数 { current, size, username, email, userType, status }
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  getUsers: (params, config = {}) => {
    return request.get('/admin/users', params, config)
  },

  /**
   * 获取用户详情
   * @param {string|number} id - 用户ID
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  getUser: (id, config = {}) => {
    return request.get(`/admin/users/${id}`, null, config)
  },

  /**
   * 更新用户信息
   * @param {string|number} id - 用户ID
   * @param {object} data - 更新数据 { name, email, phone, sex }
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  updateUser: (id, data, config = {}) => {
    return request.put(`/admin/users/${id}`, data, config)
  },

  /**
   * 更新用户状态
   * @param {string|number} id - 用户ID
   * @param {object} data - 状态数据 { status: 'ACTIVE' | 'INACTIVE' | 'BANNED' }
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  updateUserStatus: (id, data, config = {}) => {
    return request.put(`/admin/users/${id}/status`, data, config)
  },

  /**
   * 更新用户角色
   * @param {string|number} id - 用户ID
   * @param {object} data - 角色数据 { role: 'USER' | 'SELLER' | 'ADMIN' }
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  updateUserRole: (id, data, config = {}) => {
    return request.put(`/admin/users/${id}/role`, data, config)
  },

  /**
   * 批量更新用户状态
   * @param {object} data - 批量操作数据 { userIds: array, status: string }
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  batchUpdateUserStatus: (data, config = {}) => {
    return request.put('/admin/users/batch/status', data, config)
  },

  // ========== 商品审核 ==========

  /**
   * 分页查询待审核商品列表
   * @param {object} params - 查询参数 { current, size, status, keyword }
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  getPendingReviews: (params, config = {}) => {
    return request.get('/admin/reviews/pending', params, config)
  },

  /**
   * 获取审核商品详情
   * @param {string|number} id - 商品ID
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  getReviewDetail: (id, config = {}) => {
    return request.get(`/admin/reviews/${id}`, null, config)
  },

  /**
   * 获取AI审核建议
   * @param {string|number} id - 商品ID
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  getAIReviewSuggestion: (id, config = {}) => {
    return request.get(`/admin/reviews/${id}/ai-suggestion`, null, config)
  },

  /**
   * 审核商品（通过/驳回）
   * @param {string|number} id - 商品ID
   * @param {object} data - 审核数据 { action: 'approve' | 'reject', comment?: string }
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  reviewProduct: (id, data, config = {}) => {
    return request.post(`/admin/reviews/${id}/process`, data, config)
  },

  /**
   * 获取审核历史记录
   * @param {string|number} id - 商品ID
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  getReviewHistory: (id, config = {}) => {
    return request.get(`/admin/reviews/${id}/history`, null, config)
  },

  // ========== 数据统计 ==========

  /**
   * 获取平台统计数据
   * @param {object} params - 查询参数 { startDate, endDate }
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  getPlatformStatistics: (params, config = {}) => {
    return request.get('/admin/statistics', params, config)
  },

  /**
   * 获取销售数据
   * @param {object} params - 查询参数 { startDate, endDate }
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  getSalesData: (params, config = {}) => {
    return request.get('/admin/statistics/sales', params, config)
  },

  /**
   * 获取用户增长数据
   * @param {object} params - 查询参数 { startDate, endDate }
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  getUserGrowthData: (params, config = {}) => {
    return request.get('/admin/statistics/user-growth', params, config)
  },

  /**
   * 导出统计数据
   * @param {object} params - 查询参数 { startDate, endDate, type }
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  exportStatistics: (params, config = {}) => {
    return request.get('/admin/statistics/export', params, {
      ...config,
      responseType: 'blob'
    })
  },

  // ========== 系统设置 ==========

  /**
   * 获取分类树
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  getCategories: (config = {}) => {
    return request.get('/admin/categories', null, config)
  },

  /**
   * 创建分类
   * @param {object} data - 分类数据 { name, parentId, sort, status }
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  createCategory: (data, config = {}) => {
    return request.post('/admin/categories', data, config)
  },

  /**
   * 更新分类
   * @param {string|number} id - 分类ID
   * @param {object} data - 更新数据
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  updateCategory: (id, data, config = {}) => {
    return request.put(`/admin/categories/${id}`, data, config)
  },

  /**
   * 删除分类
   * @param {string|number} id - 分类ID
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  deleteCategory: (id, config = {}) => {
    return request.delete(`/admin/categories/${id}`, config)
  },

  /**
   * 获取地区列表
   * @param {object} params - 查询参数 { current, size, name, parentId }
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  getRegions: (params, config = {}) => {
    return request.get('/admin/regions', params, config)
  },

  /**
   * 创建地区
   * @param {object} data - 地区数据 { name, code, parentId, sort }
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  createRegion: (data, config = {}) => {
    return request.post('/admin/regions', data, config)
  },

  /**
   * 更新地区
   * @param {string|number} id - 地区ID
   * @param {object} data - 更新数据
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  updateRegion: (id, data, config = {}) => {
    return request.put(`/admin/regions/${id}`, data, config)
  },

  /**
   * 删除地区
   * @param {string|number} id - 地区ID
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  deleteRegion: (id, config = {}) => {
    return request.delete(`/admin/regions/${id}`, config)
  },

  /**
   * 获取系统配置
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  getSystemConfig: (config = {}) => {
    return request.get('/admin/system/config', null, config)
  },

  /**
   * 更新系统配置
   * @param {object} data - 配置数据 { systemName, systemLogo, servicePhone, serviceEmail, systemNotice }
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  updateSystemConfig: (data, config = {}) => {
    return request.put('/admin/system/config', data, config)
  },

  /**
   * 获取操作日志
   * @param {object} params - 查询参数 { current, size, operatorName, operationType, startDate, endDate }
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  getOperationLogs: (params, config = {}) => {
    return request.get('/admin/system/operation-logs', params, config)
  }
}

// 为了兼容性，也导出函数形式
export const {
  getUsers,
  getUser,
  updateUser,
  updateUserStatus,
  updateUserRole,
  batchUpdateUserStatus,
  getPendingReviews,
  getReviewDetail,
  getAIReviewSuggestion,
  reviewProduct,
  getReviewHistory,
  getPlatformStatistics,
  getSalesData,
  getUserGrowthData,
  exportStatistics,
  getCategories,
  createCategory,
  updateCategory,
  deleteCategory,
  getRegions,
  createRegion,
  updateRegion,
  deleteRegion,
  getSystemConfig,
  updateSystemConfig,
  getOperationLogs
} = adminApi
