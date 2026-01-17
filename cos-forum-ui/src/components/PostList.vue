<template>
  <div class="post-list">
    <el-skeleton :loading="loading" animated>
      <template #template>
        <div v-for="i in 6" :key="i" class="post-item-skeleton">
          <el-skeleton-item variant="image" style="width: 200px; height: 200px" />
          <div style="flex: 1; margin-left: 16px">
            <el-skeleton-item variant="h3" style="width: 60%" />
            <el-skeleton-item variant="text" style="width: 100%; margin-top: 8px" />
            <el-skeleton-item variant="text" style="width: 80%; margin-top: 8px" />
          </div>
        </div>
      </template>
      <template #default>
        <div v-if="posts.length === 0" class="empty">
          <el-empty description="暂无作品" />
        </div>
        <div v-else class="post-grid">
          <el-card
            v-for="post in posts"
            :key="post.id"
            class="post-card"
            shadow="hover"
            @click="router.push(`/posts/${post.id}`)"
          >
            <div class="post-image">
              <el-image
                :src="post.cover || (post.images && post.images[0])"
                fit="cover"
                :lazy="true"
              >
                <template #error>
                  <div class="image-slot">暂无图片</div>
                </template>
              </el-image>
            </div>
            <div class="post-info">
              <h3 class="post-title">{{ post.title }}</h3>
              <div class="post-meta">
                <el-avatar :src="post.authorAvatar" :size="24" />
                <span class="author-name">{{ post.authorNickname || post.authorName }}</span>
                <span class="post-stats">
                  <el-icon><View /></el-icon> {{ post.viewCount }}
                  <el-icon><Goods /></el-icon> {{ post.likeCount }}
                </span>
              </div>
            </div>
          </el-card>
        </div>
        <div class="pagination">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :total="total"
            :page-sizes="[12, 24, 48]"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleSizeChange"
            @current-change="handlePageChange"
          />
        </div>
      </template>
    </el-skeleton>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { postApi } from '@/api/post'
import { View, Goods } from '@element-plus/icons-vue'

const router = useRouter()

const props = defineProps({
  authorId: {
    type: [String, Number],
    default: null
  }
})

const loading = ref(true)
const posts = ref([])
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)

const loadPosts = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      pageSize: pageSize.value
    }
    if (props.authorId) {
      params.authorId = props.authorId
    }
    const response = await postApi.getPosts(params)
    posts.value = response.records
    total.value = response.total
  } catch (error) {
    console.error('加载作品失败:', error)
  } finally {
    loading.value = false
  }
}

watch(() => props.authorId, () => {
  currentPage.value = 1
  loadPosts()
})

const handlePageChange = () => {
  loadPosts()
}

const handleSizeChange = () => {
  currentPage.value = 1
  loadPosts()
}

onMounted(() => {
  loadPosts()
})
</script>

<style scoped>
.post-list {
  min-height: 400px;
}

.post-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.post-card {
  cursor: pointer;
  transition: transform 0.3s;
}

.post-card:hover {
  transform: translateY(-4px);
}

.post-image {
  width: 100%;
  height: 200px;
  overflow: hidden;
}

.post-image :deep(.el-image) {
  width: 100%;
  height: 100%;
}

.image-slot {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background: #f5f7fa;
  color: #909399;
}

.post-info {
  padding: 12px;
}

.post-title {
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.post-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: #909399;
}

.author-name {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.post-stats {
  display: flex;
  gap: 12px;
}

.post-stats .el-icon {
  margin-right: 4px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

.post-item-skeleton {
  display: flex;
  margin-bottom: 20px;
}

.empty {
  padding: 40px;
  text-align: center;
}
</style>

