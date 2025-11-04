/**
 * 用户状态管理
 */

import type { UserVO } from '~/api/user'
import { getCurrentUser, userLogin, userLogout } from '~/api/user'
import type { UserLoginRequest } from '~/api/user'

// 是否启用模拟模式（不需要后端）
const MOCK_MODE = true

// 模拟用户数据
const MOCK_USERS = [
  {
    id: 1,
    userName: 'test',
    userPassword: '12345678',
    userAvatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=test',
    userProfile: '这是一个测试用户',
    userRole: 'user',
    createTime: '2024-01-01',
  },
  {
    id: 2,
    userName: 'admin',
    userPassword: '12345678',
    userAvatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=admin',
    userProfile: '管理员账号',
    userRole: 'admin',
    createTime: '2024-01-01',
  },
]

/**
 * 用户状态
 */
export const useUser = () => {
  // 当前登录用户
  const currentUser = useState<UserVO | null>('currentUser', () => {
    // 从 localStorage 恢复登录状态
    if (import.meta.client && MOCK_MODE) {
      const savedUser = localStorage.getItem('mockUser')
      if (savedUser) {
        try {
          return JSON.parse(savedUser)
        } catch (e) {
          return null
        }
      }
    }
    return null
  })

  // 是否已登录
  const isLogin = computed(() => !!currentUser.value)

  // 是否是管理员
  const isAdmin = computed(() => currentUser.value?.userRole === 'admin')

  /**
   * 获取当前登录用户信息
   */
  const fetchCurrentUser = async () => {
    if (MOCK_MODE) {
      // 模拟模式：从 localStorage 读取
      if (import.meta.client) {
        const savedUser = localStorage.getItem('mockUser')
        if (savedUser) {
          try {
            currentUser.value = JSON.parse(savedUser)
            return currentUser.value
          } catch (e) {
            console.error('解析用户信息失败:', e)
          }
        }
      }
      return null
    }

    // 真实模式：调用后端 API
    try {
      const res = await getCurrentUser()
      if (res.code === 0 && res.data) {
        currentUser.value = res.data
        return res.data
      }
    } catch (error) {
      console.error('获取用户信息失败:', error)
      currentUser.value = null
    }
    return null
  }

  /**
   * 登录
   */
  const login = async (loginForm: UserLoginRequest) => {
    if (MOCK_MODE) {
      // 模拟模式：验证账号密码
      console.log('🔧 模拟登录模式')
      console.log('账号:', loginForm.userAccount)

      const user = MOCK_USERS.find(
        u => u.userName === loginForm.userAccount && u.userPassword === loginForm.userPassword
      )

      if (user) {
        // 登录成功
        const { userPassword, ...userInfo } = user
        currentUser.value = userInfo as UserVO

        // 保存到 localStorage
        if (import.meta.client) {
          localStorage.setItem('mockUser', JSON.stringify(userInfo))
          localStorage.setItem('mockToken', 'mock-token-' + Date.now())
        }

        console.log('✅ 登录成功:', userInfo)

        // 显示成功消息
        if (import.meta.client) {
          const { message } = await import('ant-design-vue')
          message.success('登录成功')
        }

        return true
      } else {
        // 登录失败
        console.log('❌ 登录失败：账号或密码错误')

        // 显示错误消息
        if (import.meta.client) {
          const { message } = await import('ant-design-vue')
          message.error('账号或密码错误')
        }

        return false
      }
    }

    // 真实模式：调用后端 API
    try {
      const res = await userLogin(loginForm)
      if (res.code === 0 && res.data) {
        currentUser.value = res.data
        return true
      }
    } catch (error) {
      console.error('登录失败:', error)
    }
    return false
  }

  /**
   * 退出登录
   */
  const logout = async () => {
    if (MOCK_MODE) {
      // 模拟模式：清除本地数据
      console.log('🔧 模拟退出登录')
      currentUser.value = null

      if (import.meta.client) {
        localStorage.removeItem('mockUser')
        localStorage.removeItem('mockToken')

        const { message } = await import('ant-design-vue')
        message.success('已退出登录')
      }

      // 跳转到首页
      navigateTo('/')
      return true
    }

    // 真实模式：调用后端 API
    try {
      await userLogout()
      currentUser.value = null
      // 清除 token
      useCookie('token').value = null
      // 跳转到首页
      navigateTo('/')
      return true
    } catch (error) {
      console.error('退出登录失败:', error)
    }
    return false
  }

  /**
   * 更新用户信息
   */
  const updateUser = (user: UserVO) => {
    currentUser.value = user

    // 模拟模式：同步到 localStorage
    if (MOCK_MODE && import.meta.client) {
      localStorage.setItem('mockUser', JSON.stringify(user))
    }
  }

  return {
    currentUser,
    isLogin,
    isAdmin,
    fetchCurrentUser,
    login,
    logout,
    updateUser,
  }
}

