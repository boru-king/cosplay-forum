<template>
  <div class="register-page">
    <div class="register-container">
      <div class="register-header">
        <h1 class="site-title" @click="$router.push('/')">Cosplay Forum</h1>
        <p class="site-slogan">加入我们，分享你的 Cosplay 世界</p>
      </div>

      <el-card class="register-card">
        <template #header>
          <div class="card-header">
            <h2>创建账号</h2>
            <p class="subtitle">填写以下信息完成注册</p>
          </div>
        </template>
        
        <el-form :model="form" :rules="rules" ref="formRef" size="large">
          <el-form-item prop="username">
            <el-input 
              v-model="form.username" 
              placeholder="用户名 (4-10字符)" 
              prefix-icon="User"
            />
          </el-form-item>
          <el-form-item prop="email">
            <el-input 
              v-model="form.email" 
              placeholder="电子邮箱" 
              prefix-icon="Message"
            />
          </el-form-item>
          <el-form-item prop="password">
            <el-input 
              v-model="form.password" 
              type="password" 
              placeholder="设置密码 (6-16位)" 
              show-password 
              prefix-icon="Lock"
            />
          </el-form-item>
          <el-form-item prop="confirmPassword">
            <el-input 
              v-model="form.confirmPassword" 
              type="password" 
              placeholder="确认密码" 
              show-password 
              prefix-icon="Lock"
            />
          </el-form-item>
          <el-form-item prop="nickname">
            <el-input 
              v-model="form.nickname" 
              placeholder="昵称 (可选)" 
              prefix-icon="Postcard"
            />
          </el-form-item>
          
          <el-form-item>
            <el-button type="primary" @click="handleRegister" :loading="loading" class="submit-btn" round>
              立即注册
            </el-button>
          </el-form-item>
          
          <div class="divider">
            <span>已有账号？</span>
          </div>
          
          <el-button class="login-btn" @click="$router.push('/login')" round>
            返回登录
          </el-button>
        </el-form>
      </el-card>
      
      <div class="register-footer">
        <p>&copy; 2026 Cosplay Forum. All rights reserved.</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { User, Message, Lock, Postcard } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref()
const loading = ref(false)
const form = reactive({
  username: '',
  email: '',
  password: '',
  confirmPassword: '',
  nickname: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 4, max: 10, message: '用户名长度为4-10个字符', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]+$/, message: '用户名只能包含英文字母、数字和下划线', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' },
    { max: 50, message: '邮箱长度不能超过50个字符', trigger: 'blur' },
    { pattern: /^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]+$/, message: '邮箱不能包含中文等特殊字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 16, message: '密码长度为6-16个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const handleRegister = async () => {
  await formRef.value.validate()
  loading.value = true
  try {
    await userStore.register({
      username: form.username,
      email: form.email,
      password: form.password,
      nickname: form.nickname
    })
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (error) {
    console.error('注册失败:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  position: relative;
  overflow: hidden;
  padding: 40px 20px;
}

.register-page::before {
  content: '';
  position: absolute;
  top: -10%;
  right: -10%;
  width: 50%;
  height: 50%;
  background: radial-gradient(circle, rgba(64, 158, 255, 0.1) 0%, rgba(255, 255, 255, 0) 70%);
  border-radius: 50%;
}

.register-page::after {
  content: '';
  position: absolute;
  bottom: -10%;
  left: -10%;
  width: 50%;
  height: 50%;
  background: radial-gradient(circle, rgba(103, 194, 58, 0.1) 0%, rgba(255, 255, 255, 0) 70%);
  border-radius: 50%;
}

.register-container {
  width: 100%;
  max-width: 480px;
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.register-header {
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

.register-card {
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

.login-btn {
  width: 100%;
  height: 44px;
}

.register-footer {
  text-align: center;
  color: var(--text-secondary);
  font-size: 12px;
  opacity: 0.8;
}
</style>
