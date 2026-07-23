<template>
  <div class="min-h-screen flex items-center justify-center bg-gradient-to-br from-pink-50 via-white to-purple-50 dark:from-bg-dark dark:via-bg-dark dark:to-[#1f1f3a] p-4">
    <div class="card-anime w-full max-w-md p-8">
      <!-- 标志/标题 -->
      <div class="text-center mb-8">
        <div class="text-5xl mb-3">🌸</div>
        <h1 class="text-2xl font-bold text-gray-800 dark:text-gray-100">动漫博客</h1>
        <p class="text-sm text-gray-400 mt-1">管理后台登录</p>
      </div>

      <!-- 错误提示 -->
      <div v-if="errorMsg"
        class="mb-4 px-4 py-3 bg-red-50 dark:bg-red-900/20 border border-red-200 dark:border-red-800 rounded-card text-sm text-red-600 dark:text-red-400">
        {{ errorMsg }}
      </div>

      <!-- 登录表单 -->
      <form @submit.prevent="handleLogin" class="space-y-5">
        <!-- 用户名 -->
        <div>
          <label class="block text-sm font-medium text-gray-600 dark:text-gray-300 mb-1.5">用户名</label>
          <input
            v-model="username"
            type="text"
            placeholder="请输入用户名"
            required
            autocomplete="username"
            class="w-full px-4 py-2.5 rounded-pill border border-gray-200 dark:border-gray-600 bg-white dark:bg-card-dark text-gray-800 dark:text-gray-100 focus:outline-none focus:ring-2 focus:ring-primary focus:border-transparent transition-all text-sm"
          />
        </div>

        <!-- 密码 -->
        <div>
          <label class="block text-sm font-medium text-gray-600 dark:text-gray-300 mb-1.5">密码</label>
          <input
            v-model="password"
            type="password"
            placeholder="请输入密码"
            required
            autocomplete="current-password"
            class="w-full px-4 py-2.5 rounded-pill border border-gray-200 dark:border-gray-600 bg-white dark:bg-card-dark text-gray-800 dark:text-gray-100 focus:outline-none focus:ring-2 focus:ring-primary focus:border-transparent transition-all text-sm"
          />
        </div>

        <!-- 提交按钮 -->
        <button
          type="submit"
          :disabled="loading"
          class="w-full py-2.5 rounded-pill text-white font-medium text-sm transition-all"
          :class="loading ? 'bg-primary/60 cursor-not-allowed' : 'bg-primary hover:bg-primary-light active:scale-[0.98]'"
        >
          <span v-if="loading" class="inline-flex items-center gap-2">
            <svg class="animate-spin h-4 w-4" viewBox="0 0 24 24" fill="none">
              <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4" />
              <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z" />
            </svg>
            登录中...
          </span>
          <span v-else>登录</span>
        </button>
      </form>

      <!-- 页脚 -->
      <p class="text-center text-xs text-gray-400 mt-6">
        <router-link to="/" class="hover:text-primary transition-colors">返回博客首页</router-link>
      </p>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../stores/user'

const router = useRouter()
const userStore = useUserStore()

const username = ref('')
const password = ref('')
const loading = ref(false)
const errorMsg = ref('')

async function handleLogin() {
  if (!username.value.trim() || !password.value.trim()) {
    errorMsg.value = '请输入用户名和密码'
    return
  }

  loading.value = true
  errorMsg.value = ''

  try {
    await userStore.doLogin(username.value, password.value)
    router.replace('/admin')
  } catch (err) {
    const msg = err?.response?.data?.message || err?.response?.data?.msg || '登录失败，请检查用户名和密码'
    errorMsg.value = msg
  } finally {
    loading.value = false
  }
}
</script>
