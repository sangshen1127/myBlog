<template>
  <div>
    <!-- 页面标题 -->
    <div class="flex items-center justify-between mb-6">
      <div>
        <h1 class="text-2xl font-bold text-gray-800 dark:text-gray-100">文章管理</h1>
        <p class="text-sm text-gray-400 mt-1">管理博客中的所有文章</p>
      </div>
      <router-link to="/admin/articles/new"
        class="inline-flex items-center gap-1.5 px-5 py-2.5 rounded-pill bg-primary text-white text-sm font-medium hover:bg-primary-light transition-colors">
        <span>＋</span>
        写新文章
      </router-link>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="card-anime p-8">
      <div v-for="i in 5" :key="i" class="animate-pulse flex items-center gap-4 py-3 border-b last:border-b-0 dark:border-gray-700">
        <div class="flex-1 space-y-2">
          <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded w-3/4"></div>
          <div class="h-3 bg-gray-200 dark:bg-gray-700 rounded w-1/4"></div>
        </div>
        <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded w-16"></div>
        <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded w-20"></div>
        <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded w-24"></div>
      </div>
    </div>

    <!-- 错误状态 -->
    <div v-else-if="error" class="card-anime p-8 text-center">
      <p class="text-gray-400 text-4xl mb-3">😵</p>
      <p class="text-red-500 mb-3">{{ error }}</p>
      <button @click="fetchArticles" class="px-5 py-2 rounded-pill bg-primary text-white text-sm hover:bg-primary-light transition-colors">
        重新加载
      </button>
    </div>

    <!-- 空状态 -->
    <div v-else-if="articles.length === 0" class="card-anime p-12 text-center">
      <p class="text-gray-300 dark:text-gray-600 text-5xl mb-4">📝</p>
      <p class="text-gray-500 dark:text-gray-400 mb-2">还没有文章</p>
      <p class="text-sm text-gray-400 dark:text-gray-500 mb-4">点击上方按钮创建你的第一篇文章吧！</p>
      <router-link to="/admin/articles/new"
        class="inline-flex px-5 py-2 rounded-pill bg-primary text-white text-sm hover:bg-primary-light transition-colors">
        开始写文章
      </router-link>
    </div>

    <!-- 表格 -->
    <div v-else class="card-anime overflow-hidden">
      <div class="overflow-x-auto">
        <table class="w-full text-sm">
          <thead>
            <tr class="bg-gray-50 dark:bg-gray-800/50 border-b dark:border-gray-700">
              <th class="text-left px-4 py-3 font-medium text-gray-500 dark:text-gray-400">标题</th>
              <th class="text-center px-4 py-3 font-medium text-gray-500 dark:text-gray-400 w-20">状态</th>
              <th class="text-left px-4 py-3 font-medium text-gray-500 dark:text-gray-400 w-40">标签</th>
              <th class="text-center px-4 py-3 font-medium text-gray-500 dark:text-gray-400 w-16">阅读</th>
              <th class="text-left px-4 py-3 font-medium text-gray-500 dark:text-gray-400 w-28">日期</th>
              <th class="text-center px-4 py-3 font-medium text-gray-500 dark:text-gray-400 w-28">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="article in articles" :key="article.id"
              class="border-b last:border-b-0 dark:border-gray-700 hover:bg-pink-50/30 dark:hover:bg-gray-700/30 transition-colors">
              <td class="px-4 py-3">
                <p class="font-medium text-gray-800 dark:text-gray-100 truncate max-w-xs">{{ article.title }}</p>
              </td>
              <td class="px-4 py-3 text-center">
                <span v-if="article.status === 'published' || article.published"
                  class="inline-block px-2 py-0.5 rounded-pill text-xs bg-green-50 dark:bg-green-900/20 text-green-600 dark:text-green-400">
                  已发布
                </span>
                <span v-else
                  class="inline-block px-2 py-0.5 rounded-pill text-xs bg-yellow-50 dark:bg-yellow-900/20 text-yellow-600 dark:text-yellow-400">
                  草稿
                </span>
              </td>
              <td class="px-4 py-3">
                <div class="flex flex-wrap gap-1">
                  <span v-for="tag in (article.tags || [])" :key="tag"
                    class="inline-block px-2 py-0.5 rounded-tag text-xs bg-pink-50 dark:bg-pink-900/20 text-primary">
                    {{ typeof tag === 'object' ? tag.name : tag }}
                  </span>
                  <span v-if="!article.tags || article.tags.length === 0" class="text-gray-400 text-xs">-</span>
                </div>
              </td>
              <td class="px-4 py-3 text-center text-gray-500 dark:text-gray-400 text-xs">
                {{ article.viewCount || article.views || 0 }}
              </td>
              <td class="px-4 py-3 text-gray-500 dark:text-gray-400 text-xs">
                {{ formatDate(article.createdAt || article.created_at) }}
              </td>
              <td class="px-4 py-3">
                <div class="flex items-center justify-center gap-2">
                  <router-link :to="`/admin/articles/${article.id}/edit`"
                    class="px-3 py-1.5 rounded-pill text-xs bg-primary/10 text-primary hover:bg-primary/20 transition-colors">
                    编辑
                  </router-link>
                  <button @click="handleDelete(article)"
                    class="px-3 py-1.5 rounded-pill text-xs bg-red-50 dark:bg-red-900/20 text-red-500 hover:bg-red-100 dark:hover:bg-red-900/40 transition-colors">
                    删除
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- 分页 -->
      <div v-if="totalPages > 1" class="flex items-center justify-between px-4 py-3 border-t dark:border-gray-700 bg-gray-50/50 dark:bg-gray-800/30">
        <p class="text-xs text-gray-400">
          共 {{ total }} 篇，第 {{ currentPage }} / {{ totalPages }} 页
        </p>
        <div class="flex items-center gap-1">
          <button @click="goPage(1)" :disabled="currentPage <= 1"
            class="px-2.5 py-1 rounded text-xs transition-colors"
            :class="currentPage <= 1 ? 'text-gray-300 dark:text-gray-600 cursor-not-allowed' : 'text-gray-500 dark:text-gray-400 hover:bg-pink-50 dark:hover:bg-gray-700'">
            首页
          </button>
          <button @click="goPage(currentPage - 1)" :disabled="currentPage <= 1"
            class="px-2.5 py-1 rounded text-xs transition-colors"
            :class="currentPage <= 1 ? 'text-gray-300 dark:text-gray-600 cursor-not-allowed' : 'text-gray-500 dark:text-gray-400 hover:bg-pink-50 dark:hover:bg-gray-700'">
            上一页
          </button>
          <span v-for="p in visiblePages" :key="p">
            <button @click="goPage(p)"
              class="px-2.5 py-1 rounded text-xs transition-colors"
              :class="p === currentPage ? 'bg-primary text-white' : 'text-gray-500 dark:text-gray-400 hover:bg-pink-50 dark:hover:bg-gray-700'">
              {{ p }}
            </button>
          </span>
          <button @click="goPage(currentPage + 1)" :disabled="currentPage >= totalPages"
            class="px-2.5 py-1 rounded text-xs transition-colors"
            :class="currentPage >= totalPages ? 'text-gray-300 dark:text-gray-600 cursor-not-allowed' : 'text-gray-500 dark:text-gray-400 hover:bg-pink-50 dark:hover:bg-gray-700'">
            下一页
          </button>
          <button @click="goPage(totalPages)" :disabled="currentPage >= totalPages"
            class="px-2.5 py-1 rounded text-xs transition-colors"
            :class="currentPage >= totalPages ? 'text-gray-300 dark:text-gray-600 cursor-not-allowed' : 'text-gray-500 dark:text-gray-400 hover:bg-pink-50 dark:hover:bg-gray-700'">
            末页
          </button>
        </div>
      </div>
    </div>

    <!-- 删除确认弹窗 -->
    <Teleport to="body">
      <div v-if="deleteTarget" class="fixed inset-0 z-50 flex items-center justify-center bg-black/40" @click.self="deleteTarget = null">
        <div class="card-anime w-full max-w-sm mx-4 p-6">
          <p class="text-lg font-bold text-gray-800 dark:text-gray-100 mb-2">确认删除</p>
          <p class="text-sm text-gray-500 dark:text-gray-400 mb-1">确定要删除文章</p>
          <p class="text-sm font-medium text-gray-700 dark:text-gray-200 mb-4">「{{ deleteTarget.title }}」吗？</p>
          <p class="text-xs text-red-400 mb-5">此操作不可撤销。</p>
          <div class="flex items-center justify-end gap-3">
            <button @click="deleteTarget = null"
              class="px-4 py-2 rounded-pill text-sm text-gray-500 dark:text-gray-400 hover:bg-gray-100 dark:hover:bg-gray-700 transition-colors">
              取消
            </button>
            <button @click="confirmDelete"
              class="px-4 py-2 rounded-pill text-sm bg-red-500 text-white hover:bg-red-600 transition-colors"
              :disabled="deleting">
              {{ deleting ? '删除中...' : '确认删除' }}
            </button>
          </div>
        </div>
      </div>
    </Teleport>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getAdminArticles, deleteArticle } from '../../api/article'

const router = useRouter()

const articles = ref([])
const loading = ref(true)
const error = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const deleteTarget = ref(null)
const deleting = ref(false)

const totalPages = computed(() => Math.max(1, Math.ceil(total.value / pageSize.value)))

const visiblePages = computed(() => {
  const pages = []
  const start = Math.max(1, currentPage.value - 2)
  const end = Math.min(totalPages.value, currentPage.value + 2)
  for (let i = start; i <= end; i++) {
    pages.push(i)
  }
  return pages
})

function formatDate(dateStr) {
  if (!dateStr) return '-'
  try {
    const d = new Date(dateStr)
    return d.toLocaleDateString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit' })
  } catch {
    return dateStr
  }
}

async function fetchArticles() {
  loading.value = true
  error.value = ''

  try {
    const res = await getAdminArticles({ page: currentPage.value, pageSize: pageSize.value })
    const data = res.data.data || res.data
    if (Array.isArray(data)) {
      articles.value = data
      total.value = data.length
    } else {
      articles.value = data.list || data.records || []
      total.value = data.total || data.count || articles.value.length
    }
  } catch (err) {
    error.value = '加载文章列表失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

function goPage(page) {
  if (page < 1 || page > totalPages.value) return
  currentPage.value = page
  fetchArticles()
}

function handleDelete(article) {
  deleteTarget.value = article
}

async function confirmDelete() {
  if (!deleteTarget.value) return
  deleting.value = true
  try {
    await deleteArticle(deleteTarget.value.id)
    articles.value = articles.value.filter(a => a.id !== deleteTarget.value.id)
    total.value = Math.max(0, total.value - 1)
    if (articles.value.length === 0 && currentPage.value > 1) {
      currentPage.value--
      await fetchArticles()
    }
  } catch (err) {
    // Error toast would go here
  } finally {
    deleting.value = false
    deleteTarget.value = null
  }
}

onMounted(fetchArticles)
</script>
