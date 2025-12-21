<template>
  <div class="study-progress">
    <!-- 头部 -->
    <div class="header-card mb-6">
      <div class="flex items-center space-x-3 mb-2">
        <RiseOutlined class="text-3xl text-purple-600 dark:text-purple-400" />
        <h2 class="text-2xl font-bold text-gray-900 dark:text-gray-100">背诵进度</h2>
      </div>
      <p class="text-gray-600 dark:text-gray-400">
        全面了解你的学习进度和成果
      </p>
    </div>

    <!-- 总体进度 -->
    <div class="grid grid-cols-1 md:grid-cols-2 gap-6 mb-6">
      <div class="progress-card">
        <h3 class="text-lg font-semibold text-gray-900 dark:text-gray-100 mb-4">
          总体进度
        </h3>
        <div class="flex items-center justify-center mb-4">
          <a-progress
            type="circle"
            :percent="overallProgress"
            :width="160"
            :stroke-width="12"
            :stroke-color="{
              '0%': '#8b5cf6',
              '100%': '#3b82f6',
            }"
          >
            <template #format="percent">
              <div class="text-center">
                <div class="text-3xl font-bold text-gray-900 dark:text-gray-100">{{ percent }}%</div>
                <div class="text-xs text-gray-500 dark:text-gray-400 mt-1">总进度</div>
              </div>
            </template>
          </a-progress>
        </div>
        <div class="grid grid-cols-3 gap-4 text-center">
          <div>
            <div class="text-2xl font-bold text-blue-600 dark:text-blue-400">{{ totalQuestions }}</div>
            <div class="text-xs text-gray-600 dark:text-gray-400">总题数</div>
          </div>
          <div>
            <div class="text-2xl font-bold text-green-600 dark:text-green-400">{{ completedQuestions }}</div>
            <div class="text-xs text-gray-600 dark:text-gray-400">已完成</div>
          </div>
          <div>
            <div class="text-2xl font-bold text-orange-600 dark:text-orange-400">{{ remainingQuestions }}</div>
            <div class="text-xs text-gray-600 dark:text-gray-400">待学习</div>
          </div>
        </div>
      </div>

      <div class="progress-card">
        <h3 class="text-lg font-semibold text-gray-900 dark:text-gray-100 mb-4">
          分类进度
        </h3>
        <div class="space-y-4">
          <div v-for="category in categoryProgress" :key="category.name">
            <div class="flex items-center justify-between mb-2">
              <span class="text-sm font-medium text-gray-700 dark:text-gray-300">
                {{ category.name }}
              </span>
              <span class="text-sm font-semibold" :style="{ color: category.color }">
                {{ category.completed }}/{{ category.total }}
              </span>
            </div>
            <a-progress
              :percent="Math.round((category.completed / category.total) * 100)"
              :stroke-color="category.color"
              :show-info="false"
            />
          </div>
        </div>
      </div>
    </div>

    <!-- 学习趋势 -->
    <div class="chart-card mb-6">
      <h3 class="text-lg font-semibold text-gray-900 dark:text-gray-100 mb-4">
        学习趋势（最近7天）
      </h3>
      <div class="h-64 flex items-end justify-between space-x-2">
        <div
          v-for="day in learningTrend"
          :key="day.date"
          class="flex-1 flex flex-col items-center"
        >
          <div class="w-full bg-gradient-to-t from-blue-500 to-purple-500 rounded-t-lg transition-all duration-300 hover:opacity-80"
               :style="{ height: (day.count / maxDailyCount * 100) + '%' }"
          ></div>
          <div class="mt-2 text-xs text-gray-600 dark:text-gray-400">{{ day.label }}</div>
          <div class="text-sm font-semibold text-gray-900 dark:text-gray-100">{{ day.count }}</div>
        </div>
      </div>
    </div>

    <!-- 掌握度分布 -->
    <div class="distribution-card">
      <h3 class="text-lg font-semibold text-gray-900 dark:text-gray-100 mb-4">
        掌握度分布
      </h3>
      <div class="grid grid-cols-1 md:grid-cols-4 gap-4">
        <div class="mastery-level-card mastery-expert">
          <div class="mastery-level-icon">
            <TrophyOutlined class="text-3xl" />
          </div>
          <div class="mastery-level-info">
            <div class="mastery-level-label">精通</div>
            <div class="mastery-level-value">{{ masteryDistribution.expert }}</div>
            <div class="mastery-level-desc">90-100%</div>
          </div>
        </div>
        <div class="mastery-level-card mastery-good">
          <div class="mastery-level-icon">
            <CheckCircleOutlined class="text-3xl" />
          </div>
          <div class="mastery-level-info">
            <div class="mastery-level-label">良好</div>
            <div class="mastery-level-value">{{ masteryDistribution.good }}</div>
            <div class="mastery-level-desc">60-90%</div>
          </div>
        </div>
        <div class="mastery-level-card mastery-fair">
          <div class="mastery-level-icon">
            <QuestionCircleOutlined class="text-3xl" />
          </div>
          <div class="mastery-level-info">
            <div class="mastery-level-label">一般</div>
            <div class="mastery-level-value">{{ masteryDistribution.fair }}</div>
            <div class="mastery-level-desc">30-60%</div>
          </div>
        </div>
        <div class="mastery-level-card mastery-weak">
          <div class="mastery-level-icon">
            <CloseCircleOutlined class="text-3xl" />
          </div>
          <div class="mastery-level-info">
            <div class="mastery-level-label">薄弱</div>
            <div class="mastery-level-value">{{ masteryDistribution.weak }}</div>
            <div class="mastery-level-desc">0-30%</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import {
  RiseOutlined,
  TrophyOutlined,
  CheckCircleOutlined,
  QuestionCircleOutlined,
  CloseCircleOutlined,
} from '@ant-design/icons-vue'

const overallProgress = ref(68)
const totalQuestions = ref(500)
const completedQuestions = ref(340)
const remainingQuestions = computed(() => totalQuestions.value - completedQuestions.value)

const categoryProgress = ref([
  { name: 'Java', total: 200, completed: 145, color: '#3b82f6' },
  { name: '前端', total: 150, completed: 98, color: '#8b5cf6' },
  { name: '数据库', total: 100, completed: 67, color: '#10b981' },
  { name: '算法', total: 50, completed: 30, color: '#f59e0b' },
])

const learningTrend = ref([
  { date: '12-15', label: '周一', count: 25 },
  { date: '12-16', label: '周二', count: 32 },
  { date: '12-17', label: '周三', count: 28 },
  { date: '12-18', label: '周四', count: 35 },
  { date: '12-19', label: '周五', count: 30 },
  { date: '12-20', label: '周六', count: 42 },
  { date: '12-21', label: '周日', count: 38 },
])

const maxDailyCount = computed(() => Math.max(...learningTrend.value.map(d => d.count)))

const masteryDistribution = ref({
  expert: 156,
  good: 98,
  fair: 56,
  weak: 30,
})
</script>

<style scoped>
.header-card {
  @apply bg-gradient-to-br from-purple-50 to-pink-50 dark:from-purple-900/20 dark:to-pink-900/20;
  @apply rounded-2xl p-6 shadow-apple;
  @apply border border-purple-100 dark:border-purple-800;
  @apply transition-colors duration-300;
}

.progress-card {
  @apply bg-white dark:bg-gray-800 rounded-2xl p-6 shadow-apple;
  @apply border border-gray-100 dark:border-gray-700;
  @apply transition-colors duration-300;
}

.chart-card {
  @apply bg-white dark:bg-gray-800 rounded-2xl p-6 shadow-apple;
  @apply border border-gray-100 dark:border-gray-700;
  @apply transition-colors duration-300;
}

.distribution-card {
  @apply bg-white dark:bg-gray-800 rounded-2xl p-6 shadow-apple;
  @apply border border-gray-100 dark:border-gray-700;
  @apply transition-colors duration-300;
}

.mastery-level-card {
  @apply rounded-xl p-5 text-center;
  @apply transition-all duration-300 hover:shadow-lg hover:-translate-y-1;
}

.mastery-expert {
  @apply bg-gradient-to-br from-green-50 to-emerald-50 dark:from-green-900/20 dark:to-emerald-900/20;
  @apply border border-green-200 dark:border-green-800;
}

.mastery-expert .mastery-level-icon {
  @apply text-green-600 dark:text-green-400;
}

.mastery-good {
  @apply bg-gradient-to-br from-blue-50 to-cyan-50 dark:from-blue-900/20 dark:to-cyan-900/20;
  @apply border border-blue-200 dark:border-blue-800;
}

.mastery-good .mastery-level-icon {
  @apply text-blue-600 dark:text-blue-400;
}

.mastery-fair {
  @apply bg-gradient-to-br from-orange-50 to-yellow-50 dark:from-orange-900/20 dark:to-yellow-900/20;
  @apply border border-orange-200 dark:border-orange-800;
}

.mastery-fair .mastery-level-icon {
  @apply text-orange-600 dark:text-orange-400;
}

.mastery-weak {
  @apply bg-gradient-to-br from-red-50 to-pink-50 dark:from-red-900/20 dark:to-pink-900/20;
  @apply border border-red-200 dark:border-red-800;
}

.mastery-weak .mastery-level-icon {
  @apply text-red-600 dark:text-red-400;
}

.mastery-level-label {
  @apply text-sm text-gray-600 dark:text-gray-400 mb-1;
}

.mastery-level-value {
  @apply text-3xl font-bold text-gray-900 dark:text-gray-100 mb-1;
}

.mastery-level-desc {
  @apply text-xs text-gray-500 dark:text-gray-500;
}
</style>
