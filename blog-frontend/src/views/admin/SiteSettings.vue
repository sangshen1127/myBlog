<template>
  <div>
    <!-- 成功提示 -->
    <Teleport to="body">
      <transition name="toast-fade">
        <div v-if="savedVisible" class="fixed top-20 left-1/2 -translate-x-1/2 z-[9999] px-6 py-3 bg-green-500 text-white rounded-2xl shadow-xl text-sm font-medium">
          {{ successMsg }}
        </div>
      </transition>
    </Teleport>

    <!-- 页面标题 -->
    <div class="mb-6">
      <h1 class="text-2xl font-bold text-gray-800 dark:text-gray-100">站点设置</h1>
      <p class="text-sm text-gray-400 mt-1">配置博客的基本信息和外观</p>
    </div>

    <!-- 加载中 -->
    <div v-if="loading" class="card-anime p-8 animate-pulse space-y-5">
      <div v-for="i in 6" :key="i" class="space-y-2">
        <div class="h-3 bg-gray-200 dark:bg-gray-700 rounded w-1/4"></div>
        <div class="h-10 bg-gray-200 dark:bg-gray-700 rounded w-full"></div>
      </div>
    </div>

    <!-- 错误 -->
    <div v-else-if="loadError" class="card-anime p-8 text-center">
      <p class="text-gray-400 text-4xl mb-3">😵</p>
      <p class="text-red-500 mb-3">{{ loadError }}</p>
      <button @click="fetchConfig" class="px-5 py-2 rounded-pill bg-primary text-white text-sm hover:bg-primary-light transition-colors">
        重新加载
      </button>
    </div>

    <!-- 表单 -->
    <div v-else class="max-w-3xl space-y-6">
      <!-- 基本信息 -->
      <div class="card-anime p-5">
        <h2 class="text-sm font-bold text-gray-700 dark:text-gray-200 mb-4">基本信息</h2>

        <div class="space-y-4">
          <!-- 博客标题 -->
          <div>
            <label class="block text-xs font-medium text-gray-500 dark:text-gray-400 mb-1">博客标题 *</label>
            <input
              v-model="form.title"
              type="text"
              placeholder="博客标题"
              class="w-full px-3 py-2 rounded-pill border border-gray-200 dark:border-gray-600 bg-white dark:bg-card-dark text-gray-800 dark:text-gray-100 focus:outline-none focus:ring-2 focus:ring-primary focus:border-transparent text-sm"
            />
          </div>

          <!-- 副标题 -->
          <div>
            <label class="block text-xs font-medium text-gray-500 dark:text-gray-400 mb-1">副标题</label>
            <input
              v-model="form.subtitle"
              type="text"
              placeholder="记录二次元的美好"
              class="w-full px-3 py-2 rounded-pill border border-gray-200 dark:border-gray-600 bg-white dark:bg-card-dark text-gray-800 dark:text-gray-100 focus:outline-none focus:ring-2 focus:ring-primary focus:border-transparent text-sm"
            />
          </div>

          <!-- 头像 -->
          <div>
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
                <img :src="form.avatar" alt="头像" class="w-full h-full object-cover" @error="$event.target.src=''" />
              </div>
              <div v-else class="flex-shrink-0 w-10 h-10 rounded-full bg-gray-200 dark:bg-gray-700 flex items-center justify-center text-gray-400 text-lg">🐱</div>
            </div>
          </div>
        </div>
      </div>

      <!-- 关于我 -->
      <div class="card-anime p-5">
        <h2 class="text-sm font-bold text-gray-700 dark:text-gray-200 mb-4">关于我（Markdown）</h2>
        <textarea
          v-model="form.aboutMe"
          rows="8"
          placeholder="用 Markdown 写一段自我介绍..."
          class="w-full px-4 py-3 rounded-card border border-gray-200 dark:border-gray-600 bg-white dark:bg-card-dark text-gray-800 dark:text-gray-100 focus:outline-none focus:ring-2 focus:ring-primary focus:border-transparent text-sm resize-none font-mono"
        ></textarea>
        <div v-if="form.aboutMe" class="mt-3">
          <p class="text-xs text-gray-400 mb-2">预览：</p>
          <div class="border border-gray-200 dark:border-gray-600 rounded-card p-3 bg-white dark:bg-card-dark">
            <div class="markdown-body text-sm" v-html="renderedAboutMe"></div>
          </div>
        </div>
      </div>

      <!-- 社交链接 -->
      <div class="card-anime p-5">
        <h2 class="text-sm font-bold text-gray-700 dark:text-gray-200 mb-4">社交链接（JSON）</h2>
        <textarea
          v-model="form.socialLinks"
          rows="4"
          placeholder='[{"name": "GitHub", "url": "https://github.com/用户名", "icon": "github"}]'
          class="w-full px-4 py-3 rounded-card border border-gray-200 dark:border-gray-600 bg-white dark:bg-card-dark text-gray-800 dark:text-gray-100 focus:outline-none focus:ring-2 focus:ring-primary focus:border-transparent text-sm resize-none font-mono"
        ></textarea>
        <p v-if="socialJsonError" class="text-red-400 text-xs mt-1">{{ socialJsonError }}</p>
        <p v-else-if="socialLinksParsed.length > 0" class="text-xs text-green-500 mt-1">
          已解析 {{ socialLinksParsed.length }} 个社交链接
        </p>
        <p v-else class="text-xs text-gray-400 mt-1">输入 JSON 数组格式的社交链接</p>
      </div>

      <!-- 主题 -->
      <div class="card-anime p-5">
        <h2 class="text-sm font-bold text-gray-700 dark:text-gray-200 mb-4">主题设置</h2>

        <div class="space-y-4">
          <!-- 主题色 -->
          <div>
            <label class="block text-xs font-medium text-gray-500 dark:text-gray-400 mb-1">主题色</label>
            <div class="flex items-center gap-3">
              <input
                v-model="form.themeColor"
                type="color"
                class="w-10 h-10 rounded-lg border dark:border-gray-600 cursor-pointer bg-transparent p-0.5"
              />
              <input
                v-model="form.themeColor"
                type="text"
                placeholder="#FF6B9D"
                class="flex-1 px-3 py-2 rounded-pill border border-gray-200 dark:border-gray-600 bg-white dark:bg-card-dark text-gray-800 dark:text-gray-100 focus:outline-none focus:ring-2 focus:ring-primary focus:border-transparent text-sm"
              />
            </div>
          </div>

          <!-- 深色模式 -->
          <div>
            <label class="flex items-center justify-between cursor-pointer">
              <div>
                <p class="text-sm font-medium text-gray-600 dark:text-gray-300">深色模式</p>
                <p class="text-xs text-gray-400 mt-0.5">切换博客的深色/浅色主题</p>
              </div>
              <div class="flex items-center gap-3">
                <span class="text-xs text-gray-400">{{ form.darkMode ? '开启' : '关闭' }}</span>
                <button
                  type="button"
                  role="switch"
                  :aria-checked="form.darkMode"
                  @click="form.darkMode = !form.darkMode"
                  class="relative inline-flex h-6 w-11 items-center rounded-full transition-colors"
                  :class="form.darkMode ? 'bg-primary' : 'bg-gray-300 dark:bg-gray-600'"
                >
                  <span
                    class="inline-block h-4 w-4 transform rounded-full bg-white transition-transform"
                    :class="form.darkMode ? 'translate-x-6' : 'translate-x-1'"
                  />
                </button>
              </div>
            </label>
          </div>
        </div>
      </div>

      <!-- 保存 -->
      <div class="flex items-center justify-end gap-3 pb-8">
        <button @click="fetchConfig"
          class="px-5 py-2.5 rounded-pill text-sm text-gray-500 dark:text-gray-400 hover:bg-gray-100 dark:hover:bg-gray-700 transition-colors">
          重置
        </button>
        <button @click="handleSave"
          :disabled="saving"
          class="px-6 py-2.5 rounded-pill text-sm font-medium text-white transition-all"
          :class="saving ? 'bg-primary/60 cursor-not-allowed' : 'bg-primary hover:bg-primary-light active:scale-[0.98]'">
          <span v-if="saving" class="inline-flex items-center gap-2">
            <svg class="animate-spin h-4 w-4" viewBox="0 0 24 24" fill="none">
              <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4" />
              <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z" />
            </svg>
            保存中...
          </span>
          <span v-else>保存设置</span>
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import MarkdownIt from 'markdown-it'
import { getSiteConfig, updateSiteConfig } from '../../api/config'
import { useAppStore } from '../../stores/app'
import request from '../../api/request'

const md = new MarkdownIt({ html: true, breaks: true })
const appStore = useAppStore()

const loading = ref(true)
const loadError = ref('')
const saving = ref(false)
const socialJsonError = ref('')
const uploadingAvatar = ref(false)
const successMsg = ref('')
const savedVisible = ref(false)

const form = ref({
  title: '',
  subtitle: '',
  aboutMe: '',
  avatar: '',
  socialLinks: '',
  themeColor: '#FF6B9D',
  darkMode: false
})

const renderedAboutMe = computed(() => {
  if (!form.value.aboutMe) return ''
  try {
    return md.render(form.value.aboutMe)
  } catch {
    return form.value.aboutMe
  }
})

const socialLinksParsed = computed(() => {
  if (!form.value.socialLinks) return []
  try {
    const parsed = JSON.parse(form.value.socialLinks)
    return Array.isArray(parsed) ? parsed : []
  } catch {
    return []
  }
})

async function fetchConfig() {
  loading.value = true
  loadError.value = ''

  try {
    const res = await getSiteConfig()
    const config = res.data.data || res.data || {}

    form.value = {
      title: config.blogTitle || config.title || '',
      subtitle: config.blogSubtitle || config.subtitle || '',
      aboutMe: config.aboutMe || config.about_me || '',
      avatar: config.avatarUrl || config.avatar || '',
      socialLinks: config.socialLinks || config.social_links
        ? (typeof config.socialLinks === 'string' ? config.socialLinks : JSON.stringify(config.socialLinks, null, 2))
        : '',
      themeColor: config.themeColor || '#FF6B9D',
      darkMode: config.darkMode ?? false
    }
  } catch (err) {
    loadError.value = '加载站点配置失败，请稍后重试'
  } finally {
    loading.value = false
  }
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
  } catch (_) { alert('上传失败') }
  finally { uploadingAvatar.value = false; e.target.value = '' }
}

async function handleSave() {
  socialJsonError.value = ''

  // Validate social links JSON if provided
  if (form.value.socialLinks.trim()) {
    try {
      const parsed = JSON.parse(form.value.socialLinks)
      if (!Array.isArray(parsed)) {
        socialJsonError.value = '社交链接必须是 JSON 数组格式'
        return
      }
    } catch (e) {
      socialJsonError.value = 'JSON 格式错误：' + e.message
      return
    }
  }

  saving.value = true

  const payload = {
    blogTitle: form.value.title.trim(),
    blogSubtitle: form.value.subtitle.trim(),
    aboutMe: form.value.aboutMe.trim(),
    avatarUrl: form.value.avatar.trim(),
    socialLinks: form.value.socialLinks.trim(),
    themeColor: form.value.themeColor,
    darkMode: form.value.darkMode ? 1 : 0
  }

  try {
    await updateSiteConfig(payload)
    appStore.fetchSiteConfig()
    successMsg.value = '站点设置已保存 ✓'
    savedVisible.value = true
    setTimeout(() => { savedVisible.value = false }, 2500)
  } catch (err) {
    alert('保存失败，请稍后重试')
  } finally {
    saving.value = false
  }
}

onMounted(fetchConfig)
</script>

<style>
.toast-fade-enter-active { transition: all 0.3s ease-out; }
.toast-fade-leave-active { transition: all 0.3s ease-in; }
.toast-fade-enter-from { opacity: 0; transform: translate(-50%, -10px); }
.toast-fade-leave-to { opacity: 0; transform: translate(-50%, -10px); }
</style>
