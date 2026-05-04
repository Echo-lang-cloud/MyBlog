<template>
  <div>
    <header class="page-head article-list-head">
      <div class="article-list-head__inner">
        <div class="d-flex flex-column flex-lg-row gap-3 gap-lg-4 align-items-lg-end justify-content-lg-between">
          <div class="article-list-head__intro">
            <h1 class="h3 mb-1">刷题导航</h1>
            <p class="article-list-head__desc small mb-0">
              按平台、难度与关键词定位外链题目（状态由你手动维护）。下方便签与「所有文章」列表筛选方式一致，可快速切换平台。
            </p>
          </div>

          <div
            class="page-toolbar problem-toolbar article-list-toolbar d-flex gap-2 flex-wrap w-100 w-lg-auto justify-content-lg-end align-items-center"
          >
            <select
              v-model="difficulty"
              class="form-select form-select-sm article-list-toolbar__sort"
              aria-label="难度"
              @change="reload"
            >
              <option value="">全部难度</option>
              <option value="EASY">EASY</option>
              <option value="MEDIUM">MEDIUM</option>
              <option value="HARD">HARD</option>
            </select>
            <input
              v-model.trim="keyword"
              class="form-control form-control-sm flex-grow-1 problem-toolbar__input article-list-toolbar__search"
              type="search"
              placeholder="搜索题目或摘要…"
              aria-label="关键词"
              autocomplete="off"
              @keydown.enter.prevent="reload"
            />
            <button type="button" class="btn btn-problem-search btn-sm" :disabled="loading" @click="reload">
              <span v-if="loading" class="d-inline-flex align-items-center gap-1">
                <span class="spinner-border spinner-border-sm" role="status" aria-hidden="true" />
                加载中…
              </span>
              <span v-else class="d-inline-flex align-items-center gap-1">
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.25" aria-hidden="true">
                  <circle cx="11" cy="11" r="7" />
                  <path stroke-linecap="round" d="M20 20l-4.3-4.3" />
                </svg>
                搜索
              </span>
            </button>
          </div>
        </div>

        <nav class="article-category-chips mt-3" aria-label="刷题平台筛选">
          <button
            type="button"
            class="article-category-chip"
            :class="{ 'article-category-chip--active': !activePlatform }"
            :aria-pressed="!activePlatform"
            @click="selectPlatform('')"
          >
            全部平台
          </button>
          <button
            v-for="opt in PLATFORM_CHIPS"
            :key="opt.api"
            type="button"
            class="article-category-chip"
            :class="{ 'article-category-chip--active': activePlatform === opt.api }"
            :aria-pressed="activePlatform === opt.api"
            @click="selectPlatform(opt.api)"
          >
            {{ opt.label }}
          </button>
        </nav>
      </div>
    </header>

    <div v-if="loading" class="text-muted py-5 text-center">加载中…</div>

    <div v-else-if="!list.length" class="article-list-empty blog-content-sheet mt-3" role="status">
      <p class="mb-1 fw-semibold">暂无符合条件的题目</p>
      <p class="text-muted small mb-0">
        <template v-if="activePlatform">
          当前平台「{{ platformLabel(activePlatform) }}」下没有结果，可点「全部平台」或其它便签重试。
        </template>
        <template v-else>请尝试调整难度、关键词或平台筛选。</template>
      </p>
    </div>

    <div v-else class="blog-content-sheet mt-3">
      <article v-for="p in list" :key="p.id" class="blog-post-preview">
        <h2 class="blog-post-title">{{ p.title }}</h2>
        <p v-if="p.descriptionSummary" class="blog-post-excerpt text-muted">{{ p.descriptionSummary }}</p>
        <div class="blog-post-meta d-flex flex-wrap align-items-center gap-2">
          <time :datetime="p.createdAt">{{ formatDate(p.createdAt) }}</time>
          <span aria-hidden="true">·</span>
          <span class="badge rounded-pill badge-blog">{{ p.sourcePlatform }}</span>
          <span :class="difficultyBadgeClass(p.difficulty)">{{ p.difficulty }}</span>
          <template v-for="t in p.tags?.slice(0, 4)" :key="t">
            <span class="badge rounded-pill text-bg-light text-dark border">{{ t }}</span>
          </template>
        </div>
        <div class="d-flex flex-wrap gap-2 mt-2">
          <button type="button" class="btn btn-problem-external btn-sm" @click="openExternal(p.externalUrl)">
            立即前往刷题
          </button>
          <button type="button" class="btn btn-outline-secondary btn-sm" @click="goProblemDetail(p.id)">
            详情与打卡
          </button>
        </div>
      </article>

      <Pagination
        :page="page"
        :page-size="pageSize"
        :total="total"
        @pageChange="(p) => (page = p, load())"
      />
    </div>

    <div
      id="problemLoginModal"
      ref="loginModalEl"
      class="modal fade"
      tabindex="-1"
      aria-labelledby="problemLoginModalLabel"
      aria-hidden="true"
    >
      <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content border-0 shadow">
          <div class="modal-header border-0 pb-0">
            <h2 id="problemLoginModalLabel" class="modal-title fs-5 fw-bold">需要登录</h2>
            <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="关闭" />
          </div>
          <div class="modal-body text-muted small pt-2">
            详情页的「打卡 / 标记完成」与进度记录需要登录账号。若只想浏览题目信息，可先使用「立即前往刷题」跳转外链。
          </div>
          <div class="modal-footer border-0 pt-0 gap-2">
            <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">取消</button>
            <button type="button" class="btn btn-primary" @click="goLogin">去登录</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { Modal } from 'bootstrap'
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { api } from '@/api/client'
import { useAuthStore } from '@/stores/auth'
import Pagination from '@/components/ui/Pagination.vue'
import { difficultyBadgeClass } from '@/utils/difficulty'

/** 与接口 query `platform` 一致，展示名与文章便签同为「可点选」形态 */
const PLATFORM_CHIPS = [
  { api: 'LeetCode', label: 'LeetCode' },
  { api: 'Luogu', label: '洛谷' },
  { api: 'NowCoder', label: '牛客' },
] as const

const route = useRoute()
const router = useRouter()

const VALID_PLATFORM = new Set<string>(PLATFORM_CHIPS.map((x) => x.api))

const activePlatform = computed(() => {
  const raw = route.query.platform
  const c = Array.isArray(raw) ? raw[0] : raw
  return typeof c === 'string' && VALID_PLATFORM.has(c) ? c : ''
})

function platformLabel(api: string) {
  return PLATFORM_CHIPS.find((x) => x.api === api)?.label ?? api
}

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

interface ProblemDto {
  id: number
  title: string
  externalUrl: string
  sourcePlatform: string
  difficulty: string
  tags: string[]
  descriptionSummary?: string
  createdAt: string
}

const loading = ref(false)
const list = ref<ProblemDto[]>([])
const page = ref(1)
const pageSize = ref(6)
const total = ref(0)

const difficulty = ref('')
const keyword = ref('')

const auth = useAuthStore()
const loginModalEl = ref<HTMLElement | null>(null)
const pendingProblemPath = ref<string | null>(null)

function goProblemDetail(id: number) {
  if (auth.token) {
    router.push(`/problems/${id}`)
    return
  }
  pendingProblemPath.value = `/problems/${id}`
  const el = loginModalEl.value
  if (el) Modal.getOrCreateInstance(el).show()
}

function goLogin() {
  const path = pendingProblemPath.value ?? '/problems'
  const el = loginModalEl.value
  if (el) Modal.getInstance(el)?.hide()
  router.push({ path: '/login', query: { redirect: path } })
}

async function load() {
  loading.value = true
  try {
    const res = await api.get<ApiWrap<PageResult<ProblemDto>>>('/api/problems', {
      params: {
        page: page.value,
        pageSize: pageSize.value,
        platform: activePlatform.value || undefined,
        difficulty: difficulty.value || undefined,
        keyword: keyword.value || undefined,
      },
    })
    list.value = res.data.data.items
    total.value = res.data.data.total
  } finally {
    loading.value = false
  }
}

function selectPlatform(api: '' | (typeof PLATFORM_CHIPS)[number]['api']) {
  const nextQuery = api ? { platform: api } : {}
  router.replace({ path: route.path, query: nextQuery })
}

watch(
  () => activePlatform.value,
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

function openExternal(url: string) {
  window.open(url, '_blank', 'noopener,noreferrer')
}

function formatDate(s?: string) {
  if (!s) return ''
  return new Date(s).toLocaleDateString()
}
</script>
