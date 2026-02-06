<template>
  <div class="post-detail-page">
    <Header />
    <div class="container" v-if="post">
      <el-card>
        <!-- 审核状态提示 -->
        <el-alert
          v-if="isOwnPost && post.auditStatus === 0"
          title="审核中"
          type="warning"
          :closable="false"
          style="margin-bottom: 20px"
        >
          <template #default>
            您的作品正在审核中，审核通过后将会显示
          </template>
        </el-alert>
        <el-alert
          v-if="isOwnPost && post.auditStatus === 2"
          title="审核未通过"
          type="error"
          :closable="false"
          style="margin-bottom: 20px"
        >
          <template #default>
            <div>
              <p style="margin: 8px 0;">驳回原因：{{ post.auditReason || '不符合社区规范' }}</p>
              <el-button type="primary" size="small" @click="handleResubmit">
                修改后重新提交审核
              </el-button>
            </div>
          </template>
        </el-alert>
        <div class="post-header">
          <h1 class="post-title">
            <el-tag v-if="post.isPinned" type="danger" size="large" effect="dark" style="margin-right: 12px; vertical-align: middle;">
              <el-icon><Top /></el-icon> 置顶
            </el-tag>
            <el-tag v-if="post.isFeatured" type="warning" size="large" effect="dark" style="margin-right: 12px; vertical-align: middle;">
              <el-icon><Star /></el-icon> 精华
            </el-tag>
            <span style="vertical-align: middle;">{{ post.title }}</span>
          </h1>
          <div class="post-meta">
            <el-avatar 
              :src="post.authorAvatar" 
              :size="40" 
              class="author-avatar"
              @click="goToUserProfile"
            />
            <div class="author-info">
              <div class="author-name" @click="goToUserProfile">{{ post.authorNickname || post.authorName }}</div>
              <div class="post-time">{{ formatTime(post.createdAt) }}</div>
            </div>
            <div class="post-actions">
              <el-button
                v-if="isAdmin"
                :type="post.isPinned ? 'danger' : 'default'"
                @click="handlePin"
              >
                <el-icon><Top /></el-icon>
                {{ post.isPinned ? '取消置顶' : '置顶' }}
              </el-button>
              <el-button
                v-if="isAdmin"
                :type="post.isFeatured ? 'warning' : 'default'"
                @click="handleFeature"
              >
                <el-icon><Star /></el-icon>
                {{ post.isFeatured ? '取消精华' : '精华' }}
              </el-button>
              <el-button
                v-if="isOwnPost"
                type="danger"
                @click="handleDelete"
              >
                <el-icon><Delete /></el-icon>
                删除
              </el-button>
              <el-button
                v-if="!isOwnPost && !isAdmin"
                type="danger"
                plain
                @click="handleReport"
              >
                <el-icon><Warning /></el-icon>
                举报
              </el-button>
            </div>
          </div>
        </div>
        <div class="post-content">
          <template v-for="(segment, index) in parsedContent" :key="index">
            <div v-if="segment.type === 'text'" class="post-text">{{ segment.content }}</div>
            
            <div v-else-if="segment.type === 'image-group'" class="post-image-group">
              <!-- 单张图片 -->
              <div v-if="segment.images.length === 1" class="post-mixed-image-wrapper">
                <el-image 
                  :src="segment.images[0]" 
                  class="post-mixed-image" 
                  fit="contain"
                  :preview-src-list="allImages"
                  :initial-index="getImageIndex(segment.images[0])"
                  lazy
                />
              </div>
              <!-- 多张图片网格显示 -->
              <div v-else class="post-mixed-grid" :style="getGridStyle(segment.images.length)">
                <div 
                  v-for="(img, imgIndex) in segment.images" 
                  :key="imgIndex" 
                  class="grid-item"
                >
                  <el-image 
                    :src="img" 
                    class="grid-image"
                    fit="cover"
                    :preview-src-list="allImages"
                    :initial-index="getImageIndex(img)"
                    lazy
                  />
                </div>
              </div>
            </div>
          </template>

          <!-- Unused Images Gallery (Images not inserted in content) -->
          <div v-if="unusedImages.length > 0" class="post-gallery-grid">
            <div 
              v-for="(img, index) in unusedImages"
              :key="index"
              class="gallery-item-wrapper"
            >
              <el-image
                :src="img"
                fit="cover"
                :preview-src-list="allImages"
                :initial-index="getImageIndex(img)"
                class="gallery-image"
                lazy
              />
            </div>
          </div>

          <div class="post-tags">
            <el-tag v-for="tag in allTags" :key="tag" class="tag-item">{{ tag }}</el-tag>
          </div>
        </div>
        <div class="post-stats">
          <span class="stat-item"><el-icon><View /></el-icon> {{ post.viewCount }} 浏览</span>
          <span class="stat-item interactable like" :class="{ active: post.isLiked }" @click="handleLike">
            <el-icon><ThumbUp /></el-icon> {{ post.likeCount }} 点赞
          </span>
          <span class="stat-item interactable favorite" :class="{ active: post.isFavorited }" @click="handleFavorite">
            <el-icon><Star /></el-icon> {{ post.favCount }} 收藏
          </span>
          <span class="stat-item"><el-icon><ChatDotRound /></el-icon> {{ post.commentCount }} 评论</span>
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
    
    <!-- 收藏夹选择对话框 -->
    <el-dialog
      v-model="favoriteDialogVisible"
      title="选择收藏夹"
      width="400px"
      @opened="handleDialogOpened"
    >
      <div v-if="favoriteFolders.length === 0" style="text-align: center; padding: 20px; color: #909399;">
        暂无收藏夹，正在创建默认收藏夹...
      </div>
      <el-radio-group v-model="selectedFolderId" style="width: 100%" v-else>
        <div v-for="folder in favoriteFolders" :key="folder.id" style="margin-bottom: 12px;">
          <el-radio :label="folder.id">
            {{ folder.name }}
            <el-tag v-if="folder.isDefault" size="small" type="info" style="margin-left: 8px;">默认</el-tag>
            <span v-if="folder.itemCount !== undefined" style="margin-left: 8px; color: #909399; font-size: 12px;">
              ({{ folder.itemCount }})
            </span>
          </el-radio>
          <div v-if="folder.description" style="margin-left: 24px; color: #909399; font-size: 12px;">
            {{ folder.description }}
          </div>
        </div>
      </el-radio-group>
      
      <!-- 创建新收藏夹 -->
      <el-divider>
        <el-button text type="primary" @click="showCreateFolder = true" style="font-size: 12px;">
          <el-icon><Plus /></el-icon> 创建新收藏夹
        </el-button>
      </el-divider>
      
      <el-form
        v-if="showCreateFolder"
        :model="newFolderForm"
        :rules="folderRules"
        ref="folderFormRef"
        label-width="80px"
        size="small"
      >
        <el-form-item label="名称" prop="name">
          <el-input v-model="newFolderForm.name" placeholder="请输入收藏夹名称" maxlength="100" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="newFolderForm.description"
            type="textarea"
            :rows="2"
            placeholder="请输入收藏夹描述（可选）"
            maxlength="200"
          />
        </el-form-item>
        <el-form-item>
          <el-button @click="cancelCreateFolder">取消</el-button>
          <el-button type="primary" @click="createFolder">创建</el-button>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="favoriteDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmFavorite" :disabled="!selectedFolderId">确定</el-button>
      </template>
    </el-dialog>

    <!-- 举报对话框 -->
    <el-dialog
      v-model="reportDialogVisible"
      title="举报作品"
      width="400px"
    >
      <el-form :model="reportForm" ref="reportFormRef">
        <el-form-item label="举报原因" prop="reason" :rules="[{ required: true, message: '请选择举报原因', trigger: 'change' }]">
          <el-radio-group v-model="reportForm.reason">
            <el-radio label="垃圾广告">垃圾广告</el-radio>
            <el-radio label="违规内容">违规内容</el-radio>
            <el-radio label="恶意攻击">恶意攻击</el-radio>
            <el-radio label="其他">其他</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="reportForm.reason === '其他'" prop="otherReason" :rules="[{ required: true, message: '请输入具体原因', trigger: 'blur' }]">
           <el-input v-model="reportForm.otherReason" placeholder="请输入具体原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reportDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmReport">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { postApi } from '@/api/post'
import { createReport } from '@/api/report'
import { ElMessage, ElMessageBox } from 'element-plus'
import { View, Star, ChatDotRound, Plus, Delete, Top } from '@element-plus/icons-vue'
import ThumbUp from '@/components/ThumbUp.vue'
import Header from '@/components/Header.vue'
import CommentList from '@/components/CommentList.vue'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const post = ref(null)

// 判断是否是自己的作品
const isOwnPost = computed(() => {
  return post.value && userStore.userInfo && post.value.authorId === userStore.userInfo.id
})

// 判断是否为管理员
const isAdmin = computed(() => {
  return userStore.userInfo && userStore.userInfo.roles && userStore.userInfo.roles.includes('ADMIN')
})

const allTags = computed(() => {
  if (!post.value) return []
  return post.value.tags || []
})

const parsedContent = computed(() => {
  if (!post.value || !post.value.content) return []
  
  const segments = []
  // Regex to match [img:url]
  const regex = /\[img:(.*?)\]/g
  let lastIndex = 0
  let match
  
  let imageBuffer = []
  
  const flushImages = () => {
    if (imageBuffer.length > 0) {
      segments.push({
        type: 'image-group',
        images: [...imageBuffer]
      })
      imageBuffer = []
    }
  }
  
  while ((match = regex.exec(post.value.content)) !== null) {
    if (match.index > lastIndex) {
      const text = post.value.content.substring(lastIndex, match.index)
      // 如果只有空白字符，则忽略（视为图片连续），否则视为文本段落
      if (text.trim()) {
        flushImages()
        segments.push({
          type: 'text',
          content: text
        })
      }
    }
    imageBuffer.push(match[1])
    lastIndex = regex.lastIndex
  }
  
  flushImages()
  
  if (lastIndex < post.value.content.length) {
    const text = post.value.content.substring(lastIndex)
    if (text.trim()) {
      segments.push({
        type: 'text',
        content: text
      })
    }
  }
  
  return segments
})

const getGridStyle = (count) => {
  let cols = 3
  if (count === 2 || count === 4) cols = 2
  return {
    display: 'grid',
    gridTemplateColumns: `repeat(${cols}, 1fr)`,
    gap: '6px',
    margin: '10px 0'
  }
}

const allImages = computed(() => {
  if (!post.value || !post.value.images) return []
  return post.value.images
})

const unusedImages = computed(() => {
  const all = allImages.value
  const content = post.value.content || ''
  return all.filter(img => !content.includes(img))
})

const getImageIndex = (url) => {
  return allImages.value.indexOf(url)
}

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

const handlePin = async () => {
  if (!post.value) return
  try {
    if (post.value.isPinned) {
      await postApi.unpinPost(post.value.id)
      post.value.isPinned = false
      ElMessage.success('已取消置顶')
    } else {
      await postApi.pinPost(post.value.id)
      post.value.isPinned = true
      ElMessage.success('已置顶')
    }
  } catch (error) {
    console.error('操作失败:', error)
    ElMessage.error('操作失败')
  }
}

const handleFeature = async () => {
  if (!post.value) return
  try {
    if (post.value.isFeatured) {
      await postApi.unfeaturePost(post.value.id)
      post.value.isFeatured = false
      ElMessage.success('已取消精华')
    } else {
      await postApi.featurePost(post.value.id)
      post.value.isFeatured = true
      ElMessage.success('已设为精华')
    }
  } catch (error) {
    console.error('操作失败:', error)
    ElMessage.error('操作失败')
  }
}

// 举报相关
const reportDialogVisible = ref(false)
const reportFormRef = ref(null)
const reportForm = ref({
  reason: '垃圾广告',
  otherReason: ''
})

const handleReport = () => {
  if (!userStore.token) {
    ElMessage.warning('请先登录')
    return
  }
  reportForm.value = {
    reason: '垃圾广告',
    otherReason: ''
  }
  reportDialogVisible.value = true
}

const confirmReport = async () => {
  if (!reportFormRef.value) return

  try {
    await reportFormRef.value.validate()

    const reason = reportForm.value.reason === '其他' ? reportForm.value.otherReason : reportForm.value.reason

    await createReport({
      targetType: 'POST',
      targetId: post.value.id,
      reason: reason
    })

    ElMessage.success('举报成功，我们将尽快处理')
    reportDialogVisible.value = false
  } catch (error) {
    console.error('举报失败:', error)
    if (error.response?.data?.message) {
      ElMessage.error(error.response.data.message)
    } else {
      ElMessage.error('举报失败，请重试')
    }
  }
}

const favoriteDialogVisible = ref(false)
const favoriteFolders = ref([])
const selectedFolderId = ref(null)
const showCreateFolder = ref(false)
const folderFormRef = ref(null)

const newFolderForm = reactive({
  name: '',
  description: ''
})

const folderRules = {
  name: [
    { required: true, message: '请输入收藏夹名称', trigger: 'blur' },
    { max: 100, message: '名称长度不能超过100个字符', trigger: 'blur' }
  ],
  description: [
    { max: 200, message: '描述长度不能超过200个字符', trigger: 'blur' }
  ]
}

const loadFavoriteFolders = async () => {
  try {
    const folders = await request.get('/favorites/folders')
    favoriteFolders.value = folders || []
    
    // 如果列表为空，尝试获取默认收藏夹
    if (favoriteFolders.value.length === 0) {
      try {
        const defaultFolder = await request.get('/favorites/folders/default')
        if (defaultFolder) {
          favoriteFolders.value = [defaultFolder]
          selectedFolderId.value = defaultFolder.id
        }
      } catch (error) {
        console.error('获取默认收藏夹失败:', error)
      }
    } else {
      // 如果有收藏夹，选择默认收藏夹或第一个
      const defaultFolder = folders?.find(f => f.isDefault) || folders?.[0]
      if (defaultFolder) {
        selectedFolderId.value = defaultFolder.id
      }
    }
  } catch (error) {
    console.error('加载收藏夹失败:', error)
    // 如果加载失败，尝试获取默认收藏夹
    try {
      const defaultFolder = await request.get('/favorites/folders/default')
      if (defaultFolder) {
        favoriteFolders.value = [defaultFolder]
        selectedFolderId.value = defaultFolder.id
      }
    } catch (e) {
      console.error('获取默认收藏夹失败:', e)
    }
  }
}

const handleFavorite = async () => {
  if (!userStore.token) {
    ElMessage.warning('请先登录')
    return
  }
  
  // 如果已收藏，取消收藏
  if (post.value.isFavorited) {
    try {
      // 不传folderId，删除该作品在所有收藏夹中的收藏记录
      await postApi.removeFavorite(post.value.id)
      post.value.isFavorited = false
      // 重新加载作品信息以获取准确的收藏数
      await loadPost()
      // 触发收藏变化事件，通知其他页面刷新
      window.dispatchEvent(new CustomEvent('favorite-changed'))
      ElMessage.success('已取消收藏')
    } catch (error) {
      console.error('取消收藏失败:', error)
      ElMessage.error('取消收藏失败')
    }
    return
  }
  
  // 未收藏，打开选择收藏夹对话框
  await loadFavoriteFolders()
  favoriteDialogVisible.value = true
}

const handleDialogOpened = () => {
  showCreateFolder.value = false
  newFolderForm.name = ''
  newFolderForm.description = ''
}

const createFolder = async () => {
  if (!folderFormRef.value) return
  
  try {
    await folderFormRef.value.validate()
    const folderId = await request.post('/favorites/folders', {
      name: newFolderForm.name,
      description: newFolderForm.description || null
    })
    
    // 重新加载收藏夹列表
    await loadFavoriteFolders()
    // 选择新创建的收藏夹
    selectedFolderId.value = folderId
    showCreateFolder.value = false
    newFolderForm.name = ''
    newFolderForm.description = ''
    ElMessage.success('收藏夹创建成功')
  } catch (error) {
    if (error.message && !error.message.includes('验证')) {
      ElMessage.error(error.message || '创建收藏夹失败')
    }
  }
}

const cancelCreateFolder = () => {
  showCreateFolder.value = false
  newFolderForm.name = ''
  newFolderForm.description = ''
  if (folderFormRef.value) {
    folderFormRef.value.clearValidate()
  }
}

const confirmFavorite = async () => {
  if (!selectedFolderId.value) {
    ElMessage.warning('请选择收藏夹')
    return
  }
  
  try {
    await postApi.addFavorite(post.value.id, selectedFolderId.value)
    post.value.isFavorited = true
    post.value.favCount = (post.value.favCount || 0) + 1
    favoriteDialogVisible.value = false
    // 触发收藏变化事件，通知其他页面刷新
    window.dispatchEvent(new CustomEvent('favorite-changed'))
    ElMessage.success('收藏成功')
  } catch (error) {
    console.error('收藏失败:', error)
    ElMessage.error('收藏失败')
  }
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

const goToUserProfile = () => {
  if (post.value?.authorId) {
    router.push(`/user/${post.value.authorId}`)
  }
}

const handleResubmit = () => {
  // 跳转到编辑页面，传递postId
  router.push({
    path: '/posts/create',
    query: { id: post.value.id }
  })
}

const handleDelete = async () => {
  try {
    await ElMessageBox.confirm('确定要删除这个作品吗？删除后无法恢复！', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    try {
      await postApi.deletePost(post.value.id)
      ElMessage.success('删除成功')
      router.push('/posts')
    } catch (error) {
      console.error('删除失败:', error)
      ElMessage.error('删除失败，请重试')
    }
  } catch {
    // 用户取消删除
  }
}

// Duplicate report logic removed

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

.author-avatar {
  cursor: pointer;
  transition: all 0.3s ease;
}

.author-avatar:hover {
  transform: scale(1.1);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.author-name {
  font-weight: 500;
  color: #333;
  cursor: pointer;
  transition: color 0.3s ease;
  display: inline-block;
}

.author-name:hover {
  color: #409EFF;
  text-decoration: underline;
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

.post-gallery-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 4px;
  margin-bottom: 20px;
}

.gallery-item-wrapper {
  aspect-ratio: 1 / 1;
  width: 100%;
  overflow: hidden;
}

.gallery-image {
  width: 100%;
  height: 100%;
  display: block;
}

.post-mixed-image-wrapper {
  text-align: center;
  margin: 10px 0;
}

.post-mixed-image {
  max-width: 100%;
  max-height: 600px;
  border-radius: 4px;
}

.grid-item {
  aspect-ratio: 1 / 1;
  width: 100%;
  overflow: hidden;
  border-radius: 4px;
  background-color: #f5f7fa;
}

.grid-image {
  width: 100%;
  height: 100%;
  display: block;
}

.post-text {
  line-height: 1.8;
  color: #606266;
  margin-bottom: 20px;
}

/* Ensure images in content (mixed layout) are responsive */
:deep(.post-text img) {
  max-width: 100%;
  height: auto;
  display: block;
  margin: 10px auto;
  border-radius: 4px;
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

.stat-item {
  display: flex;
  align-items: center;
}

.stat-item.interactable {
  cursor: pointer;
  transition: all 0.3s;
  padding: 4px 8px;
  border-radius: 4px;
}

.stat-item.interactable:hover {
  background-color: #f5f7fa;
}

.stat-item.like.active {
  color: #F56C6C;
}

.stat-item.favorite.active {
  color: #E6A23C;
}
</style>

