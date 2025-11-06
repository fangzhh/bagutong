/**
 * 用户状态管理
 */

import type { UserVO } from '~/api/user'
import { getCurrentUser, userLogin, userLogout } from '~/api/user'
import type { UserLoginRequest } from '~/api/user'

/**
 * 用户状态
 */
export const useUser = () => {
  // 当前登录用户 - 初始化时从本地存储读取
  const currentUser = useState<UserVO | null>('currentUser', () => {
    // 只在客户端尝试从本地存储读取
    if (import.meta.client) {
      try {
        const userStr = localStorage.getItem('currentUser')
        if (userStr) {
          const user = JSON.parse(userStr) as UserVO
          console.log('✅ 从本地加载用户数据:', user)
          return user
        }
      } catch (error) {
        console.error('从本地加载用户数据失败:', error)
        localStorage.removeItem('currentUser')
      }
    }
    return null
  })

  // 是否已登录
  const isLogin = computed(() => !!currentUser.value)

  // 是否是管理员
  const isAdmin = computed(() => currentUser.value?.userRole === 'admin')

  /**
   * 从本地存储加载用户信息（手动刷新用）
   */
  const loadUserFromLocal = () => {
    if (import.meta.client) {
      try {
        const userStr = localStorage.getItem('currentUser')
        if (userStr) {
          currentUser.value = JSON.parse(userStr) as UserVO
          console.log('✅ 从本地加载用户数据:', currentUser.value)
        }
      } catch (error) {
        console.error('从本地加载用户数据失败:', error)
        localStorage.removeItem('currentUser')
      }
    }
  }

  /**
   * 获取当前登录用户信息
   */
  const fetchCurrentUser = async () => {
    try {
      const res = await getCurrentUser()
      if (res.code === 0 && res.data) {
        currentUser.value = res.data
        
        // 保存到本地存储
        if (import.meta.client) {
          localStorage.setItem('currentUser', JSON.stringify(res.data))
        }
        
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
    try {
      const res = await userLogin(loginForm)
      
      if (res.code === 0 && res.data) {
        currentUser.value = res.data
        
        if (import.meta.client) {
          console.log('✅ 登录成功:', res.data)
          
          // 将用户数据保存到本地存储
          localStorage.setItem('currentUser', JSON.stringify(res.data))
          console.log('✅ 用户数据已保存到本地')
        }
        
        return true
      }
      
      return false
    } catch (error) {
      console.error('登录失败:', error)
      
      // API 调用已经在 request.ts 中显示了错误消息
      // 这里只是额外的错误处理
      if (import.meta.client && !(error instanceof Error)) {
        const { message } = await import('ant-design-vue')
        message.error('登录失败，请稍后重试')
      }
      
      return false
    }
  }

  /**
   * 退出登录
   */
  const logout = async () => {
    try {
      await userLogout()
      currentUser.value = null
      
      // 清除本地存储的用户数据
      if (import.meta.client) {
        localStorage.removeItem('currentUser')
        console.log('✅ 已清除本地用户数据')
      }
      
      // 跳转到首页
      navigateTo('/')
      return true
    } catch (error) {
      console.error('退出登录失败:', error)
      return false
    }
  }

  /**
   * 更新用户信息
   */
  const updateUser = (user: UserVO) => {
    currentUser.value = user
    
    // 同步更新本地存储
    if (import.meta.client) {
      localStorage.setItem('currentUser', JSON.stringify(user))
    }
  }

  return {
    currentUser,
    isLogin,
    isAdmin,
    loadUserFromLocal,
    fetchCurrentUser,
    login,
    logout,
    updateUser,
  }
}
