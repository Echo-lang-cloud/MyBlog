<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { resolveUploadUrl } from '@/utils/resolveUploadUrl'

const route = useRoute()
const auth = useAuthStore()

const isAdmin = computed(() => auth.user?.role === 'ADMIN')
const isLogin = computed(() => !!auth.token)
const displayName = computed(() => auth.user?.username ?? '')

const avatarSrc = computed(() => resolveUploadUrl(auth.user?.avatarUrl ?? null))
const avatarBroken = ref(false)

watch(
  () => auth.user?.avatarUrl,
  () => {
    avatarBroken.value = false
  },
)

const initials = computed(() => {
  const n = displayName.value.trim()
  if (!n) return '?'
  return n.length >= 2 ? n.slice(0, 2).toUpperCase() : n.toUpperCase()
})

/** 个人中心、文章、刷题导航与代码模版列表/详情：主栏加宽（blog-container-me），其余仍为阅读窄栏 */
const mainContainerClass = computed(() =>
  route.matched.some((r) => r.meta.blogMainWide) ? 'container blog-container-me' : 'container blog-container',
)

function navActive(path: string) {
  const p = route.path
  if (path === '/') return p === '/' || p === ''
  return p === path || p.startsWith(path + '/')
}

function logout() {
  auth.logout()
}
</script>

<template>
  <div class="blog-layout d-flex flex-column min-vh-100">
    <header class="blog-header border-bottom bg-white sticky-top">
      <nav class="navbar navbar-expand-lg navbar-light blog-navbar">
        <div class="container blog-navbar-container">
          <router-link class="navbar-brand blog-brand flex-shrink-0 me-2 me-lg-3 fw-bold text-dark" to="/">MyBlog</router-link>

          <button
            class="navbar-toggler border-0 shadow-none"
            type="button"
            data-bs-toggle="collapse"
            data-bs-target="#blogNav"
            aria-controls="blogNav"
            aria-expanded="false"
            aria-label="展开导航"
          >
            <span class="navbar-toggler-icon" />
          </button>

          <div id="blogNav" class="collapse navbar-collapse">
            <ul class="navbar-nav blog-navbar-nav mx-auto mb-2 mb-lg-0">
              <li class="nav-item">
                <router-link
                  class="nav-link blog-nav-link px-lg-2 px-xl-3"
                  :class="{ active: navActive('/') }"
                  to="/"
                >
                  博客主页
                </router-link>
              </li>
              <li class="nav-item">
                <router-link
                  class="nav-link blog-nav-link px-lg-2 px-xl-3"
                  :class="{ active: navActive('/articles') }"
                  to="/articles"
                >
                  所有文章
                </router-link>
              </li>
              <li class="nav-item">
                <router-link
                  class="nav-link blog-nav-link px-lg-2 px-xl-3"
                  :class="{ active: navActive('/problems') }"
                  to="/problems"
                >
                  刷题导航
                </router-link>
              </li>
              <li class="nav-item">
                <router-link
                  class="nav-link blog-nav-link px-lg-2 px-xl-3"
                  :class="{ active: navActive('/templates') }"
                  to="/templates"
                >
                  代码模版
                </router-link>
              </li>
              <li v-if="isLogin" class="nav-item">
                <router-link
                  class="nav-link blog-nav-link px-lg-2 px-xl-3"
                  :class="{ active: navActive('/me') }"
                  to="/me"
                >
                  个人中心
                </router-link>
              </li>
              <li v-if="isLogin && isAdmin" class="nav-item">
                <router-link
                  class="nav-link blog-nav-link px-lg-2 px-xl-3"
                  :class="{ active: navActive('/admin') }"
                  to="/admin"
                >
                  管理后台
                </router-link>
              </li>
            </ul>

            <div class="d-flex flex-shrink-0 flex-wrap align-items-center gap-2 ms-lg-2 mt-2 mt-lg-0">
              <template v-if="!isLogin">
                <router-link to="/login" class="btn btn-outline-secondary btn-sm">登录</router-link>
                <router-link to="/register" class="btn btn-primary btn-sm">注册</router-link>
              </template>
              <template v-else>
                <router-link
                  to="/me"
                  class="blog-nav-user text-decoration-none d-none d-sm-inline-flex align-items-center gap-2 min-w-0"
                  title="个人中心"
                >
                  <span
                    v-if="!avatarSrc || avatarBroken"
                    class="blog-nav-avatar blog-nav-avatar--placeholder"
                    aria-hidden="true"
                  >{{ initials }}</span>
                  <img
                    v-else
                    :src="avatarSrc"
                    alt=""
                    class="blog-nav-avatar"
                    width="32"
                    height="32"
                    decoding="async"
                    @error="avatarBroken = true"
                  />
                  <span class="blog-nav-user__name small text-dark text-truncate">{{ displayName }}</span>
                </router-link>
                <button type="button" class="btn btn-outline-secondary btn-sm" @click="logout">退出</button>
              </template>
            </div>
          </div>
        </div>
      </nav>
    </header>

    <main class="blog-main flex-grow-1 py-4 py-md-5">
      <div :class="mainContainerClass">
        <slot />
      </div>
    </main>

    <footer class="blog-footer border-top bg-white py-4 mt-auto">
      <div class="container blog-container text-center">
        <p class="small text-muted mb-1">Vue 3 · Bootstrap 5 · Markdown</p>
        <p class="small text-muted mb-0">布局灵感参考经典 Jekyll 个人博客排版（如 <a href="https://leopardpan.github.io/#blog" class="link-blog" rel="noopener noreferrer">leopardpan.github.io</a>）</p>
      </div>
    </footer>
  </div>
</template>
