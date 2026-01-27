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
            <el-select v-model="form.type" placeholder="请选择申诉类型" style="width: 100%">
              <el-option label="处罚申诉" value="punish" />
              <el-option label="内容申诉" value="content" />
              <el-option label="账号申诉" value="account" />
            </el-select>
          </el-form-item>
          <el-form-item label="申诉目标" prop="targetType">
            <el-select v-model="form.targetType" placeholder="请选择申诉目标" style="width: 100%">
              <el-option label="作品" value="post" />
              <el-option label="评论" value="comment" />
              <el-option label="处罚记录" value="punish" />
              <el-option label="账号" value="account" />
            </el-select>
          </el-form-item>
          <el-form-item label="目标ID" prop="targetId">
            <el-input-number
              v-model="form.targetId"
              :min="1"
              placeholder="请输入目标ID（如作品ID、评论ID等）"
              style="width: 100%"
            />
            <div style="margin-top: 8px; color: #909399; font-size: 12px;">
              例如：如果申诉作品被驳回，请输入作品ID
            </div>
          </el-form-item>
          <el-form-item label="关联处罚ID" prop="punishId">
            <el-input-number
              v-model="form.punishId"
              :min="1"
              placeholder="如果是处罚申诉，请输入处罚记录ID（可选）"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="申诉原因" prop="reason">
            <el-input
              v-model="form.reason"
              type="textarea"
              :rows="3"
              placeholder="请简要说明申诉原因"
              maxlength="255"
              show-word-limit
            />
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
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { appealApi } from '@/api/appeal'
import Header from '@/components/Header.vue'

const router = useRouter()
const route = useRoute()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  type: '',
  targetType: '',
  targetId: null,
  punishId: null,
  reason: '',
  content: ''
})

const rules = {
  type: [{ required: true, message: '请选择申诉类型', trigger: 'change' }],
  targetType: [{ required: true, message: '请选择申诉目标', trigger: 'change' }],
  targetId: [{ required: true, message: '请输入目标ID', trigger: 'blur' }],
  reason: [{ required: true, message: '请输入申诉原因', trigger: 'blur' }],
  content: [{ required: true, message: '请输入申诉内容', trigger: 'blur' }]
}

// 从路由参数中获取预填充信息
onMounted(() => {
  const { targetType, targetId, type } = route.query
  if (targetType) form.targetType = targetType
  if (targetId) form.targetId = parseInt(targetId)
  if (type) form.type = type
})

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
