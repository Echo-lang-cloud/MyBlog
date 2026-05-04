<template>
  <div class="admin-draft-page">
    <header class="admin-page-head mb-4">
      <div class="d-flex flex-wrap align-items-start justify-content-between gap-3">
        <div class="min-w-0">
          <div class="mb-2">
            <RouterLink
              :to="{ name: 'adminArticles' }"
              class="btn btn-sm btn-outline-secondary admin-draft-back d-inline-flex align-items-center gap-2"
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
                <path d="M19 12H5M12 19l-7-7 7-7" />
              </svg>
              返回文章管理
            </RouterLink>
          </div>
          <h1 class="admin-page-title">草稿箱</h1>
          <p class="admin-page-desc text-muted small mb-0">
            未发布的草稿集中在此；点「继续编辑」将回到文章管理并打开该篇。
          </p>
        </div>
        <nav class="admin-article-hub flex-shrink-0 ms-lg-auto" aria-label="切换列表或写作">
          <span class="admin-article-hub__label">快捷</span>
          <div class="admin-article-hub__rail admin-article-hub__rail--with-cta" role="group">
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
            <RouterLink :to="{ name: 'adminArticles' }" class="admin-article-hub__link admin-article-hub__link--cta">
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
                <path d="M12 5v14M5 12h14" />
              </svg>
              新建文章
            </RouterLink>
          </div>
        </nav>
      </div>
    </header>

    <div class="admin-articles-toolbar admin-panel mb-2">
      <div class="d-flex flex-wrap align-items-center gap-2 gap-md-3 justify-content-between w-100">
        <span class="small fw-semibold text-secondary admin-draft-hint">仅显示未发布草稿</span>
        <div class="d-flex gap-2 flex-grow-1 admin-articles-search">
          <input
            v-model.trim="keyword"
            class="form-control form-control-sm"
            type="search"
            placeholder="搜索草稿标题…"
            autocomplete="off"
            @keydown.enter.prevent="reload"
          />
          <button class="btn btn-primary btn-sm flex-shrink-0" type="button" :disabled="loading" @click="reload">
            <span v-if="loading">加载中…</span>
            <span v-else>查询</span>
          </button>
        </div>
      </div>
    </div>

    <div class="admin-panel admin-table-shell admin-articles-list-panel">
      <div class="table-responsive admin-articles-table-scroll">
        <table class="table table-hover table-sm align-middle mb-0">
          <thead class="admin-articles-table-head">
            <tr>
              <th>标题</th>
              <th class="d-none d-md-table-cell">分类</th>
              <th class="d-none d-lg-table-cell">子分类</th>
              <th class="d-none d-sm-table-cell">保存时间</th>
              <th class="d-none d-md-table-cell text-end">阅读</th>
              <th class="text-end">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="a in list" :key="a.id">
              <td class="fw-semibold text-break">{{ a.title }}</td>
              <td class="d-none d-md-table-cell">{{ a.category }}</td>
              <td class="d-none d-lg-table-cell text-muted">{{ a.subCategory }}</td>
              <td class="d-none d-sm-table-cell text-muted small text-nowrap">{{ formatDate(a.createdAt) }}</td>
              <td class="d-none d-md-table-cell text-end">{{ a.viewCount }}</td>
              <td class="text-end text-nowrap">
                <div class="btn-group btn-group-sm">
                  <button class="btn btn-outline-secondary" type="button" @click="goContinueEdit(a.id)">
                    继续编辑
                  </button>
                  <button
                    class="btn btn-outline-danger"
                    type="button"
                    :disabled="deletingId === a.id"
                    @click="remove(a.id)"
                  >
                    删除
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      <p v-if="!loading && list.length === 0" class="text-muted small mb-0 px-3 py-3">草稿箱为空。</p>
    </div>

    <Pagination :page="page" :page-size="pageSize" :total="total" @pageChange="onPageChange" />
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { api } from '@/api/client'
import Pagination from '@/components/ui/Pagination.vue'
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
interface ArticleDto {
  id: number
  title: string
  category: string
  subCategory?: string
  viewCount: number
  createdAt: string
  published: boolean
}

const toast = useToastStore()
const router = useRouter()

const loading = ref(false)
const deletingId = ref<number | null>(null)
const keyword = ref('')
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const list = ref<ArticleDto[]>([])

async function load() {
  loading.value = true
  try {
    const res = await api.get<ApiWrap<PageResult<ArticleDto>>>('/api/admin/articles', {
      params: {
        page: page.value,
        pageSize: pageSize.value,
        keyword: keyword.value || undefined,
        published: false,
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

function goContinueEdit(id: number) {
  // 使用 history.state 传递 id，避免 ?edit= 与 replace 竞态导致表单被清空或重复触发 watch
  router.push({ name: 'adminArticles', state: { pendingEditArticleId: id } })
}

async function remove(id: number) {
  if (!confirm('确定删除该草稿吗？')) return
  deletingId.value = id
  try {
    await api.delete(`/api/admin/articles/${id}`)
    toast.pushToast({ type: 'success', title: '已删除', message: '草稿已移除', timeoutMs: 2000 })
    await load()
  } catch (e: any) {
    toast.pushToast({ type: 'error', title: '删除失败', message: e?.response?.data?.msg ?? '请重试', timeoutMs: 3000 })
  } finally {
    deletingId.value = null
  }
}

function formatDate(s?: string) {
  if (!s) return ''
  return new Date(s).toLocaleDateString()
}

function onPageChange(p: number) {
  page.value = p
  load()
}

onMounted(load)
</script>
