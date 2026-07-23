<script setup>
import { ref, computed, onMounted } from 'vue'
import { useAppStore } from '../stores/app'
import BlogHeader from '../components/layout/BlogHeader.vue'
import BlogFooter from '../components/layout/BlogFooter.vue'
import BlogSidebar from '../components/layout/BlogSidebar.vue'

const appStore = useAppStore()

const animeList = ref([])
const loading = ref(true)
const error = ref(null)
const statusFilter = ref('全部')
const currentPage = ref(1)
const pageSize = 12
const totalPages = ref(1)

const statuses = ['全部', '在看', '已看完', '搁置', '弃番', '想看']

const statusColors = {
  '在看': 'bg-green-100 text-green-700 dark:bg-green-900/30 dark:text-green-300',
  '已看完': 'bg-blue-100 text-blue-700 dark:bg-blue-900/30 dark:text-blue-300',
  '搁置': 'bg-yellow-100 text-yellow-700 dark:bg-yellow-900/30 dark:text-yellow-300',
  '弃番': 'bg-red-100 text-red-700 dark:bg-red-900/30 dark:text-red-300',
  '想看': 'bg-purple-100 text-purple-700 dark:bg-purple-900/30 dark:text-purple-300'
}

const filteredAnime = computed(() => {
  if (statusFilter.value === '全部') return animeList.value
  return animeList.value.filter(a => a.status === statusFilter.value)
})

const pagedAnime = computed(() => {
  const start = (currentPage.value - 1) * pageSize
  return filteredAnime.value.slice(start, start + pageSize)
})

function renderStars(score) {
  const full = Math.floor(score)
  const half = score % 1 >= 0.5
  const stars = []
  for (let i = 0; i < 5; i++) {
    if (i < full) stars.push('full')
    else if (i === full && half) stars.push('half')
    else stars.push('empty')
  }
  return stars
}

function changeStatus(status) {
  statusFilter.value = status
  currentPage.value = 1
}

function changePage(page) {
  if (page < 1 || page > totalPages.value) return
  currentPage.value = page
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

async function fetchAnime() {
  loading.value = true
  error.value = null
  try {
    // Try dedicated anime API first
    let getAnimeList
    try {
      const mod = await import('../api/anime')
      getAnimeList = mod.getAnimeList
    } catch (_) {
      throw new Error('API_NOT_FOUND')
    }

    const res = await getAnimeList({ page: currentPage.value, pageSize: 50 })
    const data = res.data || res
    const raw = data.list || data.records || data.data || []
    // 统一字段名 + 状态值中文化
    const statusMap = { 'WANT_TO_WATCH':'想看','WATCHING':'在看','WATCHED':'已看完','ON_HOLD':'搁置','DROPPED':'弃番' }
    animeList.value = raw.map(a => ({
      ...a,
      coverImage: a.coverImage || a.cover,
      rating: parseFloat(a.rating || a.score || 0),
      status: statusMap[a.status] || a.status
    }))
    totalPages.value = data.totalPages || data.pages || 1
  } catch (err) {
    if (err.message === 'API_NOT_FOUND' || err.message?.includes('import')) {
      // Fallback demo data
      animeList.value = [
        { id: 1, title: '葬送的芙莉莲', cover: 'https://cdn.myanimelist.net/images/anime/1015/138006.jpg', score: 4.8, status: '已看完', comment: '重新定义奇幻类型的杰作。宁静的忧伤和美丽的动画令人难忘。', year: 2023, episodes: 28 },
        { id: 2, title: 'Steins;Gate', cover: 'https://cdn.myanimelist.net/images/anime/1935/127974.jpg', score: 4.9, status: '已看完', comment: 'El Psy Kongroo。时间旅行叙事的巅峰之作。', year: 2011, episodes: 24 },
        { id: 3, title: '紫罗兰永恒花园', cover: 'https://cdn.myanimelist.net/images/anime/1795/138881.jpg', score: 4.7, status: '已看完', comment: '视觉震撼，情感动人。每一集都是一件艺术品。', year: 2018, episodes: 13 },
        { id: 4, title: '进击的巨人', cover: 'https://cdn.myanimelist.net/images/anime/1424/120155.jpg', score: 4.8, status: '已看完', comment: '从头到尾的史诗之旅。规模和野心无可匹敌。', year: 2013, episodes: 87 },
        { id: 5, title: '辉夜大小姐想让我告白', cover: 'https://cdn.myanimelist.net/images/anime/1290/135694.jpg', score: 4.6, status: '已看完', comment: '搞笑、机智又出人意料地感人。旁白太抢戏了。', year: 2019, episodes: 37 },
        { id: 6, title: '咒术回战 S2', cover: 'https://cdn.myanimelist.net/images/anime/1792/138022.jpg', score: 4.7, status: '已看完', comment: '怀玉篇就是电影级的。五条 vs 甚尔是最佳打斗之一。', year: 2023, episodes: 23 },
        { id: 7, title: '海贼王', cover: 'https://cdn.myanimelist.net/images/anime/1244/138851.jpg', score: 4.6, status: '在看', comment: '冒险仍在继续！和之国篇太棒了！', year: 1999, episodes: 1000 },
        { id: 8, title: '无职转生', cover: 'https://cdn.myanimelist.net/images/anime/1530/135191.jpg', score: 4.5, status: '已看完', comment: '异世界题材的黄金标准。制作水准和世界观构建令人惊叹。', year: 2021, episodes: 23 },
        { id: 9, title: '孤独摇滚！', cover: 'https://cdn.myanimelist.net/images/anime/1448/127956.jpg', score: 4.5, status: '已看完', comment: '纯粹的创作能量。对于日常番来说，动画风格具有革命性。', year: 2022, episodes: 12 },
        { id: 10, title: '电锯人', cover: 'https://cdn.myanimelist.net/images/anime/1806/126216.jpg', score: 4.4, status: '已看完', comment: '大胆、暴力又出人意料地温柔。电次真是个有共鸣的主角。', year: 2022, episodes: 12 },
        { id: 11, title: '来自深渊', cover: 'https://cdn.myanimelist.net/images/anime/1869/126142.jpg', score: 4.7, status: '已看完', comment: '美丽与恐怖并存。深渊在呼唤。', year: 2017, episodes: 13 },
        { id: 12, title: '我推的孩子', cover: 'https://cdn.myanimelist.net/images/anime/1812/134736.jpg', score: 4.6, status: '已看完', comment: '那90分钟的首播是动画史上最引人入胜的第一集。', year: 2023, episodes: 11 },
        { id: 13, title: '冰海战记 S2', cover: 'https://cdn.myanimelist.net/images/anime/1613/142108.jpg', score: 4.8, status: '已看完', comment: '农庄篇是角色塑造的教科书。真正的和平。', year: 2023, episodes: 24 },
        { id: 14, title: '葬送的芙莉莲', cover: 'https://cdn.myanimelist.net/images/anime/1015/138006.jpg', score: 4.9, status: '想看', comment: '等待合适的时机来细细品味这一部。', year: 2023, episodes: 28 },
      ]
      totalPages.value = Math.ceil(animeList.value.length / pageSize)
    } else {
      error.value = err.response?.data?.message || err.message || '番剧列表加载失败'
      animeList.value = []
    }
  } finally {
    loading.value = false
  }
}

onMounted(fetchAnime)
</script>

<template>
  <BlogHeader />

  <div class="max-w-6xl mx-auto px-4 py-8">
    <div class="flex flex-col lg:flex-row gap-8">

      <!-- 主内容 -->
      <main class="flex-1 min-w-0">
        <div class="mb-8">
          <h1 class="text-3xl font-bold text-gray-900 dark:text-white mb-2">番剧列表</h1>
          <p class="text-gray-500 dark:text-gray-400">个人番剧推荐与评测</p>
        </div>

        <!-- 状态筛选 -->
        <div class="flex flex-wrap gap-2 mb-8">
          <button v-for="status in statuses" :key="status"
            @click="changeStatus(status)"
            :class="[
              'px-4 py-2 rounded-full text-sm font-medium transition-all duration-300',
              statusFilter === status
                ? 'bg-[#FF6B9D] text-white shadow-md shadow-[#FF6B9D]/20'
                : 'bg-white dark:bg-gray-800 text-gray-600 dark:text-gray-300 hover:bg-[#FF6B9D]/10 hover:text-[#FF6B9D] border border-gray-200 dark:border-gray-700'
            ]">
            {{ status }}
          </button>
        </div>

        <!-- 加载状态 -->
        <div v-if="loading" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
          <div v-for="n in 6" :key="n" class="animate-pulse">
            <div class="bg-white dark:bg-gray-800 rounded-xl overflow-hidden shadow-sm">
              <div class="aspect-[3/4] bg-gray-200 dark:bg-gray-700"></div>
              <div class="p-4 space-y-3">
                <div class="h-5 bg-gray-200 dark:bg-gray-700 rounded w-3/4"></div>
                <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded w-1/2"></div>
                <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded w-full"></div>
                <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded w-5/6"></div>
              </div>
            </div>
          </div>
        </div>

        <!-- 错误状态 -->
        <div v-else-if="error" class="text-center py-16">
          <p class="text-red-500 dark:text-red-400 mb-4">{{ error }}</p>
          <button @click="fetchAnime"
            class="px-6 py-2.5 bg-[#FF6B9D] text-white rounded-lg hover:bg-[#e55a8a] transition-colors">
            重试
          </button>
        </div>

        <!-- 空状态 -->
        <div v-else-if="pagedAnime.length === 0" class="text-center py-16">
          <div class="text-5xl mb-4">&#x1F3AC;</div>
          <p class="text-gray-400 dark:text-gray-500 text-lg">暂无番剧</p>
          <p v-if="statusFilter !== '全部'" class="text-gray-400 text-sm mt-2">尝试其他筛选条件</p>
        </div>

        <!-- 番剧卡片网格 -->
        <div v-else class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
          <div v-for="anime in pagedAnime" :key="anime.id"
            class="card-anime bg-white dark:bg-gray-800 rounded-xl shadow-sm hover:shadow-lg transition-all duration-300 overflow-hidden group hover:-translate-y-1">

            <!-- 封面图片 -->
            <div class="relative aspect-[3/4] overflow-hidden">
              <img :src="anime.coverImage || anime.cover" :alt="anime.title"
                class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500"
                loading="lazy" />

              <!-- 状态标签 -->
              <span v-if="anime.status"
                class="absolute top-3 left-3 px-2.5 py-1 rounded-full text-xs font-semibold shadow-md"
                :class="statusColors[anime.status] || 'bg-gray-100 text-gray-700'">
                {{ anime.status }}
              </span>

              <!-- 集数标签 -->
              <span v-if="anime.episodes"
                class="absolute top-3 right-3 px-2 py-1 rounded-lg text-xs font-medium bg-black/60 text-white">
                {{ anime.episodes }} 集
              </span>
            </div>

            <!-- 信息 -->
            <div class="p-4">
              <h3 class="text-base font-bold text-gray-800 dark:text-white mb-1 line-clamp-1 group-hover:text-[#FF6B9D] transition-colors">
                {{ anime.title }}
              </h3>

              <!-- 年份 -->
              <p v-if="anime.year" class="text-xs text-gray-400 dark:text-gray-500 mb-2">{{ anime.year }}</p>

              <!-- 评分星标 -->
              <div class="flex items-center gap-0.5 mb-3">
                <span v-for="(type, i) in renderStars((anime.rating || anime.score) || 0)" :key="i" class="text-lg leading-none">
                  <span v-if="type === 'full'" class="text-yellow-400">&#x2605;</span>
                  <span v-else-if="type === 'half'"
                    class="relative">
                    <span class="text-gray-300 dark:text-gray-600">&#x2605;</span>
                    <span class="absolute inset-0 text-yellow-400 overflow-hidden" style="width: 50%;">&#x2605;</span>
                  </span>
                  <span v-else class="text-gray-300 dark:text-gray-600">&#x2605;</span>
                </span>
                <span class="text-xs text-gray-400 ml-1">{{ (anime.rating || anime.score)?.toFixed(1) }}</span>
              </div>

              <!-- 短评 -->
              <p v-if="anime.comment" class="text-xs text-gray-500 dark:text-gray-400 leading-relaxed line-clamp-3 italic">
                "{{ anime.comment }}"
              </p>
            </div>
          </div>
        </div>

        <!-- 分页 -->
        <div v-if="totalPages > 1" class="flex justify-center items-center gap-2 mt-10">
          <button :disabled="currentPage <= 1" @click="changePage(currentPage - 1)"
            class="px-3.5 py-2 rounded-lg text-sm border dark:border-gray-700 disabled:opacity-40 disabled:cursor-not-allowed hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors">
            &laquo; 上一页
          </button>
          <button v-for="p in totalPages" :key="p" @click="changePage(p)"
            :class="[
              'px-3.5 py-2 rounded-lg text-sm border transition-colors',
              p === currentPage
                ? 'bg-[#FF6B9D] text-white border-[#FF6B9D]'
                : 'border-gray-200 dark:border-gray-700 hover:bg-gray-100 dark:hover:bg-gray-800'
            ]">
            {{ p }}
          </button>
          <button :disabled="currentPage >= totalPages" @click="changePage(currentPage + 1)"
            class="px-3.5 py-2 rounded-lg text-sm border dark:border-gray-700 disabled:opacity-40 disabled:cursor-not-allowed hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors">
            下一页 &raquo;
          </button>
        </div>
      </main>

      <!-- 侧边栏 -->
      <aside class="lg:w-80 w-full shrink-0">
        <BlogSidebar />
      </aside>
    </div>
  </div>

  <BlogFooter />
</template>

<style scoped>
.line-clamp-1 {
  overflow: hidden;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 1;
}
.line-clamp-3 {
  overflow: hidden;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 3;
}
</style>
