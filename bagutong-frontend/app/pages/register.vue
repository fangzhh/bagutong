<template>
  <div class="register-page min-h-screen flex items-center justify-center bg-gradient-to-br from-blue-50 via-purple-50 to-pink-50 dark:from-gray-900 dark:via-gray-800 dark:to-gray-900 transition-colors duration-300">
    <div class="register-container bg-white dark:bg-gray-800 rounded-2xl shadow-xl p-8 w-full max-w-md transition-colors duration-300">
      <!-- Logo 和标题 -->
      <div class="text-center mb-8">
        <div class="logo-container mx-auto mb-4">
          <span class="logo-text">八</span>
        </div>
        <h1 class="text-2xl font-bold text-gray-900 dark:text-gray-100 mb-2 transition-colors duration-300">加入八股通</h1>
        <p class="text-gray-600 dark:text-gray-400 transition-colors duration-300">开启你的高效学习之旅</p>
      </div>

      <!-- 注册表单 -->
      <a-form
        :model="registerForm"
        :rules="rules"
        @finish="handleRegister"
      >
        <a-form-item name="userAccount">
          <a-input
            v-model:value="registerForm.userAccount"
            size="large"
            placeholder="请输入账号（4-16位）"
            class="input-apple"
          >
            <template #prefix>
              <UserOutlined class="text-gray-400" />
            </template>
          </a-input>
        </a-form-item>

        <a-form-item name="userPassword">
          <a-input-password
            v-model:value="registerForm.userPassword"
            size="large"
            placeholder="请输入密码（8-20位）"
            class="input-apple"
          >
            <template #prefix>
              <LockOutlined class="text-gray-400" />
            </template>
          </a-input-password>
        </a-form-item>

        <a-form-item name="checkPassword">
          <a-input-password
            v-model:value="registerForm.checkPassword"
            size="large"
            placeholder="请再次输入密码"
            class="input-apple"
          >
            <template #prefix>
              <SafetyOutlined class="text-gray-400" />
            </template>
          </a-input-password>
        </a-form-item>

        <a-form-item name="userName">
          <a-input
            v-model:value="registerForm.userName"
            size="large"
            placeholder="请输入昵称（选填）"
            class="input-apple"
          >
            <template #prefix>
              <SmileOutlined class="text-gray-400" />
            </template>
          </a-input>
        </a-form-item>

        <a-form-item>
          <div class="flex items-start">
            <a-checkbox v-model:checked="agreeTerms" class="mt-1 dark:text-gray-300">
              <span class="text-sm text-gray-600 dark:text-gray-400 transition-colors duration-300">
                我已阅读并同意
                <a href="#" class="text-blue-600 dark:text-blue-400 hover:text-blue-700 dark:hover:text-blue-300 transition-colors">《用户协议》</a>
                和
                <a href="#" class="text-blue-600 dark:text-blue-400 hover:text-blue-700 dark:hover:text-blue-300 transition-colors">《隐私政策》</a>
              </span>
            </a-checkbox>
          </div>
        </a-form-item>

        <a-form-item>
          <a-button
            type="primary"
            html-type="submit"
            size="large"
            block
            :loading="loading"
            :disabled="!agreeTerms"
            class="register-btn"
          >
            注册
          </a-button>
        </a-form-item>

        <div class="text-center">
          <span class="text-gray-600 dark:text-gray-400 transition-colors duration-300">已有账号？</span>
          <NuxtLink to="/login" class="text-blue-600 dark:text-blue-400 hover:text-blue-700 dark:hover:text-blue-300 ml-1 transition-colors">
            立即登录
          </NuxtLink>
        </div>
      </a-form>

      <!-- 特色功能介绍 -->
      <div class="mt-8 pt-6 border-t border-gray-200 dark:border-gray-700 transition-colors duration-300">
        <div class="text-center mb-4">
          <span class="text-sm text-gray-500 dark:text-gray-400 transition-colors duration-300">八股通核心功能</span>
        </div>
        <div class="grid grid-cols-3 gap-4">
          <div class="feature-item">
            <div class="feature-icon">
              <ClockCircleOutlined class="text-xl text-blue-600 dark:text-blue-400" />
            </div>
            <div class="feature-text">艾宾浩斯<br/>遗忘曲线</div>
          </div>
          <div class="feature-item">
            <div class="feature-icon">
              <RobotOutlined class="text-xl text-purple-600 dark:text-purple-400" />
            </div>
            <div class="feature-text">AI智能<br/>解析</div>
          </div>
          <div class="feature-item">
            <div class="feature-icon">
              <CalendarOutlined class="text-xl text-pink-600 dark:text-pink-400" />
            </div>
            <div class="feature-text">自定义<br/>记忆规划</div>
          </div>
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
  SafetyOutlined,
  SmileOutlined,
  ClockCircleOutlined,
  RobotOutlined,
  CalendarOutlined,
} from '@ant-design/icons-vue'
import type { Rule } from 'ant-design-vue/es/form'
import { userRegister } from '~/api/user'

// 设置页面元数据
definePageMeta({
  layout: false, // 不使用默认布局
})

const loading = ref(false)
const agreeTerms = ref(false)

// 注册表单
const registerForm = reactive({
  userAccount: '',
  userPassword: '',
  checkPassword: '',
  userName: '',
})

// 自定义验证规则
const validatePassword = async (_rule: any, value: string) => {
  if (value === '') {
    return Promise.reject('请输入密码')
  }
  if (value.length < 8) {
    return Promise.reject('密码长度不能小于 8 位')
  }
  if (value.length > 20) {
    return Promise.reject('密码长度不能大于 20 位')
  }
  return Promise.resolve()
}

const validateCheckPassword = async (_rule: any, value: string) => {
  if (value === '') {
    return Promise.reject('请再次输入密码')
  }
  if (value !== registerForm.userPassword) {
    return Promise.reject('两次输入的密码不一致')
  }
  return Promise.resolve()
}

// 表单验证规则
const rules: Record<string, Rule[]> = {
  userAccount: [
    { required: true, message: '请输入账号', trigger: 'blur' },
    { min: 4, message: '账号长度不能小于 4 位', trigger: 'blur' },
    { max: 16, message: '账号长度不能大于 16 位', trigger: 'blur' },
    {
      pattern: /^[a-zA-Z0-9_]+$/,
      message: '账号只能包含字母、数字和下划线',
      trigger: 'blur',
    },
  ],
  userPassword: [
    { required: true, validator: validatePassword, trigger: 'blur' },
  ],
  checkPassword: [
    { required: true, validator: validateCheckPassword, trigger: 'blur' },
  ],
  userName: [
    { max: 20, message: '昵称长度不能大于 20 位', trigger: 'blur' },
  ],
}

// 处理注册
const handleRegister = async () => {
  if (!agreeTerms.value) {
    message.warning('请先阅读并同意用户协议和隐私政策')
    return
  }

  loading.value = true
  try {
    const res = await userRegister({
      userAccount: registerForm.userAccount,
      userPassword: registerForm.userPassword,
      checkPassword: registerForm.checkPassword,
      userName: registerForm.userName || undefined,
    })

    if (res.code === 0) {
      message.success('注册成功，即将跳转到登录页')
      // 延迟跳转到登录页
      setTimeout(() => {
        navigateTo('/login')
      }, 1500)
    }
  } catch (error) {
    console.error('注册失败:', error)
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

.register-btn {
  @apply bg-gradient-to-r from-blue-500 to-purple-600 border-0 shadow-md;
  @apply hover:shadow-lg hover:scale-105 transition-all duration-200;
}

.register-btn:disabled {
  @apply opacity-50 cursor-not-allowed;
  @apply hover:scale-100 hover:shadow-md;
}

.input-apple {
  @apply rounded-xl;
}

.feature-item {
  @apply text-center;
}

.feature-icon {
  @apply w-12 h-12 rounded-xl mx-auto mb-2 flex items-center justify-center;
  @apply bg-gray-50 dark:bg-gray-700 hover:bg-gray-100 dark:hover:bg-gray-600 transition-colors duration-200;
}

.feature-text {
  @apply text-xs text-gray-600 dark:text-gray-400 leading-tight transition-colors duration-300;
}
</style>

