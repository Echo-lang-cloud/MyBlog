<template>
  <div v-if="problem">
    <div class="d-flex flex-column flex-md-row align-items-md-start justify-content-between gap-3 mb-3">
      <div>
        <div class="d-flex gap-2 align-items-center flex-wrap">
          <span class="badge rounded-pill badge-blog">{{ problem.sourcePlatform }}</span>
          <span :class="difficultyBadgeClass(problem.difficulty)">{{ problem.difficulty }}</span>
          <span v-for="t in problem.tags?.slice(0, 6)" :key="t" class="badge text-bg-light text-dark border">
            {{ t }}
          </span>
        </div>
        <h2 class="blog-post-title mt-2 mb-0" style="font-size: 1.65rem">{{ problem.title }}</h2>
        <div class="text-muted small mt-2">
          {{ problem.descriptionSummary }}
        </div>
      </div>

      <div class="d-flex gap-2">
        <button type="button" class="btn btn-problem-external" @click="openExternal(problem.externalUrl)">
          立即前往刷题
        </button>
        <router-link to="/problems" class="btn btn-outline-secondary">
          返回列表
        </router-link>
      </div>
    </div>

    <div class="blog-content-sheet mt-3">
    <div class="row g-4">
      <div class="col-12 col-lg-7">
        <div class="card surface-card">
          <div class="card-body">
            <div class="fw-semibold mb-2">打卡/标记完成</div>
            <div class="text-muted small mb-3">
              你的状态完全由你手动更新决定（TODO/进行中/已完成）
            </div>

            <div class="d-flex gap-2 flex-wrap mb-3">
              <button
                class="btn"
                :class="selectedStatus === 0 ? 'btn-primary' : 'btn-outline-secondary'"
                :disabled="!isLogin"
                @click="selectedStatus = 0"
              >
                0 · 未完成
              </button>
              <button
                class="btn"
                :class="selectedStatus === 1 ? 'btn-primary' : 'btn-outline-secondary'"
                :disabled="!isLogin"
                @click="selectedStatus = 1"
              >
                1 · 进行中
              </button>
              <button
                class="btn"
                :class="selectedStatus === 2 ? 'btn-primary' : 'btn-outline-secondary'"
                :disabled="!isLogin"
                @click="selectedStatus = 2"
              >
                2 · 已完成
              </button>
            </div>

            <div class="mb-2 small text-muted">备注（可选）</div>
            <textarea class="form-control" rows="3" v-model.trim="note" :disabled="!isLogin" placeholder="例如：难点总结、关键边界、后续优化方向" />

            <div class="d-flex justify-content-end mt-3">
              <button class="btn btn-primary" :disabled="!isLogin || saving" @click="saveStatus">
                <span v-if="saving">保存中...</span>
                <span v-else>保存状态</span>
              </button>
            </div>

            <div v-if="!isLogin" class="mt-3 text-muted small">
              请先登录后再进行打卡。
            </div>
          </div>
        </div>
      </div>

      <div class="col-12 col-lg-5">
        <div class="card surface-card h-100">
          <div class="card-body">
            <div class="fw-semibold mb-2">当前状态</div>
            <div class="text-muted small mb-3">
              {{ currentStatusText }}
            </div>
            <div v-if="lastVisited" class="small text-muted">最近访问：{{ formatDate(lastVisited) }}</div>
            <div v-if="completedAt" class="small text-muted">完成时间：{{ formatDate(completedAt) }}</div>

            <div class="mt-3" v-if="lastNote">
              <div class="small text-muted mb-1">备注</div>
              <div style="white-space: pre-wrap">{{ lastNote }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>
    </div>
  </div>

  <div v-else class="text-muted">加载中...</div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { api } from '@/api/client'
import { useAuthStore } from '@/stores/auth'
import { useToastStore } from '@/stores/toast'
import { useRoute } from 'vue-router'
import { difficultyBadgeClass } from '@/utils/difficulty'

interface ApiWrap<T> {
  code: number
  msg: string
  data: T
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

interface PageResult<T> {
  items: T[]
  total: number
  page: number
  pageSize: number
}

const auth = useAuthStore()
const toast = useToastStore()

const problem = ref<ProblemDto | null>(null)
const saving = ref(false)

const note = ref('')
const selectedStatus = ref(0)

const lastVisited = ref<string | null>(null)
const completedAt = ref<string | null>(null)
const lastNote = ref<string | null>(null)

const isLogin = computed(() => !!auth.token)

const currentStatusText = computed(() => {
  if (!isLogin.value) return '未登录'
  const map = ['未完成', '进行中', '已完成']
  return `当前：${map[selectedStatus.value] ?? ''}`
})

function formatDate(s?: string) {
  if (!s) return ''
  return new Date(s).toLocaleString()
}

function openExternal(url: string) {
  window.open(url, '_blank', 'noopener,noreferrer')
}

async function loadProblem(id: number) {
  const res = await api.get<ApiWrap<ProblemDto>>(`/api/problems/${id}`)
  problem.value = res.data.data
}

async function loadMyStatus() {
  if (!problem.value) return
  if (!auth.token) return
  const res = await api.get<ApiWrap<PageResult<UserProblemLogDto>>>('/api/me/problem-logs', {
    params: { page: 1, pageSize: 200 },
  })
  const found = res.data.data.items.find((x) => x.problemLinkId === problem.value?.id)
  if (found) {
    selectedStatus.value = found.status
    note.value = found.note ?? ''
    lastVisited.value = found.lastVisited ?? null
    completedAt.value = found.completedAt ?? null
    lastNote.value = found.note ?? null
  } else {
    selectedStatus.value = 0
    lastVisited.value = null
    completedAt.value = null
    lastNote.value = null
  }
}

async function saveStatus() {
  if (!problem.value) return
  saving.value = true
  try {
    await api.post(`/api/me/problem-logs/${problem.value.id}`, {
      status: selectedStatus.value,
      note: note.value || undefined,
    })
    toast.pushToast({ type: 'success', title: '保存成功', message: '状态已更新', timeoutMs: 2500 })
    lastNote.value = note.value || null
  } catch (e: any) {
    toast.pushToast({ type: 'error', title: '保存失败', message: e?.response?.data?.msg ?? '请重试', timeoutMs: 3000 })
  } finally {
    saving.value = false
  }
}

const route = useRoute()

onMounted(async () => {
  await auth.ensureLoaded()
  const id = Number(route.params.id)
  await loadProblem(id)
  await loadMyStatus()
})
</script>

