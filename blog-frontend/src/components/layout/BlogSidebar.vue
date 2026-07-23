<template>
  <aside class="space-y-6">
    <!-- 个人名片 -->
    <div class="card-anime p-5 text-center">
      <img
        :src="appStore.siteConfig.avatarUrl || 'data:image/svg+xml,%3Csvg xmlns=%22http://www.w3.org/2000/svg%22 viewBox=%220 0 100 100%22%3E%3Ccircle cx=%2250%22 cy=%2250%22 r=%2245%22 fill=%22%23FF6B9D%22/%3E%3Ctext x=%2250%22 y=%2265%22 font-size=%2250%22 text-anchor=%22middle%22 fill=%22white%22%3E%E8%90%8C%3C/text%3E%3C/svg%3E'"
        alt="头像" class="w-20 h-20 rounded-full mx-auto mb-3 object-cover border-2 border-primary"
      />
      <h3 class="font-bold text-lg">{{ appStore.siteConfig.blogTitle || '博主' }}</h3>
      <p class="text-sm text-gray-500 dark:text-gray-400 mt-1">
        {{ appStore.siteConfig.blogSubtitle || '分享二次元的美好' }}
      </p>
      <!-- 社交链接 -->
      <div v-if="socialLinks.length" class="flex justify-center gap-3 mt-3">
        <a v-for="link in socialLinks" :key="link.name" :href="link.url" target="_blank"
           class="text-sm text-primary hover:underline">{{ link.name }}</a>
      </div>
    </div>

    <!-- 热门文章 -->
    <div class="card-anime p-5">
      <h3 class="font-bold text-sm text-primary mb-3 pb-2 border-b dark:border-gray-700">热门文章</h3>
      <div v-if="loading" class="text-center text-sm text-gray-400 py-3">加载中...</div>
      <div v-else-if="hotArticles.length === 0" class="text-center text-sm text-gray-400 py-3">暂无文章</div>
      <router-link v-for="article in hotArticles" :key="article.id" :to="`/post/${article.id}`"
        class="block py-2 text-sm hover:text-primary transition-colors truncate">
        {{ article.title }}
      </router-link>
    </div>

    <!-- 标签云 -->
    <div class="card-anime p-5">
      <h3 class="font-bold text-sm text-primary mb-3 pb-2 border-b dark:border-gray-700">标签云</h3>
      <div class="flex flex-wrap gap-2">
        <router-link v-for="tag in tags" :key="tag.id"
          :to="`/?tag=${encodeURIComponent(tag.name)}`"
          class="px-3 py-1 rounded-tag text-xs text-white transition-opacity hover:opacity-80"
          :style="{ backgroundColor: tag.color || '#FF6B9D' }">
          {{ tag.name }}
        </router-link>
      </div>
    </div>
  </aside>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useAppStore } from '../../stores/app'
import { getHotArticles } from '../../api/article'
import { getTags } from '../../api/tag'

const appStore = useAppStore()
const hotArticles = ref([])
const tags = ref([])
const loading = ref(true)

const socialLinks = computed(() => {
  try {
    return JSON.parse(appStore.siteConfig.socialLinks || '[]')
  } catch { return [] }
})

onMounted(async () => {
  try {
    const [hotRes, tagsRes] = await Promise.all([getHotArticles(), getTags()])
    hotArticles.value = hotRes.data.data || []
    tags.value = tagsRes.data.data || []
  } finally {
    loading.value = false
  }
})
</script>
