<template>
  <div class="folder-detail-page">
    <Header />
    <div class="folder-hero">
      <div class="hero-content container">
        <div class="back-link" @click="router.back()">
          <el-icon><ArrowLeft /></el-icon> 返回我的收藏
        </div>
        
        <div class="folder-info-card">
          <div class="folder-icon">
            <el-icon><Folder /></el-icon>
          </div>
          <div class="folder-text">
            <div class="folder-title-row">
              <h1 class="folder-title">{{ folderInfo.name }}</h1>
              <el-tag v-if="folderInfo.isDefault" type="primary" effect="dark" round class="default-tag">默认收藏夹</el-tag>
            </div>
            <p class="folder-desc">{{ folderInfo.description || '暂无描述' }}</p>
            <div class="folder-meta">
              <span class="meta-item">
                <el-icon><Document /></el-icon> {{ folderInfo.itemCount || 0 }} 个作品
              </span>
              <span class="meta-item">
                <el-icon><Time /></el-icon> 创建于 {{ formatDate(folderInfo.createdAt) }}
              </span>
            </div>
          </div>
          
          <div class="folder-actions">
            <el-button
              v-if="isOwner && !folderInfo.isDefault"
              type="danger"
              plain
              round
              @click="handleDeleteFolder"
            >
              <el-icon><Delete /></el-icon> 删除收藏夹
            </el-button>
            <el-button
              v-if="isOwner && folderInfo.isDefault"
              type="info"
              plain
              round
              disabled
            >
              <el-icon><Lock /></el-icon> 默认收藏夹不可删除
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <div class="content-container container">
      <div class="content-wrapper">
        <div class="list-header">
          <h3>收藏内容</h3>
          <div class="view-options">
             <!-- Placeholder for sort or view options if needed -->
          </div>
        </div>
        
        <PostList 
          v-if="folderId"
          :folder-id="folderId" 
          :folder-mode="true"
          layout="feed"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onActivated, onUnmounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import Header from '@/components/Header.vue'
import PostList from '@/components/PostList.vue'
import { favoriteApi } from '@/api/favorite'
import { ArrowLeft, Delete, Folder, Document, Timer as Time, Lock } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const folderId = ref(null)
const folderInfo = ref({
  name: '',
  description: '',
  isDefault: false,
  itemCount: 0,
  createdAt: null,
  userId: null // Add userId to folder info
})

// Check if the current user is the owner of the folder
const isOwner = computed(() => {
  return userStore.userInfo && folderInfo.value.userId && userStore.userInfo.id === folderInfo.value.userId
})

const formatDate = (dateString) => {
  if (!dateString) return '未知'
  return new Date(dateString).toLocaleDateString('zh-CN')
}

const loadFolderInfo = async () => {
  try {
    // Attempt to get folders from the current user first (if viewing own folder)
    let folders = []
    try {
      folders = await favoriteApi.getFolders()
    } catch (e) {
      // If unauthorized or fails, we might be viewing another user's folder
      // In a real app, we should have a specific API to get folder details by ID
      // For now, we rely on the list API which might only return own folders
    }
    
    let folder = folders.find(f => f.id === Number(folderId.value))
    
    // If not found in own folders, try to fetch from the user who owns this folder
    // But we don't know the userId here easily without a specific API
    // Let's assume the backend 'getFolders' only returns own folders
    
    // If we are viewing another user's folder, we need a way to get its info.
    // Since the current API structure seems to list folders by user, 
    // we might need to rely on the previous page passing info or a new API.
    // However, looking at the previous turn, we enabled listing ANY user's folders.
    // So if we are the owner, getFolders() works.
    
    if (!folder) {
       // 如果不是自己的收藏夹，需要通过 public API 获取详情
       try {
         folder = await favoriteApi.getFolderById(folderId.value)
       } catch (e) {
         console.error('获取公开收藏夹详情失败:', e)
       }
    }
    
    if (folder) {
      folderInfo.value = folder
    } else {
      // 如果都找不到，可能是加载失败或不存在
      console.warn('未找到收藏夹信息')
    }
  } catch (error) {
    console.error('加载收藏夹信息失败:', error)
  }
}

const handleDeleteFolder = async () => {
  try {
    await ElMessageBox.confirm(
      `确定要删除收藏夹"${folderInfo.value.name}"吗？删除后该收藏夹中的所有作品将被移除，此操作不可恢复！`,
      '删除确认',
      {
        confirmButtonText: '删除',
        cancelButtonText: '取消',
        type: 'warning',
        confirmButtonClass: 'el-button--danger'
      }
    )
    
    try {
      await favoriteApi.deleteFolder(folderId.value)
      window.dispatchEvent(new CustomEvent('favorite-changed'))
      ElMessage.success('删除成功')
      router.back() // Go back to previous page instead of hardcoded path
    } catch (error) {
      console.error('删除收藏夹失败:', error)
      ElMessage.error(error.message || '删除失败，请重试')
    }
  } catch {
    // Cancelled
  }
}

const handleFavoriteChange = () => {
  if (folderId.value && userStore.token) {
    loadFolderInfo()
  }
}

onMounted(() => {
  folderId.value = route.params.folderId
  if (folderId.value && userStore.token) {
    loadFolderInfo()
  }
  window.addEventListener('favorite-changed', handleFavoriteChange)
})

onActivated(() => {
  if (folderId.value && userStore.token) {
    loadFolderInfo()
  }
})

onUnmounted(() => {
  window.removeEventListener('favorite-changed', handleFavoriteChange)
})
</script>

<style scoped>
.folder-detail-page {
  min-height: 100vh;
  background: #f5f7fa;
}

.folder-hero {
  background: white;
  padding: 40px 0;
  box-shadow: 0 1px 3px rgba(0,0,0,0.05);
  margin-bottom: 30px;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.back-link {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: #606266;
  cursor: pointer;
  margin-bottom: 24px;
  font-size: 14px;
  transition: color 0.2s;
}

.back-link:hover {
  color: var(--el-color-primary);
}

.folder-info-card {
  display: flex;
  gap: 30px;
  align-items: flex-start;
}

.folder-icon {
  width: 100px;
  height: 100px;
  background: linear-gradient(135deg, #e6f7ff 0%, #bae7ff 100%);
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 48px;
  color: #409eff;
  flex-shrink: 0;
  box-shadow: 0 8px 16px rgba(64, 158, 255, 0.15);
}

.folder-text {
  flex: 1;
  padding-top: 4px;
}

.folder-title-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.folder-title {
  margin: 0;
  font-size: 28px;
  color: #303133;
  font-weight: 600;
}

.folder-desc {
  font-size: 15px;
  color: #606266;
  line-height: 1.6;
  margin: 0 0 16px 0;
  max-width: 800px;
}

.folder-meta {
  display: flex;
  gap: 24px;
  color: #909399;
  font-size: 14px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
}

.folder-actions {
  display: flex;
  flex-direction: column;
  justify-content: center;
  height: 100px;
}

.content-container {
  padding-bottom: 40px;
}

.content-wrapper {
  background: white;
  border-radius: 12px;
  padding: 30px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.05);
}

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.list-header h3 {
  margin: 0;
  font-size: 18px;
  color: #303133;
  font-weight: 600;
  padding-left: 12px;
  border-left: 4px solid var(--el-color-primary);
}

@media (max-width: 768px) {
  .folder-info-card {
    flex-direction: column;
    gap: 20px;
  }
  
  .folder-icon {
    width: 80px;
    height: 80px;
    font-size: 36px;
  }
  
  .folder-actions {
    width: 100%;
    height: auto;
    flex-direction: row;
    justify-content: flex-start;
  }
  
  .content-wrapper {
    padding: 20px;
  }
}
</style>
