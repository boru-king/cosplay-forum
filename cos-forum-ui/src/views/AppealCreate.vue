<template>
  <div class="appeal-create">
    <Header />
    <div class="container">
      <el-card>
        <template #header>
          <h2>提交申诉</h2>
        </template>
        <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
          <el-form-item label="申诉类型" prop="type">
            <el-select 
              v-model="form.type" 
              placeholder="请选择申诉类型" 
              style="width: 100%"
              @change="handleTypeChange"
            >
              <el-option label="作品申诉" value="post" />
              <el-option label="评论申诉" value="comment" />
              <el-option label="处罚申诉" value="punish" />
              <el-option label="账号申诉" value="account" />
            </el-select>
          </el-form-item>
          
          <!-- 作品选择（当申诉类型是作品时） -->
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
            >
              <el-option
                v-for="post in rejectedPosts"
                :key="post.id"
                :label="`${post.title} (ID: ${post.id})`"
                :value="post.id"
              >
                <div>
                  <div>{{ post.title }}</div>
                  <div style="font-size: 12px; color: #909399;">
                    ID: {{ post.id }} | 
                    状态: {{ getPostStatusText(post.auditStatus) }}
                    <span v-if="post.auditReason"> | 原因: {{ post.auditReason }}</span>
                  </div>
                </div>
              </el-option>
            </el-select>
            <div style="margin-top: 8px; color: #909399; font-size: 12px;">
              仅显示您被驳回或下架的作品
            </div>
          </el-form-item>
          
          <!-- 评论选择（当申诉类型是评论时） -->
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
            >
              <el-option
                v-for="comment in appealableComments"
                :key="comment.id"
                :label="`评论ID: ${comment.id} - ${comment.content ? comment.content.substring(0, 20) : ''}...`"
                :value="comment.id"
              >
                <div>
                  <div style="font-size: 12px; color: #909399;">
                    ID: {{ comment.id }} | 
                    时间: {{ formatTime(comment.createdAt) }}
                  </div>
                  <div class="truncate-text">{{ comment.content }}</div>
                </div>
              </el-option>
            </el-select>
            <div style="margin-top: 8px; color: #909399; font-size: 12px;">
              仅显示您被删除或隐藏的评论
            </div>
          </el-form-item>
          
          <!-- 处罚记录选择（当申诉类型是处罚时） -->
          <el-form-item 
            v-if="form.type === 'punish'" 
            label="选择处罚记录" 
            prop="targetId"
          >
            <el-select
              v-model="form.targetId"
              placeholder="请选择要申诉的处罚记录"
              style="width: 100%"
              :loading="loadingPunishes"
            >
              <el-option
                v-for="punish in myPunishes"
                :key="punish.id"
                :label="`${getPunishTypeName(punish.type)} - ${punish.reason || '无原因'}`"
                :value="punish.id"
              >
                <div>
                  <div>{{ getPunishTypeName(punish.type) }}</div>
                  <div style="font-size: 12px; color: #909399;">
                    ID: {{ punish.id }} | 
                    原因: {{ punish.reason || '无' }} | 
                    时间: {{ formatTime(punish.createdAt) }}
                  </div>
                </div>
              </el-option>
            </el-select>
            <div style="margin-top: 8px; color: #909399; font-size: 12px;">
              仅显示您收到的处罚记录
            </div>
          </el-form-item>
          
          <!-- 账号申诉（自动填充用户ID） -->
          <el-form-item 
            v-if="form.type === 'account'" 
            label="申诉账号" 
            prop="targetId"
          >
            <el-input-number
              v-model="form.targetId"
              :min="1"
              placeholder="账号ID（已自动填充）"
              style="width: 100%"
              :disabled="true"
            />
            <div style="margin-top: 8px; color: #909399; font-size: 12px;">
              已自动填充您的账号ID：{{ userStore.userInfo?.id || '未登录' }}
            </div>
          </el-form-item>
          
          <!-- 关联处罚ID（仅当申诉类型是处罚申诉时显示） -->
          <el-form-item 
            v-if="form.type === 'punish' && form.targetId" 
            label="关联处罚ID" 
            prop="punishId"
          >
            <el-input-number
              v-model="form.punishId"
              :min="1"
              placeholder="处罚记录ID（已自动关联）"
              style="width: 100%"
              :disabled="true"
            />
            <div style="margin-top: 8px; color: #909399; font-size: 12px;">
              已自动关联选中的处罚记录
            </div>
          </el-form-item>
          <el-form-item label="申诉内容" prop="content">
            <el-input
              v-model="form.content"
              type="textarea"
              :rows="6"
              placeholder="请详细描述申诉情况，包括相关事实和理由"
              maxlength="2000"
              show-word-limit
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSubmit" :loading="loading">提交申诉</el-button>
            <el-button @click="handleCancel">取消</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { appealApi } from '@/api/appeal'
import { useUserStore } from '@/stores/user'
import Header from '@/components/Header.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)
const loadingPosts = ref(false)
const loadingComments = ref(false)
const loadingPunishes = ref(false)

const form = reactive({
  type: '',
  targetId: null,
  punishId: null,
  content: ''
})

const rejectedPosts = ref([])
const appealableComments = ref([])
const myPunishes = ref([])

const rules = {
  type: [{ required: true, message: '请选择申诉类型', trigger: 'change' }],
  targetId: [{ required: true, message: '请选择目标', trigger: 'change' }],
  content: [{ required: true, message: '请输入申诉内容', trigger: 'blur' }]
}

// 从路由参数中获取预填充信息
onMounted(() => {
  const { targetType, targetId, type, punishId } = route.query
  // 优先使用 type 参数，如果没有则根据 targetType 推断
  let initialType = type
  if (!initialType && targetType) {
    if (targetType === 'post') initialType = 'post'
    else if (targetType === 'comment') initialType = 'comment'
    else if (targetType === 'punish') initialType = 'punish'
    else if (targetType === 'account') initialType = 'account'
  }

  if (initialType) {
    form.type = initialType
    handleTypeChange(initialType)
  }
  
  if (targetId) form.targetId = parseInt(targetId)
  if (punishId) form.punishId = parseInt(punishId)
  
  // 如果是账号申诉，自动填充用户ID
  if (form.type === 'account' && userStore.userInfo?.id) {
    form.targetId = userStore.userInfo.id
  }
  
  // 根据申诉类型加载相应的数据
  if (form.type === 'post') {
    loadRejectedPosts()
  } else if (form.type === 'comment') {
    loadAppealableComments()
  } else if (form.type === 'punish') {
    loadMyPunishes()
  }
})

const handleTypeChange = (newType) => {
  // Reset target fields
  form.targetId = null
  form.punishId = null
  
  // account type automatically sets targetId
  if (newType === 'account' && userStore.userInfo?.id) {
    form.targetId = userStore.userInfo.id
  }
}

// 监听类型变化，加载相应的数据
watch(() => form.type, (newType) => {
  if (newType === 'post') {
    loadRejectedPosts()
  } else if (newType === 'comment') {
    loadAppealableComments()
  } else if (newType === 'punish') {
    loadMyPunishes()
  } else if (newType === 'account') {
    // 账号申诉，自动填充用户ID
    if (userStore.userInfo?.id) {
      form.targetId = userStore.userInfo.id
    }
    rejectedPosts.value = []
    appealableComments.value = []
    myPunishes.value = []
  } else {
    rejectedPosts.value = []
    appealableComments.value = []
    myPunishes.value = []
  }
})

// 监听目标ID变化，如果是处罚类型，自动设置punishId
watch(() => form.targetId, (newId) => {
  if (form.type === 'punish' && newId) {
    form.punishId = newId
  }
})

const loadRejectedPosts = async () => {
  loadingPosts.value = true
  try {
    const result = await appealApi.getAppealablePosts({ page: 1, pageSize: 100 })
    rejectedPosts.value = result.records || []
  } catch (error) {
    console.error('加载可申诉作品失败:', error)
  } finally {
    loadingPosts.value = false
  }
}

const loadAppealableComments = async () => {
  loadingComments.value = true
  try {
    const result = await appealApi.getAppealableComments({ page: 1, pageSize: 100 })
    appealableComments.value = result.records || []
  } catch (error) {
    console.error('加载可申诉评论失败:', error)
  } finally {
    loadingComments.value = false
  }
}

const loadMyPunishes = async () => {
  loadingPunishes.value = true
  try {
    const result = await appealApi.getMyPunishes({ page: 1, pageSize: 100 })
    myPunishes.value = result.records || []
  } catch (error) {
    console.error('加载处罚记录失败:', error)
  } finally {
    loadingPunishes.value = false
  }
}

const getPostStatusText = (auditStatus) => {
  const statusMap = {
    0: '审核中',
    1: '已通过',
    2: '已驳回'
  }
  return statusMap[auditStatus] || '未知'
}

const getPunishTypeName = (type) => {
  const typeMap = {
    warn: '警告',
    mute: '禁言',
    ban: '封禁'
  }
  return typeMap[type] || type
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleString('zh-CN')
}

const handleSubmit = async () => {
  await formRef.value.validate()
  loading.value = true
  try {
    await appealApi.createAppeal(form)
    ElMessage.success('申诉提交成功，管理员会在3个工作日内处理')
    router.push('/appeals/my')
  } catch (error) {
    console.error('提交申诉失败:', error)
    ElMessage.error(error.response?.data?.message || '提交申诉失败，请重试')
  } finally {
    loading.value = false
  }
}

const handleCancel = () => {
  router.back()
}
</script>

<script>
import { onMounted } from 'vue'
export default {
  name: 'AppealCreate'
}
</script>

<style scoped>
.appeal-create {
  min-height: 100vh;
  background: #f5f5f5;
}

.container {
  max-width: 800px;
  margin: 20px auto;
  padding: 0 20px;
}
</style>
