<template>
  <div class="my-appeals">
    <Header />
    <div class="container">
      <el-card>
        <template #header>
          <div class="card-header">
            <h2>我的申诉</h2>
            <el-button type="primary" @click="$router.push('/appeals/create')">
              <el-icon><Plus /></el-icon>
              提交申诉
            </el-button>
          </div>
        </template>
        <el-table :data="appeals" v-loading="loading" stripe>
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="type" label="申诉类型" width="120">
            <template #default="{ row }">
              {{ getAppealTypeName(row.type) }}
            </template>
          </el-table-column>
          <el-table-column prop="targetType" label="申诉目标" width="120">
            <template #default="{ row }">
              {{ getTargetTypeName(row.targetType) }}
            </template>
          </el-table-column>
          <el-table-column prop="targetId" label="目标ID" width="100" />
          <el-table-column prop="reason" label="申诉原因" min-width="150" show-overflow-tooltip />
          <el-table-column prop="content" label="申诉内容" min-width="200" show-overflow-tooltip />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getAppealStatusColor(row.status)">
                {{ getAppealStatusName(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="handleReason" label="处理结果" min-width="150" show-overflow-tooltip />
          <el-table-column prop="createdAt" label="提交时间" width="180">
            <template #default="{ row }">
              {{ formatTime(row.createdAt) }}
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
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { appealApi } from '@/api/appeal'
import Header from '@/components/Header.vue'

const router = useRouter()
const appeals = ref([])
const loading = ref(false)
const pagination = ref({
  page: 1,
  pageSize: 10,
  total: 0
})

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

const getAppealTypeName = (type) => {
  const typeMap = {
    punish: '处罚申诉',
    content: '内容申诉',
    account: '账号申诉'
  }
  return typeMap[type] || type
}

const getTargetTypeName = (type) => {
  const typeMap = {
    post: '作品',
    comment: '评论',
    punish: '处罚',
    account: '账号'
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

onMounted(() => {
  loadAppeals()
})
</script>

<style scoped>
.my-appeals {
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
</style>
