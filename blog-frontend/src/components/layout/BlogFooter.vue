<template>
  <footer class="bg-white dark:bg-card-dark border-t dark:border-gray-700 mt-12">
    <div class="max-w-6xl mx-auto px-4 py-8 text-center text-sm text-gray-500 dark:text-gray-400">
      <p class="jp-deco text-lg mb-2">つ ぶ や き</p>
      <p>&copy; {{ year }} {{ appStore.siteConfig.blogTitle || '动漫博客' }}. 由 Vue + Spring Boot 构建。</p>
    </div>
  </footer>
</template>

<script setup>
import { useAppStore } from '../../stores/app'
const appStore = useAppStore()
const year = new Date().getFullYear()
</script>
