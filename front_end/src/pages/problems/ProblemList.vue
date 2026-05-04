<template>
  <div>
    <div class="page-head problem-page-head">
      <div class="d-flex flex-column flex-md-row gap-3 align-items-md-end justify-content-between">
        <div>
          <h1 class="h3 mb-1">刷题导航</h1>
          <p class="problem-page-head__desc small mb-0">按平台、难度与关键词定位外链题目（状态由你手动维护）</p>
        </div>

        <div class="page-toolbar problem-toolbar d-flex gap-2 flex-wrap w-100 w-md-auto justify-content-md-end align-items-center">
          <select v-model="platform" class="form-select form-select-sm" style="max-width: 140px" aria-label="平台">
            <option value="">全部平台</option>
            <option value="LeetCode">LeetCode</option>
            <option value="Luogu">洛谷</option>
            <option value="NowCoder">牛客</option>
          </select>
          <select v-model="difficulty" class="form-select form-select-sm" style="max-width: 130px" aria-label="难度">
            <option value="">全部难度</option>
            <option value="EASY">EASY</option>
            <option value="MEDIUM">MEDIUM</option>
            <option value="HARD">HARD</option>
          </select>
          <input
            v-model.trim="keyword"
            class="form-control form-control-sm flex-grow-1 problem-toolbar__input"
            style="min-width: 200px; max-width: 320px"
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
    </div>

    <div v-if="loading" class="text-muted py-5 text-center">加载中…</div>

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
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { api } from '@/api/client'
import { useAuthStore } from '@/stores/auth'
import Pagination from '@/components/ui/Pagination.vue'
import { difficultyBadgeClass } from '@/utils/difficulty'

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

const platform = ref('')
const difficulty = ref('')
const keyword = ref('')

const auth = useAuthStore()
const router = useRouter()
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
        platform: platform.value || undefined,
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

onMounted(load)
</script>
