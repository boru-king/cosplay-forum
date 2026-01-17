<template>
  <div class="post-detail-page">
    <Header />
    <div class="container" v-if="post">
      <el-card>
        <div class="post-header">
          <h1>{{ post.title }}</h1>
          <div class="post-meta">
            <el-avatar :src="post.authorAvatar" :size="40" />
            <div class="author-info">
              <div class="author-name">{{ post.authorNickname || post.authorName }}</div>
              <div class="post-time">{{ formatTime(post.createdAt) }}</div>
            </div>
            <div class="post-actions">
              <el-button
                :type="post.isLiked ? 'danger' : 'default'"
                @click="handleLike"
              >
                <el-icon><Goods /></el-icon>
                {{ post.likeCount }}
              </el-button>
              <el-button
                :type="post.isFavorited ? 'warning' : 'default'"
                @click="handleFavorite"
              >
                <el-icon><Star /></el-icon>
                收藏
              </el-button>
            </div>
          </div>
        </div>
        <div class="post-content">
          <div v-if="post.images && post.images.length > 0" class="post-images">
            <el-image
              v-for="(img, index) in post.images"
              :key="index"
              :src="img"
              fit="contain"
              :preview-src-list="post.images"
              :initial-index="index"
              class="post-image"
            />
          </div>
          <div class="post-text" v-html="post.content"></div>
          <div class="post-tags">
            <el-tag v-for="tag in allTags" :key="tag" class="tag-item">{{ tag }}</el-tag>
          </div>
        </div>
        <div class="post-stats">
          <span><el-icon><View /></el-icon> {{ post.viewCount }} 浏览</span>
          <span><el-icon><Goods /></el-icon> {{ post.likeCount }} 点赞</span>
          <span><el-icon><Star /></el-icon> {{ post.favCount }} 收藏</span>
          <span><el-icon><ChatDotRound /></el-icon> {{ post.commentCount }} 评论</span>
        </div>
      </el-card>

      <!-- 评论区域 -->
      <el-card class="comment-card" style="margin-top: 20px">
        <CommentList
          :postId="post.id"
          :postAuthorId="post.authorId"
          @comment-added="handleCommentAdded"
          @comment-deleted="handleCommentDeleted"
        />
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { postApi } from '@/api/post'
import { ElMessage } from 'element-plus'
import { View, Goods, Star, ChatDotRound } from '@element-plus/icons-vue'
import Header from '@/components/Header.vue'
import CommentList from '@/components/CommentList.vue'

const route = useRoute()
const userStore = useUserStore()
const post = ref(null)

const allTags = computed(() => {
  if (!post.value) return []
  const tags = []
  if (post.value.roleTags) tags.push(...post.value.roleTags)
  if (post.value.seriesTags) tags.push(...post.value.seriesTags)
  if (post.value.styleTags) tags.push(...post.value.styleTags)
  return tags
})

const loadPost = async () => {
  try {
    const postId = route.params.id
    post.value = await postApi.getPostById(postId)
  } catch (error) {
    ElMessage.error('加载作品失败')
    console.error(error)
  }
}

const handleLike = async () => {
  if (!userStore.token) {
    ElMessage.warning('请先登录')
    return
  }
  try {
    await postApi.toggleLike(post.value.id)
    post.value.isLiked = !post.value.isLiked
    post.value.likeCount += post.value.isLiked ? 1 : -1
  } catch (error) {
    console.error('点赞失败:', error)
  }
}

const handleFavorite = async () => {
  if (!userStore.token) {
    ElMessage.warning('请先登录')
    return
  }
  // TODO: 实现收藏功能，需要先选择收藏夹
  ElMessage.info('收藏功能开发中')
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleString('zh-CN')
}

const handleCommentAdded = () => {
  if (post.value) {
    post.value.commentCount = (post.value.commentCount || 0) + 1
  }
}

const handleCommentDeleted = () => {
  if (post.value && post.value.commentCount > 0) {
    post.value.commentCount -= 1
  }
}

onMounted(() => {
  loadPost()
})
</script>

<style scoped>
.post-detail-page {
  min-height: 100vh;
}

.container {
  max-width: 1000px;
  margin: 20px auto;
  padding: 0 20px;
}

.post-header h1 {
  font-size: 24px;
  margin-bottom: 16px;
  color: #333;
}

.post-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
}

.author-info {
  flex: 1;
}

.author-name {
  font-weight: 500;
  color: #333;
}

.post-time {
  font-size: 12px;
  color: #909399;
}

.post-actions {
  display: flex;
  gap: 8px;
}

.post-content {
  margin: 20px 0;
}

.post-images {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 16px;
  margin-bottom: 20px;
}

.post-image {
  width: 100%;
  height: 300px;
}

.post-text {
  line-height: 1.8;
  color: #606266;
  margin-bottom: 20px;
}

.post-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 20px;
}

.post-stats {
  display: flex;
  gap: 24px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
  color: #909399;
  font-size: 14px;
}

.post-stats .el-icon {
  margin-right: 4px;
}
</style>

