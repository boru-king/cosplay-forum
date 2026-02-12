<template>
  <div class="home">
    <Header />
    
    <!-- 顶部 Banner 区域 -->
    <div class="banner-section">
      <div class="container">
        <el-carousel :interval="5000" type="card" height="200px">
          <el-carousel-item v-for="item in banners" :key="item.id">
            <div class="banner-item" :style="{ backgroundImage: `url(${item.image})` }">
              <div class="banner-content">
                <h3>{{ item.title }}</h3>
                <p>{{ item.subtitle }}</p>
              </div>
            </div>
          </el-carousel-item>
        </el-carousel>
      </div>
    </div>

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
                <el-tab-pane label="角色扮演技巧" name="技巧">
                  <template #label>
                    <span class="tab-label"><el-icon><MagicStick /></el-icon> 技巧</span>
                  </template>
                </el-tab-pane>
                <el-tab-pane label="妆造教程" name="妆造">
                  <template #label>
                    <span class="tab-label"><el-icon><Brush /></el-icon> 妆造</span>
                  </template>
                </el-tab-pane>
                <el-tab-pane label="展会信息" name="展会">
                  <template #label>
                    <span class="tab-label"><el-icon><Ticket /></el-icon> 展会</span>
                  </template>
                </el-tab-pane>
                <el-tab-pane label="闲聊" name="其他">
                  <template #label>
                    <span class="tab-label"><el-icon><ChatDotSquare /></el-icon> 闲聊</span>
                  </template>
                </el-tab-pane>
              </el-tabs>
              
              <div class="sort-filter">
                <el-radio-group v-model="sortBy" size="small" @change="handleSortChange">
                  <el-radio-button label="heat">🔥 热门</el-radio-button>
                  <el-radio-button label="time">⏱️ 最新</el-radio-button>
                </el-radio-group>
              </div>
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

              <PostList 
                :key="listKey"  
                :query-params="queryParams" 
                :preview-limit="20" 
                layout="feed" 
              />
            </div>
          </div>
        </el-col>

        <!-- 右侧侧边栏 -->
        <el-col :xs="24" :sm="24" :md="7" :lg="7" :xl="7" class="hidden-sm-and-down">
          <div class="sidebar">
            <!-- 用户卡片 -->
            <el-card class="sidebar-card user-card" shadow="hover">
              <div v-if="userStore.token" class="user-info-widget">
                <div class="user-bg"></div>
                <div class="user-main">
                  <el-avatar :src="userStore.userInfo?.avatar" :size="64" class="user-avatar" />
                  <div class="user-names">
                    <div class="nickname">{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</div>
                    <div class="role-badge">
                      <el-tag size="small" effect="dark" round>
                        {{ isAdmin ? '管理员' : 'Coser' }}
                      </el-tag>
                    </div>
                  </div>
                </div>
                <div class="user-stats-row">
                  <div class="stat-item">
                    <div class="num">0</div>
                    <div class="label">作品</div>
                  </div>
                  <div class="stat-item">
                    <div class="num">0</div>
                    <div class="label">关注</div>
                  </div>
                  <div class="stat-item">
                    <div class="num">0</div>
                    <div class="label">粉丝</div>
                  </div>
                </div>
                <div class="user-actions">
                  <el-button type="primary" round block @click="router.push('/posts/create')">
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
            
            <!-- 站点公告 -->
            <el-card class="sidebar-card notice-card" shadow="hover">
              <template #header>
                <div class="card-header">
                  <span><el-icon><Bell /></el-icon> 站点公告</span>
                </div>
              </template>
              <div class="notice-list">
                <div class="notice-item">
                  <el-tag size="small" type="danger" effect="plain">公告</el-tag>
                  <span class="notice-title">Cosplay 社区规范 v1.0 发布</span>
                </div>
                <div class="notice-item">
                  <el-tag size="small" type="warning" effect="plain">活动</el-tag>
                  <span class="notice-title">夏日祭 Cosplay 摄影大赛开启！</span>
                </div>
                <div class="notice-item">
                  <el-tag size="small" type="success" effect="plain">更新</el-tag>
                  <span class="notice-title">新版编辑器功能上线说明</span>
                </div>
              </div>
            </el-card>

            <!-- 底部信息 -->
            <div class="footer-links">
              <p>© 2024 Cosplay Forum</p>
              <p>Designed for Cosplayers</p>
              <p>
                <el-link type="info" :underline="false">关于我们</el-link> · 
                <el-link type="info" :underline="false">联系方式</el-link> · 
                <el-link type="info" :underline="false">免责声明</el-link>
              </p>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import Header from '@/components/Header.vue'
import PostList from '@/components/PostList.vue'
import TagCloud from '@/components/TagCloud.vue'
import { postApi } from '@/api/post'
import { notifyApi } from '@/api/notify'
import { 
  Compass, CollectionTag, MagicStick, Brush, Ticket, 
  ChatDotSquare, EditPen, Bell, User, Star, Setting,
  Warning, Monitor, SwitchButton
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const unreadCount = ref(0)
let unreadCountTimer = null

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
    if (unreadCountTimer) clearInterval(unreadCountTimer)
    unreadCountTimer = setInterval(loadUnreadCount, 30000)
  } else {
    unreadCount.value = 0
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

// Banner 数据
const banners = ref([])

const loadBanners = async () => {
  try {
    const res = await postApi.getFeaturedPosts(null, 1, 5)
    const posts = res.rows || res
    if (posts && posts.length > 0) {
      banners.value = posts.map(post => ({
        id: post.id,
        title: post.title,
        subtitle: post.content?.substring(0, 30) + '...',
        image: post.coverImage || 'https://placeholder.co/800x400/409EFF/FFFFFF?text=Cosplay+Forum'
      }))
    } else {
      // Fallback if no featured posts
      banners.value = [
        { id: 1, title: '欢迎来到 Cosplay 论坛', subtitle: '分享你的 Cosplay 作品', image: 'https://placeholder.co/800x400/409EFF/FFFFFF?text=Welcome' }
      ]
    }
  } catch (error) {
    console.error('Failed to load banners:', error)
    // Fallback on error
    banners.value = [
      { id: 1, title: '欢迎来到 Cosplay 论坛', subtitle: '分享你的 Cosplay 作品', image: 'https://placeholder.co/800x400/409EFF/FFFFFF?text=Welcome' }
    ]
  }
}

onMounted(() => {
  loadBanners()
})

// 状态管理
const activeTab = ref('all')
const sortBy = ref('heat')
const listKey = ref(0) // 用于强制刷新列表

// 计算查询参数
const queryParams = computed(() => {
  const params = {
    sortBy: sortBy.value,
    pageSize: 10,
    keyword: route.query.keyword
  }
  
  if (route.query.tag) {
    params.tags = [route.query.tag]
  }
  
  if (activeTab.value !== 'all') {
    params.section = activeTab.value
  }
  
  return params
})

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
</script>

<style scoped>
.home {
  min-height: 100vh;
  background-color: var(--bg-body);
}

/* Banner 样式 */
.banner-section {
  background: linear-gradient(to bottom, #fff, var(--bg-body));
  padding: 20px 0;
  margin-bottom: 10px;
}

.banner-item {
  height: 100%;
  background-size: cover;
  background-position: center;
  border-radius: var(--radius-lg);
  position: relative;
  display: flex;
  align-items: flex-end;
  overflow: hidden;
}

.banner-item::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(to top, rgba(0,0,0,0.7), transparent);
}

.banner-content {
  position: relative;
  z-index: 1;
  padding: 24px;
  color: #fff;
}

.banner-content h3 {
  margin: 0 0 8px 0;
  font-size: 24px;
  font-weight: 700;
  text-shadow: 0 2px 4px rgba(0,0,0,0.3);
}

.banner-content p {
  margin: 0;
  font-size: 14px;
  opacity: 0.9;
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
  margin: -20px -20px 0;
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
  justify-content: space-around;
  margin: 20px 0;
  padding: 0 10px;
}

.stat-item {
  text-align: center;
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
  margin-top: 16px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.user-menu-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 8px;
}

.menu-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 8px 4px;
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

/* 公告列表 */
.notice-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.notice-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  cursor: pointer;
  transition: color 0.2s;
}

.notice-item:hover .notice-title {
  color: var(--primary-color);
}

.notice-title {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  color: var(--text-regular);
}

/* 底部链接 */
.footer-links {
  text-align: center;
  font-size: 12px;
  color: var(--text-secondary);
  line-height: 1.8;
  padding: 0 10px;
}
</style>
