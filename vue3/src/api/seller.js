import request from '@/utils/request'

/**
 * 商家端API
 * API前缀：/api/seller/
 */

export const sellerApi = {
  // ========== 店铺信息 ==========

  /**
   * 获取商家个人信息
   * @returns {Promise}
   */
  getProfile: (config = {}) => {
    return request.get('/seller/profile', null, config)
  },

  /**
   * 更新商家个人信息
   * @param {object} data - 更新数据 { name, email, phone, sex, avatar }
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  updateProfile: (data, config = {}) => {
    return request.put('/seller/profile', data, config)
  },

  /**
   * 获取店铺信息
   * @returns {Promise}
   */
  getShopInfo: (config = {}) => {
    return request.get('/seller/shop', null, config)
  },

  /**
   * 创建/更新店铺信息
   * @param {object} data - 店铺信息 { name, description, logo, phone, address, status }
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  saveShopInfo: (data, config = {}) => {
    return request.post('/seller/shop', data, config)
  },

  // ========== 商品管理 ==========

  /**
   * 分页查询商品列表
   * @param {object} params - 查询参数 { current, size, title, status, categoryId }
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  getProducts: (params, config = {}) => {
    return request.get('/seller/products', params, config)
  },

  /**
   * 获取商品详情
   * @param {string|number} id - 商品ID
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  getProduct: (id, config = {}) => {
    return request.get(`/seller/products/${id}`, null, config)
  },

  /**
   * 创建商品
   * @param {object} data - 商品数据 { title, subtitle, categoryId, price, stock, coverFileId, detail, status }
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  createProduct: (data, config = {}) => {
    return request.post('/seller/products', data, config)
  },

  /**
   * 更新商品
   * @param {string|number} id - 商品ID
   * @param {object} data - 更新数据
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  updateProduct: (id, data, config = {}) => {
    return request.put(`/seller/products/${id}`, data, config)
  },

  /**
   * 删除商品
   * @param {string|number} id - 商品ID
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  deleteProduct: (id, config = {}) => {
    return request.delete(`/seller/products/${id}`, config)
  },

  /**
   * 批量上架商品
   * @param {array} ids - 商品ID数组
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  batchOnShelf: (ids, config = {}) => {
    return request.put('/seller/products/batch/on-shelf', { ids }, config)
  },

  /**
   * 批量下架商品
   * @param {array} ids - 商品ID数组
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  batchOffShelf: (ids, config = {}) => {
    return request.put('/seller/products/batch/off-shelf', { ids }, config)
  },

  /**
   * 批量删除商品
   * @param {array} ids - 商品ID数组
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  batchDeleteProducts: (ids, config = {}) => {
    return request.delete('/seller/products/batch', { ids }, config)
  },

  // ========== 订单管理 ==========

  /**
   * 分页查询订单列表
   * @param {object} params - 查询参数 { current, size, status, orderNo, startDate, endDate }
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  getOrders: (params, config = {}) => {
    return request.get('/seller/orders', params, config)
  },

  /**
   * 获取订单详情
   * @param {string|number} id - 订单ID
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  getOrder: (id, config = {}) => {
    return request.get(`/seller/orders/${id}`, null, config)
  },

  /**
   * 订单发货
   * @param {string|number} id - 订单ID
   * @param {object} data - 发货数据 { logisticsNo }
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  shipOrder: (id, data, config = {}) => {
    return request.post(`/seller/orders/${id}/ship`, data, config)
  },

  // ========== 数据统计 ==========

  /**
   * 获取销售统计数据
   * @param {object} params - 查询参数 { startDate, endDate, type }
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  getStatistics: (params, config = {}) => {
    return request.get('/seller/statistics', params, config)
  },

  /**
   * 获取销售趋势数据
   * @param {object} params - 查询参数 { days, startDate, endDate }
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  getSalesTrend: (params, config = {}) => {
    return request.get('/seller/statistics/trend', params, config)
  },

  /**
   * 获取商品销售排行
   * @param {object} params - 查询参数 { limit, startDate, endDate }
   * @param {object} config - 请求配置
   * @returns {Promise}
   */
  getProductRank: (params, config = {}) => {
    return request.get('/seller/statistics/product-rank', params, config)
  }
}

// 为了兼容性，也导出函数形式
export const {
  getProfile,
  updateProfile,
  getShopInfo,
  saveShopInfo,
  getProducts,
  getProduct,
  createProduct,
  updateProduct,
  deleteProduct,
  batchOnShelf,
  batchOffShelf,
  batchDeleteProducts,
  getOrders,
  getOrder,
  shipOrder,
  getStatistics,
  getSalesTrend,
  getProductRank
} = sellerApi
