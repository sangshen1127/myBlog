<template>
  <div>
    <!-- 页面标题 -->
    <div class="mb-6">
      <h1 class="text-2xl font-bold text-gray-800 dark:text-gray-100">番剧管理</h1>
      <p class="text-sm text-gray-400 mt-1">记录和整理你看过的番剧</p>
    </div>

    <!-- 表单卡片 -->
    <div class="card-anime p-5 mb-6">
      <h2 class="text-sm font-bold text-gray-700 dark:text-gray-200 mb-4">
        {{ editingAnime ? '编辑番剧' : '添加番剧' }}
      </h2>

      <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
        <!-- 标题 -->
        <div>
          <label class="block text-xs font-medium text-gray-500 dark:text-gray-400 mb-1">番剧名称 *</label>
          <input
            v-model="form.title"
            type="text"
            placeholder="输入番剧名称"
            class="w-full px-3 py-2 rounded-pill border border-gray-200 dark:border-gray-600 bg-white dark:bg-card-dark text-gray-800 dark:text-gray-100 focus:outline-none focus:ring-2 focus:ring-primary focus:border-transparent text-sm"
          />
          <p v-if="formErrors.title" class="text-red-400 text-xs mt-1">{{ formErrors.title }}</p>
        </div>

        <!-- 封面链接 -->
        <div>
          <label class="block text-xs font-medium text-gray-500 dark:text-gray-400 mb-1">封面图片 URL</label>
          <input
            v-model="form.cover"
            type="url"
            placeholder="例如：https://example.com/cover.jpg"
            class="w-full px-3 py-2 rounded-pill border border-gray-200 dark:border-gray-600 bg-white dark:bg-card-dark text-gray-800 dark:text-gray-100 focus:outline-none focus:ring-2 focus:ring-primary focus:border-transparent text-sm"
          />
        </div>

        <!-- 评分 -->
        <div>
          <label class="block text-xs font-medium text-gray-500 dark:text-gray-400 mb-1">
            评分：{{ form.rating }}
          </label>
          <div class="flex items-center gap-3">
            <input
              v-model.number="form.rating"
              type="range"
              min="0"
              max="10"
              step="0.5"
              class="flex-1 accent-primary h-2 rounded-full appearance-none bg-gray-200 dark:bg-gray-600"
            />
            <div class="flex items-center gap-1 text-sm min-w-[60px]">
              <span v-for="star in starDisplay" :key="star" class="text-sm">{{ star }}</span>
            </div>
          </div>
        </div>

        <!-- 状态 -->
        <div>
          <label class="block text-xs font-medium text-gray-500 dark:text-gray-400 mb-1">观看状态</label>
          <select
            v-model="form.status"
            class="w-full px-3 py-2 rounded-pill border border-gray-200 dark:border-gray-600 bg-white dark:bg-card-dark text-gray-800 dark:text-gray-100 focus:outline-none focus:ring-2 focus:ring-primary focus:border-transparent text-sm"
          >
            <option value="watching">在看</option>
            <option value="completed">已看完</option>
            <option value="on_hold">搁置</option>
            <option value="dropped">弃番</option>
            <option value="plan_to_watch">想看</option>
          </select>
        </div>
      </div>

      <!-- 短评 -->
      <div class="mt-4">
        <label class="block text-xs font-medium text-gray-500 dark:text-gray-400 mb-1">短评</label>
        <textarea
          v-model="form.comment"
          rows="2"
          placeholder="写一段短评（可选）"
          class="w-full px-3 py-2 rounded-card border border-gray-200 dark:border-gray-600 bg-white dark:bg-card-dark text-gray-800 dark:text-gray-100 focus:outline-none focus:ring-2 focus:ring-primary focus:border-transparent text-sm resize-none"
        ></textarea>
      </div>

      <!-- 封面预览 -->
      <div v-if="form.cover" class="mt-3">
        <img :src="form.cover" alt="封面预览" class="h-24 rounded-lg object-cover border dark:border-gray-700"
          @error="coverPreviewError = true" @load="coverPreviewError = false" />
        <p v-if="coverPreviewError" class="text-red-400 text-xs mt-1">封面图片加载失败</p>
      </div>

      <!-- 表单操作 -->
      <div class="flex items-center justify-end gap-3 mt-4 pt-4 border-t dark:border-gray-700">
        <button v-if="editingAnime" @click="cancelEdit"
          class="px-4 py-2 rounded-pill text-sm text-gray-500 dark:text-gray-400 hover:bg-gray-100 dark:hover:bg-gray-700 transition-colors">
          取消编辑
        </button>
        <button @click="handleSubmit"
          :disabled="submitting"
          class="px-5 py-2 rounded-pill text-sm font-medium text-white transition-all"
          :class="submitting ? 'bg-primary/60 cursor-not-allowed' : 'bg-primary hover:bg-primary-light active:scale-[0.98]'">
          <span v-if="submitting">保存中...</span>
          <span v-else>{{ editingAnime ? '保存修改' : '添加番剧' }}</span>
        </button>
      </div>
    </div>

    <!-- 列表部分 -->
    <div>
      <!-- 加载中 -->
      <div v-if="loading" class="card-anime p-6">
        <div v-for="i in 3" :key="i" class="animate-pulse flex items-center gap-4 py-3 border-b last:border-b-0 dark:border-gray-700">
          <div class="w-12 h-16 bg-gray-200 dark:bg-gray-700 rounded"></div>
          <div class="flex-1 space-y-2">
            <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded w-1/3"></div>
            <div class="h-3 bg-gray-200 dark:bg-gray-700 rounded w-1/4"></div>
          </div>
          <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded w-12"></div>
          <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded w-16"></div>
        </div>
      </div>

      <!-- 错误 -->
      <div v-else-if="listError" class="card-anime p-8 text-center">
        <p class="text-red-500 mb-3">{{ listError }}</p>
        <button @click="fetchList" class="px-5 py-2 rounded-pill bg-primary text-white text-sm hover:bg-primary-light transition-colors">
          重新加载
        </button>
      </div>

      <!-- 空 -->
      <div v-else-if="list.length === 0" class="card-anime p-12 text-center">
        <p class="text-gray-300 dark:text-gray-600 text-5xl mb-4">🎬</p>
        <p class="text-gray-500 dark:text-gray-400 mb-2">还没有添加番剧</p>
        <p class="text-sm text-gray-400 dark:text-gray-500">使用上方的表单添加你的第一部番剧吧！</p>
      </div>

      <!-- 表格 -->
      <div v-else class="card-anime overflow-hidden">
        <div class="overflow-x-auto">
          <table class="w-full text-sm">
            <thead>
              <tr class="bg-gray-50 dark:bg-gray-800/50 border-b dark:border-gray-700">
                <th class="text-left px-4 py-3 font-medium text-gray-500 dark:text-gray-400 w-16">封面</th>
                <th class="text-left px-4 py-3 font-medium text-gray-500 dark:text-gray-400">名称</th>
                <th class="text-center px-4 py-3 font-medium text-gray-500 dark:text-gray-400 w-16">评分</th>
                <th class="text-center px-4 py-3 font-medium text-gray-500 dark:text-gray-400 w-20">状态</th>
                <th class="text-left px-4 py-3 font-medium text-gray-500 dark:text-gray-400 w-28">操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in list" :key="item.id"
                class="border-b last:border-b-0 dark:border-gray-700 hover:bg-pink-50/30 dark:hover:bg-gray-700/30 transition-colors">
                <td class="px-4 py-2">
                  <img v-if="item.cover" :src="item.cover" alt="封面"
                    class="w-10 h-14 rounded object-cover bg-gray-100 dark:bg-gray-800"
                    @error="$event.target.style.display = 'none'" />
                  <div v-else class="w-10 h-14 rounded bg-gray-200 dark:bg-gray-700 flex items-center justify-center text-xs text-gray-400">
                    无
                  </div>
                </td>
                <td class="px-4 py-2">
                  <p class="font-medium text-gray-800 dark:text-gray-100 text-sm">{{ item.title }}</p>
                  <p v-if="item.comment" class="text-xs text-gray-400 truncate max-w-[200px]">{{ item.comment }}</p>
                </td>
                <td class="px-4 py-2 text-center">
                  <span class="text-sm font-bold"
                    :class="(item.rating || 0) >= 7 ? 'text-primary' : (item.rating || 0) >= 4 ? 'text-yellow-500' : 'text-gray-400'">
                    {{ item.rating ?? '-' }}
                  </span>
                </td>
                <td class="px-4 py-2 text-center">
                  <span class="inline-block px-2 py-0.5 rounded-pill text-xs"
                    :class="statusClass(item.status)">
                    {{ statusLabel(item.status) }}
                  </span>
                </td>
                <td class="px-4 py-2">
                  <div class="flex items-center gap-2">
                    <button @click="handleEdit(item)"
                      class="px-3 py-1.5 rounded-pill text-xs bg-primary/10 text-primary hover:bg-primary/20 transition-colors">
                      编辑
                    </button>
                    <button @click="handleDelete(item)"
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
    </div>

    <!-- 删除确认弹窗 -->
    <Teleport to="body">
      <div v-if="deleteTarget" class="fixed inset-0 z-50 flex items-center justify-center bg-black/40" @click.self="deleteTarget = null">
        <div class="card-anime w-full max-w-sm mx-4 p-6">
          <p class="text-lg font-bold text-gray-800 dark:text-gray-100 mb-4">确认删除</p>
          <p class="text-sm text-gray-500 dark:text-gray-400 mb-4">确定要删除「{{ deleteTarget.title }}」吗？此操作不可撤销。</p>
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
import { getAnimeList, createAnime, updateAnime, deleteAnime } from '../../api/anime'

const loading = ref(true)
const listError = ref('')
const submitting = ref(false)
const deleting = ref(false)
const deleteTarget = ref(null)
const editingAnime = ref(null)
const coverPreviewError = ref(false)

const list = ref([])

const defaultForm = () => ({
  title: '',
  cover: '',
  rating: 7,
  comment: '',
  status: 'watching'
})

const form = ref(defaultForm())
const formErrors = ref({ title: '' })

const starDisplay = computed(() => {
  const r = form.value.rating
  if (r >= 9) return ['⭐', '⭐', '⭐', '⭐', '⭐']
  if (r >= 7) return ['⭐', '⭐', '⭐', '⭐']
  if (r >= 5) return ['⭐', '⭐', '⭐']
  if (r >= 3) return ['⭐', '⭐']
  return ['⭐']
})

function statusClass(status) {
  const map = {
    watching: 'bg-blue-50 dark:bg-blue-900/20 text-blue-600 dark:text-blue-400',
    completed: 'bg-green-50 dark:bg-green-900/20 text-green-600 dark:text-green-400',
    on_hold: 'bg-yellow-50 dark:bg-yellow-900/20 text-yellow-600 dark:text-yellow-400',
    dropped: 'bg-gray-100 dark:bg-gray-700 text-gray-500 dark:text-gray-400',
    plan_to_watch: 'bg-purple-50 dark:bg-purple-900/20 text-purple-600 dark:text-purple-400'
  }
  return map[status] || 'bg-gray-100 dark:bg-gray-700 text-gray-500'
}

function statusLabel(status) {
  const map = {
    watching: '在看',
    completed: '已看完',
    on_hold: '搁置',
    dropped: '弃番',
    plan_to_watch: '想看'
  }
  return map[status] || status || '未知'
}

function cancelEdit() {
  editingAnime.value = null
  form.value = defaultForm()
  formErrors.value = { title: '' }
}

async function fetchList() {
  loading.value = true
  listError.value = ''

  try {
    const res = await getAnimeList()
    const data = res.data.data || res.data
    list.value = Array.isArray(data) ? data : []
  } catch (err) {
    listError.value = '加载番剧列表失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

function handleEdit(item) {
  editingAnime.value = item
  form.value = {
    title: item.title || '',
    cover: item.cover || '',
    rating: item.rating ?? 7,
    comment: item.comment || '',
    status: item.status || 'watching'
  }
  formErrors.value = { title: '' }
  coverPreviewError.value = false
}

async function handleSubmit() {
  formErrors.value = { title: '' }

  if (!form.value.title.trim()) {
    formErrors.value.title = '请输入番剧名称'
    return
  }

  submitting.value = true

  const payload = {
    title: form.value.title.trim(),
    cover: form.value.cover.trim(),
    rating: form.value.rating,
    comment: form.value.comment.trim(),
    status: form.value.status
  }

  try {
    if (editingAnime.value) {
      await updateAnime(editingAnime.value.id, payload)
    } else {
      await createAnime(payload)
    }
    cancelEdit()
    await fetchList()
  } catch (err) {
    // Error handling
  } finally {
    submitting.value = false
  }
}

function handleDelete(item) {
  deleteTarget.value = item
}

async function confirmDelete() {
  if (!deleteTarget.value) return
  deleting.value = true
  try {
    await deleteAnime(deleteTarget.value.id)
    list.value = list.value.filter(a => a.id !== deleteTarget.value.id)
  } catch (err) {
    // Error handling
  } finally {
    deleting.value = false
    deleteTarget.value = null
  }
}

onMounted(fetchList)
</script>
