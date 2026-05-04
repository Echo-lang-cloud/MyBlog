import { defineStore } from 'pinia'
import { ref } from 'vue'

export type ToastType = 'success' | 'error' | 'info' | 'warning'

export interface ToastItem {
  id: string
  type: ToastType
  title: string
  message?: string
  timeoutMs: number
}

function uid() {
  return Math.random().toString(16).slice(2) + Date.now().toString(16)
}

export const useToastStore = defineStore('toast', () => {
  const toasts = ref<ToastItem[]>([])

  function pushToast(payload: Omit<ToastItem, 'id'>) {
    const item: ToastItem = { id: uid(), ...payload }
    toasts.value.push(item)
    window.setTimeout(() => {
      toasts.value = toasts.value.filter((t) => t.id !== item.id)
    }, payload.timeoutMs)
  }

  return { toasts, pushToast }
})

