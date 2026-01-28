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

  // 重新提交审核
  resubmitForAudit(postId) {
    return request.post(`/posts/${postId}/resubmit`)
  },

  // 获取用户的草稿
  getDraft() {
    return request.get('/posts/draft')
  },

  // 保存或更新草稿
  saveOrUpdateDraft(data) {
    return request.post('/posts/draft', data)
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

  // 取消收藏（folderId可选，不传则删除所有收藏）
  removeFavorite(postId, folderId = null) {
    const params = folderId ? { folderId } : {}
    return request.delete(`/interactions/posts/${postId}/favorite`, {
      params
    })
  },

  // 获取用户收藏的作品
  getFavorites(page = 1, pageSize = 20) {
    return request.get('/posts/favorites', {
      params: { page, pageSize }
    })
  },

  // 获取收藏夹中的作品
  getFavoritesByFolder(folderId, page = 1, pageSize = 20) {
    return request.get(`/posts/favorites/folder/${folderId}`, {
      params: { page, pageSize }
    })
  },

  // 置顶作品（版主/管理员）
  pinPost(postId) {
    return request.post(`/posts/${postId}/pin`)
  },

  // 取消置顶作品（版主/管理员）
  unpinPost(postId) {
    return request.post(`/posts/${postId}/unpin`)
  },

  // 标记作品为精华（版主/管理员）
  featurePost(postId) {
    return request.post(`/posts/${postId}/feature`)
  },

  // 取消精华标记（版主/管理员）
  unfeaturePost(postId) {
    return request.post(`/posts/${postId}/unfeature`)
  },

  // 获取置顶作品列表
  getPinnedPosts(section = null, page = 1, pageSize = 10) {
    const params = { page, pageSize }
    if (section) {
      params.section = section
    }
    return request.get('/posts/pinned', { params })
  },

  // 获取精华作品列表
  getFeaturedPosts(section = null, page = 1, pageSize = 10) {
    const params = { page, pageSize }
    if (section) {
      params.section = section
    }
    return request.get('/posts/featured', { params })
  }
}
