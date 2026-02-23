import request from '@/utils/request'

export const tagApi = {
  // 获取热门标签
  getHotTags(type, limit = 10, days = null, section = null) {
    return request.get('/tags/hot', {
      params: { type, limit, days, section }
    })
  },

  // 搜索标签
  searchTags(keyword, type) {
    return request.get('/tags/search', {
      params: { keyword, type }
    })
  },

  // 标签联想
  suggestTags(keyword, type, limit = 10) {
    return request.get('/tags/suggest', {
      params: { keyword, type, limit }
    })
  }
}
