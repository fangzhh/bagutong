<template>
  <div class="qrcode-page min-h-screen flex items-center justify-center bg-white dark:bg-gray-900 transition-colors duration-300 relative py-8 px-4">
    <!-- 右上角返回按钮 -->
    <div class="return-icon-wrapper">
      <a-tooltip title="返回登录">
        <NuxtLink to="/login" class="return-link">
          <button
            class="return-icon-btn"
          >
            <DesktopOutlined class="text-2xl text-blue-500" />
          </button>
        </NuxtLink>
      </a-tooltip>
    </div>

    <!-- 主容器 -->
    <div class="qrcode-container bg-white dark:bg-gray-800 rounded-2xl shadow-xl p-8 w-full max-w-md transition-colors duration-300">
      <!-- 标题 -->
      <div class="text-center mb-8">
        <h2 class="text-2xl font-bold text-gray-900 dark:text-gray-100 mb-2">
          手机扫码，安全登录
        </h2>
        <p class="text-gray-600 dark:text-gray-400 text-sm">
          请打开"设置">"八股通账号"扫码登录
        </p>
      </div>

      <!-- 二维码 -->
      <div class="qrcode-wrapper mb-8">
        <div class="qrcode-placeholder">
          <div class="qrcode-grid">
            <!-- 二维码占位符 -->
            <div v-for="i in 100" :key="i" class="qrcode-cell" :style="{ backgroundColor: Math.random() > 0.5 ? '#000' : '#fff' }" />
          </div>
        </div>
      </div>

      <!-- 两周内自动登录 -->
      <div class="mb-6">
        <a-checkbox v-model:checked="rememberMe" class="dark:text-gray-300">
          两周内自动登录
        </a-checkbox>
      </div>

      <!-- 帮助链接 -->
      <div class="text-center">
        <a href="#" class="text-blue-600 dark:text-blue-400 hover:text-blue-700 dark:hover:text-blue-300 transition-colors text-sm flex items-center justify-center gap-1">
          <InfoCircleOutlined class="text-sm" />
          扫码登录遇到问题？
        </a>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import {
  DesktopOutlined,
  InfoCircleOutlined,
} from '@ant-design/icons-vue'

// 设置页面元数据
definePageMeta({
  layout: false,
})

const rememberMe = ref(false)
</script>

<style scoped>
/* 右上角返回按钮包装器 */
.return-icon-wrapper {
  position: absolute;
  top: 8px;
  right: 8px;
  z-index: 10;
}

/* 返回链接 */
.return-link {
  text-decoration: none;
  display: inline-block;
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
  background: rgba(59, 130, 246, 0.1);
  cursor: pointer;
  transition: all 0.3s ease;
}

.return-icon-btn:hover {
  background: rgba(59, 130, 246, 0.2);
  transform: scale(1.05);
}

/* 二维码容器 */
.qrcode-wrapper {
  display: flex;
  justify-content: center;
  align-items: center;
}

.qrcode-placeholder {
  width: 280px;
  height: 280px;
  border: 2px solid #999;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f9fafb;
}

.dark .qrcode-placeholder {
  background: rgb(31, 41, 55);
  border-color: #999;
}

/* 二维码网格 */
.qrcode-grid {
  display: grid;
  grid-template-columns: repeat(10, 1fr);
  gap: 0;
  width: 100%;
  height: 100%;
  padding: 8px;
}

.qrcode-cell {
  width: 100%;
  height: 100%;
  border-radius: 2px;
}
</style>

