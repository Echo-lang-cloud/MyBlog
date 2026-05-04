<template>
  <div class="toast-container position-fixed top-0 end-0 p-3" style="z-index: 1080">
    <div
      v-for="t in toastStore.toasts"
      :key="t.id"
      class="toast align-items-center show border-0 mb-2"
      role="alert"
      :class="toastClass(t.type)"
    >
      <div class="d-flex">
        <div class="toast-body">
          <div class="fw-semibold">
            {{ t.title }}
          </div>
          <div v-if="t.message" class="small opacity-90">
            {{ t.message }}
          </div>
        </div>
        <button class="btn-close btn-close-white me-2 m-auto" aria-label="Close" @click="remove(t.id)" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useToastStore } from '@/stores/toast'

const toastStore = useToastStore()

function toastClass(type: string) {
  if (type === 'success') return 'text-bg-success'
  if (type === 'error') return 'text-bg-danger'
  if (type === 'warning') return 'text-bg-dark'
  return 'text-bg-secondary'
}

function remove(id: string) {
  // 手动移除：与 setTimeout 自动移除重复也无妨
  toastStore.toasts = toastStore.toasts.filter((t) => t.id !== id)
}
</script>

