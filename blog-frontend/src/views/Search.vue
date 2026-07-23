<script setup>
import { ref, computed, onMounted, watch } from 'vue'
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
const loading = ref(false)
const error = ref(null)
const currentPage = ref(1)
const totalPages = ref(1)
const totalResults = ref(0)

const keyword = ref(route.query.keyword || '')
const searchInput = ref(keyword.value)

const results = computed(() => articles.value)

function highlightText(text, kw) {
  if (!text || !kw) return text || ''
  const regex = new RegExp(`(${kw.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')})`, 'gi')
  return text.replace(regex, '<mark class="bg-[#FF6B9D]/20 text-[#FF6B9D] px-0.5 rounded">$1</mark>')
}

async function fetchResults() {
  if (!keyword.value) {
    articles.value = []
    totalResults.value = 0
    totalPages.value = 1
    return
  }

  loading.value = true
  error.value = null
  try {
    const params = {
      page: currentPage.value,
      pageSize: 10,
      keyword: keyword.value
    }
    const res = await getArticles(params)
    // 后端返回 { data: { code: 200, msg: "ok", data: Page } }
    const result = res.data || res
    const pageData = result.data || result
    articles.value = pageData.records || pageData.list || []
    totalResults.value = pageData.total || 0
    const ps = pageData.size || 10
    totalPages.value = pageData.pages || Math.ceil(totalResults.value / ps) || 1
  } catch (err) {
    error.value = err.response?.data?.message || err.message || '搜索失败'
    articles.value = []
    totalResults.value = 0
    totalPages.value = 1
  } finally {
    loading.value = false
  }
}

function doSearch() {
  const kw = searchInput.value.trim()
  if (!kw) return
  keyword.value = kw
  currentPage.value = 1
  router.replace({ query: { keyword: kw } })
  fetchResults()
}

function handleKeydown(e) {
  if (e.key === 'Enter') doSearch()
}

function changePage(page) {
  if (page < 1 || page > totalPages.value) return
  currentPage.value = page
  window.scrollTo({ top: 0, behavior: 'smooth' })
  fetchResults()
}

function navigateToPost(id) {
  if (!id) return
  router.push(`/post/${id}`)
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleDateString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit' })
}

watch(() => route.query.keyword, (newKw) => {
  if (newKw && newKw !== keyword.value) {
    keyword.value = newKw
    searchInput.value = newKw
    currentPage.value = 1
    fetchResults()
  }
})

onMounted(() => {
  if (keyword.value) {
    fetchResults()
  }
})
</script>

<template>
  <BlogHeader />

  <div class="max-w-6xl mx-auto px-4 py-8">
    <div class="flex flex-col lg:flex-row gap-8">

      <!-- 主内容 -->
      <main class="flex-1 min-w-0">
        <!-- 搜索头部 -->
        <div class="mb-8">
          <h1 class="text-3xl font-bold text-gray-900 dark:text-white mb-4">搜索</h1>

          <!-- 搜索栏 -->
          <div class="flex gap-3">
            <div class="relative flex-1">
              <svg class="absolute left-4 top-1/2 -translate-y-1/2 w-5 h-5 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z"/>
              </svg>
              <input
                ref="searchInputRef"
                v-model="searchInput"
                @keydown="handleKeydown"
                placeholder="搜索文章..."
                class="w-full pl-12 pr-4 py-3 rounded-xl border dark:border-gray-600 bg-white dark:bg-gray-800 text-gray-900 dark:text-white placeholder-gray-400 focus:ring-2 focus:ring-[#FF6B9D] focus:border-transparent outline-none transition-all shadow-sm"
              />
            </div>
            <button @click="doSearch"
              class="px-6 py-3 bg-[#FF6B9D] text-white rounded-xl hover:bg-[#e55a8a] transition-colors font-medium shadow-md shadow-[#FF6B9D]/20 shrink-0">
              搜索
            </button>
          </div>

          <!-- 搜索信息 -->
          <div v-if="keyword && !loading" class="mt-4 text-sm text-gray-500 dark:text-gray-400">
            <template v-if="totalResults > 0">
              找到 <span class="font-medium text-gray-700 dark:text-gray-300">{{ totalResults }}</span> 个与
              "<span class="font-medium text-[#FF6B9D]">{{ keyword }}</span>" 相关的结果
            </template>
            <template v-else-if="!loading">
              没有找到与 "<span class="font-medium text-[#FF6B9D]">{{ keyword }}</span>" 相关的结果
            </template>
          </div>
        </div>

        <!-- 加载中 -->
        <div v-if="loading" class="space-y-6">
          <div v-for="n in 3" :key="n"
            class="animate-pulse bg-white dark:bg-gray-800 rounded-xl shadow-sm overflow-hidden">
            <div class="flex flex-col sm:flex-row">
              <div class="sm:w-48 h-32 bg-gray-200 dark:bg-gray-700"></div>
              <div class="flex-1 p-5 space-y-3">
                <div class="h-5 bg-gray-200 dark:bg-gray-700 rounded w-3/4"></div>
                <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded"></div>
                <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded w-5/6"></div>
              </div>
            </div>
          </div>
        </div>

        <!-- 错误 -->
        <div v-else-if="error" class="text-center py-16">
          <p class="text-red-500 dark:text-red-400 mb-4">{{ error }}</p>
          <button @click="fetchResults"
            class="px-6 py-2.5 bg-[#FF6B9D] text-white rounded-lg hover:bg-[#e55a8a] transition-colors">
            重试
          </button>
        </div>

        <!-- 空（无关键词） -->
        <div v-else-if="!keyword" class="text-center py-16">
          <img src="/not-found.png" alt="搜索" class="w-48 h-48 mx-auto mb-4 object-contain opacity-60" />
          <p class="text-gray-400 dark:text-gray-500 text-lg">输入关键词搜索</p>
          <p class="text-gray-400 dark:text-gray-500 text-sm mt-2">搜索所有文章、标签和内容</p>
        </div>

        <!-- 空（无结果） -->
        <div v-else-if="results.length === 0" class="text-center py-16">
          <img src="/not-found.png" alt="未找到" class="w-48 h-48 mx-auto mb-4 object-contain" />
          <p class="text-gray-400 dark:text-gray-500 text-lg">未找到结果</p>
          <p class="text-gray-400 dark:text-gray-500 text-sm mt-2">
            尝试其他关键词，或浏览
            <router-link to="/" class="text-[#FF6B9D] hover:underline">全部文章</router-link>
          </p>
        </div>

        <!-- 搜索结果 -->
        <div v-else class="space-y-4">
          <article v-for="article in results" :key="article.id"
            class="card-anime bg-white dark:bg-gray-800 rounded-xl shadow-sm hover:shadow-md transition-all duration-300 overflow-hidden cursor-pointer group"
            @click="navigateToPost(article.id)">

            <div class="flex flex-col sm:flex-row">
              <!-- 封面 -->
              <div v-if="article.coverImage || article.cover" class="sm:w-48 h-32 shrink-0 overflow-hidden">
                <img :src="article.coverImage || article.cover" :alt="article.title"
                  class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500" />
              </div>

              <!-- 信息 -->
              <div class="flex-1 p-5">
                <h2 class="text-lg font-bold text-gray-800 dark:text-white mb-2 group-hover:text-[#FF6B9D] transition-colors line-clamp-1"
                  v-html="highlightText(article.title, keyword)">
                </h2>

                <p class="text-sm text-gray-600 dark:text-gray-400 leading-relaxed line-clamp-2 mb-3"
                  v-html="highlightText(article.summary || article.excerpt || article.description || '', keyword)">
                </p>

                <div class="flex flex-wrap items-center gap-2">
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
            <button
              v-if="p === currentPage || p === 1 || p === totalPages || Math.abs(p - currentPage) <= 2"
              @click="changePage(p)"
              :class="[
                'px-3.5 py-2 rounded-lg text-sm border transition-colors',
                p === currentPage
                  ? 'bg-[#FF6B9D] text-white border-[#FF6B9D] shadow-md shadow-[#FF6B9D]/20'
                  : 'border-gray-200 dark:border-gray-700 hover:bg-gray-100 dark:hover:bg-gray-800'
              ]">
              {{ p }}
            </button>
            <span v-else-if="p === currentPage - 3 || p === currentPage + 3" :key="'e' + p"
              class="text-gray-400">...</span>
          </template>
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

/* Highlight styling for search matches */
:deep(mark) {
  background: rgba(255, 107, 157, 0.2);
  color: #FF6B9D;
  padding: 0 0.15em;
  border-radius: 0.2em;
}
</style>
