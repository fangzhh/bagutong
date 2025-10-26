# API 集成完成总结

## ✅ 已完成的工作

### 1. 请求封装 (`app/utils/request.ts`)

完整的请求工具类，包含：

- ✅ **基础请求方法**
  - `get()` - GET 请求
  - `post()` - POST 请求
  - `put()` - PUT 请求
  - `del()` - DELETE 请求
  - `upload()` - 文件上传
  - `download()` - 文件下载

- ✅ **请求拦截器**
  - 自动添加请求头
  - 自动携带 Token
  - 请求日志打印（开发环境）

- ✅ **响应拦截器**
  - 统一响应格式处理
  - 自动错误提示
  - 自动成功提示
  - 响应日志打印（开发环境）

- ✅ **错误处理**
  - HTTP 错误处理
  - 业务错误处理
  - 未登录自动跳转
  - 友好的错误提示

### 2. API 接口定义

#### 用户相关 API (`app/api/user.ts`)

```typescript
// 用户登录
userLogin(data: UserLoginRequest)

// 用户注册
userRegister(data: UserRegisterRequest)

// 获取当前登录用户
getCurrentUser()

// 用户退出登录
userLogout()

// 分页获取用户列表
listUserByPage(data: UserQueryRequest)

// 根据 id 获取用户
getUserById(id: number)
```

#### 题目相关 API (`app/api/question.ts`)

```typescript
// 分页获取题目列表
listQuestionByPage(data: QuestionQueryRequest)

// 根据 id 获取题目
getQuestionById(id: number)

// 添加题目
addQuestion(data: QuestionAddRequest)

// 更新题目
updateQuestion(data: QuestionUpdateRequest)

// 删除题目
deleteQuestion(id: number)

// 分页获取题库列表
listQuestionBankByPage(data: QuestionBankQueryRequest)

// 根据 id 获取题库
getQuestionBankById(id: number)

// 获取题库下的题目列表
listQuestionByBankId(bankId: number, data: QuestionQueryRequest)
```

### 3. 状态管理 (`app/composables/useUser.ts`)

用户状态管理 Composable：

```typescript
const {
  currentUser,      // 当前登录用户
  isLogin,          // 是否已登录
  isAdmin,          // 是否是管理员
  fetchCurrentUser, // 获取用户信息
  login,            // 登录
  logout,           // 退出登录
  updateUser,       // 更新用户信息
} = useUser()
```

### 4. 全局错误处理 (`app/plugins/error-handler.ts`)

- ✅ Vue 错误处理
- ✅ Promise 错误处理
- ✅ 全局 JavaScript 错误处理
- ✅ Nuxt 错误处理

### 5. 环境配置

- ✅ `.env.development` - 开发环境配置
- ✅ `.env.production` - 生产环境配置
- ✅ `nuxt.config.ts` - 运行时配置

### 6. 登录页面 (`app/pages/login.vue`)

完整的登录页面，包含：

- ✅ 登录表单
- ✅ 表单验证
- ✅ 记住我功能
- ✅ 第三方登录入口
- ✅ 注册链接

### 7. 布局更新 (`app/layouts/default.vue`)

- ✅ 登录状态显示
- ✅ 用户信息下拉菜单
- ✅ 退出登录功能
- ✅ 自动获取用户信息

## 📁 文件结构

```
bagutong-frontend/
├── app/
│   ├── utils/
│   │   └── request.ts              # 请求工具类 ⭐
│   ├── api/
│   │   ├── user.ts                 # 用户 API ⭐
│   │   └── question.ts             # 题目 API ⭐
│   ├── composables/
│   │   └── useUser.ts              # 用户状态管理 ⭐
│   ├── plugins/
│   │   └── error-handler.ts        # 全局错误处理 ⭐
│   ├── pages/
│   │   └── login.vue               # 登录页面 ⭐
│   └── layouts/
│       └── default.vue             # 默认布局（已更新）⭐
├── .env.development                # 开发环境配置 ⭐
├── .env.production                 # 生产环境配置 ⭐
├── nuxt.config.ts                  # Nuxt 配置（已更新）⭐
├── API_USAGE.md                    # API 使用文档 📖
└── API_INTEGRATION.md              # 本文档 📖
```

## 🎯 核心特性

### 1. 类型安全

所有 API 都有完整的 TypeScript 类型定义：

```typescript
interface UserVO {
  id: number
  userName?: string
  userAvatar?: string
  userProfile?: string
  userRole?: string
  createTime?: string
}

interface BaseResponse<T = any> {
  code: number
  data: T
  message: string
}
```

### 2. 自动错误处理

```typescript
// 自动显示错误提示
const res = await userLogin(loginForm)

// 关闭自动提示
const res = await userLogin(loginForm, {
  showError: false
})
```

### 3. 自动成功提示

```typescript
const res = await addQuestion(data, {
  showSuccess: true,
  successMessage: '添加成功'
})
```

### 4. Token 自动管理

- 登录成功后自动保存 Token
- 请求时自动携带 Token
- 未登录自动跳转登录页
- 退出登录自动清除 Token

### 5. 环境配置

```bash
# 开发环境
NUXT_PUBLIC_API_BASE_URL=http://localhost:8101/api

# 生产环境
NUXT_PUBLIC_API_BASE_URL=/api
```

## 🚀 快速开始

### 1. 启动后端服务

确保后端服务运行在 `http://localhost:8101`

### 2. 启动前端服务

```bash
cd bagutong-frontend
npm run dev
```

### 3. 测试登录功能

访问 http://localhost:3001/login

默认账号密码（根据后端配置）：
- 账号：admin
- 密码：12345678

### 4. 在页面中使用 API

```vue
<script setup lang="ts">
import { listQuestionByPage } from '~/api/question'

const questions = ref([])

const fetchQuestions = async () => {
  const res = await listQuestionByPage({
    current: 1,
    pageSize: 10
  })
  if (res.code === 0) {
    questions.value = res.data.records
  }
}

onMounted(() => {
  fetchQuestions()
})
</script>
```

## 📝 使用示例

### 示例 1：用户登录

```vue
<script setup lang="ts">
const { login } = useUser()

const handleLogin = async () => {
  const success = await login({
    userAccount: 'admin',
    userPassword: '12345678'
  })
  if (success) {
    navigateTo('/')
  }
}
</script>
```

### 示例 2：获取题目列表

```vue
<script setup lang="ts">
import { listQuestionByPage } from '~/api/question'

const questions = ref([])
const loading = ref(false)

const fetchQuestions = async () => {
  loading.value = true
  try {
    const res = await listQuestionByPage({
      current: 1,
      pageSize: 10,
      category: 'Java'
    })
    if (res.code === 0) {
      questions.value = res.data.records
    }
  } finally {
    loading.value = false
  }
}
</script>
```

### 示例 3：添加题目

```vue
<script setup lang="ts">
import { addQuestion } from '~/api/question'

const handleAdd = async () => {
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
</script>
```

## 🔧 配置说明

### 后端配置

后端配置（`src/main/resources/application.yml`）：

```yaml
server:
  port: 8101
  servlet:
    context-path: /api
```

### 前端配置

前端配置（`.env.development`）：

```bash
NUXT_PUBLIC_API_BASE_URL=http://localhost:8101/api
```

### 响应格式

后端统一响应格式：

```json
{
  "code": 0,
  "data": {},
  "message": "ok"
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

## 🎨 最佳实践

### 1. 使用 TypeScript 类型

```typescript
import type { UserVO, QuestionVO } from '~/api/user'

const user: UserVO | null = null
const questions: QuestionVO[] = []
```

### 2. 统一错误处理

```typescript
try {
  const res = await listQuestionByPage({ current: 1, pageSize: 10 })
  if (res.code === 0) {
    // 成功处理
  }
} catch (error) {
  // 错误已被全局处理
  console.error(error)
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

## 📚 相关文档

- [API_USAGE.md](./API_USAGE.md) - 详细的 API 使用文档
- [QUICK_START.md](./QUICK_START.md) - 快速启动指南
- [DESIGN_GUIDE.md](./DESIGN_GUIDE.md) - 设计指南

## ✨ 总结

本次 API 集成完成了：

1. ✅ 完整的请求封装系统
2. ✅ 类型安全的 API 定义
3. ✅ 全局错误处理机制
4. ✅ 用户状态管理
5. ✅ 登录功能实现
6. ✅ 环境配置管理
7. ✅ 完善的文档

现在你可以：

- 🚀 直接使用封装好的 API 方法
- 🔒 享受类型安全的开发体验
- 🎯 专注于业务逻辑开发
- 📝 参考文档快速上手

祝你开发愉快！🎉

