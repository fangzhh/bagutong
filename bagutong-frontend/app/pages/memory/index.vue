<template>
  <div class="memory-page min-h-screen bg-gray-50 dark:bg-gray-900 transition-colors duration-300">
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <div class="mb-8">
        <h1 class="text-4xl font-bold text-gray-900 dark:text-gray-100 mb-2 transition-colors duration-300">
          记忆清单管理
        </h1>
        <p class="text-gray-600 dark:text-gray-400 transition-colors duration-300">
          管理你的记忆题库，设置学习计划，高效复习
        </p>
      </div>

      <div class="flex items-center justify-between mb-6">
        <a-input-search
          v-model:value="searchKeyword"
          placeholder="搜索题库名称..."
          class="max-w-md"
          size="large"
          @search="handleSearch"
        >
          <template #prefix>
            <SearchOutlined class="text-gray-400" />
          </template>
        </a-input-search>

        <a-button
          type="primary"
          size="large"
          class="add-memory-btn"
          @click="showAddModal"
        >
          <template #icon>
            <PlusOutlined />
          </template>
          添加题库到记忆
        </a-button>
      </div>

      <div v-if="loading && memoryBanks.length === 0" class="text-center py-20">
        <a-spin size="large" />
        <p class="text-gray-500 dark:text-gray-400 mt-4 transition-colors duration-300">加载中...</p>
      </div>

      <div v-else-if="filteredMemoryBanks.length > 0" class="space-y-4">
        <div
          v-for="bank in filteredMemoryBanks"
          :key="bank.id"
          class="memory-card"
        >
          <div class="flex items-start gap-6">
            <div :class="`memory-icon ${bank.color}`">
              <component :is="bank.icon" class="text-2xl" />
            </div>

            <div class="flex-1 min-w-0">
              <div class="flex items-start justify-between mb-3">
                <div class="flex-1">
                  <h3 class="text-xl font-semibold text-gray-900 dark:text-gray-100 mb-1 transition-colors duration-300">
                    {{ bank.title }}
                  </h3>
                  <p class="text-sm text-gray-600 dark:text-gray-400 transition-colors duration-300">
                    {{ bank.description || '暂无描述' }}
                  </p>
                </div>
                <a-tag :color="bank.tagColor" class="ml-4">
                  {{ bank.questionCount }} 题
                </a-tag>
              </div>

              <div class="grid grid-cols-1 md:grid-cols-3 gap-4 mb-4">
                <div class="stat-item">
                  <div class="stat-label">
                    <CheckCircleOutlined class="mr-1" />
                    已掌握
                  </div>
                  <div class="stat-value">{{ bank.masteredCount || 0 }} 题</div>
                </div>
                <div class="stat-item">
                  <div class="stat-label">
                    <ClockCircleOutlined class="mr-1" />
                    待复习
                  </div>
                  <div class="stat-value">{{ bank.reviewCount || 0 }} 题</div>
                </div>
                <div class="stat-item">
                  <div class="stat-label">
                    <FireOutlined class="mr-1" />
                    学习进度
                  </div>
                  <div class="stat-value">{{ bank.progress || 0 }}%</div>
                </div>
              </div>

              <div class="flex items-center gap-3">
                <div class="flex-1">
                  <div class="flex items-center gap-2 mb-2">
                    <span class="text-sm text-gray-600 dark:text-gray-400">每日学习量:</span>
                    <a-input-number
                      v-model:value="bank.dailyGoal"
                      :min="1"
                      :max="100"
                      size="small"
                      class="w-24"
                      @change="() => handleDailyGoalChange(bank)"
                    />
                    <span class="text-sm text-gray-600 dark:text-gray-400">题/天</span>
                  </div>
                  <a-progress
                    :percent="bank.progress || 0"
                    :stroke-color="{
                      '0%': '#108ee9',
                      '100%': '#87d068',
                    }"
                    :show-info="false"
                  />
                </div>

                <div class="flex gap-2">
                  <a-tooltip title="开始学习">
                    <a-button
                      type="primary"
                      shape="circle"
                      size="large"
                      class="action-btn"
                      @click="handleStartLearning(bank)"
                    >
                      <template #icon>
                        <PlayCircleOutlined />
                      </template>
                    </a-button>
                  </a-tooltip>

                  <a-tooltip title="查看统计">
                    <a-button
                      shape="circle"
                      size="large"
                      class="action-btn-secondary"
                      @click="handleViewStats(bank)"
                    >
                      <template #icon>
                        <BarChartOutlined />
                      </template>
                    </a-button>
                  </a-tooltip>

                  <a-popconfirm
                    title="确定要从记忆清单中移除这个题库吗？"
                    ok-text="确定"
                    cancel-text="取消"
                    @confirm="handleRemoveBank(bank)"
                  >
                    <a-tooltip title="移除">
                      <a-button
                        danger
                        shape="circle"
                        size="large"
                        class="action-btn-danger"
                      >
                        <template #icon>
                          <DeleteOutlined />
                        </template>
                      </a-button>
                    </a-tooltip>
                  </a-popconfirm>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div v-else class="empty-state">
        <div class="empty-icon">
          <InboxOutlined />
        </div>
        <h3 class="empty-title">暂无记忆题库</h3>
        <p class="empty-description">
          添加题库到记忆清单，开始你的学习之旅
        </p>
        <a-button
          type="primary"
          size="large"
          class="mt-4"
          @click="showAddModal"
        >
          <template #icon>
            <PlusOutlined />
          </template>
          添加题库
        </a-button>
      </div>
    </div>

    <a-modal
      v-model:open="addModalVisible"
      title="添加题库到记忆"
      width="800px"
      :footer="null"
    >
      <div class="mb-4">
        <a-input-search
          v-model:value="modalSearchKeyword"
          placeholder="搜索题库..."
          size="large"
          @search="loadAvailableBanks"
        >
          <template #prefix>
            <SearchOutlined class="text-gray-400" />
          </template>
        </a-input-search>
      </div>

      <div v-if="loadingAvailable" class="text-center py-8">
        <a-spin />
      </div>

      <div v-else-if="availableBanks.length > 0" class="max-h-96 overflow-y-auto space-y-3">
        <div
          v-for="bank in availableBanks"
          :key="bank.id"
          class="available-bank-item"
          @click="handleAddBank(bank)"
        >
          <div class="flex items-center gap-4">
            <div :class="`bank-icon-small ${getColorByIndex(bank.id).bg}`">
              <component :is="getIconByTitle(bank.title)" class="text-lg" />
            </div>
            <div class="flex-1">
              <h4 class="font-semibold text-gray-900 dark:text-gray-100">{{ bank.title }}</h4>
              <p class="text-sm text-gray-600 dark:text-gray-400">{{ bank.description || '暂无描述' }}</p>
            </div>
            <PlusCircleOutlined class="text-xl text-blue-500" />
          </div>
        </div>
      </div>

      <div v-else class="text-center py-8 text-gray-500 dark:text-gray-400">
        暂无可添加的题库
      </div>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import {
  SearchOutlined,
  PlusOutlined,
  CheckCircleOutlined,
  ClockCircleOutlined,
  FireOutlined,
  PlayCircleOutlined,
  BarChartOutlined,
  DeleteOutlined,
  InboxOutlined,
  PlusCircleOutlined,
  CodeOutlined,
  Html5Outlined,
  DatabaseOutlined,
  FunctionOutlined,
  CloudOutlined,
  GlobalOutlined,
  DesktopOutlined,
  BookOutlined,
} from '@ant-design/icons-vue'

interface MemoryBank {
  id: number
  title: string
  description?: string
  questionCount: number
  masteredCount?: number
  reviewCount?: number
  progress?: number
  dailyGoal: number
  icon?: any
  color?: string
  tagColor?: string
}

const loading = ref(false)
const loadingAvailable = ref(false)
const searchKeyword = ref('')
const modalSearchKeyword = ref('')
const addModalVisible = ref(false)
const memoryBanks = ref<MemoryBank[]>([])
const availableBanks = ref<any[]>([])

const getIconByTitle = (title: string) => {
  if (title.includes('Java') || title.includes('java')) return CodeOutlined
  if (title.includes('前端') || title.includes('HTML') || title.includes('JavaScript')) return Html5Outlined
  if (title.includes('数据库') || title.includes('MySQL') || title.includes('Redis')) return DatabaseOutlined
  if (title.includes('算法') || title.includes('数据结构')) return FunctionOutlined
  if (title.includes('Spring') || title.includes('Cloud')) return CloudOutlined
  if (title.includes('网络')) return GlobalOutlined
  if (title.includes('操作系统')) return DesktopOutlined
  return BookOutlined
}

const getColorByIndex = (index: number) => {
  const colors = [
    { bg: 'bg-blue-100 text-blue-600 dark:bg-blue-900/30 dark:text-blue-400', tag: 'blue' },
    { bg: 'bg-orange-100 text-orange-600 dark:bg-orange-900/30 dark:text-orange-400', tag: 'orange' },
    { bg: 'bg-green-100 text-green-600 dark:bg-green-900/30 dark:text-green-400', tag: 'green' },
    { bg: 'bg-purple-100 text-purple-600 dark:bg-purple-900/30 dark:text-purple-400', tag: 'purple' },
    { bg: 'bg-cyan-100 text-cyan-600 dark:bg-cyan-900/30 dark:text-cyan-400', tag: 'cyan' },
    { bg: 'bg-pink-100 text-pink-600 dark:bg-pink-900/30 dark:text-pink-400', tag: 'pink' },
  ]
  return colors[index % colors.length]
}

const filteredMemoryBanks = computed(() => {
  if (!searchKeyword.value) {
    return memoryBanks.value
  }
  const keyword = searchKeyword.value.toLowerCase()
  return memoryBanks.value.filter(bank => 
    bank.title.toLowerCase().includes(keyword) ||
    bank.description?.toLowerCase().includes(keyword)
  )
})

const loadMemoryBanks = async () => {
  loading.value = true
  try {
    await new Promise(resolve => setTimeout(resolve, 500))
    
    memoryBanks.value = [
      {
        id: 1,
        title: 'Java 核心面试题',
        description: '涵盖 Java 基础、集合、并发、JVM 等核心知识点',
        questionCount: 120,
        masteredCount: 45,
        reviewCount: 15,
        progress: 38,
        dailyGoal: 10,
        icon: CodeOutlined,
        ...getColorByIndex(0)
      },
      {
        id: 2,
        title: '前端开发面试宝典',
        description: 'HTML、CSS、JavaScript、Vue、React 全覆盖',
        questionCount: 95,
        masteredCount: 60,
        reviewCount: 8,
        progress: 63,
        dailyGoal: 15,
        icon: Html5Outlined,
        ...getColorByIndex(1)
      },
      {
        id: 3,
        title: '数据库原理与实践',
        description: 'MySQL、Redis、MongoDB 等数据库核心知识',
        questionCount: 80,
        masteredCount: 20,
        reviewCount: 12,
        progress: 25,
        dailyGoal: 8,
        icon: DatabaseOutlined,
        ...getColorByIndex(2)
      },
    ]
  } catch (error) {
    message.error('加载失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const loadAvailableBanks = async () => {
  loadingAvailable.value = true
  try {
    await new Promise(resolve => setTimeout(resolve, 300))
    
    availableBanks.value = [
      {
        id: 4,
        title: '算法与数据结构',
        description: '经典算法题目，提升编程能力',
        questionCount: 150,
      },
      {
        id: 5,
        title: 'Spring Boot 实战',
        description: 'Spring Boot 框架核心知识与实践',
        questionCount: 70,
      },
      {
        id: 6,
        title: '操作系统原理',
        description: '操作系统核心概念与面试题',
        questionCount: 60,
      },
    ]
  } catch (error) {
    message.error('加载失败')
  } finally {
    loadingAvailable.value = false
  }
}

const handleSearch = () => {
}

const showAddModal = () => {
  addModalVisible.value = true
  loadAvailableBanks()
}

const handleAddBank = async (bank: any) => {
  try {
    const newBank: MemoryBank = {
      ...bank,
      masteredCount: 0,
      reviewCount: bank.questionCount,
      progress: 0,
      dailyGoal: 10,
      icon: getIconByTitle(bank.title),
      ...getColorByIndex(bank.id)
    }
    
    memoryBanks.value.push(newBank)
    availableBanks.value = availableBanks.value.filter(b => b.id !== bank.id)
    
    message.success(`已添加「${bank.title}」到记忆清单`)
    
    if (availableBanks.value.length === 0) {
      addModalVisible.value = false
    }
  } catch (error) {
    message.error('添加失败')
  }
}

const handleRemoveBank = async (bank: MemoryBank) => {
  try {
    memoryBanks.value = memoryBanks.value.filter(b => b.id !== bank.id)
    message.success(`已从记忆清单中移除「${bank.title}」`)
  } catch (error) {
    message.error('移除失败')
  }
}

const handleDailyGoalChange = async (bank: MemoryBank) => {
  try {
    message.success(`已更新「${bank.title}」的每日学习量为 ${bank.dailyGoal} 题`)
  } catch (error) {
    message.error('更新失败')
  }
}

const handleStartLearning = (bank: MemoryBank) => {
  message.info(`开始学习「${bank.title}」`)
  navigateTo(`/question-bank/${bank.id}`)
}

const handleViewStats = (bank: MemoryBank) => {
  message.info(`查看「${bank.title}」的学习统计`)
  navigateTo(`/review`)
}

onMounted(() => {
  loadMemoryBanks()
})
</script>

<style scoped>
.memory-card {
  @apply bg-white dark:bg-gray-800 rounded-2xl p-6 shadow-sm hover:shadow-lg transition-all duration-300;
  @apply border border-gray-100 dark:border-gray-700;
}

.memory-icon {
  @apply w-16 h-16 rounded-2xl flex items-center justify-center flex-shrink-0;
  @apply transition-transform duration-300;
}

.memory-card:hover .memory-icon {
  @apply scale-110;
}

.stat-item {
  @apply bg-gray-50 dark:bg-gray-700/50 rounded-xl p-3 transition-colors duration-300;
}

.stat-label {
  @apply text-xs text-gray-600 dark:text-gray-400 mb-1 flex items-center;
}

.stat-value {
  @apply text-lg font-semibold text-gray-900 dark:text-gray-100;
}

.action-btn {
  @apply bg-gradient-to-r from-blue-500 to-blue-600 border-0 shadow-md;
  @apply hover:shadow-lg hover:scale-110 transition-all duration-200;
}

.action-btn-secondary {
  @apply bg-white dark:bg-gray-700 border-gray-200 dark:border-gray-600;
  @apply hover:border-blue-500 dark:hover:border-blue-400 hover:text-blue-500 dark:hover:text-blue-400;
  @apply hover:scale-110 transition-all duration-200;
}

.action-btn-danger {
  @apply hover:scale-110 transition-all duration-200;
}

.add-memory-btn {
  @apply bg-gradient-to-r from-blue-500 to-purple-600 border-0 shadow-md;
  @apply hover:shadow-lg hover:scale-105 transition-all duration-200;
}

.empty-state {
  @apply text-center py-20;
}

.empty-icon {
  @apply text-8xl text-gray-300 dark:text-gray-600 mb-6;
}

.empty-title {
  @apply text-2xl font-semibold text-gray-900 dark:text-gray-100 mb-2;
}

.empty-description {
  @apply text-gray-600 dark:text-gray-400;
}

.available-bank-item {
  @apply bg-gray-50 dark:bg-gray-700/50 rounded-xl p-4 cursor-pointer;
  @apply hover:bg-blue-50 dark:hover:bg-blue-900/20 hover:border-blue-300 dark:hover:border-blue-600;
  @apply border border-transparent transition-all duration-200;
}

.bank-icon-small {
  @apply w-12 h-12 rounded-xl flex items-center justify-center flex-shrink-0;
}

:deep(.ant-input-number) {
  @apply border-gray-200 dark:border-gray-600;
}

:deep(.ant-input-number-input) {
  @apply text-gray-900 dark:text-gray-100;
}

:deep(.ant-progress-bg) {
  @apply transition-all duration-300;
}

:deep(.ant-progress-inner) {
  @apply bg-gray-200 dark:bg-gray-600;
}

:deep(.ant-input-search) {
  @apply transition-colors duration-300;
}

:deep(.ant-input) {
  @apply bg-white dark:bg-gray-800 border-gray-300 dark:border-gray-600;
  @apply text-gray-900 dark:text-gray-100;
}

:deep(.ant-input::placeholder) {
  @apply text-gray-400 dark:text-gray-500;
}

:deep(.ant-modal-content) {
  @apply bg-white dark:bg-gray-800;
}

:deep(.ant-modal-header) {
  @apply bg-white dark:bg-gray-800 border-gray-200 dark:border-gray-700;
}

:deep(.ant-modal-title) {
  @apply text-gray-900 dark:text-gray-100;
}

:deep(.ant-modal-close) {
  @apply text-gray-600 dark:text-gray-400;
}
</style>
