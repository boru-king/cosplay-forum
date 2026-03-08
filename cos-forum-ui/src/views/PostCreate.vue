<template>
  <div class="post-create-page">
    <Header />
    <div class="container main-container">
      <!-- 如果是编辑被驳回的作品，显示驳回原因 -->
      <el-alert
        v-if="isEditMode && auditReason"
        :title="`驳回原因：${auditReason}`"
        type="error"
        :closable="false"
        show-icon
        style="margin-bottom: 20px"
      />

      <el-form :model="form" :rules="rules" ref="formRef" class="create-form">
        <el-row :gutter="24">
          <!-- 左侧编辑器区域 -->
          <el-col :span="18">
            <el-card class="editor-card" shadow="never">
              <!-- 标题输入 -->
              <div class="title-input-wrapper">
                <el-input
                  v-model="form.title"
                  placeholder="请输入标题（最多40字）"
                  maxlength="40"
                  show-word-limit
                  class="title-input"
                />
              </div>

              <!-- 编辑器工具栏 -->
              <div class="editor-toolbar">
                <el-button-group>
                  <el-button size="small" @click="execCmd('bold')" title="加粗">
                    <el-icon><sc-icon-bold /></el-icon>
                  </el-button>
                  <el-button size="small" @click="execCmd('italic')" title="斜体">
                    <el-icon><sc-icon-italic /></el-icon>
                  </el-button>
                </el-button-group>
                
                <el-divider direction="vertical" />

                <!-- 图片上传按钮 -->
                <el-upload
                  class="toolbar-upload"
                  :action="uploadUrl"
                  :show-file-list="false"
                  :on-success="handleImageSuccess"
                  :on-error="handleUploadError"
                  :before-upload="beforeUpload"
                  :headers="uploadHeaders"
                  :data="getUploadData"
                  accept="image/jpeg,image/png"
                >
                  <el-button size="small" type="primary" plain>
                    <el-icon style="margin-right: 4px"><Picture /></el-icon> 插入图片
                  </el-button>
                </el-upload>
                
                <span class="toolbar-tip">支持 JPG/PNG，单张 &lt; 10MB</span>
              </div>

              <!-- 编辑器正文 -->
              <div class="editor-content-wrapper">
                <div
                  ref="editorRef"
                  class="rich-editor"
                  contenteditable="true"
                  @input="handleEditorInput"
                  @paste="handlePaste"
                  placeholder="请输入正文内容..."
                ></div>
              </div>
            </el-card>
          </el-col>

          <!-- 右侧设置区域 -->
          <el-col :span="6">
            <div class="sidebar-settings">
              <el-card class="setting-card" shadow="hover">
                <template #header>
                  <div class="card-header">
                    <span>发布设置</span>
                  </div>
                </template>
                
                <el-form-item label="所属分区" prop="section" class="setting-item">
                  <el-select
                    v-model="form.section"
                    placeholder="选择展区"
                    style="width: 100%"
                  >
                    <el-option label="技巧" value="技巧" />
                    <el-option label="妆造" value="妆造" />
                    <el-option label="展会" value="展会" />
                    <el-option label="闲聊" value="其他" />
                  </el-select>
                </el-form-item>

                <el-form-item label="添加标签" class="setting-item">
                  <el-select
                    v-model="form.tags"
                    multiple
                    filterable
                    allow-create
                    default-first-option
                    placeholder="回车添加标签"
                    style="width: 100%"
                  >
                    <el-option v-for="tag in tagOptions" :key="tag" :label="tag" :value="tag" />
                  </el-select>
                  <div class="tag-tips">推荐: Cosplay, 教程, 漫展</div>
                </el-form-item>

                <el-form-item class="setting-item">
                  <el-checkbox v-model="form.watermarkFlag" border style="width: 100%">
                    <el-icon class="mr-1"><Lock /></el-icon> 开启水印保护
                  </el-checkbox>
                </el-form-item>

                <div class="action-buttons">
                  <el-button 
                    type="primary" 
                    size="large" 
                    @click="handleSubmit" 
                    :loading="loading" 
                    class="publish-btn"
                  >
                    {{ isEditMode ? '更新发布' : '立即发布' }}
                  </el-button>
                  <div class="sub-actions">
                    <el-button v-if="!isEditMode" @click="handleSaveDraft" plain>保存草稿</el-button>
                    <el-button @click="router.back()" plain>取消</el-button>
                  </div>
                </div>
              </el-card>

              <el-card class="setting-card tips-card" shadow="never">
                <template #header>
                  <div class="card-header">
                    <span><el-icon><Warning /></el-icon> 发帖规范</span>
                  </div>
                </template>
                <ul class="tips-list">
                  <li>请勿发布违反法律法规的内容</li>
                  <li>转载请注明出处，尊重原创</li>
                  <li>图片清晰度高更容易获得推荐</li>
                  <li>文明交流，理性讨论</li>
                </ul>
              </el-card>
            </div>
          </el-col>
        </el-row>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, watch, defineComponent, h } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { postApi } from '@/api/post'
import { tagApi } from '@/api/tag'
import { ElMessage } from 'element-plus'
import { Plus, Picture, Lock, Warning } from '@element-plus/icons-vue'
import Header from '@/components/Header.vue'

// 简单的 Icon 组件定义 (SVG paths)
const createIcon = (d) => defineComponent({ render: () => h('svg', { viewBox: '0 0 1024 1024', width: '1em', height: '1em', fill: 'currentColor' }, [h('path', { d })]) })
const ScIconBold = createIcon('M224 160h364.544c102.336 0 166.4 56.576 166.4 140.8 0 66.816-39.424 116.48-99.328 132.864C729.088 454.656 768 514.56 768 592c0 106.496-81.28 176-194.56 176H224V160z m134.4 256h212.48c41.984 0 68.48-23.04 68.48-60.16 0-38.4-27.136-60.16-68.48-60.16H358.4v120.32z m0 272h227.84c48.64 0 78.08-25.088 78.08-67.2 0-44.8-31.232-68.48-78.08-68.48H358.4v135.68z')
const ScIconItalic = createIcon('M448 160h192v86.4H551.68l-88.32 531.2h96.64V864H368v-86.4h80.64l88.32-531.2H448V160z')

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)
const isEditMode = ref(false)
const postId = ref(null)
const draftId = ref(null) // 草稿ID
const uploadUrl = ref('http://localhost:8080/api/upload')
const editorRef = ref(null)

// 上传请求头，包含 token
const uploadHeaders = computed(() => {
  const token = userStore.token
  return token ? { Authorization: `Bearer ${token}` } : {}
})

const getUploadData = () => {
  const shouldAddWatermark = !!form.watermarkFlag
  return {
    addWatermark: shouldAddWatermark,
    category: 'post'
  }
}

const form = reactive({
  title: '',
  images: [],
  content: '',
  tags: [],
  watermarkFlag: false,
  status: 0,
  section: '其他'
})

const auditReason = ref('')
const tagOptions = ref([])

// 图片文件列表（用于编辑模式）
const imageFileList = computed(() => {
  if (!form.images || form.images.length === 0) return []
  return form.images.map(url => ({
    url: url,
    name: url.split('/').pop()
  }))
})

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }]
}

// 处理标签变更
const handleTagChange = (val) => {
  // 仅在 val 为空时处理
  if (!val) {
    form.tags = []
  }
}

// 简单的富文本命令执行
const execCmd = (command, value = null) => {
  document.execCommand(command, false, value)
  editorRef.value.focus()
  handleEditorInput() // 触发 input 更新内容
}

const loadTags = async () => {
  try {
    const tags = await tagApi.getHotTags(50)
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
  
  // 获取文本并处理换行
  // innerText 在处理 contenteditable 的 <div> 和 <p> 时通常能较好地保留换行
  // 但为了确保万无一失，我们可以先处理一些常见的块级标签
  let content = tempDiv.innerHTML
  
  // 替换加粗
  content = content.replace(/<b>([\s\S]*?)<\/b>/gi, '[b]$1[/b]')
  content = content.replace(/<strong>([\s\S]*?)<\/strong>/gi, '[b]$1[/b]')
  
  // 替换斜体
  content = content.replace(/<i>([\s\S]*?)<\/i>/gi, '[i]$1[/i]')
  content = content.replace(/<em>([\s\S]*?)<\/em>/gi, '[i]$1[/i]')
  
  // 替换引用
  content = content.replace(/<blockquote>([\s\S]*?)<\/blockquote>/gi, '[quote]$1[/quote]')
  
  // 更新 tempDiv 内容
  tempDiv.innerHTML = content

  // 关键修复：显式将 <br>、<div>、<p> 转换为换行符，防止某些浏览器下 innerText 丢失换行
  const blocks = tempDiv.querySelectorAll('div, p, br')
  blocks.forEach(block => {
    if (block.tagName.toLowerCase() === 'br') {
      block.parentNode.replaceChild(document.createTextNode('\n'), block)
    } else {
      // 在块级元素前添加换行
      const textNode = document.createTextNode('\n')
      block.parentNode.insertBefore(textNode, block)
    }
  })
  
  // 处理图片
  const images = tempDiv.getElementsByTagName('img')
  for (let i = images.length - 1; i >= 0; i--) {
    const img = images[i]
    const src = img.getAttribute('src')
    const textNode = document.createTextNode(`\n[img:${src}]\n`)
    img.parentNode.replaceChild(textNode, img)
  }
  
  return tempDiv.innerText.trim()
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
  
  // 还原格式化标签
  html = html
    .replace(/\[b\]([\s\S]*?)\[\/b\]/g, '<b>$1</b>')
    .replace(/\[i\]([\s\S]*?)\[\/i\]/g, '<i>$1</i>')
    .replace(/\[quote\]([\s\S]*?)\[\/quote\]/g, '<blockquote>$1</blockquote>')
  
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
    const postData = {
      ...form,
      status: 0 // 发布状态
    }
    
    if (isEditMode.value && postId.value) {
      await postApi.updatePost(postId.value, postData)
      // 如果作品被驳回，重新提交审核
      if (auditReason.value) {
        await postApi.resubmitForAudit(postId.value)
      }
      ElMessage.success('修改成功')
      router.push(`/posts/${postId.value}`)
    } else {
      // 新建模式：创建作品
      // 确保发布时status为0（正常状态），而不是2（草稿状态）
      await postApi.createPost(postData)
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
  background-color: var(--bg-body);
}

.main-container {
  padding-bottom: 60px;
}

.create-form {
  margin-top: 20px;
}

/* 编辑器卡片 */
.editor-card {
  border-radius: var(--radius-md);
  border: 1px solid var(--border-color-light);
  min-height: 600px;
  display: flex;
  flex-direction: column;
  overflow: visible; /* Ensure sticky works */
}

.editor-card :deep(.el-card__body) {
  padding: 0;
  height: 100%;
  display: flex;
  flex-direction: column;
  overflow: visible; /* Ensure sticky works */
}

/* 标题输入 */
.title-input-wrapper {
  padding: 20px 30px;
  border-bottom: 1px solid var(--border-color-light);
}

.title-input :deep(.el-input__wrapper) {
  box-shadow: none !important;
  padding: 0;
  background: transparent;
}

.title-input :deep(.el-input__inner) {
  font-size: 24px;
  font-weight: 700;
  height: 40px;
  line-height: 40px;
  color: var(--text-primary);
  border: none;
}

/* 工具栏 */
.editor-toolbar {
  padding: 8px 16px;
  background-color: #fafafa;
  border-bottom: 1px solid var(--border-color-light);
  display: flex;
  align-items: center;
  gap: 12px;
  position: sticky;
  top: var(--header-height);
  z-index: 10;
}

.toolbar-upload {
  display: inline-flex;
}

.toolbar-tip {
  font-size: 12px;
  color: var(--text-secondary);
  margin-left: auto;
}

/* 正文编辑器 */
.editor-content-wrapper {
  flex: 1;
  padding: 20px 30px;
  background: #fff;
  cursor: text;
}

.rich-editor {
  width: 100%;
  min-height: 400px;
  outline: none;
  font-size: 16px;
  line-height: 1.8;
  color: var(--text-regular);
}

.rich-editor:empty:before {
  content: attr(placeholder);
  color: #c0c4cc;
}

/* 编辑器内图片样式 */
:deep(.editor-image) {
  max-width: 100%;
  height: auto;
  margin: 10px 0;
  border-radius: 4px;
  display: block;
}

:deep(blockquote) {
  margin: 10px 0;
  padding: 10px 16px;
  border-left: 4px solid var(--primary-color);
  background-color: #f5f7fa;
  color: var(--text-secondary);
}

/* 右侧侧边栏 */
.sidebar-settings {
  position: sticky;
  top: 84px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.setting-card {
  border-radius: var(--radius-md);
  border: none;
  background: var(--bg-surface);
}

.setting-card :deep(.el-card__body) {
  padding: 24px;
}

.card-header {
  font-weight: 600;
  font-size: 16px;
  color: var(--text-primary);
}

.setting-item {
  margin-bottom: 20px;
}

.setting-item:last-child {
  margin-bottom: 0;
}

.tag-tips {
  font-size: 12px;
  color: var(--text-secondary);
  margin-top: 4px;
}

.action-buttons {
  margin-top: 24px;
  padding-top: 24px;
  border-top: 1px dashed var(--border-color-lighter);
}

.publish-btn {
  width: 100%;
  margin-bottom: 12px;
  font-weight: 600;
  letter-spacing: 1px;
}

.sub-actions {
  display: flex;
  justify-content: space-between;
  gap: 10px;
}

.sub-actions .el-button {
  flex: 1;
}

/* 提示卡片 */
.tips-card :deep(.el-card__header) {
  border-bottom: 1px solid var(--border-color-lighter);
  padding: 12px 20px;
}

.tips-list {
  padding-left: 20px;
  margin: 0;
  color: var(--text-secondary);
  font-size: 13px;
  line-height: 2;
}
</style>

