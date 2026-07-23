<template>
  <div>
    <!-- 页面标题 -->
    <div class="mb-6">
      <h1 class="text-2xl font-bold text-gray-800 dark:text-gray-100">图库管理</h1>
      <p class="text-sm text-gray-400 mt-1">上传和管理博客图片</p>
    </div>

    <!-- 上传卡片 -->
    <div class="card-anime p-5 mb-6">
      <h2 class="text-sm font-bold text-gray-700 dark:text-gray-200 mb-4">上传新图片</h2>

      <div class="grid grid-cols-1 md:grid-cols-3 gap-4 mb-4">
        <div>
          <label class="block text-xs font-medium text-gray-500 dark:text-gray-400 mb-1">标签</label>
          <select
            v-model="uploadForm.category"
            class="w-full px-3 py-2 rounded-pill border border-gray-200 dark:border-gray-600 bg-white dark:bg-card-dark text-gray-800 dark:text-gray-100 focus:outline-none focus:ring-2 focus:ring-primary focus:border-transparent text-xs appearance-none cursor-pointer"
            style="background-image: url('data:image/svg+xml,%3Csvg xmlns=%22http://www.w3.org/2000/svg%22 width=%2212%22 height=%2212%22 fill=%22%23999%22 viewBox=%220 0 16 16%22%3E%3Cpath d=%22M8 11L3 6h10z%22/%3E%3C/svg%3E'); background-repeat: no-repeat; background-position: right 12px center; padding-right: 32px;"
          >
            <option value="其他">其他</option>
            <option value="插画">插画</option>
            <option value="壁纸">壁纸</option>
            <option value="截图">截图</option>
            <option value="同人">同人</option>
            <option value="摄影">摄影</option>
            <option value="表情包">表情包</option>
            <option value="封面">封面</option>
          </select>
        </div>
        <div>
          <label class="block text-xs font-medium text-gray-500 dark:text-gray-400 mb-1">描述</label>
          <input
            v-model="uploadForm.description"
            type="text"
            placeholder="图片描述（可选）"
            class="w-full px-3 py-2 rounded-pill border border-gray-200 dark:border-gray-600 bg-white dark:bg-card-dark text-gray-800 dark:text-gray-100 focus:outline-none focus:ring-2 focus:ring-primary focus:border-transparent text-xs"
          />
        </div>
      </div>

      <!-- 拖拽区域 -->
      <div
        class="relative border-2 border-dashed rounded-card p-8 text-center cursor-pointer transition-colors"
        :class="dragging
          ? 'border-primary bg-pink-50/50 dark:bg-pink-900/10'
          : 'border-gray-300 dark:border-gray-600 hover:border-primary/50 hover:bg-pink-50/30 dark:hover:bg-gray-700/30'"
        @dragenter.prevent="dragging = true"
        @dragover.prevent="dragging = true"
        @dragleave.prevent="dragging = false"
        @drop.prevent="handleDrop"
        @click="fileInput?.click()"
      >
        <input
          ref="fileInput"
          type="file"
          accept="image/*"
          multiple
          class="hidden"
          @change="handleFileSelect"
        />
        <p class="text-4xl text-gray-300 dark:text-gray-600 mb-2">📁</p>
        <p class="text-sm text-gray-500 dark:text-gray-400 mb-1">
          {{ dragging ? '松开以上传' : '拖拽图片到此处，或点击选择文件' }}
        </p>
        <p class="text-xs text-gray-400">支持 JPG、PNG、GIF、WebP 格式</p>
      </div>

      <!-- 上传队列 -->
      <div v-if="uploadQueue.length > 0" class="mt-4 space-y-2">
        <div v-for="(item, idx) in uploadQueue" :key="idx"
          class="flex items-center gap-3 px-3 py-2 rounded-card bg-gray-50 dark:bg-gray-800/50 text-sm">
          <span class="text-xs text-gray-500 truncate flex-1">{{ item.name }}</span>
          <span v-if="item.status === 'uploading'" class="text-xs text-primary">上传中...</span>
          <span v-else-if="item.status === 'done'" class="text-xs text-green-500">完成</span>
          <span v-else-if="item.status === 'error'" class="text-xs text-red-500">{{ item.error || '失败' }}</span>
        </div>
      </div>

      <p v-if="uploadError" class="text-xs text-red-400 mt-2">{{ uploadError }}</p>
    </div>

    <!-- 图库部分 -->
    <div>
      <div class="flex items-center justify-between mb-4">
        <h2 class="text-sm font-bold text-gray-700 dark:text-gray-200">已上传图片</h2>
        <button v-if="gallery.length > 0" @click="fetchGallery"
          class="px-3 py-1 rounded-pill text-xs bg-gray-100 dark:bg-gray-700 text-gray-500 dark:text-gray-400 hover:bg-pink-50 dark:hover:bg-gray-600 transition-colors">
          刷新
        </button>
      </div>

      <!-- 加载中 -->
      <div v-if="galleryLoading" class="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-5 gap-4">
        <div v-for="i in 6" :key="i" class="card-anime p-0 overflow-hidden animate-pulse">
          <div class="aspect-square bg-gray-200 dark:bg-gray-700"></div>
          <div class="p-2 space-y-1">
            <div class="h-3 bg-gray-200 dark:bg-gray-700 rounded w-3/4"></div>
            <div class="h-3 bg-gray-200 dark:bg-gray-700 rounded w-1/2"></div>
          </div>
        </div>
      </div>

      <!-- 错误 -->
      <div v-else-if="galleryError" class="card-anime p-8 text-center">
        <p class="text-red-500 mb-3">{{ galleryError }}</p>
        <button @click="fetchGallery" class="px-5 py-2 rounded-pill bg-primary text-white text-sm hover:bg-primary-light transition-colors">
          重新加载
        </button>
      </div>

      <!-- 空 -->
      <div v-else-if="gallery.length === 0" class="card-anime p-12 text-center">
        <p class="text-gray-300 dark:text-gray-600 text-5xl mb-4">🖼️</p>
        <p class="text-gray-500 dark:text-gray-400 mb-2">还没有上传图片</p>
        <p class="text-sm text-gray-400 dark:text-gray-500">使用上方区域上传你的第一张图片吧！</p>
      </div>

      <!-- 图库网格 -->
      <div v-else class="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-5 gap-4">
        <div v-for="img in gallery" :key="img.id" class="card-anime p-0 overflow-hidden group">
          <div class="aspect-square relative overflow-hidden bg-gray-100 dark:bg-gray-800">
            <img
              :src="img.imageUrl || img.url || img.path"
              :alt="img.description || img.name || '图库图片'"
              class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-300"
              loading="lazy"
            />
            <!-- 删除覆盖层 -->
            <div class="absolute inset-0 bg-black/0 group-hover:bg-black/40 transition-colors flex items-center justify-center">
              <button @click="handleDeleteImage(img)"
                class="opacity-0 group-hover:opacity-100 px-3 py-1.5 rounded-pill text-xs bg-red-500 text-white hover:bg-red-600 transition-all transform scale-90 group-hover:scale-100">
                删除
              </button>
            </div>
          </div>
          <div class="p-2">
            <p v-if="img.category || img.description" class="text-xs text-gray-500 dark:text-gray-400 truncate">
              {{ img.category || img.description }}
            </p>
            <p class="text-xs text-gray-400">{{ formatDate(img.createdAt || img.created_at) }}</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 删除确认弹窗 -->
    <Teleport to="body">
      <div v-if="deleteTarget" class="fixed inset-0 z-50 flex items-center justify-center bg-black/40" @click.self="deleteTarget = null">
        <div class="card-anime w-full max-w-sm mx-4 p-6">
          <p class="text-lg font-bold text-gray-800 dark:text-gray-100 mb-4">确认删除</p>
          <p class="text-sm text-gray-500 dark:text-gray-400 mb-4">确定要删除这张图片吗？此操作不可撤销。</p>
          <div v-if="deleteTarget.imageUrl || deleteTarget.url || deleteTarget.path" class="mb-4 rounded-lg overflow-hidden">
            <img :src="deleteTarget.imageUrl || deleteTarget.url || deleteTarget.path" alt="预览" class="w-full h-32 object-cover" />
          </div>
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
import { getGallery, deleteImage } from '../../api/gallery'
import request from '../../api/request'

const fileInput = ref(null)
const dragging = ref(false)
const uploadError = ref('')

const uploadForm = ref({
  category: '其他',
  description: ''
})

const uploadQueue = ref([])

const gallery = ref([])
const galleryLoading = ref(true)
const galleryError = ref('')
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

async function processUpload(files) {
  uploadError.value = ''

  for (const file of files) {
    // Validate file type
    if (!file.type.startsWith('image/')) {
      uploadQueue.value.push({ name: file.name, status: 'error', error: '不支持的文件格式' })
      continue
    }

    // Validate size (max 10MB)
    if (file.size > 10 * 1024 * 1024) {
      uploadQueue.value.push({ name: file.name, status: 'error', error: '文件超过 10MB 限制' })
      continue
    }

    const queueItem = { name: file.name, status: 'uploading' }
    uploadQueue.value.push(queueItem)

    try {
      const formData = new FormData()
      formData.append('file', file)
      if (uploadForm.value.category) formData.append('category', uploadForm.value.category)
      if (uploadForm.value.description) formData.append('description', uploadForm.value.description)

      await request.post('/admin/gallery', formData)
      queueItem.status = 'done'
      await fetchGallery()
    } catch (err) {
      queueItem.status = 'error'
      queueItem.error = err?.response?.data?.message || '上传失败'
    }
  }
}

function handleFileSelect(e) {
  const files = e.target.files
  if (files && files.length > 0) {
    processUpload(Array.from(files))
  }
  // Reset input so same file can be selected again
  if (fileInput.value) fileInput.value.value = ''
}

function handleDrop(e) {
  dragging.value = false
  const files = e.dataTransfer.files
  if (files && files.length > 0) {
    processUpload(Array.from(files))
  }
}

async function fetchGallery() {
  galleryLoading.value = true
  galleryError.value = ''

  try {
    const res = await getGallery({ current: 1, size: 100 })
    // 后端返回 { data: { code: 200, msg: "ok", data: Page } }
    const result = res.data || res
    const pageData = result.data || result
    if (Array.isArray(pageData)) {
      gallery.value = pageData
    } else {
      gallery.value = pageData.records || pageData.list || []
    }
  } catch (err) {
    galleryError.value = '加载图库失败，请稍后重试'
  } finally {
    galleryLoading.value = false
  }
}

function handleDeleteImage(img) {
  deleteTarget.value = img
}

async function confirmDelete() {
  if (!deleteTarget.value) return
  deleting.value = true
  try {
    await deleteImage(deleteTarget.value.id)
    gallery.value = gallery.value.filter(g => g.id !== deleteTarget.value.id)
  } catch (err) {
    // Error handling
  } finally {
    deleting.value = false
    deleteTarget.value = null
  }
}

onMounted(fetchGallery)
</script>
