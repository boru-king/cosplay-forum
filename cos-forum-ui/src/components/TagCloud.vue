<template>
  <div class="tag-cloud-wrapper">
    <div class="tag-cloud" v-loading="loading">
      <el-empty v-if="tags.length === 0" description="暂无热门标签" :image-size="60" />
      <el-tag
        v-else
        v-for="tag in tags"
        :key="tag.id"
        class="tag-item"
        :type="getRandomType()"
        effect="light"
        round
        @click="handleTagClick(tag.name)"
      >
        {{ tag.name }}
      </el-tag>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { tagApi } from '@/api/tag'

const router = useRouter()
const tags = ref([])
const loading = ref(false)

const loadTags = async () => {
  loading.value = true
  try {
    // 默认获取全部时间范围的热门标签，保持稳定
    const res = await tagApi.getHotTags(null, 20)
    tags.value = res || []
  } catch (error) {
    console.error('加载标签失败:', error)
  } finally {
    loading.value = false
  }
}

const getRandomType = () => {
  const types = ['', 'success', 'info', 'warning', 'danger']
  return types[Math.floor(Math.random() * types.length)]
}

const handleTagClick = (tagName) => {
  router.push({
    path: '/',
    query: { tag: tagName }
  })
}

onMounted(() => {
  loadTags()
})
</script>

<style scoped>
.tag-cloud-wrapper {
  display: flex;
  flex-direction: column;
}

.tag-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  min-height: 50px;
}

.tag-item {
  cursor: pointer;
  transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);
  border: none;
  font-weight: 500;
}

.tag-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
}
</style>
