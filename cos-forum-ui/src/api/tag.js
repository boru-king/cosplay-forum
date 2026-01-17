import request from '@/utils/request'

export const tagApi = {
  // 获取热门标签
  getHotTags(type, limit = 10) {
    return request.get('/tags/hot', {
      params: { type, limit }
    })
  },

  // 搜索标签
  searchTags(keyword, type) {
    return request.get('/tags/search', {
      params: { keyword, type }
    })
  }
}
