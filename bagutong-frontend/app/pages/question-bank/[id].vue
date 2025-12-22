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
            <!-- 题库管理 - 仅管理员可见 -->
            <a-button
              v-if="isAdmin"
              size="large"
              class="action-btn"
              @click="handleAddQuestion"
            >
              <template #icon>
                <PlusOutlined />
              </template>
              <span class="hidden sm:inline ml-1">新增题目</span>
            </a-button>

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
              <!-- 统计数据和标签 -->
              <div class="flex items-center flex-wrap gap-4 text-sm">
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
                <!-- 题库标签 -->
                <div class="flex items-center gap-2">
                  <template v-if="bankInfo.tags && bankInfo.tags.length > 0">
                    <a-tag
                      v-for="tag in bankInfo.tags"
                      :key="tag"
                      class="detail-bank-tag"
                    >
                      {{ tag }}
                    </a-tag>
                  </template>
                  <a-tag v-else class="detail-bank-tag">默认</a-tag>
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
          :pagination="{ ...pagination, total: filteredTotal }"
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

            <!-- 难度（与题目管理页结构一致） -->
            <template v-else-if="column.key === 'difficulty'">
              <span
                class="difficulty-tag"
                :class="{
                  'difficulty-easy': getDifficultyText(record.difficulty) === '简单',
                  'difficulty-medium': getDifficultyText(record.difficulty) === '中等',
                  'difficulty-hard': getDifficultyText(record.difficulty) === '困难',
                }"
              >
                {{ getDifficultyText(record.difficulty) }}
              </span>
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
                <!-- 管理操作：仅管理员可见 -->
                <template v-if="isAdmin">
                  <a-divider type="vertical" />
                  <a-button
                    type="link"
                    size="small"
                    @click="handleEditQuestion(record)"
                  >
                    编辑
                  </a-button>
                  <a-button
                    type="link"
                    danger
                    size="small"
                    @click="handleDeleteQuestion(record)"
                  >
                    删除
                  </a-button>
                </template>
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
  PlusOutlined,
} from '@ant-design/icons-vue'
import type { TableProps } from 'ant-design-vue'
import { getQuestionBankById, listQuestionBankQuestionByPage, deleteQuestion, type QuestionBankVO, type QuestionVO } from '~/api/question'
import { useUser } from '~/composables/useUser'
import { Modal, message } from 'ant-design-vue'

const route = useRoute()
const router = useRouter()

// 获取题库ID（保持字符串类型，避免大整数精度丢失）
const bankId = computed(() => String(route.params.id))

// 用户权限
const { isAdmin } = useUser()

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
    width: '12%',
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
    width: '18%',
  },
]

// 题目数据
const questions = ref<QuestionVO[]>([])

// 加载题目列表（一次性加载所有数据，前端进行过滤和分页）
const loadQuestions = async () => {
  loading.value = true
  try {
    const requestParams = {
      current: 1,
      pageSize: 20, // 后端可能有分页限制
    }
    const res = await listQuestionBankQuestionByPage(Number(bankId.value), requestParams)
    if (res.code === 0 && res.data) {
      questions.value = res.data.records || []
    }
  } catch (error) {
    questions.value = []
  } finally {
    loading.value = false
  }
}

// 过滤后的题目列表（添加进度等UI属性，并在前端进行搜索和筛选）
const filteredQuestions = computed(() => {
  let result = questions.value

  // 前端搜索过滤（因为后端不支持搜索参数）
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(q => 
      q.title?.toLowerCase().includes(keyword) ||
      q.content?.toLowerCase().includes(keyword)
    )
  }

  // 难度筛选
  if (selectedDifficulty.value) {
    result = result.filter(q => (q.difficulty || 'medium') === selectedDifficulty.value)
  }

  // 添加 UI 属性
  const mappedResult = result.map(q => ({
    ...q,
    // 确保 difficulty 有默认值
    difficulty: q.difficulty || 'medium',
    type: getQuestionType(q.category),
    progress: 0, // 可以从后端获取用户的答题进度
  }))

  // 状态筛选（基于 progress）
  if (selectedStatus.value) {
    return mappedResult.filter(q => {
      if (selectedStatus.value === 'not-started') return q.progress === 0
      if (selectedStatus.value === 'in-progress') return q.progress > 0 && q.progress < 100
      if (selectedStatus.value === 'completed') return q.progress === 100
      return true
    })
  }

  return mappedResult
})

// 过滤后的题目总数（用于分页显示）
const filteredTotal = computed(() => filteredQuestions.value.length)

// 根据分类获取题目类型
const getQuestionType = (category?: string): string => {
  if (!category) return '简答题'
  if (category.includes('选择')) return '选择题'
  if (category.includes('填空')) return '填空题'
  if (category.includes('编程') || category.includes('算法')) return '编程题'
  return '简答题'
}

// 返回上一页
const handleBack = () => {
  router.back()
}

// 导出题库
const handleExport = () => {
  // TODO: 实现导出功能
}

// 开始练习
const handleStartPractice = () => {
  router.push(`/practice?bankId=${bankId.value}`)
}

// 搜索（前端过滤，不需要调用 API）
const handleSearch = (value: string) => {
  // 前端过滤，searchKeyword 变化会自动触发 computed 重新计算
}

// 筛选（前端过滤，不需要调用 API）
const handleFilter = () => {
  pagination.value.current = 1
}

// 表格变化（前端分页，不需要重新加载数据）
const handleTableChange: TableProps['onChange'] = (pag) => {
  pagination.value.current = pag.current || 1
  pagination.value.pageSize = pag.pageSize || 10
  // 前端分页，不需要调用 loadQuestions()
}

// 点击题目
const handleQuestionClick = (record: any) => {
  router.push(`/questions/${record.id}?bankId=${bankId.value}`)
}

// 练习题目
const handlePracticeQuestion = (record: any) => {
  router.push(`/practice?questionId=${record.id}`)
}

// 新增题目（跳转到题目编辑页，携带当前题库ID）
const handleAddQuestion = () => {
  router.push(`/questions/add?bankId=${bankId.value}`)
}

// 编辑题目
const handleEditQuestion = (record: any) => {
  router.push(`/questions/edit/${record.id}`)
}

// 删除题目
const handleDeleteQuestion = (record: any) => {
  Modal.confirm({
    title: '确认删除该题目？',
    content: '删除后不可恢复，请谨慎操作。',
    okText: '删除',
    okType: 'danger',
    cancelText: '取消',
    async onOk() {
      try {
        const res = await deleteQuestion(record.id)
        if (res.code === 0 && res.data) {
          message.success('删除成功')
          await loadQuestions()
        }
      } catch (error) {
        // 删除失败时提示由 request 封装处理
      }
    },
  })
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
const getDifficultyText = (difficulty?: string) => {
  if (!difficulty) return '中等'
  const texts: Record<string, string> = {
    easy: '简单',
    medium: '中等',
    hard: '困难',
  }
  return texts[difficulty] || '中等'
}

// 获取进度颜色
const getProgressColor = (progress: number) => {
  if (progress === 0) return '#E5E7EB'
  if (progress < 50) return '#F59E0B'
  if (progress < 100) return '#3B82F6'
  return '#10B981'
}

// 根据标题匹配图标
const getIconByTitle = (title: string) => {
  if (title.includes('Java') || title.includes('java')) return CodeOutlined
  if (title.includes('前端') || title.includes('HTML') || title.includes('JavaScript')) return Html5Outlined
  if (title.includes('数据库') || title.includes('MySQL') || title.includes('Redis')) return DatabaseOutlined
  if (title.includes('算法') || title.includes('数据结构')) return FunctionOutlined
  if (title.includes('Spring') || title.includes('Cloud')) return CloudOutlined
  return CodeOutlined
}

// 根据标题匹配颜色
const getColorByTitle = (title: string) => {
  if (title.includes('Java') || title.includes('java'))
    return 'bg-blue-100 text-blue-600 dark:bg-blue-900/30 dark:text-blue-400'
  if (title.includes('前端') || title.includes('HTML') || title.includes('JavaScript'))
    return 'bg-orange-100 text-orange-600 dark:bg-orange-900/30 dark:text-orange-400'
  if (title.includes('数据库') || title.includes('MySQL') || title.includes('Redis'))
    return 'bg-green-100 text-green-600 dark:bg-green-900/30 dark:text-green-400'
  if (title.includes('算法') || title.includes('数据结构'))
    return 'bg-purple-100 text-purple-600 dark:bg-purple-900/30 dark:text-purple-400'
  if (title.includes('Spring') || title.includes('Cloud'))
    return 'bg-cyan-100 text-cyan-600 dark:bg-cyan-900/30 dark:text-cyan-400'
  return 'bg-blue-100 text-blue-600 dark:bg-blue-900/30 dark:text-blue-400'
}

// 根据题库ID加载数据
const loadBankData = async () => {
  loading.value = true
  try {
    const res = await getQuestionBankById(bankId.value)
    if (res.code === 0 && res.data) {
      const data = res.data
      const questionCount =
        typeof data.questionCount === 'number' && data.questionCount > 0
          ? data.questionCount
          : 100

      bankInfo.value = {
        ...data,
        questionCount,
        estimatedTime: Math.ceil(questionCount / 20),
        completionRate: 0,
        icon: getIconByTitle(data.title || ''),
        color: getColorByTitle(data.title || ''),
      }

      // 加载题目列表
      await loadQuestions()
    } else {
      // API 返回错误（如 40400），设置空状态
      bankInfo.value = {
        id: bankId.value,
        title: '题库不存在',
        description: '该题库可能已被删除或ID无效',
        questionCount: 0,
        estimatedTime: 0,
        completionRate: 0,
        icon: CodeOutlined,
        color: 'bg-gray-100 text-gray-600 dark:bg-gray-900/30 dark:text-gray-400',
      }
    }
  } catch (error) {
    // 设置错误状态
    bankInfo.value = {
      id: bankId.value,
      title: '加载失败',
      description: '无法加载题库信息，请稍后重试',
      questionCount: 0,
      estimatedTime: 0,
      completionRate: 0,
      icon: CodeOutlined,
      color: 'bg-red-100 text-red-600 dark:bg-red-900/30 dark:text-red-400',
    }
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

/* 深色模式下，题库信息卡片内的文字统一偏白，提升对比度 */
.dark .bank-info-card h1,
.dark .bank-info-card p {
  color: #f9fafb !important;
}

.bank-icon-large {
  @apply w-20 h-20 rounded-2xl flex items-center justify-center;
  @apply transition-all duration-300;
  @apply bg-white dark:bg-gray-800 rounded-2xl p-6 shadow-sm;
  @apply border border-gray-100 dark:border-gray-700;
  @apply transition-colors duration-300;
}

/* 深色模式下，筛选区域的标题和段落文字颜色统一为偏白 */
.dark .filter-card h1,
.dark .filter-card p {
  color: #f9fafb !important;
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
  color: #f9fafb !important; /* 深色模式下题目标题文字改为近白色 */
}

.dark .question-title-link:hover {
  color: #60a5fa !important;
}

/* 难度标签 */
.difficulty-badge {
  @apply font-medium px-3 py-1 rounded-full;
}

.difficulty-tag {
  @apply inline-block px-3 py-1 rounded text-xs font-medium;
}

.difficulty-easy {
  @apply bg-green-200 text-green-800 dark:bg-green-900/60 dark:text-green-300;
}

.difficulty-medium {
  @apply bg-yellow-200 text-yellow-800 dark:bg-yellow-900/60 dark:text-yellow-300;
}

.difficulty-hard {
  @apply bg-red-200 text-red-800 dark:bg-red-900/60 dark:text-red-300;
}

.dark .question-list-card .difficulty-tag {
  background-color: #3f2a1f !important; /* 深棕色矩形底色 */
  color: #facc15 !important;           /* 亮黄色文字 */
}

/* 类型标签 */
.type-tag {
  @apply bg-gray-100 dark:bg-gray-700 text-gray-700 border-0;
}

.dark .type-tag {
  color: #f9fafb !important;
}

/* 标签单元格 */
.tags-cell {
  @apply flex flex-wrap gap-1;
}

/* 详情页题库标签 */
.detail-bank-tag {
  @apply bg-orange-50 text-orange-600 border border-orange-200 rounded text-xs;
  @apply dark:bg-orange-900/30 dark:text-orange-400 dark:border-orange-700;
}

/* 进度单元格 */
.progress-cell {
  @apply flex items-center space-x-3;
}

.progress-text {
  @apply text-sm font-medium text-gray-600 min-w-[3rem];
}

.dark .progress-text {
  color: #f9fafb !important;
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
  color: #f9fafb !important;
}

:deep(.ant-table-thead > tr > th) {
  @apply bg-gray-100 dark:bg-gray-700/50;
  @apply font-semibold;
  @apply border-gray-200 dark:border-gray-600;
  color: #000000 !important;
}

.dark :deep(.ant-table-thead > tr > th) {
  color: #f9fafb !important;
}

:deep(.ant-table-tbody > tr > td) {
  @apply bg-white dark:bg-gray-800;
  @apply border-b-4 border-gray-200 dark:border-gray-500 !important;
}

.dark :deep(.ant-table-tbody > tr > td) {
  color: #f9fafb !important;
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