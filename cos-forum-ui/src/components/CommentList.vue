<template>
  <div class="comment-section">
    <div class="section-header">
      <h3>全部评论 <span class="comment-count">({{ displayTotal }})</span></h3>
    </div>
    
    <!-- 评论表单 -->
    <div class="comment-form-wrapper" ref="commentFormRef">
      <div v-if="userStore.token" class="comment-input-area">
        <div class="avatar-col">
          <el-avatar :src="userStore.userInfo?.avatar" :size="40">
            {{ userStore.userInfo?.nickname?.charAt(0) || userStore.userInfo?.username?.charAt(0) }}
          </el-avatar>
        </div>
        <div class="input-col">
          <el-input
            v-model="commentContent"
            type="textarea"
            :rows="3"
            placeholder="发一条友善的评论..."
            maxlength="1000"
            show-word-limit
            @input="handleCommentInput"
            class="custom-textarea"
          />
          <div class="input-footer">
            <div class="mentioned-users" v-if="mentionedUsers.length > 0">
              <span class="label">已@: </span>
              <el-tag
                v-for="user in mentionedUsers"
                :key="user"
                size="small"
                type="info"
                closable
                @close="removeMention(user)"
              >
                {{ user }}
              </el-tag>
            </div>
            <div class="actions">
              <el-button type="primary" @click="handleSubmit" :loading="loading" round>
                发布评论
              </el-button>
            </div>
          </div>
        </div>
      </div>
      <div v-else class="login-tip-card">
        <div class="tip-content">
          <p>登录后参与讨论</p>
          <el-button type="primary" round @click="$router.push('/login')">立即登录</el-button>
        </div>
      </div>
    </div>

    <!-- 评论列表 -->
    <div class="comment-list" v-loading="loading">
      <div v-if="comments.length === 0 && !loading" class="empty-state">
        <el-empty description="还没有人评论，快来抢沙发~" :image-size="120" />
      </div>
      
      <div
        v-for="comment in comments"
        :key="comment.id"
        class="comment-item"
      >
        <div class="comment-main-row">
          <div class="avatar-col">
            <el-avatar :src="comment.avatar" :size="48" class="user-avatar">
              {{ comment.nickname?.charAt(0) || comment.username?.charAt(0) }}
            </el-avatar>
          </div>
          
          <div class="content-col">
            <div class="user-info-row">
              <span class="username" @click="goUserProfile(comment.userId)">
                {{ comment.nickname || comment.username }}
              </span>
              <el-tag v-if="comment.userId === postAuthorId" size="small" type="danger" effect="plain" class="author-badge">楼主</el-tag>
              <span class="meta-info">
                <span class="floor" v-if="comment.floor">#{{ comment.floor }}</span>
                <span class="time">{{ formatTime(comment.createdAt) }}</span>
              </span>
            </div>
            
            <div class="comment-text" v-html="formatCommentContent(comment.content)"></div>
            
            <div class="action-bar">
              <div class="action-left">
                <span 
                  class="action-btn like-btn" 
                  :class="{ active: comment.isLiked }"
                  @click="handleLike(comment)"
                >
                  <el-icon><ThumbUp /></el-icon>
                  {{ comment.likeCount || '点赞' }}
                </span>
                <span class="action-btn reply-btn" @click="handleReply(comment)">
                  <el-icon><ChatDotRound /></el-icon>
                  回复
                </span>
              </div>
              <div class="action-right">
                <el-dropdown trigger="click" v-if="userStore.token">
                  <span class="more-btn"><el-icon><MoreFilled /></el-icon></span>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item 
                        v-if="userStore.userInfo?.id === comment.userId || userStore.userInfo?.id === postAuthorId"
                        @click="handleDelete(comment)"
                        class="danger-text"
                      >
                        删除
                      </el-dropdown-item>
                      <el-dropdown-item 
                        v-if="userStore.userInfo?.id !== comment.userId"
                        @click="handleReport(comment)"
                      >
                        举报
                      </el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </div>
            </div>

            <!-- 对顶级评论的回复输入框 -->
            <div v-if="replyTo === comment.id" class="inline-reply-form">
              <el-input
                v-model="replyContent"
                type="textarea"
                :rows="2"
                :placeholder="`回复 @${comment.nickname || comment.username}:`"
                class="reply-textarea"
              />
              <div class="form-actions">
                <el-button size="small" @click="handleCancelReply">取消</el-button>
                <el-button size="small" type="primary" @click="handleSubmitReply(comment)" :loading="loading">发布</el-button>
              </div>
            </div>

            <!-- 楼中楼回复列表 -->
            <div v-if="comment.replies && comment.replies.length > 0" class="sub-comments-container">
              <CommentReplies
                :replies="getVisibleReplies(comment)"
                :reply-to="replyTo"
                :reply-content="replyContent"
                :mentioned-users="mentionedUsers"
                :post-author-id="postAuthorId"
                :loading="loading"
                @reply="handleReply"
                @submit-reply="handleSubmitReply"
                @cancel-reply="handleCancelReply"
                @delete="handleDelete"
                @like="handleLike"
                @report="handleReport"
                @update:reply-content="replyContent = $event; handleReplyInput()"
              />
              <div 
                v-if="comment.replies.length > 2" 
                class="more-replies"
                @click="toggleReplies(comment)"
              >
                <span v-if="(comment.visibleReplyCount || Math.min(2, comment.replies.length)) < comment.replies.length">
                  查看更多回复（剩余 {{ comment.replies.length - (comment.visibleReplyCount || Math.min(2, comment.replies.length)) }} 条）
                </span>
                <span v-else>
                  收起回复
                </span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 查看更多评论 -->
      <div 
        class="pagination-wrapper" 
        v-if="hasMoreComments && comments.length > 0 && !loading"
      >
        <el-button type="primary" link @click="handleLoadMoreComments">
          查看更多评论（剩余 {{ total - comments.length }} 条）
        </el-button>
      </div>
    </div>

    <!-- 悬浮评论栏 -->
    <div class="sticky-comment-bar" v-if="userStore.token && showStickyBar">
      <div class="sticky-bar-content">
        <div class="sticky-mentioned" v-if="mentionedUsers.length > 0">
          <span class="label">已@: </span>
          <el-tag
            v-for="user in mentionedUsers"
            :key="user"
            size="small"
            type="info"
            closable
            @close="removeMention(user)"
          >
            {{ user }}
          </el-tag>
        </div>
        <div class="sticky-input-row">
          <el-input
            v-model="commentContent"
            type="text"
            placeholder="发一条友善的评论..."
            maxlength="1000"
            @input="handleCommentInput"
            class="sticky-input"
            @keyup.enter="handleSubmit"
          >
            <template #prepend>
              <el-avatar :src="userStore.userInfo?.avatar" :size="24">
                {{ userStore.userInfo?.nickname?.charAt(0) || userStore.userInfo?.username?.charAt(0) }}
              </el-avatar>
            </template>
          </el-input>
          <el-button type="primary" @click="handleSubmit" :loading="loading" round>
            发布
          </el-button>
        </div>
      </div>
    </div>

    <!-- 举报对话框 -->
    <el-dialog
      v-model="reportDialogVisible"
      title="举报评论"
      width="400px"
      append-to-body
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
import { ref, watch, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { commentApi } from '@/api/comment'
import { createReport } from '@/api/report'
import { ElMessage, ElMessageBox } from 'element-plus'
import { CircleCheckFilled, Warning, ChatDotRound, MoreFilled } from '@element-plus/icons-vue'
import ThumbUp from './ThumbUp.vue'
import CommentReplies from './CommentReplies.vue'

const props = defineProps({
  postId: {
    type: Number,
    required: true
  },
  postAuthorId: {
    type: Number,
    default: null
  },
  totalCount: {
    type: Number,
    default: -1
  }
})

const userStore = useUserStore()
const router = useRouter()

const comments = ref([])
const total = ref(0)
const displayTotal = computed(() => {
  return props.totalCount >= 0 ? props.totalCount : total.value
})
const currentPage = ref(1)
const pageSize = ref(10)
const pageStep = 10
const loading = ref(false)

const commentContent = ref('')
const replyTo = ref(null)
const replyContent = ref('')
const mentionedUsers = ref([])
const replyVisibleCountMap = ref({})
const commentFormRef = ref(null)
const showStickyBar = ref(false)
let observer = null

onMounted(() => {
  if (commentFormRef.value) {
    observer = new IntersectionObserver(([entry]) => {
      // 当评论框不可见（或可见比例很低）时，显示悬浮条
      showStickyBar.value = !entry.isIntersecting
    }, {
      threshold: 0.1 // 当评论框进入/离开视口 10% 时触发
    })
    observer.observe(commentFormRef.value)
  }
})

onUnmounted(() => {
  if (observer) {
    observer.disconnect()
  }
})

// 举报相关
const reportDialogVisible = ref(false)
const reportFormRef = ref(null)
const currentReportTarget = ref(null)
const reportForm = ref({
  reason: '垃圾广告',
  otherReason: ''
})

const handleReport = (comment) => {
  if (!userStore.token) {
    ElMessage.warning('请先登录')
    return
  }
  currentReportTarget.value = comment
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
      targetType: 'COMMENT',
      targetId: currentReportTarget.value.id,
      reason: reason
    })
    
    ElMessage.success('举报成功，该评论已暂时隐藏')
    reportDialogVisible.value = false
    // 举报成功后，立即从本地列表中移除该评论，提供即时反馈
    if (currentReportTarget.value) {
      comments.value = comments.value.filter(c => c.id !== currentReportTarget.value.id)
      // 如果是回复中的评论，也需要处理（由于数据结构可能嵌套，这里简单重新加载）
      loadComments()
    }
  } catch (error) {
    console.error('举报失败:', error)
    if (error.response?.data?.message) {
      ElMessage.error(error.response.data.message)
    } else {
      ElMessage.error('举报失败，请重试')
    }
  }
}

// 提取@的用户名
const extractMentions = (text) => {
  if (!text) return []
  const mentions = []
  const regex = /@([\w\u4e00-\u9fa5]+)/g
  let match
  while ((match = regex.exec(text)) !== null) {
    if (!mentions.includes(match[1])) {
      mentions.push(match[1])
    }
  }
  return mentions
}

const handleCommentInput = () => {
  mentionedUsers.value = extractMentions(commentContent.value)
}

const handleReplyInput = () => {
  mentionedUsers.value = extractMentions(replyContent.value)
}

const removeMention = (user) => {
  // 从评论内容中移除 @user
  // 注意：这可能比较复杂，因为可能有多个相同的 @user
  // 这里简单实现：移除第一个匹配项
  if (commentContent.value) {
    commentContent.value = commentContent.value.replace(new RegExp(`@${user}`), '')
    handleCommentInput()
  }
}

const hasMoreComments = computed(() => {
  return pageSize.value < total.value
})

const loadComments = async () => {
  loading.value = true
  try {
    const result = await commentApi.getComments(props.postId, {
      page: 1,
      pageSize: pageSize.value
    })
    
    const rawComments = result.records || []
    
    rawComments.forEach(comment => {
      if (comment.replies && comment.replies.length > 0) {
        comment.replies = flattenReplies(comment.replies)
      }
      const savedCount = replyVisibleCountMap.value[comment.id]
      const baseCount = Math.min(2, comment.replies ? comment.replies.length : 0)
      comment.visibleReplyCount = savedCount || baseCount
    })
    
    comments.value = rawComments
    total.value = result.total || 0
  } catch (error) {
    console.error('加载评论失败:', error)
  } finally {
    loading.value = false
  }
}

// 递归拍平回复列表
const flattenReplies = (replies) => {
  let result = []
  replies.forEach(reply => {
    result.push(reply)
    if (reply.replies && reply.replies.length > 0) {
      result = result.concat(flattenReplies(reply.replies))
      reply.replies = [] // 清空已处理的子回复，避免重复渲染（虽然组件已修改不递归，但保持数据干净）
    }
  })
  return result
}

const handleSubmit = async () => {
  if (!commentContent.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  
  loading.value = true
  try {
    await commentApi.createComment({
      postId: props.postId,
      content: commentContent.value.trim()
    })
    ElMessage.success('评论发布成功')
    commentContent.value = ''
    mentionedUsers.value = []
    loadComments()
    // 触发父组件更新评论数
    emit('comment-added')
  } catch (error) {
    console.error('发布评论失败:', error)
  } finally {
    loading.value = false
  }
}

const handleReply = (comment) => {
  replyTo.value = comment.id
  replyContent.value = ''
}

const handleCancelReply = () => {
  replyTo.value = null
  replyContent.value = ''
}

const handleSubmitReply = async (targetComment) => {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  
  loading.value = true
  try {
    await commentApi.createComment({
      postId: props.postId,
      parentId: targetComment.id, // 使用被点击的评论ID作为parentId，支持多层嵌套
      content: replyContent.value.trim()
    })
    ElMessage.success('回复发布成功')
    replyTo.value = null
    replyContent.value = ''
    mentionedUsers.value = []
    loadComments()
  } catch (error) {
    console.error('发布回复失败:', error)
  } finally {
    loading.value = false
  }
}

const handleLike = async (comment) => {
  if (!userStore.token) {
    ElMessage.warning('请先登录')
    return
  }
  try {
    // 无论评论来自哪一层，都调用API进行点赞
    await commentApi.toggleLike(comment.id)
    // 重新加载评论以获取最新数据（包括所有层级的回复）
    loadComments()
  } catch (error) {
    console.error('点赞失败:', error)
    ElMessage.error('操作失败，请重试')
  }
}

const handleDelete = async (comment) => {
  try {
    await ElMessageBox.confirm('确定要删除这条评论吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    loading.value = true
    try {
      await commentApi.deleteComment(comment.id)
      ElMessage.success('删除成功')
      loadComments()
      // 触发父组件更新评论数
      emit('comment-deleted')
    } catch (error) {
      console.error('删除评论失败:', error)
    } finally {
      loading.value = false
    }
  } catch {
    // 用户取消删除
  }
}

const handleCancel = () => {
  commentContent.value = ''
}

const handleLoadMoreComments = () => {
  if (loading.value) return
  if (!hasMoreComments.value) return
  pageSize.value += pageStep
  loadComments()
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)
  
  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 7) return `${days}天前`
  return date.toLocaleDateString('zh-CN')
}

// 格式化评论内容，高亮@用户
const formatCommentContent = (content) => {
  if (!content) return ''
  // 将@用户名转换为高亮显示
  return content.replace(/@([\w\u4e00-\u9fa5]+)/g, '<span style="color: #409EFF; font-weight: 500;">@$1</span>')
}

const getVisibleReplies = (comment) => {
  if (!comment.replies || comment.replies.length === 0) return []
  const count = comment.visibleReplyCount || Math.min(2, comment.replies.length)
  return comment.replies.slice(0, count)
}

const toggleReplies = (comment) => {
  if (!comment.replies || comment.replies.length === 0) return
  const totalReplies = comment.replies.length
  
  let current = comment.visibleReplyCount || Math.min(2, totalReplies)
  
  if (current >= totalReplies) {
    current = Math.min(2, totalReplies)
  } else {
    current = Math.min(current + 10, totalReplies)
  }
  
  comment.visibleReplyCount = current
  replyVisibleCountMap.value[comment.id] = current
}

const goUserProfile = (userId) => {
  if (!userId) return
  router.push(`/user/${userId}`)
}

const emit = defineEmits(['comment-added', 'comment-deleted'])

// 监听postId变化，重新加载评论
watch(() => props.postId, () => {
  if (props.postId) {
    currentPage.value = 1
    pageSize.value = pageStep
    replyVisibleCountMap.value = {}
    loadComments()
  }
}, { immediate: true })
</script>

<style scoped>
.comment-section {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
}

.section-header {
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f2f5;
}

.section-header h3 {
  font-size: 20px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0;
  display: flex;
  align-items: center;
}

.comment-count {
  font-size: 14px;
  color: #909399;
  font-weight: normal;
  margin-left: 8px;
}

.comment-form-wrapper {
  margin-bottom: 32px;
}

.comment-input-area {
  display: flex;
  gap: 16px;
}

.avatar-col {
  flex-shrink: 0;
}

.input-col {
  flex-grow: 1;
}

.custom-textarea :deep(.el-textarea__inner) {
  background-color: #f6f7f9;
  border: none;
  border-radius: 8px;
  padding: 12px;
  transition: all 0.3s;
}

.custom-textarea :deep(.el-textarea__inner):focus {
  background-color: #fff;
  box-shadow: 0 0 0 1px #409eff;
}

.input-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12px;
}

.mentioned-users .label {
  font-size: 12px;
  color: #909399;
  margin-right: 4px;
}

.login-tip-card {
  background: #f6f7f9;
  border-radius: 8px;
  padding: 32px;
  text-align: center;
}

.tip-content p {
  color: #606266;
  margin-bottom: 16px;
}

.comment-item {
  padding: 24px 0;
  border-bottom: 1px solid #f0f2f5;
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-main-row {
  display: flex;
  gap: 16px;
}

.user-avatar {
  border: 1px solid #ebeef5;
}

.content-col {
  flex-grow: 1;
  min-width: 0; /* 防止文本溢出 */
}

.user-info-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.username {
  font-size: 15px;
  font-weight: 600;
  color: #1a1a1a;
  cursor: pointer;
}

.username:hover {
  color: #409eff;
}

.author-badge {
  font-size: 12px;
  height: 20px;
  line-height: 18px;
  padding: 0 6px;
}

.meta-info {
  margin-left: auto;
  font-size: 12px;
  color: #999;
}

.floor {
  margin-right: 8px;
}

.comment-text {
  font-size: 15px;
  line-height: 1.6;
  color: #333;
  margin-bottom: 12px;
  word-break: break-all;
}

.action-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.action-left {
  display: flex;
  gap: 20px;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 14px;
  color: #909399;
  cursor: pointer;
  transition: color 0.2s;
}

.action-btn:hover {
  color: #409eff;
}

.action-btn.active {
  color: #409eff;
}

.like-btn .el-icon {
  font-size: 16px;
}

.more-btn {
  color: #909399;
  cursor: pointer;
  padding: 4px;
}

.more-btn:hover {
  color: #333;
}

.sub-comments-container {
  background: #f7f8fa;
  border-radius: 8px;
  padding: 16px;
  margin-top: 12px;
}

.more-replies {
  margin-top: 8px;
  font-size: 13px;
  color: #409eff;
  cursor: pointer;
}

.more-replies:hover {
  text-decoration: underline;
}

.inline-reply-form {
  margin: 12px 0;
  padding: 16px;
  background: #f9f9f9;
  border-radius: 8px;
}

.reply-textarea {
  margin-bottom: 8px;
}

.form-actions {
  text-align: right;
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}

.pagination-wrapper {
  margin-top: 40px;
  display: flex;
  justify-content: center;
}

.danger-text {
  color: #f56c6c;
}

.report-reasons .el-radio {
  margin-right: 0;
  width: 100%;
}

.sticky-comment-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: #fff;
  padding: 12px 24px;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
  z-index: 100;
  animation: slideUp 0.3s ease;
  display: flex;
  justify-content: center;
}

.sticky-bar-content {
  width: 100%;
  max-width: 800px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.sticky-mentioned {
  font-size: 12px;
  color: #909399;
}

.sticky-input-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.sticky-input {
  flex: 1;
}

@keyframes slideUp {
  from {
    transform: translateY(100%);
  }
  to {
    transform: translateY(0);
  }
}
</style>
