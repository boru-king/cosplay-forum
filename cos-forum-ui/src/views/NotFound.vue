<template>
  <div class="not-found-page">
    <Header />
    <div class="not-found-container">
      <div class="not-found-content">
        <div class="illustration">
          <el-icon class="icon-404"><Warning /></el-icon>
        </div>
        <h1 class="title">404</h1>
        <p class="subtitle">抱歉，您访问的页面不存在或已被移除</p>
        <div class="actions">
          <el-button type="primary" size="large" round @click="$router.push('/')">
            <el-icon><HomeFilled /></el-icon> 返回首页
          </el-button>
          <el-button size="large" round @click="$router.back()">
            <el-icon><ArrowLeft /></el-icon> 返回上一页
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { Warning, HomeFilled, ArrowLeft } from '@element-plus/icons-vue'
import Header from '@/components/Header.vue'

const router = useRouter()
</script>

<style scoped>
.not-found-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f5f7fa;
}

.not-found-container {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
}

.not-found-content {
  text-align: center;
  background: white;
  padding: 60px 80px;
  border-radius: 20px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.05);
  max-width: 600px;
  width: 100%;
}

.illustration {
  margin-bottom: 20px;
}

.icon-404 {
  font-size: 120px;
  color: var(--el-color-primary);
  opacity: 0.8;
}

.title {
  font-size: 72px;
  font-weight: 800;
  margin: 0;
  background: linear-gradient(135deg, var(--el-color-primary) 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  line-height: 1.2;
}

.subtitle {
  font-size: 18px;
  color: #606266;
  margin: 16px 0 40px;
}

.actions {
  display: flex;
  gap: 20px;
  justify-content: center;
}

@media (max-width: 768px) {
  .not-found-content {
    padding: 40px 20px;
  }
  
  .title {
    font-size: 48px;
  }
  
  .actions {
    flex-direction: column;
  }
  
  .actions .el-button {
    width: 100%;
    margin-left: 0;
  }
}
</style>