import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login } from '../api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const user = ref(null)

  const isLoggedIn = computed(() => !!token.value)

  async function doLogin(username, password) {
    const res = await login(username, password)
    token.value = res.data.data.token
    localStorage.setItem('token', token.value)
  }

  function logout() {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
  }

  return { token, user, isLoggedIn, doLogin, logout }
})
