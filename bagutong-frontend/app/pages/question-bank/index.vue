<template>
  <div class="question-bank-page bg-gray-50 dark:bg-gray-900 min-h-screen py-12 transition-colors duration-300">
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
      <!-- 页面标题 -->
      <div class="mb-8">
        <h1 class="text-4xl font-bold text-gray-900 dark:text-gray-100 mb-2 transition-colors duration-300">题库</h1>
        <p class="text-gray-600 dark:text-gray-400 transition-colors duration-300">精选面试题库，助你面试成功！</p>
      </div>

      <!-- 标签页 -->
      <a-tabs v-model:activeKey="activeTab" size="large" class="mb-6" @change="handleTabChange">
        <a-tab-pane key="all" tab="全部题库" />
        <a-tab-pane key="my" tab="我的题库" />
      </a-tabs>

      <!-- 分类标签区域 -->
      <div class="category-section mb-8">
        <div class="category-card">
          <div class="flex items-start gap-6">
            <!-- 左侧刷题图标 -->
            <div class="category-icon-wrapper" @click="goToPractice">
              <div class="category-icon">
                <EditOutlined class="text-2xl" />
              </div>
              <span class="text-xs font-medium text-blue-600 dark:text-blue-400 mt-1">去刷题</span>
            </div>
            
            <!-- 分类标签 -->
            <div class="flex-1">
              <div class="flex flex-wrap gap-3">
                <button
                  v-for="tag in categoryTags"
                  :key="tag.value"
                  :class="[
                    'category-tag',
                    selectedCategory === tag.value ? 'category-tag-active' : ''
                  ]"
                  @click="handleCategoryClick(tag.value)"
                >
                  {{ tag.label }}
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 加载状态 -->
      <div v-if="loading && questionBanks.length === 0" class="text-center py-20">
        <a-spin size="large" />
        <p class="text-gray-500 dark:text-gray-400 mt-4 transition-colors duration-300">加载中...</p>
      </div>

      <!-- 题库分类卡片 -->
      <div v-else-if="enrichedQuestionBanks.length > 0" class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        <div
          v-for="bank in enrichedQuestionBanks"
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
          <p class="text-gray-600 dark:text-gray-300 text-sm mb-3 transition-colors duration-300 line-clamp-2">
            {{ bank.description || '暂无描述' }}
          </p>

          <!-- 题库标签 -->
          <div class="flex flex-wrap gap-1 mb-3">
            <template v-if="bank.tags && bank.tags.length > 0">
              <a-tag
                v-for="tag in bank.tags.slice(0, 3)"
                :key="tag"
                class="bank-tag"
              >
                {{ tag }}
              </a-tag>
            </template>
            <a-tag v-else class="bank-tag">默认</a-tag>
          </div>

          <div class="flex items-center justify-between">
            <div class="flex items-center space-x-2 flex-1">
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
      <div v-else class="text-center py-20">
        <InboxOutlined class="text-6xl text-gray-300 dark:text-gray-600 mb-4" />
        <p class="text-gray-500 dark:text-gray-400 transition-colors duration-300 mb-4">
          {{ activeTab === 'my' ? '你还没有创建或导入任何题库' : '暂无题库数据' }}
        </p>
        <a-button v-if="activeTab === 'my'" type="primary" size="large" @click="showCreateModal">
          创建题库
        </a-button>
      </div>

      <!-- 分页 -->
      <div v-if="!loading && enrichedQuestionBanks.length > 0" class="mt-8 flex justify-end pagination-wrapper">
        <a-pagination
          v-model:current="pagination.current"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :show-size-changer="true"
          :page-size-options="['6', '12', '20']"
          :show-total="(total) => `共 ${total} 个题库`"
          @change="handlePageChange"
        />
      </div>
    </div>

    <!-- 创建题库弹窗 -->
    <a-modal
      v-model:open="createModalVisible"
      title="创建题库"
      :confirm-loading="createLoading"
      @ok="handleCreateQuestionBank"
      @cancel="handleCancelCreate"
    >
      <a-form
        :model="createForm"
        :label-col="{ span: 5 }"
        :wrapper-col="{ span: 19 }"
      >
        <a-form-item label="题库标题" required>
          <a-input
            v-model:value="createForm.title"
            placeholder="请输入题库标题"
            :maxlength="50"
            show-count
          />
        </a-form-item>
        <a-form-item label="题库描述">
          <a-textarea
            v-model:value="createForm.description"
            placeholder="请输入题库描述"
            :rows="4"
            :maxlength="200"
            show-count
          />
        </a-form-item>
        <a-form-item label="封面图片">
          <a-input
            v-model:value="createForm.picture"
            placeholder="请输入封面图片URL"
          />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { message } from 'ant-design-vue'
import {
  InboxOutlined,
  CodeOutlined,
  Html5Outlined,
  DatabaseOutlined,
  FunctionOutlined,
  CloudOutlined,
  GlobalOutlined,
  DesktopOutlined,
  BookOutlined,
  EditOutlined,
} from '@ant-design/icons-vue'
import {
  listQuestionBankByPage,
  listMyQuestionBankByPage,
  addQuestionBank,
  type QuestionBankVO,
  type QuestionBankAddRequest
} from '~/api/question'

// 标签页
const activeTab = ref('all')

// 搜索和筛选条件
const searchKeyword = ref('')
const selectedCategory = ref('')

// 分类标签数据
const categoryTags = [
  { label: '后端', value: 'backend' },
  { label: '前端', value: 'frontend' },
  { label: 'Java', value: 'java' },
  { label: 'C++', value: 'cpp' },
  { label: 'Python', value: 'python' },
  { label: 'Go', value: 'go' },
  { label: '数据库', value: 'database' },
  { label: '计算机基础', value: 'cs-basic' },
  { label: '算法', value: 'algorithm' },
  { label: '测试', value: 'test' },
  { label: '运维', value: 'devops' },
  { label: '人工智能', value: 'ai' },
  { label: '大数据', value: 'bigdata' },
  { label: '全部', value: '' },
]

// 数据状态
const loading = ref(false)
const questionBanks = ref<QuestionBankVO[]>([])

// 分页参数
const pagination = ref({
  current: 1,
  pageSize: 6,
  total: 0,
})

// 创建题库相关状态
const createModalVisible = ref(false)
const createLoading = ref(false)
const createForm = ref<QuestionBankAddRequest>({
  title: '',
  description: '',
  picture: '',
})

// 图标映射（根据题库标题关键词匹配）
const getIconByTitle = (title: string) => {
  if (title.includes('Java') || title.includes('java')) return CodeOutlined
  if (title.includes('前端') || title.includes('HTML') || title.includes('JavaScript')) return Html5Outlined
  if (title.includes('数据库') || title.includes('MySQL') || title.includes('Redis')) return DatabaseOutlined
  if (title.includes('算法') || title.includes('数据结构')) return FunctionOutlined
  if (title.includes('Spring') || title.includes('Cloud')) return CloudOutlined
  if (title.includes('网络')) return GlobalOutlined
  if (title.includes('操作系统')) return DesktopOutlined
  return BookOutlined // 默认图标
}

// 颜色映射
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

// 根据分类过滤题库
const getCategoryKeywords = (category: string): string[] => {
  const categoryMap: Record<string, string[]> = {
    'backend': ['后端', 'Spring', 'Cloud', '微服务', 'Nginx', 'Linux'],
    'frontend': ['前端', 'HTML', 'CSS', 'JavaScript', 'Vue', 'React', 'TypeScript', '前端面试'],
    'java': ['Java', 'java', 'JVM', 'Spring'],
    'cpp': ['C++', 'c++', 'CPP'],
    'python': ['Python', 'python', 'Django', 'Flask'],
    'go': ['Go', 'Golang', 'golang'],
    'database': ['数据库', 'MySQL', 'Redis', 'MongoDB', 'SQL', 'Oracle'],
    'cs-basic': ['计算机', '操作系统', '网络', '基础'],
    'algorithm': ['算法', '数据结构', 'LeetCode'],
    'test': ['测试', 'QA', '自动化'],
    'devops': ['运维', 'DevOps', 'Docker', 'K8s', 'Kubernetes'],
    'ai': ['人工智能', 'AI', '机器学习', '深度学习', 'NLP'],
    'bigdata': ['大数据', 'Hadoop', 'Spark', 'Flink'],
  }
  return categoryMap[category] || []
}

// 扩展题库数据（添加UI相关属性，并根据分类过滤）
const enrichedQuestionBanks = computed(() => {
  let banks = questionBanks.value

  // 根据分类标签过滤
  if (selectedCategory.value) {
    const keywords = getCategoryKeywords(selectedCategory.value)
    if (keywords.length > 0) {
      banks = banks.filter(bank => 
        keywords.some(keyword => 
          bank.title?.toLowerCase().includes(keyword.toLowerCase()) ||
          bank.description?.toLowerCase().includes(keyword.toLowerCase())
        )
      )
    }
  }

  return banks.map((bank, index) => {
    const color = getColorByIndex(index)

    // 使用后端返回的真实题目数量，如果没有则显示 0
    const questionCount = bank.questionCount ?? 0

    return {
      ...bank,
      icon: getIconByTitle(bank.title),
      color: color.bg,
      tagColor: color.tag,
      count: questionCount,
      progress: 0, // 可以从后端获取用户的学习进度
    }
  })
})

// 加载题库列表
const loadQuestionBanks = async () => {
  loading.value = true
  try {
    // 根据标签页选择不同的 API
    const apiFunc = activeTab.value === 'my' ? listMyQuestionBankByPage : listQuestionBankByPage

    const requestParams = {
      current: pagination.value.current,
      pageSize: pagination.value.pageSize,
      title: searchKeyword.value || undefined,
    }

    console.log('请求参数:', requestParams)

    const res = await apiFunc(requestParams)

    console.log('API 响应:', res)

    if (res.code === 0 && res.data) {
      questionBanks.value = res.data.records || []
      // 处理后端返回的字符串类型
      pagination.value.total = typeof res.data.total === 'string'
        ? parseInt(res.data.total)
        : (res.data.total || 0)

      console.log('题库列表:', questionBanks.value)
      console.log('总数:', pagination.value.total)
      if (questionBanks.value.length > 0) {
        console.log('第一个题库的数据:', JSON.stringify(questionBanks.value[0], null, 2))
        console.log('第一个题库的 questionCount:', questionBanks.value[0].questionCount)
        console.log('questionCount 的类型:', typeof questionBanks.value[0].questionCount)
      }
    } else {
      // 处理后端返回的错误
      console.error('后端返回错误:', res.code, res.message)
      questionBanks.value = []
      pagination.value.total = 0

      // 特殊处理"我的题库"的错误
      if (activeTab.value === 'my') {
        // 40100: 未登录错误 - 可能是后端 Session 问题
        if (res.code === 40100) {
          console.warn('我的题库接口返回未登录错误，可能是后端 Session 认证问题')
          message.warning('获取我的题库失败，请尝试重新登录')
        }
        // 50000: 系统错误 - 可能是用户还没有创建题库
        else if (res.code === 50000) {
          console.log('我的题库为空或后端返回系统错误')
        }
        // 其他错误
        else if (res.message) {
          message.error(res.message)
        }
      } else {
        // "全部题库"的错误处理
        if (res.code === 50000) {
          message.error('系统错误，请稍后重试或联系管理员')
        } else if (res.message) {
          message.error(res.message)
        }
      }
    }
  } catch (error: any) {
    console.error('加载题库列表失败:', error)
    // 如果 API 失败，显示空状态
    questionBanks.value = []
    pagination.value.total = 0

    // 对于"我的题库"，不显示错误提示（可能是认证问题）
    if (activeTab.value !== 'my') {
      message.error(error.message || '加载失败，请稍后重试')
    }
  } finally {
    loading.value = false
  }
}

// 标签页切换
const handleTabChange = (key: string) => {
  activeTab.value = key
  pagination.value.current = 1
  loadQuestionBanks()
}

// 搜索处理
const handleSearch = (value: string) => {
  pagination.value.current = 1
  loadQuestionBanks()
}

// 分类标签点击（前端过滤，不需要调用 API）
const handleCategoryClick = (value: string) => {
  selectedCategory.value = value
  console.log('选中分类:', value)
  // enrichedQuestionBanks 是计算属性，会自动根据 selectedCategory 过滤
}

// 跳转到背题页面
const goToPractice = () => {
  navigateTo('/recite')
}

// 分页变化
const handlePageChange = (page: number, pageSize: number) => {
  pagination.value.current = page
  pagination.value.pageSize = pageSize
  loadQuestionBanks()
}

// 点击题库卡片
const handleBankClick = (bank: any) => {
  console.log('点击题库卡片，完整数据:', bank)
  console.log('题库 ID:', bank.id, '类型:', typeof bank.id)
  navigateTo(`/question-bank/${bank.id}`)
}

// 显示创建题库弹窗
const showCreateModal = () => {
  createModalVisible.value = true
  // 重置表单
  createForm.value = {
    title: '',
    description: '',
    picture: '',
  }
}

// 取消创建
const handleCancelCreate = () => {
  createModalVisible.value = false
  createForm.value = {
    title: '',
    description: '',
    picture: '',
  }
}

// 创建题库
const handleCreateQuestionBank = async () => {
  // 验证表单
  if (!createForm.value.title || createForm.value.title.trim() === '') {
    message.error('请输入题库标题')
    return
  }

  try {
    createLoading.value = true
    const res = await addQuestionBank(createForm.value)

    console.log('创建题库响应:', res)

    // 兼容后端 bug：后端创建成功时返回 code: 50000，但 message 是"创建成功"
    const isSuccess = res.code === 0 || (res.code === 50000 && res.message === '创建成功')

    if (isSuccess) {
      message.success('创建成功')
      createModalVisible.value = false
      // 重置表单
      createForm.value = {
        title: '',
        description: '',
        picture: '',
      }
      // 切换到"我的题库"标签页
      activeTab.value = 'my'
      // 刷新题库列表
      loadQuestionBanks()
    } else {
      message.error(res.message || '创建失败')
    }
  } catch (error) {
    console.error('创建题库失败:', error)
    message.error('创建失败，请稍后重试')
  } finally {
    createLoading.value = false
  }
}

// 页面加载时获取数据
onMounted(() => {
  loadQuestionBanks()
})
</script>

<style scoped>
/* 分类标签区域 */
.category-section {
  @apply relative;
}

.category-card {
  @apply bg-gradient-to-r from-blue-50 via-purple-50 to-indigo-50;
  @apply dark:from-blue-900/20 dark:via-purple-900/20 dark:to-indigo-900/20;
  @apply rounded-2xl p-5 border border-blue-100 dark:border-blue-800/30;
  @apply transition-all duration-300;
}

.category-icon-wrapper {
  @apply flex flex-col items-center gap-1 min-w-[60px];
}

.category-icon {
  @apply w-12 h-12 rounded-full bg-gradient-to-br from-blue-500 to-purple-600;
  @apply flex items-center justify-center text-white shadow-lg;
  @apply hover:scale-110 transition-transform duration-300 cursor-pointer;
}

.category-tag {
  @apply px-4 py-2 rounded-full text-sm font-medium;
  @apply bg-white dark:bg-gray-800 text-gray-600 dark:text-gray-300;
  @apply border border-gray-200 dark:border-gray-600;
  @apply hover:bg-blue-50 hover:text-blue-600 hover:border-blue-300;
  @apply dark:hover:bg-blue-900/30 dark:hover:text-blue-400 dark:hover:border-blue-600;
  @apply transition-all duration-200 cursor-pointer;
}

.category-tag-active {
  @apply bg-gradient-to-r from-blue-500 to-purple-600 text-white border-transparent;
  @apply hover:from-blue-600 hover:to-purple-700 hover:text-white;
  @apply shadow-md;
}

/* 题库卡片 */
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
  background-color: #374151 !important;
  @apply dark:border-gray-500;
}

.bank-icon {
  @apply w-12 h-12 rounded-xl flex items-center justify-center;
}

/* 题库标签 */
.bank-tag {
  @apply bg-orange-50 text-orange-600 border border-orange-200 rounded text-xs;
  @apply dark:bg-orange-900/30 dark:text-orange-400 dark:border-orange-700;
}

/* 深色模式下进度条样式 */
:deep(.ant-progress-bg) {
  @apply bg-blue-500;
}

:deep(.ant-progress-inner) {
  @apply bg-gray-200 dark:bg-gray-600;
}

/* 文本截断 */
.line-clamp-2 {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  min-height: 2.5rem;
}

/* 深色模式下的分页样式 */
:deep(.ant-pagination) {
  @apply transition-colors duration-300;
}

:deep(.ant-pagination-item) {
  @apply bg-white dark:bg-gray-700 border-gray-300 dark:border-gray-600;
  @apply transition-colors duration-300;
}

:deep(.ant-pagination-item a) {
  @apply text-gray-700 dark:text-gray-300;
}

/* 分页组件深色模式样式 */
:deep(.ant-pagination-item) {
  @apply bg-white dark:bg-gray-800 border-gray-300 dark:border-gray-600;
}

:deep(.ant-pagination-item a) {
  @apply text-gray-700 dark:text-gray-200;
}

:deep(.ant-pagination-item-active) {
  @apply bg-blue-500 dark:bg-blue-600 border-blue-500 dark:border-blue-600;
}

:deep(.ant-pagination-item-active a) {
  @apply text-white dark:text-white;
}

:deep(.ant-pagination-prev),
:deep(.ant-pagination-next) {
  @apply text-gray-700 dark:text-gray-200;
}

:deep(.ant-pagination-prev button),
:deep(.ant-pagination-next button) {
  @apply text-gray-700 dark:text-gray-200;
}

:deep(.ant-pagination-prev .ant-pagination-item-link),
:deep(.ant-pagination-next .ant-pagination-item-link) {
  @apply bg-white dark:bg-gray-800 border-gray-300 dark:border-gray-600 text-gray-700 dark:text-gray-200;
}

:deep(.ant-pagination-prev:hover .ant-pagination-item-link),
:deep(.ant-pagination-next:hover .ant-pagination-item-link) {
  @apply border-blue-500 dark:border-blue-400 text-blue-500 dark:text-blue-400;
}

:deep(.ant-pagination-disabled .ant-pagination-item-link) {
  @apply text-gray-400 dark:text-gray-600 border-gray-300 dark:border-gray-700;
}

:deep(.ant-pagination-total-text) {
  @apply text-gray-700 dark:text-gray-200;
}

:deep(.ant-select-selector) {
  @apply bg-white dark:bg-gray-800 border-gray-300 dark:border-gray-600 text-gray-700 dark:text-gray-200;
}

:deep(.ant-select-arrow) {
  @apply text-gray-700 dark:text-gray-200;
}

/* 标签页样式 */
:deep(.ant-tabs-nav) {
  @apply mb-0;
}

:deep(.ant-tabs-tab) {
  @apply text-gray-600 dark:text-gray-400;
}

:deep(.ant-tabs-tab-active) {
  @apply text-blue-600 dark:text-blue-400;
}

:deep(.ant-tabs-tab:hover) {
  @apply text-blue-500 dark:text-blue-300;
}

:deep(.ant-tabs-ink-bar) {
  @apply bg-blue-600 dark:bg-blue-400;
}

:deep(.ant-tabs-nav::before) {
  @apply border-gray-200 dark:border-gray-700;
}
</style>

