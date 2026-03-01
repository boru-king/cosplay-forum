<template>
  <div class="search-users-page">
    <Header />
    <div class="container">
      <div class="header-row">
        <h2><el-icon><User /></el-icon> 用户搜索</h2>
        <div class="keyword">关键词：{{ route.query.keyword || '' }}</div>
      </div>
      
      <div v-if="loading" class="loading-container">
        <el-skeleton :rows="2" animated />
      </div>
      
      <div v-else>
        <div v-if="users.length === 0" class="empty-tip">
          未找到相关用户
        </div>
        <div v-else class="user-grid">
          <div v-for="u in users" :key="u.id" class="user-card" @click="router.push(`/user/${u.id}`)">
            <el-avatar :src="u.avatar" :size="56" />
            <div class="info">
              <div class="name">{{ u.nickname || u.username }}</div>
              <div class="intro" v-if="u.intro">{{ truncateText(u.intro, 60) }}</div>
            </div>
          </div>
        </div>
        
        <div class="pagination">
          <el-pagination
            v-model:current-page="page"
            v-model:page-size="pageSize"
            :total="total"
            layout="total, sizes, prev, pager, next, jumper"
            :page-sizes="[10, 20, 50]"
            @size-change="handleSizeChange"
            @current-change="handlePageChange"
            background
          />
        </div>
      </div>
    </div>
  </div>
 </template>

<script setup>
import { ref, watch, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import Header from '@/components/Header.vue'
import request from '@/utils/request'
import { adminApi } from '@/api/admin'
import { User } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const isAdmin = computed(() => userStore.userInfo?.roles?.includes('ADMIN'))

const users = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(20)
const total = ref(0)

const truncateText = (text, max) => {
  if (!text) return ''
  return text.length > max ? text.slice(0, max) + '...' : text
}

const fetchUsers = async () => {
  const kwRaw = route.query.keyword || ''
  const kw = String(kwRaw).trim().replace(/\s+/g, '')
  if (!kw) {
    users.value = []
    total.value = 0
    return
  }
  loading.value = true
  try {
    const tasks = [
      request.get('/auth/users/search', { params: { keyword: kw, page: page.value, pageSize: pageSize.value } })
    ]
    // 管理员补充搜索，尽可能命中
    if (isAdmin.value) {
      tasks.push(adminApi.getUserList({ page: page.value, pageSize: pageSize.value, keyword: kw }))
    }
    const results = await Promise.allSettled(tasks)
    let merged = []
    let count = 0
    for (const r of results) {
      if (r.status === 'fulfilled') {
        const rec = r.value.records || []
        merged.push(...rec)
        count = Math.max(count, r.value.total || rec.length)
      }
    }
    const seen = new Set()
    users.value = merged.filter(u => {
      const id = u.id
      if (seen.has(id)) return false
      seen.add(id)
      return true
    })
    total.value = count
  } catch (e) {
    users.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const handlePageChange = () => {
  fetchUsers()
}
const handleSizeChange = () => {
  page.value = 1
  fetchUsers()
}

watch(() => route.query.keyword, () => {
  page.value = 1
  fetchUsers()
})

onMounted(() => {
  fetchUsers()
})
</script>

<style scoped>
.search-users-page {
  min-height: 100vh;
  background: var(--bg-body);
}
.container {
  max-width: var(--container-width);
  margin: 0 auto;
  padding: 20px;
}
.header-row {
  display: flex;
  align-items: baseline;
  gap: 12px;
  margin-bottom: 12px;
}
.keyword {
  color: var(--text-secondary);
}
.user-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}
.user-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border: 1px solid var(--border-color-lighter);
  border-radius: 8px;
  background: var(--bg-surface);
  cursor: pointer;
}
.user-card .name {
  font-weight: 600;
}
.user-card .intro {
  font-size: 12px;
  color: var(--text-secondary);
}
.empty-tip {
  color: var(--text-secondary);
  padding: 8px 0;
}
.pagination {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
