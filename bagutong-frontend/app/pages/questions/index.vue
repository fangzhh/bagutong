<template>
  <div class="questions-page bg-gray-50 dark:bg-gray-900 min-h-screen py-12 transition-colors duration-300">
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
      <!-- 页面标题 -->
      <div class="mb-8">
        <h1 class="text-4xl font-bold text-gray-900 dark:text-gray-100 mb-2 transition-colors duration-300">题目列表</h1>
        <p class="text-gray-600 dark:text-gray-400 transition-colors duration-300">浏览所有题目，提升你的技能</p>
      </div>

      <!-- 搜索和筛选 -->
      <div class="bg-white dark:bg-gray-800 rounded-xl shadow-sm p-6 mb-6 transition-colors duration-300">
        <div class="grid grid-cols-1 md:grid-cols-4 gap-4">
          <!-- 搜索框 -->
          <a-input-search
            v-model:value="searchKeyword"
            placeholder="搜索题目标题..."
            size="large"
            @search="handleSearch"
            class="col-span-2"
          />

          <!-- 难度筛选 -->
          <a-select
            v-model:value="selectedDifficulty"
            placeholder="选择难度"
            size="large"
            allow-clear
            @change="handleFilter"
          >
            <a-select-option value="">全部难度</a-select-option>
            <a-select-option value="easy">简单</a-select-option>
            <a-select-option value="medium">中等</a-select-option>
            <a-select-option value="hard">困难</a-select-option>
          </a-select>

          <!-- 分类筛选 -->
          <a-select
            v-model:value="selectedCategory"
            placeholder="选择分类"
            size="large"
            allow-clear
            @change="handleFilter"
          >
            <a-select-option value="">全部分类</a-select-option>
            <a-select-option value="Java">Java</a-select-option>
            <a-select-option value="前端">前端</a-select-option>
            <a-select-option value="数据库">数据库</a-select-option>
            <a-select-option value="算法">算法</a-select-option>
          </a-select>
        </div>
      </div>

      <!-- 题目表格 -->
      <div class="bg-white dark:bg-gray-800 rounded-xl shadow-sm transition-colors duration-300">
        <a-table
          :columns="columns"
          :data-source="questions"
          :pagination="pagination"
          :loading="loading"
          :scroll="{ x: 800 }"
          @change="handleTableChange"
        >
          <!-- 题目标题 -->
          <template #bodyCell="{ column, record }">
            <template v-if="column.key === 'title'">
              <div class="question-title-cell">
                <a
                  class="question-title-link text-blue-600 dark:text-blue-400 hover:underline cursor-pointer"
                  @click="handleQuestionClick(record)"
                >
                  {{ record.title }}
                </a>
              </div>
            </template>

            <!-- 难度 -->
            <template v-else-if="column.key === 'difficulty'">
              <a-tag
                :color="getDifficultyColor(record.difficulty)"
                class="difficulty-badge"
              >
                {{ getDifficultyText(record.difficulty) }}
              </a-tag>
            </template>

            <!-- 标签 -->
            <template v-else-if="column.key === 'tags'">
              <div class="flex flex-wrap gap-1">
                <a-tag v-for="tag in record.tags" :key="tag" color="blue">
                  {{ tag }}
                </a-tag>
              </div>
            </template>

            <!-- 统计数据 -->
            <template v-else-if="column.key === 'viewCount'">
              <span class="text-gray-600 dark:text-gray-400">
                {{ record.viewCount || 0 }}
              </span>
            </template>
          </template>
        </a-table>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import type { TableProps } from 'ant-design-vue'
import { listQuestionByPage, type QuestionVO } from '~/api/question'

const router = useRouter()

// 搜索和筛选条件
const searchKeyword = ref('')
const selectedDifficulty = ref('')
const selectedCategory = ref('')

// 数据状态
const loading = ref(false)
const questions = ref<QuestionVO[]>([])

// 分页参数
const pagination = ref({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showQuickJumper: true,
  showTotal: (total: number) => `共 ${total} 道题目`,
})

// 表格列定义
const columns = [
  {
    title: '题目标题',
    dataIndex: 'title',
    key: 'title',
    width: '40%',
  },
  {
    title: '难度',
    dataIndex: 'difficulty',
    key: 'difficulty',
    width: '10%',
  },
  {
    title: '分类',
    dataIndex: 'category',
    key: 'category',
    width: '10%',
  },
  {
    title: '标签',
    dataIndex: 'tags',
    key: 'tags',
    width: '20%',
  },
  {
    title: '浏览量',
    dataIndex: 'viewCount',
    key: 'viewCount',
    width: '10%',
  },
  {
    title: '创建时间',
    dataIndex: 'createTime',
    key: 'createTime',
    width: '10%',
  },
]

// 加载题目列表
const loadQuestions = async () => {
  loading.value = true
  try {
    const res = await listQuestionByPage({
      current: pagination.value.current,
      pageSize: pagination.value.pageSize,
      title: searchKeyword.value || undefined,
      difficulty: selectedDifficulty.value || undefined,
      category: selectedCategory.value || undefined,
      sortField: 'createTime',
      sortOrder: 'descend',
    })

    console.log('题目列表 API 响应:', res)

    if (res.code === 0 && res.data) {
      questions.value = res.data.records || []
      pagination.value.total = res.data.total || 0
    }
  } catch (error) {
    console.error('加载题目列表失败:', error)
    questions.value = []
    pagination.value.total = 0
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = (value: string) => {
  pagination.value.current = 1
  loadQuestions()
}

// 筛选
const handleFilter = () => {
  pagination.value.current = 1
  loadQuestions()
}

// 表格变化
const handleTableChange: TableProps['onChange'] = (pag) => {
  pagination.value.current = pag.current || 1
  pagination.value.pageSize = pag.pageSize || 10
  loadQuestions()
}

// 点击题目
const handleQuestionClick = (question: QuestionVO) => {
  router.push(`/questions/${question.id}`)
}

// 获取难度颜色
const getDifficultyColor = (difficulty?: string) => {
  switch (difficulty) {
    case 'easy':
      return 'green'
    case 'medium':
      return 'orange'
    case 'hard':
      return 'red'
    default:
      return 'default'
  }
}

// 获取难度文本
const getDifficultyText = (difficulty?: string) => {
  switch (difficulty) {
    case 'easy':
      return '简单'
    case 'medium':
      return '中等'
    case 'hard':
      return '困难'
    default:
      return '未知'
  }
}

// 页面加载时获取数据
onMounted(() => {
  loadQuestions()
})
</script>

<style scoped>
.question-title-cell {
  @apply py-2;
}

.question-title-link {
  @apply font-medium transition-colors duration-200;
}

.difficulty-badge {
  @apply font-medium;
}
</style>

