<template>
  <div class="admin-dashboard">
    <Header />
    <div class="container">
      <div class="dashboard-header">
        <h1>管理控制台</h1>
        <p class="subtitle">系统运行状态概览</p>
      </div>

      <el-tabs v-model="activeTab" class="dashboard-tabs">
        <!-- 数据统计标签页 -->
        <el-tab-pane label="数据概览" name="statistics">
          <div class="stats-overview">
            <div class="dashboard-header-mini">
              <span class="section-title">核心指标</span>
              <el-button :icon="Refresh" circle size="small" @click="loadStatistics" />
            </div>
            
            <el-row :gutter="20">
              <el-col :span="6">
                <div class="stat-card primary-gradient">
                  <div class="stat-icon">
                    <el-icon><User /></el-icon>
                  </div>
                  <div class="stat-info">
                    <div class="label">总用户数</div>
                    <div class="value">{{ statistics.totalUsers }}</div>
                    <div class="sub-text">今日 +{{ statistics.newUsersToday }}</div>
                  </div>
                </div>
              </el-col>
              <el-col :span="6">
                <div class="stat-card success-gradient">
                  <div class="stat-icon">
                    <el-icon><UserFilled /></el-icon>
                  </div>
                  <div class="stat-info">
                    <div class="label">月活跃用户</div>
                    <div class="value">{{ statistics.activeUsers }}</div>
                    <div class="sub-text">最近30天</div>
                  </div>
                </div>
              </el-col>
              <el-col :span="6">
                <div class="stat-card warning-gradient">
                  <div class="stat-icon">
                    <el-icon><Document /></el-icon>
                  </div>
                  <div class="stat-info">
                    <div class="label">总作品数</div>
                    <div class="value">{{ statistics.totalPosts }}</div>
                    <div class="sub-text">
                       <span class="dot success"></span>{{ statistics.publishedPosts }} 发布
                    </div>
                  </div>
                </div>
              </el-col>
              <el-col :span="6">
                <div class="stat-card danger-gradient">
                  <div class="stat-icon">
                    <el-icon><View /></el-icon>
                  </div>
                  <div class="stat-info">
                    <div class="label">总浏览量</div>
                    <div class="value">{{ statistics.totalViews }}</div>
                    <div class="sub-text">互动 {{ statistics.totalLikes + statistics.totalComments }}</div>
                  </div>
                </div>
              </el-col>
            </el-row>

            <el-row :gutter="24" class="mt-24">
              <el-col :span="16">
                 <div class="chart-panel">
                    <div class="section-header" style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px;">
                       <span class="section-title" style="font-size: 16px; font-weight: bold;">热门标签趋势</span>
                       <div class="header-actions">
                         <el-select v-model="statsFilter.days" size="small" style="width: 100px" @change="loadStatistics">
                            <el-option label="近7天" :value="7" />
                            <el-option label="近30天" :value="30" />
                            <el-option label="全部" :value="null" />
                         </el-select>
                         <el-select v-model="statsFilter.section" size="small" style="width: 100px; margin-left: 8px" @change="loadStatistics" clearable placeholder="全部版块">
                            <el-option label="技巧" value="技巧" />
                            <el-option label="妆造" value="妆造" />
                            <el-option label="展会" value="展会" />
                            <el-option label="其他" value="其他" />
                         </el-select>
                       </div>
                    </div>
                    <el-table :data="statistics.hotTags" :header-cell-style="{ background: '#f5f7fa' }" style="width: 100%">
                       <el-table-column prop="name" label="标签名称">
                         <template #default="{ row }">
                           <el-tag effect="plain" round>{{ row.name }}</el-tag>
                         </template>
                       </el-table-column>
                       <el-table-column prop="type" label="类型" width="120">
                         <template #default="{ row }">
                           <el-tag :type="getTagTypeColor ? getTagTypeColor(row.type) : ''" size="small" effect="light">
                             {{ getTagTypeName ? getTagTypeName(row.type) : row.type }}
                           </el-tag>
                         </template>
                       </el-table-column>
                       <el-table-column prop="hotScore" label="热度" align="right">
                         <template #default="{ row }">
                            <div class="hot-score">
                               <el-icon color="#f56c6c"><Star /></el-icon>
                               <span style="margin-left: 4px; font-weight: bold;">{{ row.hotScore }}</span>
                            </div>
                         </template>
                       </el-table-column>
                       <el-table-column prop="usageCount" label="使用次数" align="right" />
                    </el-table>
                 </div>
              </el-col>
              
              <el-col :span="8">
                 <div class="chart-panel">
                    <div class="section-header">
                       <span class="section-title">审核概览</span>
                    </div>
                    <div class="audit-stats-container">
                       <div class="audit-stat-item">
                          <div class="stat-circle pending">{{ statistics.pendingPosts }}</div>
                          <span>待审核</span>
                       </div>
                       <div class="audit-stat-item">
                          <div class="stat-circle rejected">{{ statistics.rejectedPosts }}</div>
                          <span>已驳回</span>
                       </div>
                       <div class="audit-stat-item">
                          <div class="stat-circle published">{{ statistics.publishedPosts }}</div>
                          <span>已发布</span>
                       </div>
                    </div>
                 </div>
              </el-col>
            </el-row>

          </div>
        </el-tab-pane>


        <!-- 内容审核标签页 -->
        <el-tab-pane label="内容审核" name="audit">
          <div class="audit-section">
            <div class="section-header">
              <div class="left">
                <h3 class="section-title">作品管理</h3>
              </div>
              <div class="right">
                <el-input
                  v-model="publishedSearchKeyword"
                  placeholder="搜索标题或作者"
                  class="search-input"
                  clearable
                  @clear="handlePublishedSearch"
                  @keyup.enter="handlePublishedSearch"
                >
                  <template #prefix>
                    <el-icon><Search /></el-icon>
                  </template>
                </el-input>
                <el-button type="primary" @click="handlePublishedSearch">搜索</el-button>
                <el-button @click="loadPublishedPosts">刷新</el-button>
              </div>
            </div>

            <el-card shadow="never" class="table-card">
              <el-table :data="publishedPosts" v-loading="publishedLoading" :header-cell-style="{ background: '#f5f7fa' }">
                <el-table-column prop="id" label="ID" width="80" align="center" />
                <el-table-column prop="title" label="标题" min-width="200">
                  <template #default="{ row }">
                    <span class="post-title" @click="handleViewPost(row)">{{ row.title }}</span>
                  </template>
                </el-table-column>
                <el-table-column prop="authorName" label="作者" width="150" />
                <el-table-column label="数据" width="180">
                  <template #default="{ row }">
                    <div class="post-stats">
                      <span><el-icon><View /></el-icon> {{ row.viewCount }}</span>
                      <span><el-icon><ThumbUp /></el-icon> {{ row.likeCount }}</span>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="section" label="板块" width="100">
                  <template #default="{ row }">
                    <el-tag size="small" effect="plain">{{ getSectionLabel(row.section) }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="{ row }">
                    <el-tag :type="getStatusType(row.status)" size="small" effect="dark">
                      {{ getStatusText(row.status) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="createdAt" label="发布时间" width="180">
                  <template #default="{ row }">
                    <span class="time-text">{{ formatDate(row.createdAt) }}</span>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="200" fixed="right">
                  <template #default="{ row }">
                    <el-button link type="primary" @click="handleViewPost(row)">查看</el-button>
                    <el-button link type="warning" @click="handleAudit(row)" v-if="row.status === 'PENDING'">审核</el-button>
                    <el-button link type="danger" @click="handleDeletePost(row)">删除</el-button>
                  </template>
                </el-table-column>
              </el-table>

              <div class="pagination-container">
                <el-pagination
                  v-model:current-page="publishedPagination.page"
                  v-model:page-size="publishedPagination.pageSize"
                  :page-sizes="[10, 20, 50, 100]"
                  layout="total, sizes, prev, pager, next, jumper"
                  :total="publishedPagination.total"
                  @size-change="handlePublishedSizeChange"
                  @current-change="handlePublishedPageChange"
                  background
                />
              </div>
            </el-card>
          </div>
        </el-tab-pane>

        <!-- 举报管理标签页 -->
        <el-tab-pane label="举报管理" name="reports">
          <div class="report-section">
            <div class="section-header">
              <div class="left">
                <span class="section-title">举报处理</span>
              </div>
              <div class="right">
                <el-button type="primary" plain :icon="Refresh" @click="loadReports">刷新列表</el-button>
              </div>
            </div>
            <el-card shadow="never" class="table-card">
              <el-table :data="reports" v-loading="reportsLoading" :header-cell-style="{ background: '#f5f7fa' }">
                <el-table-column prop="reporterName" label="举报人" width="150" />
                <el-table-column label="被举报内容" min-width="200">
                  <template #default="{ row }">
                    <div class="report-content">
                      <el-tag size="small" effect="plain" :type="row.targetType === 'POST' ? 'primary' : 'success'">
                        {{ row.targetType === 'POST' ? '作品' : '评论' }}
                      </el-tag>
                      <span class="content-link">{{ row.targetContent }}</span>
                      <el-button link type="primary" size="small" @click="handleViewContent(row)">查看</el-button>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="reason" label="举报原因" width="150">
                   <template #default="{ row }">
                    <el-tag type="danger" size="small" effect="light">{{ row.reason }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="createdAt" label="举报时间" width="180">
                  <template #default="{ row }">
                    <span class="time-text">{{ formatDate(row.createdAt) }}</span>
                  </template>
                </el-table-column>
                <el-table-column label="状态" width="100">
                  <template #default="{ row }">
                    <el-tag :type="row.status === 1 ? 'success' : 'warning'" effect="dark" size="small">
                      {{ row.status === 1 ? '已处理' : '待处理' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="200" fixed="right">
                  <template #default="{ row }">
                    <div v-if="row.status === 0">
                      <el-button link type="success" @click="handleProcessReport(row, 1)">忽略</el-button>
                      <el-button link type="danger" @click="handleProcessReport(row, 2)">处罚</el-button>
                    </div>
                    <span v-else class="text-secondary">已结束</span>
                  </template>
                </el-table-column>
              </el-table>
              
              <div class="pagination-container">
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
          </div>
        </el-tab-pane>

        <!-- 用户管理标签页 -->
        <el-tab-pane label="用户管理" name="users">
          <div class="user-section">
            <div class="section-header">
              <div class="left">
                <h3 class="section-title">用户列表</h3>
              </div>
              <div class="right">
                <el-input
                  v-model="userSearchKeyword"
                  placeholder="搜索用户名/昵称/邮箱"
                  class="search-input"
                  clearable
                  @clear="handleUserSearch"
                  @keyup.enter="handleUserSearch"
                >
                  <template #prefix>
                    <el-icon><Search /></el-icon>
                  </template>
                </el-input>
                <el-button type="primary" @click="handleUserSearch">搜索</el-button>
                <el-button @click="loadUsers">刷新</el-button>
              </div>
            </div>

            <el-card shadow="never" class="table-card">
              <el-table :data="users" v-loading="userLoading" :header-cell-style="{ background: '#f5f7fa' }">
                <el-table-column prop="id" label="ID" width="80" align="center" />
                <el-table-column label="用户" width="200">
                  <template #default="{ row }">
                    <div class="user-cell">
                    <el-avatar :size="32" :src="sanitizeAvatar(row.avatar)">{{ row.nickname?.charAt(0) }}</el-avatar>
                      <div class="user-info">
                        <div class="nickname">{{ row.nickname }}</div>
                        <div class="username">@{{ row.username }}</div>
                      </div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="email" label="邮箱" width="180" show-overflow-tooltip />
                <el-table-column label="角色" width="150">
                  <template #default="{ row }">
                    <div class="role-tags">
                      <el-tag
                        v-for="role in row.roles"
                        :key="role"
                        :type="getRoleType(role)"
                        size="small"
                        effect="plain"
                      >
                        {{ getRoleName(role) }}
                      </el-tag>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column label="状态" width="240">
                  <template #default="{ row }">
                    <el-tag :type="row.status === 0 ? 'success' : 'danger'" size="small" effect="dark">
                      {{ row.status === 0 ? '正常' : '封禁' }}
                    </el-tag>
                    <template v-if="row.status === 0">
                      <el-tag 
                        v-if="(row.activePunishes || []).some(p => p.type === 'mute')" 
                        type="info" size="small" effect="plain" style="margin-left:6px">
                        禁言中
                      </el-tag>
                      <el-tag 
                        v-if="(row.activePunishes || []).some(p => p.type === 'warn')" 
                        type="warning" size="small" effect="plain" style="margin-left:6px">
                        已警告 {{ row.warnCountActive ?? 0 }} 次
                      </el-tag>
                    </template>
                  </template>
                </el-table-column>
                <el-table-column prop="createdAt" label="注册时间" width="180">
                  <template #default="{ row }">
                    <span class="time-text">{{ formatDate(row.createdAt) }}</span>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="120" fixed="right">
                  <template #default="{ row }">
                    <el-dropdown trigger="click" @command="(cmd) => handleUserAction(cmd, row)">
                      <el-button link type="primary">
                        管理 <el-icon class="el-icon--right"><ArrowDown /></el-icon>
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
                        </el-dropdown-menu>
                      </template>
                    </el-dropdown>
                  </template>
                </el-table-column>
              </el-table>

              <div class="pagination-container">
                <el-pagination
                  v-model:current-page="userPagination.page"
                  v-model:page-size="userPagination.pageSize"
                  :total="userPagination.total"
                  :page-sizes="[10, 20, 50]"
                  layout="total, sizes, prev, pager, next"
                  @size-change="handleUserSizeChange"
                  @current-change="handleUserPageChange"
                  background
                />
              </div>
            </el-card>
          </div>
        </el-tab-pane>

        <!-- 申诉处理标签页 -->
        <el-tab-pane label="申诉处理" name="appeals">
          <div class="appeal-section">
            <div class="section-header">
              <div class="left">
                <span class="section-title">用户申诉</span>
                <el-select 
                  v-model="appealFilter" 
                  placeholder="状态筛选" 
                  style="width: 140px" 
                  clearable 
                  @change="loadAppeals"
                >
                  <el-option label="待处理" :value="0" />
                  <el-option label="已通过" :value="1" />
                  <el-option label="已驳回" :value="2" />
                </el-select>
              </div>
              <div class="right">
                <el-button type="primary" plain :icon="Refresh" @click="loadAppeals">刷新列表</el-button>
              </div>
            </div>

            <el-table :data="appeals" v-loading="appealLoading" :header-cell-style="{ background: '#f5f7fa' }">
              <el-table-column prop="id" label="ID" width="80" align="center" />
              <el-table-column prop="username" label="申诉用户" width="180">
                <template #default="{ row }">
                  <div class="user-cell">
                    <el-avatar :size="32" :src="sanitizeAvatar(row.avatar)">{{ (row.nickname || row.username || '').charAt(0) }}</el-avatar>
                    <span class="username">{{ row.nickname || row.username }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="type" label="申诉类型" width="120">
                <template #default="{ row }">
                  <el-tag effect="plain" :type="row.type === 0 ? 'warning' : 'info'">
                    {{ getAppealTypeName(row.type, row.punishType) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="content" label="申诉理由" min-width="200">
                <template #default="{ row }">
                  <div class="appeal-content-wrapper">
                    <div class="appeal-content-text">{{ row.content }}</div>
                    <el-button 
                      link 
                      type="primary" 
                      size="small" 
                      @click="showAppealContent(row)"
                    >
                      查看
                    </el-button>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="100" align="center">
                <template #default="{ row }">
                  <el-tag :type="row.status === 0 ? 'warning' : row.status === 1 ? 'success' : 'danger'" effect="dark">
                    {{ row.status === 0 ? '待处理' : row.status === 1 ? '已通过' : '已驳回' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="handlerName" label="处理人" width="120" />
              <el-table-column prop="createdAt" label="提交时间" width="180">
                <template #default="{ row }">
                  <div class="time-cell">
                    <el-icon><Clock /></el-icon>
                    <span>{{ formatTime(row.createdAt) }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="150" fixed="right" align="center">
                <template #default="{ row }">
                  <div v-if="row.status === 0" class="action-buttons">
                    <el-popconfirm title="确定通过该申诉吗？" @confirm="handleApproveAppeal(row)">
                      <template #reference>
                        <el-button link type="success" size="small">通过</el-button>
                      </template>
                    </el-popconfirm>
                    <el-button link type="danger" size="small" @click="handleRejectAppeal(row)">驳回</el-button>
                  </div>
                  <el-tag v-else type="info" size="small">已结束</el-tag>
                </template>
              </el-table-column>
            </el-table>

            <div class="pagination-container">
              <el-pagination
                v-model:current-page="appealPagination.page"
                v-model:page-size="appealPagination.pageSize"
                :total="appealPagination.total"
                :page-sizes="[10, 20, 50]"
                layout="total, sizes, prev, pager, next, jumper"
                @size-change="handleAppealSizeChange"
                @current-change="handleAppealPageChange"
                background
              />
            </div>
          </div>
        </el-tab-pane>

        <!-- 违禁词管理标签页 -->
        <el-tab-pane label="违禁词管理" name="sensitive-words">
          <div class="sensitive-section">
            <div class="section-header">
              <div class="left">
                <span class="section-title">违禁词库</span>
                <el-input
                  v-model="swSearchKeyword"
                  placeholder="搜索违禁词..."
                  style="width: 220px"
                  clearable
                  @clear="loadSensitiveWords"
                  @keyup.enter="loadSensitiveWords"
                >
                  <template #prefix>
                    <el-icon><Search /></el-icon>
                  </template>
                </el-input>
                <el-button type="primary" @click="loadSensitiveWords">搜索</el-button>
              </div>
              <div class="right">
                <el-button type="primary" plain @click="handleAddSensitiveWord">
                   <el-icon style="margin-right: 4px"><Plus /></el-icon>添加违禁词
                </el-button>
                <el-button type="warning" plain @click="handleRefreshSensitiveWords">
                   <el-icon style="margin-right: 4px"><Refresh /></el-icon>刷新缓存
                </el-button>
              </div>
            </div>

            <el-table :data="sensitiveWords" v-loading="swLoading" :header-cell-style="{ background: '#f5f7fa' }">
              <el-table-column prop="id" label="ID" width="80" align="center" />
              <el-table-column prop="word" label="违禁词" min-width="150">
                <template #default="{ row }">
                   <el-tag type="danger" effect="plain">{{ row.word }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="hitCount" label="命中次数" width="120" sortable align="center">
                <template #default="{ row }">
                   <span class="stat-num">{{ row.hitCount }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="createdAt" label="创建时间" width="180">
                <template #default="{ row }">
                  <div class="time-cell">
                    <el-icon><Clock /></el-icon>
                    <span>{{ formatTime(row.createdAt) }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="120" fixed="right" align="center">
                <template #default="{ row }">
                  <el-popconfirm title="确定删除该违禁词吗？" @confirm="handleDeleteSensitiveWord(row)">
                    <template #reference>
                      <el-button link type="danger" size="small">删除</el-button>
                    </template>
                  </el-popconfirm>
                </template>
              </el-table-column>
            </el-table>

            <div class="pagination-container">
              <el-pagination
                v-model:current-page="swPagination.page"
                v-model:page-size="swPagination.pageSize"
                :total="swPagination.total"
                :page-sizes="[10, 20, 50, 100]"
                layout="total, sizes, prev, pager, next, jumper"
                @size-change="loadSensitiveWords"
                @current-change="loadSensitiveWords"
                background
              />
            </div>
          </div>
        </el-tab-pane>

        <!-- 操作日志标签页 -->
        <el-tab-pane label="操作日志" name="logs">
          <div class="log-section">
            <div class="section-header">
              <div class="left">
                <span class="section-title">操作日志</span>
                <el-input
                  v-model="logSearchAction"
                  placeholder="搜索操作类型..."
                  style="width: 220px"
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

            <el-table :data="opLogs" v-loading="logLoading" :header-cell-style="{ background: '#f5f7fa' }">
              <el-table-column prop="id" label="ID" width="80" align="center" />
              <el-table-column prop="username" label="操作用户" width="150">
                 <template #default="{ row }">
                   <div class="user-cell">
                      <el-avatar :size="24" :src="sanitizeAvatar(row.avatar)">{{ displayUsername(row).charAt(0) }}</el-avatar>
                      <span style="margin-left: 8px">{{ displayUsername(row) }}</span>
                   </div>
                 </template>
              </el-table-column>
              <el-table-column prop="action" label="操作类型" width="200">
                <template #default="{ row }">
                   <el-tag :type="actionTagType(row.action)" effect="plain">{{ actionLabel(row.action) }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="摘要" min-width="260">
                <template #default="{ row }">
                  <span>{{ summarizeLog(row) }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="ip" label="IP地址" width="150">
                <template #default="{ row }">
                   <span class="ip-text">{{ formatIp(row.ip) }}</span>
                </template>
              </el-table-column>
              <el-table-column label="操作详情" min-width="200">
                <template #default="{ row }">
                  <el-popover
                    v-if="row.detail"
                    placement="top"
                    width="400"
                    trigger="hover"
                  >
                    <template #reference>
                      <el-button link type="primary" size="small">查看详情</el-button>
                    </template>
                    <pre style="max-height: 300px; overflow: auto; font-family: monospace; background: #f5f7fa; padding: 10px; border-radius: 4px;">{{ JSON.stringify(row.detail, null, 2) }}</pre>
                  </el-popover>
                  <span v-else style="color: #909399">无详情</span>
                </template>
              </el-table-column>
              <el-table-column prop="createdAt" label="操作时间" width="180">
                <template #default="{ row }">
                  <div class="time-cell">
                    <el-icon><Clock /></el-icon>
                    <span>{{ formatTime(row.createdAt) }}</span>
                  </div>
                </template>
              </el-table-column>
            </el-table>

            <div class="pagination-container">
              <el-pagination
                v-model:current-page="logPagination.page"
                v-model:page-size="logPagination.pageSize"
                :total="logPagination.total"
                :page-sizes="[10, 20, 50]"
                layout="total, sizes, prev, pager, next, jumper"
                @size-change="handleLogSizeChange"
                @current-change="handleLogPageChange"
                background
              />
            </div>
          </div>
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
        <el-button type="primary" @click="confirmUserAction">确定</el-button>
      </template>
    </el-dialog>

    <!-- 举报处罚对话框 -->
    <el-dialog v-model="reportProcessDialog.visible" title="举报处罚" width="500px">
      <el-form :model="reportProcessDialog.form" label-width="80px">
        <el-form-item label="举报内容">
          <div class="content-summary" style="background: #f5f7fa; padding: 10px; border-radius: 4px;">
            <el-tag size="small" style="margin-right: 8px">{{ reportProcessDialog.row?.targetType }}</el-tag>
            {{ reportProcessDialog.row?.targetContent }}
          </div>
        </el-form-item>
        <el-form-item label="处罚方式">
          <el-radio-group v-model="reportProcessDialog.form.action">
            <el-radio :label="2">违规下架 (可申诉)</el-radio>
            <el-radio :label="3" v-if="reportProcessDialog.row?.targetType === 'POST'">物理删除 (不可恢复)</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="处罚备注">
          <el-input
            v-model="reportProcessDialog.form.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入处罚理由/备注"
            maxlength="255"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reportProcessDialog.visible = false">取消</el-button>
        <el-button type="danger" @click="confirmProcessReport">确定处罚</el-button>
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
      <div class="report-detail-container">
        <div class="detail-section">
          <div class="section-title">举报信息</div>
          <div class="info-grid">
            <div class="info-item">
              <span class="label">举报人：</span>
              <span class="value">{{ currentReportRow?.reporterName || '未知' }}</span>
            </div>
            <div class="info-item">
              <span class="label">举报时间：</span>
              <span class="value">{{ formatDate(currentReportRow?.createdAt) }}</span>
            </div>
            <div class="info-item">
              <span class="label">举报原因：</span>
              <el-tag type="danger" size="small" effect="light">{{ currentReportRow?.reason }}</el-tag>
            </div>
            <div class="info-item">
              <span class="label">内容类型：</span>
              <el-tag size="small">{{ currentReportRow?.targetType === 'POST' ? '帖子' : '评论' }}</el-tag>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <div class="section-title">被举报内容</div>
          <div class="content-preview-box">
            <div v-if="parsedContentSegments.title" class="content-title">
              {{ parsedContentSegments.title }}
            </div>
            <template v-if="parsedContentSegments.segments.length > 0">
              <div v-for="(segment, index) in parsedContentSegments.segments" :key="index" class="content-segment">
                <template v-if="segment.type === 'text'">
                  <div class="text-content" v-html="formatText(segment.content)"></div>
                </template>
                <template v-else-if="segment.type === 'image'">
                  <div class="image-wrapper">
                    <el-image
                      :src="segment.content"
                      :preview-src-list="[segment.content]"
                      fit="contain"
                      class="content-image"
                      loading="lazy"
                    >
                      <template #error>
                        <div class="image-error">
                          <el-icon><Picture /></el-icon>
                          <span>图片加载失败</span>
                        </div>
                      </template>
                    </el-image>
                  </div>
                </template>
              </div>
            </template>
            <div v-else class="empty-content">
              暂无内容或内容已被删除
            </div>
            
            <div v-if="currentImages && currentImages.length > 0 && !hasInlineImages" class="extra-images">
              <div class="extra-images-title">相关图片：</div>
              <div class="image-grid">
                <el-image
                  v-for="(img, index) in currentImages"
                  :key="index"
                  :src="img"
                  :preview-src-list="currentImages"
                  fit="cover"
                  class="extra-image"
                />
              </div>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="contentDialogVisible = false">关闭</el-button>
          <el-button 
            type="primary" 
            @click="handleProcessReport(currentReportRow, 2)"
            v-if="currentReportRow?.status === 0"
          >
            去处理
          </el-button>
        </span>
      </template>
    </el-dialog>
    <!-- 申诉内容详情弹窗 -->
    <el-dialog
      v-model="appealContentDialog.visible"
      title="申诉详情"
      width="500px"
      append-to-body
    >
      <div class="appeal-detail-content">
        <div class="detail-item">
          <span class="label">申诉用户：</span>
          <span class="value">{{ appealContentDialog.row?.nickname || appealContentDialog.row?.username }}</span>
        </div>
        <div class="detail-item">
          <span class="label">申诉类型：</span>
          <span class="value">{{ getAppealTypeName(appealContentDialog.row?.type, appealContentDialog.row?.punishType) }}</span>
        </div>
        <div class="detail-item">
          <span class="label">提交时间：</span>
          <span class="value">{{ formatTime(appealContentDialog.row?.createdAt) }}</span>
        </div>
        <div class="detail-item full-width">
          <span class="label">申诉理由：</span>
          <div class="value content-box">{{ appealContentDialog.row?.content }}</div>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="appealContentDialog.visible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, watch, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  User, UserFilled, Document, Check, Clock, Close,
  View, CircleCheckFilled, Star, ChatDotRound, Search, ArrowDown,
  Warning, ChatLineRound, Lock, Unlock, Refresh, Plus
} from '@element-plus/icons-vue'
import ThumbUp from '@/components/ThumbUp.vue'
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
const auditSubTab = ref('published')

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
const statsFilter = ref({
  days: 30,
  section: null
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
const appealContentDialog = ref({
  visible: false,
  row: null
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
  pageSize: 10,
  total: 0
})

const reportProcessDialog = ref({
  visible: false,
  row: null,
  form: {
    action: 2,
    remark: ''
  }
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
    statistics.value = await adminApi.getStatistics(statsFilter.value)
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

// 统一删除入口，供表格按钮调用
const handleDeletePost = async (post) => {
  // 复用已发布删除逻辑
  await handleDeletePublished(post)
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

const showAppealContent = (row) => {
  appealContentDialog.value.row = row
  appealContentDialog.value.visible = true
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

const formatDate = (time) => formatTime(time)

const formatIp = (ip) => {
  if (!ip) return ''
  if (ip === '0:0:0:0:0:0:0:1' || ip === '::1') return '127.0.0.1'
  const idx = ip.indexOf(',')
  if (idx > 0) return ip.substring(0, idx).trim()
  return ip
}

const getStatusType = (status) => {
  // 兼容数字和字符串状态
  if (status === 0 || status === 'NORMAL' || status === 'PUBLISHED') return 'success'
  if (status === 1 || status === 'PENDING' || status === 'HIDDEN') return 'warning'
  if (status === 2 || status === 'DRAFT') return 'info'
  if (status === 3 || status === 'REJECTED' || status === 'BANNED') return 'danger'
  return 'info'
}

const getStatusText = (status) => {
  if (status === 0 || status === 'NORMAL' || status === 'PUBLISHED') return '已发布'
  if (status === 1 || status === 'PENDING') return '待审核' // 或者 '隐藏'，视具体业务定义
  if (status === 2 || status === 'DRAFT') return '草稿'
  if (status === 3 || status === 'REJECTED') return '已驳回'
  if (status === 'HIDDEN') return '隐藏'
  if (status === 'BANNED') return '封禁'
  return status
}

const getSectionLabel = (section) => {
  if (section === '其他') return '闲聊'
  return section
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

const formatText = (text) => {
  if (!text) return ''
  let html = text
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#039;")
  
  html = html
    .replace(/\[b\]([\s\S]*?)\[\/b\]/g, '<b>$1</b>')
    .replace(/\[i\]([\s\S]*?)\[\/i\]/g, '<i>$1</i>')
    .replace(/\[quote\]([\s\S]*?)\[\/quote\]/g, '<blockquote>$1</blockquote>')
    
  return html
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
const currentReportRow = ref(null)

// 解析内容的计算属性
const parsedContentSegments = computed(() => {
  const segments = []
  const regex = /\[img:(.*?)\]/g
  let lastIndex = 0
  let match
  let title = ''
  let content = ''
  
  const rawContent = currentContent.value || ''

  // 如果是帖子，尝试分离标题和内容
  if (currentReportRow.value?.targetType === 'POST') {
    // 优先使用 row 中的 title 字段（如果后端提供了）
    if (currentReportRow.value.targetTitle) {
      title = currentReportRow.value.targetTitle
      content = rawContent
    } else {
      // 尝试从内容的第一行提取标题
      const firstLineEnd = rawContent.indexOf('\n')
      if (firstLineEnd > 0) {
        title = rawContent.substring(0, firstLineEnd).trim()
        content = rawContent.substring(firstLineEnd + 1).trim()
      } else {
        // 如果没有换行，可能全部是标题或者全部是内容，这里暂且当作内容
        content = rawContent
      }
    }
  } else {
    content = rawContent
  }

  if (!content) return { title, segments: [] }

  while ((match = regex.exec(content)) !== null) {
    if (match.index > lastIndex) {
      const text = content.substring(lastIndex, match.index)
      if (text) {
        segments.push({ type: 'text', content: text })
      }
    }
    segments.push({ type: 'image', content: match[1] })
    lastIndex = regex.lastIndex
  }

  if (lastIndex < content.length) {
    segments.push({ type: 'text', content: content.substring(lastIndex) })
  }

  return { title, segments }
})

const hasInlineImages = computed(() => {
  return parsedContentSegments.value.segments.some(segment => segment.type === 'image')
})

const handleViewContent = (row) => {
  currentReportRow.value = row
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
  if (action === 1) {
    // 忽略举报
    try {
      await ElMessageBox.confirm(`确定要忽略该举报并恢复内容吗？`, '提示', {
        type: 'success'
      })
      await processReport(row.id, 1)
      ElMessage.success('操作成功')
      loadReports()
    } catch (e) {
      if (e !== 'cancel') console.error(e)
    }
  } else {
    // 处罚举报
    reportProcessDialog.value.row = row
    reportProcessDialog.value.form.action = 2
    reportProcessDialog.value.form.remark = ''
    reportProcessDialog.value.visible = true
  }
}

const confirmProcessReport = async () => {
  const { row, form } = reportProcessDialog.value
  try {
    await processReport(row.id, form.action, form.remark)
    ElMessage.success('处罚成功')
    reportProcessDialog.value.visible = false
    loadReports()
  } catch (error) {
    console.error('处罚失败:', error)
    ElMessage.error('处罚失败')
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

// 兼容对话框确认按钮绑定的名称
const confirmUserAction = async () => {
  await handleUserActionConfirm()
}

const getAppealTypeName = (type, punishType) => {
  if (type === 'punish' && punishType) {
    const map = {
      'warn': '警告申诉',
      'mute': '禁言申诉',
      'ban': '封禁申诉'
    }
    return map[punishType] || '处罚申诉'
  }
  
  const map = {
    'post': '作品申诉',
    'comment': '评论申诉',
    'account': '账号申诉',
    'punish': '处罚申诉'
  }
  return map[type] || '未知申诉'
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

const sanitizeAvatar = (src) => {
  if (!src) return null
  const lower = String(src).toLowerCase()
  if (lower.includes('via.placeholder.com')) return null
  return src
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

const displayUsername = (row) => {
  if (row?.username) return row.username
  if (!row?.userId) return '系统'
  return `用户#${row.userId}`
}

const actionLabel = (code) => {
  const map = {
    'user:warn': '警告用户',
    'user:mute': '禁言用户',
    'user:unban': '解封用户',
    'user:ban': '封禁用户',
    'admin:unban_user': '解封用户',
    'admin:ban_user': '封禁用户',
    'post:audit': '内容审核',
    'admin:delete_violation_post': '删除违规作品',
    'appeal:handle': '申诉处理'
  }
  return map[code] || code
}

const actionTagType = (code) => {
  const map = {
    'user:warn': 'warning',
    'user:mute': 'danger',
    'user:unban': 'success',
    'user:ban': 'danger',
    'admin:unban_user': 'success',
    'admin:ban_user': 'danger',
    'post:audit': 'info',
    'admin:delete_violation_post': 'danger',
    'appeal:handle': 'primary'
  }
  return map[code] || ''
}

const summarizeLog = (row) => {
  const d = row.detail || {}
  if (row.action === 'user:warn') {
    const name = row.targetUserNickname || row.targetUserName || d.userId || '-'
    return `用户 ${name} 警告 原因：${d.reason || '无'}`
  }
  if (row.action === 'user:mute') {
    const end = d.endAt ? formatTime(d.endAt) : '永久'
    const name = row.targetUserNickname || row.targetUserName || d.userId || '-'
    return `用户 ${name} 禁言 至 ${end} 原因：${d.reason || '无'}`
  }
  if (row.action === 'user:unban') {
    const name = row.targetUserNickname || row.targetUserName || d.userId || '-'
    return `用户 ${name} 解封`
  }
  if (row.action === 'user:ban' || row.action === 'admin:ban_user') {
    const name = row.targetUserNickname || row.targetUserName || d.userId || '-'
    return `用户 ${name} 封禁 原因：${d.reason || '无'}`
  }
  if (row.action === 'admin:unban_user') {
    const name = row.targetUserNickname || row.targetUserName || d.userId || '-'
    return `用户 ${name} 解封`
  }
  if (row.action === 'post:audit') {
    const statusMap = { 0: '待审', 1: '通过', 2: '驳回' }
    const s = statusMap[d.auditStatus] || d.auditStatus
    const reason = d.auditReason ? ` 原因：${d.auditReason}` : ''
    const title = row.targetPostTitle || d.postId || '-'
    return `作品 ${title} 审核：${s}${reason}`
  }
  if (row.action === 'admin:delete_violation_post') {
    const title = row.targetPostTitle || d.postId || '-'
    return `作品 ${title} 删除 原因：${d.reason || '违规'}`
  }
  if (row.action === 'appeal:handle') {
    const statusMap = { 0: '待处理', 1: '通过', 2: '驳回' }
    const s = statusMap[d.status] || d.status
    const reason = d.handleReason ? ` 原因：${d.handleReason}` : ''
    const aid = row.targetAppealId || d.appealId || '-'
    return `申诉 ${aid} 处理：${s}${reason}`
  }
  // 通用回退摘要
  const parts = []
  if (d.postId) parts.push(`作品 ${d.postId}`)
  if (d.userId) parts.push(`用户 ${d.userId}`)
  if (d.appealId) parts.push(`申诉 ${d.appealId}`)
  const extras = Object.entries(d)
    .filter(([k]) => !['postId','userId','appealId'].includes(k))
    .map(([k,v]) => `${k}：${v}`)
  const text = [...parts, ...extras].join(' ')
  return text || '无摘要'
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
  } else if (newTab === 'audit' && publishedPosts.value.length === 0) {
    loadPublishedPosts()
  } else if (newTab === 'sensitive-words' && sensitiveWords.value.length === 0) {
    loadSensitiveWords()
  }
})

// 监听内容审核子标签页切换 - 已移除
// watch(auditSubTab, (newTab) => {
//   if (newTab === 'published' && publishedPosts.value.length === 0) {
//     loadPublishedPosts()
//   }
// })

onMounted(() => {
  loadStatistics()
  // loadPendingPosts() // 暂时移除待审核加载，因为该功能已隐藏
  if (activeTab.value === 'appeals') {
    loadAppeals()
  }
})
</script>

<style scoped>
.admin-dashboard {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.container {
  max-width: 1400px;
  margin: 20px auto;
  padding: 0 20px;
}

.dashboard-header {
  margin-bottom: 24px;
}

.dashboard-header h1 {
  font-size: 28px;
  color: #303133;
  margin: 0 0 8px 0;
}

.dashboard-header .subtitle {
  color: #909399;
  font-size: 14px;
  margin: 0;
}

.dashboard-tabs {
  background: transparent;
}

/* Tab pane content styling is handled by individual sections */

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

/* Common Section Styles */
.audit-section,
.report-section,
.user-section,
.appeal-section,
.sensitive-section,
.log-section {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.report-content {
  display: flex;
  align-items: center;
  gap: 8px;
}

.content-link {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  color: var(--text-regular);
}

.section-header .left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.section-header .right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

/* Table Cell Styles */
.post-title {
  color: #303133;
  cursor: pointer;
  font-weight: 500;
  transition: color 0.2s;
}

.post-title:hover {
  color: #409eff;
}

.post-stats {
  display: flex;
  gap: 16px;
  color: #909399;
  font-size: 13px;
}

.post-stats span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.user-cell {
  display: flex;
  align-items: center;
}

.user-info {
  margin-left: 10px;
  display: flex;
  flex-direction: column;
}

.nickname {
  font-size: 14px;
  color: #303133;
  line-height: 1.2;
}

.username {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}

.time-cell {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #606266;
  font-size: 13px;
}

.action-buttons {
  display: flex;
  justify-content: center;
  gap: 8px;
}

.appeal-content {
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  color: #606266;
}

.stat-num {
  font-family: sans-serif;
  font-weight: 500;
  color: #303133;
}

.ip-text {
  font-family: monospace;
  color: #606266;
  background: #f5f7fa;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 12px;
}

.pagination-container {
  margin-top: 24px;
  display: flex;
  justify-content: flex-end;
}

/* Statistics Tab Styles */
.stats-overview {
  padding-bottom: 24px;
}

.dashboard-header-mini {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 24px;
  border-radius: 12px;
  color: #fff;
  transition: transform 0.2s, box-shadow 0.2s;
  cursor: default;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.stat-card.primary-gradient {
  background: linear-gradient(135deg, #409eff 0%, #3a8ee6 100%);
}

.stat-card.success-gradient {
  background: linear-gradient(135deg, #67c23a 0%, #529b2e 100%);
}

.stat-card.warning-gradient {
  background: linear-gradient(135deg, #e6a23c 0%, #cf9236 100%);
}

.stat-card.danger-gradient {
  background: linear-gradient(135deg, #f56c6c 0%, #c45656 100%);
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  font-size: 24px;
}

.stat-info {
  flex: 1;
}

.stat-info .label {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 4px;
}

.stat-info .value {
  font-size: 28px;
  font-weight: bold;
  line-height: 1.2;
}

.stat-info .sub-text {
  font-size: 12px;
  margin-top: 4px;
  opacity: 0.8;
  display: flex;
  align-items: center;
  gap: 4px;
}

.chart-panel {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
  height: 100%;
}

.audit-stats-container {
  display: flex;
  justify-content: space-around;
  padding: 20px 0;
}

.audit-stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  font-size: 14px;
  color: #606266;
}

/* 统一用户单元格样式 */
.user-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.username {
  font-weight: 500;
  color: var(--text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.truncate-text {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  cursor: pointer;
}

.appeal-content-wrapper {
  display: flex;
  align-items: center;
  gap: 8px;
}

.appeal-content-text {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  flex: 1;
  color: var(--text-regular);
}

.appeal-detail-content {
  padding: 10px;
}

.detail-item {
  display: flex;
  margin-bottom: 16px;
  line-height: 1.5;
}

.detail-item.full-width {
  flex-direction: column;
}

.detail-item .label {
  font-weight: bold;
  width: 80px;
  flex-shrink: 0;
  color: #606266;
}

.detail-item .value {
  color: #303133;
}

.detail-item .content-box {
  background-color: #f5f7fa;
  padding: 12px;
  border-radius: 4px;
  margin-top: 8px;
  white-space: pre-wrap;
  word-break: break-all;
  max-height: 300px;
  overflow-y: auto;
}

.report-detail-container {
  padding: 0;
}

.detail-section {
  margin-bottom: 24px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
  padding-left: 10px;
  border-left: 4px solid var(--primary-color);
  line-height: 1.4;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  background-color: #f8f9fa;
  padding: 16px;
  border-radius: 4px;
}

.info-item {
  display: flex;
  align-items: center;
}

.info-item .label {
  color: #909399;
  width: 70px;
  flex-shrink: 0;
}

.info-item .value {
  color: #606266;
  font-weight: 500;
}

.content-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #ebeef5;
}

.content-preview-box {
  background-color: #fff;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  padding: 16px;
  max-height: 400px;
  overflow-y: auto;
}

.content-segment {
  margin-bottom: 12px;
}

.text-content {
  line-height: 1.6;
  color: #303133;
  white-space: pre-wrap;
}

.image-wrapper {
  margin-top: 8px;
  border-radius: 4px;
  overflow: hidden;
  background-color: #f5f7fa;
  display: inline-block;
  max-width: 100%;
}

.content-image {
  max-width: 100%;
  max-height: 300px;
  display: block;
}

.image-error {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  height: 100px;
  color: #909399;
  font-size: 12px;
  gap: 8px;
}

.extra-images {
  margin-top: 20px;
  border-top: 1px dashed #dcdfe6;
  padding-top: 16px;
}

.extra-images-title {
  font-weight: 500;
  color: #606266;
  margin-bottom: 12px;
}

.image-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(100px, 1fr));
  gap: 12px;
}

.extra-image {
  width: 100%;
  aspect-ratio: 1;
  border-radius: 4px;
  border: 1px solid #ebeef5;
  transition: transform 0.2s;
}

.extra-image:hover {
  transform: scale(1.02);
}

.empty-content {
  color: #909399;
  text-align: center;
  padding: 30px 0;
}

.stat-circle {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  font-weight: bold;
  border: 4px solid #ebeef5;
}

.stat-circle.pending {
  border-color: #e6a23c;
  color: #e6a23c;
}

.stat-circle.rejected {
  border-color: #f56c6c;
  color: #f56c6c;
}

.stat-circle.published {
  border-color: #67c23a;
  color: #67c23a;
}

.mt-24 {
  margin-top: 24px;
}
</style>
