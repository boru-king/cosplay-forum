<template>
  <div class="profile-setting-page">
    <Header />
    <div class="main-container">
      <div class="settings-layout">
        <div class="settings-sidebar">
          <div class="user-mini-card">
            <el-avatar :size="64" :src="form.avatar" class="mini-avatar">
              {{ form.nickname?.charAt(0) || 'U' }}
            </el-avatar>
            <div class="mini-info">
              <h3 class="mini-name">{{ form.nickname || '用户' }}</h3>
              <p class="mini-id">ID: {{ userStore.userInfo?.id }}</p>
            </div>
          </div>
          
          <el-menu
            :default-active="activeTab"
            class="settings-menu"
            @select="handleMenuSelect"
          >
            <el-menu-item index="basic">
              <el-icon><User /></el-icon>
              <span>基本资料</span>
            </el-menu-item>
            <el-menu-item index="account">
              <el-icon><Lock /></el-icon>
              <span>账号安全</span>
            </el-menu-item>
            <el-menu-item index="preference">
              <el-icon><MagicStick /></el-icon>
              <span>个性化设置</span>
            </el-menu-item>
          </el-menu>
        </div>

        <div class="settings-content">
          <el-card shadow="never" class="settings-card">
            <template #header>
              <div class="card-header">
                <h2>{{ currentTitle }}</h2>
                <el-button type="primary" @click="handleSubmit" :loading="loading">保存修改</el-button>
              </div>
            </template>

            <el-form 
              :model="form" 
              :rules="rules" 
              ref="formRef" 
              label-width="100px"
              label-position="top"
              class="settings-form"
            >
              <!-- Basic Info Tab -->
              <div v-show="activeTab === 'basic'">
                <div class="form-section">
                  <el-form-item label="头像">
                    <div class="avatar-upload-wrapper">
                      <el-upload
                        class="avatar-uploader"
                        :action="uploadUrl"
                        :data="{ category: 'avatar' }"
                        :show-file-list="false"
                        :on-success="handleAvatarSuccess"
                        :on-error="handleAvatarError"
                        :before-upload="beforeAvatarUpload"
                        :headers="uploadHeaders"
                      >
                        <div class="avatar-wrapper">
                          <el-avatar v-if="form.avatar" :src="form.avatar" :size="100" />
                          <el-avatar v-else :size="100" icon="UserFilled" />
                          <div class="upload-mask">
                            <el-icon><Camera /></el-icon>
                            <span>更换头像</span>
                          </div>
                        </div>
                      </el-upload>
                      <div class="avatar-tip">
                        支持 JPG, PNG 格式，大小不超过 2MB
                      </div>
                    </div>
                  </el-form-item>

                  <el-row :gutter="20">
                    <el-col :span="12">
                      <el-form-item label="昵称" prop="nickname">
                        <el-input v-model="form.nickname" placeholder="请输入昵称（最多6个字符）" maxlength="6" show-word-limit />
                      </el-form-item>
                    </el-col>
                    <el-col :span="12">
                      <el-form-item label="性别">
                        <el-radio-group v-model="form.gender">
                          <el-radio :value="0">保密</el-radio>
                          <el-radio :value="1">男</el-radio>
                          <el-radio :value="2">女</el-radio>
                        </el-radio-group>
                      </el-form-item>
                    </el-col>
                  </el-row>

                  <el-row :gutter="20">
                    <el-col :span="12">
                      <el-form-item label="生日">
                        <el-date-picker
                          v-model="form.birthday"
                          type="date"
                          placeholder="选择生日"
                          format="YYYY-MM-DD"
                          value-format="YYYY-MM-DD"
                          style="width: 100%"
                        />
                      </el-form-item>
                    </el-col>
                  </el-row>

                  <el-form-item label="个人简介">
                    <el-input
                      v-model="form.intro"
                      type="textarea"
                      :rows="4"
                      placeholder="介绍一下自己吧..."
                      maxlength="200"
                      show-word-limit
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
                      :max-collapse-tags="5"
                    >
                      <el-option v-for="tag in availableTags" :key="tag" :label="tag" :value="tag" />
                    </el-select>
                    <div class="form-tip">
                      选择或输入你的兴趣标签，帮助其他用户了解你
                    </div>
                  </el-form-item>
                </div>
              </div>

              <!-- Account Info Tab -->
              <div v-show="activeTab === 'account'">
                <div class="form-section">
                  <el-form-item label="绑定邮箱" prop="email">
                    <el-input v-model="form.email" placeholder="请输入邮箱">
                      <template #prefix><el-icon><Message /></el-icon></template>
                    </el-input>
                  </el-form-item>
                  
                  <el-divider />
                  
                  <div class="security-section">
                    <div class="section-title">安全设置</div>
                    <div class="security-item">
                      <div class="security-info">
                        <span class="label">登录密码</span>
                        <span class="value">建议定期修改密码以保护账号安全</span>
                      </div>
                      <el-button type="primary" link @click="showPasswordDialog = true">修改</el-button>
                    </div>
                  </div>
                  
                  
                </div>
              </div>

              <!-- Preference Tab -->
              <div v-show="activeTab === 'preference'">
                <div class="form-section">
                  <div class="section-title">个人主页定制</div>
                  
                  <el-form-item label="主题颜色">
                    <div class="color-picker-wrapper">
                      <el-color-picker v-model="homepageConfig.themeColor" />
                      <span class="color-value">{{ homepageConfig.themeColor }}</span>
                    </div>
                  </el-form-item>
                  
                  <el-form-item label="布局风格">
                    <div class="layout-options">
                      <div 
                        class="layout-option" 
                        :class="{ active: homepageConfig.layout === 'default' }"
                        @click="homepageConfig.layout = 'default'"
                      >
                        <div class="layout-preview default"></div>
                        <span>默认</span>
                      </div>
                      <div 
                        class="layout-option" 
                        :class="{ active: homepageConfig.layout === 'compact' }"
                        @click="homepageConfig.layout = 'compact'"
                      >
                        <div class="layout-preview compact"></div>
                        <span>紧凑</span>
                      </div>
                      <div 
                        class="layout-option" 
                        :class="{ active: homepageConfig.layout === 'spacious' }"
                        @click="homepageConfig.layout = 'spacious'"
                      >
                        <div class="layout-preview spacious"></div>
                        <span>宽松</span>
                      </div>
                    </div>
                  </el-form-item>
                  
                  <el-divider />
                  <div class="section-title">模块显示</div>
                  
                  <el-form-item>
                    <div class="display-toggles">
                      <div class="toggle-item">
                        <span class="label">统计数据</span>
                        <el-switch v-model="homepageConfig.showStats" />
                      </div>
                      <div class="toggle-item">
                        <span class="label">兴趣标签</span>
                        <el-switch v-model="homepageConfig.showTags" />
                      </div>
                      <div class="toggle-item">
                        <span class="label">最近作品</span>
                        <el-switch v-model="homepageConfig.showRecentPosts" />
                      </div>
                      <div class="toggle-item">
                        <span class="label">收藏作品</span>
                        <el-switch v-model="homepageConfig.showFavorites" />
                      </div>
                      <div class="toggle-item">
                        <span class="label">公开邮箱</span>
                        <el-switch v-model="homepageConfig.showEmail" />
                      </div>
                    </div>
                  </el-form-item>
                </div>
              </div>
            </el-form>
          </el-card>
        </div>
      </div>
    </div>
    <!-- Change Password Dialog -->
    <el-dialog
      v-model="showPasswordDialog"
      title="修改密码"
      width="400px"
      append-to-body
    >
      <el-form 
        ref="passwordFormRef"
        :model="passwordForm"
        :rules="passwordRules"
        label-width="100px"
        label-position="top"
      >
        <el-form-item label="旧密码" prop="oldPassword">
          <el-input 
            v-model="passwordForm.oldPassword" 
            type="password" 
            show-password 
            placeholder="请输入当前密码"
          />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input 
            v-model="passwordForm.newPassword" 
            type="password" 
            show-password 
            placeholder="请输入新密码（6-16位）"
          />
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input 
            v-model="passwordForm.confirmPassword" 
            type="password" 
            show-password 
            placeholder="请再次输入新密码"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showPasswordDialog = false">取消</el-button>
          <el-button type="primary" @click="handlePasswordSubmit" :loading="passwordLoading">确认修改</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { 
  Plus, User, UserFilled, Lock, MagicStick, 
  Camera, Message, Iphone, Warning 
} from '@element-plus/icons-vue'
import Header from '@/components/Header.vue'
import { tagApi } from '@/api/tag'

const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)
const uploadUrl = ref('http://localhost:8080/api/upload')
const activeTab = ref('basic')

// Change Password Logic
const showPasswordDialog = ref(false)
const passwordFormRef = ref()
const passwordLoading = ref(false)
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validatePass2 = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请再次输入密码'))
  } else if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入密码不一致!'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 16, message: '长度在 6 到 16 个字符', trigger: 'blur' }
  ],
  confirmPassword: [{ validator: validatePass2, trigger: 'blur' }]
}

const handlePasswordSubmit = async () => {
  if (!passwordFormRef.value) return
  await passwordFormRef.value.validate(async (valid) => {
    if (valid) {
      passwordLoading.value = true
      try {
        await userStore.changePassword({
          oldPassword: passwordForm.oldPassword,
          newPassword: passwordForm.newPassword
        })
        ElMessage.success('密码修改成功，请重新登录')
        showPasswordDialog.value = false
        userStore.logout()
      } catch (error) {
        console.error('修改密码失败:', error)
      } finally {
        passwordLoading.value = false
      }
    }
  })
}

const handleMenuSelect = (index) => {
  activeTab.value = index
}

const currentTitle = computed(() => {
  const map = {
    basic: '基本资料',
    account: '账号安全',
    preference: '个性化设置'
  }
  return map[activeTab.value]
})

// ... (keep existing logic)
// 上传请求头，包含 token
const uploadHeaders = computed(() => {
  const token = userStore.token
  return token ? { Authorization: `Bearer ${token}` } : {}
})

const form = reactive({
  nickname: '',
  email: '',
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
  showFavorites: true,
  showEmail: false
})

const rules = {
  email: [
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' },
    { max: 50, message: '邮箱长度不能超过50个字符', trigger: 'blur' },
    { pattern: /^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]+$/, message: '邮箱不能包含中文等特殊字符', trigger: 'blur' }
  ]
}

const loadProfile = async () => {
  try {
    const profile = await userStore.getProfile()
    console.log('加载的个人信息:', profile)
    Object.assign(form, {
      nickname: profile.nickname || '',
      email: profile.email || '',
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
          showFavorites: config.showFavorites !== undefined ? config.showFavorites : true,
          showEmail: config.showEmail !== undefined ? config.showEmail : false
        })
      } catch (e) {
        console.warn('解析个人主页配置失败:', e)
      }
    }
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
  if (response && response.code === 0 && response.data && response.data.url) {
    const url = response.data.url
    form.avatar = url
    ElMessage.success('头像上传成功，请点击右上角“保存修改”生效')
  } else {
    ElMessage.error(response?.message || '头像上传失败')
  }
}

const handleAvatarError = (error, file) => {
  ElMessage.error('头像上传失败，请重试')
}

const beforeAvatarUpload = (file) => {
  const isImage = file.type === 'image/jpeg' || file.type === 'image/png'
  if (!isImage) {
    ElMessage.error('头像仅支持 JPG / PNG 格式')
    return false
  }
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isLt2M) {
    ElMessage.error('头像大小不能超过 2MB')
    return false
  }
  return true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  loading.value = true
  try {
    const submitData = {
      ...form,
      birthday: form.birthday ? (typeof form.birthday === 'string' ? form.birthday : form.birthday) : null,
      tags: Array.isArray(form.tags) ? JSON.stringify(form.tags) : form.tags,
      homepageConfig: JSON.stringify(homepageConfig)
    }
    await userStore.updateProfile(submitData)
    ElMessage.success('保存成功')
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
.profile-setting-page {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.main-container {
  max-width: 1000px;
  margin: 20px auto;
  padding: 0 20px;
}

.settings-layout {
  display: flex;
  gap: 20px;
  align-items: flex-start;
}

.settings-sidebar {
  width: 240px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
  overflow: hidden;
  flex-shrink: 0;
}

.user-mini-card {
  padding: 24px 20px;
  text-align: center;
  border-bottom: 1px solid #f0f2f5;
  background: linear-gradient(to bottom, #fcfdff, #fff);
}

.mini-avatar {
  border: 2px solid #fff;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  margin-bottom: 12px;
}

.mini-name {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.mini-id {
  margin: 4px 0 0;
  font-size: 12px;
  color: #909399;
}

.settings-menu {
  border-right: none;
}

.settings-menu :deep(.el-menu-item) {
  height: 50px;
  line-height: 50px;
  margin: 4px 0;
  border-left: 3px solid transparent;
}

.settings-menu :deep(.el-menu-item.is-active) {
  background-color: #ecf5ff;
  border-left-color: #409EFF;
  color: #409EFF;
  font-weight: 500;
}

.settings-content {
  flex: 1;
  min-width: 0;
}

.settings-card {
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.settings-form {
  padding: 10px 0;
}

/* Form Styles */
.form-section {
  max-width: 600px;
}

.avatar-upload-wrapper {
  display: flex;
  align-items: center;
  gap: 20px;
}

.avatar-wrapper {
  position: relative;
  width: 100px;
  height: 100px;
  border-radius: 50%;
  overflow: hidden;
  cursor: pointer;
}

.upload-mask {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  color: white;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
}

.avatar-wrapper:hover .upload-mask {
  opacity: 1;
}

.avatar-tip {
  font-size: 13px;
  color: #909399;
  line-height: 1.5;
}

.form-tip {
  margin-top: 6px;
  font-size: 12px;
  color: #909399;
}

.security-tips {
  background: #fdf6ec;
  padding: 16px;
  border-radius: 4px;
  margin-top: 20px;
}

.security-tips h4 {
  margin: 0 0 8px;
  color: #e6a23c;
  display: flex;
  align-items: center;
  gap: 6px;
}

.security-tips p {
  margin: 0;
  font-size: 13px;
  color: #606266;
}

.security-section {
  margin-bottom: 24px;
}

.security-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  background-color: #f8f9fa;
  border-radius: 4px;
}

.security-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.security-info .label {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.security-info .value {
  font-size: 13px;
  color: #909399;
}

/* Preference Styles */
.section-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 20px;
}

.color-picker-wrapper {
  display: flex;
  align-items: center;
  gap: 12px;
}

.color-value {
  font-family: monospace;
  color: #606266;
}

.layout-options {
  display: flex;
  gap: 20px;
}

.layout-option {
  cursor: pointer;
  text-align: center;
}

.layout-preview {
  width: 100px;
  height: 60px;
  border: 2px solid #dcdfe6;
  border-radius: 6px;
  margin-bottom: 8px;
  transition: all 0.3s;
  background: #f5f7fa;
  position: relative;
}

.layout-option.active .layout-preview {
  border-color: #409EFF;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}

.layout-option.active span {
  color: #409EFF;
  font-weight: 500;
}

/* Layout preview visual approximations */
.layout-preview.default::before {
  content: '';
  position: absolute;
  top: 6px;
  left: 6px;
  right: 6px;
  height: 12px;
  background: #e4e7ed;
  border-radius: 2px;
}
.layout-preview.default::after {
  content: '';
  position: absolute;
  top: 24px;
  left: 6px;
  width: 40px;
  height: 20px;
  background: #e4e7ed;
  border-radius: 2px;
}

.layout-preview.compact::before {
  content: '';
  position: absolute;
  top: 6px;
  left: 6px;
  right: 6px;
  bottom: 6px;
  background: repeating-linear-gradient(180deg, #e4e7ed 0, #e4e7ed 10px, transparent 10px, transparent 14px);
}

.layout-preview.spacious::before {
  content: '';
  position: absolute;
  top: 10px;
  left: 10px;
  right: 10px;
  height: 20px;
  background: #e4e7ed;
  border-radius: 2px;
}

.display-toggles {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.toggle-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 240px;
  padding: 8px 12px;
  background: #f5f7fa;
  border-radius: 6px;
}

.toggle-item .label {
  font-size: 14px;
  color: #606266;
}

/* Responsive */
@media (max-width: 768px) {
  .settings-layout {
    flex-direction: column;
  }
  
  .settings-sidebar {
    width: 100%;
  }
  
  .settings-content {
    width: 100%;
  }
  
  .form-section {
    max-width: 100%;
  }
}
</style>
