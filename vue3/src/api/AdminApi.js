import request from '@/utils/request'

/**
 * 管理端API
 * API前缀：/api/admin/
 */

/**
 * 用户管理
 */

/**
 * 创建用户
 */
export function createAdminUser(params, callbacks = {}) {
  return request.post('/admin/user', params, callbacks)
}

/**
 * 分页查询用户列表
 */
export function getAdminUserPage(params, callbacks = {}) {
  return request.get('/admin/user/page', params, callbacks)
}

/**
 * 获取用户详情
 */
export function getAdminUserDetail(userId, callbacks = {}) {
  return request.get(`/admin/user/${userId}`, null, callbacks)
}

/**
 * 更新用户信息
 */
export function updateAdminUser(userId, params, callbacks = {}) {
  return request.put(`/admin/user/${userId}`, params, callbacks)
}

/**
 * 更新用户状态
 */
export function updateUserStatus(userId, status, callbacks = {}) {
  return request.put(`/admin/user/${userId}/status`, { status }, callbacks)
}

/**
 * 更新用户角色
 */
export function updateUserRole(userId, role, callbacks = {}) {
  return request.put(`/admin/user/${userId}/role`, { role }, callbacks)
}

/**
 * 批量更新用户状态
 */
export function batchUpdateUserStatus(userIds, status, callbacks = {}) {
  return request.put('/admin/user/batch/status', { userIds, status }, callbacks)
}

/**
 * 删除用户
 */
export function deleteAdminUser(userId, callbacks = {}) {
  return request.delete(`/admin/user/${userId}`, callbacks)
}

/**
 * 商品审核
 */

/**
 * 分页查询待审核商品列表
 */
export function getReviewProductPage(params, callbacks = {}) {
  return request.get('/admin/product/review/page', params, callbacks)
}

/**
 * 获取审核商品详情
 */
export function getReviewProductDetail(productId, callbacks = {}) {
  return request.get(`/shop/product/${productId}`, null, callbacks)
}

/**
 * 获取AI审核建议
 */
export function getAIReviewSuggestion(productId, callbacks = {}) {
  return request.get(`/admin/product/review/${productId}/ai-suggestion`, null, callbacks)
}

/**
 * 审核通过
 */
export function approveProduct(productId, params, callbacks = {}) {
  return request.put(`/admin/product/review/${productId}/approve`, params, callbacks)
}

/**
 * 审核驳回
 */
export function rejectProduct(productId, params, callbacks = {}) {
  return request.put(`/admin/product/review/${productId}/reject`, params, callbacks)
}

/**
 * 获取审核历史记录
 */
export function getReviewHistory(productId, callbacks = {}) {
  return request.get(`/admin/product/review/${productId}/history`, null, callbacks)
}

/**
 * 数据监控
 */

/**
 * 获取统计数据
 */
export function getAdminStatistics(params, callbacks = {}) {
  return request.get('/admin/statistics', params, callbacks)
}

/**
 * 获取销售数据
 */
export function getSalesData(params, callbacks = {}) {
  return request.get('/admin/statistics/sales', params, callbacks)
}

/**
 * 获取用户增长数据
 */
export function getUserGrowthData(params, callbacks = {}) {
  return request.get('/admin/statistics/user-growth', params, callbacks)
}

/**
 * 导出数据
 */
export function exportData(params, callbacks = {}) {
  return request.get('/admin/statistics/export', params, {
    ...callbacks,
    responseType: 'blob'
  })
}

/**
 * 系统设置
 */

/**
 * 获取分类树
 */
export function getCategoryTree(callbacks = {}) {
  return request.get('/admin/system/category/tree', null, callbacks)
}

/**
 * 创建分类
 */
export function createCategory(params, callbacks = {}) {
  return request.post('/admin/system/category', params, callbacks)
}

/**
 * 更新分类
 */
export function updateCategory(id, params, callbacks = {}) {
  return request.put(`/admin/system/category/${id}`, params, callbacks)
}

/**
 * 删除分类
 */
export function deleteCategory(id, callbacks = {}) {
  return request.delete(`/admin/system/category/${id}`, callbacks)
}

/**
 * 获取地区列表
 */
export function getRegionList(params, callbacks = {}) {
  return request.get('/admin/system/region/list', params, callbacks)
}

/**
 * 创建地区
 */
export function createRegion(params, callbacks = {}) {
  return request.post('/admin/system/region', params, callbacks)
}

/**
 * 更新地区
 */
export function updateRegion(id, params, callbacks = {}) {
  return request.put(`/admin/system/region/${id}`, params, callbacks)
}

/**
 * 删除地区
 */
export function deleteRegion(id, callbacks = {}) {
  return request.delete(`/admin/system/region/${id}`, callbacks)
}

/**
 * 获取系统参数配置
 */
export function getSystemConfig(callbacks = {}) {
  return request.get('/admin/system/config', null, callbacks)
}

/**
 * 更新系统参数配置
 */
export function updateSystemConfig(params, callbacks = {}) {
  return request.put('/admin/system/config', params, callbacks)
}

/**
 * 获取操作日志
 */
export function getOperationLogs(params, callbacks = {}) {
  return request.get('/admin/system/operation-logs', params, callbacks)
}
