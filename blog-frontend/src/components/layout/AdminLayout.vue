<template>
  <div class="min-h-screen bg-gray-50 dark:bg-bg-dark flex">
    <!-- 左侧菜单 -->
    <aside class="w-56 bg-white dark:bg-card-dark border-r dark:border-gray-700 flex-shrink-0">
      <div class="p-4 border-b dark:border-gray-700">
        <router-link to="/" class="text-lg font-bold text-primary">动漫博客</router-link>
        <p class="text-xs text-gray-400 mt-1">管理后台</p>
      </div>
      <nav class="p-3 space-y-1">
        <router-link v-for="item in menuItems" :key="item.path" :to="item.path"
          class="flex items-center gap-2 px-3 py-2 rounded-lg text-sm hover:bg-pink-50 dark:hover:bg-gray-700
                 hover:text-primary transition-colors"
          active-class="bg-pink-50 dark:bg-gray-700 text-primary font-medium">
          <span>{{ item.icon }}</span>
          <span>{{ item.label }}</span>
        </router-link>

        <div class="border-t dark:border-gray-700 my-2"></div>

        <a href="/" target="_blank"
          class="flex items-center gap-2 px-3 py-2 rounded-lg text-sm hover:bg-pink-50 dark:hover:bg-gray-700 hover:text-primary transition-colors text-gray-500">
          <span>🔗</span>
          <span>查看博客</span>
        </a>
        <button @click="handleLogout"
          class="w-full flex items-center gap-2 px-3 py-2 rounded-lg text-sm hover:bg-red-50 dark:hover:bg-red-900/20 hover:text-red-500 transition-colors text-gray-500">
          <span>🚪</span>
          <span>退出登录</span>
        </button>
      </nav>
    </aside>

    <!-- 右侧内容 -->
    <main class="flex-1 p-6 overflow-auto">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '../../stores/user'

const router = useRouter()
const userStore = useUserStore()

const menuItems = [
  { path: '/admin', label: '仪表盘', icon: '📊' },
  { path: '/admin/articles', label: '文章管理', icon: '📝' },

  { path: '/admin/gallery', label: '图库管理', icon: '🖼️' },
  { path: '/admin/anime', label: '番剧管理', icon: '🎬' },
  { path: '/admin/friends', label: '友链管理', icon: '🔗' },
  { path: '/admin/messages', label: '留言管理', icon: '💭' },
  { path: '/admin/settings', label: '站点设置', icon: '⚙️' },
]

function handleLogout() {
  userStore.logout()
  router.push('/admin/login')
}
</script>
