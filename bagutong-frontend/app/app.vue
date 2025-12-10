<template>
  <div class="app-root">
    <!-- 首屏加载遮罩（独占全屏，不显示导航等内容） -->
    <Transition name="bg-fade">
      <div
        v-if="showSplash"
        class="bg-splash fixed inset-0 flex items-center justify-center z-50"
      >
        <div class="bg-splash-inner">
          <div class="bg-splash-glow" />
          <div class="bg-splash-card">
            <!-- 顶部 Logo 区域 -->
            <div class="bg-splash-logo-wrap">
              <img src="/favicon.ico" alt="八股通" class="bg-splash-logo-component" />
              <div class="bg-splash-logo-text">
                <span class="logo-title">八股通</span>
                <span class="logo-sub">面试题库 · 刷题平台</span>
              </div>
            </div>

            <!-- 文案与进度条 -->
            <div class="bg-splash-copy">正在为你准备学习空间…</div>
            <div class="bg-splash-bar">
              <div class="bg-splash-bar-inner" />
            </div>
          </div>
        </div>
      </div>
    </Transition>

    <!-- 正常应用内容：仅在加载结束后渲染，避免同时看到导航栏 -->
    <NuxtLayout v-if="!showSplash">
      <NuxtPage />
    </NuxtLayout>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'

const showSplash = ref(true)

onMounted(() => {
  // 给浏览器一点时间渲染首屏，再淡出
  requestAnimationFrame(() => {
    setTimeout(() => {
      showSplash.value = false
    }, 300)
  })
})
</script>

<style scoped>
.bg-splash {
  background: linear-gradient(135deg, #4f8ef7 0%, #8b5cf6 50%, #a855f7 100%);
  color: #fff;
}

.bg-splash-inner {
  position: relative;
  width: 100%;
  max-width: 520px;
  padding: 0 24px;
}

.bg-splash-glow {
  position: absolute;
  inset: 0;
  border-radius: 999px;
  background: radial-gradient(circle at 50% 0%, rgba(255, 255, 255, 0.55), transparent 60%);
  opacity: 0.8;
  filter: blur(26px);
}

.bg-splash-card {
  position: relative;
  background: rgba(255, 255, 255, 0.12);
  border-radius: 24px;
  padding: 22px 28px 26px;
  box-shadow: 0 18px 45px rgba(15, 23, 42, 0.35);
  backdrop-filter: blur(18px);
  text-align: center;
  min-width: 260px;
}

.bg-splash-logo-wrap {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  margin-bottom: 16px;
}

.bg-splash-logo-component {
  width: 56px;
  height: 56px;
  flex-shrink: 0;
}

.bg-splash-logo-mark {
  font-weight: 800;
  font-size: 20px;
  color: #1d4ed8;
}

.bg-splash-logo-text {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.bg-splash-logo-text .logo-title {
  font-size: 16px;
}

.bg-splash-logo-text .logo-sub {
  margin-top: 2px;
  font-size: 12px;
  opacity: 0.85;
}

.bg-splash-copy {
  font-size: 13px;
  opacity: 0.9;
  margin-bottom: 18px;
}

.bg-splash-bar {
  width: 220px;
  height: 4px;
  border-radius: 999px;
  background: rgba(15, 23, 42, 0.25);
  overflow: hidden;
  margin: 0 auto;
  position: relative;
}

.bg-splash-bar-inner {
  position: absolute;
  inset: 0;
  width: 40%;
  background: linear-gradient(90deg, #ffffff, #e0e7ff);
  border-radius: inherit;
  animation: bg-splash-slide 1.2s infinite ease-in-out;
}

@keyframes bg-splash-slide {
  0% { transform: translateX(-100%); }
  50% { transform: translateX(40%); }
  100% { transform: translateX(120%); }
}

.bg-fade-enter-active,
.bg-fade-leave-active {
  transition: opacity 0.35s ease;
}

.bg-fade-enter-from,
.bg-fade-leave-to {
  opacity: 0;
}
</style>
