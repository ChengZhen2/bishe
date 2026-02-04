import request from '@/utils/request'

/**
 * 商家端API
 * API前缀：/api/seller/
 */
/*  
创建用户
*/
export function createProduct(params, callbacks = {}) {
  return request.post('/seller/product', params, callbacks)
}
/**
 * 获取商家信息
 */
export function getSellerInfo(callbacks = {}) {
  return request.get('/seller/profile/current', null, callbacks)
}

/**
 * 更新商家信息
 */
export function updateSellerInfo(params, callbacks = {}) {
  return request.put('/seller/profile', params, callbacks)
}

/**
 * 获取店铺信息
 */
export function getShopInfo(callbacks = {}) {
  return request.get('/seller/shop', null, callbacks)
}

/**
 * 创建/更新店铺信息
 */
export function saveShopInfo(params, callbacks = {}) {
  return request.post('/seller/shop', params, callbacks)
}

/**
 * 分页查询商家商品列表
 */
export function getSellerProductPage(params, callbacks = {}) {
  return request.get('/seller/product/page', params, callbacks)
}

/**
 * 创建商品
 */
export function createSellerProduct(params, callbacks = {}) {
  return request.post('/seller/product', params, callbacks)
}

/**
 * 更新商品
 */
export function updateSellerProduct(id, params, callbacks = {}) {
  return request.put(`/seller/product/${id}`, params, callbacks)
}

/**
 * 删除商品
 */
export function deleteSellerProduct(id, callbacks = {}) {
  return request.delete(`/seller/product/${id}`, callbacks)
}

/**
 * 批量上架商品
 */
export function batchOnShelfProduct(id, callbacks = {}) {
  return request.put(`/seller/product/${id}/on-shelf`, {}, callbacks)
}

/**
 * 下架商品
 */
export function batchOffShelfProduct(id, callbacks = {}) {
  return request.put(`/seller/product/${id}/off-shelf`, { id }, callbacks)
}


/**
 * 批量删除商品
 */
export function batchDeleteProduct(ids, callbacks = {}) {
  return request.delete('/seller/product/batch', { ids }, callbacks)
}

/**
 * 分页查询商家订单列表
 */
export function getSellerOrderPage(params, callbacks = {}) {
  return request.get('/seller/order/page', params, callbacks)
}

/**
 * 获取订单详情
 */
export function getSellerOrderDetail(orderId, callbacks = {}) {
  return request.get(`/seller/order/${orderId}`, null, callbacks)
}

/**
 * 发货
 */
// SellerApi.js - 改为 URL 参数
export function shipOrder(orderId, logisticsNo, callbacks = {}) {
  return request.put(`/seller/order/${orderId}/ship?logisticsNo=${encodeURIComponent(logisticsNo)}`, {}, callbacks)
}

/**
 * 获取销售统计数据
 */
export function getSalesStatistics(params, callbacks = {}) {
  return request.get('/seller/dashboard/statistics', params, callbacks)
}

/**
 * 获取销售趋势数据
 */
export function getSalesTrend(params, callbacks = {}) {
  return request.get('/seller/dashboard/trend', params, callbacks)
}
