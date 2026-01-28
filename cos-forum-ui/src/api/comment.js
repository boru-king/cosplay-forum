import request from '@/utils/request'

export const commentApi = {
  // 获取评论列表
  getComments(postId, params) {
    return request.get(`/comments/post/${postId}`, { params })
  },

  // 创建评论
  createComment(data) {
    return request.post('/comments', data)
  },

  // 删除评论
  deleteComment(commentId) {
    return request.delete(`/comments/${commentId}`)
  },

  // 点赞/取消点赞评论
  toggleLike(commentId) {
    return request.post(`/interactions/comments/${commentId}/like`)
  }
}
