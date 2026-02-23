<template>
  <div class="page-container">
    <Header />
    <div class="content-wrapper">
      <el-card class="content-card">
        <template #header>
          <div class="card-header">
            <h2>关于我们</h2>
          </div>
        </template>
        <div class="content-body">
          <h3>欢迎来到 Cosplay Forum</h3>
          <p>Cosplay Forum 是一个致力于为 Cosplay 爱好者提供交流、展示和分享平台的社区。我们相信每一个角色背后都有独特的故事，每一次扮演都是对热爱的致敬。</p>
          
          <h3>我们的使命</h3>
          <p>打造最温暖、最专业的二次元 Cosplay 交流社区，连接每一位创作者与爱好者。</p>
          
          <h3>平台特色</h3>
          <ul>
            <li><strong>作品展示：</strong>高清大图，无损画质，完美呈现您的作品细节。</li>
            <li><strong>技巧分享：</strong>从妆面到道具，从摄影到后期，全方位的经验交流。</li>
            <li><strong>友好社区：</strong>严格的社区规范，营造尊重、包容的交流氛围。</li>
          </ul>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import Header from '@/components/Header.vue'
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

h3 {
  margin-top: 24px;
  margin-bottom: 12px;
  color: var(--text-primary);
  border-left: 4px solid var(--primary-color);
  padding-left: 10px;
}

ul {
  padding-left: 20px;
}

li {
  margin-bottom: 8px;
}
</style>
