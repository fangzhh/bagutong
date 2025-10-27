# 题库详情页面说明

## 📋 功能概述

题库详情页面是一个现代化、交互友好的题目列表展示页面，采用苹果设计风格，提供完整的题目浏览和筛选功能。

## 🎨 设计特点

### 1. 顶部导航栏
- **毛玻璃效果**：使用 `backdrop-blur-xl` 实现半透明背景和毛玻璃效果
- **固定定位**：导航栏固定在顶部，滚动时保持可见
- **左侧返回按钮**：点击返回题库列表页
- **右侧操作按钮**：
  - 导出按钮：导出题库数据
  - 开始练习按钮：跳转到练习模式

### 2. 题库信息区
- **题库图标**：大尺寸彩色图标，不同题库有不同颜色
- **题库标题和描述**：清晰展示题库基本信息
- **统计数据**：
  - 题目数量
  - 预计学习时间
  - 完成率
- **进度条**：
  - 渐变色进度条（蓝色到紫色）
  - 平滑动画效果
  - 显示整体学习进度

### 3. 筛选区
- **搜索框**：按关键词搜索题目
- **难度筛选**：
  - 全部难度
  - 简单（绿色标识）
  - 中等（黄色标识）
  - 困难（红色标识）
- **状态筛选**：
  - 全部状态
  - 未开始（进度 0%）
  - 进行中（进度 1-99%）
  - 已完成（进度 100%）

### 4. 题目列表
- **表格展示**：使用 Ant Design Vue 的 Table 组件
- **列信息**：
  - 题目标题：可点击查看详情
  - 难度：彩色标签显示
  - 类型：题目类型（选择题、简答题等）
  - 完成度：进度条显示
  - 操作：查看和练习按钮
- **分页功能**：
  - 支持切换每页显示数量
  - 快速跳转到指定页
  - 显示总题目数

## 🎯 交互效果

### 悬停效果
- 所有可点击元素有悬停反馈
- 题目标题悬停时变色
- 按钮悬停时有阴影和颜色变化
- 表格行悬停时背景高亮

### 动画效果
- 进度条有平滑的填充动画
- 页面切换有过渡效果
- 筛选条件变化时列表平滑更新

### 响应式设计
- 移动端优化布局
- 平板和桌面端多列显示
- 表格支持横向滚动

## 🌓 深色模式支持

- 自动适配系统深色模式
- 所有颜色都有深色模式变体
- 平滑的颜色过渡动画

## 📱 页面路由

### 访问路径
```
/question-bank/[id]
```

### 示例
- Java 核心面试题：`/question-bank/1`
- 前端开发面试题：`/question-bank/2`
- 数据库面试题：`/question-bank/3`

### 路由跳转
从题库列表页点击题库卡片，会自动跳转到对应的详情页：

```typescript
const handleBankClick = (bank: any) => {
  navigateTo(`/question-bank/${bank.id}`)
}
```

## 🔧 技术实现

### 核心技术栈
- **Nuxt 4**：Vue 3 全栈框架
- **Ant Design Vue**：UI 组件库
- **Tailwind CSS**：样式框架
- **TypeScript**：类型安全

### 关键组件
- `a-button`：按钮组件
- `a-progress`：进度条组件
- `a-input-search`：搜索框组件
- `a-select`：下拉选择组件
- `a-table`：表格组件
- `a-tag`：标签组件

### 状态管理
```typescript
// 题库信息
const bankInfo = ref({
  id: 1,
  title: 'Java 核心面试题',
  description: '涵盖 Java 基础、集合、并发、JVM 等核心知识点',
  questionCount: 500,
  estimatedTime: 25,
  completionRate: 35,
  icon: CodeOutlined,
  color: 'bg-blue-100 text-blue-600',
})

// 筛选条件
const searchKeyword = ref('')
const selectedDifficulty = ref('')
const selectedStatus = ref('')

// 题目列表
const questions = ref([...])
```

### 数据筛选
使用 `computed` 实现响应式筛选：

```typescript
const filteredQuestions = computed(() => {
  let result = questions.value

  // 关键词搜索
  if (searchKeyword.value) {
    result = result.filter(q =>
      q.title.toLowerCase().includes(searchKeyword.value.toLowerCase())
    )
  }

  // 难度筛选
  if (selectedDifficulty.value) {
    result = result.filter(q => q.difficulty === selectedDifficulty.value)
  }

  // 状态筛选
  if (selectedStatus.value) {
    result = result.filter(q => {
      if (selectedStatus.value === 'not-started') return q.progress === 0
      if (selectedStatus.value === 'in-progress') return q.progress > 0 && q.progress < 100
      if (selectedStatus.value === 'completed') return q.progress === 100
      return true
    })
  }

  return result
})
```

## 🎨 样式设计

### 颜色方案
- **主色**：蓝色 (#3B82F6) 到紫色 (#9333EA) 渐变
- **成功色**：绿色 (#10B981) - 简单难度
- **警告色**：黄色 (#F59E0B) - 中等难度
- **错误色**：红色 (#EF4444) - 困难难度

### 圆角设计
- 卡片：`rounded-2xl` (16px)
- 按钮：`rounded-lg` (8px)
- 图标容器：`rounded-xl` (12px)

### 阴影效果
- 默认：`shadow-sm`
- 悬停：`shadow-xl`
- 按钮：`shadow-lg`

### 滚动条美化
```css
:deep(.ant-table-body)::-webkit-scrollbar {
  @apply h-2 w-2;
}

:deep(.ant-table-body)::-webkit-scrollbar-track {
  @apply bg-gray-100 dark:bg-gray-800 rounded;
}

:deep(.ant-table-body)::-webkit-scrollbar-thumb {
  @apply bg-gray-300 dark:bg-gray-600 rounded;
  @apply hover:bg-gray-400 dark:hover:bg-gray-500;
}
```

## 🚀 使用方法

### 1. 访问题库列表
访问 http://localhost:3001/question-bank

### 2. 点击题库卡片
点击任意题库卡片（如"Java 核心面试题"）

### 3. 查看题目列表
- 浏览所有题目
- 使用搜索框查找特定题目
- 使用筛选器过滤题目
- 点击题目标题查看详情
- 点击"练习"按钮开始练习

### 4. 导出或练习
- 点击"导出"按钮导出题库
- 点击"开始练习"按钮进入练习模式

## 📝 待实现功能

- [ ] 集成后端 API
- [ ] 实现题目详情页
- [ ] 实现导出功能
- [ ] 添加收藏功能
- [ ] 添加笔记功能
- [ ] 添加标签筛选
- [ ] 添加排序功能
- [ ] 添加批量操作

## 🎯 设计参考

本页面设计参考了苹果的设计风格：
- **简洁**：大量留白，内容聚焦
- **清晰**：层次分明，信息易读
- **流畅**：平滑动画，交互自然
- **现代**：毛玻璃效果，渐变色彩
- **响应式**：适配各种屏幕尺寸

## 📚 相关文档

- [使用说明.md](./使用说明.md) - 项目使用说明
- [LAYOUT_README.md](./LAYOUT_README.md) - 布局详细说明
- [DESIGN_GUIDE.md](./DESIGN_GUIDE.md) - 设计指南
- [API_INTEGRATION.md](./API_INTEGRATION.md) - API 集成说明

