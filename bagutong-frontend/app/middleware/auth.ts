/**
 * 认证中间件
 * 用于保护需要登录才能访问的页面
 */
export default defineNuxtRouteMiddleware((to, from) => {
  const { isLogin } = useUser()

  // 如果未登录，重定向到登录页
  if (!isLogin.value) {
    return navigateTo({
      path: '/login',
      query: {
        redirect: to.fullPath, // 保存原始路径，登录后可以跳转回来
      },
    })
  }
})

