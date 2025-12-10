<template>
  <div class="posts-manage-page min-h-screen bg-gray-100 dark:bg-gray-900 transition-colors duration-300">
    <!-- 页面头部 - 简洁扁平风 -->
    <div class="header-section">
      <!-- 头部内容 -->
      <div class="header-content">
        <div class="flex items-center justify-between mb-6">
          <div class="flex items-center space-x-3">
            <div class="header-icon">
              <FormOutlined class="text-xl" />
            </div>
            <span class="text-white text-lg font-medium">帖子管理</span>
          </div>
        </div>
        
        <!-- 统计卡片 - 堆叠在头部 -->
        <div class="stats-card">
          <!-- 主要数据区 -->
          <div class="stats-header">
            <div class="stats-main-info">
              <div class="stats-icon-box">
                <FormOutlined />
              </div>
              <div>
                <div class="stats-main-label">发布帖子</div>
                <div class="stats-main-value">
                  <span class="value-number">{{ stats.totalPosts }}</span>
                  <span class="value-unit">篇</span>
                </div>
              </div>
            </div>
            <button class="publish-btn" @click="showCreateModal = true">
              <PlusOutlined class="mr-1" />
              发布新帖
            </button>
          </div>
          
          <!-- 数据统计网格 -->
          <div class="stats-grid">
            <div class="stats-grid-item">
              <div class="grid-icon blue">
                <EyeOutlined />
              </div>
              <div class="grid-info">
                <span class="grid-value">{{ stats.totalViews }}</span>
                <span class="grid-label">浏览量</span>
              </div>
            </div>
            <div class="stats-grid-item">
              <div class="grid-icon orange">
                <LikeOutlined />
              </div>
              <div class="grid-info">
                <span class="grid-value">{{ stats.totalLikes }}</span>
                <span class="grid-label">点赞数</span>
              </div>
            </div>
            <div class="stats-grid-item">
              <div class="grid-icon green">
                <MessageOutlined />
              </div>
              <div class="grid-info">
                <span class="grid-value">{{ stats.totalComments }}</span>
                <span class="grid-label">评论数</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 主内容区 -->
    <div class="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 py-8 -mt-4">
      <!-- 筛选和搜索 - 现代化设计 -->
      <div class="filter-card mb-6">
        <div class="flex flex-wrap items-center justify-between gap-4">
          <!-- 左侧：标签筛选 -->
          <div class="flex items-center gap-2">
            <button
              v-for="tab in filterTabs"
              :key="tab.value"
              :class="['filter-tab', { active: filterStatus === tab.value }]"
              @click="filterStatus = tab.value; handleFilter()"
            >
              <component :is="tab.icon" class="mr-1.5" />
              {{ tab.label }}
              <span class="tab-count">{{ statusCounts[tab.countKey as keyof typeof statusCounts] }}</span>
            </button>
          </div>
          
          <!-- 右侧：搜索和排序 -->
          <div class="flex items-center gap-3">
            <div class="search-wrapper">
              <SearchOutlined class="search-icon" />
              <input
                v-model="searchKeyword"
                type="text"
                placeholder="搜索帖子..."
                class="search-input-modern"
                @keyup.enter="handleSearch"
              >
            </div>
            <a-dropdown>
              <button class="sort-btn">
                <SortAscendingOutlined class="mr-1.5" />
                {{ sortOptions.find(s => s.value === sortBy)?.label }}
                <DownOutlined class="ml-1.5 text-xs" />
              </button>
              <template #overlay>
                <a-menu @click="({ key }: any) => { sortBy = key; handleSort() }">
                  <a-menu-item v-for="opt in sortOptions" :key="opt.value">
                    <component :is="opt.icon" class="mr-2" />
                    {{ opt.label }}
                  </a-menu-item>
                </a-menu>
              </template>
            </a-dropdown>
          </div>
        </div>
      </div>

      <!-- 帖子列表 -->
      <div class="posts-list">
        <!-- 加载状态 -->
        <div v-if="loading" class="loading-container">
          <a-spin size="large" />
          <p class="text-gray-500 dark:text-gray-400 mt-4">加载中...</p>
        </div>

        <!-- 空状态 -->
        <div v-else-if="posts.length === 0" class="empty-container">
          <InboxOutlined class="text-6xl text-gray-300 dark:text-gray-600 mb-4" />
          <p class="text-gray-500 dark:text-gray-400 mb-4">暂无帖子</p>
          <a-button type="primary" @click="showCreateModal = true">
            <template #icon>
              <PlusOutlined />
            </template>
            发布第一篇帖子
          </a-button>
        </div>

        <!-- 帖子卡片列表 -->
        <div v-else class="space-y-4">
          <div
            v-for="post in posts"
            :key="post.id"
            class="post-card"
          >
            <div class="post-card-content">
              <!-- 左侧内容 -->
              <div class="flex-1 min-w-0">
                <div class="flex items-center gap-2 mb-2">
                  <a-tag :color="getStatusColor(post.status)" class="status-tag">
                    {{ getStatusText(post.status) }}
                  </a-tag>
                  <span class="text-xs text-gray-400">
                    {{ formatDate(post.createTime) }}
                  </span>
                </div>
                <h3 class="post-title" @click="viewPost(post)">
                  {{ post.title }}
                </h3>
                <p class="post-content">
                  {{ post.content }}
                </p>
                <div class="post-meta">
                  <span class="meta-item">
                    <EyeOutlined />
                    {{ post.viewCount }} 浏览
                  </span>
                  <span class="meta-item">
                    <LikeOutlined />
                    {{ post.likeCount }} 点赞
                  </span>
                  <span class="meta-item">
                    <MessageOutlined />
                    {{ post.commentCount }} 评论
                  </span>
                </div>
              </div>

              <!-- 右侧操作 -->
              <div class="post-actions">
                <a-tooltip title="编辑">
                  <a-button type="text" class="action-btn" @click="editPost(post)">
                    <EditOutlined />
                  </a-button>
                </a-tooltip>
                <a-tooltip :title="post.status === 'hidden' ? '显示' : '隐藏'">
                  <a-button type="text" class="action-btn" @click="toggleVisibility(post)">
                    <EyeInvisibleOutlined v-if="post.status !== 'hidden'" />
                    <EyeOutlined v-else />
                  </a-button>
                </a-tooltip>
                <a-tooltip title="删除">
                  <a-button type="text" class="action-btn danger" @click="deletePost(post)">
                    <DeleteOutlined />
                  </a-button>
                </a-tooltip>
              </div>
            </div>

            <!-- 关联题目 -->
            <div v-if="post.questionTitle" class="post-question">
              <LinkOutlined class="text-blue-500 mr-2" />
              <span class="text-gray-500 dark:text-gray-400">关联题目：</span>
              <a class="question-link" @click="viewQuestion(post.questionId)">
                {{ post.questionTitle }}
              </a>
            </div>
          </div>
        </div>

        <!-- 分页 -->
        <div v-if="posts.length > 0" class="pagination-container">
          <a-pagination
            v-model:current="pagination.current"
            v-model:page-size="pagination.pageSize"
            :total="pagination.total"
            show-size-changer
            show-quick-jumper
            :show-total="(total: number) => `共 ${total} 条帖子`"
            @change="handlePageChange"
          />
        </div>
      </div>
    </div>

    <!-- 创建/编辑帖子弹窗 -->
    <a-modal
      v-model:open="showCreateModal"
      :title="editingPost ? '编辑帖子' : '发布新帖子'"
      :width="720"
      centered
      :footer="null"
      class="post-modal"
    >
      <a-form
        :model="postForm"
        layout="vertical"
        class="post-form"
      >
        <a-form-item label="帖子标题" required>
          <a-input
            v-model:value="postForm.title"
            placeholder="请输入帖子标题"
            size="large"
            :maxlength="100"
            show-count
          />
        </a-form-item>

        <a-form-item label="帖子内容" required>
          <a-textarea
            v-model:value="postForm.content"
            placeholder="请输入帖子内容，支持 Markdown 格式..."
            :rows="8"
            :maxlength="5000"
            show-count
          />
        </a-form-item>

        <a-form-item label="关联题目">
          <a-select
            v-model:value="postForm.questionId"
            placeholder="选择关联的题目（可选）"
            size="large"
            allow-clear
            show-search
            :filter-option="filterQuestion"
          >
            <a-select-option
              v-for="q in questionOptions"
              :key="q.id"
              :value="q.id"
            >
              {{ q.title }}
            </a-select-option>
          </a-select>
        </a-form-item>

        <a-form-item label="帖子标签">
          <a-select
            v-model:value="postForm.tags"
            mode="tags"
            placeholder="添加标签，按回车确认"
            size="large"
          />
        </a-form-item>

        <div class="form-actions">
          <a-button size="large" @click="showCreateModal = false">
            取消
          </a-button>
          <a-button
            size="large"
            @click="saveDraft"
          >
            保存草稿
          </a-button>
          <a-button
            type="primary"
            size="large"
            :loading="submitting"
            @click="submitPost"
          >
            {{ editingPost ? '保存修改' : '发布帖子' }}
          </a-button>
        </div>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, h } from 'vue'
import { message, Modal } from 'ant-design-vue'
import {
  PlusOutlined,
  FormOutlined,
  EyeOutlined,
  LikeOutlined,
  MessageOutlined,
  EditOutlined,
  DeleteOutlined,
  EyeInvisibleOutlined,
  InboxOutlined,
  LinkOutlined,
  SearchOutlined,
  SortAscendingOutlined,
  DownOutlined,
  ArrowUpOutlined,
  AppstoreOutlined,
  CheckCircleOutlined,
  FileTextOutlined,
  ClockCircleOutlined,
  FireOutlined,
  RiseOutlined,
} from '@ant-design/icons-vue'

// 趋势图标组件
const TrendingUpIcon = (props: any) => h('svg', {
  xmlns: 'http://www.w3.org/2000/svg',
  fill: 'none',
  viewBox: '0 0 24 24',
  'stroke-width': '2',
  stroke: 'currentColor',
  class: props.class,
}, [
  h('path', {
    'stroke-linecap': 'round',
    'stroke-linejoin': 'round',
    d: 'M2.25 18L9 11.25l4.306 4.307a11.95 11.95 0 015.814-5.519l2.74-1.22m0 0l-5.94-2.28m5.94 2.28l-2.28 5.941',
  }),
])

// 页面元数据
definePageMeta({
  middleware: 'auth',
})

// 筛选标签配置（count 会动态计算）
const filterTabs = [
  { value: '', label: '全部', icon: AppstoreOutlined, countKey: 'all' },
  { value: 'published', label: '已发布', icon: CheckCircleOutlined, countKey: 'published' },
  { value: 'draft', label: '草稿', icon: FileTextOutlined, countKey: 'draft' },
  { value: 'hidden', label: '已隐藏', icon: EyeInvisibleOutlined, countKey: 'hidden' },
]

// 排序选项
const sortOptions = [
  { value: 'newest', label: '最新发布', icon: ClockCircleOutlined },
  { value: 'views', label: '浏览最多', icon: EyeOutlined },
  { value: 'likes', label: '点赞最多', icon: FireOutlined },
  { value: 'comments', label: '评论最多', icon: MessageOutlined },
]

// 格式化数字
const formatNumber = (num: number) => {
  if (num >= 1000) {
    return (num / 1000).toFixed(1) + 'k'
  }
  return num.toString()
}

// 状态
const loading = ref(false)
const submitting = ref(false)
const showCreateModal = ref(false)
const editingPost = ref<any>(null)
const searchKeyword = ref('')
const filterStatus = ref('')
const sortBy = ref('newest')

// 统计数据
const stats = reactive({
  totalPosts: 4,
  totalViews: 3680,
  totalLikes: 256,
  totalComments: 89,
})

// 分页
const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
})

// 帖子表单
const postForm = reactive({
  title: '',
  content: '',
  questionId: null as number | null,
  tags: [] as string[],
})

// 题目选项（模拟数据）
const questionOptions = ref([
  { id: 1, title: '什么是Java虚拟机（JVM）？' },
  { id: 2, title: 'Java中有哪些集合类？' },
  { id: 3, title: '什么是Spring IOC？' },
  { id: 4, title: 'MySQL索引的原理是什么？' },
])

// 模拟数据
const allPosts = ref([
  {
    id: 1,
    title: 'Java 集合框架详解 - 从入门到精通',
    content: 'Java 集合框架是 Java 编程中最重要的基础知识之一。本文将详细介绍 List、Set、Map 等常用集合类的特点和使用场景，帮助大家更好地理解和运用集合框架...',
    status: 'published',
    viewCount: 1280,
    likeCount: 86,
    commentCount: 23,
    createTime: '2025-01-20 14:30',
    questionId: 2,
    questionTitle: 'Java中有哪些集合类？',
  },
  {
    id: 2,
    title: 'Spring Boot 自动配置原理深度解析',
    content: 'Spring Boot 的自动配置是其核心特性之一，本文将从源码层面分析 @EnableAutoConfiguration 注解的工作原理，以及如何自定义自动配置...',
    status: 'published',
    viewCount: 960,
    likeCount: 72,
    commentCount: 18,
    createTime: '2025-01-18 10:15',
    questionId: 3,
    questionTitle: '什么是Spring IOC？',
  },
  {
    id: 3,
    title: 'MySQL 索引优化实战经验分享',
    content: '在实际项目中，合理使用索引可以大幅提升查询性能。本文分享一些常见的索引优化技巧和踩坑经验...',
    status: 'draft',
    viewCount: 0,
    likeCount: 0,
    commentCount: 0,
    createTime: '2025-01-22 09:00',
    questionId: 4,
    questionTitle: 'MySQL索引的原理是什么？',
  },
  {
    id: 4,
    title: 'JVM 垃圾回收机制总结',
    content: '深入理解 JVM 垃圾回收机制对于 Java 开发者来说非常重要。本文将介绍常见的垃圾回收算法和垃圾收集器...',
    status: 'hidden',
    viewCount: 520,
    likeCount: 35,
    commentCount: 12,
    createTime: '2025-01-15 16:45',
    questionId: 1,
    questionTitle: '什么是Java虚拟机（JVM）？',
  },
])

const posts = computed(() => {
  let result = [...allPosts.value]
  
  // 1. 搜索过滤：匹配标题或内容
  if (searchKeyword.value.trim()) {
    const keyword = searchKeyword.value.toLowerCase().trim()
    result = result.filter(post => 
      post.title.toLowerCase().includes(keyword) || 
      post.content.toLowerCase().includes(keyword)
    )
  }
  
  // 2. 状态筛选
  if (filterStatus.value) {
    result = result.filter(post => post.status === filterStatus.value)
  }
  
  // 3. 排序
  switch (sortBy.value) {
    case 'newest':
      // 按创建时间倒序（最新的在前）
      result.sort((a, b) => new Date(b.createTime).getTime() - new Date(a.createTime).getTime())
      break
    case 'views':
      // 按浏览量倒序
      result.sort((a, b) => b.viewCount - a.viewCount)
      break
    case 'likes':
      // 按点赞数倒序
      result.sort((a, b) => b.likeCount - a.likeCount)
      break
    case 'comments':
      // 按评论数倒序
      result.sort((a, b) => b.commentCount - a.commentCount)
      break
  }
  
  return result
})

// 计算各状态的帖子数量（用于标签上显示数字）
const statusCounts = computed(() => {
  return {
    all: allPosts.value.length,
    published: allPosts.value.filter(p => p.status === 'published').length,
    draft: allPosts.value.filter(p => p.status === 'draft').length,
    hidden: allPosts.value.filter(p => p.status === 'hidden').length,
  }
})

// 获取状态颜色
const getStatusColor = (status: string) => {
  const colors: Record<string, string> = {
    published: 'green',
    draft: 'orange',
    hidden: 'default',
  }
  return colors[status] || 'default'
}

// 获取状态文本
const getStatusText = (status: string) => {
  const texts: Record<string, string> = {
    published: '已发布',
    draft: '草稿',
    hidden: '已隐藏',
  }
  return texts[status] || '未知'
}

// 格式化日期
const formatDate = (dateStr: string) => {
  return dateStr
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
}

// 筛选
const handleFilter = () => {
  pagination.current = 1
}

// 排序
const handleSort = () => {
  // 排序由 computed 自动处理
}

// 分页
const handlePageChange = (page: number, pageSize: number) => {
  pagination.current = page
  pagination.pageSize = pageSize
}

// 查看帖子
const viewPost = (post: any) => {
  navigateTo(`/posts/${post.id}`)
}

// 查看题目
const viewQuestion = (questionId: number) => {
  navigateTo(`/questions/${questionId}`)
}

// 编辑帖子
const editPost = (post: any) => {
  editingPost.value = post
  postForm.title = post.title
  postForm.content = post.content
  postForm.questionId = post.questionId
  postForm.tags = []
  showCreateModal.value = true
}

// 切换可见性
const toggleVisibility = (post: any) => {
  const newStatus = post.status === 'hidden' ? 'published' : 'hidden'
  const actionText = newStatus === 'hidden' ? '隐藏' : '显示'
  
  Modal.confirm({
    title: `确认${actionText}`,
    content: `确定要${actionText}这篇帖子吗？`,
    okText: '确认',
    cancelText: '取消',
    onOk: () => {
      post.status = newStatus
      message.success(`帖子已${actionText}`)
    },
  })
}

// 删除帖子
const deletePost = (post: any) => {
  Modal.confirm({
    title: '确认删除',
    content: '确定要删除这篇帖子吗？此操作不可恢复。',
    okText: '确认删除',
    okType: 'danger',
    cancelText: '取消',
    onOk: () => {
      // 注意：要从 allPosts 中删除，因为 posts 是计算属性
      const index = allPosts.value.findIndex(p => p.id === post.id)
      if (index > -1) {
        allPosts.value.splice(index, 1)
        message.success('帖子已删除')
      }
    },
  })
}

// 筛选题目
const filterQuestion = (input: string, option: any) => {
  return option.children[0].children.toLowerCase().includes(input.toLowerCase())
}

// 保存草稿
const saveDraft = () => {
  if (!postForm.title.trim()) {
    message.warning('请输入帖子标题')
    return
  }
  
  message.success('草稿已保存')
  showCreateModal.value = false
  resetForm()
}

// 发布帖子
const submitPost = async () => {
  if (!postForm.title.trim()) {
    message.warning('请输入帖子标题')
    return
  }
  if (!postForm.content.trim()) {
    message.warning('请输入帖子内容')
    return
  }

  submitting.value = true
  
  // 模拟 API 调用
  setTimeout(() => {
    submitting.value = false
    message.success(editingPost.value ? '帖子已更新' : '帖子发布成功')
    showCreateModal.value = false
    resetForm()
    
    // 如果是新帖子，添加到列表
    if (!editingPost.value) {
      allPosts.value.unshift({
        id: Date.now(),
        title: postForm.title,
        content: postForm.content,
        status: 'published',
        viewCount: 0,
        likeCount: 0,
        commentCount: 0,
        createTime: new Date().toLocaleString(),
        questionId: postForm.questionId || 0,
        questionTitle: questionOptions.value.find(q => q.id === postForm.questionId)?.title || '',
      })
    }
  }, 1000)
}

// 重置表单
const resetForm = () => {
  postForm.title = ''
  postForm.content = ''
  postForm.questionId = null
  postForm.tags = []
  editingPost.value = null
}

// 页面加载
onMounted(() => {
  pagination.total = allPosts.value.length
})
</script>

<style scoped>
/* 头部区域 */
.header-section {
  background: linear-gradient(to right, #4f8ef7 0%, #8b5cf6 50%, #a855f7 100%);
  padding-bottom: 60px;
  border-radius: 0 0 50% 50% / 0 0 40px 40px;
}

.dark .header-section {
  background: linear-gradient(to right, #3b82f6 0%, #7c3aed 50%, #9333ea 100%);
}

.header-content {
  @apply max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 pt-6;
}

/* 头部图标 */
.header-icon {
  @apply w-10 h-10 rounded-xl bg-white/20 flex items-center justify-center text-white;
}

/* 头部操作按钮 */
.header-action-btn {
  @apply w-9 h-9 rounded-lg bg-white/20 flex items-center justify-center text-white;
  @apply hover:bg-white/30 transition-colors cursor-pointer border-0;
}

/* 统计卡片 */
.stats-card {
  @apply bg-white dark:bg-gray-800 rounded-3xl p-6;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.08);
}

/* 卡片头部 */
.stats-header {
  @apply flex items-center justify-between mb-6;
}

.stats-main-info {
  @apply flex items-center gap-4;
}

.stats-icon-box {
  @apply w-14 h-14 rounded-2xl bg-gradient-to-br from-blue-500 to-blue-600 flex items-center justify-center text-white text-2xl;
  box-shadow: 0 8px 20px rgba(59, 130, 246, 0.3);
}

.stats-main-label {
  @apply text-sm text-gray-500 dark:text-gray-400 mb-1;
}

.stats-main-value {
  @apply flex items-baseline;
}

.value-number {
  @apply text-3xl font-bold text-gray-900 dark:text-gray-100;
}

.value-unit {
  @apply text-base text-gray-400 ml-1;
}

.publish-btn {
  @apply flex items-center px-5 py-2.5 bg-gradient-to-r from-blue-500 to-blue-600 text-white text-sm font-medium rounded-xl;
  @apply hover:from-blue-600 hover:to-blue-700 transition-all cursor-pointer border-0;
  box-shadow: 0 4px 15px rgba(59, 130, 246, 0.3);
}

.publish-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 6px 20px rgba(59, 130, 246, 0.4);
}

/* 数据网格 */
.stats-grid {
  @apply grid grid-cols-3 gap-4 pt-5 border-t border-gray-100 dark:border-gray-700;
}

.stats-grid-item {
  @apply flex items-center gap-3 p-3 rounded-xl bg-gray-50 dark:bg-gray-700/50;
  @apply transition-all hover:bg-gray-100 dark:hover:bg-gray-700;
}

.grid-icon {
  @apply w-10 h-10 rounded-xl flex items-center justify-center text-lg;
}

.grid-icon.blue {
  @apply bg-blue-100 text-blue-600 dark:bg-blue-900/50 dark:text-blue-400;
}

.grid-icon.orange {
  @apply bg-orange-100 text-orange-600 dark:bg-orange-900/50 dark:text-orange-400;
}

.grid-icon.green {
  @apply bg-emerald-100 text-emerald-600 dark:bg-emerald-900/50 dark:text-emerald-400;
}

.grid-info {
  @apply flex flex-col;
}

.grid-value {
  @apply text-xl font-bold text-gray-900 dark:text-gray-100;
}

.grid-label {
  @apply text-xs text-gray-500 dark:text-gray-400;
}

/* 筛选卡片 */
.filter-card {
  @apply bg-white dark:bg-gray-800 rounded-2xl p-5 shadow-sm;
  @apply border border-gray-100 dark:border-gray-700;
  @apply transition-colors duration-300;
}

/* 筛选标签 */
.filter-tab {
  @apply flex items-center px-4 py-2 rounded-xl text-sm font-medium;
  @apply text-gray-600 dark:text-gray-400 bg-transparent;
  @apply hover:bg-gray-100 dark:hover:bg-gray-700;
  @apply transition-all duration-200 border-0 cursor-pointer;
}

.filter-tab.active {
  @apply bg-blue-50 dark:bg-blue-900/30 text-blue-600 dark:text-blue-400;
}

.tab-count {
  @apply ml-1.5 px-1.5 py-0.5 text-xs rounded-full;
  @apply bg-gray-200 dark:bg-gray-600 text-gray-600 dark:text-gray-300;
}

.filter-tab.active .tab-count {
  @apply bg-blue-100 dark:bg-blue-800 text-blue-600 dark:text-blue-300;
}

/* 搜索框 */
.search-wrapper {
  @apply relative;
}

.search-icon {
  @apply absolute left-3 top-1/2 -translate-y-1/2 text-gray-400;
}

.search-input-modern {
  @apply pl-10 pr-4 py-2 w-56 rounded-xl text-sm;
  @apply bg-gray-50 dark:bg-gray-700 border border-gray-200 dark:border-gray-600;
  @apply text-gray-900 dark:text-gray-100;
  @apply focus:outline-none focus:ring-2 focus:ring-blue-500/50 focus:border-blue-500;
  @apply transition-all duration-200;
}

.search-input-modern::placeholder {
  @apply text-gray-400;
}

/* 排序按钮 */
.sort-btn {
  @apply flex items-center px-4 py-2 rounded-xl text-sm font-medium;
  @apply bg-gray-50 dark:bg-gray-700 text-gray-700 dark:text-gray-300;
  @apply border border-gray-200 dark:border-gray-600;
  @apply hover:bg-gray-100 dark:hover:bg-gray-600;
  @apply transition-all duration-200 cursor-pointer;
}

/* 加载和空状态 */
.loading-container,
.empty-container {
  @apply flex flex-col items-center justify-center py-20;
  @apply bg-white dark:bg-gray-800 rounded-xl;
}

/* 帖子卡片 */
.post-card {
  @apply bg-white dark:bg-gray-800 rounded-xl p-6 shadow-sm;
  @apply transition-all duration-300 hover:shadow-md;
  @apply border border-transparent hover:border-blue-200 dark:hover:border-blue-800;
}

.post-card-content {
  @apply flex items-start gap-4;
}

.status-tag {
  @apply text-xs;
}

.post-title {
  @apply text-lg font-semibold text-gray-900 dark:text-gray-100 mb-2;
  @apply cursor-pointer hover:text-blue-600 dark:hover:text-blue-400;
  @apply transition-colors duration-200;
}

.post-content {
  @apply text-gray-600 dark:text-gray-400 text-sm line-clamp-2 mb-3;
}

.post-meta {
  @apply flex items-center gap-4 text-sm text-gray-500 dark:text-gray-400;
}

.meta-item {
  @apply flex items-center gap-1;
}

.post-actions {
  @apply flex items-center gap-1 flex-shrink-0;
}

.action-btn {
  @apply text-gray-400 hover:text-blue-600 dark:hover:text-blue-400;
  @apply transition-colors duration-200;
}

.action-btn.danger {
  @apply hover:text-red-500 dark:hover:text-red-400;
}

.post-question {
  @apply mt-4 pt-4 border-t border-gray-100 dark:border-gray-700;
  @apply flex items-center text-sm;
}

.question-link {
  @apply text-blue-600 dark:text-blue-400 hover:underline cursor-pointer;
}

/* 分页 */
.pagination-container {
  @apply flex justify-center mt-8;
}

/* 表单 */
.post-form {
  @apply mt-4;
}

.form-actions {
  @apply flex justify-end gap-3 mt-6 pt-4 border-t border-gray-200 dark:border-gray-700;
}

/* 深色模式适配 */
:deep(.ant-input),
:deep(.ant-input-affix-wrapper),
:deep(.ant-select-selector) {
  @apply dark:bg-gray-700 dark:border-gray-600 dark:text-gray-100;
}

:deep(.ant-input::placeholder),
:deep(.ant-select-selection-placeholder) {
  @apply dark:text-gray-400;
}

:deep(.ant-modal-content) {
  @apply dark:bg-gray-800;
}

:deep(.ant-modal-header) {
  @apply dark:bg-gray-800 dark:border-gray-700;
}

:deep(.ant-modal-title) {
  @apply dark:text-gray-100;
}

:deep(.ant-modal-close) {
  @apply dark:text-gray-400 dark:hover:text-gray-200;
}

:deep(.ant-form-item-label > label) {
  @apply dark:text-gray-300;
}

:deep(.ant-pagination-item) {
  @apply dark:bg-gray-800 dark:border-gray-600;
}

:deep(.ant-pagination-item a) {
  @apply dark:text-gray-300;
}

:deep(.ant-pagination-item-active) {
  @apply dark:border-blue-500;
}

:deep(.ant-pagination-prev .ant-pagination-item-link),
:deep(.ant-pagination-next .ant-pagination-item-link) {
  @apply dark:bg-gray-800 dark:border-gray-600 dark:text-gray-300;
}

/* 文本截断 */
.line-clamp-2 {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
</style>
