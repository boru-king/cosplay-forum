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
  }
}
