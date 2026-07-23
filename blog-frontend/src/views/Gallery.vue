<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAppStore } from '../stores/app'
import BlogHeader from '../components/layout/BlogHeader.vue'
import BlogFooter from '../components/layout/BlogFooter.vue'
import BlogSidebar from '../components/layout/BlogSidebar.vue'

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()

const images = ref([])
const loading = ref(true)
const error = ref(null)
const currentPage = ref(1)
const totalPages = ref(1)
const categories = ref(['全部', '插画', '同人', '截图', '摄影'])
const activeCategory = ref(route.query.category || '全部')
const selectedImage = ref(null)

async function fetchGallery() {
  loading.value = true
  error.value = null
  try {
    const { getGallery } = await import('../api/gallery')
    const params = { current: currentPage.value, size: 20 }
    if (activeCategory.value !== '全部') params.category = activeCategory.value

    const res = await getGallery(params)
    const result = res.data  // { code: 200, msg: "ok", data: { records: [], total: 0, ... } }
    const pageData = result.data || result
    const raw = pageData.records || pageData.list || pageData.data || []
    // 去重：按 imageUrl 过滤
    const seen = new Set()
    images.value = raw.filter(img => {
      const key = img.imageUrl || img.url || img.cover
      if (!key || seen.has(key)) return false
      seen.add(key)
      return true
    })
    totalPages.value = pageData.pages || Math.ceil((pageData.total || 0) / 20) || 1
    currentPage.value = pageData.current || 1
  } catch (err) {
    error.value = err.response?.data?.message || err.message || '图库加载失败'
    images.value = []
  } finally {
    loading.value = false
  }
}

function changeCategory(cat) {
  activeCategory.value = cat
  currentPage.value = 1
  router.replace({ query: { ...route.query, category: cat === '全部' ? undefined : cat } })
  fetchGallery()
}

function changePage(page) {
  if (page < 1 || page > totalPages.value) return
  currentPage.value = page
  window.scrollTo({ top: 0, behavior: 'smooth' })
  fetchGallery()
}

function openLightbox(image) {
  selectedImage.value = image
  document.body.style.overflow = 'hidden'
}

function closeLightbox() {
  selectedImage.value = null
  document.body.style.overflow = ''
}

onMounted(fetchGallery)
</script>

<template>
  <BlogHeader />

  <div class="max-w-6xl mx-auto px-4 py-8">
    <div class="flex flex-col lg:flex-row gap-8">

      <!-- 主内容 -->
      <main class="flex-1 min-w-0">
        <div class="mb-8">
          <h1 class="text-3xl font-bold text-gray-900 dark:text-white mb-2">图库</h1>
          <p class="text-gray-500 dark:text-gray-400">图片与插画合集</p>
        </div>

        <!-- 分类筛选 -->
        <div class="flex flex-wrap gap-2 mb-8">
          <button v-for="cat in categories" :key="cat"
            @click="changeCategory(cat)"
            :class="[
              'px-4 py-2 rounded-full text-sm font-medium transition-all duration-300',
              activeCategory === cat
                ? 'bg-[#FF6B9D] text-white shadow-md shadow-[#FF6B9D]/20'
                : 'bg-white dark:bg-gray-800 text-gray-600 dark:text-gray-300 hover:bg-[#FF6B9D]/10 hover:text-[#FF6B9D] border border-gray-200 dark:border-gray-700'
            ]">
            {{ cat }}
          </button>
        </div>

        <!-- 加载状态 -->
        <div v-if="loading" class="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 gap-4">
          <div v-for="n in 8" :key="n" class="animate-pulse">
            <div class="bg-gray-200 dark:bg-gray-700 rounded-xl"
              :class="['h-' + (40 + (n % 3) * 20)]" style="aspect-ratio: 3/4;"></div>
          </div>
        </div>

        <!-- 错误状态 -->
        <div v-else-if="error" class="text-center py-16">
          <p class="text-red-500 dark:text-red-400 mb-4">{{ error }}</p>
          <button @click="fetchGallery"
            class="px-6 py-2.5 bg-[#FF6B9D] text-white rounded-lg hover:bg-[#e55a8a] transition-colors">
            重试
          </button>
        </div>

        <!-- 空状态 -->
        <div v-else-if="images.length === 0" class="text-center py-16">
          <img src="/not-found.png" alt="暂无图片" class="w-48 h-48 mx-auto mb-4 object-contain opacity-80" />
          <p class="text-gray-400 dark:text-gray-500 text-lg">暂无图片</p>
          <p v-if="activeCategory !== '全部'" class="text-gray-400 text-sm mt-2">尝试其他分类</p>
        </div>

        <!-- 瀑布流网格 -->
        <div v-else class="columns-2 sm:columns-3 md:columns-4 gap-4 space-y-4">
          <div v-for="(image, index) in images" :key="image.id || index"
            class="break-inside-avoid cursor-pointer group"
            @click="openLightbox(image)">
            <div class="card-anime rounded-xl overflow-hidden bg-white dark:bg-gray-800 shadow-sm hover:shadow-lg transition-all duration-300 group-hover:-translate-y-1">
              <div class="relative overflow-hidden">
                <img :src="image.url || image.imageUrl || image.cover" :alt="image.title"
                  class="w-full object-cover group-hover:scale-105 transition-transform duration-500"
                  loading="lazy" />
                <div
                  class="absolute inset-0 bg-gradient-to-t from-black/60 via-transparent to-transparent opacity-0 group-hover:opacity-100 transition-opacity duration-300 flex items-end p-3">
                  <p class="text-white text-sm font-medium line-clamp-2">{{ image.description || image.title || '' }}</p>
                </div>
              </div>
              <div v-if="image.category" class="px-3 py-2">
                <span class="text-xs text-[#FF6B9D] bg-[#FF6B9D]/10 px-2 py-0.5 rounded-full">{{ image.category }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 分页 -->
        <div v-if="totalPages > 1" class="flex justify-center items-center gap-2 mt-10">
          <button :disabled="currentPage <= 1" @click="changePage(currentPage - 1)"
            class="px-3.5 py-2 rounded-lg text-sm border dark:border-gray-700 disabled:opacity-40 disabled:cursor-not-allowed hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors">
            &laquo; 上一页
          </button>
          <span v-for="p in totalPages" :key="p">
            <button v-if="p === currentPage || p === 1 || p === totalPages || Math.abs(p - currentPage) <= 1"
              @click="changePage(p)"
              :class="[
                'px-3.5 py-2 rounded-lg text-sm border transition-colors',
                p === currentPage
                  ? 'bg-[#FF6B9D] text-white border-[#FF6B9D]'
                  : 'border-gray-200 dark:border-gray-700 hover:bg-gray-100 dark:hover:bg-gray-800'
              ]">
              {{ p }}
            </button>
            <span v-else-if="p === currentPage - 2 || p === currentPage + 2" :key="'e' + p" class="text-gray-400">...</span>
          </span>
          <button :disabled="currentPage >= totalPages" @click="changePage(currentPage + 1)"
            class="px-3.5 py-2 rounded-lg text-sm border dark:border-gray-700 disabled:opacity-40 disabled:cursor-not-allowed hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors">
            下一页 &raquo;
          </button>
        </div>
      </main>

      <!-- 侧边栏 -->
      <aside class="lg:w-80 w-full shrink-0">
        <BlogSidebar />
      </aside>
    </div>
  </div>

  <!-- 灯箱覆盖层 -->
  <Teleport to="body">
    <div v-if="selectedImage"
      class="fixed inset-0 z-50 flex items-center justify-center bg-black/80 backdrop-blur-sm p-4"
      @click.self="closeLightbox">
      <div class="relative max-w-4xl w-full max-h-[90vh] flex flex-col items-center">
        <button @click="closeLightbox"
          class="absolute -top-10 right-0 text-white/80 hover:text-white text-3xl leading-none transition-colors z-10">
          &times;
        </button>
        <img :src="selectedImage.url || selectedImage.imageUrl || selectedImage.cover" :alt="selectedImage.description || selectedImage.title"
          class="max-w-full max-h-[80vh] object-contain rounded-xl shadow-2xl" />
        <div v-if="selectedImage.description || selectedImage.title" class="mt-4 text-white text-center">
          <p class="text-lg font-medium">{{ selectedImage.description || selectedImage.title }}</p>
          <p v-if="selectedImage.description" class="text-sm text-white/60 mt-1">{{ selectedImage.description }}</p>
        </div>
      </div>
    </div>
  </Teleport>

  <BlogFooter />
</template>

<style scoped>
.line-clamp-2 {
  overflow: hidden;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.columns-2 {
  column-count: 2;
}
@media (min-width: 640px) {
  .sm\:columns-3 {
    column-count: 3;
  }
}
@media (min-width: 768px) {
  .md\:columns-4 {
    column-count: 4;
  }
}

.break-inside-avoid {
  break-inside: avoid;
  page-break-inside: avoid;
}
</style>
