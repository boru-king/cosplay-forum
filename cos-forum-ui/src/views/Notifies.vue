<template>
  <div class="notifies-page">
    <Header />
    <div class="container">
      <el-card>
        <template #header>
          <div class="card-header">
            <h2>我的消息</h2>
            <el-button type="primary" @click="markAllAsRead" :disabled="unreadCount === 0">
              全部标记为已读
            </el-button>
          </div>
        </template>
        <el-tabs v-model="activeTab" @tab-change="handleTabChange">
          <el-tab-pane label="全部" name="all" />
          <el-tab-pane label="未读" name="unread">
            <el-badge :value="unreadCount" class="tab-badge" />
          </el-tab-pane>
        </el-tabs>
        <el-table :data="notifies" v-loading="loading" stripe>
          <el-table-column width="50">
            <template #default="{ row }">
              <el-badge v-if="row.isRead === 0" is-dot />
            </template>
          </el-table-column>
          <el-table-column prop="typeName" label="类型" width="120" />
          <el-table-column prop="content" label="内容" min-width="300" />
          <el-table-column prop="createdAt" label="时间" width="180">
            <template #default="{ row }">
              {{ formatTime(row.createdAt) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button
                v-if="row.isRead === 0"
                type="text"
                size="small"
                @click="markAsRead(row)"
              >
                标记已读
              </el-button>
              <el-button
                v-if="row.refId && (row.type === 'post_audit_pass' || row.type === 'post_audit_reject')"
                type="text"
                size="small"
                @click="viewPost(row.refId)"
              >
                查看作品
              </el-button>
              <el-button
                v-if="row.refId && row.type === 'comment'"
                type="text"
                size="small"
                @click="viewPost(row.refId)"
              >
                查看评论
              </el-button>
              <template v-if="canAppeal(row)">
                <el-button
                  v-if="row.appealStatus === null || row.appealStatus === undefined"
                  type="warning"
                  text
                  size="small"
                  @click="handleAppeal(row)"
                >
                  申诉
                </el-button>
                <el-tag v-else-if="row.appealStatus === 0" type="warning" size="small">申诉处理中</el-tag>
                <el-tag v-else-if="row.appealStatus === 1" type="success" size="small">申诉通过</el-tag>
                <template v-else-if="row.appealStatus === 2">
                  <el-tag type="danger" size="small" style="margin-right: 5px">申诉驳回</el-tag>
                  <el-button type="warning" text size="small" @click="handleAppeal(row)">重新申诉</el-button>
                </template>
              </template>
            </template>
          </el-table-column>
        </el-table>
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
          style="margin-top: 20px"
        />
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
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
    // 如果选择未读标签，只获取未读消息
    if (activeTab.value === 'unread') {
      params.unreadOnly = true
    }
    
    const result = await notifyApi.getMyNotifies(params)
    notifies.value = result.records || []
    pagination.value.total = result.total || 0
    
    // 更新未读数量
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

const handleTabChange = () => {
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
    ElMessage.success('已标记为已读')
  } catch (error) {
    console.error('标记已读失败:', error)
    ElMessage.error('标记已读失败')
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

const viewPost = (postId) => {
  router.push(`/posts/${postId}`)
}

const canAppeal = (notify) => {
  // 可以申诉的通知类型：作品审核驳回、作品下架、作品删除、用户警告、用户禁言、用户封禁
  return ['post_audit_reject', 'post_take_down', 'post_delete', 'user_warn', 'user_mute', 'user_ban'].includes(notify.type)
}

const handleAppeal = (notify) => {
  // 根据通知类型自动填充申诉表单
  let query = {}
  
  if (notify.type === 'post_audit_reject' || notify.type === 'post_take_down' || notify.type === 'post_delete') {
    // 作品相关申诉
    query = {
      type: 'content',
      targetType: 'post',
      targetId: notify.refId
    }
  } else if (notify.type === 'user_warn' || notify.type === 'user_mute') {
    // 处罚相关申诉
    query = {
      type: 'punish',
      targetType: 'punish',
      targetId: notify.refId // 这里应该是处罚ID
    }
  } else if (notify.type === 'user_ban') {
    // 账号封禁申诉
    query = {
      type: 'account',
      targetType: 'account',
      targetId: notify.refId // 这里应该是处罚ID（封禁记录ID）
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
  return date.toLocaleString('zh-CN')
}

onMounted(() => {
  loadNotifies()
})
</script>

<style scoped>
.notifies-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.container {
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
}

.tab-badge {
  margin-left: 8px;
}
</style>
