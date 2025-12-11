<template>
  <div class="min-h-screen bg-gray-50 dark:bg-gray-900 py-8">
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
      <!-- 顶部标题和操作栏 -->
      <div class="flex items-center justify-between mb-6">
        <div>
          <h1 class="text-2xl font-bold text-gray-900 dark:text-gray-100 mb-1">
            我的题库
          </h1>
          <p class="text-sm text-gray-500 dark:text-gray-400">
            查看和管理你自己创建的题库，可编辑题库信息并进入题目练习
          </p>
        </div>
        <div class="flex items-center space-x-3" v-if="isLogin">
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

      <!-- 未登录提示 -->
      <a-result
        v-if="!isLogin"
        status="403"
        title="请先登录"
        sub-title="登录后即可管理你自己的题库。"
      >
        <template #extra>
          <a-button type="primary" @click="goLogin">
            去登录
          </a-button>
        </template>
      </a-result>

      <template v-else>
        <!-- 筛选区域：单一搜索框 -->
        <div class="filter-card mb-6">
          <div class="flex flex-col md:flex-row md:items-center md:space-x-4 space-y-3 md:space-y-0">
            <a-input
              v-model:value="searchForm.title"
              size="large"
              placeholder="输入题库标题关键字，快速找到你要操作的题库"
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
                  <a-button type="link" size="small" @click="goPractice(record)">
                    开始练习
                  </a-button>
                  <a-divider type="vertical" />
                  <a-button type="link" size="small" @click="handleEditBank(record)">
                    编辑
                  </a-button>
                </div>
              </template>
            </template>
          </a-table>
        </div>

        <!-- 新建 / 编辑题库弹窗 -->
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
import { message } from 'ant-design-vue'
import { listMyQuestionBankByPage, addQuestionBank, editQuestionBank, type QuestionBankVO, type QuestionBankQueryRequest, type QuestionBankAddRequest, type QuestionBankEditRequest } from '~/api/question'
import { useUser } from '~/composables/useUser'

const router = useRouter()
const { isLogin } = useUser()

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
    width: '50%',
  },
  {
    title: '题目数',
    dataIndex: 'questionCount',
    key: 'questionCount',
    width: '15%',
  },
  {
    title: '创建时间',
    dataIndex: 'createTime',
    key: 'createTime',
    width: '20%',
  },
  {
    title: '操作',
    key: 'action',
    width: '15%',
  },
]

// 加载数据
const loadData = async () => {
  if (!isLogin.value) {
    return
  }
  loading.value = true
  try {
    const res = await listMyQuestionBankByPage({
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

// 跳转登录
const goLogin = () => {
  router.push('/login')
}

// 跳转详情
const goDetail = (bank: QuestionBankVO) => {
  router.push(`/question-bank/${bank.id}`)
}

// 跳转练习
const goPractice = (bank: QuestionBankVO) => {
  router.push(`/practice?bankId=${bank.id}`)
}

// 新建 / 编辑题库弹窗状态
const editVisible = ref(false)
const saving = ref(false)
const editingBank = ref<QuestionBankVO | null>(null)

const editForm = ref<QuestionBankAddRequest | QuestionBankEditRequest>({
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

// 保存题库
const handleSaveBank = async () => {
  if (!editForm.value.title) {
    message.warning('请填写题库标题')
    return
  }

  // 编辑自己的题库
  if (editingBank.value && editingBank.value.id) {
    saving.value = true
    try {
      const res = await editQuestionBank(editForm.value as QuestionBankEditRequest)
      if (res.code === 0 && res.data) {
        message.success('保存成功')
        editVisible.value = false
        await loadData()
      }
    } finally {
      saving.value = false
    }
    return
  }

  // 新建题库（归当前登录用户所有）
  saving.value = true
  try {
    const res = await addQuestionBank(editForm.value as QuestionBankAddRequest)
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
  if (isLogin.value) {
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

/* 重置按钮 - 深色主题样式 */
.reset-btn {
  @apply bg-white text-gray-800 border-gray-300;
  @apply dark:bg-gray-800 dark:text-gray-200 dark:border-gray-600;
  @apply transition-all duration-200;
}

.reset-btn:hover {
  @apply bg-gray-100 text-blue-600 border-blue-500;
  @apply dark:bg-gray-700 dark:text-blue-300 dark:border-blue-400;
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
  @apply transition-colors duration-200;
}

:deep(.ant-table-placeholder:hover) {
  @apply bg-gray-50 dark:bg-gray-700;
}

/* 空状态图标和文字颜色（No data） */
:deep(.ant-table-empty .ant-empty) {
  @apply text-gray-400 dark:text-gray-500;
}

:deep(.ant-table-empty .ant-empty-image svg) {
  @apply text-gray-300 dark:text-gray-600 fill-current;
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
