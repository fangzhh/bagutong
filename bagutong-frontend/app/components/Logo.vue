<template>
  <div class="flex items-center space-x-3 cursor-pointer" @click="navigateTo('/')">
    <div class="logo-container">
      <img src="/logo1.png" alt="八股通 Logo" class="logo-image" >
    </div>
    <span class="site-name">
      八股通
    </span>
  </div>
</template>

<style scoped>
.logo-container {
  @apply w-12 h-12 rounded-xl flex items-center justify-center shadow-lg;
  @apply bg-white dark:bg-gray-800;
  @apply transition-all duration-300;
}

.logo-container:hover {
  @apply shadow-xl scale-110;
}

.logo-image {
  @apply w-10 h-10 object-contain;
}

.site-name {
  @apply text-2xl font-semibold;
  @apply bg-gradient-to-r from-blue-600 to-purple-600 bg-clip-text text-transparent;
}
</style>

