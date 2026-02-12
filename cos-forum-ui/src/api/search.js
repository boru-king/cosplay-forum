import request from '@/utils/request'

export const searchApi = {
  // 获取搜索历史
  getHistory(limit = 10) {
    return request({
      url: '/search/history',
      method: 'get',
      params: { limit }
    })
  },

  // 获取热门搜索
  getHotKeywords(limit = 10) {
    return request({
      url: '/search/hot',
      method: 'get',
      params: { limit }
    })
  },

  // 清空搜索历史
  clearHistory() {
    return request({
      url: '/search/history',
      method: 'delete'
    })
  }
}
