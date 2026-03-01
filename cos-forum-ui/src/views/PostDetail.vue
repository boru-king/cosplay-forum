<template>
  <div class="post-detail-page">
    <Header />
    <div class="main-container" v-if="post">
      <el-row :gutter="24">
        <!-- 左侧主要内容 -->
        <el-col :span="18">
          <div class="content-wrapper">
            <!-- 审核状态提示 -->
            <el-alert
              v-if="isOwnPost && post.auditStatus === 0"
              title="审核中"
              type="warning"
              show-icon
              :closable="false"
              class="audit-alert"
            >
              <template #default>
                您的作品正在审核中，审核通过后将会公开显示
              </template>
            </el-alert>
            <el-alert
              v-if="isOwnPost && post.auditStatus === 2"
              title="审核未通过"
              type="error"
              show-icon
              :closable="false"
              class="audit-alert"
            >
              <template #default>
                <div class="audit-reject-content">
                  <p>驳回原因：{{ post.auditReason || '不符合社区规范' }}</p>
                  <el-button type="primary" link @click="handleResubmit">
                    修改后重新提交审核
                  </el-button>
                </div>
              </template>
            </el-alert>

            <el-card class="post-card" shadow="never">
              <div class="post-header">
                <div class="post-tags-row" v-if="post.isPinned || post.isFeatured">
                  <el-tag v-if="post.isPinned" type="danger" effect="dark" size="small" class="feature-tag">
                    置顶
                  </el-tag>
                  <el-tag v-if="post.isFeatured" type="warning" effect="dark" size="small" class="feature-tag">
                    精华
                  </el-tag>
                </div>
                
                <h1 class="post-title">{{ post.title }}</h1>
                
                <div class="post-meta-row">
                  <div class="meta-left">
                    <span class="meta-item text-secondary">{{ formatTime(post.createdAt) }}</span>
                    <el-divider direction="vertical" />
                    <span class="meta-item text-secondary"><el-icon><View /></el-icon> {{ post.viewCount }} 阅读</span>
                    <el-divider direction="vertical" />
                    <span class="meta-item text-secondary">
                       <el-tag size="small" type="info" v-if="post.section">{{ getSectionLabel(post.section) }}</el-tag>
                    </span>
                  </div>
                  
                  <div class="meta-right">
                    <el-button v-if="isOwnPost" type="danger" link @click="handleDelete">
                      <el-icon><Delete /></el-icon> 删除
                    </el-button>
                    <el-button v-if="!isOwnPost && !isAdmin" type="warning" link @click="handleReport">
                      <el-icon><Warning /></el-icon> 举报
                    </el-button>
                    
                    <!-- 管理员操作 -->
                    <el-dropdown v-if="isAdmin" trigger="click" @command="handleAdminCommand">
                      <el-button link>
                        管理 <el-icon class="el-icon--right"><ArrowDown /></el-icon>
                      </el-button>
                      <template #dropdown>
                        <el-dropdown-menu>
                          <el-dropdown-item :command="post.isPinned ? 'unpin' : 'pin'">
                            {{ post.isPinned ? '取消置顶' : '置顶作品' }}
                          </el-dropdown-item>
                          <el-dropdown-item :command="post.isFeatured ? 'unfeature' : 'feature'">
                            {{ post.isFeatured ? '取消精华' : '设为精华' }}
                          </el-dropdown-item>
                        </el-dropdown-menu>
                      </template>
                    </el-dropdown>
                  </div>
                </div>
              </div>

              <el-divider class="header-divider" />

              <div class="post-content" v-if="!isReported">
                <template v-for="(segment, index) in parsedContent" :key="index">
                  <div 
                    v-if="segment.type === 'text'" 
                    class="content-paragraph"
                    v-html="formatText(segment.content)"
                  ></div>
                  
                  <div v-else-if="segment.type === 'image-group'" class="content-images">
                    <!-- 单张图片 -->
                    <div v-if="segment.images.length === 1" class="single-image-wrapper">
                      <el-image 
                        :src="segment.images[0]" 
                        class="content-image" 
                        fit="contain"
                        :preview-src-list="allImages"
                        :initial-index="getImageIndex(segment.images[0])"
                        :preview-teleported="true"
                        :z-index="3000"
                        lazy
                      />
                    </div>
                    <!-- 多张图片网格 -->
                    <div v-else class="image-grid" :style="getGridStyle(segment.images.length)">
                      <div 
                        v-for="(img, imgIndex) in segment.images" 
                        :key="imgIndex" 
                        class="grid-image-item"
                      >
                        <el-image 
                          :src="img" 
                          class="grid-image"
                          fit="cover"
                          :preview-src-list="allImages"
                          :initial-index="getImageIndex(img)"
                          :preview-teleported="true"
                          :z-index="3000"
                          lazy
                        />
                      </div>
                    </div>
                  </div>
                </template>

                <!-- Unused Images Gallery -->
                <div v-if="unusedImages.length > 0" class="gallery-section">
                  <h3 class="gallery-title">图集</h3>
                  <div class="gallery-grid">
                    <div 
                      v-for="(img, index) in unusedImages"
                      :key="index"
                      class="gallery-item"
                    >
                      <el-image
                        :src="img"
                        fit="cover"
                        :preview-src-list="allImages"
                        :initial-index="getImageIndex(img)"
                        :preview-teleported="true"
                        :z-index="3000"
                        class="gallery-image"
                        lazy
                      />
                    </div>
                  </div>
                </div>
              </div>
              <div v-else class="content-hidden">
                <el-result icon="warning" title="内容已隐藏" sub-title="您已举报该作品，我们将尽快处理">
                </el-result>
              </div>

              <div class="post-footer">
                <div class="post-tags-list" v-if="allTags.length > 0">
                  <el-tag 
                    v-for="tag in allTags" 
                    :key="tag" 
                    class="footer-tag" 
                    effect="plain" 
                    round
                  >
                    # {{ tag }}
                  </el-tag>
                </div>

                <div class="interaction-bar">
                  <el-button 
                    class="action-btn like-btn" 
                    :class="{ active: post.isLiked }"
                    :type="post.isLiked ? 'primary' : 'default'" 
                    round 
                    size="large"
                    @click="handleLike"
                  >
                    <el-icon class="mr-1"><ThumbUp /></el-icon> 
                    {{ post.isLiked ? '已赞' : '点赞' }} {{ post.likeCount }}
                  </el-button>
                  
                  <el-button 
                    class="action-btn fav-btn" 
                    :class="{ active: post.isFavorited }"
                    :type="post.isFavorited ? 'warning' : 'default'" 
                    round 
                    size="large"
                    @click="handleFavorite"
                  >
                    <el-icon class="mr-1"><Star /></el-icon> 
                    {{ post.isFavorited ? '已收藏' : '收藏' }} {{ post.favCount }}
                  </el-button>
                </div>
              </div>
            </el-card>

            <!-- 评论区域 -->
            <div class="comment-wrapper" id="comment-section" v-if="!isReported">
              <CommentList
                :postId="post.id"
                :postAuthorId="post.authorId"
                :totalCount="post.commentCount"
                @comment-added="handleCommentAdded"
                @comment-deleted="handleCommentDeleted"
              />
            </div>
          </div>
        </el-col>

        <!-- 右侧侧边栏 -->
        <el-col :span="6">
          <div class="sidebar">
            <el-card class="author-card" shadow="hover">
              <div class="author-profile">
                <el-avatar 
                  :src="sanitizeAvatar(post.authorAvatar)" 
                  :size="64" 
                  class="author-avatar-large"
                  @click="goToUserProfile"
                />
                <div class="author-details">
                  <h3 class="author-nickname" @click="goToUserProfile">
                    {{ post.authorNickname || post.authorName }}
                  </h3>
                </div>
              </div>
              <div class="author-stats">
                <div class="stat-box" @click="goToUserProfile">
                  <div class="stat-value">{{ authorStats.postCount }}</div>
                  <div class="stat-label">作品</div>
                </div>
                <div class="stat-box">
                  <div class="stat-value">{{ authorStats.followerCount }}</div>
                  <div class="stat-label">粉丝</div>
                </div>
                <div class="stat-box">
                  <div class="stat-value">{{ authorStats.likeCount }}</div>
                  <div class="stat-label">获赞</div>
                </div>
              </div>
              <div class="author-actions">
                <el-button 
                  v-if="!isOwnPost"
                  :type="isFollowing ? 'default' : 'primary'" 
                  round 
                  @click="handleFollow"
                  :loading="followLoading"
                >
                  <el-icon v-if="!isFollowing" class="mr-1"><Plus /></el-icon>
                  <el-icon v-else class="mr-1"><Check /></el-icon>
                  {{ isFollowing ? '已关注' : '关注' }}
                </el-button>
                <el-button :type="isOwnPost ? 'primary' : 'default'" round @click="goToUserProfile">访问主页</el-button>
              </div>
            </el-card>

            <div class="hot-posts-card" v-if="hotPosts.length > 0">
              <div class="sidebar-title">热门推荐</div>
              <div class="hot-post-list">
                <div 
                  v-for="hotPost in hotPosts" 
                  :key="hotPost.id" 
                  class="hot-post-item"
                  @click="router.push(`/posts/${hotPost.id}`)"
                >
                  <div class="hot-post-cover" v-if="hotPost.images && hotPost.images.length > 0">
                    <el-image :src="hotPost.images[0]" fit="cover" loading="lazy" />
                  </div>
                  <div class="hot-post-info">
                    <div class="hot-post-title">{{ hotPost.title }}</div>
                    <div class="hot-post-meta">
                      <span><el-icon><View /></el-icon> {{ hotPost.viewCount }}</span>
                      <span><el-icon><ThumbUp /></el-icon> {{ hotPost.likeCount }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
    
    <!-- 收藏夹选择对话框 -->
    <el-dialog
      v-model="favoriteDialogVisible"
      title="选择收藏夹"
      width="480px"
      align-center
      class="custom-dialog"
      @opened="handleDialogOpened"
    >
      <div v-if="favoriteFolders.length === 0" class="empty-folder-tip">
        暂无收藏夹，正在创建默认收藏夹...
      </div>
      <div class="folder-list" v-else>
        <el-radio-group v-model="selectedFolderId" class="folder-radio-group">
          <div 
            v-for="folder in favoriteFolders" 
            :key="folder.id" 
            class="folder-item"
            :class="{ active: selectedFolderId === folder.id }"
            @click="selectedFolderId = folder.id"
          >
            <el-radio :label="folder.id" class="folder-radio">
              <span class="folder-name">{{ folder.name }}</span>
              <el-tag v-if="folder.isDefault" size="small" type="info" effect="plain" class="ml-2">默认</el-tag>
              <span class="folder-count">({{ folder.itemCount || 0 }})</span>
            </el-radio>
            <div v-if="folder.description" class="folder-desc">
              {{ folder.description }}
            </div>
          </div>
        </el-radio-group>
      </div>
      
      <!-- 创建新收藏夹 -->
      <div class="create-folder-section">
        <el-button 
          v-if="!showCreateFolder" 
          text 
          type="primary" 
          @click="showCreateFolder = true"
          class="create-btn"
        >
          <el-icon class="mr-1"><Plus /></el-icon> 创建新收藏夹
        </el-button>
        
        <div v-else class="create-form">
          <el-form
            :model="newFolderForm"
            :rules="folderRules"
            ref="folderFormRef"
            label-position="top"
            size="large"
            class="folder-form"
          >
            <el-form-item label="收藏夹名称" prop="name">
              <el-input 
                v-model="newFolderForm.name" 
                placeholder="例如：Cosplay 摄影、日常穿搭" 
                maxlength="20" 
                show-word-limit
              >
                <template #prefix><el-icon><Folder /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-form-item label="描述 (可选)" prop="description">
              <el-input
                v-model="newFolderForm.description"
                type="textarea"
                :rows="3"
                placeholder="写点什么来描述这个收藏夹..."
                maxlength="100"
                show-word-limit
                resize="none"
              />
            </el-form-item>
            <div class="form-footer">
              <el-button @click="cancelCreateFolder" size="large">取消</el-button>
              <el-button type="primary" @click="createFolder" :loading="creatingFolder" size="large">立即创建</el-button>
            </div>
          </el-form>
        </div>
      </div>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="favoriteDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmFavorite" :disabled="!selectedFolderId">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 举报对话框 -->
    <el-dialog
      v-model="reportDialogVisible"
      title="举报作品"
      width="400px"
      align-center
      class="custom-dialog"
    >
      <el-form :model="reportForm" ref="reportFormRef" label-position="top">
        <el-form-item label="举报原因" prop="reason" :rules="[{ required: true, message: '请选择举报原因', trigger: 'change' }]">
          <el-radio-group v-model="reportForm.reason" class="report-reasons">
            <el-radio border label="垃圾广告">垃圾广告</el-radio>
            <el-radio border label="违规内容">违规内容</el-radio>
            <el-radio border label="恶意攻击">恶意攻击</el-radio>
            <el-radio border label="其他">其他</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="reportForm.reason === '其他'" prop="otherReason" :rules="[{ required: true, message: '请输入具体原因', trigger: 'blur' }]">
           <el-input 
            v-model="reportForm.otherReason" 
            placeholder="请详细描述违规情况..." 
            type="textarea" 
            :rows="3"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="reportDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmReport">提交举报</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { postApi } from '@/api/post'
import { createReport } from '@/api/report'
import { followApi } from '@/api/follow'
import { ElMessage, ElMessageBox } from 'element-plus'
import { View, Star, ChatDotRound, Plus, Delete, Top, Warning, ArrowDown, Check } from '@element-plus/icons-vue'
import ThumbUp from '@/components/ThumbUp.vue'
import Header from '@/components/Header.vue'
import CommentList from '@/components/CommentList.vue'
import UserListDialog from '@/components/UserListDialog.vue'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const post = ref(null)
const hotPosts = ref([])
const isReported = ref(false)

// 作者统计数据
const authorStats = ref({
  postCount: 0,
  followerCount: 0,
  likeCount: 0
})

// 关注状态
const isFollowing = ref(false)
const followLoading = ref(false)

// 用户列表弹窗
const userListDialogVisible = ref(false)
const userListType = ref('followers')

// 判断是否是自己的作品
const isOwnPost = computed(() => {
  return post.value && userStore.userInfo && post.value.authorId === userStore.userInfo.id
})

// 判断是否为管理员
const isAdmin = computed(() => {
  return userStore.userInfo && userStore.userInfo.roles && userStore.userInfo.roles.includes('ADMIN')
})

const allTags = computed(() => {
  if (!post.value) return []
  return post.value.tags || []
})

const parsedContent = computed(() => {
  if (!post.value || !post.value.content) return []
  
  const segments = []
  // Regex to match [img:url]
  const regex = /\[img:(.*?)\]/g
  let lastIndex = 0
  let match
  
  let imageBuffer = []
  
  const flushImages = () => {
    if (imageBuffer.length > 0) {
      segments.push({
        type: 'image-group',
        images: [...imageBuffer]
      })
      imageBuffer = []
    }
  }
  
  while ((match = regex.exec(post.value.content)) !== null) {
    if (match.index > lastIndex) {
      const text = post.value.content.substring(lastIndex, match.index)
      // 如果只有空白字符，则忽略（视为图片连续），否则视为文本段落
      if (text.trim()) {
        flushImages()
        segments.push({
          type: 'text',
          content: text
        })
      }
    }
    imageBuffer.push(match[1])
    lastIndex = regex.lastIndex
  }
  
  flushImages()
  
  if (lastIndex < post.value.content.length) {
    const text = post.value.content.substring(lastIndex)
    if (text.trim()) {
      segments.push({
        type: 'text',
        content: text
      })
    }
  }
  
  return segments
})

const getGridStyle = (count) => {
  let cols = 3
  if (count === 2 || count === 4) cols = 2
  return {
    display: 'grid',
    gridTemplateColumns: `repeat(${cols}, 1fr)`,
    gap: '8px',
    margin: '16px 0'
  }
}

const allImages = computed(() => {
  if (!post.value || !post.value.images) return []
  return post.value.images
})

const unusedImages = computed(() => {
  const all = allImages.value
  const content = post.value.content || ''
  return all.filter(img => !content.includes(img))
})

const getImageIndex = (url) => {
  return allImages.value.indexOf(url)
}

const getSectionLabel = (section) => {
  if (section === '其他') return '闲聊'
  return section
}

const formatText = (text) => {
  if (!text) return ''
  // 1. 转义 HTML 特殊字符，防止 XSS
  let html = text
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#039;")
  
  // 2. 替换自定义格式化标签
  // 使用 [\s\S]*? 匹配包括换行符在内的任意字符
  html = html
    .replace(/\[b\]([\s\S]*?)\[\/b\]/g, '<b>$1</b>')
    .replace(/\[i\]([\s\S]*?)\[\/i\]/g, '<i>$1</i>')
    .replace(/\[quote\]([\s\S]*?)\[\/quote\]/g, '<blockquote>$1</blockquote>')

  // 3. 换行符处理：将 \n 转换为 <br/>
  html = html.replace(/\n/g, '<br/>')
    
  return html
}

const loadPost = async () => {
  try {
    const postId = route.params.id
    post.value = await postApi.getPostById(postId)
    
    // 加载作者统计数据
    if (post.value && post.value.authorId) {
      loadAuthorStats(post.value.authorId)
    }
  } catch (error) {
    ElMessage.error('加载作品失败')
    console.error(error)
  }
}

const loadAuthorStats = async (authorId) => {
  try {
    // 获取关注/粉丝数
    const followStats = await followApi.getFollowStats(authorId)
    authorStats.value.followerCount = followStats.followerCount || 0
    
    // 检查关注状态
    if (userStore.token && userStore.userInfo?.id !== authorId) {
      const status = await followApi.isFollowing(authorId)
      isFollowing.value = status
    }
    
    // 获取作者的其他信息（作品数、获赞数等），这里假设 post.value.authorInfo 里有或者需要额外接口
    // 如果后端 PostResponse 里没有 authorInfo，可能需要单独请求用户详情
    // 暂时用 postApi 或者 userApi 获取
    const userRes = await request.get(`/auth/user/${authorId}`)
    authorStats.value.postCount = userRes.postCount || 0
    authorStats.value.likeCount = userRes.likeCount || 0
    
  } catch (error) {
    console.error('加载作者信息失败:', error)
  }
}

const handleFollow = async () => {
  if (!userStore.token) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  if (!post.value?.authorId) return
  
  followLoading.value = true
  try {
    if (isFollowing.value) {
      await followApi.unfollow(post.value.authorId)
      isFollowing.value = false
      authorStats.value.followerCount = Math.max(0, authorStats.value.followerCount - 1)
      ElMessage.success('已取消关注')
    } else {
      await followApi.follow(post.value.authorId)
      isFollowing.value = true
      authorStats.value.followerCount++
      ElMessage.success('关注成功')
    }
  } catch (error) {
    console.error('操作失败:', error)
    ElMessage.error(error.message || '操作失败')
  } finally {
    followLoading.value = false
  }
}

const loadHotPosts = async () => {
  try {
    const res = await postApi.getPosts({ 
      sort: 'hot', 
      pageSize: 5,
      section: post.value?.section // Optional: Recommend from same section
    })
    if (res && res.records) {
      hotPosts.value = res.records.filter(p => p.id !== post.value?.id).slice(0, 5)
    }
  } catch (error) {
    console.error('加载热门推荐失败', error)
  }
}

const handleLike = async () => {
  if (!userStore.token) {
    ElMessage.warning('请先登录')
    return
  }
  try {
    await postApi.toggleLike(post.value.id)
    post.value.isLiked = !post.value.isLiked
    post.value.likeCount += post.value.isLiked ? 1 : -1
  } catch (error) {
    console.error('点赞失败:', error)
  }
}

const handleAdminCommand = async (command) => {
  if (!post.value) return
  
  try {
    switch (command) {
      case 'pin':
        await postApi.pinPost(post.value.id)
        post.value.isPinned = true
        ElMessage.success('已置顶')
        break
      case 'unpin':
        await postApi.unpinPost(post.value.id)
        post.value.isPinned = false
        ElMessage.success('已取消置顶')
        break
      case 'feature':
        await postApi.featurePost(post.value.id)
        post.value.isFeatured = true
        ElMessage.success('已设为精华')
        break
      case 'unfeature':
        await postApi.unfeaturePost(post.value.id)
        post.value.isFeatured = false
        ElMessage.success('已取消精华')
        break
    }
  } catch (error) {
    console.error('操作失败:', error)
    ElMessage.error('操作失败')
  }
}

const handleDelete = async () => {
  try {
    await ElMessageBox.confirm(
      '确定要删除这个作品吗？此操作无法撤销。',
      '删除确认',
      {
        confirmButtonText: '删除',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    
    await postApi.deletePost(post.value.id)
    ElMessage.success('删除成功')
    router.push('/')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

// 举报相关
const reportDialogVisible = ref(false)
const reportFormRef = ref(null)
const reportForm = ref({
  reason: '垃圾广告',
  otherReason: ''
})

const handleReport = () => {
  if (!userStore.token) {
    ElMessage.warning('请先登录')
    return
  }
  reportForm.value = {
    reason: '垃圾广告',
    otherReason: ''
  }
  reportDialogVisible.value = true
}

const confirmReport = async () => {
  if (!reportFormRef.value) return

  try {
    await reportFormRef.value.validate()

    const reason = reportForm.value.reason === '其他' ? reportForm.value.otherReason : reportForm.value.reason

    await createReport({
      targetType: 'POST',
      targetId: post.value.id,
      reason: reason
    })

    isReported.value = true
    ElMessage.success('举报成功，内容已暂时隐藏，正在为您返回列表页')
    reportDialogVisible.value = false
    
    // 举报成功后立即跳转回首页或之前的列表页
    setTimeout(() => {
      router.push('/')
    }, 1500)
  } catch (error) {
    console.error('举报失败:', error)
    if (error.response?.data?.message) {
      ElMessage.error(error.response.data.message)
    } else {
      ElMessage.error('举报失败，请重试')
    }
  }
}

const favoriteDialogVisible = ref(false)
const favoriteFolders = ref([])
const selectedFolderId = ref(null)
const showCreateFolder = ref(false)
const folderFormRef = ref(null)

const newFolderForm = reactive({
  name: '',
  description: ''
})

const folderRules = {
  name: [
    { required: true, message: '请输入收藏夹名称', trigger: 'blur' },
    { max: 100, message: '名称长度不能超过100个字符', trigger: 'blur' }
  ],
  description: [
    { max: 200, message: '描述长度不能超过200个字符', trigger: 'blur' }
  ]
}

const loadFavoriteFolders = async () => {
  try {
    const folders = await request.get('/favorites/folders')
    favoriteFolders.value = folders || []
    
    // 如果列表为空，尝试获取默认收藏夹
    if (favoriteFolders.value.length === 0) {
      try {
        const defaultFolder = await request.get('/favorites/folders/default')
        if (defaultFolder) {
          favoriteFolders.value = [defaultFolder]
          selectedFolderId.value = defaultFolder.id
        }
      } catch (error) {
        console.error('获取默认收藏夹失败:', error)
      }
    } else {
      // 如果有收藏夹，选择默认收藏夹或第一个
      const defaultFolder = folders?.find(f => f.isDefault) || folders?.[0]
      if (defaultFolder) {
        selectedFolderId.value = defaultFolder.id
      }
    }
  } catch (error) {
    console.error('加载收藏夹失败:', error)
    try {
      const defaultFolder = await request.get('/favorites/folders/default')
      if (defaultFolder) {
        favoriteFolders.value = [defaultFolder]
        selectedFolderId.value = defaultFolder.id
      }
    } catch (e) {
      console.error('获取默认收藏夹失败:', e)
    }
  }
}

const handleFavorite = async () => {
  if (!userStore.token) {
    ElMessage.warning('请先登录')
    return
  }
  
  // 如果已收藏，取消收藏
  if (post.value.isFavorited) {
    try {
      // 不传folderId，删除该作品在所有收藏夹中的收藏记录
      await postApi.removeFavorite(post.value.id)
      post.value.isFavorited = false
      // 重新加载作品信息以获取准确的收藏数
      await loadPost()
      // 触发收藏变化事件，通知其他页面刷新
      window.dispatchEvent(new CustomEvent('favorite-changed'))
      ElMessage.success('已取消收藏')
    } catch (error) {
      console.error('取消收藏失败:', error)
      ElMessage.error('取消收藏失败')
    }
    return
  }
  
  // 未收藏，打开选择收藏夹对话框
  await loadFavoriteFolders()
  favoriteDialogVisible.value = true
}

const handleDialogOpened = () => {
  showCreateFolder.value = false
  newFolderForm.name = ''
  newFolderForm.description = ''
}

const createFolder = async () => {
  if (!folderFormRef.value) return
  
  try {
    await folderFormRef.value.validate()
    const folderId = await request.post('/favorites/folders', {
      name: newFolderForm.name,
      description: newFolderForm.description || null
    })
    
    // 重新加载收藏夹列表
    await loadFavoriteFolders()
    // 选择新创建的收藏夹
    selectedFolderId.value = folderId
    showCreateFolder.value = false
    newFolderForm.name = ''
    newFolderForm.description = ''
    ElMessage.success('收藏夹创建成功')
  } catch (error) {
    if (error.message && !error.message.includes('验证')) {
      ElMessage.error(error.message || '创建收藏夹失败')
    }
  }
}

const cancelCreateFolder = () => {
  showCreateFolder.value = false
  newFolderForm.name = ''
  newFolderForm.description = ''
  if (folderFormRef.value) {
    folderFormRef.value.clearValidate()
  }
}

const confirmFavorite = async () => {
  if (!selectedFolderId.value) {
    ElMessage.warning('请选择收藏夹')
    return
  }
  
  try {
    await postApi.addFavorite(post.value.id, selectedFolderId.value)
    post.value.isFavorited = true
    post.value.favCount = (post.value.favCount || 0) + 1
    favoriteDialogVisible.value = false
    // 触发收藏变化事件，通知其他页面刷新
    window.dispatchEvent(new CustomEvent('favorite-changed'))
    ElMessage.success('收藏成功')
  } catch (error) {
    console.error('收藏失败:', error)
    ElMessage.error('收藏失败')
  }
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const handleCommentAdded = () => {
  if (post.value) {
    post.value.commentCount = (post.value.commentCount || 0) + 1
  }
}

const handleCommentDeleted = () => {
  if (post.value && post.value.commentCount > 0) {
    post.value.commentCount -= 1
  }
}

const goToUserProfile = () => {
  if (post.value?.authorId) {
    router.push(`/user/${post.value.authorId}`)
  }
}

const sanitizeAvatar = (src) => {
  if (!src) return null
  const lower = String(src).toLowerCase()
  if (lower.includes('via.placeholder.com')) return null
  return src
}

watch(
  () => route.params.id,
  async (newId) => {
    if (newId) {
      window.scrollTo(0, 0)
      await loadPost()
      if (post.value) {
        loadHotPosts()
      }
    }
  }
)

onMounted(async () => {
  await loadPost()
  if (post.value) {
    loadHotPosts()
  }
})
</script>

<style scoped>
.post-detail-page {
  min-height: 100vh;
  background-color: var(--bg-body);
}

.main-container {
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
}

.content-wrapper {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.audit-alert {
  margin-bottom: 0;
}

.post-card {
  border: none;
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-sm);
}

.post-header {
  margin-bottom: 20px;
}

.post-tags-row {
  margin-bottom: 12px;
}

.feature-tag {
  margin-right: 8px;
}

.post-title {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1.4;
  margin: 0 0 16px 0;
}

.post-meta-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 13px;
  color: var(--text-secondary);
}

.meta-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.header-divider {
  margin: 20px 0;
}

.post-content {
  font-size: 17px;
  line-height: 1.8;
  color: var(--text-regular);
  min-height: 200px;
  letter-spacing: 0.02em;
}

.content-paragraph {
  margin-bottom: 24px;
  text-align: justify;
  white-space: pre-wrap;
}

.content-images {
  margin: 32px 0;
}

.single-image-wrapper {
  display: flex;
  justify-content: center;
  background-color: var(--bg-body);
  border-radius: var(--radius-md);
  overflow: hidden;
}

.content-image {
  max-width: 100%;
  max-height: 800px;
}

.image-grid {
  display: grid;
}

.grid-image-item {
  aspect-ratio: 1;
  overflow: hidden;
  border-radius: var(--radius-sm);
  background-color: var(--bg-body);
}

.grid-image {
  width: 100%;
  height: 100%;
  transition: transform 0.3s ease;
}

.grid-image:hover {
  transform: scale(1.05);
}

.gallery-section {
  margin-top: 40px;
  padding-top: 20px;
  border-top: 1px dashed var(--border-color);
}

.gallery-title {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 16px;
}

.gallery-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 12px;
}

.gallery-item {
  aspect-ratio: 1;
  border-radius: var(--radius-md);
  overflow: hidden;
  background-color: var(--bg-body);
}

.gallery-image {
  width: 100%;
  height: 100%;
  cursor: pointer;
  transition: opacity 0.3s;
}

.gallery-image:hover {
  opacity: 0.9;
}

.post-footer {
  margin-top: 40px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 24px;
}

.post-tags-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  justify-content: center;
}

.footer-tag {
  cursor: pointer;
}

.interaction-bar {
  display: flex;
  gap: 24px;
}

.action-btn {
  padding: 12px 32px;
  font-size: 16px;
  transition: all 0.3s;
}

.action-btn.active {
  transform: scale(1.05);
}

.action-btn .el-icon {
  font-size: 18px;
}

.comment-wrapper {
  background: var(--bg-surface);
  border-radius: var(--radius-md);
  padding: 24px;
  box-shadow: var(--shadow-sm);
}

/* Sidebar Styles */
.sidebar {
  position: sticky;
  top: 84px; /* Header height + gap */
}

.author-card {
  border: none;
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-sm);
  text-align: center;
}

.author-profile {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 20px;
}

.author-avatar-large {
  margin-bottom: 12px;
  cursor: pointer;
  border: 2px solid var(--bg-body);
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  transition: transform 0.3s;
}

.author-avatar-large:hover {
  transform: rotate(360deg);
}

.author-nickname {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 8px 0;
  cursor: pointer;
}

.author-nickname:hover {
  color: var(--primary-color);
}

.author-bio {
  font-size: 13px;
  color: var(--text-secondary);
  margin: 0;
  line-height: 1.4;
}

.author-actions {
  display: flex;
  justify-content: center;
  gap: 12px;
}

.author-actions .el-button {
  flex: 1;
}

.author-stats {
  display: flex;
  justify-content: space-around;
  margin: 20px 0;
  padding: 16px 0;
  border-top: 1px solid var(--border-color);
  border-bottom: 1px solid var(--border-color);
}

.stat-box {
  text-align: center;
}

.stat-value {
  font-size: 16px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 4px;
}

.stat-label {
  font-size: 12px;
  color: var(--text-secondary);
}

/* Hot Posts Widget */
.hot-posts-card {
  margin-top: 20px;
  background: var(--bg-surface);
  border-radius: var(--radius-md);
  padding: 16px;
  box-shadow: var(--shadow-sm);
}

.sidebar-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 16px;
  padding-left: 8px;
  border-left: 4px solid var(--primary-color);
}

.hot-post-item {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
  cursor: pointer;
  padding: 8px;
  border-radius: var(--radius-sm);
  transition: background-color 0.2s;
}

.hot-post-item:hover {
  background-color: var(--bg-hover);
}

.hot-post-item:last-child {
  margin-bottom: 0;
}

.hot-post-cover {
  width: 80px;
  height: 60px;
  flex-shrink: 0;
  border-radius: 4px;
  overflow: hidden;
}

.hot-post-cover .el-image {
  width: 100%;
  height: 100%;
}

.hot-post-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  overflow: hidden;
}

.hot-post-title {
  font-size: 14px;
  color: var(--text-regular);
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  margin-bottom: 4px;
}

.hot-post-item:hover .hot-post-title {
  color: var(--primary-color);
}

.hot-post-meta {
  display: flex;
  gap: 12px;
  font-size: 12px;
  color: var(--text-secondary);
}

.hot-post-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.author-avatar-large {
  border: 2px solid var(--border-color-light);
  margin-bottom: 12px;
  cursor: pointer;
  transition: transform 0.3s;
}

.author-avatar-large:hover {
  transform: scale(1.05);
}

.author-nickname {
  font-size: 18px;
  font-weight: 600;
  margin: 0 0 8px 0;
  cursor: pointer;
}

.author-bio {
  font-size: 13px;
  color: var(--text-secondary);
  margin: 0;
  line-height: 1.4;
}

.author-stats {
  display: flex;
  justify-content: space-around;
  margin-bottom: 24px;
  padding: 16px 0;
  border-top: 1px solid var(--border-color-lighter);
  border-bottom: 1px solid var(--border-color-lighter);
}

.stat-box {
  display: flex;
  flex-direction: column;
  gap: 4px;
  cursor: pointer;
  transition: opacity 0.2s;
}

.stat-box:hover .stat-value,
.stat-box:hover .stat-label {
  color: var(--primary-color);
}

.stat-value {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
}

.stat-label {
  font-size: 12px;
  color: var(--text-secondary);
}

.mb-2 {
  margin-bottom: 8px;
}

/* Dialog Customization */
.folder-list {
  max-height: 300px;
  overflow-y: auto;
  margin-bottom: 20px;
}

.folder-item {
  padding: 12px;
  border-radius: var(--radius-sm);
  cursor: pointer;
  transition: background-color 0.2s;
  border: 1px solid transparent;
  margin-bottom: 8px;
}

.folder-item:hover {
  background-color: var(--bg-hover);
}

.folder-item.active {
  background-color: var(--primary-light-9);
  border-color: var(--primary-light-5);
}

.folder-radio {
  display: flex;
  align-items: center;
  width: 100%;
}

.folder-name {
  font-weight: 500;
}

.folder-count {
  font-size: 12px;
  color: var(--text-secondary);
  margin-left: 4px;
}

.folder-desc {
  margin-left: 24px;
  margin-top: 4px;
  font-size: 12px;
  color: var(--text-secondary);
}

.create-folder-section {
  border-top: 1px solid var(--border-color-lighter);
  padding-top: 16px;
}

.create-form {
  background-color: var(--bg-body);
  padding: 16px;
  border-radius: var(--radius-sm);
}

.form-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 16px;
}

.mr-1 {
  margin-right: 4px;
}

.ml-2 {
  margin-left: 8px;
}

.report-reasons {
  display: flex;
  flex-direction: column;
  gap: 12px;
  width: 100%;
}

.report-reasons .el-radio {
  margin-right: 0;
  width: 100%;
}
</style>
