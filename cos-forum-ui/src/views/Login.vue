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
            <el-link type="primary" underline="hover" @click="handleForgotPassword">忘记密码？</el-link>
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
          <el-link type="warning" underline="hover" @click="$router.push('/appeals/account')" class="appeal-link">
            <el-icon><Warning /></el-icon> 账号无法登录？点击申诉
          </el-link>
        </div>
      </el-card>
      
      <div class="login-footer">
        <p>&copy; 2026 Cosplay Forum. All rights reserved.</p>
      </div>

      <!-- 忘记密码对话框 -->
      <el-dialog
        v-model="forgotPasswordVisible"
        title="重置密码"
        width="400px"
        append-to-body
        :close-on-click-modal="false"
      >
        <el-form
          ref="forgotPasswordFormRef"
          :model="forgotPasswordForm"
          :rules="forgotPasswordRules"
          label-position="top"
        >
          <el-form-item label="邮箱地址" prop="email">
            <el-input v-model="forgotPasswordForm.email" placeholder="请输入注册邮箱">
              <template #append>
                <el-button 
                  :disabled="countdown > 0" 
                  @click="handleSendCode"
                >
                  {{ countdown > 0 ? `${countdown}s` : '获取验证码' }}
                </el-button>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item label="验证码" prop="code">
            <el-input v-model="forgotPasswordForm.code" placeholder="请输入6位验证码" />
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword">
            <el-input 
              v-model="forgotPasswordForm.newPassword" 
              type="password" 
              placeholder="请输入新密码" 
              show-password 
            />
          </el-form-item>
          <el-form-item label="确认新密码" prop="confirmPassword">
            <el-input 
              v-model="forgotPasswordForm.confirmPassword" 
              type="password" 
              placeholder="请再次输入新密码" 
              show-password 
            />
          </el-form-item>
        </el-form>
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="forgotPasswordVisible = false">取消</el-button>
            <el-button type="primary" @click="handleResetPassword" :loading="resetLoading">
              确认重置
            </el-button>
          </span>
        </template>
      </el-dialog>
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

const REMEMBER_ME_KEY = 'cos_forum_remember_me'

const loadRememberedAccount = () => {
  try {
    const saved = localStorage.getItem(REMEMBER_ME_KEY)
    if (saved) {
      const parsed = JSON.parse(saved)
      if (parsed && parsed.account) {
        form.account = parsed.account
        rememberMe.value = true
      }
    }
  } catch (e) {
    console.error('加载记住账号失败:', e)
  }
}

loadRememberedAccount()

const handleLogin = async () => {
  await formRef.value.validate()
  loading.value = true
  try {
    await userStore.login(form.account, form.password)
    if (rememberMe.value) {
      localStorage.setItem(REMEMBER_ME_KEY, JSON.stringify({ account: form.account }))
    } else {
      localStorage.removeItem(REMEMBER_ME_KEY)
    }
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

// 忘记密码逻辑
const forgotPasswordVisible = ref(false)
const forgotPasswordFormRef = ref()
const resetLoading = ref(false)
const countdown = ref(0)
const timer = ref(null)

const forgotPasswordForm = reactive({
  email: '',
  code: '',
  newPassword: '',
  confirmPassword: ''
})

const validatePass2 = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请再次输入密码'))
  } else if (value !== forgotPasswordForm.newPassword) {
    callback(new Error('两次输入密码不一致!'))
  } else {
    callback()
  }
}

const forgotPasswordRules = {
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: ['blur', 'change'] }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 6, message: '验证码长度为6位', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, validator: validatePass2, trigger: 'blur' }
  ]
}

const handleForgotPassword = () => {
  forgotPasswordVisible.value = true
  forgotPasswordForm.email = ''
  forgotPasswordForm.code = ''
  forgotPasswordForm.newPassword = ''
  forgotPasswordForm.confirmPassword = ''
  countdown.value = 0
  if (timer.value) {
    clearInterval(timer.value)
    timer.value = null
  }
}

const handleSendCode = async () => {
  if (!forgotPasswordForm.email) {
    ElMessage.warning('请先输入邮箱地址')
    return
  }
  // 验证邮箱格式
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  if (!emailRegex.test(forgotPasswordForm.email)) {
    ElMessage.warning('请输入正确的邮箱地址')
    return
  }

  try {
    await userStore.sendResetCode(forgotPasswordForm.email)
    ElMessage.success('验证码已发送，请注意查收')
    countdown.value = 60
    timer.value = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) {
        clearInterval(timer.value)
        timer.value = null
      }
    }, 1000)
  } catch (error) {
    console.error('发送验证码失败:', error)
    ElMessage.error(error.response?.data?.message || '发送验证码失败')
  }
}

const handleResetPassword = async () => {
  if (!forgotPasswordFormRef.value) return
  await forgotPasswordFormRef.value.validate()
  
  resetLoading.value = true
  try {
    await userStore.resetPassword({
      email: forgotPasswordForm.email,
      code: forgotPasswordForm.code,
      newPassword: forgotPasswordForm.newPassword
    })
    ElMessage.success('密码重置成功，请使用新密码登录')
    forgotPasswordVisible.value = false
  } catch (error) {
    console.error('重置密码失败:', error)
    ElMessage.error(error.response?.data?.message || '重置密码失败')
  } finally {
    resetLoading.value = false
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
