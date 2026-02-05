<template>
  <div class="posts-page">
    <Header />
    <div class="container">
      <!-- 搜索和筛选区域 -->
      <el-card class="search-filter-card" style="margin-bottom: 20px;">
        <div class="search-section">
          <el-input
            ref="searchInputRef"
            v-model="searchKeyword"
            placeholder="搜索作品标题或内容..."
            clearable
            @keyup.enter="handleSearch"
            @clear="handleSearch"
            @focus="handleSearchFocus"
            @blur="handleSearchBlur"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
            <template #append>
              <el-button @click="handleSearch" :icon="Search">搜索</el-button>
            </template>
          </el-input>
        </div>
        
        <!-- 搜索历史和建议 -->
        <div v-if="showSearchSuggestions" class="search-suggestions" @mousedown.prevent>
          <div v-if="searchHistory.length > 0" class="suggestion-group">
            <div class="suggestion-header">
              <div class="suggestion-title">搜索历史</div>
              <el-button
                text
                type="primary"
                size="small"
                @click="handleClearAllHistory"
                style="padding: 0; font-size: 12px;"
              >
                清空历史
              </el-button>
            </div>
            <div class="suggestion-tags">
              <el-tag
                v-for="(keyword, index) in searchHistory"
                :key="index"
                size="small"
                type="info"
                closable
                @close.stop="handleRemoveHistory(keyword)"
                @click="selectKeyword(keyword)"
                style="margin-right: 8px; margin-bottom: 8px; cursor: pointer;"
              >
                {{ keyword }}
              </el-tag>
            </div>
          </div>
          
          <div v-if="hotKeywords.length > 0" class="suggestion-group">
            <div class="suggestion-title">热门搜索</div>
            <div class="suggestion-tags">
              <el-tag
                v-for="(keyword, index) in hotKeywords"
                :key="index"
                size="small"
                @click="selectKeyword(keyword)"
                style="margin-right: 8px; margin-bottom: 8px; cursor: pointer;"
              >
                {{ keyword }}
              </el-tag>
            </div>
          </div>
        </div>
        
        <!-- 筛选条件 -->
        <el-divider />
        <div class="filter-section">
          <div class="filter-row">
            <span class="filter-label">排序：</span>
            <el-radio-group v-model="sortBy" @change="handleFilterChange">
              <el-radio value="">最新</el-radio>
              <el-radio value="hot">最热</el-radio>
              <el-radio value="like">点赞最多</el-radio>
            </el-radio-group>
          </div>
          
          <div class="filter-row">
            <span class="filter-label">角色标签：</span>
            <el-select
              v-model="selectedRoleTags"
              multiple
              filterable
              allow-create
              placeholder="选择或输入角色标签"
              style="width: 300px;"
              @change="handleFilterChange"
              clearable
            >
              <el-option
                v-for="tag in roleTags"
                :key="tag"
                :label="tag"
                :value="tag"
              />
            </el-select>
          </div>
          
          <div class="filter-row">
            <span class="filter-label">番剧标签：</span>
            <el-select
              v-model="selectedSeriesTags"
              multiple
              filterable
              allow-create
              placeholder="选择或输入番剧标签"
              style="width: 300px;"
              @change="handleFilterChange"
              clearable
            >
              <el-option
                v-for="tag in seriesTags"
                :key="tag"
                :label="tag"
                :value="tag"
              />
            </el-select>
          </div>
          
          <div class="filter-row">
            <span class="filter-label">风格标签：</span>
            <el-select
              v-model="selectedStyleTags"
              multiple
              filterable
              allow-create
              placeholder="选择或输入风格标签"
              style="width: 300px;"
              @change="handleFilterChange"
              clearable
            >
              <el-option
                v-for="tag in styleTags"
                :key="tag"
                :label="tag"
                :value="tag"
              />
            </el-select>
          </div>
        </div>
      </el-card>
      
      <PostList
        ref="postListRef"
        :authorId="authorId"
        :queryParams="queryParams"
        layout="feed"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import Header from '@/components/Header.vue'
import PostList from '@/components/PostList.vue'
import { Search } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { tagApi } from '@/api/tag'
import { ElMessage } from 'element-plus'

const route = useRoute()
const userStore = useUserStore()
const postListRef = ref(null)
const searchInputRef = ref(null)

const searchKeyword = ref('')
const sortBy = ref('')
const selectedRoleTags = ref([])
const selectedSeriesTags = ref([])
const selectedStyleTags = ref([])

const showSearchSuggestions = ref(false)
const searchHistory = ref([])
const hotKeywords = ref([])
let blurTimer = null

const roleTags = ref([])
const seriesTags = ref([])
const styleTags = ref([])

// 从路由参数获取authorId（如果有）
const authorId = computed(() => {
  return route.query.authorId ? Number(route.query.authorId) : null
})

// 从路由参数获取topicId（如果有）
const topicId = computed(() => {
  return route.query.topicId ? Number(route.query.topicId) : null
})

// 构建查询参数
const queryParams = reactive({
  keyword: '',
  roleTags: [],
  seriesTags: [],
  styleTags: [],
  sortBy: '',
  topicId: null,
  page: 1,
  pageSize: 12
})

// 加载搜索历史
const loadSearchHistory = async () => {
  try {
    const history = await request.get('/search/history', { params: { limit: 10 } })
    searchHistory.value = history || []
  } catch (error) {
    console.error('加载搜索历史失败:', error)
  }
}

// 加载热门搜索
const loadHotKeywords = async () => {
  try {
    const hot = await request.get('/search/hot', { params: { limit: 10 } })
    hotKeywords.value = hot || []
  } catch (error) {
    console.error('加载热门搜索失败:', error)
  }
}

// 加载标签列表
const loadTags = async () => {
  try {
    const [roleTagsData, seriesTagsData, styleTagsData] = await Promise.all([
      tagApi.getHotTags('role', 50),
      tagApi.getHotTags('series', 50),
      tagApi.getHotTags('style', 50)
    ])
    roleTags.value = roleTagsData?.map(t => t.name) || []
    seriesTags.value = seriesTagsData?.map(t => t.name) || []
    styleTags.value = styleTagsData?.map(t => t.name) || []
  } catch (error) {
    console.error('加载标签失败:', error)
  }
}

// 搜索框聚焦
const handleSearchFocus = () => {
  if (blurTimer) {
    clearTimeout(blurTimer)
    blurTimer = null
  }
  showSearchSuggestions.value = true
  // 如果历史记录为空，重新加载
  if (searchHistory.value.length === 0) {
    loadSearchHistory()
  }
}

// 搜索框失焦
const handleSearchBlur = () => {
  // 延迟隐藏，允许用户点击建议项
  blurTimer = setTimeout(() => {
    showSearchSuggestions.value = false
  }, 200)
}

// 搜索
const handleSearch = async () => {
  queryParams.keyword = searchKeyword.value || ''
  queryParams.page = 1
  updateQueryParams()
  if (postListRef.value) {
    postListRef.value.loadPosts()
  }
  showSearchSuggestions.value = false
  // 搜索后重新加载历史记录
  await loadSearchHistory()
}

// 选择关键词
const selectKeyword = (keyword) => {
  searchKeyword.value = keyword
  handleSearch()
}

// 移除单个搜索历史
const handleRemoveHistory = async (keyword) => {
  // 从本地移除（后端没有单个删除接口，暂时只做本地处理）
  searchHistory.value = searchHistory.value.filter(k => k !== keyword)
}

// 清空所有搜索历史
const handleClearAllHistory = async () => {
  try {
    await request.delete('/search/history')
    searchHistory.value = []
    ElMessage.success('搜索历史已清空')
  } catch (error) {
    console.error('清空搜索历史失败:', error)
    ElMessage.error('清空搜索历史失败')
  }
}

// 筛选条件变化
const handleFilterChange = () => {
  queryParams.page = 1
  updateQueryParams()
  if (postListRef.value) {
    postListRef.value.loadPosts()
  }
}

// 更新查询参数
const updateQueryParams = () => {
  queryParams.keyword = searchKeyword.value || ''
  queryParams.roleTags = selectedRoleTags.value.length > 0 ? selectedRoleTags.value : []
  queryParams.seriesTags = selectedSeriesTags.value.length > 0 ? selectedSeriesTags.value : []
  queryParams.styleTags = selectedStyleTags.value.length > 0 ? selectedStyleTags.value : []
  queryParams.sortBy = sortBy.value || ''
}

onMounted(() => {
  loadSearchHistory()
  loadHotKeywords()
  loadTags()
  
  // 从路由查询参数初始化筛选条件
  if (route.query.keyword) {
    searchKeyword.value = route.query.keyword
  }
  if (route.query.sortBy) {
    sortBy.value = route.query.sortBy
  }
  if (route.query.topicId) {
    queryParams.topicId = Number(route.query.topicId)
  }
  
  updateQueryParams()
})
</script>

<style scoped>
.posts-page {
  min-height: 100vh;
}

.container {
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
}

.search-filter-card {
  margin-bottom: 20px;
}

.search-section {
  margin-bottom: 16px;
}

.search-suggestions {
  margin-top: 16px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 4px;
}

.suggestion-group {
  margin-bottom: 16px;
}

.suggestion-group:last-child {
  margin-bottom: 0;
}

.suggestion-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.suggestion-title {
  font-size: 14px;
  font-weight: 500;
  color: #606266;
}

.suggestion-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.filter-section {
  margin-top: 16px;
}

.filter-row {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
  gap: 12px;
}

.filter-row:last-child {
  margin-bottom: 0;
}

.filter-label {
  font-size: 14px;
  color: #606266;
  min-width: 80px;
}
</style>
