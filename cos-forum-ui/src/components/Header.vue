<template>
  <el-header class="header">
    <div class="header-content">
      <div class="logo" @click="$router.push('/')">
        <h1>Cosplay论坛</h1>
      </div>
      <el-menu
        mode="horizontal"
        :default-active="activeIndex"
        class="header-menu"
        @select="handleSelect"
      >
        <el-menu-item index="home">首页</el-menu-item>
        <el-menu-item index="posts">作品</el-menu-item>
        <el-menu-item index="topics">版区</el-menu-item>
      </el-menu>
      <div class="header-right">
        <template v-if="userStore.token">
          <el-button type="primary" @click="$router.push('/posts/create')">
            <el-icon><Plus /></el-icon>
            <span>发布作品</span>
          </el-button>
          <el-dropdown @command="handleCommand">
            <span class="user-dropdown">
              <el-avatar :src="userStore.userInfo?.avatar" :size="32" />
              <span class="username">{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="homepage">我的主页</el-dropdown-item>
                <el-dropdown-item command="favorites">我的收藏</el-dropdown-item>
                <el-dropdown-item command="notifies">
                  <span>我的消息</span>
                  <el-badge v-if="unreadCount > 0" :value="unreadCount > 99 ? '99+' : unreadCount" style="margin-left: 8px;" />
                </el-dropdown-item>
                <el-dropdown-item command="profile">个人设置</el-dropdown-item>
                <el-dropdown-item command="appeals">我的申诉</el-dropdown-item>
                <el-dropdown-item v-if="isAdmin" command="admin" divided>后台管理</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <el-button @click="$router.push('/login')">登录</el-button>
          <el-button type="primary" @click="$router.push('/register')">注册</el-button>
        </template>
      </div>
    </div>
  </el-header>
</template>

<script setup>
import { computed, ref, onMounted, onUnmounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { Plus, ArrowDown } from '@element-plus/icons-vue'
import { notifyApi } from '@/api/notify'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// 检查是否为管理员（从userInfo中的roles字段判断）
const isAdmin = computed(() => {
  const userInfo = userStore.userInfo
  if (!userInfo) return false
  
  // 检查roles字段是否包含ADMIN角色
  if (userInfo.roles && Array.isArray(userInfo.roles)) {
    return userInfo.roles.includes('ADMIN')
  }
  
  return false
})

const activeIndex = computed(() => {
  if (route.path === '/') return 'home'
  if (route.path.startsWith('/posts')) return 'posts'
  if (route.path.startsWith('/topics')) return 'topics'
  return ''
})

const handleSelect = (key) => {
  if (key === 'home') router.push('/')
  if (key === 'posts') router.push('/posts')
  if (key === 'topics') router.push('/topics')
}

const unreadCount = ref(0)

const loadUnreadCount = async () => {
  if (!userStore.token) return
  try {
    const count = await notifyApi.getUnreadCount()
    unreadCount.value = count || 0
  } catch (error) {
    console.error('加载未读消息数失败:', error)
  }
}

const handleCommand = (command) => {
  if (command === 'homepage') {
    if (userStore.userInfo?.id) {
      router.push(`/user/${userStore.userInfo.id}`)
    }
  } else if (command === 'favorites') {
    router.push('/favorites')
  } else if (command === 'notifies') {
    router.push('/notifies')
  } else if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'appeals') {
    router.push('/appeals/my')
  } else if (command === 'admin') {
    router.push('/admin')
  } else if (command === 'logout') {
    userStore.logout()
  }
}

// 定期刷新未读消息数
let unreadCountTimer = null

// 监听用户登录状态变化
watch(() => userStore.token, (newToken) => {
  if (newToken) {
    loadUnreadCount()
    // 每30秒刷新一次未读消息数
    if (unreadCountTimer) {
      clearInterval(unreadCountTimer)
    }
    unreadCountTimer = setInterval(loadUnreadCount, 30000)
  } else {
    unreadCount.value = 0
    if (unreadCountTimer) {
      clearInterval(unreadCountTimer)
      unreadCountTimer = null
    }
  }
}, { immediate: true })

onMounted(() => {
  if (userStore.token) {
    loadUnreadCount()
    // 每30秒刷新一次未读消息数
    unreadCountTimer = setInterval(loadUnreadCount, 30000)
  }
})

onUnmounted(() => {
  if (unreadCountTimer) {
    clearInterval(unreadCountTimer)
  }
})
</script>

<style scoped>
.header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 0;
  height: 64px;
  line-height: 64px;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  padding: 0 20px;
}

.logo {
  cursor: pointer;
  margin-right: 40px;
}

.logo h1 {
  font-size: 24px;
  color: #409eff;
  margin: 0;
}

.header-menu {
  flex: 1;
  border-bottom: none;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-dropdown {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 0 12px;
}

.username {
  font-size: 14px;
}
</style>

