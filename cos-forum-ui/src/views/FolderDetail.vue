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
            <div>
              <h2 class="folder-title">
                {{ folderInfo.name }}
                <el-tag v-if="folderInfo.isDefault" size="small" type="info" style="margin-left: 8px;">默认</el-tag>
              </h2>
              <p v-if="folderInfo.description" class="folder-description">{{ folderInfo.description }}</p>
              <div class="folder-meta">
                <span>共 {{ folderInfo.itemCount || 0 }} 个作品</span>
              </div>
            </div>
          </div>
        </template>
        <PostList 
          :folder-id="folderId" 
          :folder-mode="true"
        />
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import Header from '@/components/Header.vue'
import PostList from '@/components/PostList.vue'
import request from '@/utils/request'
import { ArrowLeft } from '@element-plus/icons-vue'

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
    const folders = await request.get('/favorites/folders')
    const folder = folders.find(f => f.id === Number(folderId.value))
    if (folder) {
      folderInfo.value = folder
    }
  } catch (error) {
    console.error('加载收藏夹信息失败:', error)
  }
}

onMounted(() => {
  folderId.value = route.params.folderId
  if (folderId.value && userStore.token) {
    loadFolderInfo()
  }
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
