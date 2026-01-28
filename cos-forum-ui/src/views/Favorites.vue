<template>
  <div class="favorites-page">
    <Header />
    <div class="container">
      <el-card>
        <template #header>
          <div class="page-header">
            <h2>我的收藏</h2>
            <el-button type="primary" @click="showCreateFolderDialog = true">
              <el-icon><Plus /></el-icon>
              创建收藏夹
            </el-button>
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

    <!-- 创建收藏夹对话框 -->
    <el-dialog
      v-model="showCreateFolderDialog"
      title="创建收藏夹"
      width="500px"
      @closed="resetFolderForm"
    >
      <el-form
        ref="folderFormRef"
        :model="newFolderForm"
        :rules="folderFormRules"
        label-width="80px"
      >
        <el-form-item label="名称" prop="name">
          <el-input
            v-model="newFolderForm.name"
            placeholder="请输入收藏夹名称"
            maxlength="100"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="newFolderForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入收藏夹描述（可选）"
            maxlength="255"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateFolderDialog = false">取消</el-button>
        <el-button type="primary" @click="handleCreateFolder" :loading="creatingFolder">
          创建
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, onActivated, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete, Plus } from '@element-plus/icons-vue'
import Header from '@/components/Header.vue'
import PostList from '@/components/PostList.vue'
import { favoriteApi } from '@/api/favorite'

const router = useRouter()
const userStore = useUserStore()
const favoriteFolders = ref([])
const loadingFolders = ref(false)
const showCreateFolderDialog = ref(false)
const creatingFolder = ref(false)
const folderFormRef = ref(null)

const newFolderForm = ref({
  name: '',
  description: ''
})

const folderFormRules = {
  name: [
    { required: true, message: '请输入收藏夹名称', trigger: 'blur' },
    { max: 100, message: '收藏夹名称长度不能超过100个字符', trigger: 'blur' }
  ],
  description: [
    { max: 255, message: '描述长度不能超过255个字符', trigger: 'blur' }
  ]
}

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

// 创建收藏夹
const handleCreateFolder = async () => {
  if (!folderFormRef.value) return
  
  try {
    await folderFormRef.value.validate()
    creatingFolder.value = true
    await favoriteApi.createFolder({
      name: newFolderForm.value.name,
      description: newFolderForm.value.description || null
    })
    ElMessage.success('收藏夹创建成功')
    showCreateFolderDialog.value = false
    resetFolderForm()
    // 重新加载收藏夹列表
    await loadFavoriteFolders()
    // 触发收藏变化事件，通知其他页面刷新
    window.dispatchEvent(new CustomEvent('favorite-changed'))
  } catch (error) {
    console.error('创建收藏夹失败:', error)
    if (error.message && !error.message.includes('验证')) {
      ElMessage.error(error.message || '创建收藏夹失败，请重试')
    }
  } finally {
    creatingFolder.value = false
  }
}

// 重置表单
const resetFolderForm = () => {
  newFolderForm.value = {
    name: '',
    description: ''
  }
  if (folderFormRef.value) {
    folderFormRef.value.clearValidate()
  }
}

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
