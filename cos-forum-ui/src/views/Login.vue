<template>
  <div class="login-page">
    <div class="login-container">
      <el-card class="login-card">
        <template #header>
          <h2>登录</h2>
        </template>
        <el-form :model="form" :rules="rules" ref="formRef" @submit.prevent="handleLogin">
          <el-form-item label="账号" prop="account">
            <el-input v-model="form.account" placeholder="请输入用户名或邮箱" />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleLogin" :loading="loading" style="width: 100%">
              登录
            </el-button>
          </el-form-item>
          <el-form-item>
            <div class="register-link">
              还没有账号？<el-link type="primary" @click="$router.push('/register')">立即注册</el-link>
            </div>
          </el-form-item>
          <el-form-item>
            <div class="appeal-link">
              <el-link type="warning" @click="$router.push('/appeals/account')">账号被封禁？点击申诉</el-link>
            </div>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref()
const loading = ref(false)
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
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-container {
  width: 100%;
  max-width: 400px;
  padding: 20px;
}

.login-card {
  background: #fff;
  border-radius: 8px;
}

.login-card h2 {
  text-align: center;
  margin: 0;
  color: #333;
}

.register-link {
  text-align: center;
  width: 100%;
}

.appeal-link {
  text-align: center;
  width: 100%;
  margin-top: 10px;
}
</style>
