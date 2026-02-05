<template>
  <div class="folder-detail-page">
    <Header />
    <div class="container">
      <el-card>
        <template #header>
          <div class="page-header">
            <el-button 
              text 
              @click="router.back()"
              style="margin-right: 16px;"
            >
              <el-icon><ArrowLeft /></el-icon> 返回
            </el-button>
            <div style="flex: 1;">
              <h2 class="folder-title">
                {{ folderInfo.name }}
                <el-tag v-if="folderInfo.isDefault" size="small" type="info" style="margin-left: 8px;">默认</el-tag>
              </h2>
              <p v-if="folderInfo.description" class="folder-description">{{ folderInfo.description }}</p>
              <div class="folder-meta">
                <span>共 {{ folderInfo.itemCount || 0 }} 个作品</span>
              </div>
            </div>
            <el-button
              v-if="!folderInfo.isDefault"
              type="danger"
              @click="handleDeleteFolder"
            >
              <el-icon><Delete /></el-icon>
              删除收藏夹
            </el-button>
          </div>
        </template>
        <PostList 
          v-if="folderId"
          :folder-id="folderId" 
          :folder-mode="true"
          layout="feed"
        />
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onActivated, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import Header from '@/components/Header.vue'
import PostList from '@/components/PostList.vue'
import { favoriteApi } from '@/api/favorite'
import { ArrowLeft, Delete } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const folderId = ref(null)
const folderInfo = ref({
  name: '',
  description: '',
  isDefault: false,
  itemCount: 0
})

const loadFolderInfo = async () => {
  try {
    const folders = await favoriteApi.getFolders()
    const folder = folders.find(f => f.id === Number(folderId.value))
    if (folder) {
      folderInfo.value = folder
    }
  } catch (error) {
    console.error('加载收藏夹信息失败:', error)
  }
}

// 删除收藏夹
const handleDeleteFolder = async () => {
  try {
    await ElMessageBox.confirm(
      `确定要删除收藏夹"${folderInfo.value.name}"吗？删除后该收藏夹中的所有作品将被移除，此操作不可恢复！`,
      '警告',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    try {
      await favoriteApi.deleteFolder(folderId.value)
      // 触发收藏变化事件，通知其他页面刷新
      window.dispatchEvent(new CustomEvent('favorite-changed'))
      ElMessage.success('删除成功')
      // 跳转到我的收藏页面
      router.push('/favorites')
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
  if (folderId.value && userStore.token) {
    loadFolderInfo()
  }
}

onMounted(() => {
  folderId.value = route.params.folderId
  if (folderId.value && userStore.token) {
    loadFolderInfo()
  }
  // 监听收藏变化事件
  window.addEventListener('favorite-changed', handleFavoriteChange)
})

// 页面激活时刷新（从其他页面返回时）
onActivated(() => {
  if (folderId.value && userStore.token) {
    loadFolderInfo()
  }
})

// 组件卸载时移除事件监听
onUnmounted(() => {
  window.removeEventListener('favorite-changed', handleFavoriteChange)
})
</script>

<style scoped>
.folder-detail-page {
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
  align-items: flex-start;
}

.folder-title {
  margin: 0 0 8px 0;
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  display: flex;
  align-items: center;
}

.folder-description {
  margin: 0 0 8px 0;
  font-size: 14px;
  color: #606266;
  line-height: 1.5;
}

.folder-meta {
  font-size: 14px;
  color: #909399;
}
</style>
