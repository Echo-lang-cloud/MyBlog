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
            注册即创建学习账号：可在文章下评论、标记阅读进度，并在刷题详情页维护个人打卡状态。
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
          <h1 class="auth-form-title mb-2">注册</h1>
          <p class="auth-form-hint mb-0">填写用户名、邮箱与密码；提交后将自动登录并跳转到个人中心（或可回到你来之前的页面）。</p>
        </header>

        <form @submit.prevent="onSubmit">
          <div class="mb-3 auth-field">
            <label class="form-label" for="reg-username">用户名</label>
            <input
              id="reg-username"
              v-model.trim="username"
              class="form-control"
              type="text"
              placeholder="字母数字组合，便于记忆"
              autocomplete="username"
              required
            />
          </div>

          <div class="mb-3 auth-field">
            <label class="form-label" for="reg-email">邮箱</label>
            <input
              id="reg-email"
              v-model.trim="email"
              class="form-control"
              type="email"
              placeholder="用于找回与通知（按后端校验规则）"
              autocomplete="email"
              required
            />
          </div>

          <div class="mb-4 auth-field">
            <label class="form-label" for="reg-password">密码</label>
            <input
              id="reg-password"
              v-model.trim="password"
              class="form-control"
              type="password"
              placeholder="至少 6 位，请妥善保管"
              autocomplete="new-password"
              required
              minlength="6"
            />
          </div>

          <button type="submit" class="btn btn-primary w-100 py-2 fw-semibold" :disabled="loading">
            <span v-if="loading">提交中…</span>
            <span v-else>创建账号并登录</span>
          </button>

          <div class="auth-footer-links mt-4">
            <router-link to="/login" class="auth-link">已有账号？去登录</router-link>
            <router-link to="/articles" class="auth-link">浏览文章</router-link>
          </div>
        </form>

        <p class="auth-note mt-4 mb-0">
          注册成功后令牌会写入本地存储；公开页面仍可未登录浏览，仅受保护接口需要携带 JWT。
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
const email = ref('')
const password = ref('')
const loading = ref(false)

async function onSubmit() {
  loading.value = true
  try {
    await auth.register(username.value, password.value, email.value)
    toast.pushToast({ type: 'success', title: '注册成功', message: '已为你自动登录', timeoutMs: 2500 })
    await auth.ensureLoaded()
    const raw = route.query.redirect
    const redirect = typeof raw === 'string' ? raw : Array.isArray(raw) ? raw[0] : undefined
    if (redirect && redirect.startsWith('/') && !redirect.startsWith('//')) {
      router.push(redirect)
      return
    }
    router.push('/me')
  } catch (e: any) {
    toast.pushToast({
      type: 'error',
      title: '注册失败',
      message: e?.response?.data?.msg ?? '请检查填写项后重试',
      timeoutMs: 3500,
    })
  } finally {
    loading.value = false
  }
}
</script>
