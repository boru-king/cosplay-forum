<template>
  <div class="admin-dashboard">
    <Header />
    <div class="container">
      <el-card>
        <template #header>
          <h2>数据统计</h2>
        </template>
        <div class="statistics">
          <el-row :gutter="20">
            <el-col :span="6">
              <el-statistic title="总用户数" :value="statistics.totalUsers">
                <template #prefix>
                  <el-icon><User /></el-icon>
                </template>
              </el-statistic>
            </el-col>
            <el-col :span="6">
              <el-statistic title="活跃用户" :value="statistics.activeUsers">
                <template #prefix>
                  <el-icon><UserFilled /></el-icon>
                </template>
                <template #suffix>（30天）</template>
              </el-statistic>
            </el-col>
            <el-col :span="6">
              <el-statistic title="今日新增" :value="statistics.newUsersToday">
                <template #prefix>
                  <el-icon><User /></el-icon>
                </template>
              </el-statistic>
            </el-col>
            <el-col :span="6">
              <el-statistic title="总作品数" :value="statistics.totalPosts">
                <template #prefix>
                  <el-icon><Document /></el-icon>
                </template>
              </el-statistic>
            </el-col>
          </el-row>
          <el-row :gutter="20" style="margin-top: 20px">
            <el-col :span="6">
              <el-statistic title="已发布" :value="statistics.publishedPosts">
                <template #prefix>
                  <el-icon><Check /></el-icon>
                </template>
              </el-statistic>
            </el-col>
            <el-col :span="6">
              <el-statistic title="待审核" :value="statistics.pendingPosts" type="warning">
                <template #prefix>
                  <el-icon><Clock /></el-icon>
                </template>
              </el-statistic>
            </el-col>
            <el-col :span="6">
              <el-statistic title="已驳回" :value="statistics.rejectedPosts" type="danger">
                <template #prefix>
                  <el-icon><Close /></el-icon>
                </template>
              </el-statistic>
            </el-col>
            <el-col :span="6">
              <el-statistic title="总浏览量" :value="statistics.totalViews">
                <template #prefix>
                  <el-icon><View /></el-icon>
                </template>
              </el-statistic>
            </el-col>
          </el-row>
          <el-row :gutter="20" style="margin-top: 20px">
            <el-col :span="6">
              <el-statistic title="总点赞数" :value="statistics.totalLikes">
                <template #prefix>
                  <el-icon><Goods /></el-icon>
                </template>
              </el-statistic>
            </el-col>
            <el-col :span="6">
              <el-statistic title="总收藏数" :value="statistics.totalFavorites">
                <template #prefix>
                  <el-icon><Star /></el-icon>
                </template>
              </el-statistic>
            </el-col>
            <el-col :span="6">
              <el-statistic title="总评论数" :value="statistics.totalComments">
                <template #prefix>
                  <el-icon><ChatDotRound /></el-icon>
                </template>
              </el-statistic>
            </el-col>
          </el-row>
        </div>
      </el-card>

      <el-card style="margin-top: 20px" v-if="statistics.hotTags && statistics.hotTags.length > 0">
        <template #header>
          <h2>热门标签分析</h2>
        </template>
        <div class="hot-tags">
          <el-table :data="statistics.hotTags" stripe>
            <el-table-column prop="name" label="标签名称" width="200" />
            <el-table-column prop="type" label="类型" width="120">
              <template #default="{ row }">
                <el-tag :type="getTagTypeColor(row.type)">
                  {{ getTagTypeName(row.type) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="hotScore" label="热度值" width="120" sortable />
            <el-table-column prop="usageCount" label="使用次数" width="120" sortable />
          </el-table>
        </div>
      </el-card>

      <el-card style="margin-top: 20px">
        <template #header>
          <div class="card-header">
            <h2>待审核作品</h2>
            <el-button type="primary" @click="loadPendingPosts">刷新</el-button>
          </div>
        </template>
        <el-table :data="pendingPosts" v-loading="loading" stripe>
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="title" label="标题" min-width="200" />
          <el-table-column prop="authorName" label="作者" width="120" />
          <el-table-column prop="createdAt" label="发布时间" width="180">
            <template #default="{ row }">
              {{ formatTime(row.createdAt) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button type="success" size="small" @click="handleApprove(row)">
                通过
              </el-button>
              <el-button type="danger" size="small" @click="handleReject(row)">
                驳回
              </el-button>
              <el-button type="warning" size="small" @click="handleDelete(row)">
                删除
              </el-button>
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

    <!-- 驳回对话框 -->
    <el-dialog v-model="rejectDialog.visible" title="驳回作品" width="500px">
      <el-form :model="rejectDialog.form">
        <el-form-item label="驳回原因">
          <el-input
            v-model="rejectDialog.form.reason"
            type="textarea"
            :rows="4"
            placeholder="请输入驳回原因"
            maxlength="255"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectDialog.visible = false">取消</el-button>
        <el-button type="danger" @click="confirmReject">确定驳回</el-button>
      </template>
    </el-dialog>

    <!-- 申诉驳回对话框 -->
    <el-dialog v-model="appealRejectDialog.visible" title="驳回申诉" width="500px">
      <el-form :model="appealRejectDialog">
        <el-form-item label="驳回原因">
          <el-input
            v-model="appealRejectDialog.reason"
            type="textarea"
            :rows="4"
            placeholder="请输入驳回原因"
            maxlength="255"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="appealRejectDialog.visible = false">取消</el-button>
        <el-button type="danger" @click="confirmRejectAppeal">确定驳回</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  User, UserFilled, Document, Check, Clock, Close,
  View, Goods, Star, ChatDotRound
} from '@element-plus/icons-vue'
import { adminApi } from '@/api/admin'
import Header from '@/components/Header.vue'

const statistics = ref({
  totalUsers: 0,
  activeUsers: 0,
  newUsersToday: 0,
  totalPosts: 0,
  publishedPosts: 0,
  pendingPosts: 0,
  rejectedPosts: 0,
  totalLikes: 0,
  totalFavorites: 0,
  totalComments: 0,
  totalViews: 0,
  hotTags: []
})

const pendingPosts = ref([])
const loading = ref(false)
const pagination = ref({
  page: 1,
  pageSize: 10,
  total: 0
})

const rejectDialog = ref({
  visible: false,
  form: {
    postId: null,
    reason: ''
  }
})

const appeals = ref([])
const appealLoading = ref(false)
const appealFilter = ref(null)
const appealPagination = ref({
  page: 1,
  pageSize: 10,
  total: 0
})
const appealRejectDialog = ref({
  visible: false,
  appealId: null,
  reason: ''
})

const loadStatistics = async () => {
  try {
    statistics.value = await adminApi.getStatistics()
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

const loadPendingPosts = async () => {
  loading.value = true
  try {
    const result = await adminApi.getPendingPosts({
      page: pagination.value.page,
      pageSize: pagination.value.pageSize
    })
    pendingPosts.value = result.records || []
    pagination.value.total = result.total || 0
  } catch (error) {
    console.error('加载待审核作品失败:', error)
    ElMessage.error('加载待审核作品失败')
  } finally {
    loading.value = false
  }
}

const handleApprove = async (post) => {
  try {
    await ElMessageBox.confirm('确定要通过该作品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    })
    
    await adminApi.auditPost(post.id, {
      auditStatus: 1 // 通过
    })
    ElMessage.success('审核通过')
    loadPendingPosts()
    loadStatistics()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('审核失败:', error)
      ElMessage.error('审核失败')
    }
  }
}

const handleReject = (post) => {
  rejectDialog.value.postId = post.id
  rejectDialog.value.form.reason = ''
  rejectDialog.value.visible = true
}

const confirmReject = async () => {
  if (!rejectDialog.value.form.reason.trim()) {
    ElMessage.warning('请输入驳回原因')
    return
  }

  try {
    await adminApi.auditPost(rejectDialog.value.postId, {
      auditStatus: 2, // 驳回
      auditReason: rejectDialog.value.form.reason.trim()
    })
    ElMessage.success('已驳回')
    rejectDialog.value.visible = false
    loadPendingPosts()
    loadStatistics()
  } catch (error) {
    console.error('驳回失败:', error)
    ElMessage.error('驳回失败')
  }
}

const handleDelete = async (post) => {
  try {
    await ElMessageBox.confirm('确定要删除该作品吗？删除后无法恢复！', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await adminApi.deleteViolationPost(post.id)
    ElMessage.success('删除成功')
    loadPendingPosts()
    loadStatistics()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

const handleSizeChange = () => {
  pagination.value.page = 1
  loadPendingPosts()
}

const handlePageChange = () => {
  loadPendingPosts()
}

const loadAppeals = async () => {
  appealLoading.value = true
  try {
    const params = {
      page: appealPagination.value.page,
      pageSize: appealPagination.value.pageSize
    }
    if (appealFilter.value !== null) {
      params.status = appealFilter.value
    }
    
    const result = await adminApi.getAllAppeals(params)
    appeals.value = result.records || []
    appealPagination.value.total = result.total || 0
  } catch (error) {
    console.error('加载申诉列表失败:', error)
    ElMessage.error('加载申诉列表失败')
  } finally {
    appealLoading.value = false
  }
}

const handleAppealFilterChange = () => {
  appealPagination.value.page = 1
  loadAppeals()
}

const handleAppealSizeChange = () => {
  appealPagination.value.page = 1
  loadAppeals()
}

const handleAppealPageChange = () => {
  loadAppeals()
}

const handleApproveAppeal = async (appeal) => {
  try {
    await ElMessageBox.confirm('确定要通过该申诉吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    })
    
    await adminApi.handleAppeal(appeal.id, {
      status: 1, // 通过
      handleReason: '申诉通过'
    })
    ElMessage.success('申诉已通过')
    loadAppeals()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('处理申诉失败:', error)
      ElMessage.error('处理申诉失败')
    }
  }
}

const handleRejectAppeal = (appeal) => {
  appealRejectDialog.value.appealId = appeal.id
  appealRejectDialog.value.reason = ''
  appealRejectDialog.value.visible = true
}

const confirmRejectAppeal = async () => {
  if (!appealRejectDialog.value.reason.trim()) {
    ElMessage.warning('请输入驳回原因')
    return
  }

  try {
    await adminApi.handleAppeal(appealRejectDialog.value.appealId, {
      status: 2, // 驳回
      handleReason: appealRejectDialog.value.reason.trim()
    })
    ElMessage.success('申诉已驳回')
    appealRejectDialog.value.visible = false
    loadAppeals()
  } catch (error) {
    console.error('处理申诉失败:', error)
    ElMessage.error('处理申诉失败')
  }
}

const getAppealTypeName = (type) => {
  const typeMap = {
    punish: '处罚申诉',
    content: '内容申诉',
    account: '账号申诉'
  }
  return typeMap[type] || type
}

const getAppealStatusName = (status) => {
  const statusMap = {
    0: '待处理',
    1: '已通过',
    2: '已驳回'
  }
  return statusMap[status] || '未知'
}

const getAppealStatusColor = (status) => {
  const colorMap = {
    0: 'warning',
    1: 'success',
    2: 'danger'
  }
  return colorMap[status] || ''
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleString('zh-CN')
}

const getTagTypeName = (type) => {
  const typeMap = {
    role: '角色',
    series: '番剧',
    style: '风格',
    custom: '自定义'
  }
  return typeMap[type] || type
}

const getTagTypeColor = (type) => {
  const colorMap = {
    role: 'success',
    series: 'warning',
    style: 'info',
    custom: ''
  }
  return colorMap[type] || ''
}

onMounted(() => {
  loadStatistics()
  loadPendingPosts()
  loadAppeals()
})
</script>

<style scoped>
.admin-dashboard {
  min-height: 100vh;
}

.container {
  max-width: 1400px;
  margin: 20px auto;
  padding: 0 20px;
}

.statistics {
  padding: 20px 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
}
</style>
