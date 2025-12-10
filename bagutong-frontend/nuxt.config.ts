// https://nuxt.com/docs/api/configuration/nuxt-config
export default defineNuxtConfig({
  compatibilityDate: '2025-07-15',
  // 关闭 DevTools，避免默认 Nuxt 欢迎页覆盖自定义启动页
  devtools: { enabled: false },
  modules: [
    '@nuxt/eslint',
    '@ant-design-vue/nuxt',
    '@nuxtjs/tailwindcss',
    '@nuxtjs/color-mode',
    '@nuxt/icon',
    '@formkit/auto-animate/nuxt',
  ],

  colorMode: {
    classSuffix: '',
    preference: 'light',
    fallback: 'light'
  },
  css: [
    '~/assets/css/main.css'
  ],
  app: {
    head: {
      title: '八股通 - 面试题库与背题平台',
      meta: [
        { charset: 'utf-8' },
        { name: 'viewport', content: 'width=device-width, initial-scale=1' },
        { name: 'description', content: '八股通是一个专业的面试题库与背题平台，帮助你高效备考技术面试' }
      ],
      link: [
        { rel: 'icon', type: 'image/x-icon', href: '/favicon.ico' }
      ]
    }
  },
  runtimeConfig: {
    public: {
      apiBaseUrl: process.env.NUXT_PUBLIC_API_BASE_URL || 'http://localhost:8101/api',
      appTitle: process.env.NUXT_PUBLIC_APP_TITLE || '八股通',
      enableMock: process.env.NUXT_PUBLIC_ENABLE_MOCK === 'true',
    }
  },

  // 开发环境代理配置，解决跨域 Cookie 问题
  nitro: {
    devProxy: {
      '/api': {
        target: 'http://159.75.180.231:8101/api',
        changeOrigin: true,
        prependPath: true,
        // 转发 Cookie（重要：保持会话状态）
        cookieDomainRewrite: '',
        // 转发所有请求头
        headers: {
          'Connection': 'keep-alive'
        }
      }
    }
  }
})