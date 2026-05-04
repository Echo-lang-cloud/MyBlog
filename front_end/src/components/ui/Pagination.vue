<template>
  <nav v-if="pageCount > 1" aria-label="分页" class="mt-3">
    <ul class="pagination pagination-sm mb-0">
      <li class="page-item" :class="{ disabled: page <= 1 }">
        <button class="page-link" @click="change(page - 1)">
          上一页
        </button>
      </li>
      <li
        v-for="p in visiblePages"
        :key="p"
        class="page-item"
        :class="{ active: p === page }"
      >
        <button class="page-link" @click="change(p)">
          {{ p }}
        </button>
      </li>
      <li class="page-item" :class="{ disabled: page >= pageCount }">
        <button class="page-link" @click="change(page + 1)">
          下一页
        </button>
      </li>
    </ul>
  </nav>
</template>

<script setup lang="ts">
import { computed } from 'vue'

const props = defineProps<{
  page: number
  pageSize: number
  total: number
}>()

const emit = defineEmits<{
  (e: 'pageChange', page: number): void
}>()

const pageCount = computed(() => Math.max(1, Math.ceil(props.total / props.pageSize)))

const visiblePages = computed(() => {
  const max = 7
  const start = Math.max(1, props.page - Math.floor(max / 2))
  const end = Math.min(pageCount.value, start + max - 1)
  return Array.from({ length: end - start + 1 }, (_, i) => start + i)
})

function change(next: number) {
  if (next < 1 || next > pageCount.value) return
  emit('pageChange', next)
}
</script>

