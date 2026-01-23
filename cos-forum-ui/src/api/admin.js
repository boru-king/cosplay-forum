import request from '@/utils/request'

export const adminApi = {
  // 获取统计数据
  getStatistics() {
    return request.get('/admin/statistics')
  },

  // 获取待审核作品列表
  getPendingPosts(params) {
    return request.get('/admin/posts/pending', { params })
  },

  // 审核作品
  auditPost(postId, data) {
    return request.post(`/admin/posts/${postId}/audit`, data)
  },

  // 删除违规作品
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
  }
}
