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
            v-for="post in displayedPosts"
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
                <el-avatar 
                  :src="post.authorAvatar" 
                  :size="24" 
                  class="author-avatar"
                  @click.stop="goToUserProfile(post.authorId)"
                />
                <span 
                  class="author-name" 
                  @click.stop="goToUserProfile(post.authorId)"
                >
                  {{ post.authorNickname || post.authorName }}
                </span>
                <span class="post-stats">
                  <el-icon><View /></el-icon> {{ post.viewCount }}
                  <el-icon><Goods /></el-icon> {{ post.likeCount }}
                </span>
              </div>
            </div>
          </el-card>
        </div>
        <div v-if="hasMore" class="view-more">
          <el-button 
            type="primary" 
            text 
            @click="handleViewAll"
          >
            查看全部 {{ total }} 个作品
            <el-icon style="margin-left: 4px;"><ArrowRight /></el-icon>
          </el-button>
        </div>
        <div v-if="!props.previewLimit || showAll" class="pagination">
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
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { postApi } from '@/api/post'
import { View, Goods, ArrowRight } from '@element-plus/icons-vue'

const router = useRouter()

const goToUserProfile = (authorId) => {
  if (authorId) {
    router.push(`/user/${authorId}`)
  }
}

const props = defineProps({
  authorId: {
    type: [String, Number],
    default: null
  },
  queryParams: {
    type: Object,
    default: () => ({})
  },
  favorites: {
    type: Boolean,
    default: false
  },
  userId: {
    type: [String, Number],
    default: null
  },
  folderId: {
    type: [String, Number],
    default: null
  },
  folderMode: {
    type: Boolean,
    default: false
  },
  previewLimit: {
    type: Number,
    default: null
  },
  folderDetailUrl: {
    type: String,
    default: null
  }
})

const loading = ref(true)
const posts = ref([])
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)
const showAll = ref(false)

// 计算要显示的作品列表
const displayedPosts = computed(() => {
  if (props.previewLimit && !showAll.value) {
    return posts.value.slice(0, props.previewLimit)
  }
  return posts.value
})

// 是否有更多作品需要显示
const hasMore = computed(() => {
  return props.previewLimit && posts.value.length > props.previewLimit && !showAll.value
})

const loadPosts = async () => {
  loading.value = true
  try {
    let response
    
    if (props.folderMode && props.folderId) {
      // 如果是按收藏夹显示，调用收藏夹作品API
      response = await postApi.getFavoritesByFolder(props.folderId, currentPage.value, pageSize.value)
    } else if (props.favorites) {
      // 如果是显示收藏，调用收藏API
      response = await postApi.getFavorites(currentPage.value, pageSize.value)
    } else {
      // 否则调用普通查询API
      const params = {
        page: currentPage.value,
        pageSize: pageSize.value,
        ...props.queryParams
      }
      
      // 处理标签数组
      if (params.roleTags && params.roleTags.length === 0) {
        delete params.roleTags
      }
      if (params.seriesTags && params.seriesTags.length === 0) {
        delete params.seriesTags
      }
      if (params.styleTags && params.styleTags.length === 0) {
        delete params.styleTags
      }
      
      // 处理空字符串
      if (!params.keyword || params.keyword === '') {
        delete params.keyword
      }
      if (!params.sortBy || params.sortBy === '') {
        delete params.sortBy
      }
      
      if (props.authorId) {
        params.authorId = props.authorId
      }
      
      response = await postApi.getPosts(params)
    }
    
    posts.value = response.records || []
    total.value = response.total || 0
  } catch (error) {
    console.error('加载作品失败:', error)
  } finally {
    loading.value = false
  }
}

// 监听queryParams变化，重新加载
watch(() => props.queryParams, () => {
  currentPage.value = 1
  loadPosts()
}, { deep: true })

watch(() => props.authorId, () => {
  currentPage.value = 1
  loadPosts()
}, { immediate: false })

watch(() => props.favorites, () => {
  currentPage.value = 1
  loadPosts()
}, { immediate: false })

watch(() => props.folderId, () => {
  currentPage.value = 1
  showAll.value = false
  loadPosts()
}, { immediate: false })

watch(() => props.previewLimit, () => {
  showAll.value = false
})

const handlePageChange = () => {
  loadPosts()
}

const handleSizeChange = () => {
  currentPage.value = 1
  loadPosts()
}

const handleViewAll = () => {
  if (props.folderDetailUrl) {
    // 如果有详情页URL，跳转到详情页
    router.push(props.folderDetailUrl)
  } else {
    // 否则在当前页面展开
    showAll.value = true
  }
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

.author-avatar {
  cursor: pointer;
  transition: all 0.3s ease;
}

.author-avatar:hover {
  transform: scale(1.15);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.author-name {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  cursor: pointer;
  transition: color 0.3s ease;
}

.author-name:hover {
  color: #409EFF;
  text-decoration: underline;
}

.post-stats {
  display: flex;
  gap: 12px;
}

.post-stats .el-icon {
  margin-right: 4px;
}

.view-more {
  margin-top: 20px;
  text-align: center;
  padding: 20px 0;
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

