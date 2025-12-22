<template>
  <div class="register-page min-h-screen flex items-center justify-center bg-gradient-to-br from-blue-50 via-purple-50 to-pink-50 dark:from-gray-900 dark:via-gray-800 dark:to-gray-900 transition-colors duration-300 py-8 px-4">
    <div class="register-container bg-white dark:bg-gray-800 rounded-3xl shadow-2xl p-8 sm:p-10 w-full max-w-lg transition-colors duration-300">
      <!-- Logo 和标题 -->
      <div class="text-center mb-8">
        <div class="logo-container mx-auto mb-6">
          <img src="/logo1.png" alt="八股通 Logo" class="logo-image">
        </div>
        <h1 class="text-2xl font-bold text-gray-900 dark:text-gray-100 mb-2 transition-colors duration-300">注册八股通账号</h1>
        <p class="text-gray-600 dark:text-gray-400 transition-colors duration-300 text-sm">开启你的高效学习之旅</p>
      </div>

      <!-- Tab 切换 -->
      <div class="tab-container mb-8">
        <button
          :class="['tab-item', { active: registerMode === 'phone' }]"
          @click="registerMode = 'phone'"
        >
          手机注册
        </button>
        <button
          :class="['tab-item', { active: registerMode === 'email' }]"
          @click="registerMode = 'email'"
        >
          邮箱注册
        </button>
      </div>

      <!-- 手机注册表单 -->
      <a-form
        v-if="registerMode === 'phone'"
        :model="registerForm"
        :rules="rules"
        @finish="handleRegister"
      >
        <!-- 国家代码和手机号 -->
        <a-form-item name="phone">
          <div class="flex gap-2">
            <a-select
              v-model:value="registerForm.countryCode"
              style="width: 100px"
              size="large"
              class="input-apple"
            >
              <a-select-option value="+86">+86</a-select-option>
              <a-select-option value="+1">+1</a-select-option>
              <a-select-option value="+44">+44</a-select-option>
            </a-select>
            <a-input
              v-model:value="registerForm.phone"
              size="large"
              placeholder="请输入手机号"
              class="input-apple flex-1"
            />
          </div>
        </a-form-item>

        <!-- 验证码 -->
        <a-form-item name="verifyCode">
          <div class="flex gap-2">
            <a-input
              v-model:value="registerForm.verifyCode"
              size="large"
              placeholder="请输入验证码"
              class="input-apple flex-1"
            />
            <a-button
              size="large"
              class="verify-btn"
              :disabled="verifyCodeSent && verifyCountdown > 0"
              @click="sendVerifyCode"
            >
              {{ verifyCountdown > 0 ? `${verifyCountdown}s` : '获取验证码' }}
            </a-button>
          </div>
        </a-form-item>

        <!-- 密码 -->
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

        <!-- 确认密码 -->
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

        <!-- 用户协议 -->
        <a-form-item>
          <div class="flex items-start">
            <a-checkbox v-model:checked="agreeTerms" class="mt-1 dark:text-gray-300">
              <span class="text-xs text-gray-600 dark:text-gray-400 transition-colors duration-300">
                我已阅读并同意
                <a href="#" class="text-purple-600 dark:text-purple-400 hover:text-purple-700 dark:hover:text-purple-300 transition-colors">《用户协议》</a>
                和
                <a href="#" class="text-purple-600 dark:text-purple-400 hover:text-purple-700 dark:hover:text-purple-300 transition-colors">《隐私政策》</a>
              </span>
            </a-checkbox>
          </div>
        </a-form-item>

        <!-- 注册按钮 -->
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

        <!-- 登录链接 -->
        <div class="text-center mt-6">
          <span class="text-gray-600 dark:text-gray-400 transition-colors duration-300 text-sm">已有账号？</span>
          <NuxtLink to="/login" class="text-purple-600 dark:text-purple-400 hover:text-purple-700 dark:hover:text-purple-300 ml-1 transition-colors text-sm font-semibold">
            立即登录
          </NuxtLink>
        </div>
      </a-form>

      <!-- 邮箱注册表单 -->
      <a-form
        v-if="registerMode === 'email'"
        :model="emailRegisterForm"
        :rules="emailRules"
        @finish="handleEmailRegister"
      >
        <!-- 邮箱 -->
        <a-form-item name="email">
          <a-input
            v-model:value="emailRegisterForm.email"
            size="large"
            placeholder="请输入邮箱地址"
            class="input-apple"
          >
            <template #prefix>
              <MailOutlined class="text-gray-400" />
            </template>
          </a-input>
        </a-form-item>

        <!-- 验证码 -->
        <a-form-item name="verifyCode">
          <div class="flex gap-2">
            <a-input
              v-model:value="emailRegisterForm.verifyCode"
              size="large"
              placeholder="请输入验证码"
              class="input-apple flex-1"
            />
            <a-button
              size="large"
              class="verify-btn"
              :disabled="emailVerifyCodeSent && emailVerifyCountdown > 0"
              @click="sendEmailVerifyCode"
            >
              {{ emailVerifyCountdown > 0 ? `${emailVerifyCountdown}s` : '获取验证码' }}
            </a-button>
          </div>
        </a-form-item>

        <!-- 密码 -->
        <a-form-item name="userPassword">
          <a-input-password
            v-model:value="emailRegisterForm.userPassword"
            size="large"
            placeholder="请输入密码（8-20位）"
            class="input-apple"
          >
            <template #prefix>
              <LockOutlined class="text-gray-400" />
            </template>
          </a-input-password>
        </a-form-item>

        <!-- 确认密码 -->
        <a-form-item name="checkPassword">
          <a-input-password
            v-model:value="emailRegisterForm.checkPassword"
            size="large"
            placeholder="请再次输入密码"
            class="input-apple"
          >
            <template #prefix>
              <SafetyOutlined class="text-gray-400" />
            </template>
          </a-input-password>
        </a-form-item>

        <!-- 用户协议 -->
        <a-form-item>
          <div class="flex items-start">
            <a-checkbox v-model:checked="agreeTerms" class="mt-1 dark:text-gray-300">
              <span class="text-xs text-gray-600 dark:text-gray-400 transition-colors duration-300">
                我已阅读并同意
                <a href="#" class="text-purple-600 dark:text-purple-400 hover:text-purple-700 dark:hover:text-purple-300 transition-colors">《用户协议》</a>
                和
                <a href="#" class="text-purple-600 dark:text-purple-400 hover:text-purple-700 dark:hover:text-purple-300 transition-colors">《隐私政策》</a>
              </span>
            </a-checkbox>
          </div>
        </a-form-item>

        <!-- 注册按钮 -->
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

        <!-- 登录链接 -->
        <div class="text-center mt-6">
          <span class="text-gray-600 dark:text-gray-400 transition-colors duration-300 text-sm">已有账号？</span>
          <NuxtLink to="/login" class="text-purple-600 dark:text-purple-400 hover:text-purple-700 dark:hover:text-purple-300 ml-1 transition-colors text-sm font-semibold">
            立即登录
          </NuxtLink>
        </div>
      </a-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onUnmounted } from 'vue'
import { message } from 'ant-design-vue'
import { 
  LockOutlined, 
  SafetyOutlined, 
  MailOutlined, 
} from '@ant-design/icons-vue'
import type { Rule } from 'ant-design-vue/es/form'
import { 
  userRegister, 
  sendEmailCode, 
  emailRegister 
} from '~/api/user'

// 设置页面元数据
definePageMeta({
  layout: false, // 不使用默认布局
})

const loading = ref(false)
const agreeTerms = ref(false)
const registerMode = ref<'phone' | 'email'>('phone')

// 注册表单
const registerForm = reactive({
  countryCode: '+86',
  phone: '',
  verifyCode: '',
  userPassword: '',
  checkPassword: '',
})

// 验证码倒计时
const verifyCodeSent = ref(false)
const verifyCountdown = ref(0)
let countdownTimer: NodeJS.Timeout | null = null

// 邮箱注册表单
const emailRegisterForm = reactive({
  email: '',
  verifyCode: '',
  userPassword: '',
  checkPassword: '',
})

// 邮箱验证码倒计时
const emailVerifyCodeSent = ref(false)
const emailVerifyCountdown = ref(0)
let emailCountdownTimer: NodeJS.Timeout | null = null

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

const validateEmailPassword = async (_rule: any, value: string) => {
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

const validateEmailCheckPassword = async (_rule: any, value: string) => {
  if (value === '') {
    return Promise.reject('请再次输入密码')
  }
  if (value !== emailRegisterForm.userPassword) {
    return Promise.reject('两次输入的密码不一致')
  }
  return Promise.resolve()
}

// 表单验证规则
const rules: Record<string, Rule[]> = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入有效的手机号', trigger: 'blur' },
  ],
  verifyCode: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 6, message: '验证码为6位', trigger: 'blur' },
  ],
  userPassword: [
    { required: true, validator: validatePassword, trigger: 'blur' },
  ],
  checkPassword: [
    { required: true, validator: validateCheckPassword, trigger: 'blur' },
  ],
}

// 邮箱注册表单验证规则
const emailRules: Record<string, Rule[]> = {
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入有效的邮箱地址', trigger: 'blur' },
  ],
  verifyCode: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 6, message: '验证码为6位', trigger: 'blur' },
  ],
  userPassword: [
    { required: true, validator: validateEmailPassword, trigger: 'blur' },
  ],
  checkPassword: [
    { required: true, validator: validateEmailCheckPassword, trigger: 'blur' },
  ],
}

// 发送验证码
const sendVerifyCode = async () => {
  if (!registerForm.phone) {
    message.warning('请先输入手机号')
    return
  }
  if (!/^1[3-9]\d{9}$/.test(registerForm.phone)) {
    message.warning('请输入有效的手机号')
    return
  }

  try {
    // 调用发送验证码API
    // await sendSmsCode({ phone: registerForm.phone, countryCode: registerForm.countryCode })
    message.success('验证码已发送')
    verifyCodeSent.value = true
    verifyCountdown.value = 60

    // 倒计时
    countdownTimer = setInterval(() => {
      verifyCountdown.value--
      if (verifyCountdown.value <= 0) {
        if (countdownTimer) {
          clearInterval(countdownTimer)
          countdownTimer = null
        }
        verifyCodeSent.value = false
      }
    }, 1000)
  } catch (error) {
    console.error('发送验证码失败:', error)
    message.error('发送验证码失败')
  }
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
      phone: registerForm.phone,
      verifyCode: registerForm.verifyCode,
      userPassword: registerForm.userPassword,
      checkPassword: registerForm.checkPassword,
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
    message.error('注册失败')
  } finally {
    loading.value = false
  }
}

// 发送邮箱验证码
const sendEmailVerifyCode = async () => {
  if (!emailRegisterForm.email) {
    message.warning('请先输入邮箱地址')
    return
  }
  const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  if (!emailPattern.test(emailRegisterForm.email)) {
    message.warning('请输入有效的邮箱地址')
    return
  }

  try {
    // 调用发送验证码API
    await sendEmailCode({ email: emailRegisterForm.email, type: 'register' })
    emailVerifyCodeSent.value = true
    emailVerifyCountdown.value = 60

    emailCountdownTimer = setInterval(() => {
      emailVerifyCountdown.value--
      if (emailVerifyCountdown.value <= 0) {
        if (emailCountdownTimer) {
          clearInterval(emailCountdownTimer)
          emailCountdownTimer = null
        }
        emailVerifyCodeSent.value = false
      }
    }, 1000)
  } catch (error) {
    console.error('发送验证码失败:', error)
  }
}

// 处理邮箱注册
const handleEmailRegister = async () => {
  if (!agreeTerms.value) {
    message.warning('请先阅读并同意用户协议和隐私政策')
    return
  }

  loading.value = true
  try {
    const res = await emailRegister({
      email: emailRegisterForm.email,
      verifyCode: emailRegisterForm.verifyCode,
      userPassword: emailRegisterForm.userPassword,
      checkPassword: emailRegisterForm.checkPassword,
    })

    if (res.code === 0) {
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

// 清理倒计时
onUnmounted(() => {
  if (countdownTimer) {
    clearInterval(countdownTimer)
  }
  if (emailCountdownTimer) {
    clearInterval(emailCountdownTimer)
  }
})
</script>

<style scoped>
/* Logo 容器 */
.logo-container {
  width: 64px;
  height: 64px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.logo-image {
  width: 64px;
  height: 64px;
  object-fit: contain;
}

/* 输入框样式 */
.input-apple {
  border-radius: 8px !important;
}

/* 浅色模式下的输入框 */
.input-apple :deep(.ant-input),
.input-apple :deep(.ant-select-selector),
.input-apple :deep(.ant-input-password) {
  background-color: white !important;
  border-color: #d9d9d9 !important;
  color: rgba(0, 0, 0, 0.85) !important;
}

.input-apple :deep(.ant-input::placeholder),
.input-apple :deep(.ant-input-password::placeholder) {
  color: rgba(0, 0, 0, 0.45) !important;
}

.input-apple :deep(.ant-input-prefix),
.input-apple :deep(.ant-input-password-prefix) {
  color: rgba(0, 0, 0, 0.45) !important;
}

/* 深色模式下的输入框 */
.dark .input-apple :deep(.ant-input),
.dark .input-apple :deep(.ant-select-selector),
.dark .input-apple :deep(.ant-input-password) {
  background-color: #1f2937 !important;
  border-color: #4b5563 !important;
  color: #ffffff !important;
}

.dark .input-apple :deep(.ant-input::placeholder),
.dark .input-apple :deep(.ant-input-password::placeholder) {
  color: #9ca3af !important;
}

.dark .input-apple :deep(.ant-input-prefix),
.dark .input-apple :deep(.ant-input-password-prefix) {
  color: #9ca3af !important;
}

/* 深色模式下的选择器 */
.dark .input-apple :deep(.ant-select-selector) {
  background-color: #1f2937 !important;
  border-color: #4b5563 !important;
}

.dark .input-apple :deep(.ant-select-selection-item) {
  color: #e5e7eb !important;
}

.dark .input-apple :deep(.ant-select-selection-placeholder) {
  color: #9ca3af !important;
}

.dark .input-apple :deep(.ant-select-arrow) {
  color: #9ca3af !important;
}

/* 深色模式下的下拉菜单 */
.dark :deep(.ant-select-dropdown) {
  background-color: #111827 !important;
}

.dark :deep(.ant-select-item) {
  color: #e5e7eb !important;
}

/* 获取验证码按钮 */
.verify-btn {
  border: 1px solid #9333ea !important;
  color: #9333ea !important;
  background: white !important;
  border-radius: 8px !important;
  transition: all 0.3s ease;
}

.verify-btn:hover:not(:disabled) {
  border-color: #7e22ce !important;
  color: #7e22ce !important;
  background: rgba(147, 51, 234, 0.05) !important;
}

.verify-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.dark .verify-btn {
  background: rgb(55, 65, 81) !important;
  border-color: #d8b4fe !important;
  color: #d8b4fe !important;
}

/* 注册按钮 */
.register-btn {
  background: linear-gradient(135deg, #3b82f6 0%, #9333ea 100%) !important;
  border: none !important;
  border-radius: 8px !important;
  font-size: 16px;
  font-weight: 600;
  height: 44px;
  box-shadow: 0 4px 12px rgba(147, 51, 234, 0.2);
  transition: all 0.3s ease;
  color: #ffffff;
}

.register-btn:hover:not(:disabled) {
  box-shadow: 0 6px 16px rgba(147, 51, 234, 0.3);
  transform: translateY(-2px);
}

.register-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* Tab 容器 */
.tab-container {
  display: flex;
  justify-content: center;
  gap: 0;
  border-bottom: 1px solid #e5e7eb;
  margin-bottom: 24px;
  position: relative;
}

.dark .tab-container {
  border-bottom-color: #747e8e;
}

.tab-item {
  flex: 1;
  padding: 12px 16px;
  text-align: center;
  font-size: 16px;
  font-weight: 500;
  color: #999;
  cursor: pointer;
  transition: all 0.3s ease;
  background: none;
  border: none;
  position: relative;
}

.tab-item:hover {
  color: #666;
}

.dark .tab-item:hover {
  color: #999;
}

.tab-item.active {
  color: #3b82f6;
}

.dark .tab-item.active {
  color: #60a5fa;
}

.tab-item.active::after {
  content: '';
  position: absolute;
  bottom: -1px;
  left: 0;
  right: 0;
  height: 3px;
  background: #3b82f6;
  transition: all 0.3s ease;
}

.dark .tab-item.active::after {
  background: #60a5fa;
}
</style>

