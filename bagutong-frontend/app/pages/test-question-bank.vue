<template>
  <div class="min-h-screen bg-gray-50 dark:bg-gray-900 p-8">
    <div class="max-w-4xl mx-auto">
      <h1 class="text-3xl font-bold mb-8 text-gray-900 dark:text-gray-100">题库 API 测试页面</h1>

      <!-- 测试按钮 -->
      <div class="mb-8 space-x-4">
        <a-button type="primary" @click="testListQuestionBanks" :loading="loading">
          测试获取题库列表
        </a-button>
        <a-button @click="testGetQuestionBank" :loading="loading">
          测试获取单个题库
        </a-button>
      </div>

      <!-- 请求参数 -->
      <div class="bg-white dark:bg-gray-800 rounded-lg p-6 mb-6">
        <h2 class="text-xl font-semibold mb-4 text-gray-900 dark:text-gray-100">请求参数</h2>
        <div class="space-y-4">
          <div>
            <label class="block text-sm font-medium mb-2 text-gray-700 dark:text-gray-300">当前页</label>
            <a-input-number v-model:value="params.current" :min="1" class="w-full" />
          </div>
          <div>
            <label class="block text-sm font-medium mb-2 text-gray-700 dark:text-gray-300">每页数量</label>
            <a-input-number v-model:value="params.pageSize" :min="1" :max="100" class="w-full" />
          </div>
          <div>
            <label class="block text-sm font-medium mb-2 text-gray-700 dark:text-gray-300">搜索标题</label>
            <a-input v-model:value="params.title" placeholder="输入题库标题" />
          </div>
          <div>
            <label class="block text-sm font-medium mb-2 text-gray-700 dark:text-gray-300">题库ID（单个查询）</label>
            <a-input-number v-model:value="bankId" :min="1" class="w-full" />
          </div>
        </div>
      </div>

      <!-- 响应结果 -->
      <div class="bg-white dark:bg-gray-800 rounded-lg p-6">
        <h2 class="text-xl font-semibold mb-4 text-gray-900 dark:text-gray-100">响应结果</h2>
        
        <!-- 成功状态 -->
        <div v-if="response" class="space-y-4">
          <div class="flex items-center space-x-2">
            <span class="text-sm font-medium text-gray-700 dark:text-gray-300">状态码:</span>
            <a-tag :color="response.code === 0 ? 'success' : 'error'">
              {{ response.code }}
            </a-tag>
          </div>
          
          <div>
            <span class="text-sm font-medium text-gray-700 dark:text-gray-300">消息:</span>
            <span class="ml-2 text-gray-600 dark:text-gray-400">{{ response.message }}</span>
          </div>

          <!-- 数据展示 -->
          <div v-if="response.data">
            <h3 class="text-lg font-semibold mb-2 text-gray-900 dark:text-gray-100">数据内容</h3>
            
            <!-- 分页数据 -->
            <div v-if="response.data.records" class="space-y-2">
              <div class="text-sm text-gray-600 dark:text-gray-400">
                总数: {{ response.data.total }} | 
                当前页: {{ response.data.current }} | 
                每页: {{ response.data.size }}
              </div>
              
              <div class="space-y-2">
                <div
                  v-for="bank in response.data.records"
                  :key="bank.id"
                  class="border border-gray-200 dark:border-gray-700 rounded p-4"
                >
                  <div class="font-semibold text-gray-900 dark:text-gray-100">{{ bank.title }}</div>
                  <div class="text-sm text-gray-600 dark:text-gray-400">{{ bank.description }}</div>
                  <div class="text-xs text-gray-500 dark:text-gray-500 mt-2">
                    ID: {{ bank.id }} | 题目数: {{ bank.questionCount || 0 }}
                  </div>
                </div>
              </div>
            </div>

            <!-- 单个题库数据 -->
            <div v-else class="border border-gray-200 dark:border-gray-700 rounded p-4">
              <pre class="text-sm text-gray-700 dark:text-gray-300 overflow-auto">{{ JSON.stringify(response.data, null, 2) }}</pre>
            </div>
          </div>
        </div>

        <!-- 错误状态 -->
        <div v-else-if="error" class="text-red-600 dark:text-red-400">
          <div class="font-semibold mb-2">请求失败</div>
          <pre class="text-sm overflow-auto">{{ error }}</pre>
        </div>

        <!-- 初始状态 -->
        <div v-else class="text-gray-500 dark:text-gray-400 text-center py-8">
          点击上方按钮测试 API
        </div>
      </div>

      <!-- 原始响应 -->
      <div v-if="response" class="bg-gray-100 dark:bg-gray-700 rounded-lg p-6 mt-6">
        <h2 class="text-xl font-semibold mb-4 text-gray-900 dark:text-gray-100">原始 JSON</h2>
        <pre class="text-sm text-gray-700 dark:text-gray-300 overflow-auto">{{ JSON.stringify(response, null, 2) }}</pre>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { listQuestionBankByPage, getQuestionBankById } from '~/api/question'

// 请求参数
const params = ref({
  current: 1,
  pageSize: 10,
  title: '',
})

const bankId = ref(1)

// 状态
const loading = ref(false)
const response = ref<any>(null)
const error = ref<string>('')

// 测试获取题库列表
const testListQuestionBanks = async () => {
  loading.value = true
  response.value = null
  error.value = ''
  
  try {
    const res = await listQuestionBankByPage({
      current: params.value.current,
      pageSize: params.value.pageSize,
      title: params.value.title || undefined,
    })
    response.value = res
  } catch (err: any) {
    error.value = err.message || '请求失败'
  } finally {
    loading.value = false
  }
}

// 测试获取单个题库
const testGetQuestionBank = async () => {
  loading.value = true
  response.value = null
  error.value = ''
  
  try {
    const res = await getQuestionBankById(bankId.value)
    response.value = res
  } catch (err: any) {
    error.value = err.message || '请求失败'
  } finally {
    loading.value = false
  }
}
</script>

