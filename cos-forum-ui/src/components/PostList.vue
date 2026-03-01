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
        <div v-else :class="layout === 'feed' ? 'post-feed' : 'post-grid'">
          <el-card
            v-for="post in displayedPosts"
            :key="post.id"
            :class="layout === 'feed' ? 'post-feed-card' : 'post-card'"
            shadow="hover"
            @click="router.push(`/posts/${post.id}`)"
          >
            <template v-if="layout === 'grid'">
              <div class="post-image">
                <div v-if="!post.images || post.images.length === 0" class="image-slot">
                  <el-icon class="placeholder-icon"><Picture /></el-icon>
                  <span class="placeholder-text">暂无图片</span>
                </div>
                <el-image
                  v-else
                  :src="post.images && post.images[0]"
                  fit="cover"
                  :lazy="true"
                >
                  <template #error>
                    <div class="image-slot">
                      <el-icon class="placeholder-icon"><Picture /></el-icon>
                      <span class="placeholder-text">暂无图片</span>
                    </div>
                  </template>
                </el-image>
              </div>
              <div class="post-info">
                <div class="post-title-row">
                  <h3 class="post-title">{{ post.title }}</h3>
                  <div v-if="isAdmin" class="admin-actions" @click.stop>
                    <el-dropdown trigger="click" @command="handleAdminAction">
                      <el-button type="text" size="small" circle>
                        <el-icon><MoreFilled /></el-icon>
                      </el-button>
                      <template #dropdown>
                        <el-dropdown-menu>
                          <el-dropdown-item 
                            :command="{ action: post.isPinned ? 'unpin' : 'pin', postId: post.id }"
                          >
                            {{ post.isPinned ? '取消置顶' : '置顶' }}
                          </el-dropdown-item>
                          <el-dropdown-item 
                            :command="{ action: post.isFeatured ? 'unfeature' : 'feature', postId: post.id }"
                          >
                            {{ post.isFeatured ? '取消精华' : '设为精华' }}
                          </el-dropdown-item>
                        </el-dropdown-menu>
                      </template>
                    </el-dropdown>
                  </div>
                </div>
                <div class="post-tags">
                  <el-tag v-if="post.isPinned" type="danger" size="small" style="margin-right: 4px;">
                    <el-icon><Top /></el-icon> 置顶
                  </el-tag>
                  <el-tag v-if="post.isFeatured" type="warning" size="small" style="margin-right: 4px;">
                    <el-icon><Star /></el-icon> 精华
                  </el-tag>
                  <el-tag 
                    v-if="isOwnPost(post) && post.auditStatus !== undefined" 
                    :type="getAuditStatusType(post.auditStatus)" 
                    size="small"
                  >
                    {{ getAuditStatusText(post.auditStatus) }}
                  </el-tag>
                </div>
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
                    <el-icon><ThumbUp /></el-icon> {{ post.likeCount }}
                  </span>
                </div>
              </div>
            </template>
            <template v-else>
              <div class="feed-header" @click.stop>
                <el-avatar :src="post.authorAvatar" :size="36" class="author-avatar" />
                <div class="feed-author">
                  <div class="name" @click="goToUserProfile(post.authorId)">
                    {{ post.authorNickname || post.authorName }}
                  </div>
                  <div class="time">{{ formatTime(post.createdAt) }}</div>
                </div>
              </div>
              <div class="feed-content">
                <div v-if="post.title" class="feed-title">
                  <el-tag v-if="post.isPinned" type="danger" size="small" style="margin-right: 8px;">
                    置顶
                  </el-tag>
                  <el-tag v-if="post.isFeatured" type="warning" size="small" style="margin-right: 8px;">
                    精华
                  </el-tag>
                  {{ post.title }}
                </div>
                <div v-if="post.content" class="feed-text">
                  <span>{{ truncateText(post.content, 180) }}</span>
                  <el-link type="primary" underline="hover" v-if="post.content && post.content.length > 180" @click.stop="router.push(`/posts/${post.id}`)">全文</el-link>
                </div>
                <div v-if="post.images && post.images.length > 0" class="feed-images">
                  <div class="image-grid">
                    <el-image
                      v-for="(img, idx) in post.images.slice(0, 3)"
                      :key="idx"
                      :src="img"
                      fit="cover"
                      :lazy="true"
                      class="grid-image"
                      @click.stop="router.push(`/posts/${post.id}`)"
                    />
                  </div>
                </div>
              </div>
              <div class="feed-actions" @click.stop>
                <span class="stat"><el-icon><View /></el-icon> {{ post.viewCount }}</span>
                <span class="stat" :class="{ 'is-liked': post.isLiked }" @click="handleLike(post)">
                  <el-icon><ThumbUp /></el-icon> {{ post.likeCount }}
                </span>
                <span class="stat" @click="handleComment(post)">
                  <el-icon><ChatDotRound /></el-icon> {{ post.commentCount }}
                </span>
                <span class="stat" :class="{ 'is-favorited': post.isFavorited }" @click="handleFavorite(post)">
                  <el-icon v-if="post.isFavorited"><StarFilled /></el-icon>
                  <el-icon v-else><Star /></el-icon> 
                  {{ post.favCount }}
                </span>
              </div>
            </template>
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

    <!-- 收藏夹选择对话框 -->
    <el-dialog
      v-model="selectFolderDialogVisible"
      title="选择收藏夹"
      width="400px"
      append-to-body
    >
      <div class="folder-list">
        <div 
          v-for="folder in userFolders" 
          :key="folder.id" 
          class="folder-item"
          @click="confirmFavorite(folder.id)"
        >
          <div class="folder-icon">
            <el-icon><FolderAdd /></el-icon>
          </div>
          <div class="folder-info">
            <div class="folder-name">{{ folder.name }}</div>
            <div class="folder-count">{{ folder.itemCount }} 个内容</div>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { postApi } from '@/api/post'
import { favoriteApi } from '@/api/favorite'
import { ElMessage } from 'element-plus'
import { View, ArrowRight, Picture, Top, Star, StarFilled, MoreFilled, ChatDotRound, FolderAdd } from '@element-plus/icons-vue'
import ThumbUp from '@/components/ThumbUp.vue'

const router = useRouter()
const userStore = useUserStore()

// 收藏夹选择对话框状态
const selectFolderDialogVisible = ref(false)
const userFolders = ref([])
const currentPostToFavorite = ref(null)

// 检查是否为管理员
const isAdmin = computed(() => {
  const userInfo = userStore.userInfo
  if (!userInfo) return false
  
  // 检查roles字段是否包含ADMIN角色
  if (userInfo.roles && Array.isArray(userInfo.roles)) {
    return userInfo.roles.includes('ADMIN')
  }
  
  return false
})

const goToUserProfile = (authorId) => {
  if (authorId) {
    router.push(`/user/${authorId}`)
  }
}

// 处理点赞
const handleLike = async (post) => {
  if (!userStore.token) {
    ElMessage.warning('请先登录')
    return
  }
  
  try {
    await postApi.toggleLike(post.id)
    post.isLiked = !post.isLiked
    post.likeCount += post.isLiked ? 1 : -1
    ElMessage.success(post.isLiked ? '点赞成功' : '已取消点赞')
  } catch (error) {
    console.error('操作失败:', error)
    ElMessage.error(error.message || '操作失败，请重试')
  }
}

// 处理评论跳转
const handleComment = (post) => {
  router.push(`/posts/${post.id}`)
}

// 处理收藏
const handleFavorite = async (post) => {
  if (!userStore.token) {
    ElMessage.warning('请先登录')
    return
  }
  
  if (post.isFavorited) {
    // 取消收藏
    try {
      await postApi.removeFavorite(post.id)
      post.isFavorited = false
      post.favCount = Math.max(0, post.favCount - 1)
      ElMessage.success('已取消收藏')
    } catch (error) {
      console.error('取消收藏失败:', error)
      ElMessage.error(error.message || '取消收藏失败')
    }
  } else {
    // 收藏 - 先获取收藏夹列表
    try {
      const folders = await favoriteApi.getFolders()
      if (folders && folders.length > 0) {
        const defaultFolder = folders.find(f => f.isDefault)
        if (defaultFolder) {
          // 优先使用默认收藏夹，即使存在多个收藏夹
          await confirmFavorite(defaultFolder.id, post)
        } else if (folders.length === 1) {
          // 只有一个收藏夹，直接收藏
          await confirmFavorite(folders[0].id, post)
        } else {
          // 多个且没有默认，弹出选择
          userFolders.value = folders
          currentPostToFavorite.value = post
          selectFolderDialogVisible.value = true
        }
      } else {
        ElMessage.error('获取收藏夹失败')
      }
    } catch (error) {
      console.error('获取收藏夹失败:', error)
      ElMessage.error('操作失败')
    }
  }
}

// 确认收藏
const confirmFavorite = async (folderId, post = null) => {
  const targetPost = post || currentPostToFavorite.value
  if (!targetPost) return
  
  try {
    await postApi.addFavorite(targetPost.id, folderId)
    targetPost.isFavorited = true
    targetPost.favCount += 1
    ElMessage.success('收藏成功')
    selectFolderDialogVisible.value = false
    currentPostToFavorite.value = null
  } catch (error) {
    console.error('收藏失败:', error)
    ElMessage.error(error.message || '收藏失败')
  }
}

// 判断是否为自己的作品
const isOwnPost = (post) => {
  return userStore.userInfo && post.authorId === userStore.userInfo.id
}

// 获取审核状态文本
const getAuditStatusText = (auditStatus) => {
  const statusMap = {
    0: '审核中',
    1: '已通过',
    2: '已驳回'
  }
  return statusMap[auditStatus] || ''
}

// 获取审核状态标签类型
const getAuditStatusType = (auditStatus) => {
  const typeMap = {
    0: 'warning', // 审核中 - 黄色
    1: 'success', // 已通过 - 绿色
    2: 'danger'  // 已驳回 - 红色
  }
  return typeMap[auditStatus] || ''
}

// 处理管理员操作
const handleAdminAction = async ({ action, postId }) => {
  try {
    switch (action) {
      case 'pin':
        await postApi.pinPost(postId)
        ElMessage.success('置顶成功')
        break
      case 'unpin':
        await postApi.unpinPost(postId)
        ElMessage.success('取消置顶成功')
        break
      case 'feature':
        await postApi.featurePost(postId)
        ElMessage.success('设为精华成功')
        break
      case 'unfeature':
        await postApi.unfeaturePost(postId)
        ElMessage.success('取消精华成功')
        break
    }
    // 重新加载作品列表
    loadPosts()
  } catch (error) {
    console.error('操作失败:', error)
    ElMessage.error(error.message || '操作失败，请重试')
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
  },
  section: {
    type: String,
    default: null
  },
  layout: {
    type: String,
    default: 'grid'
  }
})

const loading = ref(true)
const posts = ref([])
const currentPage = ref(1)
// 如果 queryParams 中有 pageSize，使用它；否则默认 12
const pageSize = ref(props.queryParams?.pageSize || 12)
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
    
    // 收藏夹模式：folderId 未就绪时不要加载“全部作品”
    if (props.folderMode && !props.folderId && props.folderId !== 0) {
      posts.value = []
      total.value = 0
      return
    }

    if (props.folderMode && props.folderId) {
      // 如果是按收藏夹显示，调用收藏夹作品API
      response = await postApi.getFavoritesByFolder(props.folderId, currentPage.value, pageSize.value)
    } else if (props.favorites) {
      // 如果是显示收藏，调用收藏API
      response = await postApi.getFavorites(currentPage.value, pageSize.value)
    } else {
      // 否则调用普通查询API
      // 如果 queryParams 中有 pageSize，优先使用它
      const effectivePageSize = props.queryParams?.pageSize || pageSize.value
      const params = {
        page: currentPage.value,
        pageSize: effectivePageSize,
        ...props.queryParams
      }
      
      // 处理标签数组
      if (params.tags && params.tags.length === 0) {
        delete params.tags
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
      
      if (props.section) {
        params.section = props.section
      }
      
      response = await postApi.getPosts(params)
    }
    
    posts.value = response.records || []
    total.value = response.total || 0
  } catch (error) {
    console.error('加载作品失败:', error)
    // 避免保留上一次的旧数据（例如：先加载了全部作品）
    posts.value = []
    total.value = 0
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

watch(() => props.section, () => {
  currentPage.value = 1
  showAll.value = false
  loadPosts()
}, { immediate: false })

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

const truncateText = (text, maxLen) => {
  if (!text) return ''
  // 移除 [img:...] 格式的图片标签
  let cleanText = text.replace(/\[img:.*?\]/g, '')
  
  // 移除格式化标签 [b], [i], [quote] 等
  cleanText = cleanText
    .replace(/\[\/?b\]/g, '')
    .replace(/\[\/?i\]/g, '')
    .replace(/\[\/?quote\]/g, '')
    
  return cleanText.length > maxLen ? cleanText.slice(0, maxLen) + '...' : cleanText
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleString('zh-CN')
}
</script>

<style scoped>
.post-list {
  min-height: 400px;
}

/* Grid Layout */
.post-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 20px;
}

.post-card {
  cursor: pointer;
  transition: all 0.3s ease;
  border: none;
  background: var(--bg-surface);
  border-radius: var(--radius-md);
  overflow: hidden;
}

.post-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-card-hover);
}

.post-image {
  width: 100%;
  aspect-ratio: 16/9;
  overflow: hidden;
  position: relative;
}

.post-image :deep(.el-image) {
  width: 100%;
  height: 100%;
  transition: transform 0.5s ease;
}

.post-card:hover .post-image :deep(.el-image) {
  transform: scale(1.05);
}

.image-slot {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background: var(--bg-body);
  color: var(--text-placeholder);
  gap: 8px;
}

.placeholder-icon {
  font-size: 32px;
}

.placeholder-text {
  font-size: 12px;
}

.post-info {
  padding: 16px;
}

.post-title-row {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 8px;
  gap: 8px;
}

.post-title {
  font-size: 16px;
  font-weight: 600;
  line-height: 1.4;
  color: var(--text-primary);
  margin: 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  flex: 1;
}

.post-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: var(--text-secondary);
  margin-top: 12px;
}

.author-avatar {
  border: 1px solid var(--border-color-light);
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

/* Feed Layout */
.post-feed {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.post-feed-card {
  cursor: pointer;
  border: none;
  border-radius: var(--radius-md);
  transition: box-shadow 0.2s;
  background: var(--bg-surface);
}

.post-feed-card:hover {
  box-shadow: var(--shadow-md);
}

.feed-header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 20px 0;
}

.feed-author {
  display: flex;
  flex-direction: column;
}

.feed-author .name {
  font-weight: 600;
  font-size: 14px;
  color: var(--text-primary);
  cursor: pointer;
}

.feed-author .name:hover {
  color: var(--primary-color);
}

.feed-author .time {
  color: var(--text-secondary);
  font-size: 12px;
  margin-top: 2px;
}

.feed-content {
  padding: 12px 20px;
}

.feed-title {
  font-size: 18px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 8px;
  line-height: 1.4;
}

.feed-text {
  font-size: 14px;
  color: var(--text-regular);
  line-height: 1.6;
  margin-bottom: 12px;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.feed-images .image-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
  margin-top: 12px;
}

.grid-image {
  width: 100%;
  aspect-ratio: 1; /* Square images for grid */
  border-radius: var(--radius-sm);
  overflow: hidden;
  background-color: var(--bg-body);
  transition: opacity 0.2s;
}

.grid-image:hover {
  opacity: 0.9;
}

.feed-actions {
  display: flex;
  gap: 24px;
  padding: 12px 20px 16px;
  border-top: 1px solid var(--bg-body);
}

.feed-actions .stat {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: var(--text-secondary);
  font-size: 13px;
  transition: color 0.2s;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: var(--radius-sm);
}

.feed-actions .stat:hover {
  background-color: var(--bg-hover);
  color: var(--text-primary);
}

.feed-actions .stat .el-icon {
  font-size: 16px;
}

.feed-actions .stat.is-liked {
  color: var(--el-color-primary);
}

.feed-actions .stat.is-favorited {
  color: var(--el-color-warning);
}

.folder-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.folder-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: background-color 0.2s;
  border: 1px solid var(--border-color-light);
}

.folder-item:hover {
  background-color: var(--bg-hover);
}

.folder-icon {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  background-color: var(--el-color-primary-light-9);
  color: var(--el-color-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
}

.folder-info {
  flex: 1;
}

.folder-name {
  font-weight: 500;
  margin-bottom: 4px;
}

.folder-count {
  font-size: 12px;
  color: var(--text-secondary);
}

/* Common */
.view-more {
  margin-top: 24px;
  text-align: center;
  padding: 24px 0;
}

.pagination {
  margin-top: 32px;
  display: flex;
  justify-content: center;
}

.empty {
  padding: 60px 0;
  text-align: center;
}
</style>
