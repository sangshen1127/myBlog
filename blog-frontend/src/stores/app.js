import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getSiteConfig } from '../api/config'

export const useAppStore = defineStore('app', () => {
  const siteConfig = ref({})
  const isDark = ref(false)

  async function fetchSiteConfig() {
    try {
      const res = await getSiteConfig()
      siteConfig.value = res.data.data || {}
      // 应用主题色
      if (siteConfig.value.themeColor) {
        document.documentElement.style.setProperty('--primary', siteConfig.value.themeColor)
      }
      // 暗黑模式
      const savedDark = localStorage.getItem('darkMode')
      if (savedDark !== null) {
        isDark.value = savedDark === 'true'
      } else if (siteConfig.value.darkMode) {
        isDark.value = true
      }
      applyDarkMode()
    } catch (e) {
      // 站点配置加载失败不阻塞页面
    }
  }

  function toggleDark() {
    isDark.value = !isDark.value
    localStorage.setItem('darkMode', isDark.value)
    applyDarkMode()
  }

  function applyDarkMode() {
    if (isDark.value) {
      document.documentElement.classList.add('dark')
    } else {
      document.documentElement.classList.remove('dark')
    }
  }

  return { siteConfig, isDark, fetchSiteConfig, toggleDark }
})
