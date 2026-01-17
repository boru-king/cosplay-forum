<template>
  <div class="post-create-page">
    <Header />
    <div class="container">
      <el-card>
        <template #header>
          <h2>发布作品</h2>
        </template>
        <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
          <el-form-item label="标题" prop="title">
            <el-input v-model="form.title" placeholder="请输入作品标题" maxlength="200" show-word-limit />
          </el-form-item>
          <el-form-item label="封面图" prop="cover">
            <el-upload
              class="cover-uploader"
              :action="uploadUrl"
              :show-file-list="false"
              :on-success="handleCoverSuccess"
              :on-error="handleUploadError"
              :headers="uploadHeaders"
              :data="getUploadData"
            >
              <el-image v-if="form.cover" :src="form.cover" class="cover" />
              <el-icon v-else class="cover-uploader-icon"><Plus /></el-icon>
            </el-upload>
          </el-form-item>
          <el-form-item label="作品图片">
            <el-upload
              :action="uploadUrl"
              list-type="picture-card"
              :on-success="handleImageSuccess"
              :on-error="handleUploadError"
              :on-remove="handleRemove"
              :limit="9"
              :headers="uploadHeaders"
              :data="getUploadData"
            >
              <el-icon><Plus /></el-icon>
            </el-upload>
          </el-form-item>
          <el-form-item label="内容描述">
            <el-input
              v-model="form.content"
              type="textarea"
              :rows="6"
              placeholder="请输入作品描述"
            />
          </el-form-item>
          <el-form-item label="角色标签">
            <el-select
              v-model="form.roleTags"
              multiple
              filterable
              allow-create
              placeholder="选择或输入角色标签"
              style="width: 100%"
            >
              <el-option v-for="tag in roleTags" :key="tag" :label="tag" :value="tag" />
            </el-select>
          </el-form-item>
          <el-form-item label="番剧标签">
            <el-select
              v-model="form.seriesTags"
              multiple
              filterable
              allow-create
              placeholder="选择或输入番剧标签"
              style="width: 100%"
            >
              <el-option v-for="tag in seriesTags" :key="tag" :label="tag" :value="tag" />
            </el-select>
          </el-form-item>
          <el-form-item label="风格标签">
            <el-select
              v-model="form.styleTags"
              multiple
              filterable
              allow-create
              placeholder="选择或输入风格标签"
              style="width: 100%"
            >
              <el-option v-for="tag in styleTags" :key="tag" :label="tag" :value="tag" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-checkbox v-model="form.watermarkFlag">添加水印保护</el-checkbox>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSubmit" :loading="loading">发布</el-button>
            <el-button @click="handleSaveDraft">保存草稿</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { postApi } from '@/api/post'
import { tagApi } from '@/api/tag'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import Header from '@/components/Header.vue'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)
const uploadUrl = ref('http://localhost:8080/api/upload')

// 上传请求头，包含 token
const uploadHeaders = computed(() => {
  const token = userStore.token
  return token ? { Authorization: `Bearer ${token}` } : {}
})

// 上传时传递的数据（根据水印开关）
// Element Plus Upload 组件的 data 属性需要是函数形式，函数会在上传时被调用
const getUploadData = () => {
  // 直接访问 form.watermarkFlag，确保获取最新值
  const shouldAddWatermark = !!form.watermarkFlag
  console.log('上传数据函数被调用 - 添加水印:', shouldAddWatermark, 'watermarkFlag:', form.watermarkFlag, '类型:', typeof form.watermarkFlag)
  return {
    addWatermark: shouldAddWatermark
  }
}

const form = reactive({
  title: '',
  cover: '',
  images: [],
  content: '',
  roleTags: [],
  seriesTags: [],
  styleTags: [],
  watermarkFlag: false,
  status: 0
})

const roleTags = ref([])
const seriesTags = ref([])
const styleTags = ref([])

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }]
}

const loadTags = async () => {
  try {
    const [role, series, style] = await Promise.all([
      tagApi.getHotTags('role', 20),
      tagApi.getHotTags('series', 20),
      tagApi.getHotTags('style', 20)
    ])
    roleTags.value = role.map(t => t.name)
    seriesTags.value = series.map(t => t.name)
    styleTags.value = style.map(t => t.name)
  } catch (error) {
    console.error('加载标签失败:', error)
  }
}

const handleCoverSuccess = (response) => {
  console.log('封面图上传响应:', response)
  // Element Plus Upload 组件使用原生 XMLHttpRequest，不会经过 axios 拦截器
  if (response && response.code === 0 && response.data && response.data.url) {
    form.cover = response.data.url
  } else {
    ElMessage.error(response?.message || '封面图上传失败')
  }
}

const handleImageSuccess = (response) => {
  console.log('图片上传响应:', response)
  // Element Plus Upload 组件使用原生 XMLHttpRequest，不会经过 axios 拦截器
  if (response && response.code === 0 && response.data && response.data.url) {
    form.images.push(response.data.url)
  } else {
    ElMessage.error(response?.message || '图片上传失败')
  }
}

const handleUploadError = (error) => {
  console.error('上传失败:', error)
  ElMessage.error('文件上传失败，请重试')
}

const handleRemove = (file) => {
  const index = form.images.indexOf(file.url)
  if (index > -1) {
    form.images.splice(index, 1)
  }
}

const handleSubmit = async () => {
  await formRef.value.validate()
  loading.value = true
  try {
    await postApi.createPost(form)
    ElMessage.success('发布成功')
    router.push('/posts')
  } catch (error) {
    console.error('发布失败:', error)
    const message = error.response?.data?.message || error.message || '发布失败，请重试'
    ElMessage.error(message)
  } finally {
    loading.value = false
  }
}

const handleSaveDraft = async () => {
  form.status = 2 // 草稿状态
  try {
    await postApi.createPost(form)
    ElMessage.success('草稿保存成功')
  } catch (error) {
    console.error('保存草稿失败:', error)
  }
}

onMounted(() => {
  loadTags()
})
</script>

<style scoped>
.post-create-page {
  min-height: 100vh;
}

.container {
  max-width: 900px;
  margin: 20px auto;
  padding: 0 20px;
}

.cover-uploader {
  width: 200px;
}

.cover {
  width: 200px;
  height: 200px;
  object-fit: cover;
}

.cover-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 200px;
  height: 200px;
  line-height: 200px;
  text-align: center;
  border: 1px dashed #d9d9d9;
  border-radius: 4px;
}
</style>

