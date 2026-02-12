<template>
  <div class="nested-reply-list">
    <div
      v-for="reply in replies"
      :key="reply.id"
      class="reply-item"
    >
      <div class="reply-main-row">
        <div class="reply-avatar-col">
          <el-avatar :src="reply.avatar" :size="24" class="reply-avatar">
            {{ reply.nickname?.charAt(0) || reply.username?.charAt(0) }}
          </el-avatar>
        </div>
        
        <div class="reply-content-col">
          <div class="reply-info">
            <span class="reply-username" :class="{ 'is-author': reply.userId === postAuthorId }">
              {{ reply.nickname || reply.username }}
            </span>
            <span v-if="reply.userId === postAuthorId" class="author-tag">楼主</span>
            <span class="reply-time">{{ formatTime(reply.createdAt) }}</span>
          </div>

          <div class="reply-text" v-html="formatReplyContent(reply)"></div>

          <div class="reply-actions">
            <span 
              class="action-btn" 
              :class="{ active: reply.isLiked }"
              @click="handleLike(reply)"
            >
              <el-icon><ThumbUp /></el-icon>
              {{ reply.likeCount || '赞' }}
            </span>
            <span class="action-btn" @click="$emit('reply', reply)">
              回复
            </span>
            
            <!-- 更多操作下拉菜单 -->
            <el-dropdown trigger="click" size="small" v-if="userStore.token">
              <span class="action-btn more-btn">
                <el-icon><MoreFilled /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item 
                    v-if="userStore.userInfo?.id === reply.userId || userStore.userInfo?.id === postAuthorId"
                    @click="$emit('delete', reply)"
                    class="danger-text"
                  >
                    删除
                  </el-dropdown-item>
                  <el-dropdown-item 
                    v-if="userStore.userInfo?.id !== reply.userId"
                    @click="$emit('report', reply)"
                  >
                    举报
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>

          <!-- 回复表单 -->
          <div v-if="replyTo === reply.id" class="inline-reply-form">
            <el-input
              :model-value="replyContent"
              @input="handleInput"
              type="textarea"
              :rows="2"
              :placeholder="`回复 @${reply.nickname || reply.username}:`"
              class="reply-textarea"
            />
            <div class="form-actions">
              <el-button size="small" @click="$emit('cancel-reply')">取消</el-button>
              <el-button size="small" type="primary" @click="$emit('submit-reply', reply)" :loading="loading">
                发布
              </el-button>
            </div>
          </div>

          <!-- 递归显示更深层的回复 -->
          <CommentReplies
            v-if="reply.replies && reply.replies.length > 0"
            :replies="reply.replies"
            :reply-to="replyTo"
            :reply-content="replyContent"
            :mentioned-users="mentionedUsers"
            :post-author-id="postAuthorId"
            :loading="loading"
            @reply="$emit('reply', $event)"
            @submit-reply="$emit('submit-reply', $event)"
            @cancel-reply="$emit('cancel-reply')"
            @delete="$emit('delete', $event)"
            @like="$emit('like', $event)"
            @report="$emit('report', $event)"
            @update:reply-content="$emit('update:reply-content', $event)"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useUserStore } from '@/stores/user'
import { CircleCheckFilled, Warning, MoreFilled } from '@element-plus/icons-vue'
import ThumbUp from './ThumbUp.vue'

const props = defineProps({
  replies: {
    type: Array,
    required: true
  },
  replyTo: {
    type: Number,
    default: null
  },
  replyContent: {
    type: String,
    default: ''
  },
  mentionedUsers: {
    type: Array,
    default: () => []
  },
  postAuthorId: {
    type: Number,
    default: null
  },
  loading: {
    type: Boolean,
    default: false
  }
})

const userStore = useUserStore()

const emit = defineEmits(['reply', 'submit-reply', 'cancel-reply', 'delete', 'like', 'reply-input', 'update:reply-content', 'report'])

const handleInput = (value) => {
  emit('update:reply-content', value)
}

const handleLike = (reply) => {
  // 直接通知父组件处理点赞，让父组件统一调用API和更新状态
  emit('like', reply)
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

const formatCommentContent = (content) => {
  if (!content) return ''
  return content.replace(/@([\w\u4e00-\u9fa5]+)/g, '<span style="color: #409EFF; font-weight: 500;">@$1</span>')
}

// 格式化回复内容，如果是回复则添加"回复 @用户名"前缀
const formatReplyContent = (reply) => {
  if (!reply) return ''
  let content = reply.content || ''
  
  // 第一层回复（parentId === rootId）不添加前缀，第二层及后续层级添加前缀
  if (reply.parentId && reply.parentId !== reply.rootId) {
    // 不是第一层回复，添加"回复 @用户名"前缀
    if (reply.parentNickname) {
      const parentName = reply.parentNickname || reply.parentUsername || '用户'
      content = `<span style="color: #909399;">回复 <span style="color: #409EFF; font-weight: 500;">@${parentName}</span>: </span>${content}`
    } else if (reply.parentUsername) {
      const parentName = reply.parentUsername
      content = `<span style="color: #909399;">回复 <span style="color: #409EFF; font-weight: 500;">@${parentName}</span>: </span>${content}`
    }
  }
  
  // 高亮@用户
  return formatCommentContent(content)
}

</script>

<style scoped>
.nested-reply-list {
  width: 100%;
}

.reply-item {
  margin-bottom: 16px;
}

.reply-item:last-child {
  margin-bottom: 0;
}

.reply-main-row {
  display: flex;
  gap: 12px;
}

.reply-avatar-col {
  flex-shrink: 0;
  padding-top: 2px;
}

.reply-content-col {
  flex-grow: 1;
  min-width: 0;
}

.reply-info {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
  line-height: 1.2;
}

.reply-username {
  font-size: 13px;
  font-weight: 600;
  color: #333;
  cursor: pointer;
}

.reply-username:hover {
  color: #409eff;
}

.author-tag {
  font-size: 10px;
  background-color: #f56c6c;
  color: #fff;
  padding: 0 4px;
  border-radius: 2px;
  line-height: 16px;
  height: 16px;
}

.reply-time {
  font-size: 12px;
  color: #999;
  margin-left: auto;
}

.reply-text {
  font-size: 14px;
  color: #333;
  line-height: 1.5;
  margin-bottom: 6px;
  word-break: break-all;
}

.reply-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.action-btn {
  font-size: 12px;
  color: #909399;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 4px;
  transition: color 0.2s;
}

.action-btn:hover {
  color: #409eff;
}

.action-btn.active {
  color: #409eff;
}

.inline-reply-form {
  margin-top: 8px;
  padding: 12px;
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 6px;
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

.danger-text {
  color: #f56c6c;
}
</style>
