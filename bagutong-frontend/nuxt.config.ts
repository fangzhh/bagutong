// https://nuxt.com/docs/api/configuration/nuxt-config
export default defineNuxtConfig({
  compatibilityDate: '2025-07-15',
  devtools: { enabled: true },
  modules: [
    '@nuxt/eslint',
    '@ant-design-vue/nuxt',
    '@nuxtjs/tailwindcss',
    '@nuxtjs/color-mode',
    '@nuxt/icon',
    '@formkit/auto-animate/nuxt',
    '@nuxt/fonts'
  ],

  // 字体配置
  fonts: {
    families: [
      // 使用 Google Fonts 的 Inter 作为主字体（现代、清晰、适合中英文混排）
      { name: 'Inter', provider: 'google', weights: [400, 500, 600, 700] },
      // 使用 Google Fonts 的 Noto Sans SC 作为中文字体
      { name: 'Noto Sans SC', provider: 'google', weights: [400, 500, 600, 700] },
    ],
    defaults: {
      weights: [400, 500, 600, 700],
      styles: ['normal'],
      subsets: ['latin', 'latin-ext', 'chinese-simplified'],
    },
    // 字体显示策略
    experimental: {
      processCSSVariables: true
    }
  },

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