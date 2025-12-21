<template>
  <div class="mastered-list">
    <!-- 头部统计 -->
    <div class="header-card mb-6">
      <div class="flex items-center justify-between">
        <div>
          <div class="flex items-center space-x-3 mb-2">
            <TrophyOutlined class="text-3xl text-green-600 dark:text-green-400" />
            <h2 class="text-2xl font-bold text-gray-900 dark:text-gray-100">已掌握清单</h2>
          </div>
          <p class="text-gray-600 dark:text-gray-400">
            恭喜！你已经掌握了 {{ masteredCount }} 道题目
          </p>
        </div>
        <div class="achievement-badge">
          <div class="achievement-value">90%</div>
          <div class="achievement-label">记忆提取率</div>
        </div>
      </div>
    </div>

    <!-- 分类统计 -->
    <div class="grid grid-cols-1 md:grid-cols-4 gap-4 mb-6">
      <div
        v-for="category in categoryStats"
        :key="category.name"
        class="category-card"
      >
        <div class="category-icon" :style="{ backgroundColor: category.color + '20' }">
          <component :is="category.icon" :style="{ color: category.color }" class="text-2xl" />
        </div>
        <div class="category-info">
          <div class="category-name">{{ category.name }}</div>
          <div class="category-count">{{ category.count }} 题</div>
        </div>
      </div>
    </div>

    <!-- 题目列表 -->
    <div class="list-card">
      <div class="flex items-center justify-between mb-4">
        <h3 class="text-lg font-semibold text-gray-900 dark:text-gray-100">
          已掌握题目列表
        </h3>
        <a-input-search
          v-model:value="searchKeyword"
          placeholder="搜索题目..."
          style="width: 300px"
          size="large"
        />
      </div>

      <div class="space-y-3">
        <div
          v-for="question in filteredMasteredQuestions"
          :key="question.id"
          class="mastered-item"
        >
          <div class="flex items-center justify-between">
            <div class="flex items-center space-x-4 flex-1">
              <CheckCircleOutlined class="text-2xl text-green-600 dark:text-green-400" />
              <div class="flex-1">
                <div class="flex items-center space-x-2 mb-1">
                  <h4 class="text-base font-medium text-gray-900 dark:text-gray-100">
                    {{ question.title }}
                  </h4>
                  <a-tag :color="getCategoryColor(question.category)" size="small">
                    {{ question.category }}
                  </a-tag>
                </div>
                <div class="flex items-center space-x-4 text-sm text-gray-600 dark:text-gray-400">
                  <span class="flex items-center">
                    <CalendarOutlined class="mr-1" />
                    掌握于: {{ question.masteredDate }}
                  </span>
                  <span class="flex items-center">
                    <SyncOutlined class="mr-1" />
                    复习 {{ question.reviewCount }} 次
                  </span>
                  <span class="flex items-center">
                    <ClockCircleOutlined class="mr-1" />
                    耗时 {{ question.timeSpent }}
                  </span>
                </div>
              </div>
            </div>
            <div class="flex items-center space-x-2">
              <a-tag color="success">{{ question.mastery }}%</a-tag>
              <a-button type="text" size="small" @click="reviewAgain(question.id)">
                再次复习
              </a-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 分页 -->
      <div class="mt-6 flex justify-center">
        <a-pagination
          v-model:current="currentPage"
          :total="masteredQuestions.length"
          :page-size="10"
          show-size-changer
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import {
  TrophyOutlined,
  CheckCircleOutlined,
  CalendarOutlined,
  SyncOutlined,
  ClockCircleOutlined,
  CodeOutlined,
  GlobalOutlined,
  DatabaseOutlined,
  CloudOutlined,
} from '@ant-design/icons-vue'

const searchKeyword = ref('')
const currentPage = ref(1)
const masteredCount = ref(156)

const categoryStats = ref([
  { name: 'Java', count: 68, color: '#3b82f6', icon: CodeOutlined },
  { name: '前端', count: 52, color: '#8b5cf6', icon: GlobalOutlined },
  { name: '数据库', count: 24, color: '#10b981', icon: DatabaseOutlined },
  { name: '其他', count: 12, color: '#f59e0b', icon: CloudOutlined },
])

const masteredQuestions = ref([
  {
    id: 1,
    title: 'Java 中 HashMap 的实现原理',
    category: 'Java',
    mastery: 95,
    masteredDate: '2024-12-15',
    reviewCount: 8,
    timeSpent: '2小时',
  },
  {
    id: 2,
    title: 'React Hooks 的使用场景和注意事项',
    category: '前端',
    mastery: 92,
    masteredDate: '2024-12-14',
    reviewCount: 6,
    timeSpent: '1.5小时',
  },
  {
    id: 3,
    title: 'MySQL 索引的数据结构',
    category: '数据库',
    mastery: 90,
    masteredDate: '2024-12-13',
    reviewCount: 7,
    timeSpent: '2.5小时',
  },
])

const filteredMasteredQuestions = computed(() => {
  if (!searchKeyword.value) return masteredQuestions.value
  return masteredQuestions.value.filter(q =>
    q.title.toLowerCase().includes(searchKeyword.value.toLowerCase())
  )
})

const getCategoryColor = (category: string) => {
  const colors: Record<string, string> = {
    'Java': 'blue',
    '前端': 'purple',
    '数据库': 'green',
  }
  return colors[category] || 'default'
}

const reviewAgain = (id: number) => {
  navigateTo(`/practice?question=${id}`)
}
</script>

<style scoped>
.header-card {
  @apply bg-gradient-to-br from-green-50 to-emerald-50 dark:from-green-900/20 dark:to-emerald-900/20;
  @apply rounded-2xl p-6 shadow-apple;
  @apply border border-green-100 dark:border-green-800;
  @apply transition-colors duration-300;
}

.achievement-badge {
  @apply bg-white dark:bg-gray-800 rounded-xl px-6 py-4 text-center;
  @apply border-2 border-green-200 dark:border-green-700;
  @apply shadow-lg;
}

.achievement-value {
  @apply text-3xl font-bold text-green-600 dark:text-green-400;
}

.achievement-label {
  @apply text-sm text-gray-600 dark:text-gray-400 mt-1;
}

.category-card {
  @apply bg-white dark:bg-gray-800 rounded-xl p-4 shadow-apple;
  @apply border border-gray-100 dark:border-gray-700;
  @apply transition-all duration-300 hover:shadow-apple-lg hover:-translate-y-1;
  @apply flex items-center space-x-3;
}

.category-icon {
  @apply w-12 h-12 rounded-lg flex items-center justify-center;
}

.category-info {
  @apply flex-1;
}

.category-name {
  @apply text-sm font-medium text-gray-700 dark:text-gray-300;
}

.category-count {
  @apply text-lg font-bold text-gray-900 dark:text-gray-100;
}

.list-card {
  @apply bg-white dark:bg-gray-800 rounded-2xl p-6 shadow-apple;
  @apply border border-gray-100 dark:border-gray-700;
  @apply transition-colors duration-300;
}

.mastered-item {
  @apply p-4 rounded-lg;
  @apply border border-gray-100 dark:border-gray-700;
  @apply transition-all duration-200 hover:bg-gray-50 dark:hover:bg-gray-700/50;
}
</style>
