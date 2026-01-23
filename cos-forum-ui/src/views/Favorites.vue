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
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import Header from '@/components/Header.vue'
import PostList from '@/components/PostList.vue'
import request from '@/utils/request'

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
    const folders = await request.get('/favorites/folders')
    favoriteFolders.value = folders || []
  } catch (error) {
    console.error('加载收藏夹失败:', error)
    favoriteFolders.value = []
  } finally {
    loadingFolders.value = false
  }
}

onMounted(() => {
  if (userStore.token) {
    loadFavoriteFolders()
  }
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
