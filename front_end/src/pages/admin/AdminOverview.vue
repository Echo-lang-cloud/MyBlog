<template>
  <div class="admin-overview">
    <header class="admin-page-head mb-4">
      <div class="admin-page-head__lead">
        <div class="d-flex align-items-center gap-2 flex-wrap">
          <span class="admin-page-icon" aria-hidden="true">
            <svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" stroke-width="1.75">
              <path stroke-linecap="round" stroke-linejoin="round" d="M3.75 6A2.25 2.25 0 016 3.75h2.25A2.25 2.25 0 0110.5 6v2.25a2.25 2.25 0 01-2.25 2.25H6a2.25 2.25 0 01-2.25-2.25V6z" />
            </svg>
          </span>
          <h1 class="admin-page-title mb-0">概览</h1>
        </div>
        <p class="admin-page-desc text-muted small mb-0 mt-1">查看网站整体数据概况</p>
      </div>
    </header>

    <div v-if="loading" class="text-muted py-5 text-center">加载统计数据…</div>

    <template v-else>
      <div class="row g-3 g-xl-4 mb-4">
        <div class="col-6 col-xl-3">
          <div class="admin-stat-card admin-stat-card--blue">
            <div>
              <div class="admin-stat-label">文章总数</div>
              <div class="admin-stat-value">{{ stats.articles }}</div>
            </div>
            <div class="admin-stat-icon-wrap admin-stat-icon-wrap--blue" aria-hidden="true">
              <svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" stroke-width="1.75">
                <path stroke-linecap="round" stroke-linejoin="round" d="M19.5 14.25v-2.625a3.375 3.375 0 00-3.375-3.375h-1.5A1.125 1.125 0 0113.5 7.125v-1.5a3.375 3.375 0 00-3.375-3.375H8.25m2.25 18H18a2.25 2.25 0 002.25-2.25V8.25A2.25 2.25 0 0018 6H9a2.25 2.25 0 00-2.25 2.25v13.5A2.25 2.25 0 004.5 21z" />
              </svg>
            </div>
          </div>
        </div>
        <div class="col-6 col-xl-3">
          <div class="admin-stat-card admin-stat-card--green">
            <div>
              <div class="admin-stat-label">题目总数</div>
              <div class="admin-stat-value">{{ stats.problems }}</div>
            </div>
            <div class="admin-stat-icon-wrap admin-stat-icon-wrap--green" aria-hidden="true">
              <svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" stroke-width="1.75">
                <path stroke-linecap="round" stroke-linejoin="round" d="M13.19 8.688a4.5 4.5 0 011.242 7.244l-4.5 4.5a4.5 4.5 0 01-6.364-6.364l1.757-1.757m13.35-.622l1.757-1.757a4.5 4.5 0 00-6.364-6.364l-4.5 4.5a4.5 4.5 0 001.242 7.244" />
              </svg>
            </div>
          </div>
        </div>
        <div class="col-6 col-xl-3">
          <div class="admin-stat-card admin-stat-card--purple">
            <div>
              <div class="admin-stat-label">模版数量</div>
              <div class="admin-stat-value">{{ stats.templates }}</div>
            </div>
            <div class="admin-stat-icon-wrap admin-stat-icon-wrap--purple" aria-hidden="true">
              <svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" stroke-width="1.75">
                <path stroke-linecap="round" stroke-linejoin="round" d="M17.25 6.75L22.5 12l-5.25 5.25m-10.5 0L1.5 12l5.25-5.25m7.5-3l-4.5 16.5" />
              </svg>
            </div>
          </div>
        </div>
        <div class="col-6 col-xl-3">
          <div class="admin-stat-card admin-stat-card--orange">
            <div>
              <div class="admin-stat-label">总阅读量</div>
              <div class="admin-stat-value">{{ viewsDisplay }}</div>
            </div>
            <div class="admin-stat-icon-wrap admin-stat-icon-wrap--orange" aria-hidden="true">
              <svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" stroke-width="1.75">
                <path stroke-linecap="round" stroke-linejoin="round" d="M2.036 12.322a1.012 1.012 0 010-.639C3.423 7.51 7.36 4.5 12 4.5c4.638 0 8.573 3.007 9.963 7.178.07.207.07.431 0 .639C20.577 16.49 16.64 19.5 12 19.5c-4.638 0-8.573-3.007-9.963-7.178z" />
                <path stroke-linecap="round" stroke-linejoin="round" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
              </svg>
            </div>
          </div>
        </div>
      </div>

      <section class="admin-welcome-banner mb-4">
        <h2 class="admin-welcome-banner__title">欢迎使用管理后台</h2>
        <p class="admin-welcome-banner__desc mb-3">
          在此维护文章、题目外链与代码模版，数据将即时反映在站点前台。
        </p>
        <div class="d-flex flex-wrap gap-2">
          <router-link to="/admin/articles" class="btn btn-admin-banner btn-sm">管理文章</router-link>
          <router-link to="/admin/problems" class="btn btn-admin-banner btn-sm">管理题目</router-link>
        </div>
      </section>

      <div class="row g-3 g-lg-4">
        <div class="col-lg-6">
          <div class="admin-panel h-100">
            <div class="admin-panel__title">快速操作</div>
            <ul class="list-unstyled mb-0 admin-quick-list">
              <li>
                <router-link to="/admin/articles" class="admin-quick-item">
                  <span class="admin-quick-item__icon" aria-hidden="true">
                    <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.75">
                      <path stroke-linecap="round" stroke-linejoin="round" d="M12 4.5v15m7.5-7.5h-15" />
                    </svg>
                  </span>
                  新建 / 编辑文章
                </router-link>
              </li>
              <li>
                <router-link to="/admin/problems" class="admin-quick-item">
                  <span class="admin-quick-item__icon" aria-hidden="true">
                    <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.75">
                      <path stroke-linecap="round" stroke-linejoin="round" d="M12 4.5v15m7.5-7.5h-15" />
                    </svg>
                  </span>
                  录入题目链接
                </router-link>
              </li>
              <li>
                <router-link to="/admin/templates" class="admin-quick-item">
                  <span class="admin-quick-item__icon" aria-hidden="true">
                    <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.75">
                      <path stroke-linecap="round" stroke-linejoin="round" d="M12 4.5v15m7.5-7.5h-15" />
                    </svg>
                  </span>
                  添加代码模版
                </router-link>
              </li>
            </ul>
          </div>
        </div>
        <div class="col-lg-6">
          <div class="admin-panel h-100">
            <div class="admin-panel__title">提示</div>
            <ul class="admin-tip-list small text-muted mb-0">
              <li>文章支持 Markdown，可使用导入 .md 快速填充正文。</li>
              <li>题目仅存储外链与元数据，打卡进度在用户侧记录。</li>
              <li>模版可被前台一键复制，适合沉淀常用算法骨架。</li>
              <li>用户管理用于封禁与重置密码，请谨慎操作。</li>
            </ul>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { api } from '@/api/client'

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

interface ArticleRow {
  viewCount?: number
}

const loading = ref(true)
const stats = ref({ articles: 0, problems: 0, templates: 0, users: 0 })
const totalViews = ref(0)
const viewsCapped = ref(false)

const viewsDisplay = computed(() => {
  if (viewsCapped.value) return `${totalViews.value.toLocaleString()}+`
  return totalViews.value.toLocaleString()
})

async function fetchTotal(url: string) {
  try {
    const res = await api.get<ApiWrap<PageResult<unknown>>>(url, { params: { page: 1, pageSize: 1 } })
    return res.data.data.total
  } catch {
    return 0
  }
}

async function load() {
  loading.value = true
  try {
    const [articles, problems, templates, users] = await Promise.all([
      fetchTotal('/api/admin/articles'),
      fetchTotal('/api/admin/problems'),
      fetchTotal('/api/admin/templates'),
      fetchTotal('/api/admin/users'),
    ])
    stats.value = { articles, problems, templates, users }

    totalViews.value = 0
    viewsCapped.value = false
    if (articles <= 0) return

    const cap = Math.min(articles, 800)
    try {
      const res = await api.get<ApiWrap<PageResult<ArticleRow>>>('/api/admin/articles', {
        params: { page: 1, pageSize: cap },
      })
      const items = res.data.data.items
      totalViews.value = items.reduce((s, a) => s + (a.viewCount ?? 0), 0)
      viewsCapped.value = articles > cap
    } catch {
      totalViews.value = 0
    }
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>
