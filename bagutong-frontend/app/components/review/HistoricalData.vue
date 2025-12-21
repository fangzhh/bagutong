<template>
  <div class="historical-data">
    <!-- 头部 -->
    <div class="header-card mb-6">
      <div class="flex items-center space-x-3 mb-2">
        <DatabaseOutlined class="text-3xl text-cyan-600 dark:text-cyan-400" />
        <h2 class="text-2xl font-bold text-gray-900 dark:text-gray-100">历史数据</h2>
      </div>
      <p class="text-gray-600 dark:text-gray-400">
        全面的学习数据分析和统计
      </p>
    </div>

    <!-- 时间范围选择 -->
    <div class="filter-card mb-6">
      <div class="flex items-center justify-between">
        <a-radio-group v-model:value="timeRange" button-style="solid" size="large">
          <a-radio-button value="week">最近一周</a-radio-button>
          <a-radio-button value="month">最近一月</a-radio-button>
          <a-radio-button value="quarter">最近三月</a-radio-button>
          <a-radio-button value="year">最近一年</a-radio-button>
        </a-radio-group>
        <a-button size="large" shape="round">
          <template #icon>
            <DownloadOutlined />
          </template>
          导出数据
        </a-button>
      </div>
    </div>

    <!-- 数据概览 -->
    <div class="grid grid-cols-2 md:grid-cols-4 gap-4 mb-6">
      <div class="data-card">
        <div class="data-icon bg-blue-50 dark:bg-blue-900/30">
          <FileTextOutlined class="text-2xl text-blue-600 dark:text-blue-400" />
        </div>
        <div class="data-info">
          <div class="data-label">累计学习</div>
          <div class="data-value text-blue-600 dark:text-blue-400">{{ totalStudied }}</div>
          <div class="data-unit">题</div>
        </div>
      </div>
      <div class="data-card">
        <div class="data-icon bg-green-50 dark:bg-green-900/30">
          <ClockCircleOutlined class="text-2xl text-green-600 dark:text-green-400" />
        </div>
        <div class="data-info">
          <div class="data-label">学习时长</div>
          <div class="data-value text-green-600 dark:text-green-400">{{ totalHours }}</div>
          <div class="data-unit">小时</div>
        </div>
      </div>
      <div class="data-card">
        <div class="data-icon bg-purple-50 dark:bg-purple-900/30">
          <FireOutlined class="text-2xl text-purple-600 dark:text-purple-400" />
        </div>
        <div class="data-info">
          <div class="data-label">连续天数</div>
          <div class="data-value text-purple-600 dark:text-purple-400">{{ streakDays }}</div>
          <div class="data-unit">天</div>
        </div>
      </div>
      <div class="data-card">
        <div class="data-icon bg-orange-50 dark:bg-orange-900/30">
          <TrophyOutlined class="text-2xl text-orange-600 dark:text-orange-400" />
        </div>
        <div class="data-info">
          <div class="data-label">正确率</div>
          <div class="data-value text-orange-600 dark:text-orange-400">{{ accuracy }}</div>
          <div class="data-unit">%</div>
        </div>
      </div>
    </div>

    <!-- 详细统计表格 -->
    <div class="table-card mb-6">
      <h3 class="text-lg font-semibold text-gray-900 dark:text-gray-100 mb-4">
        每日学习统计
      </h3>
      <a-table
        :columns="columns"
        :data-source="dailyData"
        :pagination="{ pageSize: 10 }"
        :scroll="{ x: 800 }"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'accuracy'">
            <a-tag :color="getAccuracyColor(record.accuracy)">
              {{ record.accuracy }}%
            </a-tag>
          </template>
          <template v-if="column.key === 'trend'">
            <span :class="getTrendClass(record.trend)">
              <component :is="getTrendIcon(record.trend)" class="mr-1" />
              {{ record.trend > 0 ? '+' : '' }}{{ record.trend }}%
            </span>
          </template>
        </template>
      </a-table>
    </div>

    <!-- 学习热力图 -->
    <div class="heatmap-card">
      <h3 class="text-lg font-semibold text-gray-900 dark:text-gray-100 mb-4">
        学习活跃度热力图
      </h3>
      <div class="overflow-x-auto">
        <div class="heatmap-grid">
          <div
            v-for="day in heatmapData"
            :key="day.date"
            class="heatmap-cell"
            :class="getHeatmapClass(day.count)"
            :title="`${day.date}: ${day.count}题`"
          ></div>
        </div>
      </div>
      <div class="heatmap-legend mt-4">
        <span class="text-sm text-gray-600 dark:text-gray-400 mr-2">少</span>
        <div class="heatmap-cell heatmap-level-0"></div>
        <div class="heatmap-cell heatmap-level-1"></div>
        <div class="heatmap-cell heatmap-level-2"></div>
        <div class="heatmap-cell heatmap-level-3"></div>
        <div class="heatmap-cell heatmap-level-4"></div>
        <span class="text-sm text-gray-600 dark:text-gray-400 ml-2">多</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import {
  DatabaseOutlined,
  DownloadOutlined,
  FileTextOutlined,
  ClockCircleOutlined,
  FireOutlined,
  TrophyOutlined,
  ArrowUpOutlined,
  ArrowDownOutlined,
  MinusOutlined,
} from '@ant-design/icons-vue'

const timeRange = ref('month')
const totalStudied = ref(1250)
const totalHours = ref(86)
const streakDays = ref(28)
const accuracy = ref(82)

const columns = [
  { title: '日期', dataIndex: 'date', key: 'date', width: 120 },
  { title: '学习题数', dataIndex: 'count', key: 'count', width: 100 },
  { title: '学习时长', dataIndex: 'duration', key: 'duration', width: 100 },
  { title: '正确率', dataIndex: 'accuracy', key: 'accuracy', width: 100 },
  { title: '趋势', dataIndex: 'trend', key: 'trend', width: 100 },
]

const dailyData = ref([
  { date: '2024-12-21', count: 45, duration: '2.5h', accuracy: 85, trend: 5 },
  { date: '2024-12-20', count: 38, duration: '2h', accuracy: 80, trend: -3 },
  { date: '2024-12-19', count: 42, duration: '2.2h', accuracy: 83, trend: 2 },
  { date: '2024-12-18', count: 35, duration: '1.8h', accuracy: 81, trend: 0 },
  { date: '2024-12-17', count: 40, duration: '2.1h', accuracy: 84, trend: 4 },
])

const heatmapData = ref(
  Array.from({ length: 365 }, (_, i) => ({
    date: new Date(Date.now() - i * 24 * 60 * 60 * 1000).toISOString().split('T')[0],
    count: Math.floor(Math.random() * 50),
  }))
)

const getAccuracyColor = (accuracy: number) => {
  if (accuracy >= 90) return 'success'
  if (accuracy >= 80) return 'processing'
  if (accuracy >= 70) return 'warning'
  return 'error'
}

const getTrendClass = (trend: number) => {
  if (trend > 0) return 'text-green-600 dark:text-green-400'
  if (trend < 0) return 'text-red-600 dark:text-red-400'
  return 'text-gray-600 dark:text-gray-400'
}

const getTrendIcon = (trend: number) => {
  if (trend > 0) return ArrowUpOutlined
  if (trend < 0) return ArrowDownOutlined
  return MinusOutlined
}

const getHeatmapClass = (count: number) => {
  if (count === 0) return 'heatmap-level-0'
  if (count < 10) return 'heatmap-level-1'
  if (count < 20) return 'heatmap-level-2'
  if (count < 30) return 'heatmap-level-3'
  return 'heatmap-level-4'
}
</script>

<style scoped>
.header-card {
  @apply bg-gradient-to-br from-cyan-50 to-blue-50 dark:from-cyan-900/20 dark:to-blue-900/20;
  @apply rounded-2xl p-6 shadow-apple;
  @apply border border-cyan-100 dark:border-cyan-800;
  @apply transition-colors duration-300;
}

.filter-card {
  @apply bg-white dark:bg-gray-800 rounded-xl p-4 shadow-apple;
  @apply border border-gray-100 dark:border-gray-700;
  @apply transition-colors duration-300;
}

.data-card {
  @apply bg-white dark:bg-gray-800 rounded-xl p-4 shadow-apple;
  @apply border border-gray-100 dark:border-gray-700;
  @apply transition-all duration-300 hover:shadow-apple-lg hover:-translate-y-1;
  @apply flex items-center space-x-3;
}

.data-icon {
  @apply w-12 h-12 rounded-lg flex items-center justify-center flex-shrink-0;
}

.data-label {
  @apply text-xs text-gray-600 dark:text-gray-400;
}

.data-value {
  @apply text-2xl font-bold;
}

.data-unit {
  @apply text-xs text-gray-500 dark:text-gray-500;
}

.table-card {
  @apply bg-white dark:bg-gray-800 rounded-2xl p-6 shadow-apple;
  @apply border border-gray-100 dark:border-gray-700;
  @apply transition-colors duration-300;
}

.heatmap-card {
  @apply bg-white dark:bg-gray-800 rounded-2xl p-6 shadow-apple;
  @apply border border-gray-100 dark:border-gray-700;
  @apply transition-colors duration-300;
}

.heatmap-grid {
  display: grid;
  grid-template-columns: repeat(52, minmax(0, 1fr));
  gap: 0.25rem;
  min-width: 800px;
}

.heatmap-cell {
  @apply w-3 h-3 rounded-sm;
}

.heatmap-level-0 {
  @apply bg-gray-100 dark:bg-gray-700;
}

.heatmap-level-1 {
  @apply bg-blue-200 dark:bg-blue-900/40;
}

.heatmap-level-2 {
  @apply bg-blue-400 dark:bg-blue-700/60;
}

.heatmap-level-3 {
  @apply bg-blue-600 dark:bg-blue-600/80;
}

.heatmap-level-4 {
  @apply bg-blue-800 dark:bg-blue-500;
}

.heatmap-legend {
  @apply flex items-center justify-center space-x-1;
}
</style>
