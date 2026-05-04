<template>
  <div>
    <header class="admin-page-head mb-4">
      <div>
        <h1 class="admin-page-title">题目链接管理</h1>
        <p class="admin-page-desc text-muted small mb-0">录入外部题目链接，并管理打卡入口</p>
      </div>
    </header>

    <div class="admin-panel mb-3">
      <div>
        <div class="fw-semibold mb-2">{{ editId ? '编辑题目' : '新增题目' }}</div>
        <div class="row g-3">
          <div class="col-12 col-md-6">
            <label class="form-label small">标题</label>
            <input v-model.trim="form.title" class="form-control" placeholder="例如：两数之和" />
          </div>
          <div class="col-12 col-md-6">
            <label class="form-label small">外部链接（http/https）</label>
            <input v-model.trim="form.externalUrl" class="form-control" placeholder="https://..." />
          </div>
          <div class="col-12 col-md-3">
            <label class="form-label small">平台</label>
            <select v-model="form.sourcePlatform" class="form-select">
              <option value="LeetCode">LeetCode</option>
              <option value="Luogu">Luogu</option>
              <option value="NowCoder">NowCoder</option>
            </select>
          </div>
          <div class="col-12 col-md-3">
            <label class="form-label small">难度</label>
            <select v-model="form.difficulty" class="form-select">
              <option value="EASY">EASY</option>
              <option value="MEDIUM">MEDIUM</option>
              <option value="HARD">HARD</option>
            </select>
          </div>
          <div class="col-12 col-md-6">
            <label class="form-label small">标签（逗号分隔）</label>
            <input v-model.trim="tagsInput" class="form-control" placeholder="例如：DP,Array,TwoPointers" />
          </div>
          <div class="col-12 col-md-4">
            <label class="form-label small">关联文章 ID（可空）</label>
            <input v-model.number="form.relatedArticleId" type="number" class="form-control" placeholder="例如：3" />
          </div>
          <div class="col-12 col-md-8">
            <label class="form-label small">摘要</label>
            <input v-model.trim="form.descriptionSummary" class="form-control" placeholder="一句话描述" />
          </div>

          <div class="col-12 d-flex justify-content-end gap-2">
            <button class="btn btn-outline-secondary" type="button" @click="resetForm">
              重置
            </button>
            <button class="btn btn-primary" :disabled="saving" @click="submit">
              <span v-if="saving">保存中...</span>
              <span v-else>{{ editId ? '更新题目' : '创建题目' }}</span>
            </button>
          </div>
        </div>
      </div>
    </div>

    <div class="d-flex justify-content-end gap-2 mb-2">
      <input class="form-control form-control-sm" style="max-width: 260px" v-model.trim="keyword" placeholder="搜索标题/摘要" />
      <button class="btn btn-primary btn-sm" :disabled="loading" @click="reload">
        <span v-if="loading">加载中...</span>
        <span v-else>查询</span>
      </button>
    </div>

    <div class="admin-panel admin-table-shell">
      <div class="table-responsive">
      <table class="table table-hover align-middle mb-0">
        <thead>
          <tr>
            <th>标题</th>
            <th>平台</th>
            <th>难度</th>
            <th>标签</th>
            <th>创建时间</th>
            <th class="text-end">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="p in list" :key="p.id">
            <td class="fw-semibold">{{ p.title }}</td>
            <td>{{ p.sourcePlatform }}</td>
            <td>
              <span :class="difficultyBadgeClass(p.difficulty)">{{ p.difficulty }}</span>
            </td>
            <td class="text-muted small">
              <span v-for="t in p.tags?.slice(0, 4)" :key="t" class="me-2">{{ t }}</span>
            </td>
            <td class="text-muted small">{{ formatDate(p.createdAt) }}</td>
            <td class="text-end">
              <div class="btn-group btn-group-sm">
                <button class="btn btn-outline-secondary" @click="startEdit(p)">编辑</button>
                <button class="btn btn-outline-danger" @click="remove(p.id)" :disabled="saving && editId === p.id">
                  删除
                </button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
      </div>
    </div>

    <Pagination :page="page" :page-size="pageSize" :total="total" @pageChange="(p) => (page = p, load())" />
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { api } from '@/api/client'
import Pagination from '@/components/ui/Pagination.vue'
import { useToastStore } from '@/stores/toast'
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
  relatedArticleId?: number | null
  descriptionSummary?: string
  createdAt: string
}

const toast = useToastStore()
const loading = ref(false)
const saving = ref(false)

const keyword = ref('')
const page = ref(1)
const pageSize = ref(8)
const total = ref(0)
const list = ref<ProblemDto[]>([])

const editId = ref<number | null>(null)
const tagsInput = ref('')

const form = reactive({
  title: '',
  externalUrl: '',
  sourcePlatform: 'LeetCode',
  difficulty: 'EASY',
  relatedArticleId: null as number | null,
  descriptionSummary: '',
})

async function load() {
  loading.value = true
  try {
    const res = await api.get<ApiWrap<PageResult<ProblemDto>>>('/api/admin/problems', {
      params: { page: page.value, pageSize: pageSize.value, keyword: keyword.value || undefined, tag: undefined },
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

function resetForm() {
  editId.value = null
  form.title = ''
  form.externalUrl = ''
  form.sourcePlatform = 'LeetCode'
  form.difficulty = 'EASY'
  form.relatedArticleId = null
  form.descriptionSummary = ''
  tagsInput.value = ''
}

function startEdit(p: ProblemDto) {
  editId.value = p.id
  form.title = p.title
  form.externalUrl = p.externalUrl
  form.sourcePlatform = p.sourcePlatform
  form.difficulty = p.difficulty
  form.relatedArticleId = p.relatedArticleId ?? null
  form.descriptionSummary = p.descriptionSummary ?? ''
  tagsInput.value = (p.tags ?? []).join(',')
}

function parseTags() {
  return tagsInput.value
    .split(',')
    .map((s) => s.trim())
    .filter(Boolean)
}

async function submit() {
  saving.value = true
  try {
    const payload = {
      title: form.title,
      externalUrl: form.externalUrl,
      sourcePlatform: form.sourcePlatform,
      difficulty: form.difficulty,
      tags: parseTags(),
      relatedArticleId: form.relatedArticleId,
      descriptionSummary: form.descriptionSummary,
    }
    if (editId.value) {
      await api.put(`/api/admin/problems/${editId.value}`, payload)
      toast.pushToast({ type: 'success', title: '更新成功', message: '题目已更新', timeoutMs: 2000 })
    } else {
      await api.post('/api/admin/problems', payload)
      toast.pushToast({ type: 'success', title: '创建成功', message: '题目已创建', timeoutMs: 2000 })
    }
    resetForm()
    await load()
  } catch (e: any) {
    toast.pushToast({ type: 'error', title: '保存失败', message: e?.response?.data?.msg ?? '请重试', timeoutMs: 3000 })
  } finally {
    saving.value = false
  }
}

async function remove(id: number) {
  if (!confirm('确定删除该题目吗？')) return
  saving.value = true
  try {
    await api.delete(`/api/admin/problems/${id}`)
    toast.pushToast({ type: 'success', title: '删除成功', message: '已删除题目', timeoutMs: 2000 })
    await load()
  } catch (e: any) {
    toast.pushToast({ type: 'error', title: '删除失败', message: e?.response?.data?.msg ?? '请重试', timeoutMs: 3000 })
  } finally {
    saving.value = false
  }
}

function formatDate(s?: string) {
  if (!s) return ''
  return new Date(s).toLocaleDateString()
}

onMounted(load)
</script>

