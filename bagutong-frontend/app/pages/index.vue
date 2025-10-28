<template>
  <div class="home-page dark:bg-gray-900 transition-colors duration-300">
    <!-- Hero Section -->
    <section class="hero-section bg-gradient-to-br from-blue-50 via-purple-50 to-pink-50 dark:from-gray-800 dark:via-gray-900 dark:to-gray-800 py-20 transition-colors duration-300">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div v-auto-animate class="text-center">
          <div class="inline-flex items-center px-4 py-2 bg-blue-100 dark:bg-blue-900/30 rounded-full mb-6 transition-colors duration-300">
            <Icon name="ph:target-bold" class="text-blue-600 dark:text-blue-400 mr-2" />
            <span class="text-blue-600 dark:text-blue-400 font-medium text-sm">科学记忆 · AI 赋能 · 个性化学习</span>
          </div>
          <h1 class="text-5xl md:text-6xl font-bold text-gray-900 dark:text-gray-100 mb-6 transition-colors duration-300">
            科学高效的
            <span class="bg-gradient-to-r from-blue-600 to-purple-600 bg-clip-text text-transparent">
              面试刷题平台
            </span>
          </h1>
          <p class="text-xl text-gray-600 mb-4 max-w-3xl mx-auto">
            基于艾宾浩斯遗忘曲线，结合 AI 智能解析
          </p>
          <p class="text-lg text-gray-500 dark:text-gray-400 mb-8 max-w-2xl mx-auto transition-colors duration-300">
            让每一次学习都更有效，让每一次复习都恰到好处
          </p>
          <div v-auto-animate class="flex justify-center space-x-4">
            <a-button
              type="primary"
              size="large"
              shape="round"
              class="hero-btn"
              @click="navigateTo('/question-bank')"
            >
              <template #icon>
                <RocketOutlined />
              </template>
              开始学习
            </a-button>
            <a-button
              size="large"
              shape="round"
              class="hero-btn-outline"
              @click="navigateTo('/register')"
            >
              <template #icon>
                <UserAddOutlined />
              </template>
              免费注册
            </a-button>
          </div>

          <!-- 核心数据展示 -->
          <div v-auto-animate class="mt-12 grid grid-cols-3 gap-8 max-w-2xl mx-auto">
            <div class="text-center stat-card">
              <Icon name="ph:book-open-bold" class="text-4xl text-blue-600 dark:text-blue-400 mb-2 mx-auto" />
              <div class="text-3xl font-bold text-blue-600 dark:text-blue-400">10000+</div>
              <div class="text-sm text-gray-500 dark:text-gray-400 mt-1">精选题目</div>
            </div>
            <div class="text-center stat-card">
              <Icon name="ph:users-three-bold" class="text-4xl text-purple-600 dark:text-purple-400 mb-2 mx-auto" />
              <div class="text-3xl font-bold text-purple-600 dark:text-purple-400">100000+</div>
              <div class="text-sm text-gray-500 dark:text-gray-400 mt-1">学习用户</div>
            </div>
            <div class="text-center stat-card">
              <Icon name="ph:chart-line-up-bold" class="text-4xl text-pink-600 dark:text-pink-400 mb-2 mx-auto" />
              <div class="text-3xl font-bold text-pink-600 dark:text-pink-400">95%</div>
              <div class="text-sm text-gray-500 dark:text-gray-400 mt-1">记忆效率</div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 核心亮点介绍 -->
    <section class="py-20 bg-white dark:bg-gray-800 transition-colors duration-300">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div v-auto-animate class="text-center mb-16">
          <h2 class="text-4xl font-bold text-gray-900 dark:text-gray-100 mb-4 transition-colors duration-300">三大核心功能</h2>
          <p class="text-xl text-gray-600 dark:text-gray-400 transition-colors duration-300">科学方法 + AI 技术 + 个性化定制</p>
        </div>

        <div v-auto-animate class="grid grid-cols-1 md:grid-cols-3 gap-8">
          <!-- 核心功能 1: 艾宾浩斯遗忘曲线 -->
          <div class="feature-card group">
            <div class="feature-icon-large bg-gradient-to-br from-blue-500 to-blue-600">
              <ClockCircleOutlined class="text-4xl text-white" />
            </div>
            <h3 class="text-2xl font-bold text-gray-900 dark:text-gray-100 mb-3 transition-colors duration-300">艾宾浩斯遗忘曲线</h3>
            <p class="text-gray-600 dark:text-gray-300 mb-4 leading-relaxed transition-colors duration-300">
              基于科学记忆理论，智能计算最佳复习时间点
            </p>
            <ul class="text-left space-y-2 text-sm text-gray-600 dark:text-gray-300 transition-colors duration-300">
              <li class="flex items-start">
                <CheckCircleOutlined class="text-blue-500 dark:text-blue-400 mr-2 mt-1 flex-shrink-0" />
                <span>8 个科学复习节点，记忆效率提升 95%</span>
              </li>
              <li class="flex items-start">
                <CheckCircleOutlined class="text-blue-500 dark:text-blue-400 mr-2 mt-1 flex-shrink-0" />
                <span>智能提醒系统，永不错过复习时机</span>
              </li>
              <li class="flex items-start">
                <CheckCircleOutlined class="text-blue-500 dark:text-blue-400 mr-2 mt-1 flex-shrink-0" />
                <span>记忆强度可视化，学习进度一目了然</span>
              </li>
              <li class="flex items-start">
                <CheckCircleOutlined class="text-blue-500 dark:text-blue-400 mr-2 mt-1 flex-shrink-0" />
                <span>遗忘预测功能，提前安排复习计划</span>
              </li>
            </ul>
            <div class="mt-6 pt-6 border-t border-gray-100 dark:border-gray-600 transition-colors duration-300">
              <div class="flex items-center justify-between text-sm">
                <span class="text-gray-500 dark:text-gray-400">记忆效率</span>
                <span class="text-blue-600 dark:text-blue-400 font-bold">↑ 95%</span>
              </div>
            </div>
          </div>

          <!-- 核心功能 2: AI 智能解析 -->
          <div class="feature-card group">
            <div class="feature-icon-large bg-gradient-to-br from-purple-500 to-purple-600">
              <RobotOutlined class="text-4xl text-white" />
            </div>
            <h3 class="text-2xl font-bold text-gray-900 dark:text-gray-100 mb-3 transition-colors duration-300">AI 智能解析</h3>
            <p class="text-gray-600 dark:text-gray-300 mb-4 leading-relaxed transition-colors duration-300">
              先进 AI 技术，提供深度解析和个性化学习建议
            </p>
            <ul class="text-left space-y-2 text-sm text-gray-600 dark:text-gray-300 transition-colors duration-300">
              <li class="flex items-start">
                <CheckCircleOutlined class="text-purple-500 dark:text-purple-400 mr-2 mt-1 flex-shrink-0" />
                <span>多维度深度解析，从原理到应用全覆盖</span>
              </li>
              <li class="flex items-start">
                <CheckCircleOutlined class="text-purple-500 dark:text-purple-400 mr-2 mt-1 flex-shrink-0" />
                <span>难度自适应，根据水平调整解析深度</span>
              </li>
              <li class="flex items-start">
                <CheckCircleOutlined class="text-purple-500 dark:text-purple-400 mr-2 mt-1 flex-shrink-0" />
                <span>AI 对话助手，即时答疑深度讨论</span>
              </li>
              <li class="flex items-start">
                <CheckCircleOutlined class="text-purple-500 dark:text-purple-400 mr-2 mt-1 flex-shrink-0" />
                <span>智能推荐相似题目，举一反三</span>
              </li>
            </ul>
            <div class="mt-6 pt-6 border-t border-gray-100 dark:border-gray-600 transition-colors duration-300">
              <div class="flex items-center justify-between text-sm">
                <span class="text-gray-500 dark:text-gray-400">理解深度</span>
                <span class="text-purple-600 dark:text-purple-400 font-bold">↑ 80%</span>
              </div>
            </div>
          </div>

          <!-- 核心功能 3: 自定义记忆规划 -->
          <div class="feature-card group">
            <div class="feature-icon-large bg-gradient-to-br from-pink-500 to-pink-600">
              <CalendarOutlined class="text-4xl text-white" />
            </div>
            <h3 class="text-2xl font-bold text-gray-900 dark:text-gray-100 mb-3 transition-colors duration-300">自定义记忆规划</h3>
            <p class="text-gray-600 dark:text-gray-300 mb-4 leading-relaxed transition-colors duration-300">
              灵活的学习计划，完全适配你的学习节奏
            </p>
            <ul class="text-left space-y-2 text-sm text-gray-600 dark:text-gray-300 transition-colors duration-300">
              <li class="flex items-start">
                <CheckCircleOutlined class="text-pink-500 dark:text-pink-400 mr-2 mt-1 flex-shrink-0" />
                <span>自定义学习目标和时间规划</span>
              </li>
              <li class="flex items-start">
                <CheckCircleOutlined class="text-pink-500 dark:text-pink-400 mr-2 mt-1 flex-shrink-0" />
                <span>三种复习模式：标准/快速/自定义</span>
              </li>
              <li class="flex items-start">
                <CheckCircleOutlined class="text-pink-500 dark:text-pink-400 mr-2 mt-1 flex-shrink-0" />
                <span>优先级管理，重点题目优先复习</span>
              </li>
              <li class="flex items-start">
                <CheckCircleOutlined class="text-pink-500 dark:text-pink-400 mr-2 mt-1 flex-shrink-0" />
                <span>智能调整计划，根据效果动态优化</span>
              </li>
            </ul>
            <div class="mt-6 pt-6 border-t border-gray-100 dark:border-gray-600 transition-colors duration-300">
              <div class="flex items-center justify-between text-sm">
                <span class="text-gray-500 dark:text-gray-400">学习效率</span>
                <span class="text-pink-600 dark:text-pink-400 font-bold">↑ 70%</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 学习流程 -->
    <section class="py-20 bg-gradient-to-br from-gray-50 to-blue-50 dark:from-gray-900 dark:to-gray-800 transition-colors duration-300">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div v-auto-animate class="text-center mb-16">
          <h2 class="text-4xl font-bold text-gray-900 dark:text-gray-100 mb-4 transition-colors duration-300">科学的学习流程</h2>
          <p class="text-xl text-gray-600 dark:text-gray-400 transition-colors duration-300">四步掌握知识，轻松应对面试</p>
        </div>

        <div v-auto-animate class="grid grid-cols-1 md:grid-cols-4 gap-6">
          <!-- 步骤 1 -->
          <div class="process-card">
            <div class="process-number">1</div>
            <div class="process-icon bg-blue-100 dark:bg-blue-900/30 transition-colors duration-300">
              <FormOutlined class="text-2xl text-blue-600 dark:text-blue-400" />
            </div>
            <h3 class="text-lg font-bold text-gray-900 dark:text-gray-100 mb-2 transition-colors duration-300">制定计划</h3>
            <p class="text-sm text-gray-600 dark:text-gray-300 transition-colors duration-300">
              设定学习目标，选择复习策略，系统自动生成个性化学习计划
            </p>
          </div>

          <!-- 步骤 2 -->
          <div class="process-card">
            <div class="process-number">2</div>
            <div class="process-icon bg-purple-100 dark:bg-purple-900/30 transition-colors duration-300">
              <ReadOutlined class="text-2xl text-purple-600 dark:text-purple-400" />
            </div>
            <h3 class="text-lg font-bold text-gray-900 dark:text-gray-100 mb-2 transition-colors duration-300">开始学习</h3>
            <p class="text-sm text-gray-600 dark:text-gray-300 transition-colors duration-300">
              每日完成推荐题目，查看 AI 深度解析，做笔记标记重点
            </p>
          </div>

          <!-- 步骤 3 -->
          <div class="process-card">
            <div class="process-number">3</div>
            <div class="process-icon bg-pink-100 dark:bg-pink-900/30 transition-colors duration-300">
              <SyncOutlined class="text-2xl text-pink-600 dark:text-pink-400" />
            </div>
            <h3 class="text-lg font-bold text-gray-900 dark:text-gray-100 mb-2 transition-colors duration-300">定期复习</h3>
            <p class="text-sm text-gray-600 dark:text-gray-300 transition-colors duration-300">
              按照艾宾浩斯曲线智能复习，查看记忆强度，巩固知识点
            </p>
          </div>

          <!-- 步骤 4 -->
          <div class="process-card">
            <div class="process-number">4</div>
            <div class="process-icon bg-green-100 dark:bg-green-900/30 transition-colors duration-300">
              <TrophyOutlined class="text-2xl text-green-600 dark:text-green-400" />
            </div>
            <h3 class="text-lg font-bold text-gray-900 dark:text-gray-100 mb-2 transition-colors duration-300">效果评估</h3>
            <p class="text-sm text-gray-600 dark:text-gray-300 transition-colors duration-300">
              查看学习报告，分析薄弱点，优化学习策略，持续进步
            </p>
          </div>
        </div>
      </div>
    </section>

    <!-- 用户评价 -->
    <section class="py-20 bg-white dark:bg-gray-800 transition-colors duration-300">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div v-auto-animate class="text-center mb-16">
          <h2 class="text-4xl font-bold text-gray-900 dark:text-gray-100 mb-4 transition-colors duration-300">用户真实反馈</h2>
          <p class="text-xl text-gray-600 dark:text-gray-400 transition-colors duration-300">10 万+ 用户的共同选择</p>
        </div>

        <div v-auto-animate class="grid grid-cols-1 md:grid-cols-3 gap-8">
          <!-- 评价 1 -->
          <div class="testimonial-card">
            <div class="flex items-center mb-4">
              <a-avatar size="large" class="bg-blue-500">张</a-avatar>
              <div class="ml-3">
                <div class="font-semibold text-gray-900 dark:text-gray-100 transition-colors duration-300">张同学</div>
                <div class="text-sm text-gray-500 dark:text-gray-400 transition-colors duration-300">已拿到阿里 Offer</div>
              </div>
            </div>
            <p class="text-gray-600 dark:text-gray-300 leading-relaxed transition-colors duration-300">
              "艾宾浩斯复习功能太棒了！系统会自动提醒我复习，再也不用担心遗忘了。两个月刷完 500 道题，成功拿到 Offer！"
            </p>
            <div class="mt-4 flex items-center text-yellow-500 dark:text-yellow-400">
              <StarFilled /><StarFilled /><StarFilled /><StarFilled /><StarFilled />
            </div>
          </div>

          <!-- 评价 2 -->
          <div class="testimonial-card">
            <div class="flex items-center mb-4">
              <a-avatar size="large" class="bg-purple-500">李</a-avatar>
              <div class="ml-3">
                <div class="font-semibold text-gray-900 dark:text-gray-100 transition-colors duration-300">李同学</div>
                <div class="text-sm text-gray-500 dark:text-gray-400 transition-colors duration-300">已拿到腾讯 Offer</div>
              </div>
            </div>
            <p class="text-gray-600 dark:text-gray-300 leading-relaxed transition-colors duration-300">
              "AI 解析功能非常强大，不仅给出答案，还会深入讲解原理和应用场景。遇到不懂的还能直接问 AI，学习效率提升了一倍！"
            </p>
            <div class="mt-4 flex items-center text-yellow-500 dark:text-yellow-400">
              <StarFilled /><StarFilled /><StarFilled /><StarFilled /><StarFilled />
            </div>
          </div>

          <!-- 评价 3 -->
          <div class="testimonial-card">
            <div class="flex items-center mb-4">
              <a-avatar size="large" class="bg-pink-500">王</a-avatar>
              <div class="ml-3">
                <div class="font-semibold text-gray-900 dark:text-gray-100 transition-colors duration-300">王同学</div>
                <div class="text-sm text-gray-500 dark:text-gray-400 transition-colors duration-300">已拿到字节 Offer</div>
              </div>
            </div>
            <p class="text-gray-600 dark:text-gray-300 leading-relaxed transition-colors duration-300">
              "自定义学习计划功能很实用，可以根据自己的时间安排学习。数据统计也很详细，能清楚看到自己的进步！"
            </p>
            <div class="mt-4 flex items-center text-yellow-500 dark:text-yellow-400">
              <StarFilled /><StarFilled /><StarFilled /><StarFilled /><StarFilled />
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- CTA Section -->
    <section class="py-20 bg-gradient-to-r from-blue-600 to-purple-600">
      <div class="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 text-center">
        <h2 class="text-3xl md:text-4xl font-bold text-white mb-6">
          准备好开启高效学习之旅了吗？
        </h2>
        <p class="text-xl text-blue-100 mb-8">
          加入 10 万+ 用户，用科学的方法掌握面试知识
        </p>
        <div class="flex justify-center space-x-4">
          <a-button
            type="default"
            size="large"
            shape="round"
            class="cta-btn"
            @click="navigateTo('/register')"
          >
            <span>免费注册</span>
            <template #icon>
              <ArrowRightOutlined />
            </template>
          </a-button>
          <a-button
            type="default"
            size="large"
            shape="round"
            class="cta-btn-outline"
            @click="navigateTo('/question-bank')"
          >
            浏览题库
          </a-button>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import {
  RocketOutlined,
  UserAddOutlined,
  ClockCircleOutlined,
  RobotOutlined,
  CalendarOutlined,
  CheckCircleOutlined,
  FormOutlined,
  ReadOutlined,
  SyncOutlined,
  TrophyOutlined,
  StarFilled,
  ArrowRightOutlined,
} from '@ant-design/icons-vue'
import { vAutoAnimate } from '@formkit/auto-animate/vue'
</script>

<style scoped>
/* 统计卡片动画 */
.stat-card {
  @apply transition-all duration-300 hover:scale-110;
}

/* Hero 按钮 */
.hero-btn {
  @apply bg-gradient-to-r from-blue-500 to-purple-600 border-0 shadow-lg px-8;
  @apply hover:shadow-xl hover:scale-105 transition-all duration-200;
}

.hero-btn-outline {
  @apply border-2 border-gray-300 dark:border-gray-600 hover:border-blue-500 hover:text-blue-600;
  @apply dark:hover:border-blue-400 dark:hover:text-blue-400;
  @apply hover:scale-105 transition-all duration-200 px-8;
}

/* 核心功能卡片 */
.feature-card {
  @apply bg-white dark:bg-gray-700 rounded-2xl p-8 shadow-lg hover:shadow-2xl transition-all duration-300;
  @apply border-2 border-gray-100 dark:border-gray-600 hover:border-blue-200 dark:hover:border-blue-500 hover:-translate-y-2;
}

.feature-icon-large {
  @apply w-20 h-20 rounded-2xl flex items-center justify-center mb-6 mx-auto;
  @apply shadow-lg;
}

/* 学习流程卡片 */
.process-card {
  @apply bg-white dark:bg-gray-700 rounded-xl p-6 shadow-md hover:shadow-lg transition-all duration-300;
  @apply border border-gray-100 dark:border-gray-600 hover:border-blue-200 dark:hover:border-blue-500 relative;
}

.process-number {
  @apply absolute -top-3 -left-3 w-8 h-8 rounded-full;
  @apply bg-gradient-to-r from-blue-500 to-purple-600 text-white;
  @apply flex items-center justify-center font-bold text-sm shadow-lg;
}

.process-icon {
  @apply w-14 h-14 rounded-xl flex items-center justify-center mb-4 mx-auto;
}

/* 用户评价卡片 */
.testimonial-card {
  @apply bg-white dark:bg-gray-700 rounded-xl p-6 shadow-md hover:shadow-lg transition-all duration-300;
  @apply border border-gray-100 dark:border-gray-600;
}

/* CTA 按钮 */
.cta-btn {
  @apply bg-white text-blue-600 font-semibold px-8 hover:bg-gray-50;
  @apply hover:scale-105 transition-all duration-200 shadow-lg;
}

.cta-btn-outline {
  @apply bg-transparent border-2 border-white text-white font-semibold px-8;
  @apply hover:bg-white hover:text-blue-600 hover:scale-105 transition-all duration-200;
  color: white !important;
}

.cta-btn-outline:hover {
  color: #2563EB !important;
}

/* 确保按钮内部文字颜色正确 */
.cta-btn-outline :deep(span) {
  color: inherit !important;
}

/* 图标居中 */
:deep(.anticon) {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  vertical-align: middle;
}
</style>

