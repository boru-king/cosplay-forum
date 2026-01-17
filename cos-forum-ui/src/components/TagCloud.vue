<template>
  <div class="tag-cloud">
    <el-tag
      v-for="tag in tags"
      :key="tag.id"
      class="tag-item"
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

const handleTagClick = (tagName) => {
  router.push({
    path: '/posts',
    query: { keyword: tagName }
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
  gap: 8px;
}

.tag-item {
  cursor: pointer;
  transition: all 0.3s;
}

.tag-item:hover {
  transform: scale(1.1);
}
</style>
