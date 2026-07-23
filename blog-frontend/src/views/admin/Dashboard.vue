<template>
  <div>
    <!-- 页面标题 -->
    <div class="mb-6">
      <h1 class="text-2xl font-bold text-gray-800 dark:text-gray-100">仪表盘</h1>
      <p class="text-sm text-gray-400 mt-1">欢迎回来！以下是博客的概览数据。</p>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="grid grid-cols-1 md:grid-cols-3 gap-5">
      <div v-for="i in 3" :key="i" class="card-anime p-6 animate-pulse">
        <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded w-1/3 mb-3"></div>
        <div class="h-8 bg-gray-200 dark:bg-gray-700 rounded w-1/2 mb-2"></div>
        <div class="h-3 bg-gray-200 dark:bg-gray-700 rounded w-2/3"></div>
      </div>
    </div>

    <!-- 错误状态 -->
    <div v-else-if="error" class="card-anime p-6 text-center">
      <p class="text-red-500 mb-3">{{ error }}</p>
      <button @click="fetchStats" class="px-4 py-2 rounded-pill bg-primary text-white text-sm hover:bg-primary-light transition-colors">
        重新加载
      </button>
    </div>

    <!-- 数据统计 -->
    <div v-else class="grid grid-cols-1 md:grid-cols-3 gap-5">
        <!-- 文章数量 -->
      <div class="card-anime p-6">
        <div class="flex items-center justify-between mb-3">
          <span class="text-3xl">📝</span>
          <span class="text-xs px-2 py-1 rounded-pill bg-pink-50 dark:bg-pink-900/20 text-primary">总计</span>
        </div>
        <p class="text-3xl font-bold text-gray-800 dark:text-gray-100">{{ stats.articles }}</p>
        <p class="text-sm text-gray-400 mt-1">文章数量</p>
      </div>

        <!-- 图库数量 -->
      <div class="card-anime p-6">
        <div class="flex items-center justify-between mb-3">
          <span class="text-3xl">🖼️</span>
          <span class="text-xs px-2 py-1 rounded-pill bg-pink-50 dark:bg-pink-900/20 text-primary">总计</span>
        </div>
        <p class="text-3xl font-bold text-gray-800 dark:text-gray-100">{{ stats.gallery }}</p>
        <p class="text-sm text-gray-400 mt-1">图库图片</p>
      </div>
    </div>

      <!-- 快捷操作 -->
    <div class="mt-8">
      <h2 class="text-lg font-bold text-gray-800 dark:text-gray-100 mb-4">快捷操作</h2>
      <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <router-link to="/admin/articles/new"
          class="card-anime p-4 flex items-center gap-4 hover:translate-y-0 transition-colors">
          <span class="text-2xl">✍️</span>
          <div>
            <p class="font-medium text-gray-800 dark:text-gray-100 text-sm">写新文章</p>
            <p class="text-xs text-gray-400">创建一篇新博客</p>
          </div>
        </router-link>

        <router-link to="/admin/gallery"
          class="card-anime p-4 flex items-center gap-4 hover:translate-y-0 transition-colors">
          <span class="text-2xl">🖼️</span>
          <div>
            <p class="font-medium text-gray-800 dark:text-gray-100 text-sm">管理图库</p>
            <p class="text-xs text-gray-400">上传博客图片</p>
          </div>
        </router-link>

        <router-link to="/admin/settings"
          class="card-anime p-4 flex items-center gap-4 hover:translate-y-0 transition-colors">
          <span class="text-2xl">⚙️</span>
          <div>
            <p class="font-medium text-gray-800 dark:text-gray-100 text-sm">站点设置</p>
            <p class="text-xs text-gray-400">配置博客信息</p>
          </div>
        </router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getArticles } from '../../api/article'
import { getGallery } from '../../api/gallery'

const loading = ref(true)
const error = ref('')
const stats = ref({
  articles: 0,
  gallery: 0
})

async function fetchStats() {
  loading.value = true
  error.value = ''

  try {
    const [articlesRes, galleryRes] = await Promise.allSettled([
      getArticles({ page: 1, pageSize: 1 }),
      getGallery({ page: 1, pageSize: 1 })
    ])

    if (articlesRes.status === 'fulfilled') {
      stats.value.articles = articlesRes.value.data.data?.total || articlesRes.value.data?.total || 0
    }
    if (galleryRes.status === 'fulfilled') {
      stats.value.gallery = galleryRes.value.data.data?.total || galleryRes.value.data?.total || 0
    }
  } catch (err) {
    error.value = '加载统计数据失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

onMounted(fetchStats)
</script>
