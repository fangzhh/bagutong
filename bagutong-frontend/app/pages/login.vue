<template>
  <div class="login-page min-h-screen flex items-center justify-center bg-gradient-to-br from-blue-50 via-purple-50 to-pink-50 dark:from-gray-900 dark:via-gray-800 dark:to-gray-900 transition-colors duration-300 py-8 px-4">
    <!-- 主容器 -->
    <div class="login-container bg-white dark:bg-gray-800 rounded-2xl shadow-xl p-8 w-full max-w-md transition-colors duration-300 relative">
      <!-- 右上角二维码图标 -->
      <div v-if="!showQrcodeContent" class="qrcode-icon-wrapper">
        <a-tooltip title="扫码登录">
          <button
            class="qrcode-icon-btn"
            @click="showQrcodeContent = true"
          >
            <QrcodeOutlined class="text-2xl text-blue-500" />
          </button>
        </a-tooltip>
      </div>

      <!-- 二维码登录页面 -->
      <div v-if="showQrcodeContent" class="qrcode-login-page">
        <!-- 返回按钮 -->
        <div class="qrcode-header">
          <a-tooltip title="返回登录">
            <button
              class="return-icon-btn"
              @click="showQrcodeContent = false"
            >
              <DesktopOutlined class="text-2xl text-blue-500" />
            </button>
          </a-tooltip>
        </div>

        <!-- 标题 -->
        <div class="text-center mb-8">
          <h2 class="text-2xl font-bold text-gray-900 dark:text-gray-100 mb-2">手机扫码，安全登录</h2>
          <p class="text-gray-600 dark:text-gray-400 text-sm">请打开"设置">"八股通账号"扫码登录</p>
        </div>

        <!-- 二维码 -->
        <div class="qrcode-display mx-auto mb-8">
          <div class="qrcode-grid">
            <!-- 二维码占位符 -->
            <div v-for="i in 400" :key="i" class="qrcode-cell" :style="{ backgroundColor: Math.random() > 0.5 ? '#000' : '#fff' }" />
          </div>
        </div>

        <!-- 两周内自动登录 -->
        <div class="mb-6">
          <a-checkbox v-model:checked="rememberMe" class="text-gray-700 dark:text-gray-300">
            两周内自动登录
          </a-checkbox>
        </div>

        <!-- 遇到问题链接 -->
        <div class="text-center">
          <a href="#" class="text-purple-600 hover:text-purple-700 dark:text-purple-400 dark:hover:text-purple-300 text-sm transition-colors">
            <InfoCircleOutlined class="mr-1" />
            扫码登录遇到问题
          </a>
        </div>
      </div>

      <!-- Logo -->
      <div v-else class="text-center mb-8">
        <div class="logo-container mx-auto mb-4">
          <img src="/logo1.png" alt="八股通 Logo" class="logo-image">
        </div>
      </div>

      <!-- Tab 切换 -->
      <div v-if="!showQrcodeContent" class="tab-container mb-8">
        <button
          :class="['tab-item', { active: loginMode === 'sms' }]"
          @click="loginMode = 'sms'"
        >
          手机登录
        </button>
        <button
          :class="['tab-item', { active: loginMode === 'password' }]"
          @click="loginMode = 'password'"
        >
          账号登录
        </button>
        <button
          :class="['tab-item', { active: loginMode === 'email' }]"
          @click="loginMode = 'email'"
        >
          邮箱登录
        </button>
      </div>

      <!-- 短信验证码登录表单 -->
      <a-form
        v-if="!showQrcodeContent && loginMode === 'sms'"
        :model="smsForm"
        :rules="smsRules"
        @finish="handleSmsLogin"
      >
        <!-- 国家代码和手机号 -->
        <a-form-item name="phone">
          <div class="flex gap-2">
            <a-select
              v-model:value="smsForm.countryCode"
              style="width: 100px"
              size="large"
              class="input-apple"
            >
              <a-select-option value="+86">+86</a-select-option>
              <a-select-option value="+1">+1</a-select-option>
              <a-select-option value="+44">+44</a-select-option>
            </a-select>
            <a-input
              v-model:value="smsForm.phone"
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
              v-model:value="smsForm.verifyCode"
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

        <!-- 两周内自动登录 -->
        <a-form-item>
          <div class="flex items-center justify-between">
            <a-checkbox v-model:checked="rememberMe" class="dark:text-gray-300">
              两周内自动登录
            </a-checkbox>
            <a href="#" class="text-purple-600 dark:text-purple-400 hover:text-purple-700 dark:hover:text-purple-300 transition-colors text-sm">
              登录遇到问题
            </a>
          </div>
        </a-form-item>

        <!-- 登录按钮 -->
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
      </a-form>

      <!-- 密码登录表单 -->
      <a-form
        v-if="!showQrcodeContent && loginMode === 'password'"
        :model="passwordForm"
        :rules="passwordRules"
        @finish="handlePasswordLogin"
      >
        <a-form-item name="userAccount">
          <a-input
            v-model:value="passwordForm.userAccount"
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
            v-model:value="passwordForm.userPassword"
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
            <a href="#" class="text-purple-600 dark:text-purple-400 hover:text-purple-700 dark:hover:text-purple-300 transition-colors text-sm">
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
      </a-form>

      <!-- 邮箱登录表单 -->
      <a-form
        v-if="!showQrcodeContent && loginMode === 'email'"
        :model="emailForm"
        :rules="emailRules"
        @finish="handleEmailLogin"
      >
        <a-form-item name="email">
          <a-input
            v-model:value="emailForm.email"
            size="large"
            placeholder="请输入邮箱地址"
            class="input-apple"
          >
            <template #prefix>
              <MailOutlined class="text-gray-400" />
            </template>
          </a-input>
        </a-form-item>

        <a-form-item name="verifyCode">
          <div class="flex gap-2">
            <a-input
              v-model:value="emailForm.verifyCode"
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

        <a-form-item>
          <div class="flex items-center justify-between">
            <a-checkbox v-model:checked="rememberMe" class="dark:text-gray-300">
              两周内自动登录
            </a-checkbox>
            <a href="#" class="text-purple-600 dark:text-purple-400 hover:text-purple-700 dark:hover:text-purple-300 transition-colors text-sm">
              登录遇到问题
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
      </a-form>

      <!-- 注册链接 -->
      <div v-if="!showQrcodeContent" class="text-center mt-6 mb-8">
        <a-button class="register-btn" block>
          <NuxtLink to="/register" class="text-purple-600 dark:text-purple-400 hover:text-purple-700 dark:hover:text-purple-300 transition-colors font-semibold">
            注册八股通账号
          </NuxtLink>
        </a-button>
      </div>

      <!-- 其他方式登录 -->
      <div v-if="!showQrcodeContent" class="mt-8">
        <div class="relative">
          <div class="absolute inset-0 flex items-center">
            <div class="w-full border-t border-gray-200 dark:border-gray-700 transition-colors duration-300"/>
          </div>
          <div class="relative flex justify-center text-sm">
            <span class="px-4 bg-white dark:bg-gray-800 text-gray-500 dark:text-gray-400 transition-colors duration-300">其他方式登录</span>
          </div>
        </div>

        <div class="mt-6 flex justify-center gap-4">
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
import { reactive, ref, onUnmounted } from 'vue'
import { message } from 'ant-design-vue'
import { sendEmailCode, emailLogin } from '~/api/user'
import {
  UserOutlined,
  LockOutlined,
  WechatOutlined,
  QqOutlined,
  GithubOutlined,
  QrcodeOutlined,
  DesktopOutlined,
  MailOutlined,
  InfoCircleOutlined,
} from '@ant-design/icons-vue'
import type { Rule } from 'ant-design-vue/es/form'

// 设置页面元数据
definePageMeta({
  layout: false, // 不使用默认布局
})

const { login, currentUser, isLogin } = useUser()
const route = useRoute() // Nuxt 自动提供的路由对象
const loading = ref(false)
const rememberMe = ref(false)
const loginMode = ref<'sms' | 'password' | 'email'>('sms')
const showQrcodeContent = ref(false) // 控制是否显示二维码内容

// 短信验证码登录表单
const smsForm = reactive({
  countryCode: '+86',
  phone: '',
  verifyCode: '',
})

// 密码登录表单
const passwordForm = reactive({
  userAccount: '',
  userPassword: '',
})

// 验证码倒计时
const verifyCodeSent = ref(false)
const verifyCountdown = ref(0)
let countdownTimer: NodeJS.Timeout | null = null

// 邮箱登录表单
const emailForm = reactive({
  email: '',
  verifyCode: '',
})

// 邮箱验证码倒计时
const emailVerifyCodeSent = ref(false)
const emailVerifyCountdown = ref(0)
let emailCountdownTimer: NodeJS.Timeout | null = null

// 短信验证码表单验证规则
const smsRules: Record<string, Rule[]> = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入有效的手机号', trigger: 'blur' },
  ],
  verifyCode: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 6, message: '验证码为6位', trigger: 'blur' },
  ],
}

// 密码登录表单验证规则
const passwordRules: Record<string, Rule[]> = {
  userAccount: [
    { required: true, message: '请输入账号', trigger: 'blur' },
    { min: 4, message: '账号长度不能小于 4 位', trigger: 'blur' },
  ],
  userPassword: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 8, message: '密码长度不能小于 8 位', trigger: 'blur' },
  ],
}

// 邮箱登录表单验证规则
const emailRules: Record<string, Rule[]> = {
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入有效的邮箱地址', trigger: 'blur' },
  ],
  verifyCode: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 6, message: '验证码为6位', trigger: 'blur' },
  ],
}

// 发送验证码
const sendVerifyCode = async () => {
  if (!smsForm.phone) {
    message.warning('请先输入手机号')
    return
  }
  if (!/^1[3-9]\d{9}$/.test(smsForm.phone)) {
    message.warning('请输入有效的手机号')
    return
  }

  try {
    // 调用发送验证码API
    // await sendSmsCode({ phone: smsForm.phone, countryCode: smsForm.countryCode })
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

// 处理短信验证码登录
const handleSmsLogin = async () => {
  loading.value = true
  try {
    // 调用短信登录API
    // const success = await smsLogin({ phone: smsForm.phone, verifyCode: smsForm.verifyCode })
    message.success('登录成功')
    // 如果有 redirect 参数，跳转到指定页面，否则跳转到首页
    const redirect = route.query.redirect as string || '/'
    navigateTo(redirect)
  } catch (error) {
    console.error('登录失败:', error)
    message.error('登录失败')
  } finally {
    loading.value = false
  }
}

// 处理密码登录
const handlePasswordLogin = async () => {
  loading.value = true
  console.log('🔵 开始登录...')
  console.log('账号:', passwordForm.userAccount)

  try {
    const success = await login(passwordForm)
    console.log('🔵 登录结果:', success)
    console.log('🔵 当前用户:', currentUser.value)
    console.log('🔵 是否登录:', isLogin.value)

    if (success) {
      console.log('✅ 登录成功！')

      // 如果有 redirect 参数，跳转到指定页面，否则跳转到首页
      const redirect = route.query.redirect as string || '/'
      console.log('🔵 准备跳转到:', redirect)

      // 等待状态更新
      await nextTick()
      console.log('🔵 状态已更新，开始跳转...')

      // 使用客户端路由跳转（不会触发页面刷新）
      await navigateTo(redirect)
    } else {
      console.log('❌ 登录失败')
      // 模拟模式下，login 函数已经显示了错误消息
    }
  } catch (error) {
    console.error('❌ 登录异常:', error)
  } finally {
    loading.value = false
  }
}

// 发送邮箱验证码
const sendEmailVerifyCode = async () => {
  if (!emailForm.email) {
    message.warning('请先输入邮箱地址')
    return
  }
  const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  if (!emailPattern.test(emailForm.email)) {
    message.warning('请输入有效的邮箱地址')
    return
  }

  try {
    // 调用发送验证码API
    await sendEmailCode({ email: emailForm.email, type: 'login' })
    emailVerifyCodeSent.value = true
    emailVerifyCountdown.value = 60

    // 倒计时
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

// 处理邮箱登录
const handleEmailLogin = async () => {
  loading.value = true
  try {
    // 调用邮箱登录API
    const res = await emailLogin({ email: emailForm.email, code: emailForm.verifyCode })
    if (res.code === 0) {
      // 登录成功后刷新用户信息
      await login(res.data)
      // 如果有 redirect 参数，跳转到指定页面，否则跳转到首页
      const redirect = route.query.redirect as string || '/'
      navigateTo(redirect)
    }
  } catch (error) {
    console.error('登录失败:', error)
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

/* 右上角二维码图标包装器 */
.qrcode-icon-wrapper {
  position: absolute;
  top: 8px;
  right: 8px;
  z-index: 10;
}

/* 二维码登录页面 */
.qrcode-login-page {
  position: relative;
  min-height: 500px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

/* 二维码页面头部 */
.qrcode-header {
  position: absolute;
  top: 8px;
  right: 8px;
}

/* 二维码显示 */
.qrcode-display {
  width: 280px;
  height: 280px;
  border: 2px solid #f4f4f4;
  border-radius: 8px;
  overflow: hidden;
  background: white;
  display: flex;
  align-items: center;
  justify-content: center;
}

.dark .qrcode-display {
  background: #1f2937;
  border-color: #5c5b5b;
}

/* 二维码网格 */
.qrcode-grid {
  width: 100%;
  height: 100%;
  display: grid;
  grid-template-columns: repeat(20, 1fr);
  grid-template-rows: repeat(20, 1fr);
  gap: 0;
}

/* 二维码单元格 */
.qrcode-cell {
  width: 100%;
  height: 100%;
}

/* 二维码按钮 */
.qrcode-icon-btn {
  width: 44px;
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  border: none;
  background: rgba(147, 51, 234, 0.1);
  cursor: pointer;
  transition: all 0.3s ease;
}

.qrcode-icon-btn:hover {
  background: rgba(147, 51, 234, 0.2);
  transform: scale(1.05);
}

/* 返回按钮 */
.return-icon-btn {
  width: 44px;
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  border: none;
  background: rgba(147, 51, 234, 0.1);
  cursor: pointer;
  transition: all 0.3s ease;
}

.return-icon-btn:hover {
  background: rgba(147, 51, 234, 0.2);
  transform: scale(1.05);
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

.dark :deep(.ant-select-item:hover) {
  background-color: #1f2937 !important;
}

/* 获取验证码按钮 */
.verify-btn {
  border: 1px solid #9333ea !important;
  color: #9333ea !important;
  background: white !important;
  border-radius: 8px !important;
  transition: all 0.3s ease;
  font-weight: 500;
}

.verify-btn:hover:not(:disabled) {
  border-color: #7e22ce !important;
  color: #7e22ce !important;
  background: rgba(147, 51, 234, 0.05) !important;
}

.verify-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.dark .verify-btn {
  background: rgb(55, 65, 81) !important;
  border-color: #d8b4fe !important;
  color: #d8b4fe !important;
}

/* 登录按钮 */
.login-btn {
  background: linear-gradient(135deg, #3b82f6 0%, #9333ea 100%) !important;
  border: none !important;
  border-radius: 8px !important;
  font-size: 16px;
  font-weight: 600;
  height: 44px;
  box-shadow: 0 2px 8px rgba(147, 51, 234, 0.2);
  transition: all 0.3s ease;
}

.login-btn:hover {
  background: linear-gradient(135deg, #2563eb 0%, #7e22ce 100%) !important;
  box-shadow: 0 4px 12px rgba(147, 51, 234, 0.3);
}

/* 注册按钮 */
.register-btn {
  border: 2px solid #9333ea !important;
  color: #9333ea !important;
  background: white !important;
  border-radius: 8px !important;
  font-size: 16px;
  font-weight: 600;
  height: 44px;
  transition: all 0.3s ease;
}

.register-btn:hover {
  border-color: #7e22ce !important;
  color: #7e22ce !important;
  background: rgba(147, 51, 234, 0.05) !important;
}

.dark .register-btn {
  background: rgb(55, 65, 81) !important;
  border-color: #d8b4fe !important;
  color: #d8b4fe !important;
}

.dark .register-btn:hover {
  border-color: #9333ea !important;
  background: rgba(147, 51, 234, 0.1) !important;
}

/* 社交按钮 */
.social-btn {
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  border: 1px solid #e5e7eb !important;
  background: white !important;
  cursor: pointer;
  transition: all 0.3s ease;
}

.social-btn:hover {
  border-color: #3b82f6 !important;
  background: rgba(59, 130, 246, 0.05) !important;
  transform: scale(1.1);
}

.dark .social-btn {
  border-color: #374151 !important;
  background: rgb(55, 65, 81) !important;
}

.dark .social-btn:hover {
  border-color: #60a5fa !important;
  background: rgba(96, 165, 250, 0.1) !important;
}
</style>

