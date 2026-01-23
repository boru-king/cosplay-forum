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
            <el-avatar :src="reply.avatar" :size="32">
              {{ reply.nickname?.charAt(0) || reply.username?.charAt(0) }}
            </el-avatar>
            <div class="reply-content">
              <div class="reply-header">
                <span class="username">{{ reply.nickname || reply.username }}</span>
                <span class="time">{{ formatTime(reply.createdAt) }}</span>
              </div>
              <div class="reply-text">{{ reply.content }}</div>
              <div class="reply-actions">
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
              </div>
            </div>
          </div>
        </div>

        <!-- 回复表单 -->
        <div v-if="replyTo === comment.id" class="reply-form">
          <el-input
            v-model="replyContent"
            type="textarea"
            :rows="2"
            :placeholder="`回复 @${comment.nickname || comment.username}:`"
            maxlength="1000"
            show-word-limit
          />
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
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useUserStore } from '@/stores/user'
import { commentApi } from '@/api/comment'
import { ElMessage, ElMessageBox } from 'element-plus'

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
  // 回复输入框的@用户提示已在模板中使用extractMentions函数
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

const handleSubmitReply = async (parentComment) => {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  
  loading.value = true
  try {
    await commentApi.createComment({
      postId: props.postId,
      parentId: parentComment.id,
      content: replyContent.value.trim()
    })
    ElMessage.success('回复发布成功')
    replyTo.value = null
    replyContent.value = ''
    loadComments()
  } catch (error) {
    console.error('发布回复失败:', error)
  } finally {
    loading.value = false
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
  gap: 10px;
  margin-bottom: 12px;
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

.pagination {
  margin-top: 20px;
  justify-content: center;
}
</style>
