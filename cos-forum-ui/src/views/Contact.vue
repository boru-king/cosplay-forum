<template>
  <div class="page-container">
    <Header />
    <div class="content-wrapper">
      <el-card class="content-card">
        <template #header>
          <div class="card-header">
            <h2>联系方式</h2>
          </div>
        </template>
        <div class="content-body">
          <p>如果您在使用 Cosplay Forum 过程中遇到任何问题，或有商务合作意向，欢迎通过以下方式联系我们：</p>
          
          <div class="contact-item">
            <el-icon><Message /></el-icon>
            <strong>电子邮箱：</strong>
            <span>support@cosplayforum.com</span>
          </div>

          <div class="contact-item">
            <el-icon><ChatDotRound /></el-icon>
            <strong>官方 QQ 群：</strong>
            <span>123456789</span>
          </div>

          <div class="contact-item">
            <el-icon><Phone /></el-icon>
            <strong>商务合作：</strong>
            <span>business@cosplayforum.com</span>
          </div>

          <h3>常见问题</h3>
          <p>在联系客服之前，建议您先查看我们的 <router-link to="/faq">常见问题 FAQ</router-link>，或许能更快解决您的疑惑。</p>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import Header from '@/components/Header.vue'
import { Message, ChatDotRound, Phone } from '@element-plus/icons-vue'
</script>

<style scoped>
.page-container {
  min-height: 100vh;
  background-color: var(--bg-body);
}

.content-wrapper {
  max-width: 800px;
  margin: 40px auto;
  padding: 0 20px;
}

.content-card {
  border-radius: 8px;
}

.card-header h2 {
  margin: 0;
  color: var(--text-primary);
  font-size: 24px;
}

.content-body {
  line-height: 1.8;
  color: var(--text-regular);
}

.contact-item {
  display: flex;
  align-items: center;
  margin: 20px 0;
  font-size: 16px;
  gap: 12px;
}

.contact-item .el-icon {
  font-size: 24px;
  color: var(--primary-color);
}

h3 {
  margin-top: 32px;
  margin-bottom: 12px;
  color: var(--text-primary);
  border-left: 4px solid var(--primary-color);
  padding-left: 10px;
}
</style>
