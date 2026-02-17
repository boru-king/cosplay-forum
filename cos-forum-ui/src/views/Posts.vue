<template>
  <div class="posts-page">
    <Header />
    <div class="container main-container">
      <div class="page-header">
        <h2>全部作品</h2>
      </div>
      <PostList layout="grid" :cols="4" />
    </div>
  </div>
</template>

<script setup>
import Header from '@/components/Header.vue'
import PostList from '@/components/PostList.vue'
</script>

<style scoped>
.posts-page {
  min-height: 100vh;
  background-color: var(--bg-body);
}

.main-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--border-color-light);
}

.page-header h2 {
  font-size: 24px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}
</style>
