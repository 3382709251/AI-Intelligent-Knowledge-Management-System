import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as loginApi, register as registerApi } from '@/api/auth'
import { getCurrentUser, updateProfile as updateProfileApi } from '@/api/user'
import router from '@/router'

export const useUserStore = defineStore('user', () => {
  const user = ref(null)
  const isLoggedIn = ref(false)

  function setTokens(accessToken, refreshToken) {
    localStorage.setItem('accessToken', accessToken)
    localStorage.setItem('refreshToken', refreshToken)
    isLoggedIn.value = true
  }

  async function login(credentials) {
    const res = await loginApi(credentials)
    setTokens(res.data.accessToken, res.data.refreshToken)
    await fetchUser()
    router.push('/dashboard')
  }

  async function register(data) {
    const res = await registerApi(data)
    setTokens(res.data.accessToken, res.data.refreshToken)
    await fetchUser()
    router.push('/dashboard')
  }

  async function fetchUser() {
    try {
      const res = await getCurrentUser()
      user.value = res.data
    } catch {
      logout()
    }
  }

  async function updateProfile(data) {
    const res = await updateProfileApi(data)
    user.value = res.data
  }

  function logout() {
    localStorage.clear()
    user.value = null
    isLoggedIn.value = false
    router.push('/login')
  }

  return { user, isLoggedIn, login, register, fetchUser, updateProfile, logout, setTokens }
})
