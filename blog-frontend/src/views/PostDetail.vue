<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAppStore } from '../stores/app'
import BlogHeader from '../components/layout/BlogHeader.vue'
import BlogFooter from '../components/layout/BlogFooter.vue'
import BlogSidebar from '../components/layout/BlogSidebar.vue'
import { getArticleDetail, getPrevArticle, getNextArticle } from '../api/article'
import MarkdownIt from 'markdown-it'
import hljs from 'highlight.js'

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()

const article = ref(null)
const loading = ref(true)
const error = ref(null)
const prevArticle = ref(null)
const nextArticle = ref(null)

const toastMessage = ref('')
const toastVisible = ref(false)
let toastTimer = null

function showToast(msg) {
  toastMessage.value = msg
  toastVisible.value = true
  if (toastTimer) clearTimeout(toastTimer)
  toastTimer = setTimeout(() => { toastVisible.value = false }, 2000)
}

const md = new MarkdownIt({
  html: true, linkify: true, typographer: true, breaks: true,
  highlight(str, lang) {
    if (lang && hljs.getLanguage(lang)) {
      try { return `<pre class="hljs"><code>${hljs.highlight(str, { language: lang, ignoreIllegals: true }).value}</code></pre>` } catch {}
    }
    return `<pre class="hljs"><code>${md.utils.escapeHtml(str)}</code></pre>`
  }
})

const renderedContent = computed(() => {
  if (!article.value?.content) return '<p class="text-gray-400 italic">暂无内容</p>'
  return md.render(article.value.content)
})

async function fetchArticle() {
  loading.value = true
  error.value = null
  article.value = null
  prevArticle.value = null
  nextArticle.value = null
  try {
    const id = route.params.id
    if (!id || id === 'undefined') {
      error.value = '文章ID无效'
      return
    }
    const res = await getArticleDetail(id)
    // 后端返回 Result<Article>: { code:200, msg:"ok", data: {id:3, title:"测试", ...} }
    const body = res.data || res
    const articleData = body.data || body
    article.value = (articleData && articleData.id) ? articleData : null

    if (!article.value) {
      error.value = '文章不存在或已被删除'
      return
    }

    // 上一篇/下一篇
    const [prevRes, nextRes] = await Promise.allSettled([getPrevArticle(id), getNextArticle(id)])
    if (prevRes.status === 'fulfilled' && prevRes.value?.data) {
      const r = prevRes.value.data
      prevArticle.value = (r?.data?.id) ? r.data : null
    }
    if (nextRes.status === 'fulfilled' && nextRes.value?.data) {
      const r = nextRes.value.data
      nextArticle.value = (r?.data?.id) ? r.data : null
    }
  } catch (err) {
    error.value = err?.response?.data?.message || err?.message || '文章加载失败'
  } finally {
    loading.value = false
  }
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleDateString('zh-CN', {
    year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit'
  })
}

onMounted(fetchArticle)
watch(() => route.params.id, (newId, oldId) => {
  if (newId !== oldId) fetchArticle()
})
</script>

<template>
  <BlogHeader />

  <!-- Toast -->
  <Teleport to="body">
    <transition name="toast-fade">
      <div v-if="toastVisible" class="fixed top-20 left-1/2 -translate-x-1/2 z-[9999] px-6 py-3 bg-gray-800 dark:bg-gray-200 text-white dark:text-gray-800 rounded-2xl shadow-xl text-sm font-medium">
        {{ toastMessage }}
      </div>
    </transition>
  </Teleport>

  <div class="max-w-6xl mx-auto px-4 py-8">
    <div class="flex flex-col lg:flex-row gap-8">
      <main class="flex-1 min-w-0">

        <!-- 加载状态 -->
        <div v-if="loading" class="animate-pulse space-y-4 bg-white dark:bg-gray-800 rounded-xl p-6 shadow-sm">
          <div class="h-8 bg-gray-200 dark:bg-gray-700 rounded w-3/4"></div>
          <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded w-1/4"></div>
          <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded mt-6"></div>
          <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded"></div>
          <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded w-5/6"></div>
          <div class="h-64 bg-gray-200 dark:bg-gray-700 rounded mt-4"></div>
          <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded mt-4"></div>
          <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded w-4/6"></div>
        </div>

        <!-- 错误 -->
        <div v-else-if="error" class="text-center py-16">
          <div class="text-5xl mb-4">&#x1F4AD;</div>
          <p class="text-red-500 dark:text-red-400 mb-4 text-lg">{{ error }}</p>
          <div class="flex gap-3 justify-center">
            <button @click="fetchArticle" class="px-6 py-2.5 bg-[#FF6B9D] text-white rounded-lg hover:bg-[#e55a8a] transition-colors shadow-md shadow-[#FF6B9D]/20">重试</button>
            <button @click="router.push('/')" class="px-6 py-2.5 border border-gray-300 dark:border-gray-600 rounded-lg hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors">返回首页</button>
          </div>
        </div>

        <!-- 文章不存在 -->
        <div v-else-if="!article" class="text-center py-16">
          <div class="text-5xl mb-4">&#x1F4D6;</div>
          <p class="text-gray-400 dark:text-gray-500 text-lg">文章不存在或已被删除</p>
          <button @click="router.push('/')" class="mt-4 px-5 py-2 rounded-pill bg-primary text-white text-sm hover:bg-primary-light transition-colors">返回首页</button>
        </div>

        <!-- 文章内容 -->
        <template v-else>
          <article class="card-anime bg-white dark:bg-gray-800 rounded-xl shadow-sm overflow-hidden">
            <div v-if="article.coverImage || article.cover" class="w-full h-56 md:h-80 overflow-hidden">
              <img :src="article.coverImage || article.cover" :alt="article.title" class="w-full h-full object-cover" />
            </div>
            <div class="p-6 md:p-8">
              <h1 class="text-2xl md:text-3xl font-bold text-gray-900 dark:text-white mb-4 leading-tight">{{ article.title }}</h1>
              <div class="flex flex-wrap items-center gap-3 text-sm text-gray-500 dark:text-gray-400 mb-6 pb-6 border-b border-gray-100 dark:border-gray-700">
                <span class="flex items-center gap-1">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z"/></svg>
                  {{ formatDate(article.createTime || article.createdAt || article.created_at) }}
                </span>
                <span v-for="t in (article.tags || [])" :key="t" class="px-2.5 py-0.5 rounded-full bg-[#FF6B9D]/10 text-[#FF6B9D] text-xs font-medium">{{ t }}</span>
                <span v-if="article.viewCount" class="ml-auto flex items-center gap-1">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"/><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z"/></svg>
                  {{ article.viewCount }}
                </span>
              </div>
              <div class="prose prose-sm md:prose-base dark:prose-invert max-w-none prose-headings:text-gray-900 dark:prose-headings:text-white prose-a:text-[#FF6B9D] prose-img:rounded-xl" v-html="renderedContent"></div>
            </div>
          </article>

          <!-- 上一篇/下一篇 -->
          <div class="flex justify-between mt-8 gap-4">
            <div v-if="prevArticle" class="flex-1 min-w-0">
              <router-link :to="`/post/${prevArticle.id}`" class="block p-4 rounded-xl bg-white dark:bg-gray-800 shadow-sm hover:shadow-md transition-all border-l-4 border-[#FF6B9D] group">
                <span class="text-xs text-gray-400">&laquo; 上一篇</span>
                <p class="text-sm font-medium text-gray-700 dark:text-gray-300 group-hover:text-[#FF6B9D] transition-colors line-clamp-1 mt-1">{{ prevArticle.title }}</p>
              </router-link>
            </div>
            <div v-else class="flex-1 min-w-0">
              <div @click="showToast('已经是第一篇文章了')" class="block p-4 rounded-xl bg-gray-50 dark:bg-gray-700/30 shadow-sm border-l-4 border-gray-300 dark:border-gray-600 cursor-pointer group">
                <span class="text-xs text-gray-400">&laquo; 上一篇</span>
                <p class="text-sm text-gray-400 dark:text-gray-500 mt-1 line-clamp-1">已经是第一篇文章了</p>
              </div>
            </div>
            <div v-if="nextArticle" class="flex-1 min-w-0">
              <router-link :to="`/post/${nextArticle.id}`" class="block p-4 rounded-xl bg-white dark:bg-gray-800 shadow-sm hover:shadow-md transition-all border-r-4 border-[#FF6B9D] text-right group">
                <span class="text-xs text-gray-400">下一篇 &raquo;</span>
                <p class="text-sm font-medium text-gray-700 dark:text-gray-300 group-hover:text-[#FF6B9D] transition-colors line-clamp-1 mt-1">{{ nextArticle.title }}</p>
              </router-link>
            </div>
            <div v-else class="flex-1 min-w-0">
              <div @click="showToast('已经是最后一篇文章了')" class="block p-4 rounded-xl bg-gray-50 dark:bg-gray-700/30 shadow-sm border-r-4 border-gray-300 dark:border-gray-600 cursor-pointer text-right group">
                <span class="text-xs text-gray-400">下一篇 &raquo;</span>
                <p class="text-sm text-gray-400 dark:text-gray-500 mt-1 line-clamp-1">已经是最后一篇文章了</p>
              </div>
            </div>
          </div>
        </template>
      </main>

      <aside class="lg:w-80 w-full shrink-0">
        <BlogSidebar />
      </aside>
    </div>
  </div>

  <BlogFooter />
</template>

<style scoped>
.prose :deep(pre) {
  background: #1e1e2e !important; color: #cdd6f4; border-radius: 0.75rem;
  padding: 1.25rem !important; overflow-x: auto; font-size: 0.875em; margin: 1.5rem 0;
}
.prose :deep(code) { font-size: 0.875em; }
.prose :deep(p code) {
  background: rgba(255, 107, 157, 0.1); color: #FF6B9D; padding: 0.15em 0.4em; border-radius: 0.25rem;
}
.prose :deep(img) { border-radius: 0.75rem; margin: 1.5rem auto; }
.prose :deep(blockquote) {
  border-left-color: #FF6B9D; background: rgba(255, 107, 157, 0.05); padding: 0.75rem 1.25rem; border-radius: 0 0.5rem 0.5rem 0;
}
.prose :deep(h2) { padding-bottom: 0.5rem; border-bottom: 2px solid rgba(255, 107, 157, 0.15); margin-top: 2rem; }
.toast-fade-enter-active, .toast-fade-leave-active { transition: all 0.3s ease; }
.toast-fade-enter-from, .toast-fade-leave-to { opacity: 0; transform: translate(-50%, -10px); }
</style>
