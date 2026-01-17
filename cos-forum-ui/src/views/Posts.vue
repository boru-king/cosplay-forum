<template>
  <div class="posts-page">
    <Header />
    <div class="container">
      <PostList />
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
}

.container {
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
}
</style>
