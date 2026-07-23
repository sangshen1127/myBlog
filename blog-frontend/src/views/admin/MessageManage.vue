<template>
  <div>
    <div class="mb-6">
      <h1 class="text-2xl font-bold text-gray-800 dark:text-gray-100">留言管理</h1>
      <p class="text-sm text-gray-400 mt-1">审核和管理弹幕留言</p>
    </div>

    <!-- 加载 -->
    <div v-if="loading" class="card-anime p-6">
      <div v-for="i in 4" :key="i" class="animate-pulse flex items-center gap-4 py-3 border-b last:border-b-0 dark:border-gray-700">
        <div class="flex-1 space-y-2">
          <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded w-1/3"></div>
          <div class="h-3 bg-gray-200 dark:bg-gray-700 rounded w-1/2"></div>
        </div>
        <div class="h-6 bg-gray-200 dark:bg-gray-700 rounded w-16"></div>
        <div class="h-6 bg-gray-200 dark:bg-gray-700 rounded w-16"></div>
      </div>
    </div>

    <!-- 错误 -->
    <div v-else-if="error" class="card-anime p-8 text-center">
      <p class="text-red-500 mb-3">{{ error }}</p>
      <button @click="fetchMessages" class="px-5 py-2 rounded-pill bg-primary text-white text-sm hover:bg-primary-light transition-colors">重新加载</button>
    </div>

    <!-- 空 -->
    <div v-else-if="messages.length === 0" class="card-anime p-12 text-center">
      <p class="text-gray-300 dark:text-gray-600 text-5xl mb-4">💭</p>
      <p class="text-gray-500 dark:text-gray-400 mb-2">还没有任何留言</p>
    </div>

    <!-- 表格 -->
    <div v-else class="card-anime overflow-hidden">
      <div class="overflow-x-auto">
        <table class="w-full text-sm">
          <thead>
            <tr class="bg-gray-50 dark:bg-gray-800/50 border-b dark:border-gray-700">
              <th class="text-left px-4 py-3 font-medium text-gray-500 dark:text-gray-400">昵称</th>
              <th class="text-left px-4 py-3 font-medium text-gray-500 dark:text-gray-400">内容</th>
              <th class="text-center px-4 py-3 font-medium text-gray-500 dark:text-gray-400 w-20">状态</th>
              <th class="text-left px-4 py-3 font-medium text-gray-500 dark:text-gray-400 w-24">日期</th>
              <th class="text-center px-4 py-3 font-medium text-gray-500 dark:text-gray-400 w-28">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="msg in messages" :key="msg.id"
              class="border-b last:border-b-0 dark:border-gray-700 hover:bg-pink-50/30 dark:hover:bg-gray-700/30 transition-colors"
              :class="{ 'bg-yellow-50/30 dark:bg-yellow-900/5': !msg.isApproved }">
              <td class="px-4 py-3 text-gray-800 dark:text-gray-100 text-xs font-medium">{{ msg.nickname }}</td>
              <td class="px-4 py-3 text-gray-500 dark:text-gray-400 text-xs truncate max-w-[300px]">{{ msg.content }}</td>
              <td class="px-4 py-3 text-center">
                <span v-if="msg.isApproved" class="inline-block px-2 py-0.5 rounded-pill text-xs bg-green-50 dark:bg-green-900/20 text-green-600 dark:text-green-400">已通过</span>
                <span v-else class="inline-block px-2 py-0.5 rounded-pill text-xs bg-yellow-50 dark:bg-yellow-900/20 text-yellow-600 dark:text-yellow-400">待审核</span>
              </td>
              <td class="px-4 py-3 text-gray-500 dark:text-gray-400 text-xs">{{ formatDate(msg.createTime) }}</td>
              <td class="px-4 py-3">
                <div class="flex items-center justify-center gap-2">
                  <button v-if="!msg.isApproved" @click="handleApprove(msg)"
                    class="px-3 py-1.5 rounded-pill text-xs bg-primary/10 text-primary hover:bg-primary/20 transition-colors">通过</button>
                  <button @click="handleDelete(msg)"
                    class="px-3 py-1.5 rounded-pill text-xs bg-red-50 dark:bg-red-900/20 text-red-500 dark:text-red-400 hover:bg-red-100 dark:hover:bg-red-900/30 transition-colors">删除</button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAdminMessages, approveMessage, deleteMessage } from '../../api/message'

const messages = ref([])
const loading = ref(true)
const error = ref('')

function formatDate(dateStr) {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleDateString('zh-CN', { month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })
}

async function fetchMessages() {
  loading.value = true
  error.value = ''
  try {
    const res = await getAdminMessages()
    const body = res.data || res
    messages.value = body.data || body || []
  } catch (err) {
    error.value = '加载留言失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

async function handleApprove(msg) {
  try {
    await approveMessage(msg.id)
    msg.isApproved = 1
  } catch (_) {
    alert('操作失败')
  }
}

async function handleDelete(msg) {
  if (!confirm('确定要删除这条留言吗？')) return
  try {
    await deleteMessage(msg.id)
    messages.value = messages.value.filter(m => m.id !== msg.id)
  } catch (_) {
    alert('删除失败')
  }
}

onMounted(fetchMessages)
</script>
