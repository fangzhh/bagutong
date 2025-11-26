<template>
  <div class="profile-page min-h-screen bg-gradient-to-br from-blue-50 via-purple-50 to-pink-50 dark:from-gray-900 dark:via-gray-800 dark:to-gray-900 transition-colors duration-300 py-12 px-4">
    <div class="max-w-4xl mx-auto">
      <!-- 顶部标题 -->
      <div class="text-center mb-8">
        <h1 class="text-3xl font-bold text-gray-900 dark:text-gray-400 mb-2">
          个人中心
        </h1>
        <p class="text-gray-600 dark:text-gray-400">
          管理您的账号信息和设置
        </p>
      </div>

      <!-- 主内容卡片 -->
      <div class="bg-white dark:bg-gray-800 rounded-3xl shadow-xl overflow-hidden transition-colors duration-300">
        <!-- 用户信息头部 -->
        <div class="profile-header bg-gradient-to-r from-blue-500 to-purple-600 p-8 text-white">
          <div class="flex flex-col items-center">
            <!-- 头像 -->
            <div class="relative group">
              <a-avatar
                :src="currentUser?.userAvatar || defaultAvatar"
                :size="120"
                class="border-4 border-white shadow-lg cursor-pointer transition-transform duration-300 group-hover:scale-105"
                @click="showAvatarModal = true"
              >
                <template #icon>
                  <UserOutlined />
                </template>
              </a-avatar>
              <!-- 头像悬停提示 -->
              <div class="absolute inset-0 flex items-center justify-center bg-black bg-opacity-50 rounded-full opacity-0 group-hover:opacity-100 transition-opacity duration-300 cursor-pointer" @click="showAvatarModal = true">
                <CameraOutlined class="text-3xl text-white" />
              </div>
            </div>

            <!-- 用户名和等级 -->
            <div class="flex items-center mt-4 space-x-2">
              <h2 class="text-2xl font-bold">
                {{ currentUser?.userName || '未设置昵称' }}
              </h2>
              <span class="user-level-tag">
                Lv{{ userLevel }}
              </span>
            </div>
            <p class="text-blue-100 mt-1">
              {{ currentUser?.userProfile || '这个人很懒，什么都没留下' }}
            </p>
          </div>
        </div>

        <!-- 设置选项列表 -->
        <div class="p-6 space-y-2">
          <!-- 账号信息 -->
          <div class="setting-section">
            <h3 class="section-title">账号信息</h3>
            
            <!-- 修改昵称 -->
            <div class="setting-item" @click="showNicknameModal = true">
              <div class="flex items-center">
                <EditOutlined class="text-xl text-blue-500 mr-3" />
                <div>
                  <div class="setting-label">昵称</div>
                  <div class="setting-value">{{ currentUser?.userName || '未设置' }}</div>
                </div>
              </div>
              <RightOutlined class="text-gray-400" />
            </div>

            <!-- 修改密码 -->
            <div class="setting-item" @click="showPasswordModal = true">
              <div class="flex items-center">
                <LockOutlined class="text-xl text-green-500 mr-3" />
                <div>
                  <div class="setting-label">密码</div>
                  <div class="setting-value">修改登录密码</div>
                </div>
              </div>
              <RightOutlined class="text-gray-400" />
            </div>
          </div>

          <!-- 安全设置 -->
          <div class="setting-section">
            <h3 class="section-title">安全设置</h3>
            
            <!-- 手机号 -->
            <div class="setting-item" @click="showPhoneModal = true">
              <div class="flex items-center">
                <PhoneOutlined class="text-xl text-purple-500 mr-3" />
                <div>
                  <div class="setting-label">安全手机号</div>
                  <div class="setting-value">{{ maskedPhone || '未绑定' }}</div>
                </div>
              </div>
              <RightOutlined class="text-gray-400" />
            </div>

            <!-- 邮箱 -->
            <div class="setting-item" @click="showEmailModal = true">
              <div class="flex items-center">
                <MailOutlined class="text-xl text-orange-500 mr-3" />
                <div>
                  <div class="setting-label">邮箱</div>
                  <div class="setting-value">{{ maskedEmail || '未绑定' }}</div>
                </div>
              </div>
              <RightOutlined class="text-gray-400" />
            </div>
          </div>

          <!-- 授权登录 -->
          <div class="setting-section">
            <h3 class="section-title">授权登录</h3>
            <div class="auth-container flex items-center justify-between">
              <!-- 微信 -->
              <div class="auth-item" @click="handleAuthLogin('wechat')">
                <div class="auth-icon-wrapper wechat-bg">
                  <WechatOutlined class="auth-icon-text text-white" />
                </div>
                <div class="auth-content-inline">
                  <h4 class="auth-title-inline">微信</h4>
                  <p class="auth-status-inline">{{ wechatStatus }}</p>
                </div>
              </div>

              <!-- QQ -->
              <div class="auth-item" @click="handleAuthLogin('qq')">
                <div class="auth-icon-wrapper qq-bg">
                  <QqOutlined class="auth-icon-text text-white" />
                </div>
                <div class="auth-content-inline">
                  <h4 class="auth-title-inline">QQ</h4>
                  <p class="auth-status-inline">{{ qqStatus }}</p>
                </div>
              </div>

              <!-- GitHub -->
              <div class="auth-item" @click="handleAuthLogin('github')">
                <div class="auth-icon-wrapper github-bg">
                  <GithubOutlined class="auth-icon-text text-white" />
                </div>
                <div class="auth-content-inline">
                  <h4 class="auth-title-inline">GitHub</h4>
                  <p class="auth-status-inline">{{ githubStatus }}</p>
                </div>
              </div>
            </div>
          </div>

          <!-- 账号操作 -->
          <div class="setting-section">
            <h3 class="section-title">账号操作</h3>
            
            <!-- 退出登录 -->
            <div class="setting-item" @click="handleLogout">
              <div class="flex items-center">
                <LogoutOutlined class="text-xl text-red-500 mr-3" />
                <div>
                  <div class="setting-label text-red-600 dark:text-red-400">退出登录</div>
                </div>
              </div>
              <RightOutlined class="text-gray-400" />
            </div>

            <!-- 注销账号 -->
            <div class="setting-item" @click="showDeleteModal = true">
              <div class="flex items-center">
                <DeleteOutlined class="text-xl text-red-500 mr-3" />
                <div>
                  <div class="setting-label text-red-600 dark:text-red-400">注销账号</div>
                  <div class="setting-value text-red-400">此操作不可恢复</div>
                </div>
              </div>
              <RightOutlined class="text-gray-400" />
            </div>
          </div>
        </div>
      </div>

      <!-- 返回首页按钮 -->
      <div class="text-center mt-8">
        <a-button
          type="default"
          size="large"
          shape="round"
          class="back-btn"
          @click="navigateTo('/')"
        >
          <template #icon>
            <HomeOutlined />
          </template>
          返回首页
        </a-button>
      </div>
    </div>

    <!-- 修改头像弹窗 -->
    <a-modal
      v-model:open="showAvatarModal"
      title="修改头像"
      :footer="null"
      centered
      :width="400"
    >
      <div class="text-center py-6">
        <a-upload
          :show-upload-list="false"
          :before-upload="handleAvatarUpload"
          accept="image/*"
        >
          <a-button type="primary" size="large" shape="round">
            <template #icon>
              <UploadOutlined />
            </template>
            选择图片
          </a-button>
        </a-upload>
        <p class="text-gray-500 text-sm mt-4">支持 JPG、PNG 格式，大小不超过 2MB</p>
      </div>
    </a-modal>

    <!-- 修改昵称弹窗 -->
    <a-modal
      v-model:open="showNicknameModal"
      title="修改昵称"
      centered
      :width="400"
      @ok="handleUpdateNickname"
    >
      <a-form :model="nicknameForm" layout="vertical" class="mt-4">
        <a-form-item label="新昵称">
          <a-input
            v-model:value="nicknameForm.nickname"
            placeholder="请输入新昵称"
            size="large"
            :maxlength="20"
          />
        </a-form-item>
      </a-form>
    </a-modal>

    <!-- 修改密码弹窗 -->
    <a-modal
      v-model:open="showPasswordModal"
      title="修改密码"
      centered
      :width="400"
      @ok="handleUpdatePassword"
    >
      <a-form :model="passwordForm" layout="vertical" class="mt-4">
        <a-form-item label="原密码">
          <a-input-password
            v-model:value="passwordForm.oldPassword"
            placeholder="请输入原密码"
            size="large"
          />
        </a-form-item>
        <a-form-item label="新密码">
          <a-input-password
            v-model:value="passwordForm.newPassword"
            placeholder="请输入新密码（8-20位）"
            size="large"
          />
        </a-form-item>
        <a-form-item label="确认密码">
          <a-input-password
            v-model:value="passwordForm.confirmPassword"
            placeholder="请再次输入新密码"
            size="large"
          />
        </a-form-item>
      </a-form>
    </a-modal>

    <!-- 修改手机号弹窗 -->
    <a-modal
      v-model:open="showPhoneModal"
      title="修改手机号"
      centered
      :width="400"
      @ok="handleUpdatePhone"
    >
      <a-form :model="phoneForm" layout="vertical" class="mt-4">
        <a-form-item label="新手机号">
          <a-input
            v-model:value="phoneForm.phone"
            placeholder="请输入新手机号"
            size="large"
          />
        </a-form-item>
        <a-form-item label="验证码">
          <div class="flex gap-2">
            <a-input
              v-model:value="phoneForm.code"
              placeholder="请输入验证码"
              size="large"
              class="flex-1"
            />
            <a-button
              size="large"
              :disabled="phoneCountdown > 0"
              @click="sendPhoneCode"
            >
              {{ phoneCountdown > 0 ? `${phoneCountdown}s` : '发送验证码' }}
            </a-button>
          </div>
        </a-form-item>
      </a-form>
    </a-modal>

    <!-- 修改邮箱弹窗 -->
    <a-modal
      v-model:open="showEmailModal"
      title="修改邮箱"
      centered
      :width="400"
      @ok="handleUpdateEmail"
    >
      <a-form :model="emailForm" layout="vertical" class="mt-4">
        <a-form-item label="新邮箱">
          <a-input
            v-model:value="emailForm.email"
            placeholder="请输入新邮箱"
            size="large"
          />
        </a-form-item>
        <a-form-item label="验证码">
          <div class="flex gap-2">
            <a-input
              v-model:value="emailForm.code"
              placeholder="请输入验证码"
              size="large"
              class="flex-1"
            />
            <a-button
              size="large"
              :disabled="emailCountdown > 0"
              @click="sendEmailCode"
            >
              {{ emailCountdown > 0 ? `${emailCountdown}s` : '发送验证码' }}
            </a-button>
          </div>
        </a-form-item>
      </a-form>
    </a-modal>

    <!-- 注销账号确认弹窗 -->
    <a-modal
      v-model:open="showDeleteModal"
      title="注销账号"
      centered
      :width="400"
      ok-text="确认注销"
      ok-type="danger"
      @ok="handleDeleteAccount"
    >
      <div class="py-4">
        <a-alert
          message="警告"
          description="注销账号后，您的所有数据将被永久删除且无法恢复。请谨慎操作！"
          type="error"
          show-icon
          class="mb-4"
        />
        <a-form :model="deleteForm" layout="vertical">
          <a-form-item label="请输入您的密码以确认注销">
            <a-input-password
              v-model:value="deleteForm.password"
              placeholder="请输入密码"
              size="large"
            />
          </a-form-item>
        </a-form>
      </div>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onUnmounted } from 'vue'
import { message, Modal } from 'ant-design-vue'
import {
  UserOutlined,
  CameraOutlined,
  EditOutlined,
  LockOutlined,
  PhoneOutlined,
  MailOutlined,
  LogoutOutlined,
  DeleteOutlined,
  RightOutlined,
  HomeOutlined,
  UploadOutlined,
  WechatOutlined,
  QqOutlined,
  GithubOutlined,
} from '@ant-design/icons-vue'

// 设置页面元数据
definePageMeta({
  middleware: 'auth', // 使用认证中间件保护此页面
})

// 使用用户状态管理
const { currentUser, logout, updateUser } = useUser()

// 用户等级（管理员为99，普通用户根据实际情况）
const userLevel = computed(() => {
  if (currentUser.value?.userRole === 'admin') {
    return 99
  }
  // 可以根据后端返回的等级字段或其他逻辑计算
  return currentUser.value?.userLevel || 1
})

// 默认头像
const defaultAvatar = 'https://api.dicebear.com/7.x/avataaars/svg?seed=default'

// 弹窗显示状态
const showAvatarModal = ref(false)
const showNicknameModal = ref(false)
const showPasswordModal = ref(false)
const showPhoneModal = ref(false)
const showEmailModal = ref(false)
const showDeleteModal = ref(false)

// 表单数据
const nicknameForm = reactive({
  nickname: '',
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: '',
})

const phoneForm = reactive({
  phone: '',
  code: '',
})

const emailForm = reactive({
  email: '',
  code: '',
})

const deleteForm = reactive({
  password: '',
})

// 验证码倒计时
const phoneCountdown = ref(0)
const emailCountdown = ref(0)
let phoneTimer: NodeJS.Timeout | null = null
let emailTimer: NodeJS.Timeout | null = null

// 脱敏手机号
const maskedPhone = computed(() => {
  // TODO: 从后端获取真实手机号
  const phone = '13800138000'
  return phone ? phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2') : ''
})

// 脱敏邮箱
const maskedEmail = computed(() => {
  // TODO: 从后端获取真实邮箱
  const email = 'user@example.com'
  if (!email) return ''
  const [name, domain] = email.split('@')
  const maskedName = name.length > 2 ? name.substring(0, 2) + '***' : name
  return `${maskedName}@${domain}`
})

// 授权登录状态
const wechatStatus = ref('未绑定')
const qqStatus = ref('未绑定')
const githubStatus = ref('未绑定')

// 处理头像上传
const handleAvatarUpload = (file: File) => {
  // 验证文件大小
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isLt2M) {
    message.error('图片大小不能超过 2MB!')
    return false
  }

  // TODO: 实现真实的上传逻辑
  message.loading('上传中...', 0)

  // 模拟上传
  setTimeout(() => {
    message.destroy()
    message.success('头像上传成功')
    showAvatarModal.value = false

    // 更新用户头像（这里使用本地预览）
    const reader = new FileReader()
    reader.onload = (e) => {
      if (currentUser.value && e.target?.result) {
        updateUser({
          ...currentUser.value,
          userAvatar: e.target.result as string,
        })
      }
    }
    reader.readAsDataURL(file)
  }, 1500)

  return false
}

// 修改昵称
const handleUpdateNickname = () => {
  if (!nicknameForm.nickname.trim()) {
    message.warning('请输入昵称')
    return
  }

  // TODO: 调用后端 API
  message.loading('更新中...', 0)
  setTimeout(() => {
    message.destroy()
    message.success('昵称修改成功')
    if (currentUser.value) {
      updateUser({
        ...currentUser.value,
        userName: nicknameForm.nickname,
      })
    }
    showNicknameModal.value = false
    nicknameForm.nickname = ''
  }, 1000)
}

// 修改密码
const handleUpdatePassword = () => {
  if (!passwordForm.oldPassword || !passwordForm.newPassword || !passwordForm.confirmPassword) {
    message.warning('请填写完整信息')
    return
  }

  if (passwordForm.newPassword.length < 8 || passwordForm.newPassword.length > 20) {
    message.warning('新密码长度应为 8-20 位')
    return
  }

  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    message.warning('两次输入的密码不一致')
    return
  }

  // TODO: 调用后端 API
  message.loading('更新中...', 0)
  setTimeout(() => {
    message.destroy()
    message.success('密码修改成功，请重新登录')
    showPasswordModal.value = false
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''

    // 退出登录
    setTimeout(() => {
      logout()
    }, 1500)
  }, 1000)
}

// 发送手机验证码
const sendPhoneCode = () => {
  if (!phoneForm.phone) {
    message.warning('请输入手机号')
    return
  }

  // TODO: 调用后端 API 发送验证码
  message.success('验证码已发送')

  // 开始倒计时
  phoneCountdown.value = 60
  phoneTimer = setInterval(() => {
    phoneCountdown.value--
    if (phoneCountdown.value <= 0 && phoneTimer) {
      clearInterval(phoneTimer)
    }
  }, 1000)
}

// 修改手机号
const handleUpdatePhone = () => {
  if (!phoneForm.phone || !phoneForm.code) {
    message.warning('请填写完整信息')
    return
  }

  // TODO: 调用后端 API
  message.loading('更新中...', 0)
  setTimeout(() => {
    message.destroy()
    message.success('手机号修改成功')
    showPhoneModal.value = false
    phoneForm.phone = ''
    phoneForm.code = ''
  }, 1000)
}

// 发送邮箱验证码
const sendEmailCode = () => {
  if (!emailForm.email) {
    message.warning('请输入邮箱')
    return
  }

  // TODO: 调用后端 API 发送验证码
  message.success('验证码已发送')

  // 开始倒计时
  emailCountdown.value = 60
  emailTimer = setInterval(() => {
    emailCountdown.value--
    if (emailCountdown.value <= 0 && emailTimer) {
      clearInterval(emailTimer)
    }
  }, 1000)
}

// 修改邮箱
const handleUpdateEmail = () => {
  if (!emailForm.email || !emailForm.code) {
    message.warning('请填写完整信息')
    return
  }

  // TODO: 调用后端 API
  message.loading('更新中...', 0)
  setTimeout(() => {
    message.destroy()
    message.success('邮箱修改成功')
    showEmailModal.value = false
    emailForm.email = ''
    emailForm.code = ''
  }, 1000)
}

// 退出登录
const handleLogout = () => {
  Modal.confirm({
    title: '确认退出',
    content: '确定要退出登录吗？',
    okText: '确认',
    cancelText: '取消',
    onOk: async () => {
      await logout()
      message.success('已退出登录')
    },
  })
}

// 注销账号
const handleDeleteAccount = () => {
  if (!deleteForm.password) {
    message.warning('请输入密码')
    return
  }

  Modal.confirm({
    title: '最后确认',
    content: '您确定要注销账号吗？此操作不可恢复！',
    okText: '确认注销',
    okType: 'danger',
    cancelText: '取消',
    onOk: () => {
      // TODO: 调用后端 API
      message.loading('注销中...', 0)
      setTimeout(() => {
        message.destroy()
        message.success('账号已注销')
        showDeleteModal.value = false
        deleteForm.password = ''

        // 退出登录
        setTimeout(() => {
          logout()
        }, 1500)
      }, 1000)
    },
  })
}

// 处理授权登录
const handleAuthLogin = (platform: string) => {
  // TODO: 调用后端 API 获取授权链接
  message.loading(`正在跳转到 ${platform} 授权...`, 0)

  setTimeout(() => {
    message.destroy()

    // 模拟授权成功
    if (platform === 'wechat') {
      wechatStatus.value = '已绑定'
      message.success('微信绑定成功')
    } else if (platform === 'qq') {
      qqStatus.value = '已绑定'
      message.success('QQ 绑定成功')
    } else if (platform === 'github') {
      githubStatus.value = '已绑定'
      message.success('GitHub 绑定成功')
    }
  }, 1500)
}

// 页面加载时初始化昵称
onMounted(() => {
  if (currentUser.value?.userName) {
    nicknameForm.nickname = currentUser.value.userName
  }
})

// 清理定时器
onUnmounted(() => {
  if (phoneTimer) clearInterval(phoneTimer)
  if (emailTimer) clearInterval(emailTimer)
})
</script>

<style scoped>
/* 设置区块 */
.setting-section {
  @apply mb-6;
}

.section-title {
  @apply text-sm font-semibold text-gray-500 dark:text-gray-400 uppercase tracking-wider mb-3 px-4;
}

/* 设置项 */
.setting-item {
  @apply flex items-center justify-between p-4 rounded-xl;
  @apply bg-gray-50 dark:bg-gray-700/50 hover:bg-gray-100 dark:hover:bg-gray-700;
  @apply cursor-pointer transition-all duration-200;
  @apply mb-2;
}

.setting-item:hover {
  @apply shadow-md transform scale-[1.02];
}

.setting-label {
  @apply text-base font-medium text-gray-900 dark:text-gray-400;
}

.setting-value {
  @apply text-sm text-gray-500 dark:text-gray-400 mt-1;
}

/* 返回按钮 */
.back-btn {
  @apply shadow-md hover:shadow-lg transition-all duration-200;
}

/* 全局图标居中 */
:deep(.anticon) {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  vertical-align: middle;
}

/* 弹窗样式优化 */
:deep(.ant-modal-header) {
  @apply border-b border-gray-200 dark:border-gray-700;
}

:deep(.ant-modal-content) {
  @apply dark:bg-gray-800;
}

:deep(.ant-modal-title) {
  @apply dark:text-gray-100;
}

:deep(.ant-modal-close) {
  @apply dark:text-gray-400 dark:hover:text-gray-200;
}

/* 表单样式 */
:deep(.ant-form-item-label > label) {
  @apply dark:text-gray-400;
}

:deep(.ant-input),
:deep(.ant-input-password) {
  @apply dark:bg-gray-700 dark:border-gray-600 dark:text-gray-100;
}

:deep(.ant-input:hover),
:deep(.ant-input-password:hover) {
  @apply dark:border-blue-500;
}

:deep(.ant-input:focus),
:deep(.ant-input-password:focus) {
  @apply dark:border-blue-500 dark:shadow-none;
}

/* Alert 样式 */
:deep(.ant-alert) {
  @apply dark:bg-red-900/20 dark:border-red-800;
}

:deep(.ant-alert-message) {
  @apply dark:text-red-400;
}

:deep(.ant-alert-description) {
  @apply dark:text-red-300;
}

/* 授权登录容器 */
.auth-container {
  @apply bg-gray-50 dark:bg-gray-700/50 rounded-xl p-6;
  @apply transition-colors duration-300;
}

/* 授权登录项 */
.auth-item {
  @apply flex flex-row items-center gap-3 cursor-pointer transition-all duration-200;
}

.auth-item:hover {
  @apply opacity-80;
}

.auth-icon-wrapper {
  @apply w-10 h-10 rounded-lg flex items-center justify-center flex-shrink-0;
}

.wechat-bg {
  @apply bg-green-600 dark:bg-green-500;
}

.qq-bg {
  @apply bg-blue-600 dark:bg-blue-500;
}

.github-bg {
  @apply bg-gray-900 dark:bg-gray-800;
}

.auth-icon-text {
  @apply text-xl flex-shrink-0;
}

.auth-content-inline {
  @apply text-left;
}

.auth-title-inline {
  @apply text-sm font-semibold text-gray-900 dark:text-gray-100;
}

.auth-status-inline {
  @apply text-xs text-gray-500 dark:text-gray-400 mt-0.5;
}

/* 用户等级标签 */
.user-level-tag {
  @apply px-3 py-1 rounded-full text-sm font-semibold;
  background: linear-gradient(135deg, #60a5fa 0%, #a78bfa 100%);
  color: white;
  box-shadow: 0 2px 8px rgba(139, 92, 246, 0.4);
}
</style>


