import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getProfile, logout as logoutApi } from '../api/auth'

export const useUserStore = defineStore('user', () => {
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))
  const token = ref(localStorage.getItem('token') || '')

  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => user.value?.role === 'ADMIN')
  const isTeacher = computed(() => user.value?.role === 'TEACHER' || isAdmin.value)

  function setUser(userData, tokenValue) {
    user.value = userData
    token.value = tokenValue
    localStorage.setItem('user', JSON.stringify(userData))
    localStorage.setItem('token', tokenValue)
  }

  async function fetchProfile() {
    try {
      const res = await getProfile()
      user.value = res.data
      localStorage.setItem('user', JSON.stringify(res.data))
    } catch (e) {
      console.error('获取用户信息失败', e)
    }
  }

  async function logout() {
    try {
      await logoutApi()
    } catch (e) {}
    user.value = null
    token.value = ''
    localStorage.removeItem('user')
    localStorage.removeItem('token')
  }

  return { user, token, isLoggedIn, isAdmin, isTeacher, setUser, fetchProfile, logout }
})
