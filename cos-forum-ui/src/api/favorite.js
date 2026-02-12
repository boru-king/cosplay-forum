import request from '@/utils/request'

export const favoriteApi = {
  // 获取收藏夹列表
  getFolders() {
    return request.get('/favorites/folders')
  },

  // 获取默认收藏夹
  getDefaultFolder() {
    return request.get('/favorites/folders/default')
  },

  // 创建收藏夹
  createFolder(data) {
    return request.post('/favorites/folders', data)
  },

  // 删除收藏夹
  deleteFolder(folderId) {
    return request.delete(`/favorites/folders/${folderId}`)
  },

  // 获取用户收藏夹（公开）
  getUserFolders(userId) {
    return request.get(`/favorites/folders/user/${userId}`)
  },

  // 获取收藏夹详情（公开）
  getFolderById(folderId) {
    return request.get(`/favorites/folders/${folderId}`)
  }
}
