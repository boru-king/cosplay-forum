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
                <div v-if="!post.cover && (!post.images || post.images.length === 0)" class="image-slot">
                  <el-icon class="placeholder-icon"><Picture /></el-icon>
                  <span class="placeholder-text">暂无图片</span>
                </div>
                <el-image
                  v-else
                  :src="post.cover || (post.images && post.images[0])"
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
                  <div v-if="isModerator" class="moderator-actions" @click.stop>
                    <el-dropdown trigger="click" @command="handleModeratorAction">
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
                    <el-icon><Goods /></el-icon> {{ post.likeCount }}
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
                    <el-icon><Top /></el-icon> 置顶
                  </el-tag>
                  <el-tag v-if="post.isFeatured" type="warning" size="small" style="margin-right: 8px;">
                    <el-icon><Star /></el-icon> 精华
                  </el-tag>
                  {{ post.title }}
                </div>
                <div v-if="post.content" class="feed-text">
                  <span>{{ truncateText(post.content, 180) }}</span>
                  <el-link type="primary" v-if="post.content && post.content.length > 180" @click.stop="router.push(`/posts/${post.id}`)">全文</el-link>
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
                <span class="stat"><el-icon><Goods /></el-icon> {{ post.likeCount }}</span>
                <span class="stat"><el-icon><ChatDotRound /></el-icon> {{ post.commentCount }}</span>
                <span class="stat"><el-icon><Star /></el-icon> {{ post.favCount }}</span>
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
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { postApi } from '@/api/post'
import { ElMessage } from 'element-plus'
import { View, Goods, ArrowRight, Picture, Top, Star, MoreFilled, ChatDotRound } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

// 检查是否为版主或管理员
const isModerator = computed(() => {
  const userInfo = userStore.userInfo
  if (!userInfo) return false
  
  // 检查roles字段是否包含ADMIN或MODERATOR角色
  if (userInfo.roles && Array.isArray(userInfo.roles)) {
    return userInfo.roles.includes('ADMIN') || userInfo.roles.includes('MODERATOR')
  }
  
  return false
})

const goToUserProfile = (authorId) => {
  if (authorId) {
    router.push(`/user/${authorId}`)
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

// 处理版主操作
const handleModeratorAction = async ({ action, postId }) => {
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
    if (props.folderMode && !props.folderId) {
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
  return text.length > maxLen ? text.slice(0, maxLen) + '...' : text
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
  flex-direction: column;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #f5f7fa 0%, #e8ecf0 100%);
  color: #c0c4cc;
  gap: 8px;
}

.placeholder-icon {
  font-size: 48px;
  opacity: 0.6;
}

.placeholder-text {
  font-size: 14px;
  opacity: 0.8;
}

.post-info {
  padding: 12px;
}

.post-title-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  gap: 8px;
}

.post-title {
  font-size: 16px;
  font-weight: 500;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  flex: 1;
  margin: 0;
}

.moderator-actions {
  flex-shrink: 0;
}

.post-tags {
  margin-bottom: 8px;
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

/* Feed layout */
.post-feed {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.post-feed-card {
  cursor: default;
}
.feed-header {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 12px 0;
}
.feed-author .name {
  font-weight: 600;
}
.feed-author .time {
  color: #909399;
  font-size: 12px;
}
.feed-content {
  padding: 8px 12px;
}
.feed-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 6px;
}
.feed-text {
  line-height: 1.6;
  margin-bottom: 8px;
}
.feed-images .image-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
}
.grid-image {
  width: 100%;
  height: 120px;
  border-radius: 6px;
  overflow: hidden;
}
.feed-actions {
  display: flex;
  gap: 16px;
  color: #909399;
  font-size: 13px;
  padding: 0 12px 8px;
}
.feed-actions .stat {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}
</style>
