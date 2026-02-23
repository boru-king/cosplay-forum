import request from '@/utils/request'

export const notifyApi = {
  // 获取我的通知列表
  getMyNotifies(params) {
    // 将unreadOnly转换为字符串（后端需要）
    const queryParams = { ...params }
    if (queryParams.unreadOnly !== undefined) {
      queryParams.unreadOnly = queryParams.unreadOnly ? 'true' : 'false'
    }
    return request.get('/notifies/my', { params: queryParams })
  },

  // 获取未读通知数量
  getUnreadCount() {
    return request.get('/notifies/unread-count')
  },

  // 标记通知为已读
  markAsRead(notifyId) {
    return request.put(`/notifies/${notifyId}/read`)
  },

  // 标记所有通知为已读
  markAllAsRead() {
    return request.put('/notifies/read-all')
  },

  // 清空所有通知
  clearAll() {
    return request.delete('/notifies/clear')
  }
}
