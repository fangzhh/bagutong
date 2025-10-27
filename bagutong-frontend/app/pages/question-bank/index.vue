<template>
  <div class="question-bank-page bg-gray-50 dark:bg-gray-900 min-h-screen py-12 transition-colors duration-300">
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
      <!-- 页面标题 -->
      <div class="mb-8">
        <h1 class="text-4xl font-bold text-gray-900 dark:text-gray-100 mb-2 transition-colors duration-300">题库</h1>
        <p class="text-gray-600 dark:text-gray-400 transition-colors duration-300">精选面试题库，助你高效备考</p>
      </div>

      <!-- 筛选和搜索 -->
      <div class="bg-white dark:bg-gray-800 rounded-2xl shadow-sm p-6 mb-8 transition-colors duration-300">
        <div class="grid grid-cols-1 md:grid-cols-4 gap-4">
          <a-input-search
            v-model:value="searchKeyword"
            placeholder="搜索题目..."
            size="large"
            class="col-span-2"
            @search="handleSearch"
          >
            <template #prefix>
              <SearchOutlined />
            </template>
          </a-input-search>

          <a-select
            v-model:value="selectedCategory"
            size="large"
            placeholder="选择分类"
            @change="handleCategoryChange"
          >
            <a-select-option value="">全部分类</a-select-option>
            <a-select-option value="java">Java</a-select-option>
            <a-select-option value="frontend">前端</a-select-option>
            <a-select-option value="database">数据库</a-select-option>
            <a-select-option value="algorithm">算法</a-select-option>
          </a-select>

          <a-select
            v-model:value="selectedDifficulty"
            size="large"
            placeholder="难度"
            @change="handleDifficultyChange"
          >
            <a-select-option value="">全部难度</a-select-option>
            <a-select-option value="easy">简单</a-select-option>
            <a-select-option value="medium">中等</a-select-option>
            <a-select-option value="hard">困难</a-select-option>
          </a-select>
        </div>
      </div>

      <!-- 题库分类卡片 -->
      <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        <div
          v-for="bank in questionBanks"
          :key="bank.id"
          class="bank-card"
          @click="handleBankClick(bank)"
        >
          <div class="flex items-start justify-between mb-4">
            <div :class="`bank-icon ${bank.color}`">
              <component :is="bank.icon" class="text-2xl" />
            </div>
            <a-tag :color="bank.tagColor">{{ bank.count }} 题</a-tag>
          </div>

          <h3 class="text-xl font-semibold text-gray-900 dark:text-gray-100 mb-2 transition-colors duration-300">
            {{ bank.title }}
          </h3>
          <p class="text-gray-600 dark:text-gray-300 text-sm mb-4 transition-colors duration-300">
            {{ bank.description }}
          </p>

          <div class="flex items-center justify-between">
            <div class="flex items-center space-x-2">
              <a-progress
                :percent="bank.progress"
                :show-info="false"
                :stroke-width="6"
                class="flex-1"
              />
              <span class="text-sm text-gray-500 dark:text-gray-400 transition-colors duration-300">{{ bank.progress }}%</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="questionBanks.length === 0" class="text-center py-20">
        <InboxOutlined class="text-6xl text-gray-300 dark:text-gray-600 mb-4" />
        <p class="text-gray-500 dark:text-gray-400 transition-colors duration-300">暂无题库数据</p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import {
  SearchOutlined,
  CodeOutlined,
  Html5Outlined,
  DatabaseOutlined,
  FunctionOutlined,
  CloudOutlined,
  InboxOutlined,
} from '@ant-design/icons-vue'

const searchKeyword = ref('')
const selectedCategory = ref('')
const selectedDifficulty = ref('')

// 模拟题库数据
const questionBanks = ref([
  {
    id: 1,
    title: 'Java 核心面试题',
    description: '涵盖 Java 基础、集合、并发、JVM 等核心知识点',
    count: 500,
    progress: 35,
    icon: CodeOutlined,
    color: 'bg-blue-100 text-blue-600',
    tagColor: 'blue',
  },
  {
    id: 2,
    title: '前端开发面试题',
    description: 'HTML、CSS、JavaScript、Vue、React 等前端技术',
    count: 450,
    progress: 60,
    icon: Html5Outlined,
    color: 'bg-orange-100 text-orange-600',
    tagColor: 'orange',
  },
  {
    id: 3,
    title: '数据库面试题',
    description: 'MySQL、Redis、MongoDB 等数据库相关知识',
    count: 300,
    progress: 20,
    icon: DatabaseOutlined,
    color: 'bg-green-100 text-green-600',
    tagColor: 'green',
  },
  {
    id: 4,
    title: '算法与数据结构',
    description: '常见算法题、数据结构、LeetCode 高频题',
    count: 600,
    progress: 45,
    icon: FunctionOutlined,
    color: 'bg-purple-100 text-purple-600',
    tagColor: 'purple',
  },
  {
    id: 5,
    title: 'Spring 框架面试题',
    description: 'Spring、Spring Boot、Spring Cloud 等框架',
    count: 350,
    progress: 50,
    icon: CloudOutlined,
    color: 'bg-cyan-100 text-cyan-600',
    tagColor: 'cyan',
  },
])

const handleSearch = (value: string) => {
  console.log('搜索:', value)
  // TODO: 实现搜索逻辑
}

const handleCategoryChange = (value: any) => {
  console.log('分类:', value)
  // TODO: 实现分类筛选
}

const handleDifficultyChange = (value: any) => {
  console.log('难度:', value)
  // TODO: 实现难度筛选
}

const handleBankClick = (bank: any) => {
  console.log('点击题库:', bank)
  // 跳转到题库详情页
  navigateTo(`/question-bank/${bank.id}`)
}
</script>

<style scoped>
.bank-card {
  @apply bg-white dark:bg-gray-800 rounded-2xl p-6 shadow-sm hover:shadow-xl transition-all duration-300;
  @apply border border-gray-100 hover:border-gray-300 cursor-pointer;
  @apply hover:-translate-y-1;
}

.bank-card:hover {
  background-color: #f3f4f6;
}

.dark .bank-card {
  @apply dark:border-gray-600;
}

.dark .bank-card:hover {
  @apply dark:border-gray-500;
}

.bank-icon {
  @apply w-12 h-12 rounded-xl flex items-center justify-center;
}
</style>

