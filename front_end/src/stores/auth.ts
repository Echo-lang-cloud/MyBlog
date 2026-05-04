import { defineStore } from 'pinia'
import { ref } from 'vue'
import { api } from '@/api/client'

export interface MeUser {
  id: number
  username: string
  email: string
  role: string
  banned: boolean
  /** 后端存储的公开路径，如 /uploads/avatars/1.jpg */
  avatarUrl?: string | null
  createdAt: string
}

interface ApiWrap<T> {
  code: number
  msg: string
  data: T
}

interface AuthResponse {
  token: string
  uid: number
  username: string
  role: string
}

const TOKEN_KEY = 'myblog_token'

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string | null>(localStorage.getItem(TOKEN_KEY))
  const user = ref<MeUser | null>(null)

  function setToken(t: string | null) {
    token.value = t
    if (t) localStorage.setItem(TOKEN_KEY, t)
    else localStorage.removeItem(TOKEN_KEY)
  }

  async function loadMe() {
    if (!token.value) return
    const res = await api.get<ApiWrap<MeUser>>('/api/me')
    user.value = res.data.data
  }

  async function ensureLoaded() {
    if (!token.value) return
    if (user.value) return
    try {
      await loadMe()
    } catch {
      setToken(null)
      user.value = null
    }
  }

  async function login(username: string, password: string) {
    const res = await api.post<ApiWrap<AuthResponse>>('/api/auth/login', { username, password })
    setToken(res.data.data.token)
    await loadMe()
  }

  async function register(username: string, password: string, email: string) {
    const res = await api.post<ApiWrap<AuthResponse>>('/api/auth/register', { username, password, email })
    setToken(res.data.data.token)
    await loadMe()
  }

  function logout() {
    setToken(null)
    user.value = null
    // 延迟加载 router，避免 router ↔ pinia 循环依赖
    void import('@/router').then((m) => m.default.push({ path: '/articles' }))
  }

  return {
    token,
    user,
    isAdmin: () => user.value?.role === 'ADMIN',
    setToken,
    login,
    register,
    logout,
    loadMe,
    ensureLoaded,
  }
})

