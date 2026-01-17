import request from '@/utils/request'

export const postApi = {
  // 获取作品列表
  getPosts(params) {
    return request.get('/posts', { params })
  },

  // 获取作品详情
  getPostById(id) {
    return request.get(`/posts/${id}`)
  },

  // 创建作品
  createPost(data) {
    return request.post('/posts', data)
  },

  // 更新作品
  updatePost(id, data) {
    return request.put(`/posts/${id}`, data)
  },

  // 删除作品
  deletePost(id) {
    return request.delete(`/posts/${id}`)
  },

  // 点赞/取消点赞
  toggleLike(postId) {
    return request.post(`/interactions/posts/${postId}/like`)
  },

  // 收藏
  addFavorite(postId, folderId) {
    return request.post(`/interactions/posts/${postId}/favorite`, null, {
      params: { folderId }
    })
  },

  // 取消收藏
  removeFavorite(postId, folderId) {
    return request.delete(`/interactions/posts/${postId}/favorite`, {
      params: { folderId }
    })
  }
}
