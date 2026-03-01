import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    meta: { title: '首页' }
  },
  {
    path: '/search/users',
    name: 'SearchUsers',
    component: () => import('@/views/SearchUsers.vue'),
    meta: { title: '用户搜索' }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录', requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { title: '注册', requiresAuth: false }
  },
  {
    path: '/posts',
    name: 'Posts',
    component: () => import('@/views/Posts.vue'),
    meta: { title: '作品列表' }
  },
  {
    path: '/posts/:id',
    name: 'PostDetail',
    component: () => import('@/views/PostDetail.vue'),
    meta: { title: '作品详情' }
  },
  {
    path: '/posts/create',
    name: 'PostCreate',
    component: () => import('@/views/PostCreate.vue'),
    meta: { title: '发布作品', requiresAuth: true }
  },
  {
    path: '/user/:id',
    name: 'UserProfile',
    component: () => import('@/views/UserProfile.vue'),
    meta: { title: '个人主页' }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/views/Profile.vue'),
    meta: { title: '个人设置', requiresAuth: true }
  },
  {
    path: '/favorites',
    name: 'Favorites',
    component: () => import('@/views/Favorites.vue'),
    meta: { title: '我的收藏', requiresAuth: true }
  },
  {
    path: '/favorites/folder/:folderId',
    name: 'FolderDetail',
    component: () => import('@/views/FolderDetail.vue'),
    meta: { title: '收藏夹详情', requiresAuth: false }
  },
  {
    path: '/admin',
    name: 'AdminDashboard',
    component: () => import('@/views/AdminDashboard.vue'),
    meta: { title: '管理员后台', requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/appeals/create',
    name: 'AppealCreate',
    component: () => import('@/views/AppealCreate.vue'),
    meta: { title: '提交申诉', requiresAuth: true }
  },
  {
    path: '/appeals/account',
    name: 'AccountAppeal',
    component: () => import('@/views/AccountAppeal.vue'),
    meta: { title: '账号申诉', requiresAuth: false }
  },
  {
    path: '/appeals/my',
    name: 'MyAppeals',
    component: () => import('@/views/MyAppeals.vue'),
    meta: { title: '我的申诉', requiresAuth: true }
  },
  {
    path: '/notifies',
    name: 'Notifies',
    component: () => import('@/views/Notifies.vue'),
    meta: { title: '我的消息', requiresAuth: true }
  },
  {
    path: '/about',
    name: 'About',
    component: () => import('@/views/About.vue'),
    meta: { title: '关于我们' }
  },
  {
    path: '/contact',
    name: 'Contact',
    component: () => import('@/views/Contact.vue'),
    meta: { title: '联系方式' }
  },
  {
    path: '/disclaimer',
    name: 'Disclaimer',
    component: () => import('@/views/Disclaimer.vue'),
    meta: { title: '免责声明' }
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/NotFound.vue'),
    meta: { title: '404' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach(async (to, from, next) => {
  // 检查是否需要认证
  if (to.meta.requiresAuth) {
    // 动态导入store避免循环依赖
    const { useUserStore } = await import('@/stores/user')
    const userStore = useUserStore()
    const token = localStorage.getItem('token')
    
    if (!token) {
      next({ name: 'Login', query: { redirect: to.fullPath } })
      return
    }
    
    // 账号封禁/禁言即时拦截（基于本地缓存的用户信息）
    try {
      const userInfoRaw = localStorage.getItem('userInfo')
      if (userInfoRaw) {
        const info = JSON.parse(userInfoRaw)
        if (info && info.status !== 0) {
          userStore.logout()
          const { default: routerInstance } = await import('@/router')
          routerInstance.push('/appeals/account')
          return
        }
        // 禁言时禁止进入发布作品页面
        if (info && info.muted && to.name === 'PostCreate') {
          const { ElMessage } = await import('element-plus')
          ElMessage.error('您已被禁言，无法发布作品')
          next({ name: 'AppealCreate' })
          return
        }
      }
    } catch (_) {}
  }

  // 检查是否需要管理员权限（后端会验证，这里只做基本检查）
  if (to.meta.requiresAdmin) {
    // 后端会验证JWT token中的角色，如果权限不足会返回403
    // 前端这里只确保已登录即可
  }
  
  next()
})

export default router
