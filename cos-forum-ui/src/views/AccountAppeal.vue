<template>
  <div class="account-appeal-page">
    <div class="appeal-container">
      <div class="page-header">
        <h1 class="site-title" @click="$router.push('/')">Cosplay Forum</h1>
        <p class="site-slogan">账号申诉中心</p>
      </div>

      <el-card class="appeal-card">
        <template #header>
          <div class="card-header">
            <h2>账号申诉</h2>
            <p class="subtitle">如果您的账号被封禁，请填写以下信息提交申诉</p>
          </div>
        </template>
        <el-form :model="form" :rules="rules" ref="formRef" label-width="0" size="large">
          <el-form-item prop="account">
            <el-input
              v-model="form.account"
              placeholder="请输入您的用户名或注册邮箱"
              prefix-icon="User"
            >
              <template #append>
                <el-tooltip content="用于验证您的身份" placement="top">
                  <el-icon><InfoFilled /></el-icon>
                </el-tooltip>
              </template>
            </el-input>
          </el-form-item>
          
          <el-form-item prop="content">
            <el-input
              v-model="form.content"
              type="textarea"
              :rows="6"
              placeholder="请详细描述申诉情况，包括相关事实和理由..."
              maxlength="2000"
              show-word-limit
            />
          </el-form-item>
          
          <el-form-item>
            <el-button type="primary" @click="handleSubmit" :loading="loading" class="submit-btn" round>
              提交申诉
            </el-button>
          </el-form-item>
          
          <div class="form-footer">
            <el-link type="primary" underline="hover" @click="$router.push('/login')">
              <el-icon><ArrowLeft /></el-icon> 返回登录
            </el-link>
          </div>
        </el-form>
      </el-card>
      
      <div class="page-footer">
        <p>&copy; 2026 Cosplay Forum. All rights reserved.</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, InfoFilled, ArrowLeft } from '@element-plus/icons-vue'
import { appealApi } from '@/api/appeal'

const router = useRouter()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  account: '',
  content: ''
})

const rules = {
  account: [{ required: true, message: '请输入用户名或邮箱', trigger: 'blur' }],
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
    form.content = ''
    formRef.value.resetFields()
    // Optional: Redirect to login or show success state
    setTimeout(() => {
      router.push('/login')
    }, 2000)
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
  background-image: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  padding: 20px;
}

.appeal-container {
  width: 100%;
  max-width: 480px;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.page-header {
  text-align: center;
  margin-bottom: 30px;
}

.site-title {
  font-size: 36px;
  font-weight: 800;
  color: var(--el-color-primary);
  margin: 0;
  cursor: pointer;
  letter-spacing: -1px;
}

.site-slogan {
  margin: 10px 0 0;
  color: #606266;
  font-size: 16px;
}

.appeal-card {
  width: 100%;
  border-radius: 16px;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.05);
  border: none;
  overflow: visible;
}

.card-header {
  text-align: center;
  padding: 10px 0;
}

.card-header h2 {
  margin: 0;
  font-size: 24px;
  color: #303133;
}

.subtitle {
  margin: 8px 0 0;
  color: #909399;
  font-size: 14px;
}

.submit-btn {
  width: 100%;
  font-weight: 600;
  font-size: 16px;
  height: 44px;
}

.form-footer {
  margin-top: 10px;
  text-align: center;
}

.page-footer {
  margin-top: 40px;
  color: #909399;
  font-size: 12px;
}
</style>