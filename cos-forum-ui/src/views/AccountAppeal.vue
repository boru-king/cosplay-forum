<template>
  <div class="account-appeal-page">
    <div class="appeal-container">
      <el-card class="appeal-card">
        <template #header>
          <h2>账号申诉</h2>
          <p style="margin: 10px 0 0 0; color: #909399; font-size: 14px;">
            如果您的账号被封禁，请填写以下信息提交申诉
          </p>
        </template>
        <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
          <el-form-item label="用户名或邮箱" prop="account">
            <el-input
              v-model="form.account"
              placeholder="请输入您的用户名或注册邮箱"
              style="width: 100%"
            />
            <div style="margin-top: 8px; color: #909399; font-size: 12px;">
              用于验证您的身份
            </div>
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
            <el-button type="primary" @click="handleSubmit" :loading="loading" style="width: 100%">
              提交申诉
            </el-button>
          </el-form-item>
          <el-form-item>
            <div style="text-align: center; width: 100%;">
              <el-link type="primary" @click="$router.push('/login')">返回登录</el-link>
            </div>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { appealApi } from '@/api/appeal'

const router = useRouter()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  account: '',
  reason: '',
  content: ''
})

const rules = {
  account: [{ required: true, message: '请输入用户名或邮箱', trigger: 'blur' }],
  reason: [{ required: true, message: '请输入申诉原因', trigger: 'blur' }],
  content: [{ required: true, message: '请输入申诉内容', trigger: 'blur' }]
}

const handleSubmit = async () => {
  await formRef.value.validate()
  loading.value = true
  try {
    await appealApi.createAccountAppeal(form)
    ElMessage.success('申诉提交成功，管理员会在3个工作日内处理，请耐心等待')
    // 清空表单
    form.account = ''
    form.reason = ''
    form.content = ''
    formRef.value.resetFields()
  } catch (error) {
    console.error('提交申诉失败:', error)
    ElMessage.error(error.response?.data?.message || '提交申诉失败，请重试')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.account-appeal-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.appeal-container {
  width: 100%;
  max-width: 600px;
  padding: 20px;
}

.appeal-card {
  background: #fff;
  border-radius: 8px;
}

.appeal-card h2 {
  text-align: center;
  margin: 0;
  color: #333;
}
</style>
