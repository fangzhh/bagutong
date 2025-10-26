<template>
  <div class="loading-spinner">
    <div class="spinner"></div>
    <p v-if="text" class="loading-text">{{ text }}</p>
  </div>
</template>

<script setup lang="ts">
defineProps<{
  text?: string
}>()
</script>

<style scoped>
.loading-spinner {
  @apply flex flex-col items-center justify-center py-12;
}

.spinner {
  @apply w-12 h-12 rounded-full;
  @apply border-4 border-gray-200 border-t-blue-600;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.loading-text {
  @apply mt-4 text-gray-600 text-sm;
}
</style>

