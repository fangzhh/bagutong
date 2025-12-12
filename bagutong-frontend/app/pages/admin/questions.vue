<template>
  <div class="min-h-screen bg-gray-50 dark:bg-gray-900 py-8">
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
      <!-- 顶部标题和操作栏 -->
      <div class="flex items-center justify-between mb-6">
        <div>
          <h1 class="text-2xl font-bold text-gray-900 dark:text-gray-100 mb-1">
            题目管理
          </h1>
          <p class="text-sm text-gray-500 dark:text-gray-400">
            全局题目后台管理，支持按标题、难度、标签查看和维护题目，并显示所属题库
          </p>
        </div>
        <div class="flex items-center space-x-3" v-if="isAdmin">
          <a-button
            type="primary"
            class="action-btn-primary"
            @click="handleAddQuestion"
          >
            <template #icon>
              <PlusOutlined />
            </template>
            新建题目
          </a-button>
        </div>
      </div>

      <!-- 非管理员提示 -->
      <a-result
        v-if="!isAdmin"
        status="403"
        title="无权限访问"
        sub-title="该页面仅限管理员访问，请使用管理员账号登录。"
      />

      <template v-else>
        <!-- 筛选区域：单一搜索框 -->
        <div class="filter-card mb-6">
          <div class="flex flex-col md:flex-row md:items-center md:space-x-4 space-y-3 md:space-y-0">
            <a-input
              v-model:value="searchForm.title"
              size="large"
              placeholder="输入题目标题关键字，快速定位需要管理的题目"
              allow-clear
              @pressEnter="loadData"
            />
            <div class="flex space-x-3 md:w-auto w-full md:justify-end">
              <a-button
                type="primary"
                class="flex-1 md:flex-none md:px-6"
                size="large"
                @click="loadData"
              >
                查询
              </a-button>
              <a-button
                class="flex-1 md:flex-none md:px-6 reset-btn"
                size="large"
                @click="handleReset"
              >
                重置
              </a-button>
            </div>
          </div>
        </div>

        <!-- 列表区域 -->
        <div class="question-list-card">
          <a-table
            row-key="id"
            :columns="columns"
            :data-source="list"
            :loading="loading"
            :pagination="paginationConfig"
            @change="handleTableChange"
          >
            <template #bodyCell="{ column, record }">
              <!-- 标题列 -->
              <template v-if="column.key === 'title'">
                <div>
                  <div class="font-medium text-gray-900 dark:text-gray-100 mb-1">
                    {{ record.title }}
                  </div>
                  <div class="text-xs text-gray-500 dark:text-gray-400 line-clamp-2">
                    {{ record.content || '暂无内容预览' }}
                  </div>
                </div>
              </template>

              <!-- 标签列 -->
              <template v-else-if="column.key === 'tags'">
                <div class="flex flex-wrap gap-1">
                  <a-tag
                    v-for="tag in record.tags || []"
                    :key="tag"
                    class="text-xs"
                  >
                    {{ tag }}
                  </a-tag>
                  <span
                    v-if="!record.tags || record.tags.length === 0"
                    class="text-gray-400 text-xs"
                  >
                    无标签
                  </span>
                </div>
              </template>

              <!-- 难度列 -->
              <template v-else-if="column.key === 'difficulty'">
                <span
                  class="difficulty-tag"
                  :class="{
                    'difficulty-easy': getDifficultyText(record.difficulty) === '简单',
                    'difficulty-medium': getDifficultyText(record.difficulty) === '中等',
                    'difficulty-hard': getDifficultyText(record.difficulty) === '困难',
                  }"
                >
                  {{ getDifficultyText(record.difficulty) }}
                </span>
              </template>

              <!-- 所属题库列 -->
              <template v-else-if="column.key === 'bank'">
                <div class="text-sm text-gray-700 dark:text-gray-300">
                  <span v-if="record.questionBankTitle">
                    {{ record.questionBankTitle }}
                  </span>
                  <span v-else-if="record.questionBankId">
                    题库 ID：{{ record.questionBankId }}
                  </span>
                  <span v-else class="text-gray-400 text-xs">未关联题库</span>
                </div>
              </template>

              <!-- 创建时间 -->
              <template v-else-if="column.key === 'createTime'">
                <span class="text-gray-500 dark:text-gray-400 text-xs">
                  {{ record.createTime || '-' }}
                </span>
              </template>

              <!-- 操作列 -->
              <template v-else-if="column.key === 'action'">
                <div class="flex items-center space-x-2">
                  <a-button type="link" size="small" @click="goDetail(record)">
                    查看
                  </a-button>
                  <a-button type="link" size="small" @click="goPractice(record)">
                    练习
                  </a-button>
                  <a-divider type="vertical" />
                  <a-button type="link" size="small" @click="handleEditQuestion(record)">
                    编辑
                  </a-button>
                  <a-button type="link" danger size="small" @click="handleDeleteQuestion(record)">
                    删除
                  </a-button>
                </div>
              </template>
            </template>
          </a-table>
        </div>

        <!-- 新建 / 编辑题目弹窗（简单版） -->
        <a-modal
          v-model:open="editVisible"
          :title="editingQuestion?.id ? '编辑题目' : '新建题目'"
          :confirm-loading="saving"
          destroy-on-close
          @ok="handleSaveQuestion"
        >
          <a-form :model="editForm" layout="vertical">
            <a-form-item label="题目标题" required>
              <a-input v-model:value="editForm.title" placeholder="请输入题目标题" />
            </a-form-item>
            <a-form-item label="题目内容">
              <a-textarea
                v-model:value="editForm.content"
                :rows="4"
                placeholder="请输入题目内容"
              />
            </a-form-item>
            <a-form-item label="参考答案">
              <a-textarea
                v-model:value="editForm.answer"
                :rows="4"
                placeholder="请输入参考答案（可选）"
              />
            </a-form-item>
            <a-form-item label="难度">
              <a-select
                v-model:value="editForm.difficulty"
                placeholder="请选择难度"
                allow-clear
              >
                <a-select-option value="easy">简单</a-select-option>
                <a-select-option value="medium">中等</a-select-option>
                <a-select-option value="hard">困难</a-select-option>
              </a-select>
            </a-form-item>
            <a-form-item label="标签（用英文逗号分隔）">
              <a-input
                v-model:value="editTagsInput"
                placeholder="例如：数组,指针,算法"
              />
            </a-form-item>
          </a-form>
        </a-modal>
      </template>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { PlusOutlined } from '@ant-design/icons-vue'
import type { TableProps } from 'ant-design-vue'
import { Modal, message } from 'ant-design-vue'
import { listQuestionByPage, addQuestion, updateQuestion, deleteQuestion, type QuestionVO, type QuestionQueryRequest } from '~/api/question'
import { useUser } from '~/composables/useUser'

const router = useRouter()
const { isAdmin } = useUser()

// 列表数据
const list = ref<(QuestionVO & { questionBankId?: number | string; questionBankTitle?: string })[]>([])
const loading = ref(false)

// 查询条件
const searchForm = ref<QuestionQueryRequest>({
  current: 1,
  pageSize: 10,
  title: '',
  difficulty: undefined,
})

// 分页信息
const total = ref(0)

const paginationConfig = computed(() => ({
  current: searchForm.value.current,
  pageSize: searchForm.value.pageSize,
  total: total.value,
  showSizeChanger: true,
  showQuickJumper: true,
  showTotal: (t: number) => `共 ${t} 道题目`,
}))

// 表格列
const columns = [
  {
    title: '题目',
    dataIndex: 'title',
    key: 'title',
    width: '32%',
  },
  {
    title: '标签',
    dataIndex: 'tags',
    key: 'tags',
    width: '20%',
  },
  {
    title: '难度',
    dataIndex: 'difficulty',
    key: 'difficulty',
    width: '10%',
  },
  {
    title: '所属题库',
    dataIndex: 'bank',
    key: 'bank',
    width: '18%',
  },
  {
    title: '创建时间',
    dataIndex: 'createTime',
    key: 'createTime',
    width: '12%',
  },
  {
    title: '操作',
    key: 'action',
    width: '8%',
  },
]

// 加载数据
const loadData = async () => {
  if (!isAdmin.value) return

  loading.value = true
  try {
    const res = await listQuestionByPage({
      current: searchForm.value.current,
      pageSize: searchForm.value.pageSize,
      title: searchForm.value.title || undefined,
      difficulty: searchForm.value.difficulty || undefined,
    })
    if (res.code === 0 && res.data) {
      list.value = res.data.records || []
      total.value = Number(res.data.total || 0)
    }
  } finally {
    loading.value = false
  }
}

// 表格切换
const handleTableChange: TableProps['onChange'] = pag => {
  searchForm.value.current = pag.current || 1
  searchForm.value.pageSize = pag.pageSize || 10
  loadData()
}

// 重置
const handleReset = () => {
  searchForm.value = {
    current: 1,
    pageSize: 10,
    title: '',
    difficulty: undefined,
  }
  loadData()
}

// 跳转详情
const goDetail = (q: QuestionVO) => {
  router.push(`/questions/${q.id}`)
}

// 跳转练习
const goPractice = (q: QuestionVO) => {
  router.push(`/practice?questionId=${q.id}`)
}

// 新建 / 编辑题目弹窗
const editVisible = ref(false)
const saving = ref(false)
const editingQuestion = ref<QuestionVO | null>(null)

const editForm = ref({
  id: undefined as number | undefined,
  title: '',
  content: '',
  answer: '',
  tags: [] as string[],
  difficulty: undefined as string | undefined,
})

const editTagsInput = ref('')

const syncTagsFromInput = () => {
  if (!editTagsInput.value) {
    editForm.value.tags = []
    return
  }
  editForm.value.tags = editTagsInput.value
    .split(',')
    .map(t => t.trim())
    .filter(Boolean)
}

// 新建题目
const handleAddQuestion = () => {
  editingQuestion.value = null
  editForm.value = {
    id: undefined,
    title: '',
    content: '',
    answer: '',
    tags: [],
    difficulty: undefined,
  }
  editTagsInput.value = ''
  editVisible.value = true
}

// 编辑题目
const handleEditQuestion = (q: QuestionVO) => {
  editingQuestion.value = q
  editForm.value = {
    id: q.id,
    title: q.title,
    content: q.content || '',
    answer: q.answer || '',
    tags: q.tags || [],
    difficulty: q.difficulty || undefined,
  }
  editTagsInput.value = (q.tags || []).join(',')
  editVisible.value = true
}

// 保存题目
const handleSaveQuestion = async () => {
  if (!editForm.value.title) {
    message.warning('请填写题目标题')
    return
  }

  syncTagsFromInput()

  saving.value = true
  try {
    if (editingQuestion.value && editingQuestion.value.id) {
      const res = await updateQuestion({
        id: editingQuestion.value.id,
        title: editForm.value.title,
        content: editForm.value.content,
        answer: editForm.value.answer,
        tags: editForm.value.tags,
        difficulty: editForm.value.difficulty,
      })
      if (res.code === 0 && res.data) {
        message.success('更新题目成功')
        editVisible.value = false
        await loadData()
      }
    } else {
      const res = await addQuestion({
        title: editForm.value.title,
        content: editForm.value.content,
        answer: editForm.value.answer,
        tags: editForm.value.tags,
        difficulty: editForm.value.difficulty,
      })
      if (res.code === 0 && res.data) {
        message.success('创建题目成功')
        editVisible.value = false
        await loadData()
      }
    }
  } finally {
    saving.value = false
  }
}

// 删除题目
const handleDeleteQuestion = (q: QuestionVO) => {
  Modal.confirm({
    title: '确认删除该题目？',
    content: '删除后不可恢复，请谨慎操作。',
    okText: '删除',
    okType: 'danger',
    cancelText: '取消',
    async onOk() {
      try {
        const res = await deleteQuestion(q.id)
        if (res.code === 0 && res.data) {
          message.success('删除成功')
          await loadData()
        }
      } catch (error) {
        // 错误提示由请求封装统一处理
      }
    },
  })
}

// 难度显示
const getDifficultyColor = (difficulty?: string) => {
  if (!difficulty) return 'default'
  const map: Record<string, string> = {
    easy: 'success',
    medium: 'warning',
    hard: 'error',
  }
  return map[difficulty] || 'default'
}

const getDifficultyText = (difficulty?: string) => {
  if (!difficulty) return '中等'
  const map: Record<string, string> = {
    easy: '简单',
    medium: '中等',
    hard: '困难',
  }
  return map[difficulty] || '中等'
}

onMounted(() => {
  if (isAdmin.value) {
    loadData()
  }
})
</script>

<style scoped>
.filter-card {
  @apply relative overflow-hidden;
  @apply bg-white/90 dark:bg-gray-900/80;
  @apply rounded-2xl p-5 sm:p-6 shadow-sm;
  @apply border border-gray-100 dark:border-gray-700;
  @apply backdrop-blur-sm;
  @apply transition-colors duration-300;
}

.question-list-card {
  @apply bg-white dark:bg-gray-800 rounded-2xl p-6 shadow-sm;
  @apply border border-gray-100 dark:border-gray-700;
  @apply transition-colors duration-300;
}

.action-btn-primary {
  @apply bg-gradient-to-r from-blue-600 to-purple-600;
  @apply hover:from-blue-700 hover:to-purple-700;
  @apply border-0 shadow-lg hover:shadow-xl;
  @apply transition-all duration-200;
}

/* 重置按钮 - 深色主题样式（与其它页面统一） */
.reset-btn {
  @apply bg-white text-gray-800 border-gray-300;
  @apply dark:bg-gray-800 dark:text-gray-200 dark:border-gray-600;
  @apply transition-all duration-200;
}

.reset-btn:hover {
  @apply bg-gray-100 text-blue-600 border-blue-500;
  @apply dark:bg-gray-700 dark:text-blue-300 dark:border-blue-400;
}

/* 难度标签 - 与题库页面保持一致 */
.difficulty-tag {
  @apply inline-block px-3 py-1 rounded text-xs font-medium;
}

.difficulty-easy {
  @apply bg-green-200 text-green-800 dark:bg-green-900/60 dark:text-green-300;
}

.difficulty-medium {
  @apply bg-yellow-200 text-yellow-800 dark:bg-yellow-900/60 dark:text-yellow-300;
}

.difficulty-hard {
  @apply bg-red-200 text-red-800 dark:bg-red-900/60 dark:text-red-300;
}

/* 表格深色模式优化 */
:deep(.ant-table),
:deep(.ant-table-container),
:deep(.ant-table-content),
:deep(.ant-table-body) {
  @apply bg-white dark:bg-gray-800;
}

:deep(.ant-table-thead > tr > th) {
  @apply bg-gray-100 dark:bg-gray-700/60;
  @apply text-gray-900 dark:text-gray-200;
  @apply border-gray-200 dark:border-gray-600;
}

:deep(.ant-table-tbody > tr > td) {
  @apply bg-white dark:bg-gray-800;
  @apply text-gray-800 dark:text-gray-200;
  @apply border-gray-100 dark:border-gray-700;
}

:deep(.ant-table-tbody > tr:hover > td) {
  @apply bg-gray-50 dark:bg-gray-700;
}

:deep(.ant-table-placeholder) {
  @apply bg-white dark:bg-gray-800;
  @apply text-gray-500 dark:text-gray-400;
}

/* 分页深色模式 */
:deep(.ant-pagination-item) {
  @apply bg-white dark:bg-gray-700;
  @apply border-gray-300 dark:border-gray-600;
}

:deep(.ant-pagination-item a) {
  @apply text-gray-700 dark:text-gray-300;
}

:deep(.ant-pagination-item-active) {
  @apply bg-blue-500 dark:bg-blue-600;
  @apply border-blue-500 dark:border-blue-500;
}

:deep(.ant-pagination-item-active a) {
  @apply text-white;
}

:deep(.ant-pagination-total-text),
:deep(.ant-pagination-options) {
  @apply text-gray-600 dark:text-gray-300;
}

/* 输入框和选择器样式（与题库详情页保持一致） */
:deep(.ant-input) {
  @apply bg-white dark:bg-gray-700;
  @apply border-gray-300 dark:border-gray-600;
  @apply text-gray-900 dark:text-gray-400 !important;
}

:deep(.ant-input:focus) {
  @apply bg-white dark:bg-gray-700;
  @apply border-blue-500 dark:border-blue-400;
}

:deep(.ant-input::placeholder) {
  @apply text-gray-400 dark:text-gray-400;
}

:deep(.ant-input-search) {
  @apply bg-white dark:bg-gray-700;
}

:deep(.ant-input-search .ant-input) {
  @apply bg-white dark:bg-gray-700;
  @apply text-gray-900 dark:text-white;
}

:deep(.ant-input-search-button) {
  @apply bg-blue-500 dark:bg-blue-500;
  @apply border-blue-500 dark:border-blue-500;
}

:deep(.ant-input-search-button:hover) {
  @apply bg-blue-600 dark:bg-blue-400;
  @apply border-blue-600 dark:border-blue-400;
}

:deep(.ant-input-search-button .anticon) {
  @apply text-white dark:text-white;
}

:deep(.ant-input-affix-wrapper) {
  @apply bg-white dark:bg-gray-700;
  @apply border-gray-300 dark:border-gray-600;
}

:deep(.ant-input-affix-wrapper:focus),
:deep(.ant-input-affix-wrapper-focused) {
  @apply bg-white dark:bg-gray-700;
  @apply border-blue-500 dark:border-blue-400;
}

/* 选择器样式 */
:deep(.ant-select) {
  @apply text-gray-900 dark:text-gray-400 !important;
}

:deep(.ant-select:not(.ant-select-disabled) .ant-select-selector) {
  @apply bg-white dark:bg-gray-700 !important;
  @apply border-gray-300 dark:border-gray-600;
  @apply transition-all duration-200;
}

:deep(.ant-select-open .ant-select-selector) {
  @apply border-blue-500 dark:border-blue-400 !important;
  @apply shadow-sm !important;
}

:deep(.ant-select-selection-item),
:deep(.ant-select-selection-placeholder) {
  @apply text-gray-900 dark:text-gray-400 !important;
}

:deep(.ant-select-selection-placeholder) {
  @apply text-gray-400 dark:text-gray-400 !important;
}

:deep(.ant-select-arrow) {
  @apply text-gray-400 dark:text-gray-400 !important;
}
</style>
