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
  }
}
