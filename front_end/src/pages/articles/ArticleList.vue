<template>
  <div>
    <header class="page-head article-list-head">
      <div class="article-list-head__inner">
        <div class="d-flex flex-column flex-lg-row gap-3 gap-lg-4 align-items-lg-end justify-content-lg-between">
          <div class="article-list-head__intro">
            <h1 class="h3 mb-1">所有文章</h1>
            <p class="article-list-head__desc small mb-0">
              学习笔记、技巧总结与校内知识点（Markdown + 目录）。点击下方便签按大类筛选。
            </p>
          </div>

          <div class="page-toolbar article-list-toolbar d-flex gap-2 flex-wrap w-100 w-lg-auto justify-content-lg-end">
            <select v-model="sort" class="form-select form-select-sm article-list-toolbar__sort" @change="reload">
              <option value="new">按发布时间</option>
              <option value="hot">按热度</option>
            </select>

            <input
              v-model.trim="keyword"
              class="form-control form-control-sm flex-grow-1 article-list-toolbar__search"
              placeholder="搜索标题…"
              aria-label="按标题搜索"
              @keydown.enter.prevent="reload"
            />

            <button type="button" class="btn btn-primary btn-sm" :disabled="loading" @click="reload">
              <span v-if="loading">加载中…</span>
              <span v-else>搜索</span>
            </button>
          </div>
        </div>

        <nav class="article-category-chips mt-3" aria-label="文章大类筛选">
          <button
            type="button"
            class="article-category-chip"
            :class="{ 'article-category-chip--active': !activeCategory }"
            :aria-pressed="!activeCategory"
            @click="selectCategory('')"
          >
            全部
          </button>
          <button
            v-for="cat in ARTICLE_CATEGORIES"
            :key="cat"
            type="button"
            class="article-category-chip"
            :class="{ 'article-category-chip--active': activeCategory === cat }"
            :aria-pressed="activeCategory === cat"
            @click="selectCategory(cat)"
          >
            {{ cat }}
          </button>
        </nav>
      </div>
    </header>

    <div v-if="loading" class="text-muted py-5 text-center">加载中…</div>

    <div v-else-if="!list.length" class="article-list-empty blog-content-sheet mt-3" role="status">
      <p class="mb-1 fw-semibold">暂无符合条件的文章</p>
      <p class="text-muted small mb-0">
        <template v-if="activeCategory">当前筛选「{{ activeCategory }}」下没有结果，可点「全部」或其它便签重试。</template>
        <template v-else>还没有发布内容，或请尝试调整搜索关键词。</template>
      </p>
    </div>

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
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { api } from '@/api/client'
import Pagination from '@/components/ui/Pagination.vue'

/** 与后台发文分类一致，对应接口 query：category */
const ARTICLE_CATEGORIES = ['学习', '技巧', '校内知识'] as const

const route = useRoute()
const router = useRouter()

const VALID_CATEGORY = new Set<string>(ARTICLE_CATEGORIES)

const activeCategory = computed(() => {
  const raw = route.query.category
  const c = Array.isArray(raw) ? raw[0] : raw
  return typeof c === 'string' && VALID_CATEGORY.has(c) ? c : ''
})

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
        category: activeCategory.value || undefined,
      },
    })
    list.value = res.data.data.items
    total.value = res.data.data.total
  } finally {
    loading.value = false
  }
}

function selectCategory(cat: '' | (typeof ARTICLE_CATEGORIES)[number]) {
  const nextQuery = cat ? { category: cat } : {}
  router.replace({ path: route.path, query: nextQuery })
}

watch(
  () => activeCategory.value,
  () => {
    page.value = 1
    load()
  },
  { immediate: true },
)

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
</script>
