<template>
  <div class="review-history">
    <!-- 头部 -->
    <div class="header-card mb-6">
      <div class="flex items-center space-x-3 mb-2">
        <HistoryOutlined class="text-3xl text-blue-600 dark:text-blue-400" />
        <h2 class="text-2xl font-bold text-gray-900 dark:text-gray-100">复习记录</h2>
      </div>
      <p class="text-gray-600 dark:text-gray-400">
        查看你的学习轨迹和复习历史
      </p>
    </div>

    <!-- 日期筛选 -->
    <div class="filter-card mb-6">
      <a-range-picker
        v-model:value="dateRange"
        size="large"
        class="w-full md:w-auto"
        :placeholder="['开始日期', '结束日期']"
      />
    </div>

    <!-- 时间轴 -->
    <div class="timeline-card">
      <a-timeline mode="left">
        <a-timeline-item
          v-for="record in reviewRecords"
          :key="record.id"
          :color="record.type === 'success' ? 'green' : 'blue'"
        >
          <template #label>
            <span class="text-sm text-gray-600 dark:text-gray-400">{{ record.time }}</span>
          </template>
          <div class="timeline-content">
            <div class="flex items-start justify-between mb-2">
              <h4 class="text-base font-semibold text-gray-900 dark:text-gray-100">
                {{ record.title }}
              </h4>
              <a-tag :color="record.type === 'success' ? 'success' : 'processing'">
                {{ record.type === 'success' ? '已完成' : '进行中' }}
              </a-tag>
            </div>
            <div class="space-y-2">
              <div class="flex items-center space-x-4 text-sm text-gray-600 dark:text-gray-400">
                <span class="flex items-center">
                  <FileTextOutlined class="mr-1" />
                  {{ record.questionCount }} 道题
                </span>
                <span class="flex items-center">
                  <CheckCircleOutlined class="mr-1 text-green-600" />
                  正确 {{ record.correctCount }}
                </span>
                <span class="flex items-center">
                  <CloseCircleOutlined class="mr-1 text-red-600" />
                  错误 {{ record.errorCount }}
                </span>
                <span class="flex items-center">
                  <ClockCircleOutlined class="mr-1" />
                  {{ record.duration }}
                </span>
              </div>
              <a-progress
                :percent="Math.round((record.correctCount / record.questionCount) * 100)"
                :stroke-color="{
                  '0%': '#108ee9',
                  '100%': '#87d068',
                }"
                size="small"
              />
            </div>
          </div>
        </a-timeline-item>
      </a-timeline>

      <!-- 加载更多 -->
      <div class="text-center mt-6">
        <a-button size="large" shape="round">
          加载更多
        </a-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import {
  HistoryOutlined,
  FileTextOutlined,
  CheckCircleOutlined,
  CloseCircleOutlined,
  ClockCircleOutlined,
} from '@ant-design/icons-vue'

const dateRange = ref()

const reviewRecords = ref([
  {
    id: 1,
    title: '今日复习 - 第3轮',
    time: '2024-12-21 14:30',
    questionCount: 15,
    correctCount: 13,
    errorCount: 2,
    duration: '45分钟',
    type: 'success',
  },
  {
    id: 2,
    title: '强化训练 - Java多线程',
    time: '2024-12-21 10:15',
    questionCount: 20,
    correctCount: 16,
    errorCount: 4,
    duration: '1小时',
    type: 'success',
  },
  {
    id: 3,
    title: '今日复习 - 第2轮',
    time: '2024-12-20 16:20',
    questionCount: 12,
    correctCount: 11,
    errorCount: 1,
    duration: '30分钟',
    type: 'success',
  },
  {
    id: 4,
    title: '新题学习 - 前端框架',
    time: '2024-12-20 09:00',
    questionCount: 25,
    correctCount: 18,
    errorCount: 7,
    duration: '1.5小时',
    type: 'success',
  },
])
</script>

<style scoped>
.header-card {
  @apply bg-gradient-to-br from-blue-50 to-indigo-50 dark:from-blue-900/20 dark:to-indigo-900/20;
  @apply rounded-2xl p-6 shadow-apple;
  @apply border border-blue-100 dark:border-blue-800;
  @apply transition-colors duration-300;
}

.filter-card {
  @apply bg-white dark:bg-gray-800 rounded-xl p-4 shadow-apple;
  @apply border border-gray-100 dark:border-gray-700;
  @apply transition-colors duration-300;
}

.timeline-card {
  @apply bg-white dark:bg-gray-800 rounded-2xl p-6 shadow-apple;
  @apply border border-gray-100 dark:border-gray-700;
  @apply transition-colors duration-300;
}

.timeline-content {
  @apply bg-gray-50 dark:bg-gray-700/50 rounded-lg p-4;
  @apply border border-gray-100 dark:border-gray-600;
}

:deep(.ant-timeline-item-tail) {
  @apply border-l-2 border-gray-200 dark:border-gray-700;
}
</style>
