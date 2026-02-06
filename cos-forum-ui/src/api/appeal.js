import request from '@/utils/request'

export const appealApi = {
  // 创建申诉
  createAppeal(data) {
    return request.post('/appeals', data)
  },

  // 获取我的申诉列表
  getMyAppeals(params) {
    return request.get('/appeals/my', { params })
  },

  // 获取申诉详情
  getAppealDetail(appealId) {
    return request.get(`/appeals/${appealId}`)
  },

  // 获取可申诉的作品列表
  getAppealablePosts(params) {
    return request.get('/appeals/appealable-posts', { params })
  },

  // 获取可申诉的评论列表
  getAppealableComments(params) {
    return request.get('/appeals/appealable-comments', { params })
  },

  // 获取我的处罚记录列表
  getMyPunishes(params) {
    return request.get('/appeals/my-punishes', { params })
  },

  // 创建账号申诉（无需登录）
  createAccountAppeal(data) {
    return request.post('/appeals/account', data)
  }
}
