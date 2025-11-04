<template>
  <div class="min-h-screen bg-gray-50 dark:bg-gray-900 p-8">
    <div class="max-w-4xl mx-auto">
      <h1 class="text-3xl font-bold mb-8">登录状态测试页面</h1>

      <!-- 当前登录状态 -->
      <a-card title="当前登录状态" class="mb-6">
        <div class="space-y-4">
          <div>
            <strong>是否登录：</strong>
            <a-tag :color="isLogin ? 'success' : 'error'">
              {{ isLogin ? '已登录' : '未登录' }}
            </a-tag>
          </div>
          
          <div v-if="currentUser">
            <strong>用户信息：</strong>
            <pre class="bg-gray-100 dark:bg-gray-800 p-4 rounded mt-2">{{ JSON.stringify(currentUser, null, 2) }}</pre>
          </div>
          
          <div v-else>
            <strong>用户信息：</strong>
            <span class="text-gray-500">无</span>
          </div>
        </div>
      </a-card>

      <!-- 快速登录 -->
      <a-card title="快速登录测试" class="mb-6">
        <a-form layout="vertical">
          <a-form-item label="账号">
            <a-input v-model:value="loginForm.userAccount" placeholder="请输入账号" />
          </a-form-item>
          
          <a-form-item label="密码">
            <a-input-password v-model:value="loginForm.userPassword" placeholder="请输入密码" />
          </a-form-item>
          
          <a-form-item>
            <a-space>
              <a-button type="primary" :loading="loading" @click="handleLogin">
                登录
              </a-button>
              <a-button @click="handleLogout">
                退出登录
              </a-button>
              <a-button @click="handleFetchUser">
                获取用户信息
              </a-button>
            </a-space>
          </a-form-item>
        </a-form>
      </a-card>

      <!-- API 测试 -->
      <a-card title="API 测试结果" class="mb-6">
        <div v-if="apiResponse">
          <strong>最后一次 API 响应：</strong>
          <pre class="bg-gray-100 dark:bg-gray-800 p-4 rounded mt-2">{{ JSON.stringify(apiResponse, null, 2) }}</pre>
        </div>
        <div v-else class="text-gray-500">
          暂无 API 响应
        </div>
      </a-card>

      <!-- Cookie 信息 -->
      <a-card title="Cookie 信息">
        <div>
          <strong>Token：</strong>
          <code class="bg-gray-100 dark:bg-gray-800 px-2 py-1 rounded">
            {{ token || '无' }}
          </code>
        </div>
      </a-card>

      <!-- 操作日志 -->
      <a-card title="操作日志" class="mt-6">
        <div class="space-y-2 max-h-96 overflow-y-auto">
          <div
            v-for="(log, index) in logs"
            :key="index"
            class="text-sm font-mono bg-gray-100 dark:bg-gray-800 p-2 rounded"
          >
            <span class="text-gray-500">{{ log.time }}</span>
            <span class="ml-2" :class="log.type === 'error' ? 'text-red-500' : 'text-blue-500'">
              {{ log.message }}
            </span>
          </div>
        </div>
      </a-card>
    </div>
  </div>
</template>

<script setup lang="ts">
const { currentUser, isLogin, login, logout, fetchCurrentUser } = useUser()
const token = useCookie('token')

const loginForm = ref({
  userAccount: 'test',
  userPassword: '12345678',
})

const loading = ref(false)
const apiResponse = ref<any>(null)
const logs = ref<Array<{ time: string; message: string; type: string }>>([])

// 添加日志
const addLog = (message: string, type: 'info' | 'error' = 'info') => {
  const time = new Date().toLocaleTimeString()
  logs.value.unshift({ time, message, type })
  console.log(`[${time}] ${message}`)
}

// 登录
const handleLogin = async () => {
  loading.value = true
  addLog('开始登录...')
  
  try {
    addLog(`账号: ${loginForm.value.userAccount}`)
    const success = await login(loginForm.value)
    
    addLog(`登录结果: ${success}`)
    addLog(`当前用户: ${JSON.stringify(currentUser.value)}`)
    addLog(`是否登录: ${isLogin.value}`)
    
    if (success) {
      addLog('登录成功！')
      apiResponse.value = {
        success: true,
        user: currentUser.value,
      }
    } else {
      addLog('登录失败！', 'error')
      apiResponse.value = {
        success: false,
        error: '登录失败',
      }
    }
  } catch (error: any) {
    addLog(`登录异常: ${error.message}`, 'error')
    apiResponse.value = {
      success: false,
      error: error.message,
    }
  } finally {
    loading.value = false
  }
}

// 退出登录
const handleLogout = async () => {
  addLog('开始退出登录...')
  
  try {
    await logout()
    addLog('退出登录成功！')
    apiResponse.value = null
  } catch (error: any) {
    addLog(`退出登录失败: ${error.message}`, 'error')
  }
}

// 获取用户信息
const handleFetchUser = async () => {
  addLog('开始获取用户信息...')
  
  try {
    const user = await fetchCurrentUser()
    addLog(`获取用户信息成功: ${JSON.stringify(user)}`)
    apiResponse.value = {
      success: true,
      user,
    }
  } catch (error: any) {
    addLog(`获取用户信息失败: ${error.message}`, 'error')
    apiResponse.value = {
      success: false,
      error: error.message,
    }
  }
}

// 监听登录状态变化
watch(isLogin, (newValue, oldValue) => {
  addLog(`登录状态变化: ${oldValue} -> ${newValue}`)
})

watch(currentUser, (newValue) => {
  addLog(`用户信息变化: ${JSON.stringify(newValue)}`)
})

// 页面加载时的日志
onMounted(() => {
  addLog('页面加载完成')
  addLog(`初始登录状态: ${isLogin.value}`)
  addLog(`初始用户信息: ${JSON.stringify(currentUser.value)}`)
  addLog(`Token: ${token.value || '无'}`)
})
</script>

