<template>
  <div class="weakness-points-list space-y-4">
    <div
      v-for="point in points"
      :key="point.id"
      class="point-card"
      :class="getSeverityClass(point.severity)"
    >
      <div class="flex items-start justify-between">
        <div class="flex-1">
          <div class="flex items-center space-x-2 mb-2">
            <component
              :is="getSeverityIcon(point.severity)"
              :class="getSeverityIconClass(point.severity)"
              class="text-xl"
            />
            <h4 class="text-lg font-semibold text-gray-900 dark:text-gray-100">
              {{ point.title }}
            </h4>
          </div>
          <div class="grid grid-cols-2 md:grid-cols-4 gap-3 mb-3">
            <div class="metric-item">
              <div class="metric-label">掌握度</div>
              <div class="metric-value" :class="getMasteryColorClass(point.mastery)">
                {{ point.mastery }}%
              </div>
            </div>
            <div class="metric-item">
              <div class="metric-label">错误率</div>
              <div class="metric-value text-red-600 dark:text-red-400">
                {{ point.errorRate }}%
              </div>
            </div>
            <div class="metric-item">
              <div class="metric-label">复习次数</div>
              <div class="metric-value text-blue-600 dark:text-blue-400">
                {{ point.reviewCount }}
              </div>
            </div>
            <div class="metric-item">
              <div class="metric-label">最近错误</div>
              <div class="metric-value text-gray-600 dark:text-gray-400 text-sm">
                {{ point.lastError }}
              </div>
            </div>
          </div>
          <a-progress
            :percent="point.mastery"
            :stroke-color="getMasteryColor(point.mastery)"
            :show-info="false"
          />
        </div>
        <div class="ml-4">
          <a-button
            type="primary"
            shape="round"
            @click="startPractice(point.id)"
          >
            <template #icon>
              <ThunderboltOutlined />
            </template>
            强化训练
          </a-button>
        </div>
      </div>
    </div>

    <div v-if="points.length === 0" class="empty-state">
      <SmileOutlined class="text-6xl text-gray-300 dark:text-gray-600 mb-4" />
      <p class="text-gray-500 dark:text-gray-400">暂无薄弱知识点，继续保持！</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import {
  WarningOutlined,
  ExclamationCircleOutlined,
  InfoCircleOutlined,
  ThunderboltOutlined,
  SmileOutlined,
} from '@ant-design/icons-vue'

interface WeaknessPoint {
  id: number
  title: string
  category: string
  mastery: number
  errorRate: number
  reviewCount: number
  lastError: string
  severity: 'critical' | 'moderate' | 'mild'
}

defineProps<{
  points: WeaknessPoint[]
}>()

const getSeverityClass = (severity: string) => {
  const classes = {
    critical: 'severity-critical',
    moderate: 'severity-moderate',
    mild: 'severity-mild',
  }
  return classes[severity as keyof typeof classes] || ''
}

const getSeverityIcon = (severity: string) => {
  const icons = {
    critical: WarningOutlined,
    moderate: ExclamationCircleOutlined,
    mild: InfoCircleOutlined,
  }
  return icons[severity as keyof typeof icons] || InfoCircleOutlined
}

const getSeverityIconClass = (severity: string) => {
  const classes = {
    critical: 'text-red-600 dark:text-red-400',
    moderate: 'text-orange-600 dark:text-orange-400',
    mild: 'text-yellow-600 dark:text-yellow-400',
  }
  return classes[severity as keyof typeof classes] || ''
}

const getMasteryColorClass = (mastery: number) => {
  if (mastery < 30) return 'text-red-600 dark:text-red-400'
  if (mastery < 60) return 'text-orange-600 dark:text-orange-400'
  return 'text-yellow-600 dark:text-yellow-400'
}

const getMasteryColor = (mastery: number) => {
  if (mastery < 30) return '#ef4444'
  if (mastery < 60) return '#f59e0b'
  return '#eab308'
}

const startPractice = (id: number) => {
  navigateTo(`/practice?weakness=${id}`)
}
</script>

<style scoped>
.point-card {
  @apply bg-white dark:bg-gray-800 rounded-xl p-5 shadow-apple;
  @apply border-2 transition-all duration-300 hover:shadow-apple-lg;
}

.severity-critical {
  @apply border-red-200 dark:border-red-800 hover:border-red-300 dark:hover:border-red-700;
}

.severity-moderate {
  @apply border-orange-200 dark:border-orange-800 hover:border-orange-300 dark:hover:border-orange-700;
}

.severity-mild {
  @apply border-yellow-200 dark:border-yellow-800 hover:border-yellow-300 dark:hover:border-yellow-700;
}

.metric-item {
  @apply text-center;
}

.metric-label {
  @apply text-xs text-gray-500 dark:text-gray-400 mb-1;
}

.metric-value {
  @apply text-lg font-bold;
}

.empty-state {
  @apply flex flex-col items-center justify-center py-16;
}
</style>
