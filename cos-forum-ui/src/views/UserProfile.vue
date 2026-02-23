<template>
  <div class="user-profile-page" :style="pageStyle" :class="containerClass">
    <Header />
    
    <!-- Profile Hero Section -->
    <div class="profile-hero">
      <!-- <div class="cover-image"></div> -->
      <div class="profile-header-content container">
        <div class="profile-main">
          <el-avatar :src="userInfo?.avatar" :size="120" class="profile-avatar">
            {{ userInfo?.nickname?.charAt(0) || userInfo?.username?.charAt(0) }}
          </el-avatar>
          
          <div class="profile-info-block">
            <h1 class="nickname">{{ userInfo?.nickname || userInfo?.username }}</h1>
            <p class="bio" v-if="userInfo?.intro">{{ userInfo?.intro }}</p>
            <p class="bio placeholder" v-else>这个人很懒，什么都没写~</p>
            
            <div class="profile-meta">
              <span class="meta-item" v-if="userInfo?.gender !== null">
                <el-icon><User /></el-icon> {{ getGenderText(userInfo?.gender) }}
              </span>
              <span class="meta-item" v-if="userInfo?.birthday">
                <el-icon><Calendar /></el-icon> {{ formatBirthday(userInfo?.birthday) }}
                <span class="age" v-if="calculateAge(userInfo?.birthday)">({{ calculateAge(userInfo?.birthday) }}岁)</span>
              </span>
              <span class="meta-item">
                <el-icon><Clock /></el-icon> 加入于 {{ formatDate(userInfo?.createdAt) }}
              </span>
              <span class="meta-item" v-if="(isOwnProfile || homepageConfig.showEmail) && userInfo?.email">
                <el-icon><Message /></el-icon> {{ userInfo?.email }}
              </span>
            </div>

            <div class="profile-tags" v-if="(isOwnProfile || homepageConfig.showTags) && parsedTags.length > 0">
              <el-tag
                v-for="(tag, index) in parsedTags"
                :key="index"
                effect="plain"
                round
                size="small"
                class="user-tag"
              >
                {{ tag }}
              </el-tag>
            </div>
          </div>

          <div class="profile-actions">
            <el-button v-if="isOwnProfile" type="primary" round plain @click="router.push('/profile')">
              <el-icon><Edit /></el-icon> 编辑资料
            </el-button>
            <el-button 
              v-else 
              :type="isFollowing ? 'default' : 'primary'" 
              round 
              @click="handleFollow"
              :loading="followLoading"
            >
              <el-icon v-if="!isFollowing"><Plus /></el-icon>
              <el-icon v-else><Check /></el-icon>
              {{ isFollowing ? '已关注' : '关注' }}
            </el-button>
          </div>
        </div>

        <div class="profile-stats-bar" v-if="isOwnProfile || homepageConfig.showStats">
          <div class="stat-item clickable" @click="showUserList('followers')">
            <div class="stat-value">{{ followerCount }}</div>
            <div class="stat-label">粉丝</div>
          </div>
          <div class="stat-item clickable" @click="showUserList('following')">
            <div class="stat-value">{{ followingCount }}</div>
            <div class="stat-label">关注</div>
          </div>
          <div class="stat-item clickable" @click="activeTab = 'posts'">
            <div class="stat-value">{{ userInfo?.postCount || 0 }}</div>
            <div class="stat-label">作品</div>
          </div>
          <div class="stat-item">
            <div class="stat-value">{{ userInfo?.likeCount || 0 }}</div>
            <div class="stat-label">获赞</div>
          </div>
          <div class="stat-item clickable" @click="activeTab = 'favorites'">
            <div class="stat-value">{{ userInfo?.favoriteCount || 0 }}</div>
            <div class="stat-label">收藏</div>
          </div>
        </div>
      </div>
    </div>

    <div class="container main-content" v-if="userInfo">
      <!-- Content Tabs -->
      <div class="content-section">
        <el-tabs v-model="activeTab" @tab-change="handleTabChange" class="profile-tabs">
          <el-tab-pane 
            v-if="isOwnProfile || homepageConfig.showRecentPosts"
            label="作品" 
            name="posts"
          >
            <div class="tab-content">
              <PostList :author-id="userInfo.id" layout="feed" :cols="getPostCols" />
            </div>
          </el-tab-pane>
          <el-tab-pane 
            v-if="isOwnProfile || homepageConfig.showFavorites"
            label="收藏夹" 
            name="favorites"
          >
            <div class="tab-content">
              <div class="tab-actions" v-if="isOwnProfile">
                <el-button type="primary" plain @click="showCreateFolderDialog = true">
                  <el-icon><FolderAdd /></el-icon> 新建收藏夹
                </el-button>
              </div>

              <div v-if="loadingFolders" class="loading-container">
                <el-skeleton :rows="3" animated />
              </div>
              <div v-else-if="favoriteFolders.length === 0" class="empty-container">
                <el-empty description="暂无收藏夹" />
              </div>
              <div v-else class="favorites-list">
                <div 
                  v-for="folder in favoriteFolders" 
                  :key="folder.id" 
                  class="folder-list-item"
                  @click="goToFolderDetail(folder.id)"
                >
                  <div class="folder-list-icon">
                    <el-icon><StarFilled /></el-icon>
                  </div>
                  <div class="folder-list-info">
                    <div class="folder-list-header">
                      <h4 class="folder-name">
                        {{ folder.name }}
                        <el-icon v-if="folder.isDefault" class="default-icon" title="默认收藏夹"><Lock /></el-icon>
                      </h4>
                      <span class="folder-count">{{ folder.itemCount || 0 }} 个内容</span>
                    </div>
                    <p class="folder-desc">{{ folder.description || '暂无描述' }}</p>
                  </div>
                  <div class="folder-list-actions" v-if="isOwnProfile">
                     <el-button 
                      v-if="!folder.isDefault" 
                      type="danger" 
                      link 
                      @click.stop="handleDeleteFolder(folder)"
                    >
                      删除
                    </el-button>
                  </div>
                </div>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>

    <!-- 创建收藏夹对话框 -->
    <el-dialog
      v-model="showCreateFolderDialog"
      title="新建收藏夹"
      width="400px"
      append-to-body
    >
      <el-form :model="createFolderForm" :rules="createFolderRules" ref="createFolderFormRef" label-width="80px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="createFolderForm.name" placeholder="请输入收藏夹名称" maxlength="20" show-word-limit />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="createFolderForm.description" type="textarea" placeholder="请输入收藏夹描述" maxlength="100" show-word-limit :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showCreateFolderDialog = false">取消</el-button>
          <el-button type="primary" @click="handleCreateFolder" :loading="creatingFolder">确定</el-button>
        </div>
      </template>
    </el-dialog>

    <UserListDialog
      v-model="userListDialogVisible"
      :type="userListType"
      :user-id="userInfo?.id"
    />
  </div>
</template>

<script setup>
import { ref, onMounted, onActivated, onUnmounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { User, Calendar, Message, Clock, Edit, StarFilled, Lock, Delete, FolderAdd, Plus, Check } from '@element-plus/icons-vue'
import request from '@/utils/request'
import Header from '@/components/Header.vue'
import PostList from '@/components/PostList.vue'
import UserListDialog from '@/components/UserListDialog.vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { favoriteApi } from '@/api/favorite'
import { followApi } from '@/api/follow'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const userInfo = ref(null)
const activeTab = ref('posts')
const favoriteFolders = ref([])
const loadingFolders = ref(false)

// 关注相关
const isFollowing = ref(false)
const followLoading = ref(false)
const followerCount = ref(0)
const followingCount = ref(0)

// 用户列表弹窗
const userListDialogVisible = ref(false)
const userListType = ref('followers')

const showUserList = (type) => {
  userListType.value = type
  userListDialogVisible.value = true
}

// 创建收藏夹相关
const showCreateFolderDialog = ref(false)
const createFolderFormRef = ref(null)
const creatingFolder = ref(false)
const createFolderForm = ref({
  name: '',
  description: ''
})
const createFolderRules = {
  name: [
    { required: true, message: '请输入收藏夹名称', trigger: 'blur' },
    { min: 1, max: 20, message: '长度在 1 到 20 个字符', trigger: 'blur' }
  ]
}

// 个人主页配置（默认值）
const homepageConfig = ref({
  themeColor: '#409EFF',
  layout: 'default',
  showStats: true,
  showTags: true,
  showRecentPosts: true,
  showFavorites: true,
  showEmail: false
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
          showFavorites: config.showFavorites !== undefined ? config.showFavorites : true,
          showEmail: config.showEmail !== undefined ? config.showEmail : false
        }
      } catch (e) {
        console.warn('解析个人主页配置失败:', e)
      }
    }
    
    // 如果是自己的主页或允许显示收藏，加载收藏夹列表
    if (isOwnProfile.value || homepageConfig.value.showFavorites) {
      loadFavoriteFolders()
    }
    
    // 加载关注信息
    loadFollowStatus()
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
      // 查看别人的收藏，显示所有公开的收藏夹（目前所有收藏夹都公开）
      // 之前只显示默认收藏夹的逻辑：
      // const defaultFolder = await request.get(`/favorites/folders/user/${userInfo.value.id}`)
      // folders = defaultFolder ? defaultFolder.filter(f => f.isDefault) : []
      
      // 现在改为显示该用户的所有收藏夹：
      folders = await request.get(`/favorites/folders/user/${userInfo.value.id}`)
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

// 将十六进制颜色转换为RGB
const hexToRgb = (hex) => {
  const result = /^#?([a-f\d]{2})([a-f\d]{2})([a-f\d]{2})$/i.exec(hex)
  return result
    ? `${parseInt(result[1], 16)}, ${parseInt(result[2], 16)}, ${parseInt(result[3], 16)}`
    : '64, 158, 255'
}

// 生成颜色变体 (light/dark)
const adjustColor = (color, amount) => {
  return '#' + color.replace(/^#/, '').replace(/../g, color => ('0' + Math.min(255, Math.max(0, parseInt(color, 16) + amount)).toString(16)).substr(-2));
}

// 应用主题颜色
const pageStyle = computed(() => {
  const themeColor = homepageConfig.value.themeColor || '#409EFF'
  return {
    '--el-color-primary': themeColor,
    '--el-color-primary-light-3': adjustColor(themeColor, 40),
    '--el-color-primary-light-5': adjustColor(themeColor, 60),
    '--el-color-primary-light-7': adjustColor(themeColor, 80),
    '--el-color-primary-light-8': adjustColor(themeColor, 90),
    '--el-color-primary-light-9': adjustColor(themeColor, 95),
    '--el-color-primary-dark-2': adjustColor(themeColor, -20),
    '--primary-color': themeColor,
    '--primary-color-rgb': hexToRgb(themeColor),
    '--primary-color-light': `rgba(${hexToRgb(themeColor)}, 0.1)`,
    '--bg-body': `rgba(${hexToRgb(themeColor)}, 0.03)` // 页面背景色带淡主题色
  }
})

// 应用布局风格
const containerClass = computed(() => {
  return {
    'layout-default': homepageConfig.value.layout === 'default',
    'layout-compact': homepageConfig.value.layout === 'compact',
    'layout-spacious': homepageConfig.value.layout === 'spacious'
  }
})

// 根据布局风格计算预览数量 (列数)
const getPostCols = computed(() => {
  const layout = homepageConfig.value.layout
  switch (layout) {
    case 'compact':
      return 5 // 紧凑布局显示5个
    case 'spacious':
      return 3 // 宽松布局显示3个
    case 'default':
    default:
      return 4 // 默认布局显示4个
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

// 删除收藏夹
const handleDeleteFolder = async (folder) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除收藏夹"${folder.name}"吗？删除后该收藏夹中的所有作品将被移除，此操作不可恢复！`,
      '删除确认',
      {
        confirmButtonText: '删除',
        cancelButtonText: '取消',
        type: 'warning',
        confirmButtonClass: 'el-button--danger'
      }
    )
    
    try {
      await favoriteApi.deleteFolder(folder.id)
      ElMessage.success('删除成功')
      loadFavoriteFolders() // 刷新列表
    } catch (error) {
      console.error('删除收藏夹失败:', error)
      ElMessage.error(error.message || '删除失败，请重试')
    }
  } catch {
    // Cancelled
  }
}

// 创建收藏夹
const handleCreateFolder = async () => {
  if (!createFolderFormRef.value) return
  
  await createFolderFormRef.value.validate(async (valid) => {
    if (valid) {
      creatingFolder.value = true
      try {
        await favoriteApi.createFolder(createFolderForm.value)
        ElMessage.success('创建成功')
        showCreateFolderDialog.value = false
        createFolderForm.value = { name: '', description: '' }
        loadFavoriteFolders() // 刷新列表
      } catch (error) {
        console.error('创建收藏夹失败:', error)
        ElMessage.error(error.message || '创建失败，请重试')
      } finally {
        creatingFolder.value = false
      }
    }
  })
}

// 加载关注状态和统计
const loadFollowStatus = async () => {
  if (!userInfo.value?.id) return
  
  try {
    // 获取统计数据
    const stats = await followApi.getFollowStats(userInfo.value.id)
    followerCount.value = stats.followerCount
    followingCount.value = stats.followingCount
    
    // 如果登录了且不是自己，检查是否已关注
    if (userStore.token && !isOwnProfile.value) {
      const status = await followApi.isFollowing(userInfo.value.id)
      isFollowing.value = status
    }
  } catch (error) {
    console.error('加载关注信息失败:', error)
  }
}

// 处理关注/取消关注
const handleFollow = async () => {
  if (!userStore.token) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  followLoading.value = true
  try {
    if (isFollowing.value) {
      await followApi.unfollow(userInfo.value.id)
      isFollowing.value = false
      followerCount.value--
      ElMessage.success('已取消关注')
    } else {
      await followApi.follow(userInfo.value.id)
      isFollowing.value = true
      followerCount.value++
      ElMessage.success('关注成功')
    }
  } catch (error) {
    console.error('操作失败:', error)
    ElMessage.error(error.message || '操作失败')
  } finally {
    followLoading.value = false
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
  background-color: var(--bg-body);
}

/* Hero Section */
.profile-hero {
  background: linear-gradient(to bottom, var(--primary-color-light), var(--bg-surface));
  padding-top: 60px;
  padding-bottom: 24px;
  border-bottom: 1px solid var(--border-color-light);
}

.profile-header-content {
  margin-top: 0;
  padding: 0 20px;
}

.profile-main {
  display: flex;
  align-items: flex-end;
  gap: 24px;
  margin-bottom: 32px;
}

.profile-avatar {
  border: 4px solid var(--bg-surface);
  background-color: var(--bg-surface);
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
  flex-shrink: 0;
  transition: all 0.3s;
}

.profile-info-block {
  flex: 1;
  padding-bottom: 8px;
}

.nickname {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
  margin: 0 0 8px 0;
  transition: color 0.3s;
}

/* Optional: Nickname hover effect with theme color */
/* .nickname:hover {
  color: var(--primary-color);
} */

.bio {
  font-size: 14px;
  color: var(--text-regular);
  margin: 0 0 16px 0;
  line-height: 1.5;
  max-width: 600px;
}

.bio.placeholder {
  color: var(--text-secondary);
  font-style: italic;
}

.profile-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  margin-bottom: 12px;
  color: var(--text-secondary);
  font-size: 13px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
}

.profile-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.user-tag {
  border-color: transparent;
  background-color: var(--bg-body);
}

.profile-actions {
  padding-bottom: 16px;
}

/* Stats Bar */
.profile-stats-bar {
  display: flex;
  gap: 40px;
  padding-left: 144px; /* Avatar width + gap */
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.stat-item.clickable {
  cursor: pointer;
  transition: opacity 0.2s;
}

.stat-item.clickable:hover .stat-value,
.stat-item.clickable:hover .stat-label {
  color: var(--primary-color);
}

.stat-value {
  font-size: 20px;
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1.2;
  transition: color 0.3s;
}

.stat-item:hover .stat-value {
  color: var(--primary-color);
}

.stat-label {
  font-size: 12px;
  color: var(--text-secondary);
  margin-top: 4px;
}

/* Main Content */
.main-content {
  margin-top: 24px;
  padding: 0 20px;
}

.content-section {
  background: transparent;
}

.profile-tabs :deep(.el-tabs__nav-wrap::after) {
  height: 1px;
  background-color: var(--border-color-light);
}

.profile-tabs :deep(.el-tabs__item) {
  font-size: 16px;
  height: 48px;
  color: var(--text-secondary);
}

.profile-tabs :deep(.el-tabs__item.is-active) {
  color: var(--primary-color);
  font-weight: 600;
}

/* Favorites List */
.favorites-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding: 20px 0;
}

.tab-actions {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 16px;
  padding: 0 4px;
}

.folder-list-item {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 16px;
  background: var(--bg-surface);
  border-radius: var(--radius-md);
  border: 1px solid var(--border-color-light);
  cursor: pointer;
  transition: all 0.3s;
}

.folder-list-item:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-sm);
  border-color: var(--primary-color-light);
}

.folder-list-icon {
  width: 60px;
  height: 60px;
  background-color: var(--bg-body);
  border-radius: var(--radius-sm);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: var(--primary-color);
  flex-shrink: 0;
}

.folder-list-info {
  flex: 1;
  min-width: 0; /* Prevent text overflow issues */
}

.folder-list-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 4px;
}

.folder-name {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  display: flex;
  align-items: center;
  gap: 8px;
}

.default-icon {
  font-size: 14px;
  color: var(--text-secondary);
}

.folder-count {
  font-size: 12px;
  color: var(--text-secondary);
  background-color: var(--bg-body);
  padding: 2px 8px;
  border-radius: 10px;
}

.folder-desc {
  font-size: 13px;
  color: var(--text-secondary);
  margin: 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.folder-list-actions {
  opacity: 0;
  transition: opacity 0.3s;
}

.folder-list-item:hover .folder-list-actions {
  opacity: 1;
}

/* Old Grid Styles (kept for reference or fallback if needed, but commented out) */
/* .favorites-grid {
  display: grid;
  gap: 20px;
  padding: 20px 0;
  grid-template-columns: repeat(4, 1fr);
}

.folder-card {
  ...
} */

.container {
  max-width: 1000px;
  margin: 0 auto;
}

/* Layout Styles - Compact */
/* .layout-compact .cover-image {
  height: 160px;
} */

.layout-compact .profile-header-content {
  margin-top: 0;
}

.layout-compact .profile-avatar {
  width: 100px;
  height: 100px;
  border-width: 3px;
}

.layout-compact .nickname {
  font-size: 24px;
}

.layout-compact .profile-info-block {
  padding-bottom: 0;
}

.layout-compact .profile-main {
  margin-bottom: 20px;
  gap: 20px;
}

/* Layout Styles - Spacious */
/* .layout-spacious .cover-image {
  height: 320px;
} */

.layout-spacious .profile-header-content {
  margin-top: 0;
  max-width: 1200px;
}

.layout-spacious .profile-avatar {
  width: 160px;
  height: 160px;
  border-width: 5px;
}

.layout-spacious .nickname {
  font-size: 36px;
  margin-bottom: 12px;
}

.layout-spacious .profile-main {
  margin-bottom: 48px;
  gap: 32px;
}

.layout-spacious .profile-stats-bar {
  padding-left: 192px; /* 160 + 32 */
  gap: 60px;
}

.layout-spacious .stat-value {
  font-size: 28px;
}

/* Common Layout Adjustments */
.layout-compact .favorites-grid {
  gap: 16px;
  grid-template-columns: repeat(5, 1fr); /* 紧凑布局5列 */
}

.layout-spacious .favorites-grid {
  gap: 32px;
  grid-template-columns: repeat(3, 1fr); /* 宽松布局3列 */
}

.favorites-grid {
  display: grid;
  gap: 20px;
  padding: 20px 0;
  grid-template-columns: repeat(4, 1fr); /* 默认布局4列 */
}
</style>
