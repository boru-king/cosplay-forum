<template>
  <div class="admin-dashboard">
    <Header />
    <div class="container">
      <el-tabs v-model="activeTab" type="border-card">
        <!-- 数据统计标签页 -->
        <el-tab-pane label="数据统计" name="statistics">
          <el-card>
            <template #header>
              <h2>数据统计</h2>
            </template>
        <div class="statistics">
          <el-row :gutter="20">
            <el-col :span="6">
              <el-statistic title="总用户数" :value="statistics.totalUsers">
                <template #prefix>
                  <el-icon><User /></el-icon>
                </template>
              </el-statistic>
            </el-col>
            <el-col :span="6">
              <el-statistic title="活跃用户" :value="statistics.activeUsers">
                <template #prefix>
                  <el-icon><UserFilled /></el-icon>
                </template>
                <template #suffix>（30天）</template>
              </el-statistic>
            </el-col>
            <el-col :span="6">
              <el-statistic title="今日新增" :value="statistics.newUsersToday">
                <template #prefix>
                  <el-icon><User /></el-icon>
                </template>
              </el-statistic>
            </el-col>
            <el-col :span="6">
              <el-statistic title="总作品数" :value="statistics.totalPosts">
                <template #prefix>
                  <el-icon><Document /></el-icon>
                </template>
              </el-statistic>
            </el-col>
          </el-row>
          <el-row :gutter="20" style="margin-top: 20px">
            <el-col :span="6">
              <el-statistic title="已发布" :value="statistics.publishedPosts">
                <template #prefix>
                  <el-icon><Check /></el-icon>
                </template>
              </el-statistic>
            </el-col>
            <el-col :span="6">
              <el-statistic title="待审核" :value="statistics.pendingPosts" type="warning">
                <template #prefix>
                  <el-icon><Clock /></el-icon>
                </template>
              </el-statistic>
            </el-col>
            <el-col :span="6">
              <el-statistic title="已驳回" :value="statistics.rejectedPosts" type="danger">
                <template #prefix>
                  <el-icon><Close /></el-icon>
                </template>
              </el-statistic>
            </el-col>
            <el-col :span="6">
              <el-statistic title="总浏览量" :value="statistics.totalViews">
                <template #prefix>
                  <el-icon><View /></el-icon>
                </template>
              </el-statistic>
            </el-col>
          </el-row>
          <el-row :gutter="20" style="margin-top: 20px">
            <el-col :span="6">
              <el-statistic title="总点赞数" :value="statistics.totalLikes">
                <template #prefix>
                  <el-icon><Goods /></el-icon>
                </template>
              </el-statistic>
            </el-col>
            <el-col :span="6">
              <el-statistic title="总收藏数" :value="statistics.totalFavorites">
                <template #prefix>
                  <el-icon><Star /></el-icon>
                </template>
              </el-statistic>
            </el-col>
            <el-col :span="6">
              <el-statistic title="总评论数" :value="statistics.totalComments">
                <template #prefix>
                  <el-icon><ChatDotRound /></el-icon>
                </template>
              </el-statistic>
            </el-col>
          </el-row>
            </div>
          </el-card>

          <el-card style="margin-top: 20px" v-if="statistics.hotTags && statistics.hotTags.length > 0">
            <template #header>
              <h2>热门标签分析</h2>
            </template>
            <div class="hot-tags">
              <el-table :data="statistics.hotTags" stripe>
                <el-table-column prop="name" label="标签名称" width="200" />
                <el-table-column prop="type" label="类型" width="120">
                  <template #default="{ row }">
                    <el-tag :type="getTagTypeColor(row.type)">
                      {{ getTagTypeName(row.type) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="hotScore" label="热度值" width="120" sortable />
                <el-table-column prop="usageCount" label="使用次数" width="120" sortable />
              </el-table>
            </div>
          </el-card>
        </el-tab-pane>

        <!-- 内容审核标签页 -->
        <el-tab-pane label="内容审核" name="audit">
          <el-tabs v-model="auditSubTab" type="card" style="margin-bottom: 20px">
            <!-- 待审核作品 -->
            <el-tab-pane label="待审核作品" name="pending">
              <el-card>
                <template #header>
                  <div class="card-header">
                    <h2>待审核作品</h2>
                    <div style="display: flex; gap: 10px;">
                      <el-button 
                        type="success" 
                        :disabled="selectedPosts.length === 0"
                        @click="handleBatchApprove"
                      >
                        一键通过 ({{ selectedPosts.length }})
                      </el-button>
                      <el-button 
                        type="danger" 
                        :disabled="selectedPosts.length === 0"
                        @click="handleBatchReject"
                      >
                        一键驳回 ({{ selectedPosts.length }})
                      </el-button>
                      <el-button type="primary" @click="loadPendingPosts">刷新</el-button>
                    </div>
                  </div>
                </template>
                <el-table 
                  ref="pendingPostsTableRef"
                  :data="pendingPosts" 
                  v-loading="loading" 
                  stripe
                  @selection-change="handleSelectionChange"
                >
          <el-table-column type="selection" width="55" />
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="title" label="标题" min-width="200" />
          <el-table-column prop="authorName" label="作者" width="120" />
          <el-table-column prop="createdAt" label="发布时间" width="180">
            <template #default="{ row }">
              {{ formatTime(row.createdAt) }}
            </template>
          </el-table-column>
                  <el-table-column label="操作" width="350" fixed="right">
                    <template #default="{ row }">
                      <el-button type="primary" size="small" @click="handleViewPost(row)">
                        查看
                      </el-button>
                      <el-button type="success" size="small" @click="handleApprove(row)">
                        通过
                      </el-button>
                      <el-button type="danger" size="small" @click="handleReject(row)">
                        驳回
                      </el-button>
                      <el-button type="warning" size="small" @click="handleDelete(row)">
                        删除
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>
                <el-pagination
                  v-model:current-page="pagination.page"
                  v-model:page-size="pagination.pageSize"
                  :total="pagination.total"
                  :page-sizes="[10, 20, 50]"
                  layout="total, sizes, prev, pager, next"
                  @size-change="handleSizeChange"
                  @current-change="handlePageChange"
                  style="margin-top: 20px"
                />
              </el-card>
            </el-tab-pane>

            <!-- 已发布作品 -->
            <el-tab-pane label="已发布作品" name="published">
              <el-card>
                <template #header>
                  <div class="card-header">
                    <h2>已发布作品</h2>
                    <div>
                      <el-input
                        v-model="publishedSearchKeyword"
                        placeholder="搜索作品标题/作者"
                        style="width: 250px; margin-right: 10px"
                        clearable
                        @clear="handlePublishedSearch"
                        @keyup.enter="handlePublishedSearch"
                      >
                        <template #prefix>
                          <el-icon><Search /></el-icon>
                        </template>
                      </el-input>
                      <el-button type="primary" @click="handlePublishedSearch">搜索</el-button>
                      <el-button type="primary" @click="loadPublishedPosts" style="margin-left: 10px">刷新</el-button>
                    </div>
                  </div>
                </template>
                <el-table :data="publishedPosts" v-loading="publishedLoading" stripe>
                  <el-table-column prop="id" label="ID" width="80" />
                  <el-table-column prop="title" label="标题" min-width="200" />
                  <el-table-column prop="authorName" label="作者" width="120" />
                  <el-table-column prop="viewCount" label="浏览量" width="100" />
                  <el-table-column prop="likeCount" label="点赞数" width="100" />
                  <el-table-column prop="status" label="状态" width="100">
                    <template #default="{ row }">
                      <el-tag v-if="row.status === 1" type="warning" size="small">已下架</el-tag>
                      <el-tag v-else type="success" size="small">正常</el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="createdAt" label="发布时间" width="180">
                    <template #default="{ row }">
                      {{ formatTime(row.createdAt) }}
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="280" fixed="right">
                    <template #default="{ row }">
                      <el-button type="info" size="small" @click="handleViewPost(row)">
                        查看
                      </el-button>
                      <el-button 
                        v-if="row.status === 0"
                        type="warning" 
                        size="small" 
                        @click="handleTakeDown(row)"
                      >
                        下架
                      </el-button>
                      <el-button 
                        v-if="row.status === 1"
                        type="success" 
                        size="small" 
                        @click="handleRestore(row)"
                      >
                        恢复
                      </el-button>
                      <el-button type="danger" size="small" @click="handleDeletePublished(row)">
                        删除
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>
                <el-pagination
                  v-model:current-page="publishedPagination.page"
                  v-model:page-size="publishedPagination.pageSize"
                  :total="publishedPagination.total"
                  :page-sizes="[10, 20, 50]"
                  layout="total, sizes, prev, pager, next"
                  @size-change="handlePublishedSizeChange"
                  @current-change="handlePublishedPageChange"
                  style="margin-top: 20px"
                />
              </el-card>
            </el-tab-pane>
          </el-tabs>
        </el-tab-pane>

        <!-- 举报管理标签页 -->
        <el-tab-pane label="举报管理" name="reports">
          <el-card>
            <template #header>
              <h2>举报管理</h2>
            </template>
            <el-table :data="reports" style="width: 100%" v-loading="reportsLoading">
              <el-table-column prop="reporterName" label="举报人" width="120" />
              <el-table-column label="被举报内容" min-width="200">
                <template #default="{ row }">
                  <div>
                    <el-link 
                      type="primary" 
                      @click="handleViewContent(row)"
                    >
                      {{ row.targetContent }}
                    </el-link>
                    <el-tag size="small" style="margin-left: 8px">{{ row.targetType }}</el-tag>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="reason" label="举报原因" width="150" />
              <el-table-column prop="createdAt" label="举报时间" width="180">
                <template #default="{ row }">
                  {{ formatTime(row.createdAt) }}
                </template>
              </el-table-column>
              <el-table-column label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="row.status === 1 ? 'success' : 'warning'">
                    {{ row.status === 1 ? '已处理' : '待处理' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="200" fixed="right">
                <template #default="{ row }">
                  <div v-if="row.status === 0">
                    <el-button type="success" size="small" @click="handleProcessReport(row, 1)">恢复内容</el-button>
                    <el-button type="danger" size="small" @click="handleProcessReport(row, 2)">确认违规</el-button>
                  </div>
                  <span v-else>已处理</span>
                </template>
              </el-table-column>
            </el-table>
            <div style="margin-top: 20px; text-align: right;">
              <el-pagination
                background
                layout="prev, pager, next"
                :total="reportsTotal"
                v-model:current-page="reportsPage"
                v-model:page-size="reportsPageSize"
                @current-change="loadReports"
              />
            </div>
          </el-card>
        </el-tab-pane>

        <!-- 用户管理标签页 -->
        <el-tab-pane label="用户管理" name="users">
          <el-card>
            <template #header>
              <div class="card-header">
                <h2>用户列表</h2>
                <div>
                  <el-input
                    v-model="userSearchKeyword"
                    placeholder="搜索用户名/昵称/邮箱"
                    style="width: 250px; margin-right: 10px"
                    clearable
                    @clear="handleUserSearch"
                    @keyup.enter="handleUserSearch"
                  >
                    <template #prefix>
                      <el-icon><Search /></el-icon>
                    </template>
                  </el-input>
                  <el-button type="primary" @click="handleUserSearch">搜索</el-button>
                </div>
              </div>
            </template>
            <el-table :data="users" v-loading="userLoading" stripe>
              <el-table-column prop="id" label="ID" width="80" />
              <el-table-column prop="username" label="用户名" width="120" />
              <el-table-column prop="nickname" label="昵称" width="120" />
              <el-table-column prop="email" label="邮箱" width="180" />
              <el-table-column label="角色" width="120">
                <template #default="{ row }">
                  <el-tag
                    v-for="role in row.roles"
                    :key="role"
                    :type="getRoleType(role)"
                    size="small"
                    style="margin-right: 4px"
                  >
                    {{ getRoleName(role) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="row.status === 0 ? 'success' : 'danger'">
                    {{ row.status === 0 ? '正常' : '封禁' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="处罚记录" width="150">
                <template #default="{ row }">
                  <el-tag
                    v-for="punish in row.activePunishes"
                    :key="punish.id"
                    :type="getPunishTypeColor(punish.type)"
                    size="small"
                    style="margin-right: 4px"
                  >
                    {{ getPunishTypeName(punish.type) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="createdAt" label="注册时间" width="180">
                <template #default="{ row }">
                  {{ formatTime(row.createdAt) }}
                </template>
              </el-table-column>
              <el-table-column label="操作" width="300" fixed="right">
                <template #default="{ row }">
                  <el-dropdown trigger="click" @command="(cmd) => handleUserAction(cmd, row)">
                    <el-button type="primary" size="small">
                      操作 <el-icon><ArrowDown /></el-icon>
                    </el-button>
                    <template #dropdown>
                      <el-dropdown-menu>
                        <el-dropdown-item command="warn" :disabled="row.status === 1">
                          <el-icon><Warning /></el-icon> 警告
                        </el-dropdown-item>
                        <el-dropdown-item command="mute" :disabled="row.status === 1">
                          <el-icon><ChatLineRound /></el-icon> 禁言
                        </el-dropdown-item>
                        <el-dropdown-item command="ban" :disabled="row.status === 1">
                          <el-icon><Lock /></el-icon> 封禁
                        </el-dropdown-item>
                        <el-dropdown-item command="unban" :disabled="row.status === 0">
                          <el-icon><Unlock /></el-icon> 解封
                        </el-dropdown-item>
                        <el-dropdown-item command="unmute" divided>
                          <el-icon><ChatLineRound /></el-icon> 解禁言
                        </el-dropdown-item>
                      </el-dropdown-menu>
                    </template>
                  </el-dropdown>
                </template>
              </el-table-column>
            </el-table>
            <el-pagination
              v-model:current-page="userPagination.page"
              v-model:page-size="userPagination.pageSize"
              :total="userPagination.total"
              :page-sizes="[10, 20, 50]"
              layout="total, sizes, prev, pager, next"
              @size-change="handleUserSizeChange"
              @current-change="handleUserPageChange"
              style="margin-top: 20px"
            />
          </el-card>
        </el-tab-pane>

        <!-- 申诉处理标签页 -->
        <el-tab-pane label="申诉处理" name="appeals">
          <el-card>
            <template #header>
              <div class="card-header">
                <h2>用户申诉</h2>
                <div>
                  <el-select
                    v-model="appealFilter"
                    placeholder="筛选状态"
                    clearable
                    style="width: 150px; margin-right: 10px"
                    @change="handleAppealFilterChange"
                  >
                    <el-option label="待处理" :value="0" />
                    <el-option label="已通过" :value="1" />
                    <el-option label="已驳回" :value="2" />
                  </el-select>
                  <el-button type="primary" @click="loadAppeals">刷新</el-button>
                </div>
              </div>
            </template>
            <el-table :data="appeals" v-loading="appealLoading" stripe>
              <el-table-column prop="id" label="ID" width="80" />
              <el-table-column prop="username" label="申诉用户" width="120" />
              <el-table-column prop="type" label="申诉类型" width="120">
                <template #default="{ row }">
                  {{ getAppealTypeName(row.type) }}
                </template>
              </el-table-column>
              <el-table-column prop="reason" label="申诉原因" min-width="150" show-overflow-tooltip />
              <el-table-column prop="content" label="申诉内容" min-width="200" show-overflow-tooltip />
              <el-table-column label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="getAppealStatusColor(row.status)">
                    {{ getAppealStatusName(row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="handlerName" label="处理人" width="120" />
              <el-table-column prop="createdAt" label="申诉时间" width="180">
                <template #default="{ row }">
                  {{ formatTime(row.createdAt) }}
                </template>
              </el-table-column>
              <el-table-column label="操作" width="200" fixed="right">
                <template #default="{ row }">
                  <el-button
                    v-if="row.status === 0"
                    type="success"
                    size="small"
                    @click="handleApproveAppeal(row)"
                  >
                    通过
                  </el-button>
                  <el-button
                    v-if="row.status === 0"
                    type="danger"
                    size="small"
                    @click="handleRejectAppeal(row)"
                  >
                    驳回
                  </el-button>
                  <span v-else style="color: #909399">已处理</span>
                </template>
              </el-table-column>
            </el-table>
            <el-pagination
              v-model:current-page="appealPagination.page"
              v-model:page-size="appealPagination.pageSize"
              :total="appealPagination.total"
              :page-sizes="[10, 20, 50]"
              layout="total, sizes, prev, pager, next"
              @size-change="handleAppealSizeChange"
              @current-change="handleAppealPageChange"
              style="margin-top: 20px"
            />
          </el-card>
        </el-tab-pane>

        <!-- 违禁词管理标签页 -->
        <el-tab-pane label="违禁词管理" name="sensitive-words">
          <el-card>
            <template #header>
              <div class="card-header">
                <h2>违禁词管理</h2>
                <div style="display: flex; gap: 10px;">
                  <el-input
                    v-model="swSearchKeyword"
                    placeholder="搜索违禁词"
                    style="width: 200px"
                    clearable
                    @clear="loadSensitiveWords"
                    @keyup.enter="loadSensitiveWords"
                  >
                    <template #prefix>
                      <el-icon><Search /></el-icon>
                    </template>
                  </el-input>
                  <el-button type="primary" @click="loadSensitiveWords">搜索</el-button>
                  <el-button type="success" @click="handleAddSensitiveWord">添加违禁词</el-button>
                  <el-button type="warning" @click="handleRefreshSensitiveWords">刷新缓存</el-button>
                </div>
              </div>
            </template>
            <el-table :data="sensitiveWords" v-loading="swLoading" stripe>
              <el-table-column prop="id" label="ID" width="80" />
              <el-table-column prop="word" label="违禁词" min-width="150" />
              <el-table-column prop="hitCount" label="命中次数" width="120" sortable />
              <el-table-column prop="createdAt" label="创建时间" width="180">
                <template #default="{ row }">
                  {{ formatTime(row.createdAt) }}
                </template>
              </el-table-column>
              <el-table-column label="操作" width="120" fixed="right">
                <template #default="{ row }">
                  <el-popconfirm title="确定删除该违禁词吗？" @confirm="handleDeleteSensitiveWord(row)">
                    <template #reference>
                      <el-button type="danger" size="small">删除</el-button>
                    </template>
                  </el-popconfirm>
                </template>
              </el-table-column>
            </el-table>
            <el-pagination
              v-model:current-page="swPagination.page"
              v-model:page-size="swPagination.pageSize"
              :total="swPagination.total"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next"
              @size-change="loadSensitiveWords"
              @current-change="loadSensitiveWords"
              style="margin-top: 20px"
            />
          </el-card>
        </el-tab-pane>

        <!-- 操作日志标签页 -->
        <el-tab-pane label="操作日志" name="logs">
          <el-card>
            <template #header>
              <div class="card-header">
                <h2>操作日志</h2>
                <div>
                  <el-input
                    v-model="logSearchAction"
                    placeholder="搜索操作类型"
                    style="width: 200px; margin-right: 10px"
                    clearable
                    @clear="handleLogSearch"
                    @keyup.enter="handleLogSearch"
                  >
                    <template #prefix>
                      <el-icon><Search /></el-icon>
                    </template>
                  </el-input>
                  <el-button type="primary" @click="handleLogSearch">搜索</el-button>
                </div>
              </div>
            </template>
            <el-table :data="opLogs" v-loading="logLoading" stripe>
              <el-table-column prop="id" label="ID" width="80" />
              <el-table-column prop="username" label="操作用户" width="120" />
              <el-table-column prop="action" label="操作类型" width="200" />
              <el-table-column prop="ip" label="IP地址" width="150" />
              <el-table-column label="操作详情" min-width="200">
                <template #default="{ row }">
                  <el-popover
                    v-if="row.detail"
                    placement="top"
                    width="300"
                    trigger="hover"
                  >
                    <template #reference>
                      <el-button type="text" size="small">查看详情</el-button>
                    </template>
                    <pre style="max-height: 200px; overflow: auto">{{ JSON.stringify(row.detail, null, 2) }}</pre>
                  </el-popover>
                  <span v-else style="color: #909399">无详情</span>
                </template>
              </el-table-column>
              <el-table-column prop="createdAt" label="操作时间" width="180">
                <template #default="{ row }">
                  {{ formatTime(row.createdAt) }}
                </template>
              </el-table-column>
            </el-table>
            <el-pagination
              v-model:current-page="logPagination.page"
              v-model:page-size="logPagination.pageSize"
              :total="logPagination.total"
              :page-sizes="[10, 20, 50]"
              layout="total, sizes, prev, pager, next"
              @size-change="handleLogSizeChange"
              @current-change="handleLogPageChange"
              style="margin-top: 20px"
            />
          </el-card>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 单个作品驳回对话框 -->
    <el-dialog v-model="rejectDialog.visible" title="驳回作品" width="500px">
      <el-form :model="rejectDialog.form">
        <el-form-item label="驳回原因">
          <el-input
            v-model="rejectDialog.form.reason"
            type="textarea"
            :rows="4"
            placeholder="请输入驳回原因"
            maxlength="255"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectDialog.visible = false">取消</el-button>
        <el-button type="danger" @click="confirmReject">确定驳回</el-button>
      </template>
    </el-dialog>

    <!-- 添加违禁词对话框 -->
    <el-dialog v-model="swDialog.visible" title="添加违禁词" width="400px">
      <el-form :model="swDialog.form" label-width="80px">
        <el-form-item label="违禁词">
          <el-input v-model="swDialog.form.word" placeholder="请输入违禁词" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="swDialog.visible = false">取消</el-button>
        <el-button type="primary" @click="confirmAddSensitiveWord">确定</el-button>
      </template>
    </el-dialog>

    <!-- 批量驳回对话框 -->
    <el-dialog v-model="batchRejectDialog.visible" title="批量驳回作品" width="500px">
      <el-alert
        :title="`将驳回 ${batchRejectDialog.postIds.length} 个作品`"
        type="warning"
        :closable="false"
        style="margin-bottom: 20px"
      />
      <el-form :model="batchRejectDialog">
        <el-form-item label="驳回原因">
          <el-input
            v-model="batchRejectDialog.reason"
            type="textarea"
            :rows="4"
            placeholder="请输入驳回原因（将应用于所有选中的作品）"
            maxlength="255"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="batchRejectDialog.visible = false">取消</el-button>
        <el-button type="danger" @click="confirmBatchReject">确定驳回</el-button>
      </template>
    </el-dialog>

    <!-- 申诉驳回对话框 -->
    <el-dialog v-model="appealRejectDialog.visible" title="驳回申诉" width="500px">
      <el-form :model="appealRejectDialog">
        <el-form-item label="驳回原因">
          <el-input
            v-model="appealRejectDialog.reason"
            type="textarea"
            :rows="4"
            placeholder="请输入驳回原因"
            maxlength="255"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="appealRejectDialog.visible = false">取消</el-button>
        <el-button type="danger" @click="confirmRejectAppeal">确定驳回</el-button>
      </template>
    </el-dialog>

    <!-- 用户操作对话框 -->
    <el-dialog v-model="userActionDialog.visible" :title="getUserActionTitle()" width="500px">
      <el-form :model="userActionDialog.form">
        <el-form-item label="原因" required>
          <el-input
            v-model="userActionDialog.form.reason"
            type="textarea"
            :rows="4"
            placeholder="请输入操作原因"
            maxlength="255"
            show-word-limit
          />
        </el-form-item>
        <el-form-item v-if="userActionDialog.type === 'mute'" label="禁言天数">
          <el-input-number
            v-model="userActionDialog.form.days"
            :min="1"
            :max="365"
            placeholder="留空表示永久禁言"
            style="width: 100%"
          />
          <div style="margin-top: 8px; color: #909399; font-size: 12px;">
            留空表示永久禁言
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="userActionDialog.visible = false">取消</el-button>
        <el-button type="primary" @click="handleUserActionConfirm">确定</el-button>
      </template>
    </el-dialog>

    <!-- 下架作品对话框 -->
    <el-dialog v-model="takeDownDialog.visible" title="下架作品" width="500px">
      <el-form :model="takeDownDialog">
        <el-form-item label="下架原因" required>
          <el-input
            v-model="takeDownDialog.reason"
            type="textarea"
            :rows="4"
            placeholder="请输入下架原因"
            maxlength="255"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="takeDownDialog.visible = false">取消</el-button>
        <el-button type="warning" @click="confirmTakeDown">确定下架</el-button>
      </template>
    </el-dialog>

    <!-- 举报内容详情对话框 -->
    <el-dialog v-model="contentDialogVisible" title="举报内容详情" width="600px">
      <div style="white-space: pre-wrap; max-height: 500px; overflow-y: auto; padding: 10px; background-color: #f5f7fa; border-radius: 4px;">
        <div style="margin-bottom: 10px;">{{ currentContent }}</div>
        <div v-if="currentImages && currentImages.length > 0" style="border-top: 1px solid #e4e7ed; padding-top: 10px;">
          <p style="margin-bottom: 10px; color: #606266;">相关图片：</p>
          <div style="display: flex; flex-wrap: wrap; gap: 10px;">
            <el-image
              v-for="(img, index) in currentImages"
              :key="index"
              :src="img"
              :preview-src-list="currentImages"
              fit="cover"
              style="width: 100px; height: 100px; border-radius: 4px;"
            />
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="contentDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  User, UserFilled, Document, Check, Clock, Close,
  View, Goods, Star, ChatDotRound, Search, ArrowDown,
  Warning, ChatLineRound, Lock, Unlock
} from '@element-plus/icons-vue'
import { adminApi } from '@/api/admin'
import { 
  getSensitiveWords, 
  addSensitiveWord, 
  deleteSensitiveWord, 
  refreshSensitiveWords 
} from '@/api/sensitiveWord'
import { getReports, processReport } from '@/api/report'
import Header from '@/components/Header.vue'

const activeTab = ref('statistics')
const auditSubTab = ref('pending')

const statistics = ref({
  totalUsers: 0,
  activeUsers: 0,
  newUsersToday: 0,
  totalPosts: 0,
  publishedPosts: 0,
  pendingPosts: 0,
  rejectedPosts: 0,
  totalLikes: 0,
  totalFavorites: 0,
  totalComments: 0,
  totalViews: 0,
  hotTags: []
})

const pendingPosts = ref([])
const pendingPostsTableRef = ref(null) // 表格引用
const selectedPosts = ref([]) // 选中的作品
const loading = ref(false)
const pagination = ref({
  page: 1,
  pageSize: 10,
  total: 0
})

// 已发布作品相关
const publishedPosts = ref([])
const publishedLoading = ref(false)
const publishedSearchKeyword = ref('')
const publishedPagination = ref({
  page: 1,
  pageSize: 20,
  total: 0
})
const takeDownDialog = ref({
  visible: false,
  postId: null,
  reason: ''
})

const rejectDialog = ref({
  visible: false,
  postId: null,
  form: {
    reason: ''
  }
})

const batchRejectDialog = ref({
  visible: false,
  postIds: [],
  reason: ''
})

const appeals = ref([])
const appealLoading = ref(false)
const appealFilter = ref(null)
const appealPagination = ref({
  page: 1,
  pageSize: 10,
  total: 0
})
const appealRejectDialog = ref({
  visible: false,
  appealId: null,
  reason: ''
})

// 用户管理相关
const users = ref([])
const userLoading = ref(false)
const userSearchKeyword = ref('')
const userPagination = ref({
  page: 1,
  pageSize: 20,
  total: 0
})

// 操作日志相关
const opLogs = ref([])
const logLoading = ref(false)
const logSearchAction = ref('')
const logPagination = ref({
  page: 1,
  pageSize: 20,
  total: 0
})

// 用户操作对话框
const userActionDialog = ref({
  visible: false,
  type: '', // warn/mute/ban
  userId: null,
  form: {
    reason: '',
    days: null // 禁言天数
  }
})

// 违禁词管理相关
const sensitiveWords = ref([])
const swLoading = ref(false)
const swSearchKeyword = ref('')
const swPagination = ref({
  page: 1,
  pageSize: 20,
  total: 0
})
const swDialog = ref({
  visible: false,
  form: {
    word: ''
  }
})

const loadSensitiveWords = async () => {
  swLoading.value = true
  try {
    const params = {
      page: swPagination.value.page,
      pageSize: swPagination.value.pageSize
    }
    if (swSearchKeyword.value) {
      params.keyword = swSearchKeyword.value
    }
    const result = await getSensitiveWords(params)
    sensitiveWords.value = result.records || []
    swPagination.value.total = result.total || 0
  } catch (error) {
    console.error('加载违禁词失败:', error)
    ElMessage.error('加载违禁词失败')
  } finally {
    swLoading.value = false
  }
}

const handleSwSearch = () => {
  swPagination.value.page = 1
  loadSensitiveWords()
}

const handleSwSizeChange = () => {
  swPagination.value.page = 1
  loadSensitiveWords()
}

const handleSwPageChange = () => {
  loadSensitiveWords()
}

const handleAddSensitiveWord = () => {
  swDialog.value.form = { word: '' }
  swDialog.value.visible = true
}

const confirmAddSensitiveWord = async () => {
  if (!swDialog.value.form.word.trim()) {
    ElMessage.warning('请输入违禁词')
    return
  }
  
  try {
    await addSensitiveWord(swDialog.value.form)
    ElMessage.success('添加成功')
    swDialog.value.visible = false
    loadSensitiveWords()
  } catch (error) {
    console.error('添加失败:', error)
    ElMessage.error('添加失败')
  }
}

const handleDeleteSensitiveWord = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除违禁词 "${row.word}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteSensitiveWord(row.id)
    ElMessage.success('删除成功')
    loadSensitiveWords()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

const handleRefreshSensitiveWords = async () => {
  try {
    await refreshSensitiveWords()
    ElMessage.success('刷新缓存成功')
    loadSensitiveWords()
  } catch (error) {
    console.error('刷新失败:', error)
    ElMessage.error('刷新失败')
  }
}

const loadStatistics = async () => {
  try {
    statistics.value = await adminApi.getStatistics()
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

const loadPendingPosts = async () => {
  loading.value = true
  try {
    const result = await adminApi.getPendingPosts({
      page: pagination.value.page,
      pageSize: pagination.value.pageSize
    })
    pendingPosts.value = result.records || []
    pagination.value.total = result.total || 0
  } catch (error) {
    console.error('加载待审核作品失败:', error)
    ElMessage.error('加载待审核作品失败')
  } finally {
    loading.value = false
  }
}

const handleApprove = async (post) => {
  try {
    await ElMessageBox.confirm('确定要通过该作品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    })
    
    await adminApi.auditPost(post.id, {
      auditStatus: 1 // 通过
    })
    ElMessage.success('审核通过')
    loadPendingPosts()
    loadStatistics()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('审核失败:', error)
      ElMessage.error('审核失败')
    }
  }
}

const handleReject = (post) => {
  rejectDialog.value.postId = post.id
  rejectDialog.value.form.reason = ''
  rejectDialog.value.visible = true
}

const confirmReject = async () => {
  if (!rejectDialog.value.form.reason.trim()) {
    ElMessage.warning('请输入驳回原因')
    return
  }

  try {
    await adminApi.auditPost(rejectDialog.value.postId, {
      auditStatus: 2, // 驳回
      auditReason: rejectDialog.value.form.reason.trim()
    })
    ElMessage.success('已驳回')
    rejectDialog.value.visible = false
    loadPendingPosts()
    loadStatistics()
  } catch (error) {
    console.error('驳回失败:', error)
    ElMessage.error('驳回失败')
  }
}

const handleDelete = async (post) => {
  try {
    await ElMessageBox.confirm('确定要删除该作品吗？删除后无法恢复！', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await adminApi.deleteViolationPost(post.id)
    ElMessage.success('删除成功')
    loadPendingPosts()
    loadStatistics()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

// 处理表格选择变化
const handleSelectionChange = (selection) => {
  selectedPosts.value = selection
}

// 批量通过
const handleBatchApprove = async () => {
  if (selectedPosts.value.length === 0) {
    ElMessage.warning('请先选择要审核的作品')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      `确定要通过选中的 ${selectedPosts.value.length} 个作品吗？`,
      '批量审核',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'success'
      }
    )
    
    loading.value = true
    const postIds = selectedPosts.value.map(post => post.id)
    await adminApi.batchAuditPosts({
      postIds: postIds,
      auditStatus: 1 // 通过
    })
    
    ElMessage.success(`成功通过 ${postIds.length} 个作品`)
    selectedPosts.value = []
    // 清除表格选择
    if (pendingPostsTableRef.value) {
      pendingPostsTableRef.value.clearSelection()
    }
    loadPendingPosts()
    loadStatistics()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量审核失败:', error)
      ElMessage.error(error.message || '批量审核失败')
    }
  } finally {
    loading.value = false
  }
}

// 批量驳回
const handleBatchReject = async () => {
  if (selectedPosts.value.length === 0) {
    ElMessage.warning('请先选择要审核的作品')
    return
  }
  
  // 打开批量驳回对话框
  batchRejectDialog.value.visible = true
  batchRejectDialog.value.postIds = selectedPosts.value.map(post => post.id)
  batchRejectDialog.value.reason = ''
}

// 确认批量驳回
const confirmBatchReject = async () => {
  if (!batchRejectDialog.value.reason.trim()) {
    ElMessage.warning('请输入驳回原因')
    return
  }
  
  try {
    loading.value = true
    await adminApi.batchAuditPosts({
      postIds: batchRejectDialog.value.postIds,
      auditStatus: 2, // 驳回
      auditReason: batchRejectDialog.value.reason.trim()
    })
    
    ElMessage.success(`成功驳回 ${batchRejectDialog.value.postIds.length} 个作品`)
    batchRejectDialog.value.visible = false
    batchRejectDialog.value.postIds = []
    batchRejectDialog.value.reason = ''
    selectedPosts.value = []
    // 清除表格选择
    if (pendingPostsTableRef.value) {
      pendingPostsTableRef.value.clearSelection()
    }
    loadPendingPosts()
    loadStatistics()
  } catch (error) {
    console.error('批量驳回失败:', error)
    ElMessage.error(error.message || '批量驳回失败')
  } finally {
    loading.value = false
  }
}

const handleSizeChange = () => {
  pagination.value.page = 1
  loadPendingPosts()
}

const handlePageChange = () => {
  loadPendingPosts()
}

// 已发布作品相关方法
const loadPublishedPosts = async () => {
  publishedLoading.value = true
  try {
    const params = {
      page: publishedPagination.value.page,
      pageSize: publishedPagination.value.pageSize
    }
    if (publishedSearchKeyword.value) {
      params.keyword = publishedSearchKeyword.value
    }
    const result = await adminApi.getPublishedPosts(params)
    publishedPosts.value = result.records || []
    publishedPagination.value.total = result.total || 0
  } catch (error) {
    console.error('加载已发布作品失败:', error)
    ElMessage.error('加载已发布作品失败')
  } finally {
    publishedLoading.value = false
  }
}

const handlePublishedSearch = () => {
  publishedPagination.value.page = 1
  loadPublishedPosts()
}

const handlePublishedSizeChange = () => {
  publishedPagination.value.page = 1
  loadPublishedPosts()
}

const handlePublishedPageChange = () => {
  loadPublishedPosts()
}

const handleViewPost = (post) => {
  // 在新窗口打开作品详情
  window.open(`/posts/${post.id}`, '_blank')
}

const handleTakeDown = (post) => {
  takeDownDialog.value.postId = post.id
  takeDownDialog.value.reason = ''
  takeDownDialog.value.visible = true
}

const confirmTakeDown = async () => {
  if (!takeDownDialog.value.reason.trim()) {
    ElMessage.warning('请输入下架原因')
    return
  }

  try {
    await adminApi.takeDownPost(takeDownDialog.value.postId, takeDownDialog.value.reason.trim())
    ElMessage.success('下架成功')
    takeDownDialog.value.visible = false
    loadPublishedPosts()
    loadStatistics()
  } catch (error) {
    console.error('下架失败:', error)
    ElMessage.error('下架失败')
  }
}

const handleRestore = async (post) => {
  try {
    await ElMessageBox.confirm('确定要恢复该作品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    })
    
    await adminApi.restorePost(post.id)
    ElMessage.success('恢复成功')
    loadPublishedPosts()
    loadStatistics()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('恢复失败:', error)
      ElMessage.error('恢复失败')
    }
  }
}

const handleDeletePublished = async (post) => {
  try {
    await ElMessageBox.confirm('确定要删除该作品吗？删除后将物理删除所有数据，无法恢复！', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await adminApi.deleteViolationPost(post.id)
    ElMessage.success('删除成功')
    loadPublishedPosts()
    loadStatistics()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

const loadAppeals = async () => {
  appealLoading.value = true
  try {
    const params = {
      page: appealPagination.value.page,
      pageSize: appealPagination.value.pageSize
    }
    if (appealFilter.value !== null) {
      params.status = appealFilter.value
    }
    
    const result = await adminApi.getAllAppeals(params)
    appeals.value = result.records || []
    appealPagination.value.total = result.total || 0
  } catch (error) {
    console.error('加载申诉列表失败:', error)
    ElMessage.error('加载申诉列表失败')
  } finally {
    appealLoading.value = false
  }
}

const handleAppealFilterChange = () => {
  appealPagination.value.page = 1
  loadAppeals()
}

const handleAppealSizeChange = () => {
  appealPagination.value.page = 1
  loadAppeals()
}

const handleAppealPageChange = () => {
  loadAppeals()
}

const handleApproveAppeal = async (appeal) => {
  try {
    await ElMessageBox.confirm('确定要通过该申诉吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    })
    
    await adminApi.handleAppeal(appeal.id, {
      status: 1, // 通过
      handleReason: '申诉通过'
    })
    ElMessage.success('申诉已通过')
    loadAppeals()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('处理申诉失败:', error)
      ElMessage.error('处理申诉失败')
    }
  }
}

const handleRejectAppeal = (appeal) => {
  appealRejectDialog.value.appealId = appeal.id
  appealRejectDialog.value.reason = ''
  appealRejectDialog.value.visible = true
}

const confirmRejectAppeal = async () => {
  if (!appealRejectDialog.value.reason.trim()) {
    ElMessage.warning('请输入驳回原因')
    return
  }

  try {
    await adminApi.handleAppeal(appealRejectDialog.value.appealId, {
      status: 2, // 驳回
      handleReason: appealRejectDialog.value.reason.trim()
    })
    ElMessage.success('申诉已驳回')
    appealRejectDialog.value.visible = false
    loadAppeals()
  } catch (error) {
    console.error('处理申诉失败:', error)
    ElMessage.error('处理申诉失败')
  }
}

const getAppealTypeName = (type) => {
  const typeMap = {
    punish: '处罚申诉',
    content: '内容申诉',
    account: '账号申诉'
  }
  return typeMap[type] || type
}

const getAppealStatusName = (status) => {
  const statusMap = {
    0: '待处理',
    1: '已通过',
    2: '已驳回'
  }
  return statusMap[status] || '未知'
}

const getAppealStatusColor = (status) => {
  const colorMap = {
    0: 'warning',
    1: 'success',
    2: 'danger'
  }
  return colorMap[status] || ''
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleString('zh-CN')
}

const getTagTypeName = (type) => {
  const typeMap = {
    role: '角色',
    series: '番剧',
    style: '风格',
    custom: '自定义'
  }
  return typeMap[type] || type
}

const getTagTypeColor = (type) => {
  const colorMap = {
    role: 'success',
    series: 'warning',
    style: 'info',
    custom: ''
  }
  return colorMap[type] || ''
}

// 举报管理相关方法
const reports = ref([])
const reportsTotal = ref(0)
const reportsPage = ref(1)
const reportsPageSize = ref(10)
const reportsLoading = ref(false)
const contentDialogVisible = ref(false)
const currentContent = ref('')
const currentImages = ref([])

const handleViewContent = (row) => {
  currentContent.value = row.fullContent || row.targetContent || '无内容'
  try {
    currentImages.value = row.images ? JSON.parse(row.images) : []
  } catch (e) {
    currentImages.value = []
  }
  contentDialogVisible.value = true
}

const loadReports = async () => {
  reportsLoading.value = true
  try {
    const res = await getReports({
      page: reportsPage.value,
      pageSize: reportsPageSize.value
    })
    reports.value = res.records
    reportsTotal.value = res.total
  } catch (error) {
    console.error(error)
  } finally {
    reportsLoading.value = false
  }
}

const handleProcessReport = async (row, action) => {
  try {
    const actionText = action === 1 ? '恢复内容' : '确认违规（内容将被驳回）'
    await ElMessageBox.confirm(`确定要执行"${actionText}"操作吗？`, '提示', {
      type: 'warning'
    })
    
    await processReport(row.id, action)
    ElMessage.success('操作成功')
    loadReports()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

// 用户管理相关方法
const loadUsers = async () => {
  userLoading.value = true
  try {
    const params = {
      page: userPagination.value.page,
      pageSize: userPagination.value.pageSize
    }
    if (userSearchKeyword.value) {
      params.keyword = userSearchKeyword.value
    }
    const result = await adminApi.getUserList(params)
    users.value = result.records || []
    userPagination.value.total = result.total || 0
  } catch (error) {
    console.error('加载用户列表失败:', error)
    ElMessage.error('加载用户列表失败')
  } finally {
    userLoading.value = false
  }
}

const handleUserSearch = () => {
  userPagination.value.page = 1
  loadUsers()
}

const handleUserSizeChange = () => {
  userPagination.value.page = 1
  loadUsers()
}

const handleUserPageChange = () => {
  loadUsers()
}

const handleUserAction = (command, user) => {
  userActionDialog.value.userId = user.id
  userActionDialog.value.type = command
  userActionDialog.value.form.reason = ''
  userActionDialog.value.form.days = null
  
  if (command === 'unban' || command === 'unmute') {
    // 直接执行解封/解禁言
    handleUserActionConfirm()
  } else {
    // 打开对话框
    userActionDialog.value.visible = true
  }
}

const handleUserActionConfirm = async () => {
  const { type, userId, form } = userActionDialog.value
  
  try {
    switch (type) {
      case 'warn':
        if (!form.reason.trim()) {
          ElMessage.warning('请输入警告原因')
          return
        }
        await adminApi.warnUser(userId, form.reason)
        ElMessage.success('警告成功')
        break
      case 'mute':
        if (!form.reason.trim()) {
          ElMessage.warning('请输入禁言原因')
          return
        }
        await adminApi.muteUser(userId, form.reason, form.days || null)
        ElMessage.success('禁言成功')
        break
      case 'ban':
        if (!form.reason.trim()) {
          ElMessage.warning('请输入封禁原因')
          return
        }
        await adminApi.banUser(userId, form.reason)
        ElMessage.success('封禁成功')
        break
      case 'unban':
        await adminApi.unbanUser(userId)
        ElMessage.success('解封成功')
        break
      case 'unmute':
        await adminApi.unmuteUser(userId)
        ElMessage.success('解禁言成功')
        break
    }
    userActionDialog.value.visible = false
    loadUsers()
  } catch (error) {
    console.error('操作失败:', error)
    ElMessage.error('操作失败，请重试')
  }
}

const getRoleName = (role) => {
  const roleMap = {
    ADMIN: '管理员',
    USER: '普通用户'
  }
  return roleMap[role] || role
}

const getRoleType = (role) => {
  const typeMap = {
    ADMIN: 'danger',
    USER: 'info'
  }
  return typeMap[role] || ''
}

const getPunishTypeName = (type) => {
  const typeMap = {
    warn: '警告',
    mute: '禁言',
    ban: '封禁'
  }
  return typeMap[type] || type
}

const getPunishTypeColor = (type) => {
  const colorMap = {
    warn: 'warning',
    mute: 'info',
    ban: 'danger'
  }
  return colorMap[type] || ''
}

// 操作日志相关方法
const loadOpLogs = async () => {
  logLoading.value = true
  try {
    const params = {
      page: logPagination.value.page,
      pageSize: logPagination.value.pageSize
    }
    if (logSearchAction.value) {
      params.action = logSearchAction.value
    }
    const result = await adminApi.getOpLogs(params)
    opLogs.value = result.records || []
    logPagination.value.total = result.total || 0
  } catch (error) {
    console.error('加载操作日志失败:', error)
    ElMessage.error('加载操作日志失败')
  } finally {
    logLoading.value = false
  }
}

const handleLogSearch = () => {
  logPagination.value.page = 1
  loadOpLogs()
}

const handleLogSizeChange = () => {
  logPagination.value.page = 1
  loadOpLogs()
}

const handleLogPageChange = () => {
  loadOpLogs()
}

const getUserActionTitle = () => {
  const titleMap = {
    warn: '警告用户',
    mute: '禁言用户',
    ban: '封禁用户'
  }
  return titleMap[userActionDialog.value.type] || '操作'
}

// 监听标签页切换
watch(activeTab, (newTab) => {
  if (newTab === 'users' && users.value.length === 0) {
    loadUsers()
  } else if (newTab === 'logs' && opLogs.value.length === 0) {
    loadOpLogs()
  } else if (newTab === 'appeals' && appeals.value.length === 0) {
    loadAppeals()
  } else if (newTab === 'reports' && reports.value.length === 0) {
    loadReports()
  } else if (newTab === 'audit' && auditSubTab.value === 'published' && publishedPosts.value.length === 0) {
    loadPublishedPosts()
  } else if (newTab === 'sensitive-words' && sensitiveWords.value.length === 0) {
    loadSensitiveWords()
  }
})

// 监听内容审核子标签页切换
watch(auditSubTab, (newTab) => {
  if (newTab === 'published' && publishedPosts.value.length === 0) {
    loadPublishedPosts()
  }
})

onMounted(() => {
  loadStatistics()
  loadPendingPosts()
  if (activeTab.value === 'appeals') {
    loadAppeals()
  }
})
</script>

<style scoped>
.admin-dashboard {
  min-height: 100vh;
}

.container {
  max-width: 1400px;
  margin: 20px auto;
  padding: 0 20px;
}

.statistics {
  padding: 20px 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
}
</style>
