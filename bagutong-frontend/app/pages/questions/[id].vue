<template>
  <div class="question-detail-page bg-gray-50 dark:bg-gray-900 h-screen overflow-hidden transition-colors duration-300">
    <div class="flex h-full max-w-screen-2xl mx-auto">
      <!-- 左侧题目列表导航 -->
      <aside class="question-sidebar w-72 flex-shrink-0 bg-white dark:bg-gray-800 border-r border-gray-200 dark:border-gray-700 h-full overflow-hidden flex flex-col">
        <!-- 搜索框 -->
        <div class="p-4 border-b border-gray-200 dark:border-gray-700">
          <a-input-search
            v-model:value="searchKeyword"
            placeholder="搜索题目"
            size="middle"
            @search="handleSearchQuestion"
          />
        </div>
        
        <!-- 题目列表 -->
        <div class="flex-1 overflow-y-auto sidebar-scroll">
          <div
            v-for="(q, index) in filteredQuestionList"
            :key="q.id"
            :class="[
              'question-nav-item px-4 py-3 cursor-pointer border-b border-gray-100 dark:border-gray-700',
              currentQuestionId === q.id ? 'active' : ''
            ]"
            @click="navigateToQuestion(q.id)"
          >
            <div class="text-sm text-gray-800 dark:text-gray-300 line-clamp-2">
              {{ q.title }}
            </div>
          </div>
          
          <!-- 空状态 -->
          <div v-if="filteredQuestionList.length === 0" class="text-center py-8 text-gray-500 dark:text-gray-400">
            暂无题目
          </div>
        </div>
      </aside>

      <!-- 右侧主内容区 -->
      <main class="flex-1 h-full overflow-y-auto main-scroll py-8 px-6 lg:px-12">
        <!-- 返回按钮 -->
        <div class="mb-6">
          <a-button @click="handleBack" size="large">
            <template #icon>
              <ArrowLeftOutlined />
            </template>
            返回
          </a-button>
        </div>

        <!-- 加载状态 -->
        <div v-if="loading" class="text-center py-12">
          <a-spin size="large" />
        </div>

        <!-- 题目内容 -->
        <div v-else-if="question" class="bg-white dark:bg-gray-800 rounded-xl shadow-sm p-8 transition-colors duration-300">
          <!-- 题目头部 -->
          <div class="mb-6">
            <div class="flex items-center justify-between mb-4">
              <!-- 题目标签 -->
              <div class="flex items-center flex-wrap gap-2">
                <a-tag
                  v-for="tag in (question.tags || [])"
                  :key="tag"
                  class="question-tag"
                >
                  {{ tag }}
                </a-tag>
                <a-tag v-if="!question.tags || question.tags.length === 0" class="question-tag">
                  默认
                </a-tag>
              </div>

              <!-- 统计信息 -->
              <div class="flex items-center space-x-4 text-gray-600 dark:text-gray-400">
                <div class="flex items-center space-x-1">
                  <EyeOutlined />
                  <span>{{ question.viewCount || 0 }}</span>
                </div>
                <div class="flex items-center space-x-1">
                  <LikeOutlined />
                  <span>{{ question.thumbCount || 0 }}</span>
                </div>
                <div class="flex items-center space-x-1">
                  <StarOutlined />
                  <span>{{ question.favourCount || 0 }}</span>
                </div>
              </div>
            </div>

            <!-- 题目标题 -->
            <h1 class="text-3xl font-bold text-gray-900 dark:text-gray-100 mb-4">
              {{ question.title }}
            </h1>
          </div>

          <!-- 题目内容 -->
          <div class="mb-8">
            <h2 class="text-xl font-semibold text-gray-900 dark:text-gray-100 mb-4">题目描述</h2>
            <div class="prose dark:prose-invert max-w-none">
              <div v-if="question.content" class="whitespace-pre-wrap text-gray-700 dark:text-gray-300">
                {{ question.content }}
              </div>
              <div v-else class="text-gray-500 dark:text-gray-400 italic">
                暂无题目描述
              </div>
            </div>
          </div>

          <!-- 答案区域 -->
          <div class="border-t border-gray-200 dark:border-gray-700 pt-8">
            <div class="flex items-center justify-between mb-4">
              <h2 class="text-xl font-semibold text-gray-900 dark:text-gray-100">参考答案</h2>
              <a-button
                v-if="!showAnswer"
                type="primary"
                @click="showAnswer = true"
              >
                <template #icon>
                  <EyeOutlined />
                </template>
                查看答案
              </a-button>
            </div>

            <div v-if="showAnswer" class="prose dark:prose-invert max-w-none">
              <div v-if="question.answer" class="whitespace-pre-wrap text-gray-700 dark:text-gray-300 bg-gray-50 dark:bg-gray-900 p-6 rounded-lg">
                {{ question.answer }}
              </div>
              <div v-else class="text-gray-500 dark:text-gray-400 italic">
                暂无参考答案
              </div>
            </div>
          </div>

          <!-- 底部信息 -->
          <div class="border-t border-gray-200 dark:border-gray-700 mt-8 pt-6">
            <div class="flex items-center justify-between text-sm text-gray-500 dark:text-gray-400">
              <div>
                创建时间：{{ formatDate(question.createTime) }}
              </div>
              <div v-if="question.updateTime">
                更新时间：{{ formatDate(question.updateTime) }}
              </div>
            </div>
          </div>
        </div>

        <!-- 上一题/下一题导航 -->
        <div v-if="question" class="nav-buttons mt-6 bg-white dark:bg-gray-800 rounded-xl shadow-sm p-6">
          <div class="flex items-center justify-between">
            <!-- 上一题 -->
            <div class="flex-1">
              <div class="text-sm text-gray-500 dark:text-gray-400 mb-1">上一题</div>
              <a
                v-if="prevQuestion"
                class="prev-link flex items-center text-blue-600 dark:text-blue-400 hover:text-blue-700 cursor-pointer"
                @click="navigateToQuestion(prevQuestion.id)"
              >
                <DoubleLeftOutlined class="mr-2" />
                <span class="line-clamp-1">{{ prevQuestion.title }}</span>
              </a>
              <span v-else class="text-gray-400 dark:text-gray-500">没有上一题了</span>
            </div>
            
            <!-- 下一题 -->
            <div class="flex-1 text-right">
              <div class="text-sm text-gray-500 dark:text-gray-400 mb-1">下一题</div>
              <a
                v-if="nextQuestion"
                class="next-link flex items-center justify-end text-blue-600 dark:text-blue-400 hover:text-blue-700 cursor-pointer"
                @click="navigateToQuestion(nextQuestion.id)"
              >
                <span class="line-clamp-1">{{ nextQuestion.title }}</span>
                <DoubleRightOutlined class="ml-2" />
              </a>
              <span v-else class="text-gray-400 dark:text-gray-500">没有下一题了</span>
            </div>
          </div>
        </div>

        <!-- 讨论区域 -->
        <div v-if="question" class="discussion-section mt-6 bg-white dark:bg-gray-800 rounded-xl shadow-sm p-6">
          <h2 class="text-xl font-semibold text-gray-900 dark:text-gray-100 mb-1">
            题目帖子
            <span class="text-blue-600 dark:text-blue-400 ml-2">({{ comments.length }} 个)</span>
          </h2>
          <div class="w-16 h-1 bg-blue-600 rounded mb-6"></div>

          <!-- 评论输入框 - 未登录状态 -->
          <div v-if="!isLoggedIn" class="comment-input-area flex items-start space-x-4 mb-8">
            <a-avatar :size="48" class="flex-shrink-0 bg-gray-200 dark:bg-gray-600">
              <template #icon><UserOutlined class="text-gray-400" /></template>
            </a-avatar>
            <div class="flex-1">
              <div 
                class="login-prompt-box bg-gray-50 dark:bg-gray-700 rounded-lg px-6 py-5 cursor-pointer"
                @click="goToLogin"
              >
                <span class="text-blue-600 dark:text-blue-400 hover:text-blue-700 font-medium">点击登录</span>
                <span class="text-gray-600 dark:text-gray-400">，快来和大家讨论吧～</span>
              </div>
            </div>
          </div>

          <!-- 评论输入框 - 已登录状态 -->
          <div v-else class="comment-input-area flex items-start space-x-4 mb-8">
            <a-avatar :size="48" :src="currentUser?.userAvatar" class="flex-shrink-0 bg-blue-100">
              <template #icon><UserOutlined class="text-blue-600" /></template>
            </a-avatar>
            <div class="flex-1">
              <div class="comment-box bg-gray-100 dark:bg-gray-700 rounded-lg overflow-hidden border border-gray-300 dark:border-gray-500">
                <a-textarea
                  v-model:value="newComment"
                  placeholder="快来和大家讨论吧～"
                  :rows="3"
                  :maxlength="500"
                  class="comment-textarea"
                />
              </div>
              <div class="flex items-center justify-between mt-3">
                <div class="flex items-center space-x-6 text-gray-500 dark:text-gray-400">
                  <a class="flex items-center space-x-1 hover:text-blue-600 cursor-pointer">
                    <SmileOutlined />
                    <span>表情</span>
                  </a>
                  <a class="flex items-center space-x-1 hover:text-blue-600 cursor-pointer">
                    <EditOutlined />
                    <span>切换</span>
                  </a>
                </div>
                <a-button 
                  type="primary" 
                  :disabled="!newComment.trim()" 
                  class="submit-btn"
                  @click="submitComment"
                >
                  发布帖子
                </a-button>
              </div>
            </div>
          </div>

          <!-- 评论列表 -->
          <div class="comment-list space-y-6">
            <div
              v-for="comment in comments"
              :key="comment.id"
              class="comment-item"
            >
              <div class="flex items-start space-x-4">
                <a-avatar :size="48" :src="comment.userAvatar" class="flex-shrink-0">
                  <template #icon><UserOutlined /></template>
                </a-avatar>
                <div class="flex-1">
                  <div class="flex items-center space-x-2 mb-2">
                    <span class="font-medium text-gray-900 dark:text-gray-100">{{ comment.userName }}</span>
                    <a-tag v-if="comment.userLevel" color="blue" size="small">Lv{{ comment.userLevel }}</a-tag>
                    <a-tag v-if="comment.userBadge" color="orange" size="small">{{ comment.userBadge }}</a-tag>
                  </div>
                  
                  <!-- 评论标题 -->
                  <h3 v-if="comment.title" class="text-lg font-semibold text-gray-900 dark:text-gray-100 mb-2">
                    {{ comment.title }}
                  </h3>
                  
                  <!-- 评论内容 -->
                  <div class="text-gray-700 dark:text-gray-300 mb-3 whitespace-pre-wrap">
                    {{ comment.content }}
                  </div>
                  
                  <!-- 评论操作 -->
                  <div class="flex items-center space-x-6 text-sm text-gray-500 dark:text-gray-400">
                    <span>{{ formatDate(comment.createTime) }}</span>
                    <a class="flex items-center space-x-1 hover:text-blue-600 cursor-pointer">
                      <LikeOutlined />
                      <span>{{ comment.likeCount || 0 }}</span>
                    </a>
                    <a class="flex items-center space-x-1 hover:text-blue-600 cursor-pointer">
                      <StarOutlined />
                      <span>{{ comment.collectCount || 0 }}</span>
                    </a>
                    <a class="flex items-center space-x-1 hover:text-blue-600 cursor-pointer">
                      <MessageOutlined />
                      <span>回复</span>
                    </a>
                  </div>

                  <!-- 子评论 -->
                  <div v-if="comment.replies && comment.replies.length > 0" class="mt-4 pl-4 border-l-2 border-gray-200 dark:border-gray-600 space-y-4">
                    <div
                      v-for="reply in comment.replies"
                      :key="reply.id"
                      class="reply-item"
                    >
                      <div class="flex items-start space-x-3">
                        <a-avatar :size="32" :src="reply.userAvatar">
                          <template #icon><UserOutlined /></template>
                        </a-avatar>
                        <div class="flex-1">
                          <div class="flex items-center space-x-2 mb-1">
                            <span class="font-medium text-gray-900 dark:text-gray-100 text-sm">{{ reply.userName }}</span>
                            <a-tag v-if="reply.userLevel" color="blue" size="small">Lv{{ reply.userLevel }}</a-tag>
                          </div>
                          <div class="text-gray-700 dark:text-gray-300 text-sm">{{ reply.content }}</div>
                          <div class="text-xs text-gray-500 dark:text-gray-400 mt-1">{{ formatDate(reply.createTime) }}</div>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <!-- 空评论状态 -->
            <div v-if="comments.length === 0" class="text-center py-12 text-gray-500 dark:text-gray-400">
              暂无讨论，快来发表第一条评论吧！
            </div>
          </div>
        </div>

        <!-- 错误状态 -->
        <div v-if="!loading && !question" class="text-center py-12">
          <a-empty description="题目不存在或已被删除" />
        </div>
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  ArrowLeftOutlined,
  EyeOutlined,
  LikeOutlined,
  StarOutlined,
  DoubleLeftOutlined,
  DoubleRightOutlined,
  UserOutlined,
  MessageOutlined,
  SmileOutlined,
  EditOutlined,
} from '@ant-design/icons-vue'
import { getQuestionById, listQuestionBankQuestionByPage, type QuestionVO } from '~/api/question'

const route = useRoute()
const router = useRouter()

// 获取题目ID
const questionId = computed(() => String(route.params.id))
const currentQuestionId = computed(() => String(route.params.id))

// 获取查询参数 bankId
const bankId = computed(() => route.query.bankId)

// 用户登录状态
const currentUser = ref<any>(null)
const isLoggedIn = computed(() => !!currentUser.value)

// 检查登录状态
const checkLoginStatus = () => {
  try {
    const userStr = localStorage.getItem('currentUser')
    if (userStr) {
      currentUser.value = JSON.parse(userStr)
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
    currentUser.value = null
  }
}

// 跳转到登录页
const goToLogin = () => {
  router.push('/login')
}

// 数据状态
const loading = ref(false)
const question = ref<QuestionVO | null>(null)
const showAnswer = ref(false)

// 题目列表（用于导航）
const questionList = ref<QuestionVO[]>([])
const searchKeyword = ref('')

// 评论相关
const newComment = ref('')
const comments = ref<any[]>([])

// 评论类型定义
interface Comment {
  id: number
  userName: string
  userAvatar?: string
  userLevel?: number
  userBadge?: string
  title?: string
  content: string
  createTime: string
  likeCount?: number
  collectCount?: number
  replies?: Comment[]
}

// 过滤后的题目列表
const filteredQuestionList = computed(() => {
  if (!searchKeyword.value) return questionList.value
  const keyword = searchKeyword.value.toLowerCase()
  return questionList.value.filter(q => 
    q.title?.toLowerCase().includes(keyword)
  )
})

// 当前题目在列表中的索引
const currentIndex = computed(() => {
  return questionList.value.findIndex(q => String(q.id) === currentQuestionId.value)
})

// 上一题
const prevQuestion = computed(() => {
  if (currentIndex.value > 0) {
    return questionList.value[currentIndex.value - 1]
  }
  return null
})

// 下一题
const nextQuestion = computed(() => {
  if (currentIndex.value >= 0 && currentIndex.value < questionList.value.length - 1) {
    return questionList.value[currentIndex.value + 1]
  }
  return null
})

// 加载题目列表
const loadQuestionList = async () => {
  try {
    const requestParams = {
      current: 1,
      pageSize: 20, // 后端可能有分页限制
    }
    const res = await listQuestionBankQuestionByPage(Number(bankId.value), requestParams)
    
    if (res.code === 0 && res.data) {
      questionList.value = res.data.records || []
    }
  } catch (error) {
    console.error('加载题目列表失败:', error)
  }
}

// 加载题目详情
const loadQuestion = async () => {
  loading.value = true
  showAnswer.value = false
  try {
    const res = await getQuestionById(questionId.value)

    if (res.code === 0 && res.data) {
      question.value = res.data
      // 加载评论（模拟数据）
      loadComments()
    }
  } catch (error) {
    console.error('加载题目详情失败:', error)
    question.value = null
  } finally {
    loading.value = false
  }
}

// 加载评论（模拟数据，实际应从API获取）
const loadComments = () => {
  // 模拟评论数据
  comments.value = [
    {
      id: 1,
      userName: '我是一个用户',
      userLevel: 5,
      userBadge: '特训营',
      title: 'Java 中有哪些集合类？',
      content: 'Java 中的集合类位于 java.util 包下，主要用于存储和操作一组数据。Java 集合框架提供了多种接口和实现类，以满足不同的需求。集合大致分为两类：Collection 接口及其实现（List、Set、Queue）和 Map 接口及其实现。',
      createTime: '2025-01-20 17:55',
      likeCount: 38,
      collectCount: 26,
      replies: [
        {
          id: 101,
          userName: '我是假装回复的用户',
          userLevel: 1,
          content: '假装学会了',
          createTime: '2025-07-22 16:50',
        }
      ]
    }
  ]
}

// 搜索题目
const handleSearchQuestion = () => {
  // 搜索由 computed 属性自动处理
}

// 导航到指定题目
const navigateToQuestion = (id: string | number) => {
  router.push(`/questions/${id}?bankId=${bankId.value}`)
}

// 提交评论
const submitComment = () => {
  if (!newComment.value.trim()) return
  
  // 添加新评论（实际应调用API）
  comments.value.unshift({
    id: Date.now(),
    userName: '当前用户',
    userLevel: 1,
    content: newComment.value,
    createTime: new Date().toISOString(),
    likeCount: 0,
    collectCount: 0,
    replies: []
  })
  
  newComment.value = ''
}

// 返回上一页
const handleBack = () => {
  router.push(`/question-bank`);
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

// 格式化日期
const formatDate = (dateString?: string) => {
  if (!dateString) return '-'
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  })
}

// 监听路由变化，重新加载题目
watch(() => route.params.id, (newId) => {
  if (newId) {
    loadQuestion()
  }
})

// 页面加载时获取数据
onMounted(() => {
  checkLoginStatus()
  loadQuestionList()
  loadQuestion()
})
</script>

<style scoped>
.prose {
  @apply text-gray-700 dark:text-gray-300;
}

.prose-invert {
  @apply text-gray-300;
}

/* 题目标签 - 与题库标签样式一致 */
.question-tag {
  @apply bg-orange-50 text-orange-600 border border-orange-200 rounded text-sm px-3 py-0.5;
  @apply dark:bg-orange-900/30 dark:text-orange-400 dark:border-orange-700;
}

/* 左侧导航栏 */
.question-sidebar {
  @apply transition-colors duration-300;
}

.question-nav-item {
  @apply transition-all duration-200;
}

.question-nav-item:hover {
  @apply bg-gray-50 dark:bg-gray-700;
}

.question-nav-item.active {
  @apply bg-blue-50 dark:bg-blue-900/30 border-l-4 border-l-blue-600;
}

.question-nav-item.active .text-sm {
  @apply text-blue-600 dark:text-blue-400 font-medium;
}

/* 文本截断 */
.line-clamp-1 {
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.line-clamp-2 {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* 上一题/下一题导航 */
.nav-buttons {
  @apply transition-colors duration-300;
}

.prev-link,
.next-link {
  @apply transition-colors duration-200;
}

/* 讨论区域 */
.discussion-section {
  @apply transition-colors duration-300;
}

.comment-item {
  @apply pb-6 border-b border-gray-100 dark:border-gray-700;
}

.comment-item:last-child {
  @apply border-b-0 pb-0;
}

/* 未登录提示框 */
.login-prompt-box {
  @apply transition-all duration-200;
}

.login-prompt-box:hover {
  @apply bg-gray-100 dark:bg-gray-600;
}

/* 已登录评论框 */
.comment-box {
  @apply border-0;
}

/* 评论输入框 */
:deep(.comment-textarea) {
  @apply bg-transparent border-0 resize-none px-4 py-4;
}

:deep(.comment-textarea:focus) {
  @apply shadow-none;
}

:deep(.ant-input-textarea-show-count::after) {
  display: none;
}

/* 发布按钮 */
.submit-btn {
  @apply bg-blue-500 border-0 text-white px-6;
  @apply hover:bg-blue-600;
}

.submit-btn span {
  @apply text-white;
}

/* 滚动条美化 - 左侧导航 */
.sidebar-scroll::-webkit-scrollbar {
  @apply w-1.5;
}

.sidebar-scroll::-webkit-scrollbar-track {
  @apply bg-gray-100 dark:bg-gray-800;
}

.sidebar-scroll::-webkit-scrollbar-thumb {
  @apply bg-gray-300 dark:bg-gray-600 rounded;
}

.sidebar-scroll::-webkit-scrollbar-thumb:hover {
  @apply bg-gray-400 dark:bg-gray-500;
}

/* 滚动条美化 - 右侧内容 */
.main-scroll::-webkit-scrollbar {
  @apply w-2;
}

.main-scroll::-webkit-scrollbar-track {
  @apply bg-gray-100 dark:bg-gray-800;
}

.main-scroll::-webkit-scrollbar-thumb {
  @apply bg-gray-300 dark:bg-gray-600 rounded;
}

.main-scroll::-webkit-scrollbar-thumb:hover {
  @apply bg-gray-400 dark:bg-gray-500;
}

/* 输入框样式 */
:deep(.ant-input-search) {
  @apply bg-gray-50 dark:bg-gray-700;
}

:deep(.ant-input-search .ant-input) {
  @apply bg-gray-50 dark:bg-gray-700 text-gray-900 dark:text-gray-100;
}

:deep(.ant-textarea) {
  @apply bg-white dark:bg-gray-600 text-gray-900 dark:text-gray-100;
}
</style>

