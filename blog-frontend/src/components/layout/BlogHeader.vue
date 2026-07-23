<template>
  <header class="bg-white dark:bg-card-dark shadow-sm sticky top-0 z-50">
    <div class="max-w-6xl mx-auto px-4 h-16 flex items-center justify-between">
      <!-- 标志 -->
      <router-link to="/" class="flex items-center gap-2 text-xl font-bold text-primary">
        <span class="text-2xl">N</span>
        <span>{{ appStore.siteConfig.blogTitle || '动漫博客' }}</span>
      </router-link>

      <!-- 导航 -->
      <nav class="hidden md:flex items-center gap-6 text-sm">
        <router-link to="/" class="hover:text-primary transition-colors">首页</router-link>
        <router-link to="/tags" class="hover:text-primary transition-colors">彩蛋</router-link>
        <router-link to="/gallery" class="hover:text-primary transition-colors">图库</router-link>
        <router-link to="/anime" class="hover:text-primary transition-colors">番剧</router-link>
        <router-link to="/friends" class="hover:text-primary transition-colors">友链</router-link>
        <router-link to="/about" class="hover:text-primary transition-colors">关于</router-link>
        <router-link to="/messages" class="hover:text-primary transition-colors">留言板</router-link>
      </nav>

      <!-- 右侧操作 -->
      <div class="flex items-center gap-3">
        <!-- 搜索 -->
        <form @submit.prevent="search" class="hidden sm:block">
          <input
            v-model="keyword"
            type="text"
            placeholder="搜索文章..."
            class="w-36 lg:w-48 px-3 py-1.5 rounded-pill border border-gray-200 dark:border-gray-600
                   bg-gray-50 dark:bg-gray-700 text-sm focus:outline-none focus:border-primary transition-colors"
          />
        </form>

        <!-- 暗黑切换 -->
        <button @click="appStore.toggleDark()" class="p-2 rounded-full hover:bg-gray-100 dark:hover:bg-gray-700 transition-colors">
          <span v-if="appStore.isDark">🌙</span>
          <span v-else>☀️</span>
        </button>

        <!-- 管理入口 -->
        <router-link to="/admin/login"
          class="text-sm text-primary hover:underline">管理</router-link>

        <!-- 移动端菜单按钮 -->
        <button @click="mobileMenu = !mobileMenu" class="md:hidden p-2">
          <span class="text-xl">☰</span>
        </button>
      </div>
    </div>

    <!-- 移动端菜单 -->
    <div v-if="mobileMenu" class="md:hidden bg-white dark:bg-card-dark border-t dark:border-gray-700 px-4 py-3 flex flex-col gap-3 text-sm">
      <router-link to="/" @click="mobileMenu=false">首页</router-link>
      <router-link to="/tags" @click="mobileMenu=false">彩蛋</router-link>
      <router-link to="/gallery" @click="mobileMenu=false">图库</router-link>
      <router-link to="/anime" @click="mobileMenu=false">番剧</router-link>
      <router-link to="/friends" @click="mobileMenu=false">友链</router-link>
      <router-link to="/about" @click="mobileMenu=false">关于</router-link>
      <router-link to="/messages" @click="mobileMenu=false">留言板</router-link>
    </div>
  </header>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAppStore } from '../../stores/app'
import { useUserStore } from '../../stores/user'

const router = useRouter()
const appStore = useAppStore()
const userStore = useUserStore()
const keyword = ref('')
const mobileMenu = ref(false)

function search() {
  if (keyword.value.trim()) {
    router.push({ path: '/search', query: { keyword: keyword.value.trim() } })
    keyword.value = ''
  }
}
</script>
