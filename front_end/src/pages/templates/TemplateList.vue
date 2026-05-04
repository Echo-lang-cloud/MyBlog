<template>
  <div>
    <div class="page-head">
      <div class="d-flex flex-column flex-md-row gap-3 align-items-md-end justify-content-between">
        <div>
          <h1 class="h3 mb-1">代码模版</h1>
          <p class="text-muted small mb-0">常用套路一键复制（管理员维护模板库）</p>
        </div>
        <div class="page-toolbar d-flex gap-2 flex-wrap w-100 w-md-auto justify-content-md-end">
          <input
            v-model.trim="keyword"
            class="form-control form-control-sm flex-grow-1"
            style="min-width: 200px; max-width: 360px"
            placeholder="搜索名称 / 描述 / 代码片段…"
            @keydown.enter.prevent="reload"
          />
          <button type="button" class="btn btn-primary btn-sm" :disabled="loading" @click="reload">
            <span v-if="loading">加载中…</span>
            <span v-else>搜索</span>
          </button>
        </div>
      </div>
    </div>

    <div v-if="loading" class="text-muted py-5 text-center">加载中…</div>

    <div v-else class="blog-content-sheet mt-3">
      <article v-for="t in list" :key="t.id" class="blog-post-preview">
        <h2 class="blog-post-title">
          <router-link :to="`/templates/${t.id}`">{{ t.name }}</router-link>
        </h2>
        <p v-if="t.description" class="blog-post-excerpt text-muted">{{ t.description }}</p>
        <div class="blog-post-meta d-flex flex-wrap align-items-center gap-2">
          <time :datetime="t.createdAt">{{ formatDate(t.createdAt) }}</time>
          <span aria-hidden="true">·</span>
          <span class="badge rounded-pill badge-blog">{{ t.category }}</span>
          <span class="badge rounded-pill text-bg-secondary">{{ t.language }}</span>
        </div>
        <div class="d-flex flex-wrap gap-2 align-items-center">
          <button type="button" class="btn btn-outline-secondary btn-sm" @click="copy(t.codeContent)">
            复制代码
          </button>
          <router-link class="blog-read-more" :to="`/templates/${t.id}`">查看详情 »</router-link>
        </div>
      </article>

      <Pagination
        :page="page"
        :page-size="pageSize"
        :total="total"
        @pageChange="(p) => (page = p, load())"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import Pagination from '@/components/ui/Pagination.vue'
import { api } from '@/api/client'
import { useToastStore } from '@/stores/toast'

interface ApiWrap<T> {
  code: number
  msg: string
  data: T
}

interface PageResult<T> {
  items: T[]
  total: number
  page: number
  pageSize: number
}

interface TemplateDto {
  id: number
  name: string
  category: string
  language: string
  description?: string
  codeContent: string
  createdAt: string
}

const toast = useToastStore()

const loading = ref(false)
const list = ref<TemplateDto[]>([])

const page = ref(1)
const pageSize = ref(6)
const total = ref(0)
const keyword = ref('')

async function load() {
  loading.value = true
  try {
    const res = await api.get<ApiWrap<PageResult<TemplateDto>>>('/api/templates', {
      params: {
        page: page.value,
        pageSize: pageSize.value,
        keyword: keyword.value || undefined,
      },
    })
    list.value = res.data.data.items
    total.value = res.data.data.total
  } finally {
    loading.value = false
  }
}

function reload() {
  page.value = 1
  load()
}

function formatDate(s?: string) {
  if (!s) return ''
  return new Date(s).toLocaleDateString()
}

async function copy(code: string) {
  try {
    await navigator.clipboard.writeText(code)
    toast.pushToast({ type: 'success', title: '复制成功', message: '代码已写入剪贴板', timeoutMs: 2000 })
  } catch {
    toast.pushToast({ type: 'error', title: '复制失败', message: '请手动复制', timeoutMs: 3000 })
  }
}

onMounted(load)
</script>
