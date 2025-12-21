<template>
  <div class="strengthen-review">
    <!-- 页面标题 -->
    <div class="header-card mb-6">
      <div class="flex items-center space-x-3 mb-2">
        <ThunderboltOutlined class="text-3xl text-orange-600 dark:text-orange-400" />
        <h2 class="text-2xl font-bold text-gray-900 dark:text-gray-100">强化巩固</h2>
      </div>
      <p class="text-gray-600 dark:text-gray-400">
        针对掌握度较低的题目进行强化训练
      </p>
    </div>

    <!-- 筛选器 -->
    <div class="filter-card mb-6">
      <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
        <div>
          <label class="filter-label">掌握程度</label>
          <a-select v-model:value="filterLevel" class="w-full" size="large">
            <a-select-option value="all">全部</a-select-option>
            <a-select-option value="low">低 (0-30%)</a-select-option>
            <a-select-option value="medium">中 (30-60%)</a-select-option>
            <a-select-option value="high">高 (60-90%)</a-select-option>
          </a-select>
        </div>
        <div>
          <label class="filter-label">题目分类</label>
          <a-select v-model:value="filterCategory" class="w-full" size="large">
            <a-select-option value="all">全部分类</a-select-option>
            <a-select-option value="java">Java</a-select-option>
            <a-select-option value="frontend">前端</a-select-option>
            <a-select-option value="database">数据库</a-select-option>
          </a-select>
        </div>
        <div>
          <label class="filter-label">排序方式</label>
          <a-select v-model:value="sortBy" class="w-full" size="large">
            <a-select-option value="mastery">按掌握度</a-select-option>
            <a-select-option value="error">按错误次数</a-select-option>
            <a-select-option value="recent">按最近复习</a-select-option>
          </a-select>
        </div>
      </div>
    </div>

    <!-- 题目列表 -->
    <div class="space-y-4">
      <div
        v-for="question in filteredQuestions"
        :key="question.id"
        class="question-card"
      >
        <div class="flex items-start justify-between">
          <div class="flex-1">
            <div class="flex items-center space-x-2 mb-2">
              <a-tag :color="getCategoryColor(question.category)">
                {{ question.category }}
              </a-tag>
              <a-tag :color="getDifficultyColor(question.difficulty)">
                {{ getDifficultyText(question.difficulty) }}
              </a-tag>
            </div>
            <h3 class="text-lg font-semibold text-gray-900 dark:text-gray-100 mb-2">
              {{ question.title }}
            </h3>
            <div class="flex items-center space-x-4 text-sm text-gray-600 dark:text-gray-400">
              <span class="flex items-center">
                <ClockCircleOutlined class="mr-1" />
                最近复习: {{ question.lastReview }}
              </span>
              <span class="flex items-center">
                <CloseCircleOutlined class="mr-1 text-red-500" />
                错误 {{ question.errorCount }} 次
              </span>
            </div>
          </div>
          <div class="flex flex-col items-end space-y-3">
            <div class="mastery-badge" :class="getMasteryClass(question.mastery)">
              <div class="mastery-value">{{ question.mastery }}%</div>
              <div class="mastery-label">掌握度</div>
            </div>
            <a-button
              type="primary"
              shape="round"
              @click="reviewQuestion(question.id)"
            >
              <template #icon>
                <PlayCircleOutlined />
              </template>
              开始复习
            </a-button>
          </div>
        </div>
        <div class="mt-4">
          <a-progress
            :percent="question.mastery"
            :stroke-color="getMasteryColor(question.mastery)"
            :show-info="false"
          />
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <div v-if="filteredQuestions.length === 0" class="empty-state">
      <SmileOutlined class="text-6xl text-gray-300 dark:text-gray-600 mb-4" />
      <p class="text-gray-500 dark:text-gray-400">暂无需要强化的题目</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import {
  ThunderboltOutlined,
  ClockCircleOutlined,
  CloseCircleOutlined,
  PlayCircleOutlined,
  SmileOutlined,
} from '@ant-design/icons-vue'

const filterLevel = ref('all')
const filterCategory = ref('all')
const sortBy = ref('mastery')

const questions = ref([
  {
    id: 1,
    title: 'Java 中的多线程同步机制有哪些？',
    category: 'Java',
    difficulty: 'hard',
    mastery: 25,
    errorCount: 5,
    lastReview: '2天前',
  },
  {
    id: 2,
    title: 'Vue 3 Composition API 的优势是什么？',
    category: '前端',
    difficulty: 'medium',
    mastery: 45,
    errorCount: 3,
    lastReview: '1天前',
  },
  {
    id: 3,
    title: 'MySQL 索引优化的最佳实践',
    category: '数据库',
    difficulty: 'hard',
    mastery: 35,
    errorCount: 4,
    lastReview: '3天前',
  },
])

const filteredQuestions = computed(() => {
  return questions.value.filter(q => {
    if (filterLevel.value !== 'all') {
      const level = filterLevel.value
      if (level === 'low' && q.mastery > 30) return false
      if (level === 'medium' && (q.mastery <= 30 || q.mastery > 60)) return false
      if (level === 'high' && q.mastery <= 60) return false
    }
    return true
  })
})

const getCategoryColor = (category: string) => {
  const colors: Record<string, string> = {
    'Java': 'blue',
    '前端': 'purple',
    '数据库': 'green',
  }
  return colors[category] || 'default'
}

const getDifficultyColor = (difficulty: string) => {
  const colors: Record<string, string> = {
    'easy': 'success',
    'medium': 'warning',
    'hard': 'error',
  }
  return colors[difficulty] || 'default'
}

const getDifficultyText = (difficulty: string) => {
  const texts: Record<string, string> = {
    'easy': '简单',
    'medium': '中等',
    'hard': '困难',
  }
  return texts[difficulty] || difficulty
}

const getMasteryClass = (mastery: number) => {
  if (mastery < 30) return 'mastery-low'
  if (mastery < 60) return 'mastery-medium'
  return 'mastery-high'
}

const getMasteryColor = (mastery: number) => {
  if (mastery < 30) return '#ef4444'
  if (mastery < 60) return '#f59e0b'
  return '#10b981'
}

const reviewQuestion = (id: number) => {
  navigateTo(`/practice?question=${id}`)
}
</script>

<style scoped>
.header-card {
  @apply bg-gradient-to-br from-orange-50 to-red-50 dark:from-orange-900/20 dark:to-red-900/20;
  @apply rounded-2xl p-6 shadow-apple;
  @apply border border-orange-100 dark:border-orange-800;
  @apply transition-colors duration-300;
}

.filter-card {
  @apply bg-white dark:bg-gray-800 rounded-2xl p-6 shadow-apple;
  @apply border border-gray-100 dark:border-gray-700;
  @apply transition-colors duration-300;
}

.filter-label {
  @apply block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2;
}

.question-card {
  @apply bg-white dark:bg-gray-800 rounded-xl p-6 shadow-apple;
  @apply border border-gray-100 dark:border-gray-700;
  @apply transition-all duration-300 hover:shadow-apple-lg hover:-translate-y-1;
}

.mastery-badge {
  @apply rounded-xl px-4 py-3 text-center min-w-[100px];
  @apply transition-colors duration-300;
}

.mastery-low {
  @apply bg-red-50 dark:bg-red-900/30 border border-red-200 dark:border-red-800;
}

.mastery-medium {
  @apply bg-orange-50 dark:bg-orange-900/30 border border-orange-200 dark:border-orange-800;
}

.mastery-high {
  @apply bg-green-50 dark:bg-green-900/30 border border-green-200 dark:border-green-800;
}

.mastery-value {
  @apply text-2xl font-bold;
}

.mastery-low .mastery-value {
  @apply text-red-600 dark:text-red-400;
}

.mastery-medium .mastery-value {
  @apply text-orange-600 dark:text-orange-400;
}

.mastery-high .mastery-value {
  @apply text-green-600 dark:text-green-400;
}

.mastery-label {
  @apply text-xs text-gray-600 dark:text-gray-400 mt-1;
}

.empty-state {
  @apply flex flex-col items-center justify-center py-16;
}
</style>
