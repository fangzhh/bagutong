<template>
  <div class="test-questions-page p-8">
    <h1 class="text-3xl font-bold mb-8">题目 API 测试</h1>

    <!-- 测试按钮 -->
    <div class="mb-8 space-x-4">
      <a-button type="primary" @click="testListQuestions" :loading="loading">
        测试获取题目列表
      </a-button>
      <a-button type="primary" @click="testGetQuestion" :loading="loading">
        测试获取题目详情 (ID: {{ questionId }})
      </a-button>
    </div>

    <!-- 参数设置 -->
    <div class="mb-8 bg-gray-100 p-4 rounded">
      <h2 class="text-xl font-bold mb-4">请求参数</h2>
      <div class="grid grid-cols-2 gap-4">
        <div>
          <label class="block mb-2">当前页:</label>
          <a-input-number v-model:value="params.current" :min="1" class="w-full" />
        </div>
        <div>
          <label class="block mb-2">每页数量:</label>
          <a-input-number v-model:value="params.pageSize" :min="1" :max="100" class="w-full" />
        </div>
        <div>
          <label class="block mb-2">题目标题:</label>
          <a-input v-model:value="params.title" placeholder="搜索题目标题" />
        </div>
        <div>
          <label class="block mb-2">难度:</label>
          <a-select v-model:value="params.difficulty" class="w-full" allow-clear>
            <a-select-option value="">全部</a-select-option>
            <a-select-option value="easy">简单</a-select-option>
            <a-select-option value="medium">中等</a-select-option>
            <a-select-option value="hard">困难</a-select-option>
          </a-select>
        </div>
        <div>
          <label class="block mb-2">题目ID (用于详情查询):</label>
          <a-input-number v-model:value="questionId" :min="1" class="w-full" />
        </div>
      </div>
    </div>

    <!-- 响应结果 -->
    <div v-if="response" class="mb-8">
      <h2 class="text-xl font-bold mb-4">响应结果</h2>
      <div class="bg-green-50 border border-green-200 p-4 rounded">
        <pre class="text-sm overflow-auto">{{ JSON.stringify(response, null, 2) }}</pre>
      </div>
    </div>

    <!-- 错误信息 -->
    <div v-if="error" class="mb-8">
      <h2 class="text-xl font-bold mb-4 text-red-600">错误信息</h2>
      <div class="bg-red-50 border border-red-200 p-4 rounded">
        <pre class="text-sm text-red-600">{{ error }}</pre>
      </div>
    </div>

    <!-- 题目列表展示 -->
    <div v-if="response && response.data && response.data.records" class="mb-8">
      <h2 class="text-xl font-bold mb-4">题目列表 (共 {{ response.data.total }} 条)</h2>
      <a-table
        :columns="columns"
        :data-source="response.data.records"
        :pagination="false"
        :scroll="{ x: 800 }"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'difficulty'">
            <a-tag :color="getDifficultyColor(record.difficulty)">
              {{ getDifficultyText(record.difficulty) }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'tags'">
            <a-tag v-for="tag in record.tags" :key="tag" color="blue">
              {{ tag }}
            </a-tag>
          </template>
        </template>
      </a-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { listQuestionByPage, getQuestionById } from '~/api/question'

// 请求参数
const params = ref({
  current: 1,
  pageSize: 10,
  title: '',
  difficulty: '',
})

const questionId = ref(1)

// 状态
const loading = ref(false)
const response = ref<any>(null)
const error = ref<string>('')

// 表格列定义
const columns = [
  {
    title: 'ID',
    dataIndex: 'id',
    key: 'id',
    width: 80,
  },
  {
    title: '题目标题',
    dataIndex: 'title',
    key: 'title',
    width: 300,
  },
  {
    title: '难度',
    dataIndex: 'difficulty',
    key: 'difficulty',
    width: 100,
  },
  {
    title: '分类',
    dataIndex: 'category',
    key: 'category',
    width: 100,
  },
  {
    title: '标签',
    dataIndex: 'tags',
    key: 'tags',
    width: 200,
  },
  {
    title: '浏览量',
    dataIndex: 'viewCount',
    key: 'viewCount',
    width: 100,
  },
]

// 测试获取题目列表
const testListQuestions = async () => {
  loading.value = true
  response.value = null
  error.value = ''

  try {
    const res = await listQuestionByPage({
      current: params.value.current,
      pageSize: params.value.pageSize,
      title: params.value.title || undefined,
      difficulty: params.value.difficulty || undefined,
    })
    response.value = res
  } catch (err: any) {
    error.value = err.message || '请求失败'
  } finally {
    loading.value = false
  }
}

// 测试获取题目详情
const testGetQuestion = async () => {
  loading.value = true
  response.value = null
  error.value = ''

  try {
    const res = await getQuestionById(questionId.value)
    response.value = res
  } catch (err: any) {
    error.value = err.message || '请求失败'
  } finally {
    loading.value = false
  }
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
</script>

