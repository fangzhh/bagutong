<template>
  <div class="memory-curve">
    <!-- 头部 -->
    <div class="header-card mb-6">
      <div class="flex items-center space-x-3 mb-2">
        <LineChartOutlined class="text-3xl text-indigo-600 dark:text-indigo-400" />
        <h2 class="text-2xl font-bold text-gray-900 dark:text-gray-100">记忆曲线</h2>
      </div>
      <p class="text-gray-600 dark:text-gray-400">
        基于艾宾浩斯遗忘曲线的科学复习规划
      </p>
    </div>

    <!-- 艾宾浩斯曲线说明 -->
    <div class="info-card mb-6">
      <h3 class="text-lg font-semibold text-gray-900 dark:text-gray-100 mb-4">
        艾宾浩斯遗忘曲线
      </h3>
      <div class="curve-chart mb-4">
        <svg viewBox="0 0 800 300" class="w-full h-auto">
          <!-- 坐标轴 -->
          <line x1="50" y1="250" x2="750" y2="250" stroke="currentColor" stroke-width="2" class="text-gray-300 dark:text-gray-600" />
          <line x1="50" y1="250" x2="50" y2="30" stroke="currentColor" stroke-width="2" class="text-gray-300 dark:text-gray-600" />
          
          <!-- 遗忘曲线 -->
          <path
            d="M 50 50 Q 150 80, 200 120 T 350 180 T 500 210 T 650 230 T 750 240"
            fill="none"
            stroke="url(#gradient1)"
            stroke-width="3"
          />
          
          <!-- 复习点标记 -->
          <circle cx="50" cy="50" r="6" fill="#3b82f6" />
          <circle cx="150" cy="80" r="6" fill="#8b5cf6" />
          <circle cx="250" cy="130" r="6" fill="#8b5cf6" />
          <circle cx="400" cy="170" r="6" fill="#8b5cf6" />
          <circle cx="550" cy="200" r="6" fill="#8b5cf6" />
          <circle cx="700" cy="220" r="6" fill="#8b5cf6" />
          
          <!-- 时间标签 -->
          <text x="50" y="270" text-anchor="middle" class="text-xs fill-gray-600 dark:fill-gray-400">初次</text>
          <text x="150" y="270" text-anchor="middle" class="text-xs fill-gray-600 dark:fill-gray-400">5分钟</text>
          <text x="250" y="270" text-anchor="middle" class="text-xs fill-gray-600 dark:fill-gray-400">30分钟</text>
          <text x="400" y="270" text-anchor="middle" class="text-xs fill-gray-600 dark:fill-gray-400">12小时</text>
          <text x="550" y="270" text-anchor="middle" class="text-xs fill-gray-600 dark:fill-gray-400">1天</text>
          <text x="700" y="270" text-anchor="middle" class="text-xs fill-gray-600 dark:fill-gray-400">2天</text>
          
          <!-- 渐变定义 -->
          <defs>
            <linearGradient id="gradient1" x1="0%" y1="0%" x2="100%" y2="0%">
              <stop offset="0%" style="stop-color:#3b82f6;stop-opacity:1" />
              <stop offset="100%" style="stop-color:#8b5cf6;stop-opacity:1" />
            </linearGradient>
          </defs>
        </svg>
      </div>
      <p class="text-sm text-gray-600 dark:text-gray-400 leading-relaxed">
        根据艾宾浩斯遗忘曲线，人的记忆在学习后会快速衰减。通过在关键时间节点进行复习，可以有效巩固记忆，提高长期记忆效果。
      </p>
    </div>

    <!-- 复习节点详情 -->
    <div class="nodes-card mb-6">
      <h3 class="text-lg font-semibold text-gray-900 dark:text-gray-100 mb-4">
        8个科学复习节点
      </h3>
      <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
        <div
          v-for="node in reviewNodes"
          :key="node.id"
          class="node-item"
          :class="{ 'node-completed': node.completed }"
        >
          <div class="flex items-center justify-between">
            <div class="flex items-center space-x-3">
              <div class="node-number">{{ node.id }}</div>
              <div>
                <div class="node-title">{{ node.title }}</div>
                <div class="node-time">{{ node.time }}</div>
              </div>
            </div>
            <div>
              <CheckCircleOutlined
                v-if="node.completed"
                class="text-2xl text-green-600 dark:text-green-400"
              />
              <ClockCircleOutlined
                v-else
                class="text-2xl text-gray-400 dark:text-gray-600"
              />
            </div>
          </div>
          <div class="mt-3">
            <div class="flex items-center justify-between text-xs text-gray-600 dark:text-gray-400 mb-1">
              <span>记忆保持率</span>
              <span>{{ node.retention }}%</span>
            </div>
            <a-progress
              :percent="node.retention"
              :stroke-color="node.completed ? '#10b981' : '#3b82f6'"
              :show-info="false"
              size="small"
            />
          </div>
        </div>
      </div>
    </div>

    <!-- 个人记忆曲线 -->
    <div class="personal-curve-card">
      <h3 class="text-lg font-semibold text-gray-900 dark:text-gray-100 mb-4">
        你的记忆效果分析
      </h3>
      <div class="grid grid-cols-1 md:grid-cols-3 gap-4 mb-4">
        <div class="metric-card">
          <div class="metric-icon bg-blue-50 dark:bg-blue-900/30">
            <BarChartOutlined class="text-2xl text-blue-600 dark:text-blue-400" />
          </div>
          <div class="metric-info">
            <div class="metric-label">平均记忆保持率</div>
            <div class="metric-value text-blue-600 dark:text-blue-400">85%</div>
          </div>
        </div>
        <div class="metric-card">
          <div class="metric-icon bg-green-50 dark:bg-green-900/30">
            <RiseOutlined class="text-2xl text-green-600 dark:text-green-400" />
          </div>
          <div class="metric-info">
            <div class="metric-label">复习效率提升</div>
            <div class="metric-value text-green-600 dark:text-green-400">+32%</div>
          </div>
        </div>
        <div class="metric-card">
          <div class="metric-icon bg-purple-50 dark:bg-purple-900/30">
            <TrophyOutlined class="text-2xl text-purple-600 dark:text-purple-400" />
          </div>
          <div class="metric-info">
            <div class="metric-label">最佳复习时段</div>
            <div class="metric-value text-purple-600 dark:text-purple-400">上午</div>
          </div>
        </div>
      </div>
      <div class="tips-box">
        <BulbOutlined class="text-yellow-600 dark:text-yellow-400 mr-2" />
        <span class="text-sm text-gray-700 dark:text-gray-300">
          建议：你的记忆效果在上午9-11点最佳，可以安排重要内容在这个时段复习
        </span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import {
  LineChartOutlined,
  CheckCircleOutlined,
  ClockCircleOutlined,
  BarChartOutlined,
  RiseOutlined,
  TrophyOutlined,
  BulbOutlined,
} from '@ant-design/icons-vue'

const reviewNodes = ref([
  { id: 1, title: '第1次复习', time: '学习后5分钟', retention: 100, completed: true },
  { id: 2, title: '第2次复习', time: '学习后30分钟', retention: 95, completed: true },
  { id: 3, title: '第3次复习', time: '学习后12小时', retention: 85, completed: true },
  { id: 4, title: '第4次复习', time: '学习后1天', retention: 75, completed: false },
  { id: 5, title: '第5次复习', time: '学习后2天', retention: 70, completed: false },
  { id: 6, title: '第6次复习', time: '学习后4天', retention: 65, completed: false },
  { id: 7, title: '第7次复习', time: '学习后7天', retention: 60, completed: false },
  { id: 8, title: '第8次复习', time: '学习后15天', retention: 55, completed: false },
])
</script>

<style scoped>
.header-card {
  @apply bg-gradient-to-br from-indigo-50 to-purple-50 dark:from-indigo-900/20 dark:to-purple-900/20;
  @apply rounded-2xl p-6 shadow-apple;
  @apply border border-indigo-100 dark:border-indigo-800;
  @apply transition-colors duration-300;
}

.info-card {
  @apply bg-white dark:bg-gray-800 rounded-2xl p-6 shadow-apple;
  @apply border border-gray-100 dark:border-gray-700;
  @apply transition-colors duration-300;
}

.curve-chart {
  @apply bg-gray-50 dark:bg-gray-900/50 rounded-xl p-4;
}

.nodes-card {
  @apply bg-white dark:bg-gray-800 rounded-2xl p-6 shadow-apple;
  @apply border border-gray-100 dark:border-gray-700;
  @apply transition-colors duration-300;
}

.node-item {
  @apply bg-gray-50 dark:bg-gray-700/50 rounded-xl p-4;
  @apply border-2 border-gray-200 dark:border-gray-600;
  @apply transition-all duration-300;
}

.node-completed {
  @apply border-green-200 dark:border-green-800 bg-green-50 dark:bg-green-900/20;
}

.node-number {
  @apply w-10 h-10 rounded-full bg-gradient-to-br from-blue-500 to-purple-600;
  @apply flex items-center justify-center text-white font-bold;
}

.node-title {
  @apply font-semibold text-gray-900 dark:text-gray-100;
}

.node-time {
  @apply text-sm text-gray-600 dark:text-gray-400;
}

.personal-curve-card {
  @apply bg-white dark:bg-gray-800 rounded-2xl p-6 shadow-apple;
  @apply border border-gray-100 dark:border-gray-700;
  @apply transition-colors duration-300;
}

.metric-card {
  @apply bg-gray-50 dark:bg-gray-700/50 rounded-xl p-4;
  @apply flex items-center space-x-3;
  @apply transition-all duration-300 hover:shadow-lg;
}

.metric-icon {
  @apply w-12 h-12 rounded-lg flex items-center justify-center flex-shrink-0;
}

.metric-label {
  @apply text-sm text-gray-600 dark:text-gray-400;
}

.metric-value {
  @apply text-2xl font-bold;
}

.tips-box {
  @apply bg-yellow-50 dark:bg-yellow-900/20 rounded-lg p-4;
  @apply border border-yellow-200 dark:border-yellow-800;
  @apply flex items-center;
}
</style>
