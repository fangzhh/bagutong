<template>
  <div class="review-page min-h-screen bg-gray-50 dark:bg-gray-900 transition-colors duration-300">
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <!-- 页面标题 -->
      <div class="mb-8">
        <h1 class="text-4xl font-bold text-gray-900 dark:text-gray-100 mb-2 transition-colors duration-300">
          智能复习
        </h1>
        <p class="text-gray-600 dark:text-gray-400 transition-colors duration-300">
          基于艾宾浩斯遗忘曲线的科学复习系统
        </p>
      </div>

      <!-- 主要内容区域 -->
      <div class="grid grid-cols-1 lg:grid-cols-4 gap-6">
        <!-- 左侧菜单 -->
        <div class="lg:col-span-1">
          <div class="bg-white dark:bg-gray-800 rounded-2xl shadow-apple p-4 sticky top-24 transition-colors duration-300">
            <a-menu
              v-model:selectedKeys="selectedKeys"
              mode="inline"
              class="review-menu border-0"
              @select="handleMenuSelect"
            >
              <!-- 智能复习 -->
              <a-sub-menu key="smart-review">
                <template #icon>
                  <BulbOutlined />
                </template>
                <template #title>智能复习</template>
                <a-menu-item key="memory">
                  <template #icon>
                    <HeartOutlined />
                  </template>
                  记忆规划
                </a-menu-item>
                <a-menu-item key="today">
                  <template #icon>
                    <CalendarOutlined />
                  </template>
                  今日待背
                </a-menu-item>
                <a-menu-item key="strengthen">
                  <template #icon>
                    <ThunderboltOutlined />
                  </template>
                  强化巩固
                </a-menu-item>
                <a-menu-item key="mastered">
                  <template #icon>
                    <CheckCircleOutlined />
                  </template>
                  已掌握清单
                  <a-tag color="blue" class="ml-2" size="small">90%</a-tag>
                </a-menu-item>
                <a-menu-item key="history">
                  <template #icon>
                    <HistoryOutlined />
                  </template>
                  复习记录
                </a-menu-item>
              </a-sub-menu>

              <!-- 学习统计 -->
              <a-sub-menu key="statistics">
                <template #icon>
                  <BarChartOutlined />
                </template>
                <template #title>学习统计</template>
                <a-menu-item key="progress">
                  <template #icon>
                    <RiseOutlined />
                  </template>
                  背诵进度
                </a-menu-item>
                <a-menu-item key="curve">
                  <template #icon>
                    <LineChartOutlined />
                  </template>
                  记忆曲线
                </a-menu-item>
                <a-menu-item key="weakness">
                  <template #icon>
                    <AlertOutlined />
                  </template>
                  薄弱知识点
                </a-menu-item>
                <a-menu-item key="data">
                  <template #icon>
                    <DatabaseOutlined />
                  </template>
                  历史数据
                </a-menu-item>
              </a-sub-menu>
            </a-menu>
          </div>
        </div>

        <!-- 右侧内容区域 -->
        <div class="lg:col-span-3">
          <!-- 记忆清单管理 -->
          <div v-if="currentView === 'memory'" class="space-y-6">
            <MemoryManagement />
          </div>

          <!-- 今日待背 -->
          <div v-else-if="currentView === 'today'" class="space-y-6">
            <TodayReview />
          </div>

          <!-- 强化巩固 -->
          <div v-else-if="currentView === 'strengthen'" class="space-y-6">
            <StrengthenReview />
          </div>

          <!-- 已掌握清单 -->
          <div v-else-if="currentView === 'mastered'" class="space-y-6">
            <MasteredList />
          </div>

          <!-- 复习记录 -->
          <div v-else-if="currentView === 'history'" class="space-y-6">
            <ReviewHistory />
          </div>

          <!-- 背诵进度 -->
          <div v-else-if="currentView === 'progress'" class="space-y-6">
            <StudyProgress />
          </div>

          <!-- 记忆曲线 -->
          <div v-else-if="currentView === 'curve'" class="space-y-6">
            <MemoryCurve />
          </div>

          <!-- 薄弱知识点 -->
          <div v-else-if="currentView === 'weakness'" class="space-y-6">
            <WeaknessPoints />
          </div>

          <!-- 历史数据 -->
          <div v-else-if="currentView === 'data'" class="space-y-6">
            <HistoricalData />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import {
  BulbOutlined,
  CalendarOutlined,
  ThunderboltOutlined,
  CheckCircleOutlined,
  HistoryOutlined,
  BarChartOutlined,
  RiseOutlined,
  LineChartOutlined,
  AlertOutlined,
  DatabaseOutlined,
  HeartOutlined,
} from '@ant-design/icons-vue'
import MemoryManagement from '~/components/review/MemoryManagement.vue'
import TodayReview from '~/components/review/TodayReview.vue'
import StrengthenReview from '~/components/review/StrengthenReview.vue'
import MasteredList from '~/components/review/MasteredList.vue'
import ReviewHistory from '~/components/review/ReviewHistory.vue'
import StudyProgress from '~/components/review/StudyProgress.vue'
import MemoryCurve from '~/components/review/MemoryCurve.vue'
import WeaknessPoints from '~/components/review/WeaknessPoints.vue'
import HistoricalData from '~/components/review/HistoricalData.vue'

const selectedKeys = ref(['today'])
const currentView = ref('today')

const handleMenuSelect = ({ key }: { key: string }) => {
  currentView.value = key
}
</script>

<style scoped>
.review-menu :deep(.ant-menu-item),
.review-menu :deep(.ant-menu-submenu-title) {
  @apply rounded-lg mb-1 transition-all duration-200;
}

.review-menu :deep(.ant-menu-item-selected) {
  @apply bg-blue-50 dark:bg-blue-900/30;
}

.review-menu :deep(.ant-menu-item:hover),
.review-menu :deep(.ant-menu-submenu-title:hover) {
  @apply bg-gray-50 dark:bg-gray-700;
}

.dark .review-menu :deep(.ant-menu-item),
.dark .review-menu :deep(.ant-menu-submenu-title),
.dark .review-menu :deep(.ant-menu-sub) {
  @apply text-gray-300;
}

.dark .review-menu :deep(.ant-menu-item-selected) {
  @apply text-blue-400;
}

.review-menu :deep(.ant-menu-inline) {
  @apply border-0;
}

.review-menu :deep(.ant-menu-sub) {
  @apply bg-transparent;
}
</style>
