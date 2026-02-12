<template>
  <div class="favorites-page">
    <Header />
    <div class="favorites-container">
      <div class="page-header">
        <div class="header-content">
          <h2><el-icon><Collection /></el-icon> 我的收藏</h2>
          <p class="header-desc">管理您的收藏夹，整理您喜欢的作品</p>
        </div>
        <el-button type="primary" size="large" @click="showCreateFolderDialog = true" class="create-btn">
          <el-icon><Plus /></el-icon> 新建收藏夹
        </el-button>
      </div>

      <div v-if="loadingFolders" class="loading-container">
        <el-skeleton :rows="3" animated count="3" />
      </div>
      
      <div v-else-if="favoriteFolders.length === 0" class="empty-container">
        <el-empty description="还没有收藏任何作品">
           <el-button type="primary" @click="showCreateFolderDialog = true">创建第一个收藏夹</el-button>
        </el-empty>
      </div>
      
      <div v-else class="folders-grid">
        <div 
          v-for="folder in favoriteFolders" 
          :key="folder.id" 
          class="folder-card"
          @click="goToFolderDetail(folder.id)"
        >
          <div class="folder-cover">
             <div class="folder-icon-wrapper">
               <el-icon :size="48"><Folder /></el-icon>
             </div>
             <div class="folder-overlay">
               <el-button type="primary" round size="small">查看详情</el-button>
             </div>
          </div>
          
          <div class="folder-info">
            <div class="folder-header">
              <h3 class="folder-name" :title="folder.name">{{ folder.name }}</h3>
              <el-tag v-if="folder.isDefault" size="small" effect="plain" round>默认</el-tag>
            </div>
            <p class="folder-desc">{{ folder.description || '暂无描述' }}</p>
            
            <div class="folder-footer">
              <span class="folder-count">{{ folder.itemCount || 0 }} 个作品</span>
              <el-button
                v-if="!folder.isDefault"
                type="danger"
                link
                size="small"
                @click.stop="handleDeleteFolder(folder)"
                class="delete-btn"
              >
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Create Folder Dialog -->
    <el-dialog
      v-model="showCreateFolderDialog"
      title="创建新收藏夹"
      width="480px"
      align-center
      class="custom-dialog"
      @closed="resetFolderForm"
    >
      <el-form
        ref="folderFormRef"
        :model="newFolderForm"
        :rules="folderFormRules"
        label-position="top"
        class="folder-form"
      >
        <el-form-item label="收藏夹名称" prop="name">
          <el-input
            v-model="newFolderForm.name"
            placeholder="例如：Cosplay 摄影、日常穿搭"
            maxlength="20"
            show-word-limit
            size="large"
          >
             <template #prefix><el-icon><Folder /></el-icon></template>
          </el-input>
        </el-form-item>
        <el-form-item label="描述 (可选)" prop="description">
          <el-input
            v-model="newFolderForm.description"
            type="textarea"
            :rows="3"
            placeholder="写点什么来描述这个收藏夹..."
            maxlength="100"
            show-word-limit
            resize="none"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showCreateFolderDialog = false" size="large">取消</el-button>
          <el-button type="primary" @click="handleCreateFolder" :loading="creatingFolder" size="large">
            立即创建
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, onActivated, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete, Plus, Collection, Folder } from '@element-plus/icons-vue'
import Header from '@/components/Header.vue'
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
    { max: 20, message: '收藏夹名称长度不能超过20个字符', trigger: 'blur' }
  ],
  description: [
    { max: 100, message: '描述长度不能超过100个字符', trigger: 'blur' }
  ]
}

const goToFolderDetail = (folderId) => {
  router.push(`/favorites/folder/${folderId}`)
}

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

const handleDeleteFolder = async (folder) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除收藏夹"${folder.name}"吗？此操作不可恢复！`,
      '删除确认',
      {
        confirmButtonText: '删除',
        cancelButtonText: '取消',
        type: 'warning',
        confirmButtonClass: 'el-button--danger'
      }
    )
    
    try {
      await favoriteApi.deleteFolder(folder.id)
      window.dispatchEvent(new CustomEvent('favorite-changed'))
      ElMessage.success('删除成功')
      await loadFavoriteFolders()
    } catch (error) {
      console.error('删除收藏夹失败:', error)
      ElMessage.error(error.message || '删除失败，请重试')
    }
  } catch {
    // Cancelled
  }
}

const handleCreateFolder = async () => {
  if (!folderFormRef.value) return
  
  await folderFormRef.value.validate(async (valid) => {
    if (valid) {
      creatingFolder.value = true
      try {
        await favoriteApi.createFolder(newFolderForm.value)
        ElMessage.success('创建成功')
        showCreateFolderDialog.value = false
        await loadFavoriteFolders()
        window.dispatchEvent(new CustomEvent('favorite-changed'))
      } catch (error) {
        console.error('创建收藏夹失败:', error)
        ElMessage.error(error.message || '创建失败，请重试')
      } finally {
        creatingFolder.value = false
      }
    }
  })
}

const resetFolderForm = () => {
  if (folderFormRef.value) {
    folderFormRef.value.resetFields()
  }
  newFolderForm.value = {
    name: '',
    description: ''
  }
}

const handleFavoriteChange = () => {
  loadFavoriteFolders()
}

onMounted(() => {
  if (userStore.token) {
    loadFavoriteFolders()
  }
  window.addEventListener('favorite-changed', handleFavoriteChange)
})

onActivated(() => {
  if (userStore.token) {
    loadFavoriteFolders()
  }
})

onUnmounted(() => {
  window.removeEventListener('favorite-changed', handleFavoriteChange)
})
</script>

<style scoped>
.favorites-page {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.favorites-container {
  max-width: 1200px;
  margin: 30px auto;
  padding: 0 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  margin-bottom: 30px;
}

.header-content h2 {
  font-size: 28px;
  color: #303133;
  margin: 0 0 8px 0;
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-desc {
  color: #909399;
  font-size: 14px;
  margin: 0;
}

.folders-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
}

.folder-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  cursor: pointer;
  display: flex;
  flex-direction: column;
}

.folder-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.1);
}

.folder-cover {
  height: 140px;
  background: linear-gradient(135deg, #e6f7ff 0%, #bae7ff 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.folder-icon-wrapper {
  color: #409eff;
  opacity: 0.8;
  transition: transform 0.3s ease;
}

.folder-card:hover .folder-icon-wrapper {
  transform: scale(1.1);
}

.folder-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.folder-card:hover .folder-overlay {
  opacity: 1;
}

.folder-info {
  padding: 20px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.folder-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 8px;
}

.folder-name {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  flex: 1;
  margin-right: 8px;
}

.folder-desc {
  font-size: 13px;
  color: #909399;
  line-height: 1.5;
  margin: 0 0 16px 0;
  height: 40px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.folder-footer {
  margin-top: auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

.folder-count {
  font-size: 13px;
  color: #606266;
  font-weight: 500;
}

.delete-btn {
  padding: 0;
  color: #f56c6c;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.folder-card:hover .delete-btn {
  opacity: 1;
}

.loading-container {
  padding: 40px;
}

.empty-container {
  padding: 80px 0;
  text-align: center;
}

:deep(.custom-dialog) {
  border-radius: 12px;
}

:deep(.el-dialog__header) {
  margin-right: 0;
  padding: 20px 24px;
  border-bottom: 1px solid #f0f0f0;
}

:deep(.el-dialog__footer) {
  padding: 20px 24px;
  border-top: 1px solid #f0f0f0;
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .create-btn {
    width: 100%;
  }
  
  .folders-grid {
    grid-template-columns: 1fr;
  }
}
</style>
