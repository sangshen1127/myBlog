<template>
  <div>
    <!-- 页面标题 -->
    <div class="mb-6">
      <h1 class="text-2xl font-bold text-gray-800 dark:text-gray-100">评论管理</h1>
      <p class="text-sm text-gray-400 mt-1">审核和管理博客中的所有评论</p>
    </div>

    <!-- 错误状态 -->
    <div v-if="error" class="card-anime p-8 text-center">
      <p class="text-gray-400 text-4xl mb-3">😵</p>
      <p class="text-red-500 mb-3">{{ error }}</p>
      <button @click="fetchComments" class="px-5 py-2 rounded-pill bg-primary text-white text-sm hover:bg-primary-light transition-colors">
        重新加载
      </button>
    </div>

    <!-- 加载状态 -->
    <div v-else-if="loading" class="card-anime p-6">
      <div v-for="i in 4" :key="i" class="animate-pulse flex items-center gap-4 py-3 border-b last:border-b-0 dark:border-gray-700">
        <div class="flex-1 space-y-2">
          <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded w-1/3"></div>
          <div class="h-3 bg-gray-200 dark:bg-gray-700 rounded w-1/2"></div>
        </div>
        <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded w-16"></div>
        <div class="h-6 bg-gray-200 dark:bg-gray-700 rounded w-20"></div>
        <div class="h-6 bg-gray-200 dark:bg-gray-700 rounded w-16"></div>
      </div>
    </div>

    <!-- 空状态 -->
    <div v-else-if="comments.length === 0" class="card-anime p-12 text-center">
      <p class="text-gray-300 dark:text-gray-600 text-5xl mb-4">💬</p>
      <p class="text-gray-500 dark:text-gray-400 mb-2">还没有任何评论</p>
      <p class="text-sm text-gray-400 dark:text-gray-500">当有读者评论文章时，会显示在这里。</p>
    </div>

    <!-- 表格 -->
    <div v-else class="card-anime overflow-hidden">
      <div class="overflow-x-auto">
        <table class="w-full text-sm">
          <thead>
            <tr class="bg-gray-50 dark:bg-gray-800/50 border-b dark:border-gray-700">
              <th class="text-left px-4 py-3 font-medium text-gray-500 dark:text-gray-400">文章</th>
              <th class="text-left px-4 py-3 font-medium text-gray-500 dark:text-gray-400 w-28">作者</th>
              <th class="text-left px-4 py-3 font-medium text-gray-500 dark:text-gray-400">内容</th>
              <th class="text-center px-4 py-3 font-medium text-gray-500 dark:text-gray-400 w-20">状态</th>
              <th class="text-left px-4 py-3 font-medium text-gray-500 dark:text-gray-400 w-24">日期</th>
              <th class="text-center px-4 py-3 font-medium text-gray-500 dark:text-gray-400 w-28">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="comment in comments" :key="comment.id"
              class="border-b last:border-b-0 dark:border-gray-700 hover:bg-pink-50/30 dark:hover:bg-gray-700/30 transition-colors"
              :class="{ 'bg-yellow-50/30 dark:bg-yellow-900/5': comment.status === 'pending' || comment.approved === false }">
              <td class="px-4 py-3">
                <p class="text-gray-800 dark:text-gray-100 truncate max-w-[160px] text-xs">
                  {{ comment.articleTitle || comment.article?.title || '-' }}
                </p>
              </td>
              <td class="px-4 py-3">
                <p class="text-gray-800 dark:text-gray-100 text-xs font-medium">{{ comment.author || comment.nickname || '匿名' }}</p>
              </td>
              <td class="px-4 py-3">
                <p class="text-gray-500 dark:text-gray-400 text-xs truncate max-w-[240px]">
                  {{ comment.content }}
                </p>
              </td>
              <td class="px-4 py-3 text-center">
                <span v-if="comment.status === 'approved' || comment.approved"
                  class="inline-block px-2 py-0.5 rounded-pill text-xs bg-green-50 dark:bg-green-900/20 text-green-600 dark:text-green-400">
                  已通过
                </span>
                <span v-else
                  class="inline-block px-2 py-0.5 rounded-pill text-xs bg-yellow-50 dark:bg-yellow-900/20 text-yellow-600 dark:text-yellow-400">
                  待审核
                </span>
              </td>
              <td class="px-4 py-3 text-gray-500 dark:text-gray-400 text-xs">
                {{ formatDate(comment.createdAt || comment.created_at) }}
              </td>
              <td class="px-4 py-3">
                <div class="flex items-center justify-center gap-2">
                  <button v-if="comment.status !== 'approved' && !comment.approved"
                    @click="handleApprove(comment)"
                    :disabled="comment._approving"
                    class="px-3 py-1.5 rounded-pill text-xs bg-green-50 dark:bg-green-900/20 text-green-600 dark:text-green-400 hover:bg-green-100 dark:hover:bg-green-900/40 transition-colors"
                  >
                    {{ comment._approving ? '...' : '通过' }}
                  </button>
                  <button @click="handleDelete(comment)"
                    class="px-3 py-1.5 rounded-pill text-xs bg-red-50 dark:bg-red-900/20 text-red-500 hover:bg-red-100 dark:hover:bg-red-900/40 transition-colors">
                    删除
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- 删除确认弹窗 -->
    <Teleport to="body">
      <div v-if="deleteTarget" class="fixed inset-0 z-50 flex items-center justify-center bg-black/40" @click.self="deleteTarget = null">
        <div class="card-anime w-full max-w-sm mx-4 p-6">
          <p class="text-lg font-bold text-gray-800 dark:text-gray-100 mb-2">确认删除</p>
          <p class="text-sm text-gray-500 dark:text-gray-400 mb-4">
            确定要删除「{{ deleteTarget.author || deleteTarget.nickname || '匿名' }}」的评论吗？<br>
            <span class="text-xs text-gray-400">{{ deleteTarget.content?.slice(0, 60) }}{{ deleteTarget.content?.length > 60 ? '...' : '' }}</span>
          </p>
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
import { ref, onMounted } from 'vue'
import { getAdminComments, approveComment, deleteComment } from '../../api/comment'

const comments = ref([])
const loading = ref(true)
const error = ref('')
const deleteTarget = ref(null)
const deleting = ref(false)

function formatDate(dateStr) {
  if (!dateStr) return '-'
  try {
    const d = new Date(dateStr)
    return d.toLocaleDateString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit' })
  } catch {
    return dateStr
  }
}

async function fetchComments() {
  loading.value = true
  error.value = ''

  try {
    const res = await getAdminComments()
    const data = res.data.data || res.data
    comments.value = Array.isArray(data) ? data : []
  } catch (err) {
    error.value = '加载评论列表失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

async function handleApprove(comment) {
  comment._approving = true
  try {
    await approveComment(comment.id)
    comment.status = 'approved'
    comment.approved = true
  } catch (err) {
    // Error handling
  } finally {
    comment._approving = false
  }
}

function handleDelete(comment) {
  deleteTarget.value = comment
}

async function confirmDelete() {
  if (!deleteTarget.value) return
  deleting.value = true
  try {
    await deleteComment(deleteTarget.value.id)
    comments.value = comments.value.filter(c => c.id !== deleteTarget.value.id)
  } catch (err) {
    // Error handling
  } finally {
    deleting.value = false
    deleteTarget.value = null
  }
}

onMounted(fetchComments)
</script>
