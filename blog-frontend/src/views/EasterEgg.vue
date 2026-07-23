<script setup>
import { ref } from 'vue'
import BlogHeader from '../components/layout/BlogHeader.vue'
import BlogFooter from '../components/layout/BlogFooter.vue'

// 秘密彩蛋
const SECRET = '桑葚树下泡枸杞'
const rightVideo = '/video/right.mp4'
const falseVideo = '/video/false.mp4'

const userInput = ref('')
const triggered = ref(false)
const videoSrc = ref('')
const hintShown = ref(false)
const hintText = ref('')
const feedbackText = ref('')
const feedbackVisible = ref(false)
const relaxVisible = ref(false)
const failCount = ref(0)

function onVideoEnded() {
  if (videoSrc.value === rightVideo) {
    triggered.value = false
    relaxVisible.value = true
  }
}

function checkSecret() {
  const val = userInput.value.trim()
  if (!val) {
    showFeedback('输入点东西再试嘛~')
    return
  }
  if (val === SECRET) {
    failCount.value = 0
    videoSrc.value = rightVideo
    triggered.value = true
    userInput.value = ''
  } else {
    failCount.value++
    if (failCount.value > 3) {
      videoSrc.value = falseVideo
      triggered.value = true
    } else {
      showFeedback(`秘密短语不对哦，再想想吧~（还有${4 - failCount.value}次机会）`)
    }
  }
}

function showFeedback(msg) {
  feedbackText.value = msg
  feedbackVisible.value = true
  setTimeout(() => { feedbackVisible.value = false }, 2500)
}

function closeVideo() {
  triggered.value = false
}

function showHint(num) {
  hintShown.value = true
  const hints = [
    '一杯茶，一本书，树下好时光。',
    '每天下午三点，泡一杯热茶。',
    '枸杞在桑树下，等待被发现。',
    '答案就是：桑葚树下泡枸杞',
  ]
  hintText.value = hints[num] || hints[0]
  setTimeout(() => { hintShown.value = false }, 4000)
}
</script>

<template>
  <BlogHeader />

  <!-- 彩蛋提示（浮动气泡） -->
  <Teleport to="body">
    <transition name="toast-fade">
      <div v-if="hintShown"
        class="fixed bottom-24 left-1/2 -translate-x-1/2 z-[9999] px-6 py-3 bg-gray-800 dark:bg-gray-200 text-white dark:text-gray-800 rounded-2xl shadow-xl text-sm">
        {{ hintText }}
      </div>
    </transition>
  </Teleport>

  <!-- 放松提示弹窗 -->
  <Teleport to="body">
    <transition name="popup-fade">
      <div v-if="relaxVisible"
        class="fixed inset-0 z-[9999] flex items-center justify-center bg-black/40"
        @click="relaxVisible = false">
        <div class="bg-white dark:bg-gray-800 rounded-2xl shadow-2xl px-8 py-6 max-w-sm w-full mx-4 text-center" @click.stop>
          <img src="/caidan.jpg" alt="" class="w-20 h-20 mx-auto mb-3 object-cover rounded-2xl" />
          <p class="text-gray-700 dark:text-gray-200 text-lg mb-4">累了就放松一下吧 ^o^y</p>
          <button @click="relaxVisible = false"
            class="px-6 py-2 rounded-pill bg-primary text-white text-sm hover:bg-primary-light transition-colors">
            好的 ~
          </button>
        </div>
      </div>
    </transition>
  </Teleport>

  <!-- 反馈弹窗 -->
  <Teleport to="body">
    <transition name="popup-fade">
      <div v-if="feedbackVisible"
        class="fixed inset-0 z-[9998] flex items-center justify-center bg-black/30"
        @click="feedbackVisible = false">
        <div class="bg-white dark:bg-gray-800 rounded-2xl shadow-2xl px-8 py-6 max-w-sm w-full mx-4 text-center" @click.stop>
          <img src="/message-empty.png" alt="" class="w-20 h-20 mx-auto mb-3 object-contain" />
          <p class="text-gray-700 dark:text-gray-200 text-base mb-4">{{ feedbackText }}</p>
          <button @click="feedbackVisible = false"
            class="px-6 py-2 rounded-pill bg-primary text-white text-sm hover:bg-primary-light transition-colors">
            知道了
          </button>
        </div>
      </div>
    </transition>
  </Teleport>

  <!-- 视频播放遮罩 -->
  <Teleport to="body">
    <transition name="video-fade">
      <div v-if="triggered"
        class="fixed inset-0 z-[9999] bg-black/90 flex items-center justify-center"
        @click="closeVideo">
        <div class="relative max-w-4xl w-full max-h-[90vh] p-4" @click.stop>
          <video
            :src="videoSrc"
            :key="videoSrc"
            autoplay
            controls
            @ended="onVideoEnded"
            class="w-full max-h-[85vh] rounded-2xl shadow-2xl"
          ></video>
          <button @click="closeVideo"
            class="absolute -top-3 -right-3 w-10 h-10 rounded-full bg-white dark:bg-gray-700 text-gray-600 dark:text-gray-300 hover:text-red-500 flex items-center justify-center text-xl shadow-lg transition-colors">
            &times;
          </button>
          <p class="text-center text-white/60 text-xs mt-3">彩蛋触发！按下 Esc 或点击空白处关闭</p>
        </div>
      </div>
    </transition>
  </Teleport>

  <div class="max-w-3xl mx-auto px-4 py-16 text-center min-h-[70vh]">
    <!-- 主图 -->
    <img src="/caidan.jpg" alt="彩蛋" class="w-64 h-64 mx-auto mb-6 object-contain rounded-2xl shadow-lg" />
    <p class="text-xl font-bold text-gray-700 dark:text-gray-300 mb-2">看我干嘛￣へ￣</p>
    <p class="text-gray-400 dark:text-gray-500 mb-8">据说这个页面上藏着一个秘密...</p>

    <!-- 输入区 -->
    <form @submit.prevent="checkSecret" class="max-w-md mx-auto">
      <input
        v-model="userInput"
        type="text"
        placeholder="在这里输入，看看会发生什么..."
        class="w-full px-6 py-4 mb-4 rounded-2xl border-2 border-dashed border-gray-300 dark:border-gray-600 bg-gray-50 dark:bg-gray-800 text-center text-gray-800 dark:text-gray-200 text-lg focus:outline-none focus:border-primary transition-colors"
      />
      <button type="submit"
        class="w-full py-3 rounded-pill text-sm font-medium text-white bg-primary hover:bg-primary-light transition-colors mb-3">
        尝试解锁
      </button>
      <p class="text-xs text-gray-400">输入秘密短语，点击解锁查看彩蛋</p>
    </form>
    <div class="flex flex-wrap justify-center gap-3 mt-6">
        <button @click="showHint(0)"
          class="px-4 py-2 rounded-pill bg-pink-50 dark:bg-pink-900/20 text-pink-600 dark:text-pink-300 text-sm hover:bg-pink-100 dark:hover:bg-pink-900/30 transition-colors">
          线索一
        </button>
        <button @click="showHint(1)"
          class="px-4 py-2 rounded-pill bg-purple-50 dark:bg-purple-900/20 text-purple-600 dark:text-purple-300 text-sm hover:bg-purple-100 dark:hover:bg-purple-900/30 transition-colors">
          线索二
        </button>
        <button @click="showHint(2)"
          class="px-4 py-2 rounded-pill bg-blue-50 dark:bg-blue-900/20 text-blue-600 dark:text-blue-300 text-sm hover:bg-blue-100 dark:hover:bg-blue-900/30 transition-colors">
          线索三
        </button>
        <button @click="showHint(3)"
          class="px-4 py-2 rounded-pill bg-red-50 dark:bg-red-900/20 text-red-600 dark:text-red-300 text-sm hover:bg-red-100 dark:hover:bg-red-900/30 transition-colors">
          放弃治疗
        </button>
      </div>
  </div>

  <BlogFooter />
</template>

<style scoped>
.toast-fade-enter-active, .toast-fade-leave-active { transition: all 0.3s ease; }
.toast-fade-enter-from, .toast-fade-leave-to { opacity: 0; transform: translate(-50%, 10px); }
.video-fade-enter-active { transition: all 0.4s ease-out; }
.video-fade-leave-active { transition: all 0.3s ease-in; }
.video-fade-enter-from, .video-fade-leave-to { opacity: 0; }
.popup-fade-enter-active { transition: all 0.25s ease-out; }
.popup-fade-leave-active { transition: all 0.2s ease-in; }
.popup-fade-enter-from { opacity: 0; }
.popup-fade-enter-from > div { transform: scale(0.9); }
.popup-fade-leave-to { opacity: 0; }
</style>
