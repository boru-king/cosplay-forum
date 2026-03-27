<template>
  <div class="notifies-page">
    <Header />
    <div class="notifies-container">
      <div class="notifies-layout">
        <!-- Sidebar Navigation -->
        <div class="notifies-sidebar">
          <div class="sidebar-header">
            <h2><el-icon><Bell /></el-icon> 消息中心</h2>
          </div>
          <el-menu
            :default-active="activeTab"
            class="notifies-menu"
            @select="handleMenuSelect"
          >
            <el-menu-item index="all">
              <el-icon><Menu /></el-icon>
              <span>全部消息</span>
            </el-menu-item>
            <el-menu-item index="unread">
              <el-icon><Message /></el-icon>
              <div class="menu-item-content">
                <span>未读消息</span>
                <el-badge 
                  v-if="unreadCount > 0" 
                  :value="unreadCount" 
                  :max="99" 
                  class="menu-badge" 
                />
              </div>
            </el-menu-item>
          </el-menu>
        </div>

        <!-- Main Content -->
        <div class="notifies-main">
          <div class="content-header">
            <div class="header-left">
              <h3>{{ activeTab === 'unread' ? '未读消息' : '全部消息' }}</h3>
              <span class="header-count" v-if="pagination.total > 0">
                共 {{ pagination.total }} 条
              </span>
            </div>
            <div class="header-actions">
              <el-button 
                v-if="unreadCount > 0" 
                type="primary" 
                plain 
                size="default" 
                @click="markAllAsRead"
              >
                <el-icon class="mr-1"><Check /></el-icon> 全部已读
              </el-button>
              <el-button
                v-if="pagination.total > 0"
                type="danger"
                plain
                size="default"
                @click="clearAllNotifies"
              >
                清空消息
              </el-button>
            </div>
          </div>

          <div class="notification-list" v-loading="loading">
            <div v-if="notifies.length === 0" class="empty-state">
              <el-empty description="暂无消息" :image-size="120" />
            </div>

            <div 
              v-else 
              v-for="notify in notifies" 
              :key="notify.id" 
              class="notify-item" 
              :class="{ 'is-unread': notify.isRead === 0 }"
              @click="handleItemClick(notify)"
            >
              <div class="notify-icon-wrapper" :class="getNotifyTypeClass(notify.type)">
                <el-icon><component :is="getNotifyIcon(notify.type)" /></el-icon>
              </div>
              
              <div class="notify-content-wrapper">
                <div class="notify-header">
                  <span class="notify-type-tag" :class="getNotifyTypeClass(notify.type)">
                    {{ notify.typeName || '通知' }}
                  </span>
                  <span class="notify-time">{{ formatTime(notify.createdAt) }}</span>
                </div>
                
                <div class="notify-body">
                  {{ notify.content }}
                </div>
                
                <div class="notify-actions" v-if="hasActions(notify)">
                  <el-button
                    v-if="notify.refId && (notify.type === 'post_audit_pass' || notify.type === 'post_audit_reject' || notify.type === 'comment' || notify.type === 'reply' || notify.type === 'like_post' || notify.type === 'like_comment')"
                    type="primary"
                    link
                    size="small"
                    @click.stop="viewPost(notify.refId)"
                  >
                    查看详情 <el-icon><Right /></el-icon>
                  </el-button>
                  
                  <el-button
                    v-if="notify.refId && notify.type === 'follow'"
                    type="primary"
                    link
                    size="small"
                    @click.stop="viewUser(notify.refId)"
                  >
                    查看用户 <el-icon><Right /></el-icon>
                  </el-button>
                  
                  <template v-if="canAppeal(notify)">
                    <el-button
                      v-if="notify.appealStatus === null || notify.appealStatus === undefined"
                      type="warning"
                      link
                      size="small"
                      @click.stop="handleAppeal(notify)"
                    >
                      发起申诉
                    </el-button>
                    <el-tag v-else-if="notify.appealStatus === 0" type="warning" size="small">申诉处理中</el-tag>
                    <el-tag v-else-if="notify.appealStatus === 1" type="success" size="small">申诉通过</el-tag>
                    <template v-else-if="notify.appealStatus === 2">
                      <el-tag type="danger" size="small" class="mr-2">申诉驳回</el-tag>
                      <el-button type="warning" link size="small" @click.stop="handleAppeal(notify)">重新申诉</el-button>
                    </template>
                  </template>
                </div>
              </div>
              
              <div class="notify-status">
                <el-tooltip content="标记已读" placement="top" v-if="notify.isRead === 0">
                   <div class="unread-dot" @click.stop="markAsRead(notify)"></div>
                </el-tooltip>
              </div>
            </div>
          </div>

          <div class="pagination-wrapper" v-if="pagination.total > 0">
            <el-pagination
              v-model:current-page="pagination.page"
              v-model:page-size="pagination.pageSize"
              :total="pagination.total"
              :page-sizes="[10, 20, 50]"
              layout="total, prev, pager, next, sizes"
              @size-change="handleSizeChange"
              @current-change="handlePageChange"
              background
            />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Bell, Message, Menu, Check, Right, 
  ChatDotRound, Star, Warning, InfoFilled, 
  Document, CircleCheckFilled, CircleCloseFilled, User
} from '@element-plus/icons-vue'
import { notifyApi } from '@/api/notify'
import Header from '@/components/Header.vue'

const router = useRouter()
const notifies = ref([])
const loading = ref(false)
const activeTab = ref('all')
const unreadCount = ref(0)
const pagination = ref({
  page: 1,
  pageSize: 20,
  total: 0
})

const loadNotifies = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.value.page,
      pageSize: pagination.value.pageSize
    }
    if (activeTab.value === 'unread') {
      params.unreadOnly = true
    }
    
    const result = await notifyApi.getMyNotifies(params)
    notifies.value = result.records || []
    pagination.value.total = result.total || 0
    
    loadUnreadCount()
  } catch (error) {
    console.error('加载消息列表失败:', error)
    ElMessage.error('加载消息列表失败')
  } finally {
    loading.value = false
  }
}

const loadUnreadCount = async () => {
  try {
    const count = await notifyApi.getUnreadCount()
    unreadCount.value = count || 0
  } catch (error) {
    console.error('加载未读消息数失败:', error)
  }
}

const handleMenuSelect = (index) => {
  activeTab.value = index
  pagination.value.page = 1
  loadNotifies()
}

const handleSizeChange = () => {
  pagination.value.page = 1
  loadNotifies()
}

const handlePageChange = () => {
  loadNotifies()
}

const markAsRead = async (notify) => {
  try {
    await notifyApi.markAsRead(notify.id)
    notify.isRead = 1
    loadUnreadCount()
    // If we are in unread tab, we might want to reload or just let it stay until refresh
    if (activeTab.value === 'unread') {
      // Optional: remove from list immediately or keep it
      // Let's keep it but it will disappear on refresh
    }
  } catch (error) {
    console.error('标记已读失败:', error)
  }
}

const markAllAsRead = async () => {
  try {
    await notifyApi.markAllAsRead()
    ElMessage.success('已全部标记为已读')
    loadNotifies()
  } catch (error) {
    console.error('标记全部已读失败:', error)
    ElMessage.error('标记全部已读失败')
  }
}

const clearAllNotifies = async () => {
  if (!pagination.value.total) {
    return
  }
  try {
    await ElMessageBox.confirm(
      '确定要清空所有消息吗？此操作不可恢复！',
      '清空消息',
      {
        confirmButtonText: '清空',
        cancelButtonText: '取消',
        type: 'warning',
        confirmButtonClass: 'el-button--danger'
      }
    )
    await notifyApi.clearAll()
    ElMessage.success('消息已清空')
    notifies.value = []
    pagination.value.total = 0
    unreadCount.value = 0
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      console.error('清空消息失败:', error)
      ElMessage.error('清空消息失败')
    }
  }
}

const handleItemClick = (notify) => {
  if (notify.isRead === 0) {
    markAsRead(notify)
  }
}

const viewPost = (postId) => {
  router.push(`/posts/${postId}`)
}

const viewUser = (userId) => {
  router.push(`/user/${userId}`)
}

const canAppeal = (notify) => {
  return ['post_audit_reject', 'post_take_down', 'user_warn', 'user_mute', 'user_ban'].includes(notify.type)
}

const hasActions = (notify) => {
  return (notify.refId && ['post_audit_pass', 'post_audit_reject', 'comment', 'reply', 'like_post', 'like_comment', 'follow'].includes(notify.type)) || canAppeal(notify)
}

const handleAppeal = (notify) => {
  let query = {}
  
  if (['post_audit_reject', 'post_take_down'].includes(notify.type)) {
    query = {
      type: 'content',
      targetType: 'post',
      targetId: notify.refId
    }
  } else if (['user_warn', 'user_mute'].includes(notify.type)) {
    query = {
      type: 'punish',
      targetType: 'punish',
      targetId: notify.refId
    }
  } else if (notify.type === 'user_ban') {
    query = {
      type: 'account',
      targetType: 'account',
      targetId: notify.refId
    }
  }
  
  router.push({
    path: '/appeals/create',
    query: query
  })
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  
  // If less than 24 hours
  if (diff < 86400000 && now.getDate() === date.getDate()) {
    return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  }
  // If yesterday
  const yesterday = new Date(now)
  yesterday.setDate(now.getDate() - 1)
  if (yesterday.getDate() === date.getDate() && yesterday.getMonth() === date.getMonth()) {
    return '昨天 ' + date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  }
  
  return date.toLocaleString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })
}

const getNotifyIcon = (type) => {
  if (!type) return Bell
  if (type.includes('comment') || type.includes('reply')) return ChatDotRound
  if (type.includes('like') || type.includes('collect') || type.includes('favorite')) return Star
  if (type.includes('audit_pass')) return CircleCheckFilled
  if (type.includes('audit_reject') || type.includes('delete') || type.includes('take_down')) return CircleCloseFilled
  if (type.includes('warn') || type.includes('mute') || type.includes('ban')) return Warning
  if (type.includes('system')) return InfoFilled
  if (type.includes('follow')) return User
  return Bell
}

const getNotifyTypeClass = (type) => {
  if (!type) return 'type-default'
  if (type.includes('audit_pass')) return 'type-success'
  if (type.includes('audit_reject') || type.includes('delete') || type.includes('take_down') || type.includes('ban')) return 'type-danger'
  if (type.includes('warn') || type.includes('mute')) return 'type-warning'
  if (type.includes('like') || type.includes('collect')) return 'type-star'
  if (type.includes('comment') || type.includes('reply') || type.includes('follow')) return 'type-info'
  return 'type-default'
}

onMounted(() => {
  loadNotifies()
})
</script>

<style scoped>
.notifies-page {
  min-height: 100vh;
  background-color: #f0f2f5;
}

.notifies-container {
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
}

.notifies-layout {
  display: flex;
  gap: 20px;
  align-items: flex-start;
}

/* Sidebar Styles */
.notifies-sidebar {
  width: 240px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  overflow: hidden;
  position: sticky;
  top: 80px;
}

.sidebar-header {
  padding: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.sidebar-header h2 {
  margin: 0;
  font-size: 18px;
  display: flex;
  align-items: center;
  gap: 8px;
  color: #303133;
}

.notifies-menu {
  border-right: none;
  padding: 8px 0;
}

.menu-badge {
  margin-left: auto;
  margin-right: 0;
}

:deep(.el-menu-item) {
  height: 50px;
  line-height: 50px;
  margin: 4px 8px;
  border-radius: 6px;
  display: flex;
  align-items: center;
}

:deep(.el-menu-item .el-icon) {
  margin-right: 8px;
  width: 24px;
  text-align: center;
  font-size: 18px;
  vertical-align: middle;
}

.menu-item-content {
  display: flex;
  align-items: center;
  gap: 8px; /* 文字和数字之间的间距 */
}

.menu-badge {
  display: flex;
  align-items: center;
}

:deep(.el-menu-item.is-active) {
  background-color: var(--el-color-primary-light-9);
  color: var(--el-color-primary);
  font-weight: 500;
}

/* Main Content Styles */
.notifies-main {
  flex: 1;
  background: white;
  border-radius: 8px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  min-height: 600px;
  display: flex;
  flex-direction: column;
}

.content-header {
  padding: 20px;
  border-bottom: 1px solid #f0f0f0;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left h3 {
  margin: 0;
  font-size: 18px;
  color: #303133;
  display: inline-block;
  margin-right: 12px;
}

.header-count {
  font-size: 13px;
  color: #909399;
}

.notification-list {
  flex: 1;
  padding: 0;
}

.notify-item {
  display: flex;
  padding: 20px;
  border-bottom: 1px solid #f0f0f0;
  transition: all 0.3s ease;
  cursor: pointer;
  position: relative;
}

.notify-item:hover {
  background-color: #fafafa;
}

.notify-item.is-unread {
  background-color: var(--el-color-primary-light-9);
}

.notify-item:last-child {
  border-bottom: none;
}

.notify-icon-wrapper {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  flex-shrink: 0;
  font-size: 20px;
  background-color: #f4f4f5;
  color: #909399;
}

.type-success { color: #67c23a; background-color: #f0f9eb; }
.type-danger { color: #f56c6c; background-color: #fef0f0; }
.type-warning { color: #e6a23c; background-color: #fdf6ec; }
.type-star { color: #e6a23c; background-color: #fff7e6; }
.type-info { color: #409eff; background-color: #ecf5ff; }

.notify-content-wrapper {
  flex: 1;
  min-width: 0;
}

.notify-header {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
  gap: 10px;
}

.notify-type-tag {
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 4px;
  background-color: #f4f4f5;
  color: #909399;
  font-weight: 500;
}

.notify-type-tag.type-success { background-color: #f0f9eb; color: #67c23a; }
.notify-type-tag.type-danger { background-color: #fef0f0; color: #f56c6c; }
.notify-type-tag.type-warning { background-color: #fdf6ec; color: #e6a23c; }
.notify-type-tag.type-star { background-color: #fff7e6; color: #e6a23c; }
.notify-type-tag.type-info { background-color: #ecf5ff; color: #409eff; }

.notify-time {
  font-size: 12px;
  color: #909399;
}

.notify-body {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  margin-bottom: 8px;
}

.notify-actions {
  display: flex;
  gap: 12px;
  margin-top: 8px;
}

.notify-status {
  width: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.unread-dot {
  width: 10px;
  height: 10px;
  background-color: var(--el-color-danger);
  border-radius: 50%;
  cursor: pointer;
  transition: transform 0.2s;
}

.unread-dot:hover {
  transform: scale(1.2);
}

.pagination-wrapper {
  padding: 20px;
  display: flex;
  justify-content: center;
  border-top: 1px solid #f0f0f0;
}

.empty-state {
  padding: 60px 0;
  text-align: center;
}

.mr-1 { margin-right: 4px; }
.mr-2 { margin-right: 8px; }

@media (max-width: 768px) {
  .notifies-layout {
    flex-direction: column;
  }
  
  .notifies-sidebar {
    width: 100%;
    position: static;
    margin-bottom: 20px;
  }
  
  .notifies-menu {
    display: flex;
    overflow-x: auto;
  }
  
  :deep(.el-menu-item) {
    margin: 0;
    flex: 1;
    justify-content: center;
  }
  
  .notify-item {
    padding: 15px;
  }
  
  .notify-icon-wrapper {
    width: 32px;
    height: 32px;
    font-size: 16px;
    margin-right: 12px;
  }
}
</style>
