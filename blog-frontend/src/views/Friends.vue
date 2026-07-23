<script setup>
import { ref, onMounted } from 'vue'
import { useAppStore } from '../stores/app'
import BlogHeader from '../components/layout/BlogHeader.vue'
import BlogFooter from '../components/layout/BlogFooter.vue'
import BlogSidebar from '../components/layout/BlogSidebar.vue'
import { getFriends } from '../api/friend'

const appStore = useAppStore()

const friendLinks = ref([])
const loading = ref(true)
const error = ref(null)

const defaultAvatars = [
  'https://api.dicebear.com/7.x/bottts/svg?seed=friend1&backgroundColor=b6e3f4',
  'https://api.dicebear.com/7.x/bottts/svg?seed=friend2&backgroundColor=c0aede',
  'https://api.dicebear.com/7.x/bottts/svg?seed=friend3&backgroundColor=ffd5dc',
  'https://api.dicebear.com/7.x/bottts/svg?seed=friend4&backgroundColor=ffdfbf',
  'https://api.dicebear.com/7.x/bottts/svg?seed=friend5&backgroundColor=baffc9',
  'https://api.dicebear.com/7.x/bottts/svg?seed=friend6&backgroundColor=ffd5dc',
]

async function fetchFriends() {
  loading.value = true
  error.value = null
  try {
    const res = await getFriends()
    // 后端返回 Result<List>: { data: { code:200, msg:"ok", data: [...] } }
    const body = res.data || res
    const raw = body.data || body
    friendLinks.value = Array.isArray(raw) ? raw : []
  } catch (err) {
    error.value = err.response?.data?.message || err.message || '加载友链失败'
    friendLinks.value = []
  } finally {
    loading.value = false
  }
}

function getAvatar(link, index) {
  return link.avatar || defaultAvatars[index % defaultAvatars.length]
}

function handleExternalLink(url) {
  if (!url) return
  if (!url.startsWith('http://') && !url.startsWith('https://')) {
    url = 'https://' + url
  }
  window.open(url, '_blank', 'noopener,noreferrer')
}

onMounted(fetchFriends)
</script>

<template>
  <BlogHeader />

  <div class="max-w-6xl mx-auto px-4 py-8">
    <div class="flex flex-col lg:flex-row gap-8">

      <!-- 主内容 -->
      <main class="flex-1 min-w-0">
        <div class="mb-8">
          <h1 class="text-3xl font-bold text-gray-900 dark:text-white mb-2">友链</h1>
          <p class="text-gray-500 dark:text-gray-400">我推荐的博客和站点</p>
        </div>

        <!-- 加载中 -->
        <div v-if="loading" class="grid grid-cols-1 sm:grid-cols-2 gap-6">
          <div v-for="n in 4" :key="n" class="animate-pulse bg-white dark:bg-gray-800 rounded-xl p-5 shadow-sm">
            <div class="flex items-start gap-4">
              <div class="w-14 h-14 rounded-full bg-gray-200 dark:bg-gray-700 shrink-0"></div>
              <div class="flex-1 space-y-3">
                <div class="h-5 bg-gray-200 dark:bg-gray-700 rounded w-1/2"></div>
                <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded"></div>
                <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded w-2/3"></div>
              </div>
            </div>
          </div>
        </div>

        <!-- 错误 -->
        <div v-else-if="error" class="text-center py-16">
          <p class="text-red-500 dark:text-red-400 mb-4">{{ error }}</p>
          <button @click="fetchFriends"
            class="px-6 py-2.5 bg-[#FF6B9D] text-white rounded-lg hover:bg-[#e55a8a] transition-colors">
            重试
          </button>
        </div>

        <!-- 空 -->
        <div v-else-if="friendLinks.length === 0" class="text-center py-16">
          <div class="text-5xl mb-4">&#x1F91D;</div>
          <p class="text-gray-400 dark:text-gray-500 text-lg">暂无友链</p>
          <p class="text-gray-400 text-sm mt-2">敬请期待！</p>
        </div>

        <!-- 友链卡片 -->
        <div v-else class="grid grid-cols-1 sm:grid-cols-2 gap-6">
          <div v-for="(link, index) in friendLinks" :key="link.id || index"
            class="card-anime bg-white dark:bg-gray-800 rounded-xl p-5 shadow-sm hover:shadow-lg transition-all duration-300 group hover:-translate-y-1">

            <div class="flex items-start gap-4">
              <!-- 头像 -->
              <div class="w-14 h-14 rounded-full shrink-0 overflow-hidden shadow-md ring-2 ring-white dark:ring-gray-700">
                <img :src="getAvatar(link, index)" :alt="link.siteName || link.name"
                  class="w-full h-full object-cover" loading="lazy" />
              </div>

              <!-- 信息 -->
              <div class="flex-1 min-w-0">
                <h3 class="text-base font-bold text-gray-800 dark:text-white mb-1 group-hover:text-[#FF6B9D] transition-colors line-clamp-1">
                  {{ link.siteName || link.name }}
                </h3>
                <p class="text-sm text-gray-500 dark:text-gray-400 leading-relaxed line-clamp-2 mb-3">
                  {{ link.description || '' }}
                </p>
                <button @click="handleExternalLink(link.url)"
                  class="inline-flex items-center gap-1.5 text-xs font-medium text-white bg-[#FF6B9D] hover:bg-[#e55a8a] px-3.5 py-1.5 rounded-full transition-colors shadow-sm">
                  <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10 6H6a2 2 0 00-2 2v10a2 2 0 002 2h10a2 2 0 002-2v-4M14 4h6m0 0v6m0-6L10 14"/>
                  </svg>
                  访问
                </button>
              </div>
            </div>
          </div>
        </div>
      </main>

      <!-- 侧边栏 -->
      <aside class="lg:w-80 w-full shrink-0">
        <BlogSidebar />
      </aside>
    </div>
  </div>

  <BlogFooter />
</template>

<style scoped>
.line-clamp-1 {
  overflow: hidden;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 1;
}
.line-clamp-2 {
  overflow: hidden;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}
</style>
