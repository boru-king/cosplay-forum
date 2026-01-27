<template>
  <div class="profile-page">
    <Header />
    <div class="container">
      <el-card>
        <template #header>
          <h2>个人设置</h2>
        </template>
        <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
          <el-form-item label="头像">
            <el-upload
              class="avatar-uploader"
              :action="uploadUrl"
              :show-file-list="false"
              :on-success="handleAvatarSuccess"
              :on-error="handleAvatarError"
              :headers="uploadHeaders"
            >
              <el-avatar v-if="form.avatar" :src="form.avatar" :size="100" />
              <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
            </el-upload>
          </el-form-item>
          <el-form-item label="昵称" prop="nickname">
            <el-input v-model="form.nickname" placeholder="请输入昵称" maxlength="64" />
          </el-form-item>
          <el-form-item label="邮箱" prop="email">
            <el-input v-model="form.email" placeholder="请输入邮箱" />
          </el-form-item>
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="form.phone" placeholder="请输入手机号" />
          </el-form-item>
          <el-form-item label="个人简介">
            <el-input
              v-model="form.intro"
              type="textarea"
              :rows="4"
              placeholder="请输入个人简介"
              maxlength="255"
              show-word-limit
            />
          </el-form-item>
          <el-form-item label="性别">
            <el-radio-group v-model="form.gender">
              <el-radio :value="0">未知</el-radio>
              <el-radio :value="1">男</el-radio>
              <el-radio :value="2">女</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="生日">
            <el-date-picker
              v-model="form.birthday"
              type="date"
              placeholder="选择生日"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
            />
          </el-form-item>
          <el-form-item label="兴趣标签">
            <el-select
              v-model="form.tags"
              multiple
              filterable
              allow-create
              placeholder="选择或输入兴趣标签"
              style="width: 100%"
              :max-collapse-tags="3"
            >
              <el-option v-for="tag in availableTags" :key="tag" :label="tag" :value="tag" />
            </el-select>
            <div style="margin-top: 8px; color: #909399; font-size: 12px;">
              选择或输入你的兴趣标签，帮助其他用户了解你
            </div>
          </el-form-item>
          <el-divider content-position="left">个人主页定制</el-divider>
          <el-form-item label="主题颜色">
            <el-color-picker v-model="homepageConfig.themeColor" />
            <span style="margin-left: 10px;">选择个人主页的主题颜色</span>
          </el-form-item>
          <el-form-item label="布局风格">
            <el-radio-group v-model="homepageConfig.layout">
              <el-radio value="default">默认</el-radio>
              <el-radio value="compact">紧凑</el-radio>
              <el-radio value="spacious">宽松</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="显示设置">
            <el-checkbox v-model="homepageConfig.showStats">显示统计数据</el-checkbox>
            <el-checkbox v-model="homepageConfig.showTags" style="margin-left: 20px;">显示兴趣标签</el-checkbox>
            <el-checkbox v-model="homepageConfig.showRecentPosts" style="margin-left: 20px;">显示最近作品</el-checkbox>
            <el-checkbox v-model="homepageConfig.showFavorites" style="margin-left: 20px;">显示收藏作品</el-checkbox>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSubmit" :loading="loading">保存</el-button>
          </el-form-item>
        </el-form>
      </el-card>
      
      <el-card style="margin-top: 20px">
        <template #header>
          <h2>申诉管理</h2>
        </template>
        <div style="text-align: center; padding: 20px 0;">
          <p style="color: #909399; margin-bottom: 20px;">
            如果您的作品被驳回、账号被封禁或受到其他处罚，可以提交申诉
          </p>
          <el-button type="primary" @click="$router.push('/appeals/create')">
            <el-icon><Plus /></el-icon>
            提交申诉
          </el-button>
          <el-button @click="$router.push('/appeals/my')" style="margin-left: 10px;">
            查看我的申诉
          </el-button>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import Header from '@/components/Header.vue'
import { tagApi } from '@/api/tag'

const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)
const uploadUrl = ref('http://localhost:8080/api/upload')

// 上传请求头，包含 token
const uploadHeaders = computed(() => {
  const token = userStore.token
  return token ? { Authorization: `Bearer ${token}` } : {}
})

const form = reactive({
  nickname: '',
  email: '',
  phone: '',
  intro: '',
  gender: 0,
  birthday: null,
  avatar: '',
  tags: []
})

// 可用的兴趣标签选项（从热门标签获取）
const availableTags = ref([])

// 个人主页配置
const homepageConfig = reactive({
  themeColor: '#409EFF',
  layout: 'default',
  showStats: true,
  showTags: true,
  showRecentPosts: true,
  showFavorites: true
})

const rules = {
  email: [{ type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }]
}

const loadProfile = async () => {
  try {
    const profile = await userStore.getProfile()
    console.log('加载的个人信息:', profile)
    Object.assign(form, {
      nickname: profile.nickname || '',
      email: profile.email || '',
      phone: profile.phone || '',
      intro: profile.intro || '',
      gender: profile.gender !== undefined ? profile.gender : 0,
      birthday: profile.birthday ? (typeof profile.birthday === 'string' ? profile.birthday : profile.birthday) : null,
      avatar: profile.avatar || '',
      tags: profile.tags ? (typeof profile.tags === 'string' ? JSON.parse(profile.tags) : profile.tags) : []
    })
    
    // 加载个人主页配置
    if (profile.homepageConfig) {
      try {
        const config = typeof profile.homepageConfig === 'string' 
            ? JSON.parse(profile.homepageConfig) 
            : profile.homepageConfig
        Object.assign(homepageConfig, {
          themeColor: config.themeColor || '#409EFF',
          layout: config.layout || 'default',
          showStats: config.showStats !== undefined ? config.showStats : true,
          showTags: config.showTags !== undefined ? config.showTags : true,
          showRecentPosts: config.showRecentPosts !== undefined ? config.showRecentPosts : true,
          showFavorites: config.showFavorites !== undefined ? config.showFavorites : true
        })
      } catch (e) {
        console.warn('解析个人主页配置失败:', e)
      }
    }
    
    console.log('表单数据:', form)
  } catch (error) {
    console.error('加载个人信息失败:', error)
  }
}

// 加载可用的兴趣标签
const loadAvailableTags = async () => {
  try {
    const hotTags = await tagApi.getHotTags(null, 50)
    availableTags.value = hotTags.map(t => t.name)
  } catch (error) {
    console.error('加载标签失败:', error)
  }
}

const handleAvatarSuccess = (response, file) => {
  console.log('上传响应:', response)
  // Element Plus Upload 组件使用原生 XMLHttpRequest，不会经过 axios 拦截器
  // response 是原始的 ApiResponse 对象：{ code: 0, message: 'ok', data: { url, filename, size } }
  if (response && response.code === 0 && response.data && response.data.url) {
    const url = response.data.url
    form.avatar = url
    // 上传成功后立即保存头像到数据库
    userStore.updateProfile({ avatar: url }).then(() => {
      ElMessage.success('头像上传成功')
      // 重新加载用户信息
      loadProfile()
    }).catch((error) => {
      console.error('头像保存失败:', error)
      ElMessage.error('头像保存失败')
    })
  } else {
    console.error('上传响应格式错误:', response)
    ElMessage.error(response?.message || '头像上传失败：响应格式错误')
  }
}

const handleAvatarError = (error, file) => {
  console.error('头像上传失败:', error)
  ElMessage.error('头像上传失败，请重试')
}

const handleSubmit = async () => {
  await formRef.value.validate()
  loading.value = true
  try {
    // 确保日期格式正确
    const submitData = {
      ...form,
      birthday: form.birthday ? (typeof form.birthday === 'string' ? form.birthday : form.birthday) : null,
      tags: Array.isArray(form.tags) ? JSON.stringify(form.tags) : form.tags,
      homepageConfig: JSON.stringify(homepageConfig)
    }
    console.log('提交的数据:', submitData)
    await userStore.updateProfile(submitData)
    ElMessage.success('保存成功')
    // 重新加载用户信息以更新显示
    await loadProfile()
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败，请重试')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadProfile()
  loadAvailableTags()
})
</script>

<style scoped>
.profile-page {
  min-height: 100vh;
}

.container {
  max-width: 800px;
  margin: 20px auto;
  padding: 0 20px;
}

.avatar-uploader {
  display: block;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 100px;
  height: 100px;
  line-height: 100px;
  text-align: center;
  border: 1px dashed #d9d9d9;
  border-radius: 50%;
}
</style>

