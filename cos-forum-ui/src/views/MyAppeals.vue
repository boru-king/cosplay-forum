<template>
  <div class="service-page">
    <Header />
    <div class="service-container">
      <div class="service-layout">
        <!-- Sidebar Navigation -->
        <div class="service-sidebar">
          <div class="sidebar-header">
            <h2><el-icon><Service /></el-icon> 服务中心</h2>
          </div>
          <el-menu
            :default-active="activeMenu"
            class="service-menu"
            @select="handleMenuSelect"
          >
            <el-menu-item index="/appeals/my">
              <el-icon><List /></el-icon>
              <span>我的申诉</span>
            </el-menu-item>
            <el-menu-item index="/appeals/create">
              <el-icon><EditPen /></el-icon>
              <span>提交申诉</span>
            </el-menu-item>
          </el-menu>
        </div>

        <!-- Main Content -->
        <div class="service-main">
          <div class="content-header">
            <div class="header-left">
              <h3>我的申诉记录</h3>
              <span class="header-desc">查看和管理您的申诉请求</span>
            </div>
            <div class="header-actions">
              <el-button type="primary" @click="$router.push('/appeals/create')">
                <el-icon><Plus /></el-icon> 新建申诉
              </el-button>
            </div>
          </div>

          <div class="appeals-list-wrapper" v-loading="loading">
            <div v-if="appeals.length === 0" class="empty-state">
              <el-empty description="暂无申诉记录" :image-size="120">
                <el-button type="primary" @click="$router.push('/appeals/create')">立即申诉</el-button>
              </el-empty>
            </div>

            <div v-else class="appeals-table-container">
              <el-table :data="appeals" style="width: 100%" :header-cell-style="{ background: '#f5f7fa' }">
                <el-table-column type="index" label="序号" width="60" align="center" />
                <el-table-column label="申诉类型" width="100" align="center">
                  <template #default="{ row }">
                    <el-tag :type="getAppealTypeTag(row.type)" effect="plain">
                      {{ getAppealTypeName(row.type) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="content" label="申诉内容" min-width="140">
                  <template #default="{ row }">
                    <div class="appeal-content-wrapper">
                      <div class="appeal-content-text">{{ row.content }}</div>
                      <el-button 
                        link 
                        type="primary" 
                        size="small" 
                        @click="showAppealContent(row)"
                      >
                        查看
                      </el-button>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column label="状态" width="100" align="center">
                  <template #default="{ row }">
                    <el-tag :type="getAppealStatusColor(row.status)" effect="dark" round>
                      {{ getAppealStatusName(row.status) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="处理结果" min-width="150">
                  <template #default="{ row }">
                    <span v-if="row.status === 0" class="pending-text">-</span>
                    <el-tooltip 
                      v-else-if="row.handleReason && row.handleReason.length > 10" 
                      :content="row.handleReason" 
                      placement="top"
                    >
                      <div class="handle-reason">{{ row.handleReason }}</div>
                    </el-tooltip>
                    <div v-else class="handle-reason">{{ row.handleReason || '无' }}</div>
                  </template>
                </el-table-column>
                <el-table-column prop="createdAt" label="提交时间" width="160" align="center">
                  <template #default="{ row }">
                    {{ formatTime(row.createdAt) }}
                  </template>
                </el-table-column>
              </el-table>
              
              <div class="pagination-wrapper">
                <el-pagination
                  v-model:current-page="pagination.page"
                  v-model:page-size="pagination.pageSize"
                  :total="pagination.total"
                  :page-sizes="[10, 20, 50]"
                  layout="total, prev, pager, next"
                  @size-change="handleSizeChange"
                  @current-change="handlePageChange"
                  background
                />
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 申诉内容详情弹窗 -->
    <el-dialog
      v-model="contentDialogVisible"
      title="申诉详情"
      width="500px"
      append-to-body
    >
      <div class="appeal-detail-content">
        <div class="detail-item">
          <span class="label">申诉类型：</span>
          <span class="value">{{ getAppealTypeName(currentAppeal?.type) }}</span>
        </div>
        <div class="detail-item">
          <span class="label">提交时间：</span>
          <span class="value">{{ formatTime(currentAppeal?.createdAt) }}</span>
        </div>
        <div class="detail-item">
          <span class="label">状态：</span>
          <el-tag :type="getAppealStatusColor(currentAppeal?.status)" size="small" effect="dark" round>
            {{ getAppealStatusName(currentAppeal?.status) }}
          </el-tag>
        </div>
        <div class="detail-item full-width">
          <span class="label">申诉内容：</span>
          <div class="value content-box">{{ currentAppeal?.content }}</div>
        </div>
        <div v-if="currentAppeal?.handleReason" class="detail-item full-width">
          <span class="label">处理结果：</span>
          <div class="value result-box">{{ currentAppeal?.handleReason }}</div>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="contentDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  Plus, Service, List, EditPen, 
  Warning, CircleCheckFilled, CircleCloseFilled, InfoFilled
} from '@element-plus/icons-vue'
import { appealApi } from '@/api/appeal'
import Header from '@/components/Header.vue'
import dayjs from 'dayjs'

const router = useRouter()
const route = useRoute()
const activeMenu = ref('/appeals/my')

const appeals = ref([])
const loading = ref(false)
const pagination = ref({
  page: 1,
  pageSize: 10,
  total: 0
})
const contentDialogVisible = ref(false)
const currentAppeal = ref(null)

const handleMenuSelect = (index) => {
  router.push(index)
}

const loadAppeals = async () => {
  loading.value = true
  try {
    const result = await appealApi.getMyAppeals({
      page: pagination.value.page,
      pageSize: pagination.value.pageSize
    })
    appeals.value = result.records || []
    pagination.value.total = result.total || 0
  } catch (error) {
    console.error('加载申诉列表失败:', error)
    ElMessage.error('加载申诉列表失败')
  } finally {
    loading.value = false
  }
}

const handleSizeChange = () => {
  pagination.value.page = 1
  loadAppeals()
}

const handlePageChange = () => {
  loadAppeals()
}

const showAppealContent = (row) => {
  currentAppeal.value = row
  contentDialogVisible.value = true
}

const getAppealTypeName = (type) => {
  const typeMap = {
    punish: '处罚申诉',
    post: '作品申诉',
    comment: '评论申诉',
    account: '账号申诉'
  }
  return typeMap[type] || type
}

const getAppealTypeTag = (type) => {
  const map = {
    punish: 'danger',
    post: 'primary',
    comment: 'info',
    account: 'warning'
  }
  return map[type] || ''
}

const getAppealStatusName = (status) => {
  const statusMap = {
    0: '待处理',
    1: '申诉通过',
    2: '申诉驳回'
  }
  return statusMap[status] || '未知'
}

const getAppealStatusColor = (status) => {
  const colorMap = {
    0: 'warning',
    1: 'success',
    2: 'danger'
  }
  return colorMap[status] || 'info'
}

const formatTime = (time) => {
  if (!time) return ''
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

onMounted(() => {
  loadAppeals()
})
</script>

<style scoped>
.service-page {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.service-container {
  max-width: 1200px;
  margin: 24px auto;
  padding: 0 20px;
}

.service-layout {
  display: flex;
  gap: 24px;
  align-items: flex-start;
}

/* Sidebar Styling */
.service-sidebar {
  width: 260px;
  flex: 0 0 260px;
  min-width: 260px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  overflow: hidden;
  position: sticky;
  top: 80px;
}

.sidebar-header {
  padding: 24px 20px;
  border-bottom: 1px solid #f0f2f5;
}

.sidebar-header h2 {
  margin: 0;
  font-size: 18px;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 8px;
}

.service-menu {
  border-right: none;
  padding: 8px 0;
}

:deep(.el-menu-item) {
  height: 50px;
  line-height: 50px;
  margin: 4px 12px;
  border-radius: 8px;
}

:deep(.el-menu-item.is-active) {
  background-color: var(--el-color-primary-light-9);
  color: var(--el-color-primary);
  font-weight: 600;
}

 

/* Main Content Styling */
.service-main {
  flex: 1 1 auto;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  min-height: 600px;
  padding: 24px;
}

.content-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f2f5;
}

.header-left h3 {
  margin: 0 0 8px 0;
  font-size: 20px;
  color: #303133;
}

.header-desc {
  font-size: 14px;
  color: #909399;
}

.appeals-table-container {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  overflow: hidden;
}

.appeal-content-wrapper {
  display: flex;
  align-items: center;
  gap: 8px;
}

.appeal-content-text {
  max-width: 200px; 
  font-size: 14px;
  color: #303133;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  min-width: 0;
}

.appeal-detail-content {
  padding: 10px;
}

.detail-item {
  display: flex;
  margin-bottom: 16px;
  line-height: 1.5;
  align-items: center;
}

.detail-item.full-width {
  flex-direction: column;
  align-items: flex-start;
}

.detail-item .label {
  font-weight: bold;
  width: 80px;
  flex-shrink: 0;
  color: #606266;
}

.detail-item .value {
  color: #303133;
}

.detail-item .content-box {
  background-color: #f5f7fa;
  padding: 12px;
  border-radius: 4px;
  margin-top: 8px;
  white-space: pre-wrap;
  word-break: break-all;
  width: 100%;
  max-height: 300px;
  overflow-y: auto;
  box-sizing: border-box;
}

.detail-item .result-box {
  background-color: #f0f9eb;
  padding: 12px;
  border-radius: 4px;
  margin-top: 8px;
  white-space: pre-wrap;
  word-break: break-all;
  width: 100%;
  color: #67c23a;
  box-sizing: border-box;
}

.target-info {
  font-size: 12px;
  color: #909399;
}

.handle-reason {
  color: #606266;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  width: 100%;
}

.pending-text {
  color: #909399;
  font-style: italic;
}

.pagination-wrapper {
  padding: 20px;
  display: flex;
  justify-content: flex-end;
  background: white;
}

/* Responsive */
@media (max-width: 768px) {
  .service-layout {
    flex-direction: column;
  }
  
  .service-sidebar {
    width: 100%;
    position: static;
  }
  
  .service-main {
    width: 100%;
    padding: 16px;
  }
}
</style>
