import request from '@/utils/request'

export const followApi = {
  // 关注用户
  follow(targetUserId) {
    return request.post(`/follows/${targetUserId}`)
  },

  // 取消关注
  unfollow(targetUserId) {
    return request.delete(`/follows/${targetUserId}`)
  },

  // 检查是否已关注
  isFollowing(targetUserId) {
    return request.get(`/follows/is-following/${targetUserId}`)
  },

  // 获取粉丝列表
  getFollowers(userId) {
    return request.get(`/follows/followers/${userId}`)
  },

  // 获取关注列表
  getFollowing(userId) {
    return request.get(`/follows/following/${userId}`)
  },

  // 获取关注统计
  getFollowStats(userId) {
    return request.get(`/follows/stats/${userId}`)
  }
}
