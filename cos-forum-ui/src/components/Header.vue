<template>
  <el-header class="header">
    <div class="header-content">
      <div class="logo" @click="$router.push('/')">
        <h1>Cosplay论坛</h1>
      </div>
      
      <div class="search-bar" ref="searchBarRef">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索作品/用户..."
          :prefix-icon="Search"
          @keyup.enter="handleSearch"
          @focus="handleFocus"
          clearable
          @clear="handleSearch"
          class="search-input"
        />
        
        <!-- 搜索发现/历史面板 -->
        <div v-show="showSearchPanel" class="search-panel">
          <!-- 搜索历史 -->
          <div v-if="userStore.token && historyList.length > 0" class="panel-section">
            <div class="section-header">
              <span class="title"><el-icon><Clock /></el-icon> 搜索历史</span>
              <el-button link type="info" size="small" @click="clearHistory">
                <el-icon><Delete /></el-icon> 清空
              </el-button>
            </div>
            <div class="history-tags">
              <el-tag
                v-for="item in historyList"
                :key="item"
                class="history-item"
                type="info"
                effect="plain"
                round
                @click="applySearch(item)"
              >
                {{ item }}
              </el-tag>
            </div>
          </div>

          <!-- 热门搜索 -->
          <div v-if="hotList.length > 0" class="panel-section">
            <div class="section-header">
              <span class="title"><el-icon><HotWater /></el-icon> 热门搜索</span>
            </div>
            <div class="hot-list">
              <div 
                v-for="(item, index) in hotList" 
                :key="item" 
                class="hot-item"
                @click="applySearch(item)"
              >
                <span :class="['rank-num', index < 3 ? 'top-rank' : '']">{{ index + 1 }}</span>
                <span class="keyword">{{ item }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div style="flex: 1"></div>
      <div class="header-right">
        <template v-if="!userStore.token">
          <el-button @click="$router.push('/login')">登录</el-button>
          <el-button type="primary" @click="$router.push('/register')">注册</el-button>
        </template>
      </div>
    </div>
  </el-header>
</template>

<script setup>
import { computed, ref, watch, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { Search, Clock, Delete, TrendCharts } from '@element-plus/icons-vue'
import { searchApi } from '@/api/search'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const searchKeyword = ref(route.query.keyword || '')
const searchBarRef = ref(null)
const showSearchPanel = ref(false)
const historyList = ref([])
const hotList = ref([])

const loadHistory = async () => {
  if (userStore.token) {
    try {
      const res = await searchApi.getHistory()
      historyList.value = res || []
    } catch (e) {
      console.error(e)
    }
  }
}

const loadHot = async () => {
  try {
    const res = await searchApi.getHotKeywords()
    hotList.value = res || []
  } catch (e) {
    console.error(e)
  }
}

const handleFocus = () => {
  loadHistory()
  if (hotList.value.length === 0) {
    loadHot()
  }
  showSearchPanel.value = true
}

const applySearch = (keyword) => {
  searchKeyword.value = keyword
  handleSearch()
  showSearchPanel.value = false
}

const clearHistory = async () => {
  try {
    await searchApi.clearHistory()
    historyList.value = []
  } catch (e) {}
}

// 点击外部关闭
const handleClickOutside = (event) => {
  if (searchBarRef.value && !searchBarRef.value.contains(event.target)) {
    showSearchPanel.value = false
  }
}

onMounted(() => {
  document.addEventListener('click', handleClickOutside)
  loadHot()
})

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside)
})

const handleSearch = () => {
  const query = { ...route.query }
  // 清除 tag 参数，因为 keyword 搜索通常是全局的
  delete query.tag 
  
  if (searchKeyword.value) {
    query.keyword = searchKeyword.value
    showSearchPanel.value = false
  } else {
    delete query.keyword
  }
  
  if (route.path !== '/') {
    router.push({ path: '/', query: { keyword: searchKeyword.value } })
  } else {
    router.replace({ query })
  }
}

watch(() => route.query.keyword, (newVal) => {
  searchKeyword.value = newVal || ''
})
</script>

<style scoped>
.header {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  box-shadow: var(--shadow-sm);
  padding: 0;
  height: var(--header-height);
  line-height: var(--header-height);
  position: sticky;
  top: 0;
  z-index: 1000;
  border-bottom: 1px solid var(--border-color-light);
}

.header-content {
  max-width: var(--container-width);
  margin: 0 auto;
  display: flex;
  align-items: center;
  padding: 0 20px;
  height: 100%;
}

.logo {
  cursor: pointer;
  margin-right: 48px;
  display: flex;
  align-items: center;
}

.logo h1 {
  font-size: 22px;
  background: linear-gradient(120deg, var(--primary-color), var(--primary-active));
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  margin: 0;
  font-weight: 700;
  letter-spacing: -0.5px;
}

.search-bar {
  margin-left: 48px;
  width: 300px;
  position: relative;
}

.search-input :deep(.el-input__wrapper) {
  border-radius: 20px;
  background-color: var(--bg-surface-variant);
  box-shadow: none;
  border: 1px solid transparent;
  transition: all 0.3s;
}

.search-input :deep(.el-input__wrapper:hover),
.search-input :deep(.el-input__wrapper.is-focus) {
  background-color: var(--bg-surface);
  box-shadow: 0 0 0 1px var(--primary-color);
  border-color: var(--primary-color);
}

.search-panel {
  position: absolute;
  top: 100%;
  left: 0;
  right: 0;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  margin-top: 8px;
  padding: 12px;
  z-index: 2000;
  border: 1px solid var(--border-color-light);
}

.panel-section {
  margin-bottom: 16px;
}

.panel-section:last-child {
  margin-bottom: 0;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  font-size: 13px;
  color: var(--text-secondary);
}

.section-header .title {
  display: flex;
  align-items: center;
  gap: 4px;
}

.history-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.history-item {
  cursor: pointer;
  transition: all 0.2s;
}

.history-item:hover {
  background-color: var(--bg-hover);
  color: var(--primary-color);
  border-color: var(--primary-color-light);
}

.hot-list {
  display: flex;
  flex-direction: column;
}

.hot-item {
  display: flex;
  align-items: center;
  padding: 8px;
  cursor: pointer;
  border-radius: 4px;
  font-size: 14px;
  color: var(--text-regular);
}

.hot-item:hover {
  background-color: var(--bg-hover);
  color: var(--primary-color);
}

.rank-num {
  width: 20px;
  font-weight: 700;
  margin-right: 8px;
  color: var(--text-secondary);
  font-style: italic;
}

.top-rank {
  color: #ff6b6b;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-dropdown {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: var(--radius-md);
  transition: background-color 0.2s;
}

.user-dropdown:hover {
  background-color: var(--bg-hover);
}

.username {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary);
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

:deep(.el-button--primary) {
  --el-button-bg-color: var(--primary-color);
  --el-button-border-color: var(--primary-color);
  --el-button-hover-bg-color: var(--primary-hover);
  --el-button-hover-border-color: var(--primary-hover);
  --el-button-active-bg-color: var(--primary-active);
  --el-button-active-border-color: var(--primary-active);
}
</style>

