<template>
  <div class="login-page">
    <div class="login-container">
      <div class="login-header">
        <h1 class="site-title" @click="$router.push('/')">Cosplay Forum</h1>
        <p class="site-slogan">连接每一位热爱 Cosplay 的创作者</p>
      </div>
      
      <el-card class="login-card">
        <template #header>
          <div class="card-header">
            <h2>欢迎回来</h2>
            <p class="subtitle">登录您的账号以继续</p>
          </div>
        </template>
        
        <el-form :model="form" :rules="rules" ref="formRef" @submit.prevent="handleLogin" size="large">
          <el-form-item prop="account">
            <el-input 
              v-model="form.account" 
              placeholder="请输入用户名或邮箱" 
              prefix-icon="User"
            />
          </el-form-item>
          <el-form-item prop="password">
            <el-input 
              v-model="form.password" 
              type="password" 
              placeholder="请输入密码" 
              show-password 
              prefix-icon="Lock"
            />
          </el-form-item>
          
          <div class="form-actions">
            <el-checkbox v-model="rememberMe">记住我</el-checkbox>
            <el-link type="primary" :underline="false">忘记密码？</el-link>
          </div>

          <el-form-item>
            <el-button type="primary" @click="handleLogin" :loading="loading" class="submit-btn" round>
              立即登录
            </el-button>
          </el-form-item>
          
          <div class="divider">
            <span>还没有账号？</span>
          </div>
          
          <el-button class="register-btn" @click="$router.push('/register')" round>
            注册新账号
          </el-button>
        </el-form>
        
        <div class="card-footer">
          <el-link type="warning" @click="$router.push('/appeals/account')" class="appeal-link">
            <el-icon><Warning /></el-icon> 账号无法登录？点击申诉
          </el-link>
        </div>
      </el-card>
      
      <div class="login-footer">
        <p>&copy; 2026 Cosplay Forum. All rights reserved.</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { User, Lock, Warning } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref()
const loading = ref(false)
const rememberMe = ref(false)
const form = reactive({
  account: '',
  password: ''
})

const rules = {
  account: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  await formRef.value.validate()
  loading.value = true
  try {
    await userStore.login(form.account, form.password)
    ElMessage.success('登录成功')
    const redirect = route.query.redirect || '/'
    router.push(redirect)
  } catch (error) {
    console.error('登录失败:', error)
    const errorMessage = error.response?.data?.message || error.message || '登录失败，请检查账号和密码'
    
    // 如果账号被封禁，提示用户申诉
    if (errorMessage.includes('封禁') || errorMessage.includes('禁用') || errorMessage.includes('disabled')) {
      ElMessage.error({
        message: errorMessage + '，如有异议，请点击下方"账号被封禁？点击申诉"进行申诉',
        duration: 5000
      })
    } else {
      ElMessage.error(errorMessage)
    }
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  position: relative;
  overflow: hidden;
}

.login-page::before {
  content: '';
  position: absolute;
  top: -10%;
  left: -10%;
  width: 50%;
  height: 50%;
  background: radial-gradient(circle, rgba(64, 158, 255, 0.1) 0%, rgba(255, 255, 255, 0) 70%);
  border-radius: 50%;
}

.login-page::after {
  content: '';
  position: absolute;
  bottom: -10%;
  right: -10%;
  width: 50%;
  height: 50%;
  background: radial-gradient(circle, rgba(103, 194, 58, 0.1) 0%, rgba(255, 255, 255, 0) 70%);
  border-radius: 50%;
}

.login-container {
  width: 100%;
  max-width: 440px;
  padding: 20px;
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.login-header {
  text-align: center;
  margin-bottom: 10px;
}

.site-title {
  font-size: 32px;
  font-weight: 800;
  color: var(--primary-color);
  margin: 0;
  cursor: pointer;
  letter-spacing: -1px;
}

.site-slogan {
  margin: 8px 0 0;
  color: var(--text-secondary);
  font-size: 16px;
}

.login-card {
  border-radius: 16px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.05);
  border: none;
  overflow: hidden;
}

.card-header {
  text-align: center;
  padding: 10px 0;
}

.card-header h2 {
  margin: 0;
  font-size: 24px;
  color: var(--text-primary);
  font-weight: 600;
}

.subtitle {
  margin: 8px 0 0;
  color: var(--text-secondary);
  font-size: 14px;
}

.form-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.submit-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 1px;
}

.divider {
  display: flex;
  align-items: center;
  margin: 20px 0;
  color: var(--text-placeholder);
  font-size: 14px;
}

.divider::before,
.divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: var(--border-color-light);
}

.divider span {
  padding: 0 12px;
}

.register-btn {
  width: 100%;
  height: 44px;
}

.card-footer {
  margin-top: 20px;
  text-align: center;
  padding-top: 16px;
  border-top: 1px solid var(--border-color-lighter);
}

.appeal-link {
  font-size: 13px;
}

.login-footer {
  text-align: center;
  color: var(--text-secondary);
  font-size: 12px;
  opacity: 0.8;
}
</style>
