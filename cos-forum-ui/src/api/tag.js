import request from '@/utils/request'

export const tagApi = {
  // 获取热门标签
  getHotTags(limit = 10, days = null, section = null) {
    return request.get('/tags/hot', {
      params: { limit, days, section }
    })
  },

  // 搜索标签
  searchTags(keyword) {
    return request.get('/tags/search', {
      params: { keyword }
    })
  },

  // 标签联想
  suggestTags(keyword, limit = 10) {
    return request.get('/tags/suggest', {
      params: { keyword, limit }
    })
  }
}
