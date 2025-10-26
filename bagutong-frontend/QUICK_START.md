# 八股通前端 - 快速启动指南

## 🚀 快速开始

### 1. 安装依赖

```bash
cd bagutong-frontend
npm install
```

### 2. 启动开发服务器

```bash
npm run dev
```

访问 http://localhost:3000 （如果端口被占用，会自动使用其他端口）

### 3. 构建生产版本

```bash
npm run build
```

### 4. 预览生产版本

```bash
npm run preview
```

## 📁 项目结构

```
bagutong-frontend/
├── app/
│   ├── layouts/
│   │   └── default.vue          # 默认布局
│   ├── pages/
│   │   ├── index.vue            # 主页
│   │   ├── question-bank.vue    # 题库
│   │   └── practice.vue         # 背题
│   ├── components/
│   │   ├── Logo.vue             # Logo 组件
│   │   ├── LoadingSpinner.vue   # 加载动画
│   │   └── EmptyState.vue       # 空状态
│   ├── assets/
│   │   └── css/
│   │       └── main.css         # 全局样式
│   └── app.vue                  # 根组件
├── public/                      # 静态资源
├── nuxt.config.ts              # Nuxt 配置
├── tailwind.config.js          # Tailwind 配置
└── package.json                # 依赖配置
```

## 🎨 设计特点

### 苹果风格设计
- ✅ 简洁清爽的界面
- ✅ 毛玻璃效果导航栏
- ✅ 平滑的过渡动画
- ✅ 渐变色品牌设计
- ✅ 响应式布局

### 核心功能
- ✅ 顶部导航栏（Logo、导航菜单、登录按钮）
- ✅ 主页（Hero、特性介绍、数据统计、CTA）
- ✅ 题库页面（搜索筛选、题库卡片）
- ✅ 背题页面（进度显示、答案查看、掌握反馈）
- ✅ 底部（关于、联系、友链、备案、二维码）

## 🛠️ 技术栈

- **Nuxt 3** - Vue 3 全栈框架
- **Ant Design Vue** - UI 组件库
- **Tailwind CSS** - CSS 框架
- **TypeScript** - 类型安全

## 📱 页面说明

### 主页 (/)
- Hero Section：大标题 + CTA 按钮
- 特性介绍：三个特性卡片
- 数据统计：四个统计数据
- CTA Section：底部行动号召

### 题库 (/question-bank)
- 搜索和筛选功能
- 题库分类卡片展示
- 学习进度显示
- 悬停交互效果

### 背题 (/practice)
- 进度条显示
- 题目展示
- 答案查看
- 掌握程度反馈
- 上一题/下一题导航

## 🎯 下一步开发

### 待实现功能
1. **用户系统**
   - [ ] 登录/注册
   - [ ] 个人中心
   - [ ] 学习统计

2. **题库功能**
   - [ ] 题库详情页
   - [ ] 题目详情页
   - [ ] 搜索功能
   - [ ] 筛选功能

3. **学习功能**
   - [ ] 收藏题目
   - [ ] 笔记功能
   - [ ] 学习进度追踪
   - [ ] 智能推荐

4. **后端集成**
   - [ ] API 接口对接
   - [ ] 数据持久化
   - [ ] 用户认证

## 🔧 自定义配置

### 修改主题色

编辑 `tailwind.config.js`：

```js
theme: {
  extend: {
    colors: {
      primary: {
        500: '#3B82F6',  // 修改主色
        600: '#2563EB',
      },
    },
  },
}
```

### 修改全局样式

编辑 `app/assets/css/main.css`：

```css
@layer components {
  .btn-apple-primary {
    @apply bg-gradient-to-r from-blue-500 to-purple-600;
  }
}
```

### 修改布局

编辑 `app/layouts/default.vue`：

```vue
<template>
  <div class="min-h-screen flex flex-col bg-gray-50">
    <!-- 自定义布局 -->
  </div>
</template>
```

## 📝 开发规范

### 组件命名
- 使用 PascalCase：`MyComponent.vue`
- 组件文件放在 `app/components/` 目录

### 页面路由
- 文件名即路由：`pages/about.vue` → `/about`
- 动态路由：`pages/[id].vue` → `/:id`

### 样式编写
- 优先使用 Tailwind 类名
- 复杂样式使用 `<style scoped>`
- 全局样式放在 `main.css`

### TypeScript
- 使用 `<script setup lang="ts">`
- 定义 Props 类型：`defineProps<{ title: string }>()`
- 定义 Emits 类型：`defineEmits<{ click: [] }>()`

## 🐛 常见问题

### 端口被占用
如果 3000 端口被占用，Nuxt 会自动使用其他端口（如 3001）。

### 样式不生效
1. 确保 Tailwind CSS 已正确配置
2. 检查 `nuxt.config.ts` 中的 `css` 配置
3. 重启开发服务器

### 组件未找到
1. 确保组件文件在 `app/components/` 目录
2. 组件名使用 PascalCase
3. Nuxt 会自动导入组件，无需手动 import

## 📚 学习资源

- [Nuxt 3 文档](https://nuxt.com/)
- [Ant Design Vue 文档](https://antdv.com/)
- [Tailwind CSS 文档](https://tailwindcss.com/)
- [Vue 3 文档](https://vuejs.org/)
- [TypeScript 文档](https://www.typescriptlang.org/)

## 💡 开发建议

1. **组件化思维**：将重复的 UI 抽象为组件
2. **响应式优先**：先设计移动端，再适配桌面端
3. **性能优化**：使用懒加载、代码分割
4. **代码规范**：使用 ESLint 保持代码质量
5. **Git 提交**：使用语义化的提交信息

## 🎉 开始开发

现在你可以开始开发了！

```bash
# 启动开发服务器
npm run dev

# 在浏览器中打开
# http://localhost:3000
```

祝你开发愉快！🚀

