<template>
  <div class="post-create-page">
    <Header />
    <div class="container">
      <el-card>
        <template #header>
          <h2>{{ isEditMode ? '编辑作品' : '发布作品' }}</h2>
        </template>
        <!-- 如果是编辑被驳回的作品，显示驳回原因 -->
        <el-alert
          v-if="isEditMode && auditReason"
          :title="`驳回原因：${auditReason}`"
          type="error"
          :closable="false"
          style="margin-bottom: 20px"
        />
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
              :file-list="imageFileList"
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
          <el-form-item label="展区选择">
            <el-select
              v-model="form.section"
              placeholder="选择展区（可选）"
              clearable
              style="width: 100%"
            >
              <el-option label="角色扮演技巧" value="技巧" />
              <el-option label="妆造教程" value="妆造" />
              <el-option label="展会信息" value="展会" />
              <el-option label="其他" value="其他" />
            </el-select>
            <div style="margin-top: 8px; color: #909399; font-size: 12px;">
              选择作品所属的展区，便于其他用户发现
            </div>
          </el-form-item>
          <el-form-item>
            <el-checkbox v-model="form.watermarkFlag">添加水印保护</el-checkbox>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSubmit" :loading="loading">
              {{ isEditMode ? '保存并重新提交审核' : '发布' }}
            </el-button>
            <el-button v-if="!isEditMode" @click="handleSaveDraft">保存草稿</el-button>
            <el-button @click="router.back()">取消</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { postApi } from '@/api/post'
import { tagApi } from '@/api/tag'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import Header from '@/components/Header.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)
const isEditMode = ref(false)
const postId = ref(null)
const draftId = ref(null) // 草稿ID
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
  status: 0,
  section: '其他' // 展区：技巧/妆造/展会/其他，默认值为"其他"
})

const auditReason = ref('')

// 图片文件列表（用于编辑模式）
const imageFileList = computed(() => {
  if (!form.images || form.images.length === 0) return []
  return form.images.map(url => ({
    url: url,
    name: url.split('/').pop()
  }))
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
  // 处理编辑模式下的图片删除
  if (file.url) {
    const index = form.images.indexOf(file.url)
    if (index > -1) {
      form.images.splice(index, 1)
    }
  } else if (file.response && file.response.data && file.response.data.url) {
    const index = form.images.indexOf(file.response.data.url)
    if (index > -1) {
      form.images.splice(index, 1)
    }
  }
}

const loadPost = async () => {
  if (!postId.value) return
  try {
    const post = await postApi.getPostById(postId.value)
    form.title = post.title || ''
    form.cover = post.cover || ''
    form.images = post.images || []
    form.content = post.content || ''
    form.roleTags = post.roleTags || []
    form.seriesTags = post.seriesTags || []
    form.styleTags = post.styleTags || []
    form.watermarkFlag = post.watermarkFlag === 1
    form.status = post.status || 0
    form.section = post.section || '其他'
    auditReason.value = post.auditReason || ''
  } catch (error) {
    console.error('加载作品失败:', error)
    ElMessage.error('加载作品失败')
  }
}

const handleSubmit = async () => {
  await formRef.value.validate()
  loading.value = true
  try {
    if (isEditMode.value && postId.value) {
      // 编辑模式：更新作品
      await postApi.updatePost(postId.value, form)
      // 如果作品被驳回，重新提交审核
      if (auditReason.value) {
        await postApi.resubmitForAudit(postId.value)
      }
      ElMessage.success('修改成功，作品已重新提交审核')
      router.push(`/posts/${postId.value}`)
    } else {
      // 新建模式：创建作品
      // 确保发布时status为0（正常状态），而不是2（草稿状态）
      const submitForm = { ...form, status: 0 }
      await postApi.createPost(submitForm)
      ElMessage.success('发布成功，作品正在审核中，审核通过后将会显示')
      router.push(`/user/${userStore.userInfo.id}`)
    }
  } catch (error) {
    console.error('操作失败:', error)
    const message = error.response?.data?.message || error.message || '操作失败，请重试'
    ElMessage.error(message)
  } finally {
    loading.value = false
  }
}

const handleSaveDraft = async () => {
  try {
    // 保存草稿时，确保status为2（草稿状态）
    const draftForm = { ...form, status: 2 }
    const savedDraftId = await postApi.saveOrUpdateDraft(draftForm)
    draftId.value = savedDraftId
    ElMessage.success('草稿保存成功')
  } catch (error) {
    console.error('保存草稿失败:', error)
    ElMessage.error('保存草稿失败，请重试')
  }
}

const loadDraft = async () => {
  try {
    const draft = await postApi.getDraft()
    if (draft) {
      draftId.value = draft.id
      form.title = draft.title || ''
      form.cover = draft.cover || ''
      form.images = draft.images || []
      form.content = draft.content || ''
      form.roleTags = draft.roleTags || []
      form.seriesTags = draft.seriesTags || []
      form.styleTags = draft.styleTags || []
      form.watermarkFlag = draft.watermarkFlag === 1
      form.section = draft.section || '其他'
      ElMessage.info('已恢复上次保存的草稿')
    }
  } catch (error) {
    // 如果没有草稿或获取失败，静默处理
    console.log('未找到草稿或获取失败:', error)
  }
}

onMounted(() => {
  loadTags()
  // 检查是否是编辑模式
  const editId = route.params.id || route.query.id
  if (editId) {
    isEditMode.value = true
    postId.value = parseInt(editId)
    loadPost()
  } else {
    // 如果不是编辑模式，尝试加载草稿
    loadDraft()
  }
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

