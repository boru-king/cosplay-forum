<template>
  <div class="favorites-page">
    <Header />
    <div class="container">
      <el-card>
        <template #header>
          <div class="page-header">
            <h2>我的收藏</h2>
          </div>
        </template>
        <div v-if="loadingFolders" class="loading-container">
          <el-skeleton :rows="3" animated />
        </div>
        <div v-else-if="favoriteFolders.length === 0" class="empty-container">
          <el-empty description="还没有收藏任何作品" />
        </div>
        <div v-else class="favorites-by-folder">
          <div 
            v-for="folder in favoriteFolders" 
            :key="folder.id" 
            class="folder-section"
          >
            <div class="folder-header">
              <div style="display: flex; justify-content: space-between; align-items: flex-start;">
                <div style="flex: 1;">
                  <h4 
                    class="folder-name clickable"
                    @click="goToFolderDetail(folder.id)"
                  >
                    {{ folder.name }}
                    <el-tag v-if="folder.isDefault" size="small" type="info" style="margin-left: 8px;">默认</el-tag>
                    <span class="folder-count">({{ folder.itemCount || 0 }})</span>
                  </h4>
                  <p v-if="folder.description" class="folder-description">{{ folder.description }}</p>
                </div>
                <el-button
                  v-if="!folder.isDefault"
                  type="danger"
                  text
                  size="small"
                  @click="handleDeleteFolder(folder)"
                >
                  <el-icon><Delete /></el-icon>
                  删除
                </el-button>
              </div>
            </div>
            <PostList 
              :folder-id="folder.id" 
              :folder-mode="true"
              :preview-limit="3"
              :folder-detail-url="`/favorites/folder/${folder.id}`"
              :key="`folder-${folder.id}`"
            />
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onActivated, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete } from '@element-plus/icons-vue'
import Header from '@/components/Header.vue'
import PostList from '@/components/PostList.vue'
import { favoriteApi } from '@/api/favorite'

const router = useRouter()
const userStore = useUserStore()
const favoriteFolders = ref([])
const loadingFolders = ref(false)

// 跳转到收藏夹详情页
const goToFolderDetail = (folderId) => {
  router.push(`/favorites/folder/${folderId}`)
}

// 加载收藏夹列表
const loadFavoriteFolders = async () => {
  loadingFolders.value = true
  try {
    const folders = await favoriteApi.getFolders()
    favoriteFolders.value = folders || []
  } catch (error) {
    console.error('加载收藏夹失败:', error)
    favoriteFolders.value = []
  } finally {
    loadingFolders.value = false
  }
}

// 删除收藏夹
const handleDeleteFolder = async (folder) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除收藏夹"${folder.name}"吗？删除后该收藏夹中的所有作品将被移除，此操作不可恢复！`,
      '警告',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    try {
      await favoriteApi.deleteFolder(folder.id)
      // 触发收藏变化事件，通知其他页面刷新
      window.dispatchEvent(new CustomEvent('favorite-changed'))
      ElMessage.success('删除成功')
      // 重新加载收藏夹列表
      await loadFavoriteFolders()
    } catch (error) {
      console.error('删除收藏夹失败:', error)
      ElMessage.error(error.message || '删除失败，请重试')
    }
  } catch {
    // 用户取消删除
  }
}

// 监听收藏变化事件
const handleFavoriteChange = () => {
  loadFavoriteFolders()
}

onMounted(() => {
  if (userStore.token) {
    loadFavoriteFolders()
  }
  // 监听收藏变化事件
  window.addEventListener('favorite-changed', handleFavoriteChange)
})

// 页面激活时刷新（从其他页面返回时）
onActivated(() => {
  if (userStore.token) {
    loadFavoriteFolders()
  }
})

// 组件卸载时移除事件监听
onUnmounted(() => {
  window.removeEventListener('favorite-changed', handleFavoriteChange)
})
</script>

<style scoped>
.favorites-page {
  min-height: 100vh;
  background: #f5f7fa;
}

.container {
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.page-header h2 {
  margin: 0;
  font-size: 24px;
  color: #303133;
}

.header-info {
  color: #909399;
  font-size: 14px;
}

.loading-container {
  padding: 20px;
}

.empty-container {
  padding: 60px 20px;
  text-align: center;
}

.favorites-by-folder {
  display: flex;
  flex-direction: column;
  gap: 32px;
}

.folder-section {
  border-bottom: 1px solid #ebeef5;
  padding-bottom: 24px;
}

.folder-section:last-child {
  border-bottom: none;
}

.folder-header {
  margin-bottom: 16px;
}

.folder-name {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
  display: flex;
  align-items: center;
}

.folder-name.clickable {
  cursor: pointer;
  transition: color 0.3s;
}

.folder-name.clickable:hover {
  color: #409EFF;
}

.folder-count {
  font-size: 14px;
  font-weight: normal;
  color: #909399;
  margin-left: 8px;
}

.folder-description {
  font-size: 14px;
  color: #606266;
  margin: 0;
  line-height: 1.5;
}
</style>
