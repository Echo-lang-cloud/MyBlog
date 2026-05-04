<template>
  <div class="auth-page">
    <div class="auth-split">
      <aside class="auth-split__brand d-none d-md-flex">
        <div>
          <router-link to="/" class="d-inline-flex align-items-center gap-3 text-decoration-none">
            <span class="auth-split__logo" aria-hidden="true" />
            <span class="auth-split__brand-title">MyBlog</span>
          </router-link>
          <p class="auth-split__brand-lead">
            登录后可同步文章阅读、刷题打卡与评论。JWT 无状态鉴权，退出即清除本地令牌。
          </p>
        </div>
        <div class="auth-split__brand-footer">
          <router-link to="/" class="auth-brand-back">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
              <path d="M19 12H5M12 19l-7-7 7-7" />
            </svg>
            返回首页
          </router-link>
        </div>
      </aside>

      <div class="auth-split__main">
        <div class="auth-mobile-brand d-md-none mb-4">
          <router-link to="/" class="d-inline-flex align-items-center gap-2 text-decoration-none text-body">
            <span class="auth-split__logo" aria-hidden="true" />
            <span class="fw-bold">MyBlog</span>
          </router-link>
        </div>

        <header class="mb-4">
          <h1 class="auth-form-title mb-2">登录</h1>
          <p class="auth-form-hint mb-0">使用用户名与密码进入站点；管理员与普通用户权限由后端角色决定。</p>
        </header>

        <form @submit.prevent="onSubmit">
          <div class="mb-3 auth-field">
            <label class="form-label" for="login-username">用户名</label>
            <input
              id="login-username"
              v-model.trim="username"
              class="form-control"
              type="text"
              placeholder="输入用户名"
              autocomplete="username"
              required
            />
          </div>

          <div class="mb-4 auth-field">
            <label class="form-label" for="login-password">密码</label>
            <input
              id="login-password"
              v-model.trim="password"
              class="form-control"
              type="password"
              placeholder="输入密码"
              autocomplete="current-password"
              required
            />
          </div>

          <button type="submit" class="btn btn-primary w-100 py-2 fw-semibold" :disabled="loading">
            <span v-if="loading">登录中…</span>
            <span v-else>进入工作台</span>
          </button>

          <div class="auth-footer-links mt-4">
            <router-link to="/register" class="auth-link">还没有账号？注册</router-link>
            <router-link to="/articles" class="auth-link">先去逛逛文章</router-link>
          </div>
        </form>

        <p class="auth-note mt-4 mb-0">
          本地测试：<span class="text-body-secondary fw-semibold">admin / admin123</span>（管理员）；
          <span class="text-body-secondary fw-semibold">user1 / 123456</span>（普通用户）
        </p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { useToastStore } from '@/stores/toast'
import { useRoute, useRouter } from 'vue-router'

const router = useRouter()
const route = useRoute()
const auth = useAuthStore()
const toast = useToastStore()

const username = ref('')
const password = ref('')
const loading = ref(false)

async function onSubmit() {
  loading.value = true
  try {
    await auth.login(username.value, password.value)
    toast.pushToast({ type: 'success', title: '登录成功', message: '欢迎回来', timeoutMs: 2500 })
    await auth.ensureLoaded()
    const raw = route.query.redirect
    const redirect = typeof raw === 'string' ? raw : Array.isArray(raw) ? raw[0] : undefined
    if (redirect && redirect.startsWith('/') && !redirect.startsWith('//')) {
      router.push(redirect)
      return
    }
    router.push(auth.user?.role === 'ADMIN' ? '/admin' : '/me')
  } catch (e: any) {
    toast.pushToast({
      type: 'error',
      title: '登录失败',
      message: e?.response?.data?.msg ?? '请检查账号密码后重试',
      timeoutMs: 3500,
    })
  } finally {
    loading.value = false
  }
}
</script>
