<template>
  <el-dialog
    v-model="visible"
    :title="title"
    width="500px"
    align-center
    class="user-list-dialog"
    @closed="handleClosed"
  >
    <div v-loading="loading" class="user-list-container">
      <div v-if="users.length === 0 && !loading" class="empty-list">
        <el-empty :description="emptyText" :image-size="100" />
      </div>
      <div v-else class="user-list">
        <div 
          v-for="user in users" 
          :key="user.id" 
          class="user-item"
          @click="goToUser(user.id)"
        >
          <el-avatar :src="user.avatar" :size="50" class="user-avatar">
            {{ user.nickname?.charAt(0) || user.username?.charAt(0) }}
          </el-avatar>
          <div class="user-info">
            <div class="user-name">{{ user.nickname || user.username }}</div>
            <div class="user-bio" :title="user.intro">{{ user.intro || '这个人很懒，什么都没写~' }}</div>
          </div>
          <div class="user-action">
            <el-button type="primary" size="small" round plain>访问</el-button>
          </div>
        </div>
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { followApi } from '@/api/follow'
import { ElMessage } from 'element-plus'

const props = defineProps({
  modelValue: Boolean,
  type: {
    type: String,
    required: true,
    validator: (value) => ['followers', 'following'].includes(value)
  },
  userId: {
    type: [String, Number],
    required: true
  }
})

const emit = defineEmits(['update:modelValue'])
const router = useRouter()

const visible = ref(false)
const users = ref([])
const loading = ref(false)

const title = computed(() => props.type === 'followers' ? '粉丝列表' : '关注列表')
const emptyText = computed(() => props.type === 'followers' ? '还没有粉丝哦' : '还没有关注任何人')

import { computed } from 'vue'

watch(() => props.modelValue, (val) => {
  visible.value = val
  if (val) {
    loadUsers()
  }
})

watch(visible, (val) => {
  emit('update:modelValue', val)
})

const loadUsers = async () => {
  if (!props.userId) return
  
  loading.value = true
  try {
    if (props.type === 'followers') {
      users.value = await followApi.getFollowers(props.userId)
    } else {
      users.value = await followApi.getFollowing(props.userId)
    }
  } catch (error) {
    console.error('加载用户列表失败:', error)
    ElMessage.error('加载列表失败')
  } finally {
    loading.value = false
  }
}

const goToUser = (userId) => {
  visible.value = false
  router.push(`/user/${userId}`)
}

const handleClosed = () => {
  users.value = []
}
</script>

<style scoped>
.user-list-container {
  min-height: 200px;
  max-height: 500px;
  overflow-y: auto;
}

.user-list {
  display: flex;
  flex-direction: column;
}

.user-item {
  display: flex;
  align-items: center;
  padding: 12px;
  border-bottom: 1px solid var(--border-color-lighter);
  cursor: pointer;
  transition: background-color 0.2s;
}

.user-item:hover {
  background-color: var(--bg-hover);
}

.user-item:last-child {
  border-bottom: none;
}

.user-avatar {
  flex-shrink: 0;
  margin-right: 16px;
  border: 1px solid var(--border-color-lighter);
}

.user-info {
  flex: 1;
  min-width: 0;
  margin-right: 16px;
}

.user-name {
  font-weight: 600;
  font-size: 16px;
  color: var(--text-primary);
  margin-bottom: 4px;
}

.user-bio {
  font-size: 13px;
  color: var(--text-secondary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.user-action {
  flex-shrink: 0;
}

.empty-list {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 200px;
}
</style>
