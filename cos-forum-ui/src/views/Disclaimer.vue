<template>
  <div class="page-container">
    <Header />
    <div class="content-wrapper">
      <el-card class="content-card">
        <template #header>
          <div class="card-header">
            <h2>免责声明</h2>
          </div>
        </template>
        <div class="content-body">
          <p>在使用 Cosplay Forum（以下简称“本站”）服务之前，请仔细阅读以下声明。访问本站即视为您同意本声明的所有条款。</p>
          
          <h3>1. 内容来源与版权</h3>
          <p>本站致力于提供一个 Cosplay 交流平台。大部分内容由用户上传发布，本站仅提供存储空间服务。用户需对其发布内容的真实性、合法性负责。本站不拥有用户上传作品的版权，若您发现本站内容侵犯了您的合法权益，请通过官方渠道联系我们进行处理。</p>
          
          <h3>2. 用户行为规范</h3>
          <p>用户在使用本站服务时，必须遵守中华人民共和国相关法律法规。不得发布涉及色情、暴力、政治敏感或其他违规内容。对于违规行为，本站有权采取包括但不限于删除内容、封禁账号等措施。</p>
          
          <h3>3. 隐私保护</h3>
          <p>本站重视用户的隐私保护，不会在未经授权的情况下公开或向第三方透露您的个人注册资料，但法律法规另有规定或您本人授权的情况除外。</p>
          
          <h3>4. 服务中断与变更</h3>
          <p>因网络状况、服务器维护等不可抗力因素导致的服务中断，本站不承担任何责任，但会尽力减少因此给用户造成的影响。</p>
          
          <p class="footer-note">最终解释权归 Cosplay Forum 所有。</p>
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

.footer-note {
  margin-top: 40px;
  text-align: right;
  color: var(--text-secondary);
  font-size: 14px;
}
</style>
