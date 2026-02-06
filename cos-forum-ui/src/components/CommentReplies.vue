<template>
  <div class="nested-reply-list">
    <div
      v-for="reply in replies"
      :key="reply.id"
      class="reply-item"
    >
      <div class="reply-content-wrapper">
        <el-avatar :src="reply.avatar" :size="28">
          {{ reply.nickname?.charAt(0) || reply.username?.charAt(0) }}
        </el-avatar>
        <div class="reply-content">
          <div class="reply-header">
            <span class="username">{{ reply.nickname || reply.username }}</span>
            <span class="time">{{ formatTime(reply.createdAt) }}</span>
          </div>
        <div class="reply-text" v-html="formatReplyContent(reply)"></div>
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
            @click="$emit('reply', reply)"
            v-if="userStore.token"
          >
            回复
          </el-button>
          <el-button
            text
            size="small"
            type="danger"
            @click="$emit('delete', reply)"
            v-if="userStore.userInfo?.id === reply.userId || userStore.userInfo?.id === postAuthorId"
          >
            删除
          </el-button>
          <el-button
            text
            size="small"
            type="warning"
            @click="$emit('report', reply)"
            v-if="userStore.token && userStore.userInfo?.id !== reply.userId"
          >
            <el-icon><Warning /></el-icon>
            举报
          </el-button>
        </div>
        </div>
      </div>
      
      <!-- 对嵌套回复的回复表单 -->
      <div v-if="replyTo === reply.id" class="reply-form">
        <el-input
          :model-value="replyContent"
          @input="handleInput"
          type="textarea"
          :rows="2"
          :placeholder="`回复 @${reply.nickname || reply.username}:`"
          maxlength="1000"
          show-word-limit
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
          <el-button size="small" @click="$emit('cancel-reply')">取消</el-button>
          <el-button size="small" type="primary" @click="$emit('submit-reply', reply)" :loading="loading">
            发布回复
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
</template>

<script setup>
import { useUserStore } from '@/stores/user'
import { CircleCheckFilled, Warning } from '@element-plus/icons-vue'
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
  margin-top: 12px;
  margin-left: 0;
  padding-left: 0;
  border-left: none;
}

/* 所有层级的回复使用相同的缩进，不进一步缩进 */
.nested-reply-list .nested-reply-list {
  margin-left: 0;
  padding-left: 0;
  border-left: none;
  margin-top: 12px;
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

.username {
  font-weight: 500;
  color: #333;
  margin-right: 8px;
}

.time {
  color: #999;
  font-size: 12px;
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
  margin-left: 0;
  padding: 12px;
  background: #f9f9f9;
  border-radius: 4px;
}

.mentioned-users {
  margin-top: 8px;
  margin-bottom: 8px;
}

.form-actions {
  margin-top: 10px;
  text-align: right;
}
</style>
