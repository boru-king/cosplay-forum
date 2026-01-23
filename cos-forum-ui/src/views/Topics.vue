<template>
  <div class="topics-page">
    <Header />
    <div class="container">
      <el-row :gutter="20">
        <el-col :span="18">
          <div class="main-content">
            <!-- 版块标签 -->
            <el-tabs v-model="activeSection" @tab-change="handleSectionChange">
              <el-tab-pane label="全部" name=""></el-tab-pane>
              <el-tab-pane label="技巧" name="技巧"></el-tab-pane>
              <el-tab-pane label="妆造" name="妆造"></el-tab-pane>
              <el-tab-pane label="展会" name="展会"></el-tab-pane>
              <el-tab-pane label="其他" name="其他"></el-tab-pane>
            </el-tabs>

            <!-- 话题列表 -->
            <div class="topics-list" v-loading="loading">
              <div v-if="topics.length === 0 && !loading" class="empty-topics">
                暂无话题，快来创建第一个话题吧~
              </div>
              
              <el-card
                v-for="topic in topics"
                :key="topic.id"
                class="topic-card"
                :class="{ 'pinned-topic': topic.isPinned, 'featured-topic': topic.isFeatured }"
                @click="handleTopicClick(topic)"
              >
                <div class="topic-header">
                  <div class="topic-title">
                    <el-tag v-if="topic.isPinned" type="danger" size="small" style="margin-right: 8px;">
                      <el-icon><Top /></el-icon> 置顶
                    </el-tag>
                    <el-tag v-if="topic.isFeatured" type="warning" size="small" style="margin-right: 8px;">
                      <el-icon><Star /></el-icon> 精华
                    </el-tag>
                    <el-tag type="info" size="small" style="margin-right: 8px;">
                      {{ getSectionName(topic.section) }}
                    </el-tag>
                    <h3>{{ topic.name }}</h3>
                  </div>
                  <div class="topic-time">{{ formatTime(topic.createdAt) }}</div>
                </div>
                <div class="topic-description" v-if="topic.description">
                  {{ topic.description }}
                </div>
              </el-card>

              <!-- 分页 -->
              <el-pagination
                v-if="total > pageSize"
                v-model:current-page="currentPage"
                :page-size="pageSize"
                :total="total"
                layout="prev, pager, next"
                @current-change="handlePageChange"
                class="pagination"
              />
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="sidebar">
            <el-card>
              <template #header>
                <span>置顶话题</span>
              </template>
              <div v-if="pinnedTopics.length === 0" class="empty-list">暂无置顶话题</div>
              <div
                v-for="topic in pinnedTopics"
                :key="topic.id"
                class="sidebar-item"
                @click="handleTopicClick(topic)"
              >
                <el-tag type="danger" size="small" style="margin-right: 4px;">
                  <el-icon><Top /></el-icon>
                </el-tag>
                {{ topic.name }}
              </div>
            </el-card>
            
            <el-card style="margin-top: 20px;">
              <template #header>
                <span>精华话题</span>
              </template>
              <div v-if="featuredTopics.length === 0" class="empty-list">暂无精华话题</div>
              <div
                v-for="topic in featuredTopics"
                :key="topic.id"
                class="sidebar-item"
                @click="handleTopicClick(topic)"
              >
                <el-tag type="warning" size="small" style="margin-right: 4px;">
                  <el-icon><Star /></el-icon>
                </el-tag>
                {{ topic.name }}
              </div>
            </el-card>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import Header from '@/components/Header.vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'
import { Top, Star } from '@element-plus/icons-vue'

const router = useRouter()

const activeSection = ref('')
const topics = ref([])
const pinnedTopics = ref([])
const featuredTopics = ref([])
const loading = ref(false)
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(20)

const loadTopics = async () => {
  loading.value = true
  try {
    const params = {}
    if (activeSection.value) {
      params.section = activeSection.value
    }
    const result = await request.get('/topics', { params })
    topics.value = result || []
    total.value = topics.value.length
  } catch (error) {
    console.error('加载话题失败:', error)
    ElMessage.error('加载话题失败')
  } finally {
    loading.value = false
  }
}

const loadPinnedTopics = async () => {
  try {
    const result = await request.get('/topics/pinned')
    pinnedTopics.value = result || []
  } catch (error) {
    console.error('加载置顶话题失败:', error)
  }
}

const loadFeaturedTopics = async () => {
  try {
    const result = await request.get('/topics/featured')
    featuredTopics.value = result || []
  } catch (error) {
    console.error('加载精华话题失败:', error)
  }
}

const handleSectionChange = () => {
  currentPage.value = 1
  loadTopics()
}

const handleTopicClick = async (topic) => {
  // 加载该话题下的作品列表，然后跳转到作品列表页面
  try {
    const postIds = await request.get(`/topics/${topic.id}/posts`)
    // 跳转到作品列表页面，使用topicId作为查询参数
    router.push({ path: '/posts', query: { topicId: topic.id } })
  } catch (error) {
    console.error('加载话题作品失败:', error)
    ElMessage.error('加载话题作品失败')
  }
}

const handlePageChange = () => {
  loadTopics()
}

const getSectionName = (section) => {
  const sectionMap = {
    '技巧': '角色扮演技巧',
    '妆造': '妆造教程',
    '展会': '展会信息',
    '其他': '其他'
  }
  return sectionMap[section] || section
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleDateString('zh-CN')
}

onMounted(() => {
  loadTopics()
  loadPinnedTopics()
  loadFeaturedTopics()
})
</script>

<style scoped>
.topics-page {
  min-height: 100vh;
}

.container {
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
}

.main-content {
  margin-bottom: 20px;
}

.topics-list {
  margin-top: 20px;
}

.empty-topics {
  text-align: center;
  padding: 60px;
  color: #999;
}

.topic-card {
  margin-bottom: 16px;
  cursor: pointer;
  transition: all 0.3s;
}

.topic-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.pinned-topic {
  border-left: 4px solid #F56C6C;
}

.featured-topic {
  border-left: 4px solid #E6A23C;
}

.pinned-topic.featured-topic {
  border-left: 4px solid #E6A23C;
}

.topic-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.topic-title {
  display: flex;
  align-items: center;
  flex: 1;
}

.topic-title h3 {
  margin: 0;
  font-size: 18px;
  color: #333;
}

.topic-time {
  color: #909399;
  font-size: 12px;
}

.topic-description {
  color: #666;
  font-size: 14px;
  line-height: 1.6;
}

.pagination {
  margin-top: 20px;
  justify-content: center;
}

.sidebar {
  position: sticky;
  top: 84px;
}

.empty-list {
  text-align: center;
  padding: 20px;
  color: #999;
  font-size: 14px;
}

.sidebar-item {
  padding: 8px 0;
  cursor: pointer;
  color: #333;
  font-size: 14px;
  transition: color 0.3s;
  display: flex;
  align-items: center;
}

.sidebar-item:hover {
  color: #409EFF;
}
</style>
