<template>
  <div class="home">
    <Header />
    <div class="container">
      <el-row :gutter="20">
        <el-col :span="18">
          <div class="main-content">
          
            <PostList :query-params="{ sortBy: 'random', pageSize: 6 }" :preview-limit="6" layout="feed" />
          </div>
        </el-col>
        <el-col :span="6">
          <div class="sidebar">
            <el-card>
              <template #header>
                <span>热门标签</span>
              </template>
              <TagCloud />
            </el-card>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import Header from '@/components/Header.vue'
import PostList from '@/components/PostList.vue'
import TagCloud from '@/components/TagCloud.vue'
</script>

<style scoped>
.home {
  min-height: 100vh;
}

.container {
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
}

.main-content h2 {
  margin-bottom: 20px;
  color: #333;
}

.sidebar {
  position: sticky;
  top: 84px;
}
</style>
