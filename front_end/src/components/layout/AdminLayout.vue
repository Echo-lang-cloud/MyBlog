<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Offcanvas } from 'bootstrap'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const OFFCANVAS_ID = 'adminNavOffcanvas'

/** 桌面端不挂载 Offcanvas，避免 fixed 层叠 / 残留遮罩盖住主内容；窄屏再挂载 */
const mqLgUp = window.matchMedia('(min-width: 992px)')
const isLgUp = ref(mqLgUp.matches)

function cleanupOffcanvasArtifacts() {
  const el = document.getElementById(OFFCANVAS_ID)
  if (el) Offcanvas.getInstance(el)?.hide()
  document.querySelectorAll('.offcanvas-backdrop').forEach((node) => node.remove())
  document.body.style.removeProperty('overflow')
  document.body.style.removeProperty('padding-right')
}

const displayName = computed(() => auth.user?.username ?? '管理员')
const initials = computed(() => {
  const n = displayName.value.trim()
  if (!n) return 'AD'
  return n.length >= 2 ? n.slice(0, 2).toUpperCase() : n.toUpperCase()
})

interface AdminNavItem {
  to: string
  label: string
  exact?: boolean
}

const navItems: AdminNavItem[] = [
  { to: '/admin', label: '概览', exact: true },
  { to: '/admin/articles', label: '文章管理' },
  { to: '/admin/problems', label: '题目管理' },
  { to: '/admin/templates', label: '模版管理' },
  { to: '/admin/users', label: '用户管理' },
]

function linkActive(to: string, exact?: boolean) {
  const p = route.path
  if (exact) return p === '/admin' || p === '/admin/'
  return p === to || p.startsWith(`${to}/`)
}

function hideOffcanvas() {
  const el = document.getElementById(OFFCANVAS_ID)
  if (el) Offcanvas.getInstance(el)?.hide()
}

watch(
  () => route.fullPath,
  () => hideOffcanvas(),
)

function onMqChange() {
  isLgUp.value = mqLgUp.matches
  if (isLgUp.value) cleanupOffcanvasArtifacts()
}

onMounted(() => {
  mqLgUp.addEventListener('change', onMqChange)
  if (isLgUp.value) cleanupOffcanvasArtifacts()
})

onUnmounted(() => {
  mqLgUp.removeEventListener('change', onMqChange)
  cleanupOffcanvasArtifacts()
})

function logout() {
  hideOffcanvas()
  auth.logout()
}

function goSite() {
  hideOffcanvas()
  router.push('/')
}
</script>

<template>
  <div class="admin-shell d-flex min-vh-100">
    <aside class="admin-sidebar d-none d-lg-flex flex-column">
      <div class="admin-sidebar__brand px-3 pt-4 pb-3">
        <div class="fw-bold admin-sidebar__title">管理后台</div>
        <div class="admin-sidebar__subtitle small">Personal Website</div>
      </div>

      <nav class="admin-sidebar__nav flex-grow-1 px-2" aria-label="后台主导航">
        <router-link
          v-for="item in navItems"
          :key="item.to"
          v-slot="{ href, navigate }"
          :to="item.to"
          custom
        >
          <a
            :href="href"
            class="admin-sidebar__link"
            :class="{ 'admin-sidebar__link--active': linkActive(item.to, item.exact) }"
            @click.prevent="navigate()"
          >
          <span class="admin-sidebar__icon" aria-hidden="true">
            <svg v-if="item.label === '概览'" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.75">
              <path stroke-linecap="round" stroke-linejoin="round" d="M3.75 6A2.25 2.25 0 016 3.75h2.25A2.25 2.25 0 0110.5 6v2.25a2.25 2.25 0 01-2.25 2.25H6a2.25 2.25 0 01-2.25-2.25V6zM3.75 15.75A2.25 2.25 0 016 13.5h2.25a2.25 2.25 0 012.25 2.25V18a2.25 2.25 0 01-2.25 2.25H6A2.25 2.25 0 013.75 18v-2.25zM13.5 6a2.25 2.25 0 012.25-2.25H18A2.25 2.25 0 0120.25 6v2.25A2.25 2.25 0 0118 10.5h-2.25a2.25 2.25 0 01-2.25-2.25V6zM13.5 15.75a2.25 2.25 0 012.25-2.25H18a2.25 2.25 0 012.25 2.25V18A2.25 2.25 0 0118 20.25h-2.25A2.25 2.25 0 0113.5 18v-2.25z" />
            </svg>
            <svg v-else-if="item.label === '文章管理'" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.75">
              <path stroke-linecap="round" stroke-linejoin="round" d="M19.5 14.25v-2.625a3.375 3.375 0 00-3.375-3.375h-1.5A1.125 1.125 0 0113.5 7.125v-1.5a3.375 3.375 0 00-3.375-3.375H8.25m2.25 18H18a2.25 2.25 0 002.25-2.25V8.25A2.25 2.25 0 0018 6H9a2.25 2.25 0 00-2.25 2.25v13.5A2.25 2.25 0 004.5 21z" />
            </svg>
            <svg v-else-if="item.label === '题目管理'" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.75">
              <path stroke-linecap="round" stroke-linejoin="round" d="M13.19 8.688a4.5 4.5 0 011.242 7.244l-4.5 4.5a4.5 4.5 0 01-6.364-6.364l1.757-1.757m13.35-.622l1.757-1.757a4.5 4.5 0 00-6.364-6.364l-4.5 4.5a4.5 4.5 0 001.242 7.244" />
            </svg>
            <svg v-else-if="item.label === '模版管理'" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.75">
              <path stroke-linecap="round" stroke-linejoin="round" d="M17.25 6.75L22.5 12l-5.25 5.25m-10.5 0L1.5 12l5.25-5.25m7.5-3l-4.5 16.5" />
            </svg>
            <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.75">
              <path stroke-linecap="round" stroke-linejoin="round" d="M15 19.128a9.38 9.38 0 002.625.372 9.337 9.337 0 004.121-.952 4.125 4.125 0 00-7.533-2.493M15 19.128v-.003c0-1.113-.285-2.16-.786-3.07M15 19.128v.106A12.318 12.318 0 018.624 21c-2.331 0-4.512-.645-6.374-1.766l-.001-.109a6.375 6.375 0 0111.964-3.07M12 6.375a3.375 3.375 0 11-6.75 0 3.375 3.375 0 016.75 0zm8.25 2.25a2.625 2.625 0 11-5.25 0 2.625 2.625 0 015.25 0z" />
            </svg>
          </span>
          {{ item.label }}
          </a>
        </router-link>
      </nav>

      <div class="admin-sidebar__foot px-3 py-3 mt-auto border-top">
        <div class="d-flex align-items-center gap-2 mb-2">
          <div class="admin-user-avatar" aria-hidden="true">{{ initials }}</div>
          <div class="text-truncate small fw-semibold">{{ displayName }}</div>
        </div>
        <button type="button" class="btn btn-admin-ghost btn-sm w-100 mb-2" @click="goSite">返回站点</button>
        <button type="button" class="btn btn-outline-secondary btn-sm w-100" @click="logout">退出登录</button>
      </div>
    </aside>

    <div
      v-if="!isLgUp"
      :id="OFFCANVAS_ID"
      class="offcanvas offcanvas-start admin-offcanvas"
      tabindex="-1"
      aria-labelledby="adminOffcanvasLabel"
    >
      <div class="offcanvas-header border-bottom">
        <div id="adminOffcanvasLabel" class="offcanvas-title fw-bold">管理后台</div>
        <button type="button" class="btn-close" data-bs-dismiss="offcanvas" aria-label="关闭" />
      </div>
      <div class="offcanvas-body d-flex flex-column p-0">
        <nav class="admin-sidebar__nav flex-grow-1 px-2 pt-2" aria-label="后台导航（移动端）">
          <router-link
            v-for="item in navItems"
            :key="`m-${item.to}`"
            v-slot="{ href, navigate }"
            :to="item.to"
            custom
          >
            <a
              :href="href"
              class="admin-sidebar__link"
              data-bs-dismiss="offcanvas"
              :class="{ 'admin-sidebar__link--active': linkActive(item.to, item.exact) }"
              @click.prevent="navigate()"
            >
              {{ item.label }}
            </a>
          </router-link>
        </nav>
        <div class="admin-sidebar__foot px-3 py-3 border-top">
          <div class="small text-muted mb-2">{{ displayName }}</div>
          <button type="button" class="btn btn-admin-ghost btn-sm w-100 mb-2" data-bs-dismiss="offcanvas" @click="goSite">
            返回站点
          </button>
          <button type="button" class="btn btn-outline-secondary btn-sm w-100" data-bs-dismiss="offcanvas" @click="logout">
            退出登录
          </button>
        </div>
      </div>
    </div>

    <div class="admin-stage flex-grow-1 d-flex flex-column min-vh-100 min-w-0">
      <header class="admin-topbar d-lg-none align-items-center gap-2 px-3 py-2 border-bottom bg-white">
        <button
          class="btn btn-light border admin-menu-btn"
          type="button"
          data-bs-toggle="offcanvas"
          data-bs-target="#adminNavOffcanvas"
          aria-controls="adminNavOffcanvas"
          aria-label="打开菜单"
        >
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path stroke-linecap="round" d="M4 6h16M4 12h16M4 18h16" />
          </svg>
        </button>
        <span class="fw-semibold text-truncate">管理后台</span>
      </header>

      <main class="admin-main flex-grow-1">
        <router-view />
      </main>
    </div>
  </div>
</template>
