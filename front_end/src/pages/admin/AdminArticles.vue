<template>
  <div>
    <header class="admin-page-head mb-4">
      <div class="d-flex flex-wrap align-items-start justify-content-between gap-3">
        <div class="min-w-0">
          <h1 class="admin-page-title">文章管理</h1>
          <p class="admin-page-desc text-muted small mb-0">
            在此撰写与编辑正文；查看与管理列表请分别进入「已发布」或「草稿箱」。
          </p>
        </div>
        <nav class="admin-article-hub flex-shrink-0 ms-lg-auto" aria-label="文章列表入口">
          <span class="admin-article-hub__label">列表</span>
          <div class="admin-article-hub__rail" role="group">
            <RouterLink
              :to="{ name: 'adminArticlePublished' }"
              class="admin-article-hub__link admin-article-hub__link--published"
            >
              <svg
                width="16"
                height="16"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                stroke-width="2"
                stroke-linecap="round"
                stroke-linejoin="round"
                aria-hidden="true"
              >
                <circle cx="12" cy="12" r="10" />
                <path d="M9 12l2 2 4-4" />
              </svg>
              已发布
            </RouterLink>
            <RouterLink
              :to="{ name: 'adminArticleDrafts' }"
              class="admin-article-hub__link admin-article-hub__link--drafts"
            >
              <svg
                width="16"
                height="16"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                stroke-width="2"
                stroke-linecap="round"
                stroke-linejoin="round"
                aria-hidden="true"
              >
                <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" />
                <polyline points="14 2 14 8 20 8" />
                <line x1="16" y1="13" x2="8" y2="13" />
                <line x1="16" y1="17" x2="8" y2="17" />
                <polyline points="10 9 9 9 8 9" />
              </svg>
              草稿箱
            </RouterLink>
          </div>
        </nav>
      </div>
    </header>

    <div class="admin-panel admin-write-editor mb-3">
      <div class="admin-write-mode px-3 px-lg-4 py-2">
        {{ editId ? '编辑文章' : '写文章' }}
      </div>
      <div class="row g-0 admin-write-layout">
        <div class="col-12 col-lg-9 col-xl-9 admin-write-main">
          <div class="px-3 px-lg-4 pt-3 pt-lg-4">
            <label class="visually-hidden" for="admin-article-title">文章标题</label>
            <input
              id="admin-article-title"
              v-model.trim="form.title"
              class="admin-write-title"
              type="text"
              placeholder="请输入标题（概括全文）"
              maxlength="200"
              autocomplete="off"
            />
          </div>
          <div class="admin-write-toolbar px-3 px-lg-4">
            <span class="admin-write-toolbar__hint">正文 · 支持 Markdown</span>
            <div class="d-flex flex-wrap align-items-center gap-2">
              <div class="btn-group btn-group-sm admin-write-view-toggle" role="group" aria-label="正文显示方式">
                <button
                  type="button"
                  class="btn btn-outline-secondary"
                  :class="{ active: bodyViewMode === 'edit' }"
                  :aria-pressed="bodyViewMode === 'edit'"
                  @click="bodyViewMode = 'edit'"
                >
                  源码
                </button>
                <button
                  type="button"
                  class="btn btn-outline-secondary"
                  :class="{ active: bodyViewMode === 'preview' }"
                  :aria-pressed="bodyViewMode === 'preview'"
                  @click="bodyViewMode = 'preview'"
                >
                  预览
                </button>
              </div>
              <label class="btn btn-sm btn-outline-secondary admin-write-toolbar__btn mb-0">
                <svg
                  width="16"
                  height="16"
                  viewBox="0 0 24 24"
                  fill="none"
                  stroke="currentColor"
                  stroke-width="2"
                  stroke-linecap="round"
                  stroke-linejoin="round"
                  aria-hidden="true"
                >
                  <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4" />
                  <polyline points="17 8 12 3 7 8" />
                  <line x1="12" y1="3" x2="12" y2="15" />
                </svg>
                导入 .md
                <input type="file" accept=".md,.txt" class="visually-hidden" @change="handleFileUpload" />
              </label>
            </div>
          </div>
          <div class="px-3 px-lg-4 pb-3 pb-lg-4 flex-grow-1 d-flex flex-column">
            <label class="visually-hidden" for="admin-article-body">正文 Markdown 源码</label>
            <textarea
              v-show="bodyViewMode === 'edit'"
              id="admin-article-body"
              v-model="form.content"
              class="admin-write-textarea flex-grow-1"
              rows="22"
              placeholder="在此输入 Markdown，或使用「导入 .md」…"
            />
            <div
              v-show="bodyViewMode === 'preview'"
              class="admin-write-preview flex-grow-1"
              role="region"
              aria-label="正文预览"
              tabindex="0"
            >
              <p v-if="!form.content.trim()" class="text-muted small mb-0 py-5 text-center px-3">
                暂无正文，请先输入或导入 Markdown。
              </p>
              <MarkdownView v-else variant="compact" :content="form.content" />
            </div>
            <div class="d-flex flex-wrap justify-content-between gap-2 small text-muted mt-2 mb-0">
              <span v-if="bodyViewMode === 'edit'">支持公式、代码块等；导入后将默认以预览展示，可随时切回「源码」修改。</span>
              <span v-else>当前为渲染效果；保存仍以左侧 Markdown 为准，请用「源码」编辑正文。</span>
              <span class="text-nowrap fw-medium" aria-live="polite">{{ contentStats }}</span>
            </div>
          </div>
        </div>
        <aside class="col-12 col-lg-3 col-xl-3 admin-write-aside">
          <div class="admin-write-aside-inner">
            <div class="admin-write-aside__head">发布设置</div>

            <div class="admin-write-field">
              <label class="form-label" for="admin-article-category">分类</label>
              <select id="admin-article-category" v-model="form.category" class="form-select">
                <option v-for="c in categorySelectOptions" :key="c" :value="c">{{ c }}</option>
              </select>
            </div>

            <div class="admin-write-field">
              <label class="form-label" for="admin-article-sub">子分类</label>
              <input
                id="admin-article-sub"
                v-model.trim="form.subCategory"
                class="form-control"
                type="text"
                placeholder="例如：动态规划"
                autocomplete="off"
              />
            </div>

            <div class="admin-write-publish-row">
              <span class="small fw-semibold text-secondary">可见性</span>
              <div class="form-check form-switch mb-0">
                <input id="pub" v-model="form.isPublished" class="form-check-input" type="checkbox" role="switch" />
                <label class="form-check-label small" for="pub">立即发布</label>
              </div>
            </div>

            <div class="admin-write-actions">
              <button class="btn btn-outline-secondary" type="button" @click="cancelEdit">
                {{ editId ? '取消编辑' : '清空表单' }}
              </button>
              <button class="btn btn-primary" type="button" :disabled="saving" @click="submit">
                <span v-if="saving">保存中…</span>
                <span v-else>{{ editId ? '更新文章' : '发布文章' }}</span>
              </button>
            </div>
          </div>
        </aside>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import MarkdownView from '@/components/markdown/MarkdownView.vue'
import { api } from '@/api/client'
import { useToastStore } from '@/stores/toast'

interface ApiWrap<T> {
  code: number
  msg: string
  data: T
}
interface ArticleDto {
  id: number
  title: string
  category: string
  subCategory?: string
  viewCount: number
  createdAt: string
  published?: boolean
  /** 部分序列化配置可能输出 isPublished */
  isPublished?: boolean
  content?: string
}

const toast = useToastStore()
const route = useRoute()
const router = useRouter()

const saving = ref(false)
const bodyViewMode = ref<'edit' | 'preview'>('edit')

const editId = ref<number | null>(null)

const CATEGORY_OPTIONS = ['学习', '技巧', '校内知识'] as const

const form = reactive({
  title: '',
  content: '',
  category: '学习',
  subCategory: '',
  isPublished: true,
})

const categorySelectOptions = computed(() => {
  const set = new Set<string>([...CATEGORY_OPTIONS])
  if (form.category && !set.has(form.category)) set.add(form.category)
  return [...set]
})

const contentStats = computed(() => {
  const chars = [...form.content].length
  const lines = form.content ? form.content.split('\n').length : 0
  return `共 ${chars} 字 · ${lines} 行`
})

function clearEditQuery() {
  if (!('edit' in route.query)) return
  const q = { ...route.query }
  delete q.edit
  router.replace({ path: route.path, query: q })
}

// 【修改】取消/清空逻辑
function cancelEdit() {
  editId.value = null
  form.title = ''
  form.content = ''
  form.category = '学习'
  form.subCategory = ''
  form.isPublished = true
  bodyViewMode.value = 'edit'
  clearEditQuery()
}

// 【新增】处理文件上传
function handleFileUpload(event: Event) {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]

  if (!file) return

  if (!file.name.endsWith('.md') && !file.name.endsWith('.txt')) {
    toast.pushToast({ type: 'warning', title: '格式错误', message: '请上传 .md 或 .txt 文件', timeoutMs: 3000 })
    target.value = ''
    return
  }

  const reader = new FileReader()
  reader.onload = (e) => {
    const text = e.target?.result as string

    // 1. 填充内容
    form.content = text
    bodyViewMode.value = 'preview'

    // 2. 如果标题为空，尝试使用文件名作为标题
    if (!form.title) {
      form.title = file.name.replace(/\.(md|txt)$/, '')
    }

    toast.pushToast({
      type: 'success',
      title: '导入成功',
      message: '已切换为预览模式，可点「源码」继续编辑 Markdown。',
      timeoutMs: 2800,
    })
  }

  reader.onerror = () => {
    toast.pushToast({ type: 'error', title: '读取失败', message: '无法读取文件内容', timeoutMs: 3000 })
  }

  reader.readAsText(file, 'UTF-8')
  // 清空 input 以便下次能选择相同文件
  target.value = ''
}

async function startEditById(id: number) {
  if (!Number.isFinite(id) || id <= 0) return

  try {
    const res = await api.get<ApiWrap<ArticleDto>>(`/api/admin/articles/${id}`)
    const body = res.data
    if (body.code !== 0 || body.data == null) {
      throw new Error(body.msg || '接口未返回文章数据')
    }
    const d = body.data
    editId.value = d.id
    form.title = d.title
    form.category = d.category
    form.subCategory = d.subCategory || ''
    form.isPublished = typeof d.published === 'boolean' ? d.published : Boolean(d.isPublished)
    form.content = d.content ?? ''
    bodyViewMode.value = 'edit'
    window.scrollTo({ top: 0, behavior: 'smooth' })
  } catch (e: any) {
    toast.pushToast({
      type: 'error',
      title: '加载失败',
      message: e?.message ?? e?.response?.data?.msg ?? '无法获取文章内容',
      timeoutMs: 3000,
    })
  }
}

async function submit() {
  if (!form.title) {
    toast.pushToast({ type: 'warning', title: '提示', message: '请输入文章标题', timeoutMs: 2000 })
    return
  }
  if (!form.content) {
    toast.pushToast({ type: 'warning', title: '提示', message: '请输入文章内容', timeoutMs: 2000 })
    return
  }

  saving.value = true
  try {
    const payload = {
      title: form.title,
      content: form.content,
      category: form.category,
      subCategory: form.subCategory,
      published: form.isPublished,
    }
    if (editId.value) {
      await api.put(`/api/admin/articles/${editId.value}`, payload)
      toast.pushToast({ type: 'success', title: '更新成功', message: '文章已更新', timeoutMs: 2000 })
    } else {
      await api.post('/api/admin/articles', payload)
      toast.pushToast({ type: 'success', title: '创建成功', message: '文章已创建', timeoutMs: 2000 })
    }
    cancelEdit() // 提交成功后重置表单
  } catch (e: any) {
    toast.pushToast({ type: 'error', title: '保存失败', message: e?.response?.data?.msg ?? '请重试', timeoutMs: 3000 })
  } finally {
    saving.value = false
  }
}

function consumePendingEditFromHistory(): number | null {
  const st = history.state as { pendingEditArticleId?: unknown }
  const raw = st?.pendingEditArticleId
  const id = typeof raw === 'number' ? raw : Number(raw)
  if (!Number.isFinite(id) || id <= 0) return null
  return id
}

onMounted(async () => {
  const pendingId = consumePendingEditFromHistory()
  if (pendingId != null) {
    await startEditById(pendingId)
    await router.replace({ name: 'adminArticles' })
  }
})
</script>
