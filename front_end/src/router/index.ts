import { createRouter, createWebHistory } from 'vue-router'

import { useAuthStore } from '@/stores/auth'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/', name: 'home', component: () => import('@/pages/Home.vue') },
    {
      path: '/articles',
      name: 'articles',
      meta: { blogMainWide: true },
      component: () => import('@/pages/articles/ArticleList.vue'),
    },
    {
      path: '/articles/:id',
      name: 'articleDetail',
      meta: { blogMainWide: true },
      component: () => import('@/pages/articles/ArticleDetail.vue'),
    },
    {
      path: '/problems',
      name: 'problems',
      meta: { blogMainWide: true },
      component: () => import('@/pages/problems/ProblemList.vue'),
    },
    {
      path: '/problems/:id',
      name: 'problemDetail',
      meta: { blogMainWide: true },
      component: () => import('@/pages/problems/ProblemDetail.vue'),
    },
    {
      path: '/templates',
      name: 'templates',
      meta: { blogMainWide: true },
      component: () => import('@/pages/templates/TemplateList.vue'),
    },
    {
      path: '/templates/:id',
      name: 'templateDetail',
      meta: { blogMainWide: true },
      component: () => import('@/pages/templates/TemplateDetail.vue'),
    },
    { path: '/login', name: 'login', meta: { layout: 'blank' }, component: () => import('@/pages/auth/Login.vue') },
    { path: '/register', name: 'register', meta: { layout: 'blank' }, component: () => import('@/pages/auth/Register.vue') },
    {
      path: '/me',
      name: 'me',
      meta: { requiresAuth: true, blogMainWide: true },
      component: () => import('@/pages/me/MyCenter.vue'),
    },

    {
      path: '/admin',
      component: () => import('@/components/layout/AdminLayout.vue'),
      meta: { requiresAuth: true, requiresAdmin: true, adminLayout: true },
      children: [
        { path: '', name: 'adminOverview', component: () => import('@/pages/admin/AdminOverview.vue') },
        {
          path: 'articles/published',
          name: 'adminArticlePublished',
          component: () => import('@/pages/admin/AdminArticlePublished.vue'),
        },
        {
          path: 'articles/drafts',
          name: 'adminArticleDrafts',
          component: () => import('@/pages/admin/AdminArticleDrafts.vue'),
        },
        { path: 'articles', name: 'adminArticles', component: () => import('@/pages/admin/AdminArticles.vue') },
        { path: 'problems', name: 'adminProblems', component: () => import('@/pages/admin/AdminProblems.vue') },
        { path: 'templates', name: 'adminTemplates', component: () => import('@/pages/admin/AdminTemplates.vue') },
        { path: 'users', name: 'adminUsers', component: () => import('@/pages/admin/AdminUsers.vue') },
      ],
    },
  ],
})

router.beforeEach(async (to) => {
  const auth = useAuthStore()
  const needsAuth = to.matched.some((r) => r.meta.requiresAuth)
  const needsAdmin = to.matched.some((r) => r.meta.requiresAdmin)

  if (needsAuth) {
    if (!auth.token) {
      return { name: 'login', query: { redirect: to.fullPath } }
    }
    await auth.ensureLoaded()
  }
  if (needsAdmin) {
    if (auth.user?.role !== 'ADMIN') return { name: 'articles' }
  }
  return true
})

export default router
