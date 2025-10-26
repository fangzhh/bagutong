# API 使用文档

## 概述

本项目已经完成了完整的 API 请求封装，包括：

- ✅ 统一的请求方法（GET、POST、PUT、DELETE）
- ✅ 全局错误处理
- ✅ 请求/响应拦截器
- ✅ Token 自动携带
- ✅ 错误提示
- ✅ 成功提示
- ✅ 文件上传/下载

## 文件结构

```
app/
├── utils/
│   └── request.ts           # 请求工具类
├── api/
│   ├── user.ts              # 用户相关 API
│   └── question.ts          # 题目相关 API
├── composables/
│   └── useUser.ts           # 用户状态管理
└── plugins/
    └── error-handler.ts     # 全局错误处理插件
```

## 基础配置

### 环境变量

在 `.env.development` 和 `.env.production` 中配置：

```bash
# API 基础地址
NUXT_PUBLIC_API_BASE_URL=http://localhost:8101/api

# 应用标题
NUXT_PUBLIC_APP_TITLE=八股通

# 是否开启 Mock 数据
NUXT_PUBLIC_ENABLE_MOCK=false
```

### 后端响应格式

后端统一返回格式：

```typescript
{
  code: number      // 状态码，0 表示成功
  data: any         // 返回数据
  message: string   // 提示信息
}
```

### 错误码

```typescript
enum ErrorCode {
  SUCCESS = 0,              // 成功
  PARAMS_ERROR = 40000,     // 请求参数错误
  NOT_LOGIN_ERROR = 40100,  // 未登录
  NO_AUTH_ERROR = 40101,    // 无权限
  NOT_FOUND_ERROR = 40400,  // 请求数据不存在
  FORBIDDEN_ERROR = 40300,  // 禁止访问
  SYSTEM_ERROR = 50000,     // 系统内部异常
  OPERATION_ERROR = 50001,  // 操作失败
}
```

## 使用方法

### 1. 基础请求

#### GET 请求

```typescript
import { get } from '~/utils/request'

// 基础用法
const response = await get('/user/list')

// 带参数
const response = await get('/user/get', { id: 1 })

// 带配置
const response = await get('/user/list', { page: 1 }, {
  showError: true,  // 显示错误提示
})
```

#### POST 请求

```typescript
import { post } from '~/utils/request'

// 基础用法
const response = await post('/user/add', {
  userName: '张三',
  userAccount: 'zhangsan'
})

// 带配置
const response = await post('/user/login', loginForm, {
  showError: true,
  showSuccess: true,
  successMessage: '登录成功'
})
```

#### PUT 请求

```typescript
import { put } from '~/utils/request'

const response = await put('/user/update', {
  id: 1,
  userName: '李四'
})
```

#### DELETE 请求

```typescript
import { del } from '~/utils/request'

const response = await del('/user/delete', { id: 1 })
```

### 2. 使用封装的 API

推荐使用已封装的 API 方法，更加类型安全和便捷。

#### 用户相关

```typescript
import { userLogin, getCurrentUser, userLogout } from '~/api/user'

// 登录
const loginUser = async () => {
  const res = await userLogin({
    userAccount: 'admin',
    userPassword: '12345678'
  })
  if (res.code === 0) {
    console.log('登录成功', res.data)
  }
}

// 获取当前用户
const fetchUser = async () => {
  const res = await getCurrentUser()
  if (res.code === 0) {
    console.log('当前用户', res.data)
  }
}

// 退出登录
const logout = async () => {
  await userLogout()
}
```

#### 题目相关

```typescript
import { 
  listQuestionByPage, 
  getQuestionById,
  addQuestion 
} from '~/api/question'

// 获取题目列表
const fetchQuestions = async () => {
  const res = await listQuestionByPage({
    current: 1,
    pageSize: 10,
    category: 'Java'
  })
  if (res.code === 0) {
    console.log('题目列表', res.data.records)
  }
}

// 获取题目详情
const fetchQuestion = async (id: number) => {
  const res = await getQuestionById(id)
  if (res.code === 0) {
    console.log('题目详情', res.data)
  }
}

// 添加题目
const createQuestion = async () => {
  const res = await addQuestion({
    title: '什么是 Java 多态？',
    content: '请详细说明',
    answer: '多态是...',
    tags: ['Java', '面向对象'],
    difficulty: 'medium',
    category: 'Java'
  })
  if (res.code === 0) {
    console.log('添加成功', res.data)
  }
}
```

### 3. 使用 Composable

#### 用户状态管理

```vue
<script setup lang="ts">
const { currentUser, isLogin, login, logout } = useUser()

// 登录
const handleLogin = async () => {
  const success = await login({
    userAccount: 'admin',
    userPassword: '12345678'
  })
  if (success) {
    console.log('登录成功', currentUser.value)
  }
}

// 退出登录
const handleLogout = async () => {
  await logout()
}
</script>

<template>
  <div>
    <div v-if="isLogin">
      欢迎，{{ currentUser?.userName }}
      <button @click="handleLogout">退出</button>
    </div>
    <div v-else>
      <button @click="handleLogin">登录</button>
    </div>
  </div>
</template>
```

### 4. 在页面中使用

```vue
<script setup lang="ts">
import { listQuestionByPage } from '~/api/question'
import type { QuestionVO } from '~/api/question'

const questions = ref<QuestionVO[]>([])
const loading = ref(false)
const total = ref(0)

// 获取题目列表
const fetchQuestions = async () => {
  loading.value = true
  try {
    const res = await listQuestionByPage({
      current: 1,
      pageSize: 10
    })
    if (res.code === 0) {
      questions.value = res.data.records
      total.value = res.data.total
    }
  } catch (error) {
    console.error('获取题目列表失败', error)
  } finally {
    loading.value = false
  }
}

// 页面加载时获取数据
onMounted(() => {
  fetchQuestions()
})
</script>

<template>
  <div>
    <LoadingSpinner v-if="loading" text="加载中..." />
    <div v-else>
      <div v-for="question in questions" :key="question.id">
        {{ question.title }}
      </div>
    </div>
  </div>
</template>
```

### 5. 文件上传

```typescript
import { upload } from '~/utils/request'

const handleUpload = async (file: File) => {
  const res = await upload('/file/upload', file, {
    showSuccess: true,
    successMessage: '上传成功'
  })
  if (res.code === 0) {
    console.log('文件地址', res.data)
  }
}
```

### 6. 文件下载

```typescript
import { download } from '~/utils/request'

const handleDownload = async () => {
  await download('/file/download', 'filename.pdf', {
    id: 1
  })
}
```

## 请求配置选项

```typescript
interface RequestOptions {
  // 是否显示错误提示（默认 true）
  showError?: boolean
  
  // 是否显示成功提示（默认 false）
  showSuccess?: boolean
  
  // 成功提示文字
  successMessage?: string
  
  // 是否需要 token（默认 true）
  needToken?: boolean
}
```

## 错误处理

### 自动错误处理

请求失败时会自动显示错误提示，无需手动处理。

```typescript
// 自动显示错误提示
const res = await userLogin(loginForm)
```

### 手动错误处理

如果需要自定义错误处理，可以关闭自动提示：

```typescript
try {
  const res = await userLogin(loginForm, {
    showError: false  // 关闭自动错误提示
  })
  if (res.code === 0) {
    // 成功处理
  }
} catch (error) {
  // 自定义错误处理
  console.error('登录失败', error)
  message.error('自定义错误提示')
}
```

## 全局错误处理

项目已配置全局错误处理插件 `app/plugins/error-handler.ts`，会自动捕获：

- Vue 组件错误
- 未捕获的 Promise 错误
- 全局 JavaScript 错误

## 最佳实践

### 1. 使用 TypeScript 类型

```typescript
import type { UserVO, UserLoginRequest } from '~/api/user'

const loginForm: UserLoginRequest = {
  userAccount: 'admin',
  userPassword: '12345678'
}

const user: UserVO | null = null
```

### 2. 统一错误处理

```typescript
const fetchData = async () => {
  try {
    const res = await listQuestionByPage({ current: 1, pageSize: 10 })
    if (res.code === 0) {
      // 成功处理
    }
  } catch (error) {
    // 错误已被全局处理，这里可以做额外处理
    console.error(error)
  }
}
```

### 3. 使用 Loading 状态

```typescript
const loading = ref(false)

const fetchData = async () => {
  loading.value = true
  try {
    const res = await listQuestionByPage({ current: 1, pageSize: 10 })
    // 处理数据
  } finally {
    loading.value = false
  }
}
```

### 4. 分页处理

```typescript
const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0
})

const fetchData = async () => {
  const res = await listQuestionByPage({
    current: pagination.current,
    pageSize: pagination.pageSize
  })
  if (res.code === 0) {
    pagination.total = res.data.total
  }
}
```

## 常见问题

### Q: 如何修改 API 基础地址？

A: 修改 `.env.development` 或 `.env.production` 中的 `NUXT_PUBLIC_API_BASE_URL`。

### Q: 如何添加新的 API？

A: 在 `app/api/` 目录下创建新文件，参考 `user.ts` 或 `question.ts` 的写法。

### Q: 如何处理 Token？

A: Token 会自动从 Cookie 中读取并添加到请求头，登录成功后会自动保存。

### Q: 如何自定义错误提示？

A: 设置 `showError: false` 并在 catch 中自定义处理。

## 总结

本项目的 API 封装提供了：

- ✅ 类型安全的 API 调用
- ✅ 自动错误处理和提示
- ✅ 统一的请求/响应格式
- ✅ Token 自动管理
- ✅ 完善的错误处理机制
- ✅ 开发友好的使用方式

建议在开发时优先使用封装好的 API 方法，保持代码的一致性和可维护性。

