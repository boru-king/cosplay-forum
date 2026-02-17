import { defineStore } from 'pinia'
import { ref } from 'vue'
import request from '@/utils/request'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))

  const login = async (account, password) => {
    const response = await request.post('/auth/login', {
      account,
      password
    })
    token.value = response.token
    userInfo.value = response.profile
    localStorage.setItem('token', response.token)
    localStorage.setItem('userInfo', JSON.stringify(response.profile))
    return response
  }

  const register = async (data) => {
    await request.post('/auth/register', data)
  }

  const logout = () => {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    // 使用动态导入避免循环依赖
    import('@/router').then(({ default: router }) => {
      router.push('/login')
    })
  }

  const getProfile = async () => {
    const profile = await request.get('/auth/profile')
    userInfo.value = profile
    localStorage.setItem('userInfo', JSON.stringify(profile))
    return profile
  }

  const updateProfile = async (data) => {
    const profile = await request.put('/auth/profile', data)
    userInfo.value = profile
    localStorage.setItem('userInfo', JSON.stringify(profile))
    return profile
  }

  const changePassword = async (data) => {
    return await request.post('/auth/password', data)
  }

  const sendResetCode = async (email) => {
    return await request.post('/auth/send-code', null, { params: { email } })
  }

  const resetPassword = async (data) => {
    return await request.post('/auth/reset-password', data)
  }

  return {
    token,
    userInfo,
    login,
    register,
    logout,
    getProfile,
    updateProfile,
    changePassword,
    sendResetCode,
    resetPassword
  }
})

