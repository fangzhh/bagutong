<template>
  <div class="login-page min-h-screen flex items-center justify-center bg-gradient-to-br from-blue-50 via-purple-50 to-pink-50 dark:from-gray-900 dark:via-gray-800 dark:to-gray-900 transition-colors duration-300">
    <div class="login-container bg-white dark:bg-gray-800 rounded-2xl shadow-xl p-8 w-full max-w-md transition-colors duration-300">
      <!-- Logo 和标题 -->
      <div class="text-center mb-8">
        <div class="logo-container mx-auto mb-4">
          <span class="logo-text">八</span>
        </div>
        <h1 class="text-2xl font-bold text-gray-900 dark:text-gray-100 mb-2 transition-colors duration-300">欢迎回来</h1>
        <p class="text-gray-600 dark:text-gray-400 transition-colors duration-300">登录八股通，开始你的学习之旅</p>
      </div>

      <!-- 登录表单 -->
      <a-form
        :model="loginForm"
        :rules="rules"
        @finish="handleLogin"
      >
        <a-form-item name="userAccount">
          <a-input
            v-model:value="loginForm.userAccount"
            size="large"
            placeholder="请输入账号"
            class="input-apple"
          >
            <template #prefix>
              <UserOutlined class="text-gray-400" />
            </template>
          </a-input>
        </a-form-item>

        <a-form-item name="userPassword">
          <a-input-password
            v-model:value="loginForm.userPassword"
            size="large"
            placeholder="请输入密码"
            class="input-apple"
          >
            <template #prefix>
              <LockOutlined class="text-gray-400" />
            </template>
          </a-input-password>
        </a-form-item>

        <a-form-item>
          <div class="flex items-center justify-between">
            <a-checkbox v-model:checked="rememberMe" class="dark:text-gray-300">
              记住我
            </a-checkbox>
            <a href="#" class="text-blue-600 dark:text-blue-400 hover:text-blue-700 dark:hover:text-blue-300 transition-colors">
              忘记密码？
            </a>
          </div>
        </a-form-item>

        <a-form-item>
          <a-button
            type="primary"
            html-type="submit"
            size="large"
            block
            :loading="loading"
            class="login-btn"
          >
            登录
          </a-button>
        </a-form-item>

        <div class="text-center">
          <span class="text-gray-600 dark:text-gray-400 transition-colors duration-300">还没有账号？</span>
          <NuxtLink to="/register" class="text-blue-600 dark:text-blue-400 hover:text-blue-700 dark:hover:text-blue-300 ml-1 transition-colors">
            立即注册
          </NuxtLink>
        </div>
      </a-form>

      <!-- 第三方登录 -->
      <div class="mt-8">
        <div class="relative">
          <div class="absolute inset-0 flex items-center">
            <div class="w-full border-t border-gray-200 dark:border-gray-700 transition-colors duration-300"></div>
          </div>
          <div class="relative flex justify-center text-sm">
            <span class="px-4 bg-white dark:bg-gray-800 text-gray-500 dark:text-gray-400 transition-colors duration-300">或使用以下方式登录</span>
          </div>
        </div>

        <div class="mt-6 grid grid-cols-3 gap-3">
          <a-button class="social-btn">
            <WechatOutlined class="text-xl text-green-600 dark:text-green-400" />
          </a-button>
          <a-button class="social-btn">
            <QqOutlined class="text-xl text-blue-600 dark:text-blue-400" />
          </a-button>
          <a-button class="social-btn">
            <GithubOutlined class="text-xl text-gray-900 dark:text-gray-100" />
          </a-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { message } from 'ant-design-vue'
import {
  UserOutlined,
  LockOutlined,
  WechatOutlined,
  QqOutlined,
  GithubOutlined,
} from '@ant-design/icons-vue'
import type { Rule } from 'ant-design-vue/es/form'

// 设置页面元数据
definePageMeta({
  layout: false, // 不使用默认布局
})

const { login } = useUser()
const loading = ref(false)
const rememberMe = ref(false)

// 登录表单
const loginForm = reactive({ 
  userAccount: '',
  userPassword: '',
})

// 表单验证规则
const rules: Record<string, Rule[]> = {
  userAccount: [
    { required: true, message: '请输入账号', trigger: 'blur' },
    { min: 4, message: '账号长度不能小于 4 位', trigger: 'blur' },
  ],
  userPassword: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 8, message: '密码长度不能小于 8 位', trigger: 'blur' },
  ],
}

// 处理登录
const handleLogin = async () => {
  loading.value = true
  try {
    const success = await login(loginForm)
    if (success) {
      message.success('登录成功')
      // 跳转到首页
      navigateTo('/')
    }
  } catch (error) {
    console.error('登录失败:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.logo-container {
  @apply w-16 h-16 rounded-2xl flex items-center justify-center shadow-lg;
  @apply bg-gradient-to-br from-blue-500 to-purple-600;
}

.logo-text {
  @apply text-white font-bold text-3xl;
}

.login-btn {
  @apply bg-gradient-to-r from-blue-500 to-purple-600 border-0 shadow-md;
  @apply hover:shadow-lg hover:scale-105 transition-all duration-200;
}

.social-btn {
  @apply flex items-center justify-center hover:bg-gray-50;
  @apply transition-all duration-200 hover:scale-105;
}

.input-apple {
  @apply rounded-xl;
}
</style>

