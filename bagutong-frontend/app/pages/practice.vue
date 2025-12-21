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

      <!-- 加载状态 -->
      <div v-if="loading" class="text-center py-20">
        <a-spin size="large" />
        <p class="text-gray-500 dark:text-gray-400 mt-4">加载中...</p>
      </div>

      <!-- 空状态 -->
      <div v-else-if="questions.length === 0" class="text-center py-20">
        <p class="text-gray-500 dark:text-gray-400">暂无题目</p>
      </div>

      <!-- 题目卡片 -->
      <div v-else class="question-card">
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
      <div v-if="questions.length > 0" class="flex justify-between mt-8">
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
          @click="handleNext"
        >
          {{ currentIndex === totalQuestions - 1 ? '完成复习' : '下一题' }}
          <RightOutlined v-if="currentIndex < totalQuestions - 1" />
          <CheckCircleOutlined v-else />
        </a-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import {
  EyeOutlined,
  CheckCircleOutlined,
  CloseCircleOutlined,
  QuestionCircleOutlined,
  LeftOutlined,
  RightOutlined,
} from '@ant-design/icons-vue'
import { getTodayCards, reviewCard, type UserQuestionCardVO } from '~/api/memory'

const loading = ref(false)
const currentIndex = ref(0)
const showAnswer = ref(false)

interface PracticeQuestion {
  cardId: number
  id: number
  title: string
  category: string
  difficulty: string
  answer: string
  tagList?: string[]
}

const questions = ref<PracticeQuestion[]>([])

const totalQuestions = computed(() => questions.value.length)
const currentQuestion = computed(() => questions.value[currentIndex.value] || {
  cardId: 0,
  id: 0,
  title: '',
  category: '',
  difficulty: 'medium',
  answer: '',
})

const loadTodayCards = async () => {
  loading.value = true
  try {
    const res = await getTodayCards()
    
    if (res.code === 0 && res.data) {
      questions.value = res.data.map((card) => ({
        cardId: card.cardId,
        id: card.id,
        title: card.title || '无标题',
        category: card.tagList?.[0] || '未分类',
        difficulty: 'medium',
        answer: card.answer || card.content || '暂无答案',
        tagList: card.tagList,
      }))
      
      if (questions.value.length === 0) {
        message.info('今天没有需要复习的题目')
        setTimeout(() => {
          navigateTo('/review')
        }, 1500)
      }
    } else {
      questions.value = []
      message.info('今天没有需要复习的题目')
      setTimeout(() => {
        navigateTo('/review')
      }, 1500)
    }
  } catch (error: any) {
    console.error('加载今日待复习卡片失败:', error)
    questions.value = []
  } finally {
    loading.value = false
  }
}

const handleFeedback = async (level: string) => {
  const currentCard = questions.value[currentIndex.value]
  if (!currentCard) return
  
  // 映射反馈级别到评分：hard(不会)=1, medium(模糊)=2, easy(掌握)=4
  const ratingMap: Record<string, number> = {
    hard: 1,
    medium: 2,
    easy: 4,
  }
  
  const rating = ratingMap[level]
  if (!rating) {
    console.error('未知的反馈级别:', level)
    return
  }
  
  try {
    await reviewCard(currentCard.cardId, rating)
    handleNext()
  } catch (error) {
    console.error('提交复习反馈失败:', error)
    message.error('提交反馈失败，请重试')
  }
}

const handleNext = () => {
  if (currentIndex.value < totalQuestions.value - 1) {
    currentIndex.value++
    showAnswer.value = false
  } else {
    message.success('今日复习已完成！')
    setTimeout(() => {
      navigateTo('/review')
    }, 1500)
  }
}

const handlePrevious = () => {
  if (currentIndex.value > 0) {
    currentIndex.value--
    showAnswer.value = false
  }
}

onMounted(() => {
  loadTodayCards()
})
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

