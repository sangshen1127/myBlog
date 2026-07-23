<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAppStore } from '../stores/app'
import BlogHeader from '../components/layout/BlogHeader.vue'
import BlogFooter from '../components/layout/BlogFooter.vue'
import BlogSidebar from '../components/layout/BlogSidebar.vue'
import { getArticles } from '../api/article'

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()

const articles = ref([])
const loading = ref(true)
const error = ref(null)
const currentPage = ref(1)
const totalPages = ref(1)
const total = ref(0)

const tag = computed(() => route.query.tag || '')
const keyword = computed(() => route.query.keyword || '')

async function fetchArticles() {
  loading.value = true
  error.value = null
  try {
    const params = { page: currentPage.value, pageSize: 10 }
    if (tag.value) params.tag = tag.value
    if (keyword.value) params.keyword = keyword.value
    const res = await getArticles(params)
    // 后端返回 { data: { code:200, msg:"ok", data: Page } }
    const result = res.data || res
    const pageData = result.data || result
    articles.value = pageData.records || pageData.list || []
    total.value = pageData.total || 0
    const ps = pageData.size || 10
    totalPages.value = pageData.pages || Math.ceil(total.value / ps) || 1
  } catch (err) {
    error.value = err.response?.data?.message || err.message || '文章加载失败'
    articles.value = []
    totalPages.value = 1
  } finally {
    loading.value = false
  }
}

function changePage(page) {
  if (page < 1 || page > totalPages.value) return
  currentPage.value = page
  window.scrollTo({ top: 0, behavior: 'smooth' })
  fetchArticles()
}

function navigateToPost(id) {
  router.push(`/post/${id}`)
}

watch([tag, keyword], () => {
  currentPage.value = 1
  fetchArticles()
})

onMounted(() => {
  fetchArticles()
  initSakura()
  initMusic()
})
onUnmounted(() => {
  if (sakuraTimer) cancelAnimationFrame(sakuraTimer)
  if (musicAudio) {
    musicAudio.pause()
    musicAudio = null
  }
})

// ===== 音乐播放器 =====
const musicPlaying = ref(false)
const musicLoaded = ref(false)
let musicAudio = null
// 替换下面的 URL 为你自己的音乐文件地址
const musicUrl = '/KugouMusic/xuyue.mp3'

function initMusic() {
  musicAudio = new Audio()
  musicAudio.loop = true
  musicAudio.volume = 0.4
  musicAudio.src = musicUrl
  musicAudio.addEventListener('canplaythrough', () => {
    musicLoaded.value = true
  })
  musicAudio.addEventListener('error', () => {
    // 音频加载失败，按钮保持不可用状态
    musicLoaded.value = false
  })
}

function toggleMusic() {
  if (!musicAudio || !musicLoaded.value) return
  if (musicPlaying.value) {
    musicAudio.pause()
    musicPlaying.value = false
  } else {
    musicAudio.play().catch(() => {})
    musicPlaying.value = true
  }
}

// ===== 樱花飘落特效 =====
const sakuraCanvas = ref(null)
let sakuraTimer = null
const petals = []
const petalCount = 30

function initSakura() {
  const canvas = document.getElementById('sakura-canvas')
  if (!canvas) return
  const ctx = canvas.getContext('2d')
  canvas.width = window.innerWidth
  canvas.height = window.innerHeight

  // 初始化花瓣
  for (let i = 0; i < petalCount; i++) {
    petals.push({
      x: Math.random() * canvas.width,
      y: Math.random() * canvas.height - canvas.height,
      size: 8 + Math.random() * 12,
      speed: 0.5 + Math.random() * 1.5,
      drift: Math.random() * 0.5 - 0.25,
      rotation: Math.random() * 360,
      rotSpeed: (Math.random() - 0.5) * 2,
      opacity: 0.3 + Math.random() * 0.4
    })
  }

  function drawPetal(ctx, x, y, size, rotation, opacity) {
    ctx.save()
    ctx.translate(x, y)
    ctx.rotate((rotation * Math.PI) / 180)
    ctx.globalAlpha = opacity
    // 画樱花花瓣形状
    ctx.beginPath()
    ctx.moveTo(0, -size * 0.6)
    ctx.bezierCurveTo(size * 0.3, -size * 0.4, size * 0.4, -size * 0.1, 0, size * 0.4)
    ctx.bezierCurveTo(-size * 0.4, -size * 0.1, -size * 0.3, -size * 0.4, 0, -size * 0.6)
    ctx.fillStyle = '#FFB7C5'
    ctx.fill()
    // 花瓣脉络
    ctx.beginPath()
    ctx.moveTo(0, -size * 0.55)
    ctx.lineTo(0, size * 0.3)
    ctx.strokeStyle = '#FF8E9E'
    ctx.lineWidth = 0.5
    ctx.stroke()
    ctx.restore()
  }

  function animate() {
    ctx.clearRect(0, 0, canvas.width, canvas.height)

    for (const p of petals) {
      p.y += p.speed
      p.x += p.drift + Math.sin(p.y * 0.01) * 0.3
      p.rotation += p.rotSpeed

      // 花瓣飘出屏幕后重置到顶部
      if (p.y > canvas.height + 20) {
        p.y = -20
        p.x = Math.random() * canvas.width
      }
      if (p.x > canvas.width + 20) p.x = -20
      if (p.x < -20) p.x = canvas.width + 20

      drawPetal(ctx, p.x, p.y, p.size, p.rotation, p.opacity)
    }

    sakuraTimer = requestAnimationFrame(animate)
  }

  animate()

  // 窗口大小变化时更新canvas尺寸
  window.addEventListener('resize', () => {
    canvas.width = window.innerWidth
    canvas.height = window.innerHeight
  })
}

function removeTagFilter() {
  router.replace({ query: { ...route.query, tag: undefined } })
}

function removeKeywordFilter() {
  router.replace({ query: { ...route.query, keyword: undefined } })
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleDateString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit' })
}
</script>

<template>
  <BlogHeader />

  <!-- 樱花飘落画布 -->
  <canvas id="sakura-canvas" class="fixed inset-0 pointer-events-none z-40"></canvas>

  <!-- 音乐播放按钮 -->
  <button @click="toggleMusic"
    class="fixed bottom-8 right-8 z-50 w-12 h-12 rounded-full shadow-xl flex items-center justify-center text-white text-lg transition-all duration-300 hover:scale-110 active:scale-95"
    :class="[
      musicPlaying ? 'bg-primary animate-pulse' : 'bg-gray-400 dark:bg-gray-600',
      !musicLoaded ? 'opacity-40 cursor-not-allowed' : ''
    ]"
    :title="musicPlaying ? '暂停音乐' : '播放音乐'"
  >
    <span v-if="!musicLoaded">🎵</span>
    <span v-else>{{ musicPlaying ? '🎵' : '🔇' }}</span>
  </button>

  <!-- 英雄横幅 -->
  <section class="relative overflow-hidden px-4 pt-8 pb-48 md:pt-12 md:pb-64">
    <!-- 背景插画 -->
    <div class="absolute inset-0">
      <img src="/banner.jpg" alt="次元大桑树" class="w-full h-full object-cover" style="object-position: center 18%;" />
      <div class="absolute inset-0 bg-gradient-to-b from-transparent via-transparent to-[#FF6B9D]/50"></div>
    </div>
    <!-- 圆点纹理 -->
    <div class="absolute inset-0 opacity-10"
      style="background-image: url('data:image/svg+xml,%3Csvg width=60 height=60 xmlns=%22http://www.w3.org/2000/svg%22%3E%3Ccircle cx=30 cy=30 r=2 fill=%22%23fff%22/%3E%3C/svg%3E'); background-size: 60px 60px;">
    </div>
    <div class="absolute bottom-0 left-0 right-0 h-16 bg-gradient-to-t from-white dark:from-gray-900 to-transparent"></div>
    <div class="relative max-w-4xl mx-auto text-center">
      <!-- 博主头像 -->
      <img
        :src="appStore.siteConfig?.avatarUrl || '/uploads/tuoliya.png'"
        alt="博主头像"
        class="w-28 h-28 md:w-36 md:h-36 rounded-full mx-auto mb-6 object-cover border-4 border-white/40 shadow-2xl"
        loading="lazy"
      />
      <h1 class="text-4xl sm:text-5xl md:text-6xl font-bold text-white mb-4 tracking-wider drop-shadow-lg">
        {{ appStore.siteConfig?.title || appStore.siteConfig?.blogTitle || '萌系博客' }}
      </h1>
      <p class="text-lg md:text-xl text-white/80 max-w-2xl mx-auto leading-relaxed">
        {{ appStore.siteConfig?.subtitle || appStore.siteConfig?.blogSubtitle || '一个关于动漫、代码和梦想的个人博客' }}
      </p>
    </div>
  </section>

  <!-- 内容 -->
  <div class="max-w-6xl mx-auto px-4 py-8">
    <div class="flex flex-col lg:flex-row gap-8">

      <!-- 主内容（2/3） -->
      <main class="lg:w-2/3 w-full min-w-0">

        <!-- 筛选条件 -->
        <div v-if="tag || keyword" class="mb-6 flex items-center gap-2 flex-wrap">
          <span class="text-sm text-gray-500 dark:text-gray-400">筛选条件：</span>
          <span v-if="tag"
            class="inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-[#FF6B9D]/10 text-[#FF6B9D] text-sm font-medium">
            #{{ tag }}
            <button @click="removeTagFilter" class="hover:text-[#e55a8a] transition-colors">&times;</button>
          </span>
          <span v-if="keyword"
            class="inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-blue-50 dark:bg-blue-900/20 text-blue-600 dark:text-blue-400 text-sm font-medium">
            "{{ keyword }}"
            <button @click="removeKeywordFilter" class="hover:text-blue-800 dark:hover:text-blue-300 transition-colors">&times;</button>
          </span>
        </div>

        <!-- 加载状态 -->
        <div v-if="loading" class="space-y-6">
          <div v-for="n in 3" :key="n"
            class="animate-pulse bg-white dark:bg-gray-800 rounded-xl shadow-sm overflow-hidden">
            <div class="flex flex-col sm:flex-row">
              <div class="sm:w-56 h-44 bg-gray-200 dark:bg-gray-700"></div>
              <div class="flex-1 p-5 space-y-3">
                <div class="h-5 bg-gray-200 dark:bg-gray-700 rounded w-3/4"></div>
                <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded"></div>
                <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded w-5/6"></div>
                <div class="flex gap-2 pt-2">
                  <div class="h-6 w-16 bg-gray-200 dark:bg-gray-700 rounded-full"></div>
                  <div class="h-6 w-20 bg-gray-200 dark:bg-gray-700 rounded-full"></div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 错误状态 -->
        <div v-else-if="error" class="text-center py-16">
          <div class="text-5xl mb-4">&#x1F4AD;</div>
          <p class="text-red-500 dark:text-red-400 mb-4 text-lg">{{ error }}</p>
          <button @click="fetchArticles"
            class="px-6 py-2.5 bg-[#FF6B9D] text-white rounded-lg hover:bg-[#e55a8a] transition-colors shadow-md shadow-[#FF6B9D]/20">
            重试
          </button>
        </div>

        <!-- 空状态 -->
        <div v-else-if="articles.length === 0" class="text-center py-16">
          <div class="text-5xl mb-4">&#x1F4D6;</div>
          <p class="text-gray-400 dark:text-gray-500 text-lg">暂无文章</p>
          <p v-if="tag || keyword" class="text-gray-400 dark:text-gray-500 text-sm mt-2">
            尝试调整筛选条件
          </p>
        </div>

        <!-- 文章列表 -->
        <div v-else class="space-y-6">
          <article v-for="article in articles" :key="article.id"
            class="card-anime bg-white dark:bg-gray-800 rounded-xl shadow-sm hover:shadow-md transition-all duration-300 overflow-hidden cursor-pointer group"
            @click="navigateToPost(article.id)">

            <div class="flex flex-col sm:flex-row">
              <!-- 封面图片 -->
              <div v-if="article.coverImage || article.cover" class="sm:w-56 h-44 shrink-0 overflow-hidden">
                <img :src="article.coverImage || article.cover" :alt="article.title"
                  class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500" />
              </div>

              <!-- 文章信息 -->
              <div class="flex-1 p-5 flex flex-col justify-between">
                <div>
                  <h2 class="text-lg font-bold text-gray-800 dark:text-white mb-2 group-hover:text-[#FF6B9D] transition-colors line-clamp-1">
                    {{ article.title }}
                  </h2>
                  <p class="text-sm text-gray-600 dark:text-gray-400 leading-relaxed line-clamp-2">
                    {{ article.summary || article.excerpt || article.description || '' }}
                  </p>
                </div>

                <div class="flex flex-wrap items-center gap-2 mt-3">
                  <span v-for="t in (article.tags || [])" :key="t"
                    class="px-2.5 py-0.5 rounded-full bg-[#FF6B9D]/10 text-[#FF6B9D] text-xs font-medium">
                    {{ t }}
                  </span>
                  <span class="ml-auto text-xs text-gray-400 dark:text-gray-500">
                    {{ formatDate(article.createdAt || article.created_at) }}
                  </span>
                </div>
              </div>
            </div>
          </article>
        </div>

        <!-- 分页 -->
        <div v-if="totalPages > 1" class="flex justify-center items-center gap-2 mt-10">
          <button :disabled="currentPage <= 1" @click="changePage(currentPage - 1)"
            class="px-3.5 py-2 rounded-lg text-sm border dark:border-gray-700 disabled:opacity-40 disabled:cursor-not-allowed hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors">
            &laquo; 上一页
          </button>

          <template v-for="p in totalPages" :key="p">
            <button v-if="p === currentPage || p === 1 || p === totalPages || Math.abs(p - currentPage) <= 2"
              @click="changePage(p)"
              :class="[
                'px-3.5 py-2 rounded-lg text-sm border transition-colors',
                p === currentPage
                  ? 'bg-[#FF6B9D] text-white border-[#FF6B9D] shadow-md shadow-[#FF6B9D]/20'
                  : 'border-gray-200 dark:border-gray-700 hover:bg-gray-100 dark:hover:bg-gray-800'
              ]">
              {{ p }}
            </button>
            <span v-else-if="p === currentPage - 3 || p === currentPage + 3" :key="'ellipsis-' + p"
              class="text-gray-400">...</span>
          </template>

          <button :disabled="currentPage >= totalPages" @click="changePage(currentPage + 1)"
            class="px-3.5 py-2 rounded-lg text-sm border dark:border-gray-700 disabled:opacity-40 disabled:cursor-not-allowed hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors">
            下一页 &raquo;
          </button>
        </div>
      </main>

      <!-- 侧边栏（1/3） -->
      <aside class="lg:w-1/3 w-full">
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
