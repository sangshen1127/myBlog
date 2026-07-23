<template>
  <div>
    <!-- 页面标题 -->
    <div class="mb-6">
      <h1 class="text-2xl font-bold text-gray-800 dark:text-gray-100">友链管理</h1>
      <p class="text-sm text-gray-400 mt-1">管理博客友情链接</p>
    </div>

    <!-- 表单卡片 -->
    <div class="card-anime p-5 mb-6">
      <h2 class="text-sm font-bold text-gray-700 dark:text-gray-200 mb-4">
        {{ editingFriend ? '编辑友链' : '添加友链' }}
      </h2>

      <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
        <!-- 名称 -->
        <div>
          <label class="block text-xs font-medium text-gray-500 dark:text-gray-400 mb-1">站点名称 *</label>
          <input
            v-model="form.name"
            type="text"
            placeholder="输入站点名称"
            class="w-full px-3 py-2 rounded-pill border border-gray-200 dark:border-gray-600 bg-white dark:bg-card-dark text-gray-800 dark:text-gray-100 focus:outline-none focus:ring-2 focus:ring-primary focus:border-transparent text-sm"
          />
          <p v-if="formErrors.name" class="text-red-400 text-xs mt-1">{{ formErrors.name }}</p>
        </div>

        <!-- 网址 -->
        <div>
          <label class="block text-xs font-medium text-gray-500 dark:text-gray-400 mb-1">站点 URL *</label>
          <input
            v-model="form.url"
            type="url"
            placeholder="例如：https://example.com"
            class="w-full px-3 py-2 rounded-pill border border-gray-200 dark:border-gray-600 bg-white dark:bg-card-dark text-gray-800 dark:text-gray-100 focus:outline-none focus:ring-2 focus:ring-primary focus:border-transparent text-sm"
          />
          <p v-if="formErrors.url" class="text-red-400 text-xs mt-1">{{ formErrors.url }}</p>
        </div>

        <!-- 描述 -->
        <div>
          <label class="block text-xs font-medium text-gray-500 dark:text-gray-400 mb-1">描述</label>
          <input
            v-model="form.description"
            type="text"
            placeholder="站点描述（可选）"
            class="w-full px-3 py-2 rounded-pill border border-gray-200 dark:border-gray-600 bg-white dark:bg-card-dark text-gray-800 dark:text-gray-100 focus:outline-none focus:ring-2 focus:ring-primary focus:border-transparent text-sm"
          />
        </div>

        <!-- 排序 -->
        <div>
          <label class="block text-xs font-medium text-gray-500 dark:text-gray-400 mb-1">排序</label>
          <input
            v-model.number="form.sortOrder"
            type="number"
            min="0"
            placeholder="数字越小越靠前"
            class="w-full px-3 py-2 rounded-pill border border-gray-200 dark:border-gray-600 bg-white dark:bg-card-dark text-gray-800 dark:text-gray-100 focus:outline-none focus:ring-2 focus:ring-primary focus:border-transparent text-sm"
          />
        </div>

        <!-- 头像上传 -->
        <div class="md:col-span-2">
          <label class="block text-xs font-medium text-gray-500 dark:text-gray-400 mb-1">头像图片</label>
          <div class="flex items-center gap-3">
            <label class="cursor-pointer inline-flex items-center gap-1.5 px-3 py-2 rounded-pill bg-primary text-white text-xs hover:bg-primary-light transition-colors shrink-0">
              <span v-if="uploadingAvatar" class="inline-block w-3 h-3 border-2 border-white border-t-transparent rounded-full animate-spin"></span>
              <span v-else>📎</span>
              <span>{{ uploadingAvatar ? '上传中' : '上传头像' }}</span>
              <input type="file" accept="image/*" class="hidden" @change="handleAvatarUpload" />
            </label>
            <input v-model="form.avatar" type="text" placeholder="或粘贴图片 URL"
              class="flex-1 px-3 py-2 rounded-pill border border-gray-200 dark:border-gray-600 bg-white dark:bg-card-dark text-gray-800 dark:text-gray-100 text-sm focus:outline-none focus:ring-2 focus:ring-primary focus:border-transparent" />
            <div v-if="form.avatar" class="flex-shrink-0 w-10 h-10 rounded-full overflow-hidden border dark:border-gray-700 bg-gray-100 dark:bg-gray-800">
              <img :src="form.avatar" alt="头像预览" class="w-full h-full object-cover" @error="$event.target.src = ''" />
            </div>
            <div v-else class="flex-shrink-0 w-10 h-10 rounded-full bg-gray-200 dark:bg-gray-700 flex items-center justify-center text-gray-400 text-lg">?</div>
          </div>
        </div>
      </div>

      <!-- 表单操作 -->
      <div class="flex items-center justify-end gap-3 mt-4 pt-4 border-t dark:border-gray-700">
        <button v-if="editingFriend" @click="cancelEdit"
          class="px-4 py-2 rounded-pill text-sm text-gray-500 dark:text-gray-400 hover:bg-gray-100 dark:hover:bg-gray-700 transition-colors">
          取消编辑
        </button>
        <button @click="handleSubmit"
          :disabled="submitting"
          class="px-5 py-2 rounded-pill text-sm font-medium text-white transition-all"
          :class="submitting ? 'bg-primary/60 cursor-not-allowed' : 'bg-primary hover:bg-primary-light active:scale-[0.98]'">
          <span v-if="submitting">保存中...</span>
          <span v-else>{{ editingFriend ? '保存修改' : '添加友链' }}</span>
        </button>
      </div>
    </div>

    <!-- 列表部分 -->
    <div>
      <!-- 加载中 -->
      <div v-if="loading" class="card-anime p-6">
        <div v-for="i in 3" :key="i" class="animate-pulse flex items-center gap-4 py-3 border-b last:border-b-0 dark:border-gray-700">
          <div class="w-10 h-10 bg-gray-200 dark:bg-gray-700 rounded-full"></div>
          <div class="flex-1 space-y-2">
            <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded w-1/4"></div>
            <div class="h-3 bg-gray-200 dark:bg-gray-700 rounded w-1/3"></div>
          </div>
          <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded w-12"></div>
          <div class="h-6 bg-gray-200 dark:bg-gray-700 rounded w-20"></div>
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
        <p class="text-gray-300 dark:text-gray-600 text-5xl mb-4">🔗</p>
        <p class="text-gray-500 dark:text-gray-400 mb-2">还没有友链</p>
        <p class="text-sm text-gray-400 dark:text-gray-500">使用上方的表单添加你的第一个友链吧！</p>
      </div>

      <!-- 表格 -->
      <div v-else class="card-anime overflow-hidden">
        <div class="overflow-x-auto">
          <table class="w-full text-sm">
            <thead>
              <tr class="bg-gray-50 dark:bg-gray-800/50 border-b dark:border-gray-700">
                <th class="text-left px-4 py-3 font-medium text-gray-500 dark:text-gray-400 w-12">排序</th>
                <th class="text-left px-4 py-3 font-medium text-gray-500 dark:text-gray-400 w-12">头像</th>
                <th class="text-left px-4 py-3 font-medium text-gray-500 dark:text-gray-400">名称</th>
                <th class="text-left px-4 py-3 font-medium text-gray-500 dark:text-gray-400 hidden md:table-cell">URL</th>
                <th class="text-center px-4 py-3 font-medium text-gray-500 dark:text-gray-400 w-28">操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in sortedList" :key="item.id"
                class="border-b last:border-b-0 dark:border-gray-700 hover:bg-pink-50/30 dark:hover:bg-gray-700/30 transition-colors">
                <td class="px-4 py-3 text-xs text-gray-400 text-center">{{ item.sortOrder ?? '-' }}</td>
                <td class="px-4 py-2">
                  <img v-if="item.avatar" :src="item.avatar" alt="头像"
                    class="w-8 h-8 rounded-full object-cover bg-gray-100 dark:bg-gray-800"
                    @error="$event.target.style.display = 'none'" />
                  <div v-else class="w-8 h-8 rounded-full bg-gray-200 dark:bg-gray-700 flex items-center justify-center text-xs text-gray-400">
                    {{ (item.name || '?')[0] }}
                  </div>
                </td>
                <td class="px-4 py-3">
                  <p class="font-medium text-gray-800 dark:text-gray-100 text-sm">{{ item.name }}</p>
                  <p v-if="item.description" class="text-xs text-gray-400 truncate max-w-[180px]">{{ item.description }}</p>
                </td>
                <td class="px-4 py-3 hidden md:table-cell">
                  <a :href="item.url" target="_blank" rel="noopener noreferrer"
                    class="text-xs text-primary hover:text-primary-light truncate max-w-[200px] inline-block">
                    {{ item.url }}
                  </a>
                </td>
                <td class="px-4 py-3">
                  <div class="flex items-center justify-center gap-2">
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
          <p class="text-sm text-gray-500 dark:text-gray-400 mb-4">确定要删除友链「{{ deleteTarget.name }}」吗？此操作不可撤销。</p>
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
import { getFriends, createFriend, updateFriend, deleteFriend } from '../../api/friend'
import request from '../../api/request'

const loading = ref(true)
const listError = ref('')
const submitting = ref(false)
const deleting = ref(false)
const deleteTarget = ref(null)
const editingFriend = ref(null)
const uploadingAvatar = ref(false)

const list = ref([])

const defaultForm = () => ({
  name: '',
  url: '',
  description: '',
  avatar: '',
  sortOrder: 0
})

const form = ref(defaultForm())
const formErrors = ref({ name: '', url: '' })

const sortedList = computed(() => {
  return [...list.value].sort((a, b) => (a.sortOrder ?? 999) - (b.sortOrder ?? 999))
})

function cancelEdit() {
  editingFriend.value = null
  form.value = defaultForm()
  formErrors.value = { name: '', url: '' }
}

async function handleAvatarUpload(e) {
  const file = e.target.files?.[0]
  if (!file) return
  if (file.size > 5 * 1024 * 1024) { alert('图片不能超过 5MB'); return }
  uploadingAvatar.value = true
  try {
    const fd = new FormData()
    fd.append('file', file)
    const res = await request.post('/admin/upload', fd)
    const url = res?.data?.data
    if (url) form.value.avatar = url
  } catch (_) {
    alert('上传失败')
  } finally {
    uploadingAvatar.value = false
    e.target.value = ''
  }
}

async function fetchList() {
  loading.value = true
  listError.value = ''

  try {
    const res = await getFriends()
    const data = res.data.data || res.data
    list.value = Array.isArray(data) ? data : []
  } catch (err) {
    listError.value = '加载友链列表失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

function handleEdit(item) {
  editingFriend.value = item
  form.value = {
    name: item.name || '',
    url: item.url || '',
    description: item.description || '',
    avatar: item.avatar || '',
    sortOrder: item.sortOrder ?? 0
  }
  formErrors.value = { name: '', url: '' }
}

async function handleSubmit() {
  formErrors.value = { name: '', url: '' }
  let valid = true

  if (!form.value.name.trim()) {
    formErrors.value.name = '请输入站点名称'
    valid = false
  }
  if (!form.value.url.trim()) {
    formErrors.value.url = '请输入站点 URL'
    valid = false
  } else {
    try {
      new URL(form.value.url)
    } catch {
      formErrors.value.url = '请输入有效的 URL 地址'
      valid = false
    }
  }

  if (!valid) return

  submitting.value = true

  const payload = {
    siteName: form.value.name.trim(),
    url: form.value.url.trim(),
    description: form.value.description.trim(),
    avatar: form.value.avatar.trim() || null,
    sortOrder: form.value.sortOrder ?? 0
  }

  try {
    if (editingFriend.value) {
      await updateFriend(editingFriend.value.id, payload)
    } else {
      await createFriend(payload)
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
    await deleteFriend(deleteTarget.value.id)
    list.value = list.value.filter(f => f.id !== deleteTarget.value.id)
  } catch (err) {
    // Error handling
  } finally {
    deleting.value = false
    deleteTarget.value = null
  }
}

onMounted(fetchList)
</script>
