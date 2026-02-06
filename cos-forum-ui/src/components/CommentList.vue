<template>
  <div class="comment-section">
    <h3>评论 ({{ total }})</h3>
    
    <!-- 评论表单 -->
    <div class="comment-form" v-if="userStore.token">
      <el-input
        v-model="commentContent"
        type="textarea"
        :rows="3"
        placeholder="写下你的评论... 可以使用@用户名来提醒其他用户"
        maxlength="1000"
        show-word-limit
        @input="handleCommentInput"
      />
      <div v-if="mentionedUsers.length > 0" class="mentioned-users">
        <span style="color: #909399; font-size: 12px;">已@: </span>
        <el-tag
          v-for="user in mentionedUsers"
          :key="user"
          size="small"
          type="info"
          style="margin-right: 4px;"
        >
          @{{ user }}
        </el-tag>
      </div>
      <div class="form-actions">
        <el-button @click="handleCancel">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="loading">
          发布评论
        </el-button>
      </div>
    </div>
    <div v-else class="login-tip">
      <el-button type="primary" @click="$router.push('/login')">登录后评论</el-button>
    </div>

    <!-- 评论列表 -->
    <div class="comment-list" v-loading="loading">
      <div v-if="comments.length === 0 && !loading" class="empty-comments">
        暂无评论，快来抢沙发吧~
      </div>
      <div
        v-for="comment in comments"
        :key="comment.id"
        class="comment-item"
      >
        <div class="comment-main">
          <el-avatar :src="comment.avatar" :size="40">
            {{ comment.nickname?.charAt(0) || comment.username?.charAt(0) }}
          </el-avatar>
          <div class="comment-content">
            <div class="comment-header">
              <span class="username">{{ comment.nickname || comment.username }}</span>
              <span class="floor" v-if="comment.floor">#{{ comment.floor }}</span>
              <span class="time">{{ formatTime(comment.createdAt) }}</span>
            </div>
            <div class="comment-text" v-html="formatCommentContent(comment.content)"></div>
            <div class="comment-actions">
              <el-button
                text
                size="small"
                @click="handleLike(comment)"
                v-if="userStore.token"
                :type="comment.isLiked ? 'primary' : 'default'"
              >
                <el-icon><ThumbUp /></el-icon>
                {{ comment.likeCount || 0 }}
              </el-button>
              <el-button
                text
                size="small"
                @click="handleReply(comment)"
                v-if="userStore.token"
              >
                回复
              </el-button>
              <el-button
                text
                size="small"
                type="danger"
                @click="handleDelete(comment)"
                v-if="userStore.userInfo?.id === comment.userId || userStore.userInfo?.id === postAuthorId"
              >
                删除
              </el-button>
              <el-button
                text
                size="small"
                type="warning"
                @click="handleReport(comment)"
                v-if="userStore.token && userStore.userInfo?.id !== comment.userId"
              >
                <el-icon><Warning /></el-icon>
                举报
              </el-button>
            </div>
          </div>
        </div>

        <!-- 回复列表 -->
        <div v-if="comment.replies && comment.replies.length > 0" class="reply-list">
          <div
            v-for="reply in comment.replies"
            :key="reply.id"
            class="reply-item"
          >
            <div class="reply-content-wrapper">
              <el-avatar :src="reply.avatar" :size="32">
                {{ reply.nickname?.charAt(0) || reply.username?.charAt(0) }}
              </el-avatar>
              <div class="reply-content">
                <div class="reply-header">
                  <span class="username">{{ reply.nickname || reply.username }}</span>
                  <span class="time">{{ formatTime(reply.createdAt) }}</span>
                </div>
                <div class="reply-text" v-html="formatCommentContent(reply.content)"></div>
                <div class="reply-actions">
                  <el-button
                    text
                    size="small"
                    @click="handleLike(reply)"
                    v-if="userStore.token"
                    :type="reply.isLiked ? 'primary' : 'default'"
                  >
                    <el-icon><ThumbUp /></el-icon>
                    {{ reply.likeCount || 0 }}
                  </el-button>
                  <el-button
                    text
                    size="small"
                    @click="handleReply(reply)"
                    v-if="userStore.token"
                  >
                    回复
                  </el-button>
                  <el-button
                    text
                    size="small"
                    type="danger"
                    @click="handleDelete(reply)"
                    v-if="userStore.userInfo?.id === reply.userId || userStore.userInfo?.id === postAuthorId"
                  >
                    删除
                  </el-button>
                  <el-button
                    text
                    size="small"
                    type="warning"
                    @click="handleReport(reply)"
                    v-if="userStore.token && userStore.userInfo?.id !== reply.userId"
                  >
                    <el-icon><Warning /></el-icon>
                    举报
                  </el-button>
                </div>
              </div>
            </div>
            
            <!-- 对回复的回复表单 -->
            <div v-if="replyTo === reply.id" class="reply-form">
              <el-input
                v-model="replyContent"
                type="textarea"
                :rows="2"
                :placeholder="`回复 @${reply.nickname || reply.username}:`"
                maxlength="1000"
                show-word-limit
                @input="handleReplyInput"
              />
              <div v-if="mentionedUsers.length > 0" class="mentioned-users">
                <span style="color: #909399; font-size: 12px;">已@: </span>
                <el-tag
                  v-for="user in mentionedUsers"
                  :key="user"
                  size="small"
                  type="info"
                  style="margin-right: 4px;"
                >
                  @{{ user }}
                </el-tag>
              </div>
              <div class="form-actions">
                <el-button size="small" @click="handleCancelReply">取消</el-button>
                <el-button size="small" type="primary" @click="handleSubmitReply(reply)" :loading="loading">
                  发布回复
                </el-button>
              </div>
            </div>
            
            <!-- 递归显示对回复的回复 -->
            <CommentReplies
              v-if="reply.replies && reply.replies.length > 0"
              :replies="reply.replies"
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
          </div>
        </div>

        <!-- 对顶级评论的回复表单 -->
        <div v-if="replyTo === comment.id" class="reply-form">
          <el-input
            v-model="replyContent"
            type="textarea"
            :rows="2"
            :placeholder="`回复 @${comment.nickname || comment.username}:`"
            maxlength="1000"
            show-word-limit
            @input="handleReplyInput"
          />
          <div v-if="mentionedUsers.length > 0" class="mentioned-users">
            <span style="color: #909399; font-size: 12px;">已@: </span>
            <el-tag
              v-for="user in mentionedUsers"
              :key="user"
              size="small"
              type="info"
              style="margin-right: 4px;"
            >
              @{{ user }}
            </el-tag>
          </div>
          <div class="form-actions">
            <el-button size="small" @click="handleCancelReply">取消</el-button>
            <el-button size="small" type="primary" @click="handleSubmitReply(comment)" :loading="loading">
              发布回复
            </el-button>
          </div>
        </div>
      </div>

      <!-- 分页 -->
      <el-pagination
        v-if="total > pageSize"
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="total"
        layout="prev, pager, next"
        @current-change="handlePageChange"
        class="pagination"
      />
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
import { ref, watch } from 'vue'
import { useUserStore } from '@/stores/user'
import { commentApi } from '@/api/comment'
import { createReport } from '@/api/report'
import { ElMessage, ElMessageBox } from 'element-plus'
import { CircleCheckFilled, Warning } from '@element-plus/icons-vue'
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
  }
})

const userStore = useUserStore()

const comments = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const loading = ref(false)

const commentContent = ref('')
const replyTo = ref(null)
const replyContent = ref('')
const mentionedUsers = ref([])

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
    
    ElMessage.success('举报成功，我们将尽快处理')
    reportDialogVisible.value = false
    // 重新加载评论
    loadComments()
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

const loadComments = async () => {
  loading.value = true
  try {
    const result = await commentApi.getComments(props.postId, {
      page: currentPage.value,
      pageSize: pageSize.value
    })
    comments.value = result.records || []
    total.value = result.total || 0
  } catch (error) {
    console.error('加载评论失败:', error)
  } finally {
    loading.value = false
  }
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

const handlePageChange = (page) => {
  currentPage.value = page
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

// 格式化回复内容，第二层及后续层级添加"回复 @用户名"前缀
// 第一层回复（parentId存在但parentId === rootId）不添加前缀
const formatReplyContent = (reply) => {
  if (!reply) return ''
  let content = reply.content || ''
  
  // 判断是否为第一层回复：parentId存在且parentId === rootId
  const isFirstLevelReply = reply.parentId && reply.rootId && reply.parentId === reply.rootId
  
  // 只有第二层及后续层级的回复才添加"回复 @用户名"前缀
  if (!isFirstLevelReply && reply.parentId && reply.parentNickname) {
    const parentName = reply.parentNickname || reply.parentUsername || '用户'
    content = `<span style="color: #909399;">回复 <span style="color: #409EFF; font-weight: 500;">@${parentName}</span>: </span>${content}`
  } else if (!isFirstLevelReply && reply.parentId && reply.parentUsername) {
    const parentName = reply.parentUsername
    content = `<span style="color: #909399;">回复 <span style="color: #409EFF; font-weight: 500;">@${parentName}</span>: </span>${content}`
  }
  
  // 高亮@用户
  return formatCommentContent(content)
}

const emit = defineEmits(['comment-added', 'comment-deleted'])

// 监听postId变化，重新加载评论
watch(() => props.postId, () => {
  if (props.postId) {
    currentPage.value = 1
    loadComments()
  }
}, { immediate: true })
</script>

<style scoped>
.comment-section {
  margin-top: 30px;
}

.comment-section h3 {
  margin-bottom: 20px;
  font-size: 18px;
  color: #333;
}

.comment-form {
  margin-bottom: 30px;
  padding: 20px;
  background: #f9f9f9;
  border-radius: 8px;
}

.form-actions {
  margin-top: 10px;
  text-align: right;
}

.login-tip {
  margin-bottom: 30px;
  text-align: center;
  padding: 20px;
  background: #f9f9f9;
  border-radius: 8px;
}

.empty-comments {
  text-align: center;
  padding: 40px;
  color: #999;
}

.comment-item {
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #eee;
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-main {
  display: flex;
  gap: 12px;
}

.comment-content {
  flex: 1;
}

.comment-header {
  margin-bottom: 8px;
  font-size: 14px;
}

.username {
  font-weight: 500;
  color: #333;
  margin-right: 8px;
}

.floor {
  color: #999;
  margin-right: 8px;
}

.time {
  color: #999;
  font-size: 12px;
}

.comment-text {
  margin-bottom: 8px;
  line-height: 1.6;
  color: #666;
}

.comment-actions {
  display: flex;
  gap: 10px;
}

.reply-list {
  margin-top: 16px;
  margin-left: 52px;
  padding-left: 16px;
  border-left: 2px solid #eee;
}

.reply-item {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 12px;
}

.reply-item > .reply-content-wrapper {
  display: flex;
  gap: 10px;
}

.reply-content {
  flex: 1;
}

.reply-header {
  margin-bottom: 4px;
  font-size: 13px;
}

.reply-text {
  color: #666;
  font-size: 14px;
  line-height: 1.5;
}

.reply-actions {
  margin-top: 4px;
}

.reply-form {
  margin-top: 12px;
  margin-left: 52px;
  padding: 12px;
  background: #f9f9f9;
  border-radius: 4px;
}

.mentioned-users {
  margin-top: 8px;
  margin-bottom: 8px;
}

.pagination {
  margin-top: 20px;
  justify-content: center;
}
</style>
