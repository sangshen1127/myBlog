<template>
  <div>
    <!-- 页面标题 -->
    <div class="mb-6">
      <h1 class="text-2xl font-bold text-gray-800 dark:text-gray-100">
        {{ isEdit ? '编辑文章' : '写新文章' }}
      </h1>
      <p class="text-sm text-gray-400 mt-1">
        {{ isEdit ? '修改现有文章内容' : '创建一篇新的博客文章' }}
      </p>
    </div>

    <!-- 加载中（编辑模式） -->
    <div v-if="loadingArticle" class="card-anime p-8 animate-pulse space-y-4">
      <div class="h-6 bg-gray-200 dark:bg-gray-700 rounded w-1/3"></div>
      <div class="h-20 bg-gray-200 dark:bg-gray-700 rounded"></div>
      <div class="h-40 bg-gray-200 dark:bg-gray-700 rounded"></div>
      <div class="h-10 bg-gray-200 dark:bg-gray-700 rounded w-1/4"></div>
    </div>

    <!-- 文章加载错误 -->
    <div v-else-if="loadError" class="card-anime p-8 text-center">
      <p class="text-gray-400 text-4xl mb-3">😵</p>
      <p class="text-red-500 mb-3">{{ loadError }}</p>
      <button @click="router.back()" class="px-5 py-2 rounded-pill bg-primary text-white text-sm hover:bg-primary-light transition-colors">
        返回
      </button>
    </div>

    <!-- 表单 -->
    <div v-else class="space-y-6">
      <!-- 标题 -->
      <div class="card-anime p-5">
        <label class="block text-sm font-medium text-gray-600 dark:text-gray-300 mb-1.5">文章标题 *</label>
        <input
          v-model="form.title"
          type="text"
          placeholder="输入文章标题"
          class="w-full px-4 py-2.5 rounded-pill border border-gray-200 dark:border-gray-600 bg-white dark:bg-card-dark text-gray-800 dark:text-gray-100 focus:outline-none focus:ring-2 focus:ring-primary focus:border-transparent text-sm"
        />
        <p v-if="errors.title" class="text-red-400 text-xs mt-1">{{ errors.title }}</p>
      </div>

      <!-- 封面图片 -->
      <div class="card-anime p-5">
        <label class="block text-sm font-medium text-gray-600 dark:text-gray-300 mb-1.5">封面图片</label>
        <div class="flex items-center gap-3 flex-wrap">
          <label class="cursor-pointer inline-flex items-center gap-1.5 px-4 py-2.5 rounded-pill bg-primary text-white text-sm hover:bg-primary-light transition-colors">
            <span v-if="uploadingCover" class="inline-block w-4 h-4 border-2 border-white border-t-transparent rounded-full animate-spin"></span>
            <span v-else>📎</span>
            <span>{{ uploadingCover ? '上传中...' : '选择图片上传' }}</span>
            <input type="file" accept="image/*" class="hidden" @change="handleCoverUpload" />
          </label>
          <input
            v-model="form.cover"
            type="text"
            placeholder="或粘贴图片 URL"
            class="flex-1 min-w-[200px] px-4 py-2.5 rounded-pill border border-gray-200 dark:border-gray-600 bg-white dark:bg-card-dark text-gray-800 dark:text-gray-100 text-sm focus:outline-none focus:ring-2 focus:ring-primary focus:border-transparent"
          />
        </div>
        <p v-if="uploadingCover" class="text-xs text-primary mt-2">正在上传封面图片...</p>
        <div v-if="form.cover && !uploadingCover" class="mt-3">
          <img :src="form.cover" alt="封面预览" class="h-40 rounded-lg object-cover border dark:border-gray-700 bg-gray-100"
            @error="coverError = true; coverErrorMessage = '图片加载失败，请检查文件或 URL 是否正确'" @load="coverError = false" />
          <p v-if="coverError" class="text-red-400 text-xs mt-1">{{ coverErrorMessage }}</p>
          <p v-else class="text-green-500 text-xs mt-1">封面图片已设置</p>
        </div>
        <p v-if="coverError && !form.cover" class="text-red-400 text-xs mt-2">{{ coverErrorMessage }}</p>
      </div>

      <!-- 摘要 -->
      <div class="card-anime p-5">
        <label class="block text-sm font-medium text-gray-600 dark:text-gray-300 mb-1.5">摘要</label>
        <textarea
          v-model="form.summary"
          rows="3"
          placeholder="文章摘要（可选）"
          class="w-full px-4 py-2.5 rounded-card border border-gray-200 dark:border-gray-600 bg-white dark:bg-card-dark text-gray-800 dark:text-gray-100 focus:outline-none focus:ring-2 focus:ring-primary focus:border-transparent text-sm resize-none"
        ></textarea>
      </div>

      <!-- 内容 + 预览 -->
      <div class="card-anime p-5">
        <label class="block text-sm font-medium text-gray-600 dark:text-gray-300 mb-1.5">文章内容（Markdown）*</label>
        <p v-if="errors.content" class="text-red-400 text-xs mb-2">{{ errors.content }}</p>
        <div class="grid grid-cols-1 lg:grid-cols-2 gap-4">
          <!-- 编辑器 -->
          <div>
            <p class="text-xs text-gray-400 mb-1">编辑</p>
            <textarea
              v-model="form.content"
              rows="20"
              placeholder="使用 Markdown 语法编写文章..."
              class="w-full px-4 py-3 rounded-card border border-gray-200 dark:border-gray-600 bg-white dark:bg-card-dark text-gray-800 dark:text-gray-100 focus:outline-none focus:ring-2 focus:ring-primary focus:border-transparent text-sm font-mono resize-none"
            ></textarea>
          </div>
          <!-- 预览 -->
          <div>
            <p class="text-xs text-gray-400 mb-1">预览</p>
            <div class="prose-container border border-gray-200 dark:border-gray-600 rounded-card p-4 min-h-[520px] bg-white dark:bg-card-dark overflow-y-auto">
              <div v-if="renderedContent" class="markdown-body" v-html="renderedContent"></div>
              <div v-else class="flex items-center justify-center h-48 text-gray-300 dark:text-gray-600 text-sm">
                暂无内容
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 标签 -->
      <div class="card-anime p-5">
        <label class="block text-sm font-medium text-gray-600 dark:text-gray-300 mb-3">标签</label>
        <div v-if="loadingTags" class="flex gap-2 flex-wrap">
          <span v-for="i in 5" :key="i" class="h-8 w-20 bg-gray-200 dark:bg-gray-700 rounded-tag animate-pulse"></span>
        </div>
        <div v-else-if="allTags.length === 0" class="text-sm text-gray-400">
          暂无可用标签
        </div>
        <div v-else class="flex flex-wrap gap-2">
          <label
            v-for="tag in allTags"
            :key="tag.id"
            class="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-tag text-sm cursor-pointer transition-colors"
            :class="selectedTagIds.includes(tag.id)
              ? 'bg-primary text-white'
              : 'bg-gray-100 dark:bg-gray-700 text-gray-600 dark:text-gray-300 hover:bg-pink-50 dark:hover:bg-gray-600'"
          >
            <input
              type="checkbox"
              :value="tag.id"
              :checked="selectedTagIds.includes(tag.id)"
              @change="toggleTag(tag.id)"
              class="hidden"
            />
            {{ tag.name }}
          </label>
        </div>
      </div>

      <!-- 发布状态 -->
      <div class="card-anime p-5">
        <label class="flex items-center justify-between cursor-pointer">
          <div>
            <p class="text-sm font-medium text-gray-600 dark:text-gray-300">发布状态</p>
            <p class="text-xs text-gray-400 mt-0.5">
              {{ form.published ? '文章将公开发布' : '保存为草稿，仅自己可见' }}
            </p>
          </div>
          <button
            type="button"
            role="switch"
            :aria-checked="form.published"
            @click="form.published = !form.published"
            class="relative inline-flex h-6 w-11 items-center rounded-full transition-colors"
            :class="form.published ? 'bg-primary' : 'bg-gray-300 dark:bg-gray-600'"
          >
            <span
              class="inline-block h-4 w-4 transform rounded-full bg-white transition-transform"
              :class="form.published ? 'translate-x-6' : 'translate-x-1'"
            />
          </button>
        </label>
      </div>

      <!-- 提交 -->
      <div class="flex items-center justify-end gap-3">
        <button @click="router.back()"
          class="px-5 py-2.5 rounded-pill text-sm text-gray-500 dark:text-gray-400 hover:bg-gray-100 dark:hover:bg-gray-700 transition-colors">
          取消
        </button>
        <button @click="handleSubmit"
          :disabled="submitting"
          class="px-6 py-2.5 rounded-pill text-sm font-medium text-white transition-all"
          :class="submitting ? 'bg-primary/60 cursor-not-allowed' : 'bg-primary hover:bg-primary-light active:scale-[0.98]'">
          <span v-if="submitting" class="inline-flex items-center gap-2">
            <svg class="animate-spin h-4 w-4" viewBox="0 0 24 24" fill="none">
              <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4" />
              <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z" />
            </svg>
            {{ isEdit ? '保存中...' : '发布中...' }}
          </span>
          <span v-else>{{ isEdit ? '保存修改' : '发布文章' }}</span>
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import MarkdownIt from 'markdown-it'
import { getArticleDetail, createArticle, updateArticle } from '../../api/article'
import { getTags } from '../../api/tag'
import request from '../../api/request'

const md = new MarkdownIt({
  html: true,
  linkify: true,
  typographer: true,
  breaks: true
})

const route = useRoute()
const router = useRouter()

const isEdit = computed(() => !!route.params.id)
const articleId = computed(() => route.params.id)

const loadingArticle = ref(false)
const loadError = ref('')
const submitting = ref(false)
const loadingTags = ref(false)
const coverError = ref(false)
const coverErrorMessage = ref('')
const uploadingCover = ref(false)

async function handleCoverUpload(e) {
  const file = e.target.files?.[0]
  if (!file) return
  if (file.size > 5 * 1024 * 1024) {
    coverError.value = true
    coverErrorMessage.value = '图片不能超过 5MB'
    return
  }
  uploadingCover.value = true
  coverError.value = false
  coverErrorMessage.value = ''
  try {
    const formData = new FormData()
    formData.append('file', file)
    // 不设置 Content-Type，让 axios 自动生成带 boundary 的 multipart header
    const res = await request.post('/admin/upload', formData)
    // 响应格式: { data: { code: 200, msg: "ok", data: "/uploads/xxx.png" } }
    const url = res?.data?.data
    if (url && typeof url === 'string') {
      form.value.cover = url
    } else {
      coverError.value = true
      coverErrorMessage.value = '上传响应异常'
    }
  } catch (err) {
    coverError.value = true
    coverErrorMessage.value = err?.message || '上传失败'
  } finally {
    uploadingCover.value = false
    e.target.value = ''
  }
}

const form = ref({
  title: '',
  summary: '',
  content: '',
  cover: '',
  published: true
})

const errors = ref({ title: '', content: '' })

const allTags = ref([])
const selectedTagIds = ref([])

// Compute rendered markdown
const renderedContent = computed(() => {
  if (!form.value.content) return ''
  try {
    return md.render(form.value.content)
  } catch {
    return form.value.content
  }
})

function toggleTag(id) {
  const idx = selectedTagIds.value.indexOf(id)
  if (idx >= 0) {
    selectedTagIds.value.splice(idx, 1)
  } else {
    selectedTagIds.value.push(id)
  }
}

function formatTagsForSubmit() {
  // If tags are strings, pass them as-is; if objects with names, extract
  return selectedTagIds.value
}

function validate() {
  errors.value = { title: '', content: '' }
  let valid = true

  if (!form.value.title.trim()) {
    errors.value.title = '请输入文章标题'
    valid = false
  }
  if (!form.value.content.trim()) {
    errors.value.content = '请输入文章内容'
    valid = false
  }

  return valid
}

async function handleSubmit() {
  if (!validate()) return
  submitting.value = true

  const payload = {
    title: form.value.title.trim(),
    summary: form.value.summary.trim(),
    content: form.value.content,
    coverImage: form.value.cover?.trim() || null,
    tagIds: selectedTagIds.value,
    isPublished: form.value.published ? 1 : 0
  }

  try {
    if (isEdit.value) {
      await updateArticle(articleId.value, payload)
    } else {
      await createArticle(payload)
    }
    router.push('/admin/articles')
  } catch (err) {
    const msg = err?.response?.data?.msg || err?.response?.data?.message || '操作失败，请重试'
    alert(msg)
  } finally {
    submitting.value = false
  }
}

async function fetchArticle() {
  if (!isEdit.value) return
  loadingArticle.value = true
  loadError.value = ''

  try {
    const res = await getArticleDetail(articleId.value)
    const article = res.data.data || res.data
    form.value.title = article.title || ''
    form.value.summary = article.summary || ''
    form.value.content = article.content || ''
    form.value.cover = article.coverImage || article.cover || ''
    form.value.published = article.published ?? (article.status === 'published')

    // Handle tags
    if (article.tags && Array.isArray(article.tags)) {
      selectedTagIds.value = article.tags.map(t => typeof t === 'object' ? t.id : t)
    }
  } catch (err) {
    if (err?.response?.status === 404) {
      loadError.value = '文章不存在或已被删除'
    } else {
      loadError.value = '加载文章失败，请稍后重试'
    }
  } finally {
    loadingArticle.value = false
  }
}

async function fetchTags() {
  loadingTags.value = true
  try {
    const res = await getTags()
    const data = res.data.data || res.data
    allTags.value = Array.isArray(data) ? data : []
  } catch {
    allTags.value = []
  } finally {
    loadingTags.value = false
  }
}

onMounted(() => {
  fetchTags()
  fetchArticle()
})
</script>
