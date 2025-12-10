<div align="center">
  <h1>八股通 Bagutong</h1>
  <p>基于艾宾浩斯遗忘曲线的智能面试刷题平台</p>
</div>

---

## 📖 项目简介

**八股通**是一个专业的面试题库与智能背题平台，旨在帮助求职者高效备考技术面试。项目采用前后端分离架构，结合科学的记忆理论和 AI 技术，提供个性化的学习体验。

### ✨ 核心亮点

#### 🧠 艾宾浩斯遗忘曲线
- 基于科学记忆理论，智能计算 8 个最佳复习时间点
- 智能提醒系统，确保不错过任何复习节点
- 记忆强度可视化，实时掌握学习进度
- 遗忘预测功能，提前规划复习计划

#### 🤖 AI 智能解析
- 多维度深度解析（知识点、难点、易错点、扩展）
- 难度自适应，根据掌握程度调整题目难度
- AI 对话助手，随时解答疑问
- 智能推荐相关题目，构建知识网络

#### 📅 自定义记忆规划
- 灵活设置学习目标（每日题量、完成时间）
- 三种复习模式（快速、标准、深度）
- 优先级管理，重点题目优先复习
- 智能调整学习计划，适应个人节奏

---

## 🏗️ 技术架构

### 后端技术栈

| 技术 | 版本     | 说明 |
|------|--------|------|
| Spring Boot | 3.3.4  | 核心框架 |
| MyBatis Plus | 3.5.x  | ORM 框架 |
| MySQL | 8.0+   | 数据库 |
| Redis | 7.0+   | 缓存（可选） |
| Elasticsearch | 8.x    | 搜索引擎（可选） |
| Swagger + Knife4j | 4.x    | 接口文档 |
| Hutool | 5.8.x  | 工具库 |
| Lombok | 1.18.x | 代码简化 |

### 前端技术栈

| 技术                    | 版本 | 说明 |
|-----------------------|------|------|
| Nuxt 4                | 4.2.0 | Vue 全栈框架 |
| Vue 3                 | 3.5.22 | 渐进式框架 |
| Ant Design Vue        | 4.2.6 | UI 组件库 |
| Tailwind CSS          | 6.14.0 | 原子化 CSS |
| TypeScript            | 5.x | 类型安全 |
| @nuxt/fonts           | 0.11.4 | 字体优化 |
| @nuxt/icon            | 2.1.0 | 图标库 |
| @nuxtjs/color-mode    | 3.5.2 | 深色模式 |
| @formkit/auto-animate | 0.9.0 | 动画库 |

---

## 🚀 快速开始

### 环境要求

- **JDK**: 21
- **Node.js**: 22.21.0
- **MySQL**: 8.0+
- **Maven**: 3.6+
- **npm/pnpm**: 最新版

### 后端启动

#### 1. 克隆项目
```bash
git clone https://github.com/yourusername/bagutong.git
cd bagutong
```

#### 2. 配置数据库
修改 `src/main/resources/application.yml` 中的数据库配置：

```yaml
spring:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/bagutong
    username: root
    password: your_password
```

#### 3. 初始化数据库
执行 `sql/create_table.sql` 中的 SQL 语句创建数据库表。

#### 4. 启动后端服务
```bash
mvn clean install
mvn spring-boot:run
```

后端服务将在 `http://localhost:8101/api` 启动。

#### 5. 访问接口文档
打开浏览器访问：`http://localhost:8101/api/doc.html`

### 前端启动

#### 1. 进入前端目录
```bash
cd bagutong-frontend
```

#### 2. 安装依赖
```bash
npm install
# 或使用 pnpm（推荐）
pnpm install
```

#### 3. 配置环境变量
创建 `.env.development` 文件（已提供模板）：

```env
NUXT_PUBLIC_API_BASE_URL=http://localhost:8101/api
NUXT_PUBLIC_APP_TITLE=八股通
NUXT_PUBLIC_ENABLE_MOCK=false
```

#### 4. 启动开发服务器
```bash
npm run dev
# 或
pnpm dev
```

前端服务将在 `http://localhost:3000` 启动（如端口被占用会自动切换）。

---

## 📁 项目结构

### 后端结构
```
bagutong/
├── src/main/java/com/ms/bagutong/
│   ├── annotation/          # 自定义注解
│   ├── aop/                 # AOP 切面
│   ├── common/              # 通用类（响应、错误码等）
│   ├── config/              # 配置类
│   ├── constant/            # 常量定义
│   ├── controller/          # 控制器
│   ├── esdao/               # ES 数据访问
│   ├── exception/           # 异常处理
│   ├── job/                 # 定时任务
│   ├── manager/             # 业务管理层
│   ├── mapper/              # MyBatis Mapper
│   ├── model/               # 数据模型
│   ├── service/             # 业务服务
│   └── utils/               # 工具类
├── src/main/resources/
│   ├── application.yml      # 主配置文件
│   ├── application-dev.yml  # 开发环境配置
│   └── application-prod.yml # 生产环境配置
└── sql/                     # SQL 脚本
```

### 前端结构
```
bagutong-frontend/
├── app/
│   ├── api/                 # API 接口定义
│   ├── assets/              # 静态资源
│   │   └── css/             # 全局样式
│   ├── components/          # 公共组件
│   ├── composables/         # 组合式函数
│   ├── layouts/             # 布局组件
│   ├── pages/               # 页面组件
│   ├── plugins/             # 插件
│   └── utils/               # 工具函数
├── public/                  # 公共资源
├── nuxt.config.ts           # Nuxt 配置
├── tailwind.config.js       # Tailwind 配置
└── package.json             # 依赖配置
```

---

## 🎯 核心功能

### 用户系统
- ✅ 用户注册、登录、注销
- ✅ 用户信息管理
- ✅ 权限控制（管理员/普通用户）
- ✅ Session 管理

### 题库管理
- ✅ 题库创建、编辑、删除
- ✅ 题目分类管理
- ✅ 题目标签系统
- ✅ 题目搜索与筛选
- ✅ 题目收藏功能
- ✅ 用户自定义导入功能

### 智能学习
- ✅ 艾宾浩斯复习计划
- ✅ 学习进度追踪
- ✅ 记忆强度评估
- ✅ 智能题目推荐
- ✅ 学习数据统计

### AI 功能（规划中）
- 🔄 AI 题目解析
- 🔄 AI 模拟面试助手
- 🔄 AI 解析图库
- 🔄 知识图谱构建

### 自定义记忆规划
- 🔄 自定义题库
- 🔄 自定义每日背题数量
---
