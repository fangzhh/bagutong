<template>
  <div class="empty-state">
    <div class="empty-icon">
      <InboxOutlined />
    </div>
    <h3 class="empty-title">{{ title }}</h3>
    <p v-if="description" class="empty-description">{{ description }}</p>
    <slot name="action"></slot>
  </div>
</template>

<script setup lang="ts">
import { InboxOutlined } from '@ant-design/icons-vue'

defineProps<{
  title: string
  description?: string
}>()
</script>

<style scoped>
.empty-state {
  @apply flex flex-col items-center justify-center py-20;
}

.empty-icon {
  @apply text-6xl text-gray-300 mb-4;
}

.empty-title {
  @apply text-xl font-semibold text-gray-900 mb-2;
}

.empty-description {
  @apply text-gray-500 text-center max-w-md;
}
</style>

