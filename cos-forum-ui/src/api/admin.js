import request from '@/utils/request'

export const adminApi = {
  // 获取统计数据
  getStatistics(params) {
    return request.get('/admin/statistics', { params })
  },

  // 获取待审核作品列表
  getPendingPosts(params) {
    return request.get('/admin/posts/pending', { params })
  },

  // 获取已发布作品列表
  getPublishedPosts(params) {
    return request.get('/admin/posts/published', { params })
  },

  // 审核作品
  auditPost(postId, data) {
    return request.post(`/admin/posts/${postId}/audit`, data)
  },

  // 批量审核作品
  batchAuditPosts(data) {
    return request.post('/admin/posts/batch-audit', data)
  },

  // 下架违规作品
  takeDownPost(postId, reason) {
    return request.post(`/admin/posts/${postId}/take-down`, null, {
      params: { reason }
    })
  },

  // 恢复下架的作品
  restorePost(postId) {
    return request.post(`/admin/posts/${postId}/restore`)
  },

  // 删除违规作品（物理删除）
  deleteViolationPost(postId) {
    return request.delete(`/admin/posts/${postId}`)
  },

  // 封禁用户
  banUser(userId, reason) {
    return request.post(`/admin/users/${userId}/ban`, null, {
      params: { reason }
    })
  },

  // 解封用户
  unbanUser(userId) {
    return request.post(`/admin/users/${userId}/unban`)
  },

  // 警告用户
  warnUser(userId, reason) {
    return request.post(`/admin/users/${userId}/warn`, null, {
      params: { reason }
    })
  },

  // 禁言用户
  muteUser(userId, reason, days) {
    return request.post(`/admin/users/${userId}/mute`, null, {
      params: { reason, days }
    })
  },

  // 解禁言用户
  unmuteUser(userId) {
    return request.post(`/admin/users/${userId}/unmute`)
  },

  // 获取待处理申诉列表
  getPendingAppeals(params) {
    return request.get('/admin/appeals/pending', { params })
  },

  // 获取所有申诉列表
  getAllAppeals(params) {
    return request.get('/admin/appeals', { params })
  },

  // 处理申诉
  handleAppeal(appealId, data) {
    return request.post(`/admin/appeals/${appealId}/handle`, data)
  },

  // 获取用户列表
  getUserList(params) {
    return request.get('/admin/users', { params })
  },

  // 获取操作日志列表
  getOpLogs(params) {
    return request.get('/admin/logs', { params })
  }
}
