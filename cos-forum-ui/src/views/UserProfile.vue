<template>
  <div class="user-profile-page">
    <Header />
    <div class="container" v-if="userInfo">
      <el-card>
        <div class="profile-header">
          <el-avatar :src="userInfo.avatar" :size="80" />
          <div class="profile-info">
            <h2>{{ userInfo.nickname || userInfo.username }}</h2>
            <p v-if="userInfo.intro">{{ userInfo.intro }}</p>
            <div class="profile-stats">
              <span>作品 {{ userInfo.postCount || 0 }}</span>
              <span>点赞 {{ userInfo.likeCount || 0 }}</span>
              <span>收藏 {{ userInfo.favoriteCount || 0 }}</span>
            </div>
          </div>
        </div>
      </el-card>
      <div class="user-posts">
        <h3>TA的作品</h3>
        <PostList :author-id="userInfo.id" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import request from '@/utils/request'
import Header from '@/components/Header.vue'
import PostList from '@/components/PostList.vue'

const route = useRoute()
const userInfo = ref(null)

const loadUserInfo = async () => {
  try {
    const userId = route.params.id
    userInfo.value = await request.get(`/auth/user/${userId}`)
  } catch (error) {
    console.error('加载用户信息失败:', error)
  }
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.user-profile-page {
  min-height: 100vh;
}

.container {
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
}

.profile-header {
  display: flex;
  gap: 24px;
  padding: 20px 0;
}

.profile-info {
  flex: 1;
}

.profile-info h2 {
  margin: 0 0 8px 0;
  color: #333;
}

.profile-info p {
  color: #606266;
  margin-bottom: 16px;
}

.profile-stats {
  display: flex;
  gap: 24px;
  color: #909399;
}

.user-posts {
  margin-top: 20px;
}

.user-posts h3 {
  margin-bottom: 16px;
  color: #333;
}
</style>
