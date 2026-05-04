<template>
  <div>
    <div class="page-head">
      <div class="d-flex flex-column flex-md-row gap-3 align-items-md-end justify-content-between">
        <div>
          <h1 class="h3 mb-1">所有文章</h1>
          <p class="text-muted small mb-0">学习笔记、技巧总结与校内知识点（Markdown + 目录）</p>
        </div>

        <div class="page-toolbar d-flex gap-2 flex-wrap w-100 w-md-auto justify-content-md-end">
          <select v-model="sort" class="form-select form-select-sm" style="max-width: 140px">
            <option value="new">按发布时间</option>
            <option value="hot">按热度</option>
          </select>

          <input
            v-model.trim="keyword"
            class="form-control form-control-sm flex-grow-1"
            style="min-width: 200px; max-width: 320px"
            placeholder="搜索标题…"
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
      <article v-for="a in list" :key="a.id" class="blog-post-preview">
        <h2 class="blog-post-title">
          <router-link :to="`/articles/${a.id}`">{{ a.title }}</router-link>
        </h2>
        <p class="blog-post-excerpt text-muted">{{ excerpt(a) }}</p>
        <div class="blog-post-meta d-flex flex-wrap align-items-center gap-2">
          <time :datetime="a.createdAt">{{ formatDate(a.createdAt) }}</time>
          <span aria-hidden="true">·</span>
          <span class="badge rounded-pill badge-blog">{{ a.category }}</span>
          <span v-if="a.subCategory" class="text-muted">{{ a.subCategory }}</span>
          <span aria-hidden="true">·</span>
          <span>浏览 {{ a.viewCount }}</span>
        </div>
        <router-link class="blog-read-more" :to="`/articles/${a.id}`">阅读全文 »</router-link>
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
import { api } from '@/api/client'
import Pagination from '@/components/ui/Pagination.vue'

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

interface ArticleDto {
  id: number
  title: string
  category: string
  subCategory?: string
  viewCount: number
  createdAt: string
}

const loading = ref(false)
const list = ref<ArticleDto[]>([])

const page = ref(1)
const pageSize = ref(6)
const total = ref(0)

const sort = ref<'new' | 'hot'>('new')
const keyword = ref('')

async function load() {
  loading.value = true
  try {
    const res = await api.get<ApiWrap<PageResult<ArticleDto>>>('/api/articles', {
      params: {
        page: page.value,
        pageSize: pageSize.value,
        sort: sort.value,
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

function excerpt(a: ArticleDto) {
  const parts = [a.category, a.subCategory].filter(Boolean)
  const head = parts.length ? `${parts.join(' · ')} — ` : ''
  return `${head}点击标题或下方链接阅读全文。`
}

onMounted(load)
</script>
