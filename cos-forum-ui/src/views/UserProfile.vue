<template>
  <div class="user-profile-page" :class="containerClass" :style="pageStyle">
    <Header />
    <div class="container" v-if="userInfo">
      <el-card>
        <div class="profile-header">
          <el-avatar :src="userInfo.avatar" :size="80" />
          <div class="profile-info">
            <h2>{{ userInfo.nickname || userInfo.username }}</h2>
            <div class="profile-details">
              <div class="detail-item" v-if="userInfo.gender !== null && userInfo.gender !== undefined">
                <el-icon><User /></el-icon>
                <span>{{ getGenderText(userInfo.gender) }}</span>
              </div>
              <div class="detail-item" v-if="userInfo.birthday">
                <el-icon><Calendar /></el-icon>
                <span>{{ formatBirthday(userInfo.birthday) }}</span>
                <span v-if="calculateAge(userInfo.birthday)" class="age">({{ calculateAge(userInfo.birthday) }}岁)</span>
              </div>
              <div class="detail-item" v-if="isOwnProfile && userInfo.email">
                <el-icon><Message /></el-icon>
                <span>{{ userInfo.email }}</span>
              </div>
              <div class="detail-item" v-if="userInfo.createdAt">
                <el-icon><Clock /></el-icon>
                <span>注册于 {{ formatDate(userInfo.createdAt) }}</span>
              </div>
            </div>
            <p v-if="userInfo.intro" class="profile-intro">{{ userInfo.intro }}</p>
            <div class="profile-stats" v-if="isOwnProfile || homepageConfig.showStats">
              <span>作品 {{ userInfo.postCount || 0 }}</span>
              <span>点赞 {{ userInfo.likeCount || 0 }}</span>
              <span>收藏 {{ userInfo.favoriteCount || 0 }}</span>
            </div>
          </div>
        </div>
        <div v-if="(isOwnProfile || homepageConfig.showTags) && userInfo.tags" class="profile-tags">
          <el-tag
            v-for="(tag, index) in parsedTags"
            :key="index"
            style="margin-right: 8px; margin-bottom: 8px;"
          >
            {{ tag }}
          </el-tag>
        </div>
      </el-card>
      
      <!-- 内容导航栏 -->
      <el-card class="content-tabs-card" v-if="(isOwnProfile || homepageConfig.showRecentPosts) && (isOwnProfile || homepageConfig.showFavorites)">
        <el-tabs v-model="activeTab" @tab-change="handleTabChange">
          <el-tab-pane 
            v-if="isOwnProfile || homepageConfig.showRecentPosts"
            label="我的作品" 
            name="posts"
          >
            <div class="tab-content">
              <PostList :author-id="userInfo.id" />
            </div>
          </el-tab-pane>
          <el-tab-pane 
            v-if="isOwnProfile || homepageConfig.showFavorites"
            :label="isOwnProfile ? '我的收藏' : 'TA的收藏'" 
            name="favorites"
          >
            <div class="tab-content">
              <div v-if="loadingFolders" class="loading-container">
                <el-skeleton :rows="3" animated />
              </div>
              <div v-else-if="favoriteFolders.length === 0" class="empty-container">
                <el-empty description="还没有收藏任何作品" />
              </div>
              <div v-else class="favorites-by-folder">
                <div 
                  v-for="folder in favoriteFolders" 
                  :key="folder.id" 
                  class="folder-section"
                >
                  <div class="folder-header">
                    <h4 
                      class="folder-name clickable"
                      @click="goToFolderDetail(folder.id)"
                    >
                      {{ folder.name }}
                      <el-tag v-if="folder.isDefault" size="small" type="info" style="margin-left: 8px;">默认</el-tag>
                      <span class="folder-count">({{ folder.itemCount || 0 }})</span>
                    </h4>
                    <p v-if="folder.description" class="folder-description">{{ folder.description }}</p>
                  </div>
                  <PostList 
                    :folder-id="folder.id" 
                    :folder-mode="true"
                    :preview-limit="getPreviewLimit"
                    :folder-detail-url="`/favorites/folder/${folder.id}`"
                    :key="`folder-${folder.id}`"
                  />
                </div>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </el-card>
      
      <!-- 如果没有两个tab都显示，则单独显示 -->
      <div v-else>
        <div class="user-posts" v-if="isOwnProfile || homepageConfig.showRecentPosts">
          <h3>{{ isOwnProfile ? '我的作品' : 'TA的作品' }}</h3>
          <PostList :author-id="userInfo.id" />
        </div>
        <div class="user-favorites" v-if="isOwnProfile || homepageConfig.showFavorites">
          <h3>{{ isOwnProfile ? '我的收藏' : 'TA的收藏' }}</h3>
          <div v-if="loadingFolders" class="loading-container">
            <el-skeleton :rows="3" animated />
          </div>
          <div v-else-if="favoriteFolders.length === 0" class="empty-container">
            <el-empty description="还没有收藏任何作品" />
          </div>
          <div v-else class="favorites-by-folder">
            <div 
              v-for="folder in favoriteFolders" 
              :key="folder.id" 
              class="folder-section"
            >
              <div class="folder-header">
                <h4 
                  class="folder-name clickable"
                  @click="goToFolderDetail(folder.id)"
                >
                  {{ folder.name }}
                  <el-tag v-if="folder.isDefault" size="small" type="info" style="margin-left: 8px;">默认</el-tag>
                  <span class="folder-count">({{ folder.itemCount || 0 }})</span>
                </h4>
                <p v-if="folder.description" class="folder-description">{{ folder.description }}</p>
              </div>
              <PostList 
                :folder-id="folder.id" 
                :folder-mode="true"
                :preview-limit="getPreviewLimit"
                :folder-detail-url="`/favorites/folder/${folder.id}`"
                :key="`folder-${folder.id}`"
              />
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onActivated, onUnmounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { User, Calendar, Message, Clock } from '@element-plus/icons-vue'
import request from '@/utils/request'
import Header from '@/components/Header.vue'
import PostList from '@/components/PostList.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const userInfo = ref(null)
const activeTab = ref('posts')
const favoriteFolders = ref([])
const loadingFolders = ref(false)

// 个人主页配置（默认值）
const homepageConfig = ref({
  themeColor: '#409EFF',
  layout: 'default',
  showStats: true,
  showTags: true,
  showRecentPosts: true,
  showFavorites: true
})

// 判断是否是自己的主页
const isOwnProfile = computed(() => {
  return userStore.userInfo?.id && userInfo.value?.id && 
         userStore.userInfo.id === userInfo.value.id
})

const loadUserInfo = async () => {
  try {
    const userId = route.params.id
    const response = await request.get(`/auth/user/${userId}`)
    userInfo.value = response
    
    // 解析个人主页配置
    if (response.homepageConfig) {
      try {
        const config = typeof response.homepageConfig === 'string'
          ? JSON.parse(response.homepageConfig)
          : response.homepageConfig
        homepageConfig.value = {
          themeColor: config.themeColor || '#409EFF',
          layout: config.layout || 'default',
          showStats: config.showStats !== undefined ? config.showStats : true,
          showTags: config.showTags !== undefined ? config.showTags : true,
          showRecentPosts: config.showRecentPosts !== undefined ? config.showRecentPosts : true,
          showFavorites: config.showFavorites !== undefined ? config.showFavorites : true
        }
      } catch (e) {
        console.warn('解析个人主页配置失败:', e)
      }
    }
    
    // 如果是自己的主页或允许显示收藏，加载收藏夹列表
    if (isOwnProfile.value || homepageConfig.value.showFavorites) {
      await loadFavoriteFolders()
    }
  } catch (error) {
    console.error('加载用户信息失败:', error)
  }
}

// 加载收藏夹列表
const loadFavoriteFolders = async () => {
  if (!userInfo.value?.id) return
  
  loadingFolders.value = true
  try {
    let folders = []
    if (isOwnProfile.value) {
      // 查看自己的收藏，获取所有收藏夹
      folders = await request.get('/favorites/folders')
    } else {
      // 查看别人的收藏，只显示默认收藏夹
      try {
        const defaultFolder = await request.get(`/favorites/folders/user/${userInfo.value.id}`)
        // 只显示默认收藏夹
        folders = defaultFolder ? defaultFolder.filter(f => f.isDefault) : []
      } catch (error) {
        console.error('加载用户收藏夹失败:', error)
        folders = []
      }
    }
    favoriteFolders.value = folders || []
  } catch (error) {
    console.error('加载收藏夹失败:', error)
    favoriteFolders.value = []
  } finally {
    loadingFolders.value = false
  }
}

// 处理tab切换
const handleTabChange = (tabName) => {
  activeTab.value = tabName
}

// 解析兴趣标签
const parsedTags = computed(() => {
  if (!userInfo.value?.tags) return []
  try {
    return typeof userInfo.value.tags === 'string'
      ? JSON.parse(userInfo.value.tags)
      : userInfo.value.tags
  } catch (e) {
    return []
  }
})

// 应用主题颜色
const pageStyle = computed(() => {
  return {
    '--theme-color': homepageConfig.value.themeColor,
    '--theme-color-rgb': hexToRgb(homepageConfig.value.themeColor)
  }
})

// 将十六进制颜色转换为RGB
const hexToRgb = (hex) => {
  const result = /^#?([a-f\d]{2})([a-f\d]{2})([a-f\d]{2})$/i.exec(hex)
  return result
    ? `${parseInt(result[1], 16)}, ${parseInt(result[2], 16)}, ${parseInt(result[3], 16)}`
    : '64, 158, 255'
}

// 应用布局风格
const containerClass = computed(() => {
  return {
    'layout-default': homepageConfig.value.layout === 'default',
    'layout-compact': homepageConfig.value.layout === 'compact',
    'layout-spacious': homepageConfig.value.layout === 'spacious'
  }
})

// 根据布局风格计算预览数量
const getPreviewLimit = computed(() => {
  const layout = homepageConfig.value.layout
  switch (layout) {
    case 'compact':
      return 2 // 紧凑布局显示2个
    case 'spacious':
      return 4 // 宽松布局显示4个
    case 'default':
    default:
      return 3 // 默认布局显示3个
  }
})

// 格式化性别
const getGenderText = (gender) => {
  const genderMap = {
    0: '未知',
    1: '男',
    2: '女'
  }
  return genderMap[gender] || '未知'
}

// 格式化生日
const formatBirthday = (birthday) => {
  if (!birthday) return ''
  const date = typeof birthday === 'string' ? new Date(birthday) : birthday
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

// 计算年龄
const calculateAge = (birthday) => {
  if (!birthday) return null
  const birthDate = typeof birthday === 'string' ? new Date(birthday) : birthday
  const today = new Date()
  let age = today.getFullYear() - birthDate.getFullYear()
  const monthDiff = today.getMonth() - birthDate.getMonth()
  if (monthDiff < 0 || (monthDiff === 0 && today.getDate() < birthDate.getDate())) {
    age--
  }
  return age > 0 ? age : null
}

// 格式化日期
const formatDate = (date) => {
  if (!date) return ''
  const d = typeof date === 'string' ? new Date(date) : date
  return d.toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric' })
}

// 跳转到收藏夹详情页
const goToFolderDetail = (folderId) => {
  router.push(`/favorites/folder/${folderId}`)
}

// 监听收藏变化事件
const handleFavoriteChange = () => {
  if (isOwnProfile.value || homepageConfig.value.showFavorites) {
    loadFavoriteFolders()
  }
}

onMounted(() => {
  loadUserInfo()
  // 根据路由或配置决定默认显示的tab
  if (route.query.tab === 'favorites') {
    activeTab.value = 'favorites'
  } else if (!(isOwnProfile.value || homepageConfig.value.showRecentPosts)) {
    activeTab.value = 'favorites'
  }
  // 监听收藏变化事件
  window.addEventListener('favorite-changed', handleFavoriteChange)
})

// 页面激活时刷新（从其他页面返回时）
onActivated(() => {
  if (isOwnProfile.value || homepageConfig.value.showFavorites) {
    loadFavoriteFolders()
  }
})

// 组件卸载时移除事件监听
onUnmounted(() => {
  window.removeEventListener('favorite-changed', handleFavoriteChange)
})
</script>

<style scoped>
.user-profile-page {
  min-height: 100vh;
  background: linear-gradient(135deg, rgba(var(--theme-color-rgb, 64, 158, 255), 0.05) 0%, #f5f5f5 100%);
  transition: background 0.3s ease;
}

.container {
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
  transition: max-width 0.3s ease, padding 0.3s ease;
}

/* 布局风格 */
.user-profile-page.layout-default .container {
  max-width: 1200px;
}

.user-profile-page.layout-compact .container {
  max-width: 900px;
}

.user-profile-page.layout-spacious .container {
  max-width: 1400px;
}

/* 个人资料卡片样式优化 */
:deep(.el-card) {
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  border-radius: 12px;
  overflow: hidden;
  position: relative;
  background: #fff;
}

:deep(.el-card__body) {
  padding: 24px;
}

/* 主题色装饰条 */
:deep(.el-card)::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, var(--theme-color, #409EFF) 0%, rgba(var(--theme-color-rgb, 64, 158, 255), 0.6) 100%);
  transition: background 0.3s ease;
}

.profile-header {
  display: flex;
  gap: 24px;
  padding: 20px 0;
  align-items: flex-start;
}

.profile-info {
  flex: 1;
}

.profile-info h2 {
  margin: 0 0 12px 0;
  font-size: 28px;
  font-weight: 600;
  background: linear-gradient(135deg, var(--theme-color, #409EFF) 0%, rgba(var(--theme-color-rgb, 64, 158, 255), 0.8) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  transition: all 0.3s ease;
}

.profile-details {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  margin: 12px 0 16px 0;
  padding: 12px 0;
  border-bottom: 1px solid #ebeef5;
}

.detail-item {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #606266;
  font-size: 14px;
}

.detail-item .el-icon {
  color: #909399;
  font-size: 16px;
}

.detail-item .age {
  color: #909399;
  font-size: 12px;
}

.profile-intro {
  color: #606266;
  margin-bottom: 16px;
  line-height: 1.6;
  font-size: 14px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 6px;
}

.profile-stats {
  display: flex;
  gap: 32px;
  margin-top: 16px;
}

.profile-stats span {
  color: #606266;
  font-size: 14px;
  padding: 8px 16px;
  background: rgba(var(--theme-color-rgb, 64, 158, 255), 0.08);
  border-radius: 20px;
  transition: all 0.3s ease;
  font-weight: 500;
}

.profile-stats span:hover {
  background: rgba(var(--theme-color-rgb, 64, 158, 255), 0.15);
  transform: translateY(-2px);
}

.profile-tags {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.profile-tags :deep(.el-tag) {
  background: rgba(var(--theme-color-rgb, 64, 158, 255), 0.1);
  border-color: rgba(var(--theme-color-rgb, 64, 158, 255), 0.3);
  color: var(--theme-color, #409EFF);
  font-weight: 500;
  padding: 6px 12px;
  transition: all 0.3s ease;
}

.profile-tags :deep(.el-tag):hover {
  background: rgba(var(--theme-color-rgb, 64, 158, 255), 0.2);
  transform: translateY(-2px);
  box-shadow: 0 2px 8px rgba(var(--theme-color-rgb, 64, 158, 255), 0.2);
}

.user-posts,
.user-favorites {
  margin-top: 24px;
}

.content-tabs-card {
  margin-top: 24px;
}

.tab-content {
  padding: 20px 0;
}

.loading-container {
  padding: 20px;
}

.empty-container {
  padding: 60px 20px;
  text-align: center;
}

.favorites-by-folder {
  display: flex;
  flex-direction: column;
  gap: 32px;
}

.folder-section {
  border-bottom: 1px solid #ebeef5;
  padding-bottom: 24px;
}

.folder-section:last-child {
  border-bottom: none;
}

.folder-header {
  margin-bottom: 16px;
}

.folder-name {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
  display: flex;
  align-items: center;
}

.folder-name.clickable {
  cursor: pointer;
  transition: color 0.3s;
}

.folder-name.clickable:hover {
  color: var(--theme-color, #409EFF);
}

.folder-count {
  font-size: 14px;
  font-weight: normal;
  color: #909399;
  margin-left: 8px;
}

.folder-description {
  font-size: 14px;
  color: #606266;
  margin: 0;
  line-height: 1.5;
}

.user-posts h3,
.user-favorites h3 {
  margin-bottom: 20px;
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  position: relative;
  padding-left: 12px;
}

.user-posts h3::before,
.user-favorites h3::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 20px;
  background: linear-gradient(135deg, var(--theme-color, #409EFF) 0%, rgba(var(--theme-color-rgb, 64, 158, 255), 0.6) 100%);
  border-radius: 2px;
  transition: all 0.3s ease;
}

/* 作品卡片样式优化 */
.user-posts :deep(.el-card) {
  margin-bottom: 16px;
  transition: all 0.3s ease;
}

.user-posts :deep(.el-card):hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 20px rgba(var(--theme-color-rgb, 64, 158, 255), 0.15);
}

.user-posts :deep(.el-card)::before {
  height: 3px;
}

/* 根据布局调整间距 */
.user-profile-page.layout-compact .profile-header {
  gap: 16px;
  padding: 16px 0;
}

.user-profile-page.layout-compact .profile-info h2 {
  font-size: 24px;
}

.user-profile-page.layout-spacious .profile-header {
  gap: 32px;
  padding: 24px 0;
}

.user-profile-page.layout-spacious .profile-info h2 {
  font-size: 32px;
}

.user-profile-page.layout-compact .container {
  padding: 0 16px;
}

.user-profile-page.layout-spacious .container {
  padding: 0 24px;
}

/* 头像样式优化 */
.profile-header :deep(.el-avatar) {
  border: 3px solid rgba(var(--theme-color-rgb, 64, 158, 255), 0.2);
  box-shadow: 0 4px 12px rgba(var(--theme-color-rgb, 64, 158, 255), 0.15);
  transition: all 0.3s ease;
}

.profile-header :deep(.el-avatar):hover {
  border-color: var(--theme-color, #409EFF);
  transform: scale(1.05);
  box-shadow: 0 6px 16px rgba(var(--theme-color-rgb, 64, 158, 255), 0.25);
}
</style>
