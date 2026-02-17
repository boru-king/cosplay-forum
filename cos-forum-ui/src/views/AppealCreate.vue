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
          
          <div class="sidebar-footer">
            <div class="footer-item">
              <el-icon><QuestionFilled /></el-icon>
              <span>常见问题</span>
            </div>
          </div>
        </div>

        <!-- Main Content -->
        <div class="service-main">
          <div class="content-header">
            <div class="header-left">
              <h3>提交申诉</h3>
              <span class="header-desc">请填写详细信息以便管理员处理您的请求</span>
            </div>
          </div>

          <div class="appeal-form-wrapper">
            <el-form :model="form" :rules="rules" ref="formRef" label-width="120px" class="appeal-form">
              <el-form-item label="申诉类型" prop="type">
                <el-radio-group v-model="form.type" @change="handleTypeChange">
                  <el-radio-button label="post">作品申诉</el-radio-button>
                  <el-radio-button label="comment">评论申诉</el-radio-button>
                  <el-radio-button label="punish">处罚申诉</el-radio-button>
                  <el-radio-button label="account">账号申诉</el-radio-button>
                </el-radio-group>
              </el-form-item>
              
              <!-- 作品选择 -->
              <el-form-item 
                v-if="form.type === 'post'" 
                label="选择作品" 
                prop="targetId"
              >
                <el-select
                  v-model="form.targetId"
                  placeholder="请选择要申诉的作品"
                  filterable
                  style="width: 100%"
                  :loading="loadingPosts"
                  no-data-text="暂无被驳回或下架的作品"
                >
                  <el-option
                    v-for="post in rejectedPosts"
                    :key="post.id"
                    :label="`${post.title} (ID: ${post.id})`"
                    :value="post.id"
                  >
                    <div class="select-option-item">
                      <div class="option-title">{{ post.title }}</div>
                      <div class="option-meta">
                        ID: {{ post.id }} | 
                        状态: {{ getPostStatusText(post.auditStatus) }}
                        <span v-if="post.auditReason" class="option-reason"> | 原因: {{ post.auditReason }}</span>
                      </div>
                    </div>
                  </el-option>
                </el-select>
                <div class="form-tip">
                  <el-icon><InfoFilled /></el-icon> 仅显示您被驳回或下架的作品
                </div>
              </el-form-item>
              
              <!-- 评论选择 -->
              <el-form-item 
                v-if="form.type === 'comment'" 
                label="选择评论" 
                prop="targetId"
              >
                <el-select
                  v-model="form.targetId"
                  placeholder="请选择要申诉的评论"
                  filterable
                  style="width: 100%"
                  :loading="loadingComments"
                  no-data-text="暂无被删除或隐藏的评论"
                >
                  <el-option
                    v-for="comment in appealableComments"
                    :key="comment.id"
                    :label="`评论ID: ${comment.id} - ${comment.content ? comment.content.substring(0, 20) : ''}...`"
                    :value="comment.id"
                  >
                    <div class="select-option-item">
                      <div class="option-meta">
                        ID: {{ comment.id }} | 
                        时间: {{ formatTime(comment.createdAt) }}
                      </div>
                      <div class="option-content truncate-text">{{ comment.content }}</div>
                    </div>
                  </el-option>
                </el-select>
                <div class="form-tip">
                  <el-icon><InfoFilled /></el-icon> 仅显示您被删除或隐藏的评论
                </div>
              </el-form-item>
              
              <!-- 处罚记录选择 -->
              <el-form-item 
                v-if="form.type === 'punish'" 
                label="选择处罚记录" 
                prop="targetId"
              >
                <el-select
                  v-model="form.targetId"
                  placeholder="请选择要申诉的处罚记录"
                  style="width: 100%"
                  :loading="loadingPunishments"
                  no-data-text="暂无处罚记录"
                >
                  <el-option
                    v-for="punish in punishments"
                    :key="punish.id"
                    :label="`${punish.reason} (ID: ${punish.id})`"
                    :value="punish.id"
                  >
                    <div class="select-option-item">
                      <div class="option-title">{{ punish.reason }}</div>
                      <div class="option-meta">
                        ID: {{ punish.id }} | 
                        时间: {{ formatTime(punish.createdAt) }}
                      </div>
                    </div>
                  </el-option>
                </el-select>
              </el-form-item>
              
              <el-form-item label="申诉理由" prop="content">
                <el-input
                  v-model="form.content"
                  type="textarea"
                  :rows="6"
                  placeholder="请详细描述申诉情况，包括相关事实和理由..."
                  maxlength="500"
                  show-word-limit
                />
              </el-form-item>
              
              <el-form-item>
                <el-button type="primary" @click="handleSubmit" :loading="loading" size="large" class="submit-btn">
                  提交申诉
                </el-button>
                <el-button @click="$router.push('/appeals/my')" size="large">取消</el-button>
              </el-form-item>
            </el-form>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  Service, List, EditPen, QuestionFilled, InfoFilled
} from '@element-plus/icons-vue'
import { appealApi } from '@/api/appeal'
import Header from '@/components/Header.vue'
import dayjs from 'dayjs'

const router = useRouter()
const activeMenu = ref('/appeals/create')
const formRef = ref()
const loading = ref(false)

// Data sources
const rejectedPosts = ref([])
const appealableComments = ref([])
const punishments = ref([])
const loadingPosts = ref(false)
const loadingComments = ref(false)
const loadingPunishments = ref(false)

const form = reactive({
  type: 'post',
  targetId: null,
  content: ''
})

const rules = {
  type: [{ required: true, message: '请选择申诉类型', trigger: 'change' }],
  targetId: [{ required: true, message: '请选择申诉对象', trigger: 'change' }],
  content: [{ required: true, message: '请输入申诉理由', trigger: 'blur' }]
}

const handleMenuSelect = (index) => {
  router.push(index)
}

const handleTypeChange = () => {
  form.targetId = null
  // Load data based on type
  if (form.type === 'post') {
    loadRejectedPosts()
  } else if (form.type === 'comment') {
    loadAppealableComments()
  } else if (form.type === 'punish') {
    loadPunishments()
  }
}

const loadRejectedPosts = async () => {
  loadingPosts.value = true
  try {
    const res = await appealApi.getRejectedPosts()
    rejectedPosts.value = res || []
  } catch (error) {
    console.error('获取作品失败', error)
  } finally {
    loadingPosts.value = false
  }
}

const loadAppealableComments = async () => {
  loadingComments.value = true
  try {
    const res = await appealApi.getAppealableComments()
    appealableComments.value = res || []
  } catch (error) {
    console.error('获取评论失败', error)
  } finally {
    loadingComments.value = false
  }
}

const loadPunishments = async () => {
  loadingPunishments.value = true
  try {
    const res = await appealApi.getPunishments()
    punishments.value = res || []
  } catch (error) {
    console.error('获取处罚记录失败', error)
  } finally {
    loadingPunishments.value = false
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate()
  
  loading.value = true
  try {
    await appealApi.createAppeal(form)
    ElMessage.success('申诉提交成功')
    router.push('/appeals/my')
  } catch (error) {
    console.error('提交申诉失败:', error)
    ElMessage.error(error.response?.data?.message || '提交申诉失败')
  } finally {
    loading.value = false
  }
}

const getPostStatusText = (status) => {
  const statusMap = {
    0: '审核中',
    1: '已发布',
    2: '已驳回',
    3: '已下架'
  }
  return statusMap[status] || '未知'
}

const formatTime = (time) => {
  if (!time) return ''
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

onMounted(() => {
  // Initial load
  loadRejectedPosts()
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

/* Sidebar Styling (Same as MyAppeals.vue) */
.service-sidebar {
  width: 260px;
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

.sidebar-footer {
  margin-top: 20px;
  padding: 20px;
  border-top: 1px solid #f0f2f5;
  color: #909399;
  font-size: 14px;
}

.footer-item {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  transition: color 0.3s;
}

.footer-item:hover {
  color: var(--el-color-primary);
}

/* Main Content Styling */
.service-main {
  flex: 1;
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

.appeal-form-wrapper {
  max-width: 800px;
}

.appeal-form {
  margin-top: 20px;
}

.select-option-item {
  padding: 4px 0;
}

.option-title {
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
}

.option-meta {
  font-size: 12px;
  color: #909399;
}

.option-reason {
  color: #f56c6c;
}

.option-content {
  color: #606266;
  font-size: 13px;
  margin-top: 4px;
}

.form-tip {
  margin-top: 8px;
  color: #909399;
  font-size: 12px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.submit-btn {
  width: 180px;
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
  
  .submit-btn {
    width: 100%;
    margin-bottom: 12px;
  }
}
</style>