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
            <el-input v-model="form.title" placeholder="请输入作品标题" maxlength="20" show-word-limit />
          </el-form-item>
          <el-form-item label="内容描述" prop="content">
            <div style="width: 100%;">
              <div
                ref="editorRef"
                class="rich-editor"
                contenteditable="true"
                @input="handleEditorInput"
                @paste="handlePaste"
                placeholder="请输入正文 (建议200-2000字)..."
              ></div>
              
              <!-- 工具栏 -->
              <div style="margin-top: 12px;">
                <el-upload
                  :action="uploadUrl"
                  :show-file-list="false"
                  :on-success="handleImageSuccess"
                  :on-error="handleUploadError"
                  :before-upload="beforeUpload"
                  :headers="uploadHeaders"
                  :data="getUploadData"
                  accept="image/jpeg,image/png"
                >
                  <el-button type="primary" plain>
                    <el-icon style="margin-right: 4px"><Picture /></el-icon> 插入图片
                  </el-button>
                </el-upload>
                <div style="margin-top: 4px; color: #909399; font-size: 12px;">
                  支持 JPG/PNG 格式，单张不超过 10MB。
                </div>
              </div>
            </div>
          </el-form-item>
          <el-form-item label="标签">
            <el-select
              v-model="form.tags"
              multiple
              filterable
              allow-create
              placeholder="选择或输入标签"
              style="width: 100%"
            >
              <el-option v-for="tag in tagOptions" :key="tag" :label="tag" :value="tag" />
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
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { postApi } from '@/api/post'
import { tagApi } from '@/api/tag'
import { ElMessage } from 'element-plus'
import { Plus, Picture } from '@element-plus/icons-vue'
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
  images: [],
  content: '',
  tags: [],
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

const tagOptions = ref([])

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }]
}

const loadTags = async () => {
  try {
    const tags = await tagApi.getHotTags(null, 50)
    tagOptions.value = tags.map(t => t.name)
  } catch (error) {
    console.error('加载标签失败:', error)
  }
}

const beforeUpload = (file) => {
  const isJPGOrPNG = file.type === 'image/jpeg' || file.type === 'image/png'
  const isLt10M = file.size / 1024 / 1024 < 10

  if (!isJPGOrPNG) {
    ElMessage.error('只能上传 JPG/PNG 格式的图片!')
    return false
  }
  if (!isLt10M) {
    ElMessage.error('图片大小不能超过 10MB!')
    return false
  }
  
  // 计算当前正文中实际包含的图片数量
  // 直接查询 DOM 元素，比依赖 form.content 更准确，能避免 input 事件未触发导致的状态不同步问题
  let currentImageCount = 0
  if (editorRef.value) {
    currentImageCount = editorRef.value.getElementsByTagName('img').length
  } else {
    currentImageCount = (form.content.match(/\[img:.*?\]/g) || []).length
  }
  
  if (currentImageCount >= 9) {
    ElMessage.warning('最多只能上传 9 张图片')
    return false
  }
  return true
}

const handleImageSuccess = (response) => {
  console.log('图片上传响应:', response)
  // Element Plus Upload 组件使用原生 XMLHttpRequest，不会经过 axios 拦截器
  if (response && response.code === 0 && response.data && response.data.url) {
    const imageUrl = response.data.url
    // 插入到编辑器
    insertImageToContent(imageUrl)
    form.images.push(imageUrl)
  } else {
    ElMessage.error(response?.message || '图片上传失败')
  }
}

const handleUploadError = (error) => {
  console.error('上传失败:', error)
  ElMessage.error('文件上传失败，请重试')
}

const editorRef = ref(null)

const handleEditorInput = () => {
  if (!editorRef.value) return
  // 将 HTML 内容转换为自定义格式 [img:url]
  form.content = parseHtmlToContent(editorRef.value.innerHTML)
}

const handlePaste = (e) => {
  e.preventDefault()
  const text = e.clipboardData.getData('text/plain')
  document.execCommand('insertText', false, text)
}

const parseHtmlToContent = (html) => {
  // 创建临时 DOM 解析
  const tempDiv = document.createElement('div')
  tempDiv.innerHTML = html
  
  // 处理图片
  const images = tempDiv.getElementsByTagName('img')
  for (let i = images.length - 1; i >= 0; i--) {
    const img = images[i]
    const src = img.getAttribute('src')
    const textNode = document.createTextNode(`\n[img:${src}]\n`)
    img.parentNode.replaceChild(textNode, img)
  }
  
  // 获取文本并处理换行 (简单的处理，不同浏览器可能不同)
  // Chrome 使用 <div> 换行
  let text = tempDiv.innerText
  // 移除多余的连续换行
  return text
}

const parseContentToHtml = (content) => {
  if (!content) return ''
  // 转义 HTML 特殊字符防止 XSS
  let html = content
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#039;")
  
  // 还原图片标签
  html = html.replace(/\[img:(.*?)\]/g, '<img src="$1" class="editor-image" />')
  
  // 处理换行
  html = html.replace(/\n/g, '<br>')
  
  return html
}

const insertImageToContent = (url) => {
  if (!url) return
  
  // 获取编辑器焦点
  if (editorRef.value) {
    editorRef.value.focus()
    
    // 检查是否有选区，如果没有则手动聚焦
    const selection = window.getSelection()
    if (selection.rangeCount === 0 || !editorRef.value.contains(selection.anchorNode)) {
      // 移动光标到末尾
      const range = document.createRange()
      range.selectNodeContents(editorRef.value)
      range.collapse(false)
      selection.removeAllRanges()
      selection.addRange(range)
    }
    
    // 插入图片
    // 使用 execCommand 兼容性好，且能处理撤销栈
    const imgHtml = `<img src="${url}" class="editor-image" />`
    document.execCommand('insertHTML', false, imgHtml)
    // 插入换行，方便继续输入
    document.execCommand('insertHTML', false, '<br>')
    
    // 触发 input 事件更新 form.content
    handleEditorInput()
    
    ElMessage.success('图片已插入到正文')
  }
}

// 监听 draft 加载
watch(() => form.content, (newVal) => {
  // 只有当编辑器为空或者内容不一致时（且不是正在输入时）才更新
  // 这里简化处理：如果是首次加载草稿（editor 为空），则设置内容
  if (editorRef.value && !editorRef.value.innerHTML.trim() && newVal) {
    editorRef.value.innerHTML = parseContentToHtml(newVal)
  }
}, { immediate: true })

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

const syncImagesFromContent = () => {
  // 优先从编辑器 DOM 获取图片列表，确保与所见即所得一致，且与上传限制校验逻辑保持一致
  if (editorRef.value) {
    const imgs = editorRef.value.getElementsByTagName('img')
    // 使用 Array.from 将 HTMLCollection 转换为数组，并提取 src
    form.images = Array.from(imgs)
      .map(img => img.getAttribute('src'))
      .filter(src => src)
      
    // 同时更新 content，确保 content 与 DOM 也是同步的（防止 input 事件漏掉）
    form.content = parseHtmlToContent(editorRef.value.innerHTML)
  } else {
    // 降级方案：从 content 文本提取
    const matches = form.content.match(/\[img:(.*?)\]/g)
    if (matches) {
      form.images = matches.map(tag => {
        const match = tag.match(/\[img:(.*?)\]/)
        return match ? match[1] : null
      }).filter(url => url)
    } else {
      form.images = []
    }
  }
}

const handleSubmit = async () => {
  // 提交前再次同步内容，确保 form.images 与编辑器内容一致
  syncImagesFromContent()
  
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
      ElMessage.success('修改成功')
      router.push(`/posts/${postId.value}`)
    } else {
      // 新建模式：创建作品
      // 确保发布时status为0（正常状态），而不是2（草稿状态）
      const submitForm = { ...form, status: 0 }
      await postApi.createPost(submitForm)
      ElMessage.success('发布成功')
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
    // 保存前同步图片列表
    syncImagesFromContent()
    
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
                form.images = draft.images || []
                form.content = draft.content || ''
                form.tags = draft.tags || []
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

.rich-editor {
  width: 100%;
  min-height: 400px;
  max-height: 800px;
  overflow-y: auto;
  padding: 12px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  background-color: #fff;
  transition: border-color 0.2s;
  outline: none;
  line-height: 1.6;
  font-size: 14px;
  white-space: pre-wrap;
}

.rich-editor:focus {
  border-color: #409eff;
}

/* 编辑器内的图片样式 */
:deep(.editor-image) {
  max-width: 80%;
  display: block;
  margin: 10px 0;
  border-radius: 4px;
  cursor: default;
}

/* 占位符样式 (纯 CSS 实现) */
.rich-editor:empty:before {
  content: attr(placeholder);
  color: #a8abb2;
  pointer-events: none;
}
</style>

