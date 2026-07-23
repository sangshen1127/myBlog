<script setup>
import { ref, computed, onMounted } from 'vue'
import { useAppStore } from '../stores/app'
import BlogHeader from '../components/layout/BlogHeader.vue'
import BlogFooter from '../components/layout/BlogFooter.vue'
import BlogSidebar from '../components/layout/BlogSidebar.vue'
import MarkdownIt from 'markdown-it'
import hljs from 'highlight.js'

const appStore = useAppStore()

const aboutContent = ref('')
const loading = ref(true)
const error = ref(null)

const md = new MarkdownIt({
  html: true,
  linkify: true,
  typographer: true,
  breaks: true,
  highlight(str, lang) {
    if (lang && hljs.getLanguage(lang)) {
      try {
        return `<pre class="hljs"><code>${hljs.highlight(str, { language: lang, ignoreIllegals: true }).value}</code></pre>`
      } catch (__) {}
    }
    return `<pre class="hljs"><code>${md.utils.escapeHtml(str)}</code></pre>`
  }
})

const renderedAbout = computed(() => {
  if (!aboutContent.value) return ''
  return md.render(aboutContent.value)
})

async function fetchAbout() {
  loading.value = true
  error.value = null
  try {
    // Try dedicated site config API first
    let getSiteConfig
    try {
      const mod = await import('../api/config')
      getSiteConfig = mod.getSiteConfig
    } catch (_) {
      throw new Error('API_NOT_FOUND')
    }

    const res = await getSiteConfig()
    const data = res.data || res
    aboutContent.value = data.aboutContent || data.about || data.description || ''
  } catch (err) {
    if (err.message === 'API_NOT_FOUND') {
      // Fallback: use app store config
      aboutContent.value = appStore.siteConfig?.aboutContent
        || appStore.siteConfig?.about
        || `## 关于我

欢迎来到我的小天地！这是一个个人博客，分享我对动漫、编程和生活的感悟。

### 你可以在这里找到

- **动漫评测** - 对新番和经典作品的个人见解
- **代码片段** - 实用的编程技巧和窍门
- **随想杂谈** - 随机的想法和经历

### 技术栈

本博客由以下技术构建：

- Vue 3（组合式 API）
- TailwindCSS
- Pinia 状态管理
- Markdown 渲染与 highlight.js

### 联系我

如果你想聊聊动漫、编程或其他任何话题，欢迎随时联系我！

> "没有动漫的一天，就像没有阳光的一天。"
`
      if (!aboutContent.value) {
        error.value = '暂无关于内容'
      }
    } else {
      error.value = err.response?.data?.message || err.message || '关于页面加载失败'
    }
  } finally {
    loading.value = false
  }
}

onMounted(fetchAbout)
</script>

<template>
  <BlogHeader />

  <div class="max-w-6xl mx-auto px-4 py-8">
    <div class="flex flex-col lg:flex-row gap-8">

      <!-- 主内容 -->
      <main class="flex-1 min-w-0">
        <div class="mb-8">
          <h1 class="text-3xl font-bold text-gray-900 dark:text-white mb-2">关于</h1>
          <p class="text-gray-500 dark:text-gray-400">了解更多关于我和这个博客</p>
        </div>

        <!-- 加载中 -->
        <div v-if="loading" class="animate-pulse space-y-4">
          <div class="h-8 bg-gray-200 dark:bg-gray-700 rounded w-1/3"></div>
          <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded"></div>
          <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded"></div>
          <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded w-5/6"></div>
          <div class="h-8 bg-gray-200 dark:bg-gray-700 rounded w-1/4 mt-8"></div>
          <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded"></div>
          <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded w-3/4"></div>
          <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded"></div>
          <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded w-2/3"></div>
        </div>

        <!-- 错误 -->
        <div v-else-if="error" class="text-center py-16">
          <p class="text-red-500 dark:text-red-400 mb-4">{{ error }}</p>
          <button @click="fetchAbout"
            class="px-6 py-2.5 bg-[#FF6B9D] text-white rounded-lg hover:bg-[#e55a8a] transition-colors">
            重试
          </button>
        </div>

        <!-- 关于内容 -->
        <div v-else-if="aboutContent"
          class="card-anime bg-white dark:bg-gray-800 rounded-xl p-6 md:p-8 shadow-sm">

          <!-- 头像/介绍 -->
          <div class="flex flex-col sm:flex-row items-center sm:items-start gap-6 mb-8 pb-8 border-b border-gray-100 dark:border-gray-700">
            <div
              class="w-24 h-24 rounded-full bg-gradient-to-br from-[#FF6B9D] via-[#FF8E9E] to-[#FFB6C1] flex items-center justify-center text-white text-4xl font-bold shadow-lg shrink-0">
              {{ (appStore.siteConfig?.title || '博').charAt(0).toUpperCase() }}
            </div>
            <div class="text-center sm:text-left">
              <h2 class="text-2xl font-bold text-gray-900 dark:text-white mb-1">
                {{ appStore.siteConfig?.author || appStore.siteConfig?.title || '萌' }}
              </h2>
              <p class="text-gray-500 dark:text-gray-400 text-sm">个人博客作者</p>
              <div class="flex items-center justify-center sm:justify-start gap-3 mt-3">
                <span class="inline-flex items-center gap-1 text-xs text-gray-400">
                  <svg class="w-4 h-4" fill="currentColor" viewBox="0 0 24 24"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-1 17.93c-3.95-.49-7-3.85-7-7.93 0-.62.08-1.21.21-1.79L9 15v1c0 1.1.9 2 2 2v1.93zm6.9-2.54c-.26-.81-1-1.39-1.9-1.39h-1v-3c0-.55-.45-1-1-1H8v-2h2c.55 0 1-.45 1-1V7h2c1.1 0 2-.9 2-2v-.41c2.93 1.19 5 4.06 5 7.41 0 2.08-.8 3.97-2.1 5.39z"/></svg>
                  日语
                </span>
                <span class="inline-flex items-center gap-1 text-xs text-gray-400">
                  <svg class="w-4 h-4" fill="currentColor" viewBox="0 0 24 24"><path d="M11.99 2C6.47 2 2 6.48 2 12s4.47 10 9.99 10C17.52 22 22 17.52 22 12S17.52 2 11.99 2zm6.93 6h-2.95c-.32-1.25-.78-2.45-1.38-3.56 1.84.63 3.37 1.91 4.33 3.56zM12 4.04c.83 1.2 1.48 2.53 1.91 3.96h-3.82c.43-1.43 1.08-2.76 1.91-3.96zM4.26 14C4.1 13.36 4 12.69 4 12s.1-1.36.26-2h3.38c-.08.66-.14 1.32-.14 2 0 .68.06 1.34.14 2H4.26zm.82 2h2.95c.32 1.25.78 2.45 1.38 3.56-1.84-.63-3.37-1.9-4.33-3.56zm2.95-8H5.08c.96-1.66 2.49-2.93 4.33-3.56C8.81 5.55 8.35 6.75 8.03 8zM12 19.96c-.83-1.2-1.48-2.53-1.91-3.96h3.82c-.43 1.43-1.08 2.76-1.91 3.96zM14.34 14H9.66c-.09-.66-.16-1.32-.16-2 0-.68.07-1.35.16-2h4.68c.09.65.16 1.32.16 2 0 .68-.07 1.34-.16 2zm.25 5.56c.6-1.11 1.06-2.31 1.38-3.56h2.95c-.96 1.65-2.49 2.93-4.33 3.56z"/></svg>
                  博客
                </span>
              </div>
            </div>
          </div>

          <!-- Markdown 渲染内容 -->
          <div class="prose prose-sm md:prose-base dark:prose-invert max-w-none prose-headings:text-gray-900 dark:prose-headings:text-white prose-a:text-[#FF6B9D] prose-img:rounded-xl"
            v-html="renderedAbout">
          </div>
        </div>

        <!-- 空 -->
        <div v-else class="text-center py-16">
          <div class="text-5xl mb-4">&#x1F464;</div>
          <p class="text-gray-400 dark:text-gray-500 text-lg">暂无关于内容</p>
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
.prose :deep(pre) {
  background: #1e1e2e !important;
  color: #cdd6f4;
  border-radius: 0.75rem;
  padding: 1.25rem !important;
  overflow-x: auto;
  font-size: 0.875em;
  margin: 1.5rem 0;
}

.prose :deep(code) {
  font-size: 0.875em;
}

.prose :deep(p code) {
  background: rgba(255, 107, 157, 0.1);
  color: #FF6B9D;
  padding: 0.15em 0.4em;
  border-radius: 0.25rem;
}

.prose :deep(img) {
  border-radius: 0.75rem;
  margin: 1.5rem auto;
}

.prose :deep(blockquote) {
  border-left-color: #FF6B9D;
  background: rgba(255, 107, 157, 0.05);
  padding: 0.75rem 1.25rem;
  border-radius: 0 0.5rem 0.5rem 0;
}

.prose :deep(h2) {
  padding-bottom: 0.5rem;
  border-bottom: 2px solid rgba(255, 107, 157, 0.15);
  margin-top: 2rem;
}
</style>
