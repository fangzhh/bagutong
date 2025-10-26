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
  // 当前登录用户
  const currentUser = useState<UserVO | null>('currentUser', () => null)
  
  // 是否已登录
  const isLogin = computed(() => !!currentUser.value)
  
  // 是否是管理员
  const isAdmin = computed(() => currentUser.value?.userRole === 'admin')

  /**
   * 获取当前登录用户信息
   */
  const fetchCurrentUser = async () => {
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

