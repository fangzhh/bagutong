<template>
  <div class="min-h-screen bg-gray-50 dark:bg-gray-900 py-8">
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
      <!-- 顶部标题和操作栏 -->
      <div class="flex items-center justify-between mb-6">
        <div>
          <h1 class="text-2xl font-bold text-gray-900 dark:text-gray-100 mb-1">
            题库管理
          </h1>
          <p class="text-sm text-gray-500 dark:text-gray-400">
            管理平台中的所有题库，支持搜索、分页、跳转详情以及题目管理
          </p>
        </div>
        <div class="flex items-center space-x-3">
          <a-button
            class="action-btn"
            @click="handleBack"
          >
            返回题库列表
          </a-button>
          <a-button
            type="primary"
            class="action-btn-primary"
            @click="handleAddBank"
          >
            <template #icon>
              <PlusOutlined />
            </template>
            新建题库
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
              placeholder="输入题库标题关键字，快速定位需要管理的题库"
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
              <!-- 标题列：带描述 -->
              <template v-if="column.key === 'title'">
                <div>
                  <div class="font-medium text-gray-900 dark:text-gray-100 mb-1">
                    {{ record.title }}
                  </div>
                  <div class="text-xs text-gray-500 dark:text-gray-400 line-clamp-2">
                    {{ record.description || '暂无描述' }}
                  </div>
                </div>
              </template>

              <!-- 题目数 -->
              <template v-else-if="column.key === 'questionCount'">
                <span class="text-gray-700 dark:text-gray-300">
                  {{ record.questionCount ?? 0 }}
                </span>
              </template>

              <!-- 浏览量 -->
              <template v-else-if="column.key === 'viewCount'">
                <span class="text-gray-700 dark:text-gray-300">
                  {{ record.viewCount ?? 0 }}
                </span>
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
                    查看详情
                  </a-button>
                  <a-button type="link" size="small" @click="goManageQuestions(record)">
                    管理题目
                  </a-button>
                  <a-divider type="vertical" />
                  <a-button type="link" size="small" @click="handleEditBank(record)">
                    编辑
                  </a-button>
                  <a-button type="link" danger size="small" @click="handleDeleteBank(record)">
                    删除
                  </a-button>
                </div>
              </template>
            </template>
          </a-table>
        </div>

        <!-- 新建 / 编辑题库弹窗（简单版） -->
        <a-modal
          v-model:open="editVisible"
          :title="editingBank?.id ? '编辑题库' : '新建题库'"
          :confirm-loading="saving"
          destroy-on-close
          @ok="handleSaveBank"
        >
          <a-form
            :model="editForm"
            layout="vertical"
          >
            <a-form-item label="题库标题" required>
              <a-input v-model:value="editForm.title" placeholder="请输入题库标题" />
            </a-form-item>
            <a-form-item label="题库描述">
              <a-textarea
                v-model:value="editForm.description"
                :rows="4"
                placeholder="请输入题库描述"
              />
            </a-form-item>
          </a-form>
        </a-modal>
      </template>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { PlusOutlined } from '@ant-design/icons-vue'
import type { TableProps } from 'ant-design-vue'
import { Modal, message } from 'ant-design-vue'
import { listQuestionBankPage, addQuestionBank, updateQuestionBank, deleteQuestionBank, type QuestionBankVO, type QuestionBankQueryRequest, type QuestionBankAddRequest, type QuestionBankUpdateRequest } from '~/api/question'
import { useUser } from '~/composables/useUser'

const router = useRouter()
const { isAdmin } = useUser()

// 列表数据
const list = ref<QuestionBankVO[]>([])
const loading = ref(false)

// 查询条件
const searchForm = ref<QuestionBankQueryRequest>({
  current: 1,
  pageSize: 10,
  title: '',
})

// 分页信息
const total = ref(0)

const paginationConfig = computed(() => ({
  current: searchForm.value.current,
  pageSize: searchForm.value.pageSize,
  total: total.value,
  showSizeChanger: true,
  showQuickJumper: true,
  showTotal: (t: number) => `共 ${t} 个题库`,
}))

// 表格列
const columns = [
  {
    title: '题库信息',
    dataIndex: 'title',
    key: 'title',
    width: '40%',
  },
  {
    title: '题目数',
    dataIndex: 'questionCount',
    key: 'questionCount',
    width: '12%',
  },
  {
    title: '浏览量',
    dataIndex: 'viewCount',
    key: 'viewCount',
    width: '12%',
  },
  {
    title: '创建时间',
    dataIndex: 'createTime',
    key: 'createTime',
    width: '18%',
  },
  {
    title: '操作',
    key: 'action',
    width: '18%',
  },
]

// 加载数据
const loadData = async () => {
  if (!isAdmin.value) {
    return
  }
  loading.value = true
  try {
    const res = await listQuestionBankPage({
      current: searchForm.value.current,
      pageSize: searchForm.value.pageSize,
      title: searchForm.value.title || undefined,
    })
    if (res.code === 0 && res.data) {
      list.value = res.data.records || []
      total.value = Number(res.data.total || 0)
    }
  } finally {
    loading.value = false
  }
}

// 删除题库
const handleDeleteBank = (bank: QuestionBankVO) => {
  Modal.confirm({
    title: '确认删除该题库？',
    content: '删除后不可恢复，同时会影响题库下的题目，请谨慎操作。',
    okText: '删除',
    okType: 'danger',
    cancelText: '取消',
    async onOk() {
      try {
        const res = await deleteQuestionBank(bank.id)
        if (res.code === 0 && res.data) {
          message.success('删除题库成功')
          await loadData()
        }
      } catch (error) {
        // 错误提示由请求封装统一处理
      }
    },
  })
}

// 表格切换
const handleTableChange: TableProps['onChange'] = (pag) => {
  searchForm.value.current = pag.current || 1
  searchForm.value.pageSize = pag.pageSize || 10
  loadData()
}

// 重置搜索
const handleReset = () => {
  searchForm.value = {
    current: 1,
    pageSize: 10,
    title: '',
  }
  loadData()
}

// 返回
const handleBack = () => {
  router.push('/question-bank')
}

// 跳转详情
const goDetail = (bank: QuestionBankVO) => {
  router.push(`/question-bank/${bank.id}`)
}

// 跳转到题目管理（即当前题库详情页，配合管理员操作）
const goManageQuestions = (bank: QuestionBankVO) => {
  router.push(`/question-bank/${bank.id}`)
}

// 新建 / 编辑题库弹窗状态
const editVisible = ref(false)
const saving = ref(false)
const editingBank = ref<QuestionBankVO | null>(null)

const editForm = ref<QuestionBankAddRequest | QuestionBankUpdateRequest>({
  title: '',
  description: '',
  picture: '',
})

// 新建题库
const handleAddBank = () => {
  editingBank.value = null
  editForm.value = {
    title: '',
    description: '',
    picture: '',
  }
  editVisible.value = true
}

// 编辑题库
const handleEditBank = (bank: QuestionBankVO) => {
  editingBank.value = bank
  editForm.value = {
    id: Number(bank.id),
    title: bank.title,
    description: bank.description,
    picture: bank.picture,
  }
  editVisible.value = true
}

// 保存题库（新建 / 编辑）
const handleSaveBank = async () => {
  if (!editForm.value.title) {
    message.warning('请填写题库标题')
    return
  }
  if (editingBank.value && editingBank.value.id) {
    saving.value = true
    try {
      const res = await updateQuestionBank(editForm.value as QuestionBankUpdateRequest)
      if (res.code === 0 && res.data) {
        message.success('更新题库成功')
        editVisible.value = false
        await loadData()
      }
    } finally {
      saving.value = false
    }
    return
  }

  saving.value = true
  try {
    const res = await addQuestionBank(editForm.value)
    if (res.code === 0 && res.data) {
      message.success('创建题库成功')
      editVisible.value = false
      await loadData()
    }
  } finally {
    saving.value = false
  }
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

.action-btn {
  @apply bg-white text-gray-800 border-gray-300;
  @apply dark:bg-gray-800 dark:text-gray-100 dark:border-gray-600;
  @apply hover:bg-gray-50 hover:text-blue-600 hover:border-blue-500;
  @apply dark:hover:bg-gray-700 dark:hover:text-blue-300 dark:hover:border-blue-400;
  @apply transition-all duration-200;
}

/* 重置按钮 - 深色主题样式（与“我的题库”页一致） */
.reset-btn {
  @apply bg-white text-gray-800 border-gray-300;
  @apply dark:bg-gray-800 dark:text-gray-200 dark:border-gray-600;
  @apply transition-all duration-200;
}

.reset-btn:hover {
  @apply bg-gray-100 text-blue-600 border-blue-500;
  @apply dark:bg-gray-700 dark:text-blue-300 dark:border-blue-400;
}

.action-btn-primary {
  @apply bg-gradient-to-r from-blue-600 to-purple-600;
  @apply hover:from-blue-700 hover:to-purple-700;
  @apply border-0 shadow-lg hover:shadow-xl;
  @apply transition-all duration-200;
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
  @apply bg-gray-50 dark:bg-gray-800;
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

<!-- 全局样式：覆盖 Ant Design 默认表格 hover 颜色，仅作用于本页的题库管理表格 -->
<style>
  /* 深色模式下，题库管理表格行的基础背景和文字颜色，去掉过渡避免闪烁 */
  .dark .question-list-card .ant-table-tbody > tr > td {
    background-color: #020617 !important; /* 非 hover 行更深的灰色 */
    color: #e5e7eb !important;            /* 浅灰文字 */
    transition: none !important;
  }

  /* hover 行：略微变亮，仍然深灰，不会出现白色 */
  .dark .question-list-card .ant-table-tbody > tr:hover > td,
  .dark .question-list-card .ant-table-tbody > tr.ant-table-row-hover > td {
    background-color: #111827 !important; /* 深灰，比基础色略亮 */
    color: #f9fafb !important;            /* 更亮的文字 */
  }

  .dark .question-list-card .ant-table-tbody > tr:hover a,
  .dark .question-list-card .ant-table-tbody > tr:hover .ant-btn-link {
    color: #60a5fa !important;            /* 按钮/链接略亮一点的蓝色 */
  }
</style>
