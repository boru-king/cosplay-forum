<template>
  <div class="home">
    <Header />
    
    <!-- 顶部 Banner 区域已移除 -->

    <div class="container main-container">
      <el-row :gutter="20">
        <!-- 左侧主要内容区 -->
        <el-col :xs="24" :sm="24" :md="17" :lg="17" :xl="17">
          <div class="main-content">
            <!-- 分区导航 -->
            <div class="section-tabs">
              <el-tabs v-model="activeTab" @tab-click="handleTabClick" class="custom-tabs">
                <el-tab-pane label="全部推荐" name="all">
                  <template #label>
                    <span class="tab-label"><el-icon><Compass /></el-icon> 全部推荐</span>
                  </template>
                </el-tab-pane>
                <el-tab-pane label="技巧" name="技巧">
                  <template #label>
                    <span class="tab-label"><el-icon><MagicStick /></el-icon> 技巧</span>
                  </template>
                </el-tab-pane>
                <el-tab-pane label="妆造" name="妆造">
                  <template #label>
                    <span class="tab-label"><el-icon><Brush /></el-icon> 妆造</span>
                  </template>
                </el-tab-pane>
                <el-tab-pane label="展会" name="展会">
                  <template #label>
                    <span class="tab-label"><el-icon><Ticket /></el-icon> 展会</span>
                  </template>
                </el-tab-pane>
                <el-tab-pane label="闲聊" name="其他">
                  <template #label>
                    <span class="tab-label"><el-icon><ChatDotSquare /></el-icon> 闲聊</span>
                  </template>
                </el-tab-pane>
                <el-tab-pane v-if="userStore.token" label="关注" name="follow">
                  <template #label>
                    <span class="tab-label"><el-icon><User /></el-icon> 关注</span>
                  </template>
                </el-tab-pane>
              </el-tabs>
              
              <div class="sort-filter">
                <el-radio-group v-model="sortBy" size="small" @change="handleSortChange">
                  <el-radio-button label="hot">🔥 热门</el-radio-button>
                  <el-radio-button label="newest">⏱️ 最新</el-radio-button>
                </el-radio-group>
              </div>
            </div>

            <!-- 置顶作品区域（可折叠） -->
            <div v-if="hasPinnedPosts && !['all', 'follow'].includes(activeTab)" class="pinned-section">
              <el-collapse v-model="pinnedActiveNames">
                <el-collapse-item name="pinned">
                  <template #title>
                    <div class="pinned-header">
                      <el-icon class="pinned-icon"><Top /></el-icon>
                      <span class="pinned-title">置顶作品</span>
                      <el-tag size="small" type="danger" effect="plain" class="pinned-count">{{ pinnedPosts.length }}</el-tag>
                    </div>
                  </template>
                  <div class="pinned-list">
                    <div v-for="post in pinnedPosts" :key="post.id" class="pinned-item" @click="router.push(`/posts/${post.id}`)">
                      <el-tag size="small" type="danger" effect="dark" class="pinned-badge">置顶</el-tag>
                      <span class="pinned-post-title">{{ post.title }}</span>
                      <span class="pinned-post-meta">
                        <el-icon><View /></el-icon> {{ post.viewCount }}
                      </span>
                    </div>
                  </div>
                </el-collapse-item>
              </el-collapse>
            </div>

            <!-- 帖子列表 -->
            <div class="post-list-wrapper">
              <div v-if="route.query.keyword || route.query.tag" class="filter-status">
                <el-alert
                  v-if="route.query.keyword"
                  :title="`🔍 搜索结果：${route.query.keyword}`"
                  type="info"
                  close-text="清除"
                  @close="clearSearch"
                  class="filter-alert"
                />
                <el-alert
                  v-if="route.query.tag"
                  :title="`🏷️ 标签：${route.query.tag}`"
                  type="success"
                  close-text="清除"
                  @close="clearTag"
                  class="filter-alert"
                />
              </div>

              <div v-if="route.query.keyword && userResults.length > 0" class="user-search-section">
                <div class="user-section-header">
                  <span class="title">相关用户</span>
                  <el-link type="primary" @click="router.push(`/search/users?keyword=${route.query.keyword}`)">查看全部</el-link>
                </div>
                <div class="user-cards">
                  <div v-for="u in userResults" :key="u.id" class="user-card" @click="router.push(`/user/${u.id}`)">
                    <el-avatar :src="u.avatar" :size="48" />
                    <div class="info">
                      <div class="name">{{ u.nickname || u.username }}</div>
                      <div class="intro" v-if="u.intro">{{ truncateText(u.intro, 36) }}</div>
                    </div>
                  </div>
                </div>
              </div>
              <div v-else-if="route.query.keyword" class="user-search-empty">
                未找到相关用户
                <el-link type="primary" @click="router.push(`/search/users?keyword=${route.query.keyword}`)">尝试查看全部</el-link>
              </div>

              <PostList 
                :key="listKey"  
                :query-params="queryParams" 
                layout="feed" 
              />
            </div>
          </div>
        </el-col>

        <!-- 右侧侧边栏 -->
        <el-col :xs="24" :sm="24" :md="7" :lg="7" :xl="7" class="hidden-sm-and-down">
          <div class="sidebar">
            <!-- 用户卡片 -->
            <el-card class="sidebar-card user-card" :body-style="{ padding: '0px' }" shadow="hover">
              <div v-if="userStore.token" class="user-info-widget">
                <div class="user-bg"></div>
                <div class="user-content-wrapper">
                  <div class="user-main">
                    <el-avatar :src="userStore.userInfo?.avatar" :size="64" class="user-avatar" />
                    <div class="user-names">
                      <div class="nickname">{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</div>
                      <div class="role-badge">
                        <el-tag size="small" effect="dark" round>
                          {{ isAdmin ? '管理员' : 'Coser' }}
                        </el-tag>
                        <el-tag v-if="userStore.userInfo?.muted" size="small" type="danger" effect="dark" round style="margin-left: 4px;">
                          禁言中
                        </el-tag>
                        <el-tag v-if="userStore.userInfo?.warnCount > 0" size="small" type="warning" effect="dark" round style="margin-left: 4px;">
                          已警告
                        </el-tag>
                      </div>
                    </div>
                  </div>
                  <div class="user-stats-row">
                    <div class="stat-item" @click="router.push(`/user/${userStore.userInfo.id}?tab=posts`)">
                      <div class="num">{{ userStats.postCount }}</div>
                      <div class="label">作品</div>
                    </div>
                    <div class="stat-item clickable" @click="showUserList('following')">
                      <div class="num">{{ userStats.followingCount }}</div>
                      <div class="label">关注</div>
                    </div>
                    <div class="stat-item clickable" @click="showUserList('followers')">
                      <div class="num">{{ userStats.followerCount }}</div>
                      <div class="label">粉丝</div>
                    </div>
                  </div>
                  <div class="user-actions">
                    <el-button 
                      type="primary" 
                      round 
                      block 
                      :disabled="userStore.userInfo?.muted"
                      @click="router.push('/posts/create')">
                      <el-icon><EditPen /></el-icon> 发布作品
                    </el-button>
                    <div class="user-menu-grid">
                      <div class="menu-item" @click="router.push(`/user/${userStore.userInfo.id}`)">
                        <el-icon><User /></el-icon>
                        <span>主页</span>
                      </div>
                      <div class="menu-item" @click="router.push('/favorites')">
                        <el-icon><Star /></el-icon>
                        <span>收藏</span>
                      </div>
                      <div class="menu-item" @click="router.push('/notifies')">
                        <el-badge v-if="unreadCount > 0" :value="unreadCount" is-dot class="menu-badge">
                          <el-icon><Bell /></el-icon>
                        </el-badge>
                        <el-icon v-else><Bell /></el-icon>
                        <span>消息</span>
                      </div>
                      <div class="menu-item" @click="router.push('/profile')">
                        <el-icon><Setting /></el-icon>
                        <span>设置</span>
                      </div>
                      <div class="menu-item" @click="router.push('/appeals/my')">
                        <el-icon><Warning /></el-icon>
                        <span>申诉</span>
                      </div>
                      <div v-if="isAdmin" class="menu-item" @click="router.push('/admin')">
                        <el-icon><Monitor /></el-icon>
                        <span>管理</span>
                      </div>
                      <div class="menu-item logout" @click="handleLogout">
                        <el-icon><SwitchButton /></el-icon>
                        <span>退出</span>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
              <div v-else class="guest-widget">
                <div class="welcome-text">
                  <h3>欢迎来到 Cosplay Forum</h3>
                  <p>加入我们，分享你的 Cosplay 作品！</p>
                </div>
                <div class="auth-buttons">
                  <el-button type="primary" @click="router.push('/login')">登录</el-button>
                  <el-button @click="router.push('/register')">注册</el-button>
                </div>
              </div>
            </el-card>

            <!-- 热门标签 -->
            <el-card class="sidebar-card hot-tags-card" shadow="hover">
              <template #header>
                <div class="card-header">
                  <span><el-icon><CollectionTag /></el-icon> 热门标签</span>
                </div>
              </template>
              <TagCloud />
            </el-card>
            
            <!-- 底部信息 -->
            <div class="footer-links">
              <p>© 2026 Cosplay Forum</p>
              <p>Designed for Cosplayers</p>
              <p>
                <el-link type="info" underline="hover" @click="router.push('/about')">关于我们</el-link> · 
                <el-link type="info" underline="hover" @click="router.push('/contact')">联系方式</el-link> · 
                <el-link type="info" underline="hover" @click="router.push('/disclaimer')">免责声明</el-link>
              </p>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <UserListDialog
      v-model="userListDialogVisible"
      :type="userListType"
      :user-id="userStore.userInfo?.id"
    />
  </div>
</template>

<script setup>
import { ref, computed, onUnmounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import Header from '@/components/Header.vue'
import PostList from '@/components/PostList.vue'
import TagCloud from '@/components/TagCloud.vue'
import UserListDialog from '@/components/UserListDialog.vue'
import request from '@/utils/request'

import { notifyApi } from '@/api/notify'
import { followApi } from '@/api/follow'
import { postApi } from '@/api/post' // 假设有 postApi
import { adminApi } from '@/api/admin'
import { 
  Compass, CollectionTag, MagicStick, Brush, Ticket, 
  ChatDotSquare, EditPen, Bell, User, Star, Setting,
  Warning, Monitor, SwitchButton, Top, View
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const userResults = ref([])
const loadingUsers = ref(false)

const unreadCount = ref(0)
let unreadCountTimer = null

// 置顶作品相关
const pinnedPosts = ref([])
const pinnedActiveNames = ref(['pinned']) // 默认展开
const hasPinnedPosts = computed(() => pinnedPosts.value.length > 0)

// 用户统计数据
const userStats = ref({
  postCount: 0,
  followerCount: 0,
  followingCount: 0
})

// 用户列表弹窗
const userListDialogVisible = ref(false)
const userListType = ref('followers') // followers or following

const loadUserStats = async () => {
  if (!userStore.token || !userStore.userInfo?.id) return
  try {
    const followStats = await followApi.getFollowStats(userStore.userInfo.id)
    userStats.value.followerCount = followStats.followerCount || 0
    userStats.value.followingCount = followStats.followingCount || 0

    const homeInfo = await request.get(`/auth/user/${userStore.userInfo.id}`)
    userStats.value.postCount = homeInfo.postCount || 0

    if (homeInfo.postCount != null) {
      userStore.userInfo.postCount = homeInfo.postCount
    }
  } catch (error) {
    console.error('加载用户统计数据失败:', error)
  }
}

const showUserList = (type) => {
  if (!userStore.token) return
  userListType.value = type
  userListDialogVisible.value = true
}

const loadUnreadCount = async () => {
  if (!userStore.token) return
  try {
    const count = await notifyApi.getUnreadCount()
    unreadCount.value = count || 0
  } catch (error) {
    console.error('加载未读消息数失败:', error)
  }
}

const handleLogout = () => {
  userStore.logout()
}

// 监听用户登录状态变化
watch(() => userStore.token, (newToken) => {
  if (newToken) {
    loadUnreadCount()
    loadUserStats()
    if (unreadCountTimer) clearInterval(unreadCountTimer)
    unreadCountTimer = setInterval(loadUnreadCount, 30000)
  } else {
    unreadCount.value = 0
    userStats.value = { postCount: 0, followerCount: 0, followingCount: 0 }
    if (unreadCountTimer) {
      clearInterval(unreadCountTimer)
      unreadCountTimer = null
    }
  }
}, { immediate: true })

onUnmounted(() => {
  if (unreadCountTimer) {
    clearInterval(unreadCountTimer)
  }
})

// 登录状态下，首页挂载时刷新一次用户资料，确保禁言/封禁状态及时更新
if (userStore.token) {
  userStore.getProfile().catch(() => {})
}


// 状态管理
const activeTab = ref('all')
const sortBy = ref('hot')
const listKey = ref(0) // 用于强制刷新列表

// 计算查询参数
const queryParams = computed(() => {
  const params = {
    sortBy: sortBy.value,
    pageSize: 20,
    keyword: route.query.keyword
  }
  
  if (route.query.tag) {
    params.tags = [route.query.tag]
  }
  
  if (activeTab.value === 'follow') {
    params.onlyFollowed = true
    params.excludePinned = true // 关注页不需要置顶
  } else if (activeTab.value !== 'all' && !route.query.tag && !route.query.keyword) {
    params.section = activeTab.value
    params.excludePinned = true
  } else {
  }
  
  return params
})

// 加载置顶作品
const loadPinnedPosts = async () => {
  // 只有在具体版块才加载置顶
  if (['all', 'follow'].includes(activeTab.value)) {
    pinnedPosts.value = []
    return
  }
  
  try {
    // 假设后端有获取置顶作品的接口，或者通过通用接口筛选
    // 这里复用 queryPosts 接口，但只查置顶
    const res = await request.get('/posts/pinned', {
      params: {
        section: activeTab.value,
        page: 1,
        pageSize: 5 // 只显示前5个
      }
    })
    pinnedPosts.value = res.records || []
  } catch (error) {
    console.error('加载置顶作品失败:', error)
  }
}

// 监听 tab 变化加载置顶
watch(activeTab, () => {
  loadPinnedPosts()
})

// 初始加载
loadPinnedPosts()

const isAdmin = computed(() => {
  return userStore.userInfo?.roles?.includes('ADMIN')
})

// 事件处理
const handleTabClick = () => {
  // 切换标签时重置排序为默认（或者保持，看需求，这里保持）
  listKey.value++ // 强制刷新列表
}

const handleSortChange = () => {
  listKey.value++ // 强制刷新列表
}

const clearSearch = () => {
  const query = { ...route.query }
  delete query.keyword
  router.replace({ query })
}

const clearTag = () => {
  const query = { ...route.query }
  delete query.tag
  router.replace({ query })
}

const loadUserSearch = async () => {
  if (!route.query.keyword) {
    userResults.value = []
    return
  }
  loadingUsers.value = true
  try {
    const kw = String(route.query.keyword).trim().replace(/\s+/g, '')
    const tasks = [
      request.get('/auth/users/search', { params: { keyword: kw, page: 1, pageSize: 8 } })
    ]
    if (isAdmin.value) {
      tasks.push(adminApi.getUserList({ page: 1, pageSize: 8, keyword: kw }))
    }
    const results = await Promise.allSettled(tasks)
    const list = []
    for (const r of results) {
      if (r.status === 'fulfilled' && r.value?.records?.length) {
        list.push(...r.value.records)
      }
    }
    const seen = new Set()
    userResults.value = list.filter(u => {
      const id = u.id
      if (seen.has(id)) return false
      seen.add(id)
      return true
    })
  } catch (e) {
    userResults.value = []
  } finally {
    loadingUsers.value = false
  }
}

const truncateText = (text, max) => {
  if (!text) return ''
  const s = String(text)
  return s.length > max ? s.slice(0, max) + '...' : s
}

watch(() => route.query.keyword, (kw) => {
  if (kw) {
    activeTab.value = 'all'
    listKey.value++
  }
  loadUserSearch()
})
loadUserSearch()
</script>

<style scoped>
.home {
  min-height: 100vh;
  background-color: var(--bg-body);
}



.main-container {
  padding-bottom: 40px;
}

/* 分区 Tabs 样式 */
.section-tabs {
  background: var(--bg-surface);
  border-radius: var(--radius-md);
  padding: 12px 20px 0;
  margin-bottom: 16px;
  box-shadow: var(--shadow-sm);
  display: flex;
  justify-content: space-between;
  align-items: center;
  position: sticky;
  top: var(--header-height);
  z-index: 900;
}

.custom-tabs {
  flex: 1;
}

:deep(.el-tabs__header) {
  margin: 0;
}

:deep(.el-tabs__nav-wrap::after) {
  height: 0;
}

:deep(.el-tabs__item) {
  font-size: 15px;
  font-weight: 500;
  height: 48px;
}

.tab-label {
  display: flex;
  align-items: center;
  gap: 6px;
}

.sort-filter {
  margin-bottom: 10px; /* 对齐 Tabs */
}

.filter-status {
  margin-bottom: 16px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.filter-alert {
  margin: 0;
}

.user-search-section {
  margin-bottom: 12px;
  background: var(--bg-surface);
  border-radius: var(--radius-md);
  padding: 10px 12px;
  box-shadow: var(--shadow-sm);
}
.user-section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}
.user-section-header .title {
  font-weight: 600;
}
.user-cards {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
}
.user-card {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px;
  border: 1px solid var(--border-color-lighter);
  border-radius: 8px;
  cursor: pointer;
}
.user-card .info .name {
  font-weight: 500;
}
.user-card .info .intro {
  font-size: 12px;
  color: var(--text-secondary);
}
.user-search-empty {
  margin-bottom: 12px;
  padding: 10px 12px;
  color: var(--text-secondary);
}
/* 置顶作品区域 */
.pinned-section {
  background: #fff;
  border-radius: 8px;
  margin-bottom: 16px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
  overflow: hidden;
}

.pinned-header {
  display: flex;
  align-items: center;
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.pinned-icon {
  margin-right: 6px;
  color: #f56c6c;
}

.pinned-count {
  margin-left: 8px;
  transform: scale(0.9);
}

.pinned-list {
  padding: 0 16px 12px;
}

.pinned-item {
  display: flex;
  align-items: center;
  padding: 8px 0;
  cursor: pointer;
  border-bottom: 1px dashed #ebeef5;
  transition: all 0.2s;
}

.pinned-item:last-child {
  border-bottom: none;
}

.pinned-item:hover {
  background-color: #f9fafc;
  padding-left: 8px;
}

.pinned-badge {
  margin-right: 8px;
  flex-shrink: 0;
}

.pinned-post-title {
  flex: 1;
  font-size: 14px;
  color: #606266;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  margin-right: 12px;
}

.pinned-item:hover .pinned-post-title {
  color: var(--primary-color);
}

.pinned-post-meta {
  font-size: 12px;
  color: #909399;
  display: flex;
  align-items: center;
  gap: 4px;
  flex-shrink: 0;
}

/* 侧边栏样式 */
.sidebar {
  position: sticky;
  top: 84px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.sidebar-card {
  border-radius: var(--radius-md);
  border: none;
  background: var(--bg-surface);
  overflow: hidden;
}

.user-content-wrapper {
  padding: 6px;
}

.card-header {
  display: flex;
  align-items: center;
  font-weight: 600;
  font-size: 16px;
  color: var(--text-primary);
}

.card-header .el-icon {
  margin-right: 6px;
  color: var(--primary-color);
}

/* 用户卡片 */
.user-info-widget {
  position: relative;
}

.user-bg {
  height: 60px;
  background: linear-gradient(135deg, var(--primary-color), var(--secondary-color));
}

.user-main {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-top: -32px;
  position: relative;
  z-index: 1;
}

.user-avatar {
  border: 4px solid var(--bg-surface);
  box-shadow: var(--shadow-sm);
}

.user-names {
  text-align: center;
  margin-top: 8px;
}

.nickname {
  font-weight: 600;
  font-size: 16px;
  color: var(--text-primary);
}

.role-badge {
  margin-top: 4px;
}

.user-stats-row {
  display: flex;
  justify-content: space-between;
  margin: 16px 0;
  padding: 0 4px;
  gap: 12px;
}

.stat-item {
  text-align: center;
  cursor: pointer;
  transition: opacity 0.2s;
  flex: 1;
}

.stat-item:hover .num,
.stat-item:hover .label {
  color: var(--primary-color);
}

.stat-item .num {
  font-weight: 700;
  font-size: 18px;
  color: var(--text-primary);
}

.stat-item .label {
  font-size: 12px;
  color: var(--text-secondary);
}

.guest-widget {
  text-align: center;
  padding: 10px 0;
}

.welcome-text h3 {
  margin: 0 0 8px;
  font-size: 18px;
}

.welcome-text p {
  color: var(--text-secondary);
  font-size: 14px;
  margin-bottom: 20px;
}

.auth-buttons {
  display: flex;
  gap: 10px;
  justify-content: center;
}

.user-actions {
  margin-top: 12px;
  display: flex;
  flex-direction: column;
  gap: 20px;
  padding: 0 2px;
}

.user-menu-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  padding: 0 0 8px;
}

.menu-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 6px 2px;
  cursor: pointer;
  border-radius: 8px;
  transition: all 0.2s;
  color: var(--text-regular);
  font-size: 12px;
  gap: 4px;
}

.menu-item:hover {
  background-color: var(--bg-hover);
  color: var(--primary-color);
}

.menu-item .el-icon {
  font-size: 20px;
}

.menu-item.logout:hover {
  color: var(--el-color-danger);
  background-color: var(--el-color-danger-light-9);
}

.menu-badge :deep(.el-badge__content.is-dot) {
  right: 0;
  top: 0;
}

/* 热门标签 */

/* 底部链接 */
.footer-links {
  text-align: center;
  font-size: 12px;
  color: var(--text-secondary);
  line-height: 1.8;
  padding: 0 10px;
}

/* Overrides block removed */
</style>
