/**
 * 全局错误处理插件
 */

import { message } from 'ant-design-vue'

export default defineNuxtPlugin((nuxtApp) => {
  // Vue 错误处理
  nuxtApp.vueApp.config.errorHandler = (error, instance, info) => {
    console.error('[Vue Error]', error, info)
    
    // 开发环境显示详细错误
    if (process.env.NODE_ENV === 'development') {
      message.error(`Vue Error: ${error}`)
    } else {
      message.error('页面出现错误，请刷新重试')
    }
  }

  // 全局未捕获的 Promise 错误
  if (process.client) {
    window.addEventListener('unhandledrejection', (event) => {
      console.error('[Unhandled Promise Rejection]', event.reason)
      
      // 阻止默认的错误提示
      event.preventDefault()
      
      // 显示友好的错误提示
      if (process.env.NODE_ENV === 'development') {
        message.error(`Promise Error: ${event.reason}`)
      } else {
        message.error('操作失败，请重试')
      }
    })

    // 全局 JavaScript 错误
    window.addEventListener('error', (event) => {
      console.error('[Global Error]', event.error)
      
      // 阻止默认的错误提示
      event.preventDefault()
      
      // 显示友好的错误提示
      if (process.env.NODE_ENV === 'development') {
        message.error(`Error: ${event.error?.message || event.message}`)
      } else {
        message.error('页面出现错误，请刷新重试')
      }
    })
  }

  // Nuxt 错误处理
  nuxtApp.hook('vue:error', (error, instance, info) => {
    console.error('[Nuxt Error]', error, info)
  })
})

