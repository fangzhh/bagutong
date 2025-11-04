<template>
  <div class="practice-page bg-gray-50 dark:bg-gray-900 min-h-screen py-12 transition-colors duration-300">
    <div class="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8">
      <!-- 页面标题 -->
      <div class="mb-8">
        <h1 class="text-4xl font-bold text-gray-900 dark:text-gray-100 mb-2 transition-colors duration-300">背题模式</h1>
        <p class="text-gray-600 dark:text-gray-400 transition-colors duration-300">通过重复记忆，快速掌握核心知识点</p>
      </div>

      <!-- 进度卡片 -->
      <div class="bg-white dark:bg-gray-800 rounded-2xl shadow-sm p-6 mb-8 transition-colors duration-300">
        <div class="flex items-center justify-between mb-4">
          <h3 class="text-lg font-semibold text-gray-900 dark:text-gray-100 transition-colors duration-300">今日学习进度</h3>
          <a-tag color="blue">{{ currentIndex + 1 }} / {{ totalQuestions }}</a-tag>
        </div>
        <a-progress
          :percent="Math.round(((currentIndex + 1) / totalQuestions) * 100)"
          :stroke-color="{
            '0%': '#108ee9',
            '100%': '#87d068',
          }"
        />
      </div>

      <!-- 题目卡片 -->
      <div class="question-card">
        <div class="flex items-center justify-between mb-6">
          <a-tag :color="currentQuestion.difficulty === 'easy' ? 'green' : currentQuestion.difficulty === 'medium' ? 'orange' : 'red'">
            {{ currentQuestion.difficulty === 'easy' ? '简单' : currentQuestion.difficulty === 'medium' ? '中等' : '困难' }}
          </a-tag>
          <a-tag color="blue">{{ currentQuestion.category }}</a-tag>
        </div>

        <h2 class="text-2xl font-bold text-gray-900 dark:text-gray-100 mb-6 transition-colors duration-300">
          {{ currentQuestion.title }}
        </h2>

        <!-- 答案显示/隐藏 -->
        <div v-if="!showAnswer" class="text-center py-12">
          <a-button
            type="primary"
            size="large"
            shape="round"
            class="show-answer-btn"
            @click="showAnswer = true"
          >
            <EyeOutlined />
            查看答案
          </a-button>
        </div>

        <div v-else class="answer-section">
          <div class="bg-blue-50 dark:bg-blue-900/30 rounded-xl p-6 mb-6 transition-colors duration-300">
            <h3 class="text-lg font-semibold text-gray-900 dark:text-gray-100 mb-3 flex items-center transition-colors duration-300">
              <CheckCircleOutlined class="text-blue-600 dark:text-blue-400 mr-2" />
              答案
            </h3>
            <div class="text-gray-700 dark:text-gray-300 leading-relaxed whitespace-pre-wrap transition-colors duration-300">
              {{ currentQuestion.answer }}
            </div>
          </div>

          <!-- 掌握程度反馈 -->
          <div class="feedback-section">
            <p class="text-center text-gray-600 dark:text-gray-400 mb-4 transition-colors duration-300">你掌握这道题了吗？</p>
            <div class="grid grid-cols-3 gap-4">
              <a-button
                size="large"
                class="feedback-btn feedback-btn-hard"
                @click="handleFeedback('hard')"
              >
                <CloseCircleOutlined />
                不会
              </a-button>
              <a-button
                size="large"
                class="feedback-btn feedback-btn-medium"
                @click="handleFeedback('medium')"
              >
                <QuestionCircleOutlined />
                模糊
              </a-button>
              <a-button
                size="large"
                class="feedback-btn feedback-btn-easy"
                @click="handleFeedback('easy')"
              >
                <CheckCircleOutlined />
                掌握
              </a-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 操作按钮 -->
      <div class="flex justify-between mt-8">
        <a-button
          size="large"
          :disabled="currentIndex === 0"
          @click="handlePrevious"
        >
          <LeftOutlined />
          上一题
        </a-button>
        <a-button
          size="large"
          :disabled="currentIndex === totalQuestions - 1"
          @click="handleNext"
        >
          下一题
          <RightOutlined />
        </a-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import {
  EyeOutlined,
  CheckCircleOutlined,
  CloseCircleOutlined,
  QuestionCircleOutlined,
  LeftOutlined,
  RightOutlined,
} from '@ant-design/icons-vue'

const currentIndex = ref(0)
const showAnswer = ref(false)

// 模拟题目数据
const questions = ref([
  {
    id: 1,
    title: '什么是 Java 中的多态？请举例说明。',
    category: 'Java',
    difficulty: 'medium',
    answer: '多态是面向对象编程的三大特性之一，指的是同一个方法调用可以有不同的执行结果。\n\nJava 中的多态主要体现在：\n1. 方法重载（编译时多态）\n2. 方法重写（运行时多态）\n\n示例：\n父类引用指向子类对象，调用被重写的方法时，会执行子类的方法实现。\n\nAnimal animal = new Dog();\nanimal.makeSound(); // 输出狗的叫声',
  },
  {
    id: 2,
    title: 'Vue 3 中 Composition API 相比 Options API 有什么优势？',
    category: '前端',
    difficulty: 'medium',
    answer: 'Composition API 的主要优势：\n\n1. 更好的代码组织：相关逻辑可以组织在一起\n2. 更好的类型推导：TypeScript 支持更友好\n3. 更好的逻辑复用：通过组合函数实现\n4. 更灵活：不受 this 限制\n5. Tree-shaking 友好：未使用的代码可以被移除',
  },
])

const totalQuestions = computed(() => questions.value.length)
const currentQuestion = computed(() => questions.value[currentIndex.value])

const handleFeedback = (level: string) => {
  console.log('反馈:', level)
  // TODO: 记录学习反馈
  handleNext()
}

const handleNext = () => {
  if (currentIndex.value < totalQuestions.value - 1) {
    currentIndex.value++
    showAnswer.value = false
  }
}

const handlePrevious = () => {
  if (currentIndex.value > 0) {
    currentIndex.value--
    showAnswer.value = false
  }
}
</script>

<style scoped>
.question-card {
  @apply bg-white dark:bg-gray-800 rounded-2xl shadow-sm p-8 transition-colors duration-300;
  @apply border border-gray-100 dark:border-gray-700;
}

.show-answer-btn {
  @apply bg-gradient-to-r from-blue-500 to-purple-600 border-0 shadow-lg px-8;
  @apply hover:shadow-xl hover:scale-105 transition-all duration-200;
}

.answer-section {
  @apply animate-fade-in;
}

.feedback-section {
  @apply mt-8 pt-8 border-t border-gray-200 dark:border-gray-700 transition-colors duration-300;
}

.feedback-btn {
  @apply h-auto py-4 rounded-xl font-semibold transition-all duration-200;
  @apply hover:scale-105;
}

.feedback-btn-hard {
  @apply border-red-300 dark:border-red-700 text-red-600 dark:text-red-400;
  @apply hover:bg-red-50 dark:hover:bg-red-900/30 hover:border-red-400 dark:hover:border-red-500;
}

.feedback-btn-medium {
  @apply border-orange-300 dark:border-orange-700 text-orange-600 dark:text-orange-400;
  @apply hover:bg-orange-50 dark:hover:bg-orange-900/30 hover:border-orange-400 dark:hover:border-orange-500;
}

.feedback-btn-easy {
  @apply border-green-300 dark:border-green-700 text-green-600 dark:text-green-400;
  @apply hover:bg-green-50 dark:hover:bg-green-900/30 hover:border-green-400 dark:hover:border-green-500;
}

/* 深色模式下按钮样式 */
:deep(.dark .ant-btn-default) {
  color: #ffffff !important;
  border-color: #4b5563 !important;
  background-color: transparent !important;
}

:deep(.dark .ant-btn-default:hover:not(:disabled)) {
  color: #ffffff !important;
  border-color: #6b7280 !important;
  background-color: #374151 !important;
}

:deep(.dark .ant-btn-default:disabled) {
  color: #ffffff !important;
  border-color: #6b7280 !important;
  background-color: #374151 !important;
}

@keyframes fade-in {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.animate-fade-in {
  animation: fade-in 0.3s ease-out;
}
</style>

