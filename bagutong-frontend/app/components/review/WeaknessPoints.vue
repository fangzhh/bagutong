<template>
  <div class="weakness-points">
    <!-- 头部 -->
    <div class="header-card mb-6">
      <div class="flex items-center space-x-3 mb-2">
        <AlertOutlined class="text-3xl text-red-600 dark:text-red-400" />
        <h2 class="text-2xl font-bold text-gray-900 dark:text-gray-100">薄弱知识点</h2>
      </div>
      <p class="text-gray-600 dark:text-gray-400">
        识别并攻克你的薄弱环节，针对性提升
      </p>
    </div>

    <!-- 薄弱点概览 -->
    <div class="grid grid-cols-1 md:grid-cols-3 gap-4 mb-6">
      <div class="overview-card card-critical">
        <div class="overview-icon">
          <WarningOutlined class="text-3xl text-red-600 dark:text-red-400" />
        </div>
        <div class="overview-info">
          <div class="overview-label">严重薄弱</div>
          <div class="overview-value text-red-600 dark:text-red-400">{{ criticalCount }}</div>
          <div class="overview-desc">掌握度 &lt; 30%</div>
        </div>
      </div>
      <div class="overview-card card-moderate">
        <div class="overview-icon">
          <ExclamationCircleOutlined class="text-3xl text-orange-600 dark:text-orange-400" />
        </div>
        <div class="overview-info">
          <div class="overview-label">中度薄弱</div>
          <div class="overview-value text-orange-600 dark:text-orange-400">{{ moderateCount }}</div>
          <div class="overview-desc">掌握度 30-60%</div>
        </div>
      </div>
      <div class="overview-card card-mild">
        <div class="overview-icon">
          <InfoCircleOutlined class="text-3xl text-yellow-600 dark:text-yellow-400" />
        </div>
        <div class="overview-info">
          <div class="overview-label">轻度薄弱</div>
          <div class="overview-value text-yellow-600 dark:text-yellow-400">{{ mildCount }}</div>
          <div class="overview-desc">掌握度 60-80%</div>
        </div>
      </div>
    </div>

    <!-- 知识点分类 -->
    <div class="category-tabs-card mb-6">
      <a-tabs v-model:activeKey="activeCategory" size="large">
        <a-tab-pane key="all" tab="全部">
          <WeaknessPointsList :points="allWeaknessPoints" />
        </a-tab-pane>
        <a-tab-pane key="java" tab="Java">
          <WeaknessPointsList :points="javaWeaknessPoints" />
        </a-tab-pane>
        <a-tab-pane key="frontend" tab="前端">
          <WeaknessPointsList :points="frontendWeaknessPoints" />
        </a-tab-pane>
        <a-tab-pane key="database" tab="数据库">
          <WeaknessPointsList :points="databaseWeaknessPoints" />
        </a-tab-pane>
      </a-tabs>
    </div>

    <!-- 改进建议 -->
    <div class="suggestions-card">
      <h3 class="text-lg font-semibold text-gray-900 dark:text-gray-100 mb-4">
        <BulbOutlined class="mr-2 text-yellow-600 dark:text-yellow-400" />
        改进建议
      </h3>
      <div class="space-y-3">
        <div
          v-for="suggestion in suggestions"
          :key="suggestion.id"
          class="suggestion-item"
        >
          <div class="flex items-start space-x-3">
            <div class="suggestion-number">{{ suggestion.id }}</div>
            <div class="flex-1">
              <h4 class="font-semibold text-gray-900 dark:text-gray-100 mb-1">
                {{ suggestion.title }}
              </h4>
              <p class="text-sm text-gray-600 dark:text-gray-400">
                {{ suggestion.description }}
              </p>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import {
  AlertOutlined,
  WarningOutlined,
  ExclamationCircleOutlined,
  InfoCircleOutlined,
  BulbOutlined,
} from '@ant-design/icons-vue'

const activeCategory = ref('all')
const criticalCount = ref(12)
const moderateCount = ref(28)
const mildCount = ref(35)

const weaknessPoints = ref([
  {
    id: 1,
    title: 'Java 多线程并发控制',
    category: 'java',
    mastery: 25,
    errorRate: 65,
    reviewCount: 8,
    lastError: '2天前',
    severity: 'critical',
  },
  {
    id: 2,
    title: 'Vue 3 响应式原理',
    category: 'frontend',
    mastery: 45,
    errorRate: 48,
    reviewCount: 6,
    lastError: '1天前',
    severity: 'moderate',
  },
  {
    id: 3,
    title: 'MySQL 事务隔离级别',
    category: 'database',
    mastery: 35,
    errorRate: 55,
    reviewCount: 7,
    lastError: '3天前',
    severity: 'moderate',
  },
  {
    id: 4,
    title: 'React Hooks 使用规则',
    category: 'frontend',
    mastery: 68,
    errorRate: 32,
    reviewCount: 5,
    lastError: '5天前',
    severity: 'mild',
  },
])

const allWeaknessPoints = computed(() => weaknessPoints.value)
const javaWeaknessPoints = computed(() => weaknessPoints.value.filter(p => p.category === 'java'))
const frontendWeaknessPoints = computed(() => weaknessPoints.value.filter(p => p.category === 'frontend'))
const databaseWeaknessPoints = computed(() => weaknessPoints.value.filter(p => p.category === 'database'))

const suggestions = ref([
  {
    id: 1,
    title: '增加复习频率',
    description: '对于掌握度低于30%的知识点，建议每天复习一次，直到掌握度提升到60%以上',
  },
  {
    id: 2,
    title: '深度学习',
    description: '不要只记答案，要理解背后的原理。建议查看相关文档和实践案例',
  },
  {
    id: 3,
    title: '关联学习',
    description: '将薄弱知识点与已掌握的知识点建立联系，形成知识网络',
  },
  {
    id: 4,
    title: '实践应用',
    description: '通过实际项目或练习题来巩固薄弱知识点，理论结合实践',
  },
])
</script>

<style scoped>
.header-card {
  @apply bg-gradient-to-br from-red-50 to-orange-50 dark:from-red-900/20 dark:to-orange-900/20;
  @apply rounded-2xl p-6 shadow-apple;
  @apply border border-red-100 dark:border-red-800;
  @apply transition-colors duration-300;
}

.overview-card {
  @apply rounded-xl p-5 shadow-apple;
  @apply transition-all duration-300 hover:shadow-apple-lg hover:-translate-y-1;
  @apply flex items-center space-x-4;
}

.card-critical {
  @apply bg-red-50 dark:bg-red-900/20 border-2 border-red-200 dark:border-red-800;
}

.card-moderate {
  @apply bg-orange-50 dark:bg-orange-900/20 border-2 border-orange-200 dark:border-orange-800;
}

.card-mild {
  @apply bg-yellow-50 dark:bg-yellow-900/20 border-2 border-yellow-200 dark:border-yellow-800;
}

.overview-icon {
  @apply w-16 h-16 rounded-xl bg-white dark:bg-gray-800 flex items-center justify-center;
  @apply shadow-md;
}

.overview-label {
  @apply text-sm text-gray-600 dark:text-gray-400 mb-1;
}

.overview-value {
  @apply text-3xl font-bold mb-1;
}

.overview-desc {
  @apply text-xs text-gray-500 dark:text-gray-500;
}

.category-tabs-card {
  @apply bg-white dark:bg-gray-800 rounded-2xl p-6 shadow-apple;
  @apply border border-gray-100 dark:border-gray-700;
  @apply transition-colors duration-300;
}

.suggestions-card {
  @apply bg-gradient-to-br from-yellow-50 to-amber-50 dark:from-yellow-900/20 dark:to-amber-900/20;
  @apply rounded-2xl p-6 shadow-apple;
  @apply border border-yellow-200 dark:border-yellow-800;
  @apply transition-colors duration-300;
}

.suggestion-item {
  @apply bg-white dark:bg-gray-800 rounded-lg p-4;
  @apply border border-yellow-100 dark:border-yellow-900;
}

.suggestion-number {
  @apply w-8 h-8 rounded-full bg-gradient-to-br from-yellow-400 to-orange-500;
  @apply flex items-center justify-center text-white font-bold text-sm flex-shrink-0;
}
</style>
