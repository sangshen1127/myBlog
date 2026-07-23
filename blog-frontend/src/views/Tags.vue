<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAppStore } from '../stores/app'
import BlogHeader from '../components/layout/BlogHeader.vue'
import BlogFooter from '../components/layout/BlogFooter.vue'
import BlogSidebar from '../components/layout/BlogSidebar.vue'
import { getArticles } from '../api/article'

const router = useRouter()
const appStore = useAppStore()

const tags = ref([])
const loading = ref(true)
const error = ref(null)

const tagColors = [
  'bg-pink-100 text-pink-700 dark:bg-pink-900/30 dark:text-pink-300',
  'bg-blue-100 text-blue-700 dark:bg-blue-900/30 dark:text-blue-300',
  'bg-green-100 text-green-700 dark:bg-green-900/30 dark:text-green-300',
  'bg-purple-100 text-purple-700 dark:bg-purple-900/30 dark:text-purple-300',
  'bg-yellow-100 text-yellow-700 dark:bg-yellow-900/30 dark:text-yellow-300',
  'bg-red-100 text-red-700 dark:bg-red-900/30 dark:text-red-300',
  'bg-indigo-100 text-indigo-700 dark:bg-indigo-900/30 dark:text-indigo-300',
  'bg-teal-100 text-teal-700 dark:bg-teal-900/30 dark:text-teal-300',
  'bg-orange-100 text-orange-700 dark:bg-orange-900/30 dark:text-orange-300',
  'bg-cyan-100 text-cyan-700 dark:bg-cyan-900/30 dark:text-cyan-300',
]

async function fetchTags() {
  loading.value = true
  error.value = null
  try {
    const res = await getArticles({ page: 1, pageSize: 999 })
    const data = res.data || res
    const articles = data.list || data.records || data.data || []

    const tagMap = {}
    articles.forEach(article => {
      ;(article.tags || []).forEach(tag => {
        if (tagMap[tag]) {
          tagMap[tag].count++
        } else {
          tagMap[tag] = { name: tag, count: 1 }
        }
      })
    })

    tags.value = Object.values(tagMap).sort((a, b) => b.count - a.count)
  } catch (err) {
    error.value = err.response?.data?.message || err.message || '标签加载失败'
  } finally {
    loading.value = false
  }
}

function getTagColor(index) {
  return tagColors[index % tagColors.length]
}

function getTagSize(count) {
  if (count >= 10) return 'text-lg px-5 py-2.5'
  if (count >= 5) return 'text-base px-4 py-2'
  return 'text-sm px-3 py-1.5'
}

function navigateToTag(tagName) {
  router.push({ path: '/', query: { tag: tagName } })
}

onMounted(fetchTags)
</script>

<template>
  <BlogHeader />

  <div class="max-w-6xl mx-auto px-4 py-8">
    <div class="flex flex-col lg:flex-row gap-8">

      <!-- 主内容 -->
      <main class="flex-1 min-w-0">
        <div class="mb-8">
          <h1 class="text-3xl font-bold text-gray-900 dark:text-white mb-2">标签</h1>
          <p class="text-gray-500 dark:text-gray-400">按主题浏览文章</p>
        </div>

        <!-- 加载状态 -->
        <div v-if="loading" class="flex flex-wrap gap-3">
          <div v-for="n in 12" :key="n"
            class="animate-pulse h-10 w-24 bg-gray-200 dark:bg-gray-700 rounded-full"></div>
        </div>

        <!-- 错误状态 -->
        <div v-else-if="error" class="text-center py-16">
          <p class="text-red-500 dark:text-red-400 mb-4">{{ error }}</p>
          <button @click="fetchTags"
            class="px-6 py-2.5 bg-[#FF6B9D] text-white rounded-lg hover:bg-[#e55a8a] transition-colors">
            重试
          </button>
        </div>

        <!-- 空状态 -->
        <div v-else-if="tags.length === 0" class="text-center py-16">
          <div class="text-5xl mb-4">&#x1F3F7;</div>
          <p class="text-gray-400 dark:text-gray-500 text-lg">暂无标签</p>
        </div>

        <!-- 标签云 -->
        <div v-else class="flex flex-wrap gap-3 justify-center">
          <button v-for="(tag, index) in tags" :key="tag.name"
            @click="navigateToTag(tag.name)"
            :class="[
              'rounded-full font-medium transition-all duration-300 hover:scale-110 hover:shadow-lg cursor-pointer border-0',
              getTagColor(index),
              getTagSize(tag.count)
            ]">
            {{ tag.name }}
            <span class="ml-1.5 opacity-70 text-xs">({{ tag.count }})</span>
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
