import axios from 'axios'

const API_BASE_URL =
  (import.meta.env.VITE_API_BASE_URL as string | undefined) ??
  'http://localhost:8080'

export const api = axios.create({
  baseURL: API_BASE_URL,
  timeout: 10000,
})

// 自动附带 JWT：约定 token 存在 localStorage.myblog_token
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('myblog_token')
  if (token) {
    config.headers = config.headers ?? {}
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

