<template>
  <div class="question-bank-detail min-h-screen-screen bg-gray-50 dark:bg-gray-900 transition-colors duration-300">
    <!-- 顶部导航栏 - 毛玻璃效果 -->
    <header class="sticky top-0 z-50 bg-white/70 dark:bg-gray-800/70 backdrop-blur-xl border-b border-gray-200/50 dark:border-gray-700/50 transition-all duration-300">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="flex justify-between items-center h-16">
          <!-- 左侧：返回按钮 -->
          <a-button
            type="text"
            size="large"
            class="nav-back-btn"
            @click="handleBack"
          >
            <template #icon>
              <ArrowLeftOutlined />
            </template>
            <span class="ml-1">返回</span>
          </a-button>

          <!-- 右侧：操作按钮 -->
          <div class="flex items-center space-x-3">
            <a-button
              size="large"
              class="action-btn"
              @click="handleExport"
            >
              <template #icon>
                <ExportOutlined />
              </template>
              <span class="hidden sm:inline ml-1">导出</span>
            </a-button>
            <a-button
              type="primary"
              size="large"
              class="action-btn-primary"
              @click="handleStartPractice"
            >
              <template #icon>
                <PlayCircleOutlined />
              </template>
              <span class="ml-1">开始练习</span>
            </a-button>
          </div>
        </div>
      </div>
    </header>

    <!-- 主要内容区域 -->
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <!-- 题库信息区 -->
      <div class="bank-info-card mb-8">
        <div class="flex items-start justify-between mb-6">
          <div class="flex items-start space-x-4">
            <!-- 题库图标 -->
            <div :class="`bank-icon-large ${bankInfo.color}`">
              <component :is="bankInfo.icon" class="text-4xl" />
            </div>
            <!-- 题库信息 -->
            <div>
              <h1 class="text-3xl font-bold text-gray-900 dark:text-gray-400 mb-2">
                {{ bankInfo.title }}
              </h1>
              <p class="text-gray-600 dark:text-gray-400 text-lg mb-4">
                {{ bankInfo.description }}
              </p>
              <!-- 统计数据 -->
              <div class="flex items-center space-x-6 text-sm">
                <div class="flex items-center space-x-2">
                  <FileTextOutlined class="text-blue-500" />
                  <span class="text-gray-700 dark:text-gray-400">{{ bankInfo.questionCount }} 道题目</span>
                </div>
                <div class="flex items-center space-x-2">
                  <ClockCircleOutlined class="text-green-500" />
                  <span class="text-gray-700 dark:text-gray-400">预计 {{ bankInfo.estimatedTime }} 小时</span>
                </div>
                <div class="flex items-center space-x-2">
                  <CheckCircleOutlined class="text-purple-500" />
                  <span class="text-gray-700 dark:text-gray-400">完成率 {{ bankInfo.completionRate }}%</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 进度条 -->
        <div class="progress-section">
          <div class="flex items-center justify-between mb-2">
            <span class="text-sm font-medium text-gray-700 dark:text-gray-400">整体进度</span>
            <span class="text-sm font-semibold text-blue-600 dark:text-blue-400">{{ bankInfo.completionRate }}%</span>
          </div>
          <a-progress
            :percent="bankInfo.completionRate"
            :show-info="false"
            :stroke-width="8"
            stroke-linecap="round"
            :stroke-color="{
              '0%': '#3B82F6',
              '100%': '#9333EA',
            }"
          />
        </div>
      </div>

      <!-- 筛选区 -->
      <div class="filter-card mb-6">
        <div class="grid grid-cols-1 md:grid-cols-4 gap-4">
          <!-- 搜索框 -->
          <a-input-search
            v-model:value="searchKeyword"
            placeholder="搜索题目关键词..."
            size="large"
            class="col-span-1 md:col-span-2 search-input-wrapper"
            @search="handleSearch"
          />

          <!-- 难度筛选 -->
          <a-select
            v-model:value="selectedDifficulty"
            size="large"
            placeholder="难度"
            @change="handleFilter"
          >
            <a-select-option value="">全部难度</a-select-option>
            <a-select-option value="easy">
              <span class="difficulty-tag difficulty-easy">简单</span>
            </a-select-option>
            <a-select-option value="medium">
              <span class="difficulty-tag difficulty-medium">中等</span>
            </a-select-option>
            <a-select-option value="hard">
              <span class="difficulty-tag difficulty-hard">困难</span>
            </a-select-option>
          </a-select>

          <!-- 状态筛选 -->
          <a-select
            v-model:value="selectedStatus"
            size="large"
            placeholder="状态"
            @change="handleFilter"
          >
            <a-select-option value="">全部状态</a-select-option>
            <a-select-option value="not-started">未开始</a-select-option>
            <a-select-option value="in-progress">进行中</a-select-option>
            <a-select-option value="completed">已完成</a-select-option>
          </a-select>
        </div>
      </div>

      <!-- 题目列表 -->
      <div class="question-list-card">
        <a-table
          :columns="columns"
          :data-source="filteredQuestions"
          :pagination="pagination"
          :loading="loading"
          :scroll="{ x: 800 }"
          @change="handleTableChange"
        >
          <!-- 题目标题 -->
          <template #bodyCell="{ column, record }">
            <template v-if="column.key === 'title'">
              <div class="question-title-cell">
                <a
                  class="question-title-link"
                  @click="handleQuestionClick(record)"
                >
                  {{ record.title }}
                </a>
              </div>
            </template>

            <!-- 难度 -->
            <template v-else-if="column.key === 'difficulty'">
              <a-tag
                :color="getDifficultyColor(record.difficulty)"
                class="difficulty-badge"
              >
                {{ getDifficultyText(record.difficulty) }}
              </a-tag>
            </template>

            <!-- 类型 -->
            <template v-else-if="column.key === 'type'">
              <a-tag class="type-tag">
                {{ record.type || '选择题' }}
              </a-tag>
            </template>

            <!-- 完成度 -->
            <template v-else-if="column.key === 'progress'">
              <div class="progress-cell">
                <a-progress
                  :percent="record.progress"
                  :show-info="false"
                  :stroke-width="6"
                  :stroke-color="getProgressColor(record.progress)"
                />
                <span class="progress-text">{{ record.progress }}%</span>
              </div>
            </template>

            <!-- 操作 -->
            <template v-else-if="column.key === 'action'">
              <div class="action-cell">
                <a-button
                  type="link"
                  size="small"
                  @click="handleQuestionClick(record)"
                >
                  <EyeOutlined />
                  查看
                </a-button>
                <a-button
                  type="link"
                  size="small"
                  @click="handlePracticeQuestion(record)"
                >
                  <PlayCircleOutlined />
                  练习
                </a-button>
              </div>
            </template>
          </template>
        </a-table>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  ArrowLeftOutlined,
  ExportOutlined,
  PlayCircleOutlined,
  FileTextOutlined,
  ClockCircleOutlined,
  CheckCircleOutlined,
  EyeOutlined,
  CodeOutlined,
  Html5Outlined,
  DatabaseOutlined,
  FunctionOutlined,
  CloudOutlined,
} from '@ant-design/icons-vue'
import type { TableProps } from 'ant-design-vue'

const route = useRoute()
const router = useRouter()

// 获取题库ID
const bankId = computed(() => route.params.id)

// 加载状态
const loading = ref(false)

// 题库信息
const bankInfo = ref({
  id: 1,
  title: 'Java 核心面试题',
  description: '涵盖 Java 基础、集合、并发、JVM 等核心知识点',
  questionCount: 500,
  estimatedTime: 25,
  completionRate: 35,
  icon: CodeOutlined,
  color: 'bg-blue-100 text-blue-600 dark:bg-blue-900/30 dark:text-blue-400',
})

// 筛选条件
const searchKeyword = ref('')
const selectedDifficulty = ref('')
const selectedStatus = ref('')

// 分页配置
const pagination = ref({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showQuickJumper: true,
  showTotal: (total: number) => `共 ${total} 道题目`,
})

// 表格列配置
const columns = [
  {
    title: '题目',
    dataIndex: 'title',
    key: 'title',
    width: '40%',
  },
  {
    title: '难度',
    dataIndex: 'difficulty',
    key: 'difficulty',
    width: '10%',
  },
  {
    title: '类型',
    dataIndex: 'type',
    key: 'type',
    width: '12%',
  },
  {
    title: '完成度',
    dataIndex: 'progress',
    key: 'progress',
    width: '18%',
  },
  {
    title: '操作',
    key: 'action',
    width: '20%',
  },
]

// 模拟题目数据
const questions = ref([
  { id: 1, title: 'Java 中的多态是什么？请举例说明', difficulty: 'medium', type: '简答题', progress: 100 },
  { id: 2, title: 'HashMap 的底层实现原理', difficulty: 'hard', type: '简答题', progress: 60 },
  { id: 3, title: 'String、StringBuilder 和 StringBuffer 的区别', difficulty: 'easy', type: '选择题', progress: 100 },
  { id: 4, title: 'ArrayList 和 LinkedList 的区别', difficulty: 'easy', type: '选择题', progress: 0 },
  { id: 5, title: 'Java 中的线程池有哪些？如何使用？', difficulty: 'hard', type: '简答题', progress: 30 },
  { id: 6, title: 'synchronized 和 Lock 的区别', difficulty: 'medium', type: '简答题', progress: 80 },
  { id: 7, title: 'JVM 内存模型是什么？', difficulty: 'hard', type: '简答题', progress: 0 },
  { id: 8, title: 'Java 垃圾回收机制', difficulty: 'medium', type: '简答题', progress: 50 },
  { id: 9, title: 'final、finally、finalize 的区别', difficulty: 'easy', type: '选择题', progress: 100 },
  { id: 10, title: 'Java 中的反射机制', difficulty: 'medium', type: '简答题', progress: 20 },
])

// 过滤后的题目列表
const filteredQuestions = computed(() => {
  let result = questions.value

  // 关键词搜索
  if (searchKeyword.value) {
    result = result.filter(q =>
      q.title.toLowerCase().includes(searchKeyword.value.toLowerCase())
    )
  }

  // 难度筛选
  if (selectedDifficulty.value) {
    result = result.filter(q => q.difficulty === selectedDifficulty.value)
  }

  // 状态筛选
  if (selectedStatus.value) {
    result = result.filter(q => {
      if (selectedStatus.value === 'not-started') return q.progress === 0
      if (selectedStatus.value === 'in-progress') return q.progress > 0 && q.progress < 100
      if (selectedStatus.value === 'completed') return q.progress === 100
      return true
    })
  }

  pagination.value.total = result.length
  return result
})

// 返回上一页
const handleBack = () => {
  router.back()
}

// 导出题库
const handleExport = () => {
  console.log('导出题库')
  // TODO: 实现导出功能
}

// 开始练习
const handleStartPractice = () => {
  router.push(`/practice?bankId=${bankId.value}`)
}

// 搜索
const handleSearch = (value: string) => {
  console.log('搜索:', value)
}

// 筛选
const handleFilter = () => {
  console.log('筛选条件变化')
}

// 表格变化
const handleTableChange: TableProps['onChange'] = (pag) => {
  pagination.value.current = pag.current || 1
  pagination.value.pageSize = pag.pageSize || 10
}

// 点击题目
const handleQuestionClick = (record: any) => {
  console.log('查看题目:', record)
  router.push(`/question/${record.id}`)
}

// 练习题目
const handlePracticeQuestion = (record: any) => {
  console.log('练习题目:', record)
  router.push(`/practice?questionId=${record.id}`)
}

// 获取难度颜色
const getDifficultyColor = (difficulty: string) => {
  const colors: Record<string, string> = {
    easy: 'success',
    medium: 'warning',
    hard: 'error',
  }
  return colors[difficulty] || 'default'
}

// 获取难度文本
const getDifficultyText = (difficulty: string) => {
  const texts: Record<string, string> = {
    easy: '简单',
    medium: '中等',
    hard: '困难',
  }
  return texts[difficulty] || difficulty
}

// 获取进度颜色
const getProgressColor = (progress: number) => {
  if (progress === 0) return '#E5E7EB'
  if (progress < 50) return '#F59E0B'
  if (progress < 100) return '#3B82F6'
  return '#10B981'
}

// 根据题库ID加载数据
const loadBankData = async () => {
  loading.value = true
  try {
    // 模拟数据加载
    await new Promise(resolve => setTimeout(resolve, 500))

    // 根据不同的题库ID设置不同的信息
    const bankData: Record<string, any> = {
      '1': {
        id: 1,
        title: 'Java 核心面试题',
        description: '涵盖 Java 基础、集合、并发、JVM 等核心知识点',
        questionCount: 500,
        estimatedTime: 25,
        completionRate: 35,
        icon: CodeOutlined,
        color: 'bg-blue-100 text-blue-600 dark:bg-blue-900/30 dark:text-blue-400',
      },
      '2': {
        id: 2,
        title: '前端开发面试题',
        description: 'HTML、CSS、JavaScript、Vue、React 等前端技术',
        questionCount: 450,
        estimatedTime: 22,
        completionRate: 60,
        icon: Html5Outlined,
        color: 'bg-orange-100 text-orange-600 dark:bg-orange-900/30 dark:text-orange-400',
      },
      '3': {
        id: 3,
        title: '数据库面试题',
        description: 'MySQL、Redis、MongoDB 等数据库相关知识',
        questionCount: 300,
        estimatedTime: 15,
        completionRate: 20,
        icon: DatabaseOutlined,
        color: 'bg-green-100 text-green-600 dark:bg-green-900/30 dark:text-green-400',
      },
    }

    bankInfo.value = bankData[String(bankId.value)] || bankData['1']
  } finally {
    loading.value = false
  }
}

// 页面加载时获取数据
onMounted(() => {
  loadBankData()
})
</script>

<style scoped>
/* 导航按钮 */
.nav-back-btn {
  @apply flex items-center text-gray-700 dark:text-gray-300;
  @apply hover:text-blue-600 dark:hover:text-blue-400;
  @apply transition-colors duration-200;
}

.action-btn {
  @apply border-gray-300 dark:border-gray-600;
  @apply hover:border-blue-500 dark:hover:border-blue-400;
  @apply hover:text-blue-600 dark:hover:text-blue-400;
  @apply transition-all duration-200;
}

.action-btn-primary {
  @apply bg-gradient-to-r from-blue-600 to-purple-600;
  @apply hover:from-blue-700 hover:to-purple-700;
  @apply border-0 shadow-lg hover:shadow-xl;
  @apply transition-all duration-200;
}

/* 题库信息卡片 */
.bank-info-card {
  @apply bg-white dark:bg-gray-800 rounded-2xl p-8 shadow-sm;
  @apply border border-gray-100 dark:border-gray-700;
  @apply transition-colors duration-300;
}

.bank-icon-large {
  @apply w-20 h-20 rounded-2xl flex items-center justify-center;
  @apply transition-all duration-300;
}

.progress-section {
  @apply mt-6 p-4 bg-gray-50 dark:bg-gray-900/50 rounded-xl;
  @apply transition-colors duration-300;
}

/* 筛选卡片 */
.filter-card {
  @apply bg-white dark:bg-gray-800 rounded-2xl p-6 shadow-sm;
  @apply border border-gray-100 dark:border-gray-700;
  @apply transition-colors duration-300;
}

/* 题目列表卡片 */
.question-list-card {
  @apply bg-white dark:bg-gray-800 rounded-2xl p-6 shadow-sm;
  @apply border border-gray-100 dark:border-gray-700;
  @apply transition-colors duration-300;
}

/* 题目标题 */
.question-title-cell {
  @apply py-2;
}

.question-title-link {
  @apply text-gray-900 hover:text-blue-600;
  @apply font-medium cursor-pointer transition-colors duration-200;
}

.dark .question-title-link {
  color: #9ca3af !important;
}

.dark .question-title-link:hover {
  color: #60a5fa !important;
}

/* 难度标签 */
.difficulty-badge {
  @apply font-medium px-3 py-1 rounded-full;
}

.difficulty-tag {
  @apply px-2 py-1 rounded text-xs font-medium;
}

.difficulty-easy {
  @apply bg-green-100 text-green-700 dark:bg-green-900/30 dark:text-green-400;
}

.difficulty-medium {
  @apply bg-yellow-100 text-yellow-700 dark:bg-yellow-900/30 dark:text-yellow-400;
}

.difficulty-hard {
  @apply bg-red-100 text-red-700 dark:bg-red-900/30 dark:text-red-400;
}

/* 类型标签 */
.type-tag {
  @apply bg-gray-100 dark:bg-gray-700 text-gray-700 border-0;
}

.dark .type-tag {
  color: #9ca3af !important;
}

/* 进度单元格 */
.progress-cell {
  @apply flex items-center space-x-3;
}

.progress-text {
  @apply text-sm font-medium text-gray-600 min-w-[3rem];
}

.dark .progress-text {
  color: #9ca3af !important;
}

/* 进度条样式 */
:deep(.ant-progress-bg) {
  @apply transition-all duration-300;
}

:deep(.ant-progress-inner) {
  @apply bg-gray-200 dark:bg-gray-600;
}

:deep(.ant-progress-outer) {
  @apply flex items-center;
}

/* 操作单元格 */
.action-cell {
  @apply flex items-center space-x-2;
}

/* 滚动条美化 */
:deep(.ant-table-body)::-webkit-scrollbar {
  @apply h-2 w-2;
}

:deep(.ant-table-body)::-webkit-scrollbar-track {
  @apply bg-gray-100 dark:bg-gray-800 rounded;
}

:deep(.ant-table-body)::-webkit-scrollbar-thumb {
  @apply bg-gray-300 dark:bg-gray-600 rounded;
  @apply hover:bg-gray-400 dark:hover:bg-gray-500;
}

/* 表格样式优化 */
:deep(.ant-table) {
  @apply bg-white dark:bg-gray-800;
}

.dark :deep(.ant-table) {
  color: #9ca3af !important;
}

:deep(.ant-table-thead > tr > th) {
  @apply bg-gray-100 dark:bg-gray-700/50;
  @apply font-semibold;
  @apply border-gray-200 dark:border-gray-600;
  color: #000000 !important;
}

:deep(.ant-table-tbody > tr > td) {
  @apply bg-white dark:bg-gray-800;
  @apply border-b-4 border-gray-200 dark:border-gray-500 !important;
}

.dark :deep(.ant-table-tbody > tr > td) {
  color: #9ca3af !important;
}

:deep(.ant-table-tbody > tr:hover > td) {
  background-color: #ededed !important;
  border-bottom-color: #ededed !important;
}

.dark :deep(.ant-table-tbody > tr:hover > td) {
  background-color: #4a5568 !important;
  border-bottom-color: #9ca3af !important;
}

:deep(.ant-table-tbody > tr:hover .question-title-link) {
  color: #000000 !important;
}

:deep(.ant-table-tbody > tr:hover .progress-text) {
  color: #000000 !important;
}

:deep(.ant-table-tbody > tr:hover .type-tag) {
  background-color: #babec5 !important;
  color: #e2e8f0 !important;
}

:deep(.ant-table-tbody > tr:hover .ant-btn) {
  color: #000000 !important;
}

:deep(.ant-table-tbody > tr:hover .ant-progress-text) {
  color: #e2e8f0 !important;
}

:deep(.ant-table-placeholder) {
  @apply bg-white dark:bg-gray-800;
  @apply text-gray-500 dark:text-gray-400;
}

/* 分页样式 */
:deep(.ant-pagination) {
  @apply mt-6;
}

:deep(.ant-pagination-item) {
  @apply border-gray-300 dark:border-gray-600;
  @apply bg-white dark:bg-gray-700;
}

:deep(.ant-pagination-item a) {
  @apply text-gray-700 dark:text-gray-400;
}

:deep(.ant-pagination-item-active) {
  @apply border-blue-500 dark:border-blue-500;
  @apply bg-blue-500 dark:bg-blue-600;
}

:deep(.ant-pagination-item-active a) {
  @apply text-white dark:text-white;
}

:deep(.ant-pagination-item:hover) {
  @apply border-blue-500 dark:border-blue-400;
}

:deep(.ant-pagination-item:hover a) {
  @apply text-blue-500 dark:text-blue-400;
}

:deep(.ant-pagination-prev),
:deep(.ant-pagination-next),
:deep(.ant-pagination-jump-prev),
:deep(.ant-pagination-jump-next) {
  @apply text-gray-700 dark:text-gray-400;
}

:deep(.ant-pagination-prev button),
:deep(.ant-pagination-next button) {
  @apply text-gray-700 dark:text-gray-400;
  @apply bg-white dark:bg-gray-700;
  @apply border-gray-300 dark:border-gray-600;
}

:deep(.ant-pagination-disabled button) {
  @apply text-gray-400 dark:text-gray-500;
}

:deep(.ant-pagination-options) {
  @apply text-gray-700 dark:text-gray-400;
}

:deep(.ant-pagination-total-text) {
  @apply text-gray-700 dark:text-gray-400;
}

:deep(.ant-pagination-options .ant-select-selector) {
  @apply bg-white dark:bg-gray-700;
  @apply border-gray-300 dark:border-gray-600;
  @apply text-gray-700 dark:text-gray-400 !important;
}

/* 输入框和选择器样式 */
:deep(.ant-input) {
  @apply bg-white dark:bg-gray-700;
  @apply border-gray-300 dark:border-gray-600;
  @apply text-gray-900 dark:text-gray-400 !important;
}

:deep(.ant-input:focus) {
  @apply bg-white dark:bg-gray-700;
  @apply border-blue-500 dark:border-blue-400;
}

:deep(.ant-input::placeholder) {
  @apply text-gray-400 dark:text-gray-400;
}

:deep(.ant-input-search) {
  @apply bg-white dark:bg-gray-700;
}

:deep(.ant-input-search .ant-input) {
  @apply bg-white dark:bg-gray-700;
  @apply text-gray-900 dark:text-white;
}

:deep(.ant-input-search-button) {
  @apply bg-blue-500 dark:bg-blue-500;
  @apply border-blue-500 dark:border-blue-500;
}

:deep(.ant-input-search-button:hover) {
  @apply bg-blue-600 dark:bg-blue-400;
  @apply border-blue-600 dark:border-blue-400;
}

:deep(.ant-input-search-button .anticon) {
  @apply text-white dark:text-white;
}

:deep(.ant-input-affix-wrapper) {
  @apply bg-white dark:bg-gray-700;
  @apply border-gray-300 dark:border-gray-600;
}

:deep(.ant-input-affix-wrapper:focus),
:deep(.ant-input-affix-wrapper-focused) {
  @apply bg-white dark:bg-gray-700;
  @apply border-blue-500 dark:border-blue-400;
}

/* 选择器样式 - 重点优化部分 */
:deep(.ant-select) {
  @apply text-gray-900 dark:text-gray-400 !important;
}

/* 选择器主体 */
:deep(.ant-select:not(.ant-select-disabled) .ant-select-selector) {
  @apply bg-white dark:bg-gray-700 !important;
  @apply border-gray-300 dark:border-gray-600;
  @apply transition-all duration-200;
}

/* 选择器展开时 */
:deep(.ant-select-open .ant-select-selector) {
  @apply border-blue-500 dark:border-blue-400 !important;
  @apply shadow-sm !important;
}

/* 选择器中的文本 */
:deep(.ant-select-selection-item),
:deep(.ant-select-selection-placeholder) {
  @apply text-gray-900 dark:text-gray-400 !important;
}

:deep(.ant-select-selection-placeholder) {
  @apply text-gray-400 dark:text-gray-400 !important;
}

/* 下拉箭头 */
:deep(.ant-select-arrow) {
  @apply text-gray-400 dark:text-gray-400 !important;
}

/* 下拉菜单容器 - 关键修改 */
:deep(.ant-select-dropdown) {
  @apply bg-white dark:bg-gray-700 !important;
  @apply border-gray-200 dark:border-gray-600 !important;
  @apply shadow-md !important;
}

/* 下拉菜单项文字颜色 */
:deep(.ant-select-item) {
  @apply text-gray-900 dark:text-gray-400 !important;
}

/* 下拉菜单项悬浮状态 */
:deep(.ant-select-item-option-active) {
  @apply bg-gray-100 dark:bg-gray-600 !important;
  @apply text-gray-900 dark:text-gray-400 !important;
}

/* 下拉菜单项选中状态 */
:deep(.ant-select-item-option-selected) {
  @apply bg-blue-50 dark:bg-gray-600 !important;
  @apply text-blue-600 dark:text-blue-400 !important;
}

/* 下拉菜单内部容器 */
:deep(.ant-select-dropdown-menu) {
  @apply bg-transparent !important;
}

/* 下拉菜单项 */
:deep(.ant-select-item-option) {
  @apply bg-white dark:bg-gray-700 !important;
  @apply text-gray-900 dark:text-gray-400 !important;
  @apply transition-colors duration-150 !important;
}

/* 下拉菜单项 hover 状态 */
:deep(.ant-select-item-option-active:not(.ant-select-item-option-selected)) {
  @apply bg-gray-100 dark:bg-gray-600 !important;
}

/* 下拉菜单项选中状态 */
:deep(.ant-select-item-option-selected) {
  @apply bg-blue-50 dark:bg-blue-900/30 !important;
  @apply text-blue-600 dark:text-blue-400 !important;
}

/* 下拉菜单分割线 */
:deep(.ant-select-dropdown-menu-item-divider) {
  @apply bg-gray-200 dark:bg-gray-600 !important;
}

/* 按钮样式 */
:deep(.ant-btn) {
  @apply transition-all duration-200;
}

:deep(.ant-btn-text) {
  @apply text-gray-700 dark:text-gray-400 !important;
}

:deep(.ant-btn-text:hover) {
  @apply bg-gray-100 dark:bg-gray-700;
}

:deep(.ant-btn-link) {
  @apply text-blue-600 dark:text-blue-400;
}

:deep(.ant-btn-link:hover) {
  @apply text-blue-700 dark:text-blue-300;
}

/* 响应式优化 */
@media (max-width: 768px) {
  .bank-info-card {
    @apply p-6;
  }

  .bank-icon-large {
    @apply w-16 h-16;
  }

  .filter-card {
    @apply p-4;
  }

  .question-list-card {
    @apply p-4;
  }
}
</style>

<style>
/* 全局样式 - 深色模式表格头颜色 */
.dark .ant-table-thead > tr > th {
  color: #9ca3af !important;
}

.dark .ant-table-thead > tr > th span {
  color: #9ca3af !important;
}
</style>