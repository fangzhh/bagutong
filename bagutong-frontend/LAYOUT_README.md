# 八股通前端布局说明

## 项目概述

这是一个基于 Nuxt 3 + Ant Design Vue + Tailwind CSS 的现代化前端项目，采用苹果设计风格，界面清爽简洁，交互友好。

## 技术栈

- **Nuxt 3**: Vue 3 的全栈框架
- **Ant Design Vue**: 企业级 UI 组件库
- **Tailwind CSS**: 实用优先的 CSS 框架
- **TypeScript**: 类型安全的 JavaScript 超集

## 项目结构

```
bagutong-frontend/
├── app/
│   ├── layouts/
│   │   └── default.vue          # 默认布局（包含导航栏和底部）
│   ├── pages/
│   │   ├── index.vue            # 主页
│   │   ├── question-bank.vue    # 题库页面
│   │   └── practice.vue         # 背题页面
│   ├── assets/
│   │   └── css/
│   │       └── main.css         # 全局样式
│   └── app.vue                  # 根组件
├── public/                      # 静态资源
├── nuxt.config.ts              # Nuxt 配置
├── tailwind.config.js          # Tailwind 配置
└── package.json                # 依赖配置
```

## 布局设计

### 1. 顶部导航栏
- **左侧**: Logo + 网站名称"八股通"
- **中间**: 导航菜单（主页、题库、背题）
- **右侧**: 登录按钮
- **特性**: 
  - 毛玻璃效果（backdrop-blur）
  - 粘性定位（sticky）
  - 响应式设计（移动端显示汉堡菜单）

### 2. 主内容区域
- 使用 `<slot />` 动态渲染页面内容
- 最小高度占满视口
- 灰色背景（#F9FAFB）

### 3. 底部
- **四列布局**:
  - 关于
  - 联系我们
  - 友情链接
  - 二维码
- **底部版权**: 网络备案信息

## 页面说明

### 主页 (index.vue)
- **Hero Section**: 大标题 + CTA 按钮
- **特性介绍**: 三个特性卡片
- **数据统计**: 四个统计数据
- **CTA Section**: 底部行动号召

### 题库页面 (question-bank.vue)
- **搜索和筛选**: 关键词搜索、分类筛选、难度筛选
- **题库卡片**: 展示各个题库的信息和学习进度
- **交互**: 卡片悬停效果、点击跳转

### 背题页面 (practice.vue)
- **进度显示**: 当前题目进度条
- **题目展示**: 题目标题、分类、难度
- **答案查看**: 点击按钮显示答案
- **掌握反馈**: 三个按钮（不会、模糊、掌握）
- **导航**: 上一题、下一题按钮

## 设计特点

### 苹果风格设计
1. **简洁**: 大量留白，内容聚焦
2. **圆角**: 统一使用 rounded-xl、rounded-2xl
3. **阴影**: 轻微阴影，悬停时增强
4. **渐变**: 品牌色渐变（蓝色到紫色）
5. **动画**: 平滑过渡和微交互
6. **字体**: 系统字体栈，优先使用 -apple-system

### 颜色方案
- **主色**: 蓝色 (#3B82F6) 到紫色 (#9333EA) 渐变
- **背景**: 浅灰色 (#F9FAFB)
- **文字**: 深灰色 (#111827)
- **边框**: 浅灰色 (#E5E7EB)

### 响应式设计
- **移动端**: 汉堡菜单、单列布局
- **平板**: 两列布局
- **桌面**: 三列或四列布局

## 运行项目

### 安装依赖
```bash
npm install
```

### 开发模式
```bash
npm run dev
```

访问 http://localhost:3000

### 构建生产版本
```bash
npm run build
```

### 预览生产版本
```bash
npm run preview
```

## 自定义配置

### 修改主题色
编辑 `tailwind.config.js` 中的 `colors.primary` 配置。

### 修改全局样式
编辑 `app/assets/css/main.css` 文件。

### 修改布局
编辑 `app/layouts/default.vue` 文件。

## 待实现功能

- [ ] 用户登录/注册
- [ ] 题库详情页
- [ ] 题目详情页
- [ ] 学习进度统计
- [ ] 个人中心
- [ ] 收藏功能
- [ ] 笔记功能
- [ ] 搜索功能
- [ ] 后端 API 集成

## 注意事项

1. 所有图标使用 Ant Design Icons
2. 所有交互都有平滑过渡动画
3. 所有按钮都有悬停和点击效果
4. 所有卡片都有悬停阴影效果
5. 移动端优先，确保响应式

## 参考资源

- [Nuxt 3 文档](https://nuxt.com/)
- [Ant Design Vue 文档](https://antdv.com/)
- [Tailwind CSS 文档](https://tailwindcss.com/)
- [Apple Human Interface Guidelines](https://developer.apple.com/design/human-interface-guidelines/)

