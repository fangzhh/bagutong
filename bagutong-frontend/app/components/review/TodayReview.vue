<template>
  <div class="today-review">
    <!-- 统计卡片 -->
    <div class="grid grid-cols-1 md:grid-cols-3 gap-4 mb-6">
      <div class="stat-card">
        <div class="stat-icon bg-blue-50 dark:bg-blue-900/30">
          <CalendarOutlined class="text-2xl text-blue-600 dark:text-blue-400" />
        </div>
        <div class="stat-content">
          <div class="stat-label">今日待复习</div>
          <div class="stat-value text-blue-600 dark:text-blue-400">{{ todayCount }}</div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon bg-green-50 dark:bg-green-900/30">
          <CheckCircleOutlined class="text-2xl text-green-600 dark:text-green-400" />
        </div>
        <div class="stat-content">
          <div class="stat-label">已完成</div>
          <div class="stat-value text-green-600 dark:text-green-400">{{ completedCount }}</div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon bg-purple-50 dark:bg-purple-900/30">
          <FireOutlined class="text-2xl text-purple-600 dark:text-purple-400" />
        </div>
        <div class="stat-content">
          <div class="stat-label">连续学习</div>
          <div class="stat-value text-purple-600 dark:text-purple-400">{{ streakDays }} 天</div>
        </div>
      </div>
    </div>

    <!-- 开始复习按钮 -->
    <div class="action-card mb-6">
      <div class="flex items-center justify-between">
        <div>
          <h3 class="text-xl font-semibold text-gray-900 dark:text-gray-100 mb-1">
            准备好开始今天的复习了吗？
          </h3>
          <p class="text-gray-600 dark:text-gray-400 text-sm">
            根据遗忘曲线，今天有 {{ todayCount }} 道题目需要复习
          </p>
        </div>
        <a-button
          type="primary"
          size="large"
          shape="round"
          class="start-btn"
          :disabled="todayCount === 0"
          @click="startReview"
        >
          <template #icon>
            <PlayCircleOutlined />
          </template>
          开始复习
        </a-button>
      </div>
    </div>

    <!-- 复习时间节点 -->
    <div class="timeline-card">
      <h3 class="text-lg font-semibold text-gray-900 dark:text-gray-100 mb-4">
        今日复习计划
      </h3>
      <a-timeline>
        <a-timeline-item
          v-for="item in reviewTimeline"
          :key="item.id"
          :color="item.completed ? 'green' : 'blue'"
        >
          <template #dot>
            <CheckCircleOutlined v-if="item.completed" class="text-green-600" />
            <ClockCircleOutlined v-else class="text-blue-600" />
          </template>
          <div class="timeline-item">
            <div class="flex items-center justify-between mb-1">
              <span class="font-medium text-gray-900 dark:text-gray-100">{{ item.title }}</span>
              <a-tag :color="item.completed ? 'success' : 'processing'">
                {{ item.completed ? '已完成' : item.time }}
              </a-tag>
            </div>
            <div class="text-sm text-gray-600 dark:text-gray-400">
              {{ item.count }} 道题目 · {{ item.description }}
            </div>
          </div>
        </a-timeline-item>
      </a-timeline>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import {
  CalendarOutlined,
  CheckCircleOutlined,
  FireOutlined,
  PlayCircleOutlined,
  ClockCircleOutlined,
} from '@ant-design/icons-vue'
import { getTodayCards, type UserQuestionCardVO } from '~/api/memory'

const loading = ref(false)
const todayCards = ref<UserQuestionCardVO[]>([])
const todayCount = ref(0)
const completedCount = ref(0)
const streakDays = ref(0)

const reviewTimeline = ref([
  {
    id: 1,
    title: '第1次复习',
    time: '5分钟后',
    count: 12,
    description: '刚学习的内容',
    completed: true,
  },
  {
    id: 2,
    title: '第2次复习',
    time: '30分钟后',
    count: 8,
    description: '短期记忆巩固',
    completed: true,
  },
  {
    id: 3,
    title: '第3次复习',
    time: '12小时后',
    count: 15,
    description: '昨天学习的内容',
    completed: false,
  },
  {
    id: 4,
    title: '第4次复习',
    time: '1天后',
    count: 10,
    description: '前天学习的内容',
    completed: false,
  },
])

const loadTodayCards = async () => {
  loading.value = true
  try {
    const res = await getTodayCards()
    
    if (res.code === 0 && res.data) {
      todayCards.value = res.data
      todayCount.value = res.data.length
    } else {
      todayCards.value = []
      todayCount.value = 0
    }
  } catch (error: any) {
    console.error('加载今日待复习卡片失败:', error)
    todayCards.value = []
    todayCount.value = 0
  } finally {
    loading.value = false
  }
}

const startReview = () => {
  if (todayCount.value === 0) {
    message.info('今天没有需要复习的题目')
    return
  }
  
  navigateTo('/practice')
}

onMounted(() => {
  loadTodayCards()
})
</script>

<style scoped>
.stat-card {
  @apply bg-white dark:bg-gray-800 rounded-xl p-5 shadow-apple;
  @apply border border-gray-100 dark:border-gray-700;
  @apply transition-all duration-300 hover:shadow-apple-lg hover:-translate-y-1;
  @apply flex items-center space-x-4;
}

.stat-icon {
  @apply w-14 h-14 rounded-xl flex items-center justify-center flex-shrink-0;
  @apply transition-colors duration-300;
}

.stat-content {
  @apply flex-1;
}

.stat-label {
  @apply text-sm text-gray-600 dark:text-gray-400 mb-1;
}

.stat-value {
  @apply text-2xl font-bold;
}

.action-card {
  @apply bg-gradient-to-br from-blue-50 to-purple-50 dark:from-blue-900/20 dark:to-purple-900/20;
  @apply rounded-2xl p-6 shadow-apple;
  @apply border border-blue-100 dark:border-blue-800;
  @apply transition-colors duration-300;
}

.start-btn {
  @apply bg-gradient-to-r from-blue-500 to-purple-600 border-0 shadow-lg;
  @apply hover:shadow-xl hover:scale-105 transition-all duration-200;
}

.timeline-card {
  @apply bg-white dark:bg-gray-800 rounded-2xl p-6 shadow-apple;
  @apply border border-gray-100 dark:border-gray-700;
  @apply transition-colors duration-300;
}

.timeline-item {
  @apply py-1;
}

:deep(.ant-timeline-item-tail) {
  @apply border-l-2 border-gray-200 dark:border-gray-700;
}

.dark :deep(.ant-timeline-item-content) {
  @apply text-gray-300;
}
</style>
