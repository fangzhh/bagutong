<template>
  <div class="flex items-center space-x-3 cursor-pointer" @click="navigateTo('/')">
    <div class="logo-container">
      <span class="logo-text">八</span>
    </div>
    <span class="site-name">
      八股通
    </span>
  </div>
</template>

<style scoped>
.logo-container {
  @apply w-10 h-10 rounded-xl flex items-center justify-center shadow-lg;
  @apply bg-gradient-to-br from-blue-500 to-purple-600;
  @apply transition-all duration-300;
}

.logo-container:hover {
  @apply shadow-xl scale-110;
}

.logo-text {
  @apply text-white font-bold text-xl;
}

.site-name {
  @apply text-2xl font-semibold;
  @apply bg-gradient-to-r from-blue-600 to-purple-600 bg-clip-text text-transparent;
}
</style>

