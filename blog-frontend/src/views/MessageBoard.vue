<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useAppStore } from '../stores/app'
import BlogHeader from '../components/layout/BlogHeader.vue'
import BlogFooter from '../components/layout/BlogFooter.vue'
import { getMessages, submitMessage } from '../api/message'

const appStore = useAppStore()

const messages = ref([])
const submitting = ref(false)
const error = ref('')
const successMsg = ref('')
const form = ref({ content: '' })
const tracks = 6

async function fetchMessages() {
  try {
    const res = await getMessages()
    const body = res.data || res
    messages.value = body.data || body || []
  } catch (_) { messages.value = [] }
}

async function handleSubmit() {
  error.value = ''; successMsg.value = ''
  if (!form.value.content.trim()) { error.value = '请输入留言内容'; return }
  if (form.value.content.trim().length > 200) { error.value = '留言内容不能超过200字'; return }
  submitting.value = true
  try {
    await submitMessage({ nickname: '匿名', content: form.value.content.trim() })
    successMsg.value = '留言提交成功！审核通过后将出现在弹幕中~'
    form.value.content = ''
  } catch (err) {
    error.value = err?.response?.data?.msg || '提交失败，请稍后重试'
  } finally { submitting.value = false }
}

function formatDate(d) {
  if (!d) return ''
  return new Date(d).toLocaleDateString('zh-CN', { month:'2-digit', day:'2-digit', hour:'2-digit', minute:'2-digit' })
}

// 音乐播放
const musicPlaying = ref(false)
const musicLoaded = ref(false)
let musicAudio = null
const musicUrl = '/KugouMusic/bgm.mp3'

function initMusic() {
  musicAudio = new Audio()
  musicAudio.loop = true
  musicAudio.volume = 0.35
  musicAudio.preload = 'auto'
  musicAudio.src = musicUrl
  musicAudio.addEventListener('loadeddata', () => {
    musicLoaded.value = true
    // 加载完成后自动播放
    musicAudio.play().then(() => {
      musicPlaying.value = true
    }).catch(() => {})
  })
  musicAudio.addEventListener('error', (e) => {
    console.log('音乐加载失败:', e)
    musicLoaded.value = false
  })
}

function toggleMusic() {
  if (!musicAudio || !musicLoaded.value) return
  if (musicPlaying.value) {
    musicAudio.pause()
    musicPlaying.value = false
  } else {
    musicAudio.play().then(() => {
      musicPlaying.value = true
    }).catch(() => {})
  }
}

let t = null
let sakuraTimer = null
const petals = []
const petalCount = 25

function initSakura() {
  const canvas = document.getElementById('msg-sakura')
  if (!canvas) return
  const ctx = canvas.getContext('2d')
  canvas.width = window.innerWidth
  canvas.height = window.innerHeight

  for (let i = 0; i < petalCount; i++) {
    petals.push({
      x: Math.random() * canvas.width,
      y: Math.random() * canvas.height - canvas.height,
      size: 7 + Math.random() * 10,
      speed: 0.4 + Math.random() * 1.2,
      drift: Math.random() * 0.4 - 0.2,
      rotation: Math.random() * 360,
      rotSpeed: (Math.random() - 0.5) * 2,
      opacity: 0.25 + Math.random() * 0.35
    })
  }

  function drawPetal(ctx, x, y, size, rotation, opacity) {
    ctx.save(); ctx.translate(x, y); ctx.rotate((rotation * Math.PI) / 180); ctx.globalAlpha = opacity
    ctx.beginPath()
    ctx.moveTo(0, -size * 0.6)
    ctx.bezierCurveTo(size * 0.3, -size * 0.4, size * 0.4, -size * 0.1, 0, size * 0.4)
    ctx.bezierCurveTo(-size * 0.4, -size * 0.1, -size * 0.3, -size * 0.4, 0, -size * 0.6)
    ctx.fillStyle = '#FFB7C5'; ctx.fill()
    ctx.beginPath(); ctx.moveTo(0, -size * 0.55); ctx.lineTo(0, size * 0.3)
    ctx.strokeStyle = '#FF8E9E'; ctx.lineWidth = 0.5; ctx.stroke()
    ctx.restore()
  }

  function animate() {
    ctx.clearRect(0, 0, canvas.width, canvas.height)
    for (const p of petals) {
      p.y += p.speed; p.x += p.drift + Math.sin(p.y * 0.01) * 0.3; p.rotation += p.rotSpeed
      if (p.y > canvas.height + 20) { p.y = -20; p.x = Math.random() * canvas.width }
      if (p.x > canvas.width + 20) p.x = -20
      if (p.x < -20) p.x = canvas.width + 20
      drawPetal(ctx, p.x, p.y, p.size, p.rotation, p.opacity)
    }
    sakuraTimer = requestAnimationFrame(animate)
  }
  animate()

  window.addEventListener('resize', () => { canvas.width = window.innerWidth; canvas.height = window.innerHeight })
}

onMounted(() => { fetchMessages(); t = setInterval(fetchMessages, 10000); initSakura(); initMusic() })
onUnmounted(() => { if (t) clearInterval(t); if (sakuraTimer) cancelAnimationFrame(sakuraTimer); if (musicAudio) { musicAudio.pause(); musicAudio = null } })
</script>

<template>
  <BlogHeader />

  <!-- 音乐播放按钮 -->
  <button @click="toggleMusic"
    class="fixed bottom-8 right-8 z-50 w-12 h-12 rounded-full shadow-xl flex items-center justify-center text-white text-lg transition-all duration-300 hover:scale-110 active:scale-95"
    :class="[
      musicPlaying ? 'bg-primary animate-pulse' : 'bg-gray-400 dark:bg-gray-600',
      !musicLoaded ? 'opacity-40 cursor-not-allowed' : ''
    ]"
    :title="musicPlaying ? '暂停音乐' : '播放音乐'">
    <span>{{ musicLoaded ? (musicPlaying ? '🎵' : '🔇') : '🎵' }}</span>
  </button>

  <!-- 樱花飘落画布 -->
  <canvas id="msg-sakura" class="fixed inset-0 pointer-events-none z-30"></canvas>

  <!-- 背景图区域 + 弹幕 -->
  <div class="relative" style="height: 90vh; background: url('/message-bg.jpg') center 20%/cover no-repeat;">
    <!-- 柔光遮罩：降低亮度，让内容更可读 -->
    <div class="absolute inset-0 bg-white/25 dark:bg-black/30"></div>
    <!-- 底部渐变过渡 -->
    <div class="absolute bottom-0 left-0 right-0 h-32 bg-gradient-to-b from-transparent via-white/80 to-white dark:via-bg-dark/80 dark:to-bg-dark"></div>

    <!-- 弹幕浮在图上 -->
    <div class="absolute inset-0 flex flex-col justify-center pointer-events-none" style="padding-top: 15vh;">
      <div style="height: 120px;">
        <template v-for="(msg, i) in messages" :key="msg.id">
          <div class="danmaku-item" :style="{
            '--track': (i % tracks), '--duration': (8 + Math.random() * 6) + 's',
            '--delay': (i * 0.7 % 5) + 's',
            '--color': ['#FF6B9D','#8B5CF6','#EC4899','#6366F1','#F472B6','#A78BFA','#FB7185','#818CF8'][i % 8]
          }">{{ msg.content }}</div>
        </template>
      </div>
      <p class="text-center text-sm font-medium mt-6" :class="messages.length ? 'text-white drop-shadow-md' : 'text-white/80'">
        {{ messages.length ? `共 ${messages.length} 条留言飘过 ✨` : '还没有弹幕留言，快来抢沙发吧 ~' }}
      </p>
    </div>
  </div>

  <!-- 下半部分：表单 + 留言列表 -->
  <div class="bg-white dark:bg-bg-dark">
    <div class="max-w-2xl mx-auto px-4 pb-12">
      <!-- 表单卡片 -->
      <div class="card-anime p-6 -mt-8 relative z-10">
        <h2 class="text-lg font-bold text-gray-800 dark:text-white mb-4 text-center">留言弹幕</h2>
        <div class="space-y-4">
          <div class="relative">
            <textarea v-model="form.content" rows="3" placeholder="说点什么吧..." maxlength="200"
              class="w-full px-4 py-2.5 rounded-xl border border-gray-200 dark:border-gray-600 bg-gray-50 dark:bg-gray-700 text-gray-800 dark:text-gray-100 text-sm focus:ring-2 focus:ring-primary focus:border-transparent resize-none"></textarea>
            <span class="absolute bottom-2 right-3 text-xs text-gray-400">{{ form.content.length }}/200</span>
          </div>
          <p v-if="error" class="text-red-400 text-xs text-center">{{ error }}</p>
          <p v-if="successMsg" class="text-green-500 text-xs text-center">{{ successMsg }}</p>
          <button @click="handleSubmit" :disabled="submitting"
            class="w-full py-2.5 rounded-pill text-sm font-medium text-white bg-primary hover:bg-primary-light disabled:bg-primary/60 transition-colors">
            {{ submitting ? '提交中...' : '发送弹幕' }}
          </button>
          <p class="text-xs text-gray-400 text-center">留言需要审核通过后才能显示在弹幕中</p>
        </div>
      </div>

      <!-- 近期留言 -->
      <h2 class="text-xl font-bold text-gray-800 dark:text-white mt-10 mb-4">近期留言</h2>
      <div v-if="messages.length === 0" class="text-center py-12">
        <img src="/message-empty.png" alt="" class="w-40 h-40 mx-auto mb-4 object-contain opacity-80" />
        <p class="text-gray-400">还没有留言，快来发表第一条吧</p>
      </div>
      <div v-else class="space-y-3">
        <div v-for="msg in messages.slice(0, 20)" :key="msg.id"
          class="card-anime p-4 flex items-start gap-3">
          <div class="w-9 h-9 rounded-full bg-gradient-to-br from-primary to-[#FFB6C1] flex items-center justify-center text-white text-sm font-bold shrink-0">
            {{ (msg.nickname || '匿').charAt(0) }}
          </div>
          <div class="flex-1 min-w-0">
            <div class="flex items-center gap-2 mb-1">
              <span class="text-sm font-medium text-gray-800 dark:text-gray-200">{{ msg.nickname || '匿名' }}</span>
              <span class="text-xs text-gray-400">{{ formatDate(msg.createTime) }}</span>
            </div>
            <p class="text-sm text-gray-600 dark:text-gray-400">{{ msg.content }}</p>
          </div>
        </div>
      </div>
    </div>
    <BlogFooter />
  </div>
</template>

<style scoped>
@keyframes danmaku-scroll { from { transform: translateX(100vw); } to { transform: translateX(-100%); } }
.danmaku-item {
  position: absolute; left: 0;
  top: calc(20px + var(--track) * 34px);
  white-space: nowrap;
  color: var(--color);
  font-weight: 700;
  text-shadow: 0 1px 4px rgba(0,0,0,0.3);
  animation: danmaku-scroll var(--duration) linear var(--delay) infinite;
}
</style>
