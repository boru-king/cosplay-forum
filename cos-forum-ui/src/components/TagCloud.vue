<template>
  <div class="tag-cloud">
    <el-tag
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
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { tagApi } from '@/api/tag'

const router = useRouter()
const tags = ref([])

const loadTags = async () => {
  try {
    tags.value = await tagApi.getHotTags(null, 20)
  } catch (error) {
    console.error('加载标签失败:', error)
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
.tag-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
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
