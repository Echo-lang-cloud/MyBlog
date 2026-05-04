<template>
  <div v-if="user" class="me-page">
    <section class="me-profile border-bottom pb-4">
      <div class="me-profile-row d-flex flex-column flex-sm-row align-items-start gap-3">
        <div class="d-flex flex-column align-items-center align-items-sm-start gap-2 flex-shrink-0">
          <img
            v-if="avatarDisplayUrl && !avatarImgBroken"
            :src="avatarDisplayUrl"
            alt=""
            class="me-avatar-lg me-avatar-lg--photo"
            width="72"
            height="72"
            decoding="async"
            @error="avatarImgBroken = true"
          />
          <div v-else class="me-avatar-lg" aria-hidden="true">{{ initials }}</div>
          <div class="d-flex flex-column align-items-stretch gap-1 w-100" style="max-width: 12rem">
            <label class="btn btn-outline-secondary btn-sm mb-0" style="cursor: pointer">
              <span v-if="avatarUploading">上传中…</span>
              <span v-else>更换头像</span>
              <input
                type="file"
                class="d-none"
                accept="image/jpeg,image/png,image/webp,image/gif"
                :disabled="avatarUploading"
                @change="onAvatarSelected"
              />
            </label>
            <span class="text-muted" style="font-size: 0.7rem">JPG / PNG / WebP / GIF，≤512KB</span>
          </div>
        </div>
        <div class="flex-grow-1 min-w-0">
          <h1 class="me-profile-name">个人中心</h1>
          <p class="me-profile-handle mb-2">{{ user.username }}</p>
          <div class="d-flex flex-wrap align-items-center gap-2">
            <span class="badge rounded-pill badge-blog me-role-pill">{{ roleLabel }}</span>
            <span class="text-muted small text-break">{{ user.email }}</span>
          </div>
          <p class="text-muted small mb-0 mt-2">注册时间：{{ formatDateOnly(user.createdAt) }}</p>
        </div>
      </div>

      <div v-if="user.banned" class="alert alert-danger mt-3 mb-0 py-2 small" role="alert">
        你的账号已被封禁，无法使用需要登录的功能。
      </div>
    </section>

    <div class="row g-3 mb-4 mt-4">
      <div class="col-12 col-sm-4">
        <div class="me-stat-card me-stat-card--accent">
          <div class="me-stat-label">文章已读</div>
          <div class="me-stat-value">{{ readCount }}</div>
        </div>
      </div>
      <div class="col-12 col-sm-4">
        <div class="me-stat-card me-stat-card--muted">
          <div class="me-stat-label">刷题 · 未完成</div>
          <div class="me-stat-value">{{ statusCount[0] }}</div>
        </div>
      </div>
      <div class="col-12 col-sm-4">
        <div class="me-stat-card me-stat-card--success">
          <div class="me-stat-label">刷题 · 已完成</div>
          <div class="me-stat-value">{{ statusCount[2] }}</div>
        </div>
      </div>
    </div>

    <div class="row g-4">
      <div class="col-12 col-lg-5">
        <section class="me-panel h-100 d-flex flex-column">
          <div class="me-panel__head">
            <h2 class="me-panel__title">最近阅读</h2>
            <p class="text-muted small mb-0 mt-1">点击条目前往对应文章</p>
          </div>

          <div class="me-panel__body flex-grow-1">
            <div v-if="readsLoading" class="text-muted small px-3 py-3">加载中…</div>
            <template v-else>
              <div v-if="readLogs.length === 0" class="me-empty">暂无阅读记录</div>
              <template v-else>
                <router-link
                  v-for="r in readLogs"
                  :key="r.id"
                  :to="`/articles/${r.articleId}`"
                  class="me-list-row"
                >
                  <div class="min-w-0">
                    <div class="me-list-row__title">文章 #{{ r.articleId }}</div>
                    <div class="me-list-row__meta">上次阅读 {{ formatDate(r.lastReadAt) }}</div>
                  </div>
                  <svg class="me-list-row__chev" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M8.25 4.5l7.5 7.5-7.5 7.5" />
                  </svg>
                </router-link>
              </template>
            </template>
          </div>

          <div class="me-panel__footer">
            <Pagination
              :page="readPage"
              :page-size="readPageSize"
              :total="readTotal"
              @pageChange="(p) => (readPage = p, loadReads())"
            />
          </div>
        </section>
      </div>

      <div class="col-12 col-lg-7">
        <section class="me-panel h-100 d-flex flex-column">
          <div class="me-panel__head d-flex flex-column flex-sm-row align-items-sm-center justify-content-between gap-2">
            <div>
              <h2 class="me-panel__title">刷题记录</h2>
              <p class="text-muted small mb-0 mt-1">按状态筛选，点击标题进入题目详情</p>
            </div>
            <div class="me-panel__toolbar">
              <select
                v-model="statusFilter"
                class="form-select form-select-sm"
                style="min-width: 140px"
                aria-label="按刷题状态筛选"
                @change="reloadProblems"
              >
                <option value="">全部状态</option>
                <option value="0">未完成</option>
                <option value="1">进行中</option>
                <option value="2">已完成</option>
              </select>
            </div>
          </div>

          <div class="me-panel__body flex-grow-1">
            <div v-if="problemsLoading" class="text-muted small px-3 py-3">加载中…</div>
            <template v-else>
              <div v-if="problemLogs.length === 0" class="me-empty">暂无刷题记录</div>
              <template v-else>
                <article v-for="l in problemLogs" :key="l.id" class="me-problem-block">
                  <div class="me-problem-head">
                    <div class="min-w-0">
                      <div class="me-problem-title">
                        <router-link :to="`/problems/${l.problemLinkId}`">{{ l.title }}</router-link>
                        <span class="text-muted fw-normal small"> · #{{ l.problemLinkId }}</span>
                      </div>
                      <div class="me-problem-meta d-flex flex-wrap align-items-center gap-2">
                        <span>{{ l.sourcePlatform }}</span>
                        <span class="text-muted" aria-hidden="true">·</span>
                        <span :class="difficultyBadgeClass(l.difficulty)">{{ l.difficulty }}</span>
                      </div>
                    </div>
                    <div class="text-end">
                      <span
                        class="me-status"
                        :class="
                          l.status === 2 ? 'me-status--done' : l.status === 1 ? 'me-status--doing' : 'me-status--todo'
                        "
                      >
                        {{ l.status === 0 ? '未完成' : l.status === 1 ? '进行中' : '已完成' }}
                      </span>
                      <div v-if="l.lastVisited" class="small text-muted mt-1">最近访问 {{ formatDate(l.lastVisited) }}</div>
                    </div>
                  </div>
                  <div v-if="l.note" class="me-note">{{ l.note }}</div>
                </article>
              </template>
            </template>
          </div>

          <div class="me-panel__footer">
            <Pagination
              :page="problemPage"
              :page-size="problemPageSize"
              :total="problemTotal"
              @pageChange="(p) => (problemPage = p, loadProblems())"
            />
          </div>
        </section>
      </div>
    </div>
  </div>

  <div v-else class="text-muted py-5 text-center">加载中…</div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { api } from '@/api/client'
import Pagination from '@/components/ui/Pagination.vue'
import { useAuthStore } from '@/stores/auth'
import { useToastStore } from '@/stores/toast'
import { difficultyBadgeClass } from '@/utils/difficulty'
import { resolveUploadUrl } from '@/utils/resolveUploadUrl'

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

interface MeUser {
  id: number
  username: string
  email: string
  role: string
  banned: boolean
  avatarUrl?: string | null
  createdAt: string
}

interface ReadLogItem {
  id: number
  articleId: number
  lastReadAt: string
}

interface UserProblemLogDto {
  id: number
  problemLinkId: number
  title: string
  sourcePlatform: string
  difficulty: string
  status: number
  note?: string
  lastVisited?: string
  completedAt?: string
}

const auth = useAuthStore()
const toast = useToastStore()
const user = ref<MeUser | null>(null)
const avatarUploading = ref(false)
const avatarImgBroken = ref(false)

const avatarDisplayUrl = computed(() => resolveUploadUrl(user.value?.avatarUrl ?? null))

watch(
  () => user.value?.avatarUrl,
  () => {
    avatarImgBroken.value = false
  },
)

const initials = computed(() => {
  const u = user.value?.username?.trim() ?? ''
  if (u.length >= 2) return u.slice(0, 2).toUpperCase()
  return u ? u.slice(0, 1).toUpperCase() : '?'
})

const roleLabel = computed(() => {
  const r = user.value?.role
  if (r === 'ADMIN') return '管理员'
  if (r === 'USER') return '注册用户'
  return r ?? '用户'
})

const readCount = ref(0)
const statusCount = ref([0, 0, 0])

const readsLoading = ref(false)
const readPage = ref(1)
const readPageSize = ref(5)
const readTotal = ref(0)
const readLogs = ref<ReadLogItem[]>([])

const problemsLoading = ref(false)
const problemPage = ref(1)
const problemPageSize = ref(6)
const problemTotal = ref(0)
const problemLogs = ref<UserProblemLogDto[]>([])
const statusFilter = ref<string>('')

function formatDate(s?: string) {
  if (!s) return ''
  return new Date(s).toLocaleString()
}

function formatDateOnly(s?: string) {
  if (!s) return ''
  return new Date(s).toLocaleDateString()
}

async function loadUser() {
  const res = await api.get<ApiWrap<MeUser>>('/api/me')
  user.value = res.data.data
}

async function onAvatarSelected(ev: Event) {
  const input = ev.target as HTMLInputElement
  const file = input.files?.[0]
  input.value = ''
  if (!file) return
  avatarUploading.value = true
  try {
    const fd = new FormData()
    fd.append('file', file)
    await api.post<ApiWrap<MeUser>>('/api/me/avatar', fd)
    await auth.loadMe()
    await loadUser()
    toast.pushToast({ type: 'success', title: '头像已更新', message: '导航栏将显示新头像', timeoutMs: 2200 })
  } catch (e: unknown) {
    const msg =
      (e as { response?: { data?: { msg?: string } } })?.response?.data?.msg ?? '上传失败，请检查格式与大小'
    toast.pushToast({ type: 'error', title: '上传失败', message: msg, timeoutMs: 3500 })
  } finally {
    avatarUploading.value = false
  }
}

async function loadReadCount() {
  const res = await api.get<ApiWrap<number>>('/api/me/articles/read-count')
  readCount.value = res.data.data
}

async function loadReads() {
  readsLoading.value = true
  try {
    const res = await api.get<ApiWrap<PageResult<ReadLogItem>>>('/api/me/articles/reads', {
      params: { page: readPage.value, pageSize: readPageSize.value },
    })
    readLogs.value = res.data.data.items
    readTotal.value = res.data.data.total
  } finally {
    readsLoading.value = false
  }
}

async function loadStatusSummary() {
  const res = await api.get<ApiWrap<PageResult<UserProblemLogDto>>>('/api/me/problem-logs', {
    params: { page: 1, pageSize: 200 },
  })
  const items = res.data.data.items ?? []
  const cnt: number[] = [0, 0, 0]
  items.forEach((x) => {
    if (!x) return
    if (x.status >= 0 && x.status <= 2) {
      cnt[x.status] = (cnt[x.status] ?? 0) + 1
    }
  })
  statusCount.value = cnt as [number, number, number]
}

async function loadProblems() {
  problemsLoading.value = true
  try {
    const status = statusFilter.value === '' ? undefined : Number(statusFilter.value)
    const res = await api.get<ApiWrap<PageResult<UserProblemLogDto>>>('/api/me/problem-logs', {
      params: { page: problemPage.value, pageSize: problemPageSize.value, status: status },
    })
    problemLogs.value = res.data.data.items
    problemTotal.value = res.data.data.total
  } finally {
    problemsLoading.value = false
  }
}

function reloadProblems() {
  problemPage.value = 1
  loadProblems()
}

onMounted(async () => {
  await auth.ensureLoaded()
  await loadUser()
  await loadReadCount()
  await loadReads()
  await loadStatusSummary()
  await loadProblems()
})
</script>
