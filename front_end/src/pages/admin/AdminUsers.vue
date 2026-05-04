<template>
  <div>
    <header class="admin-page-head mb-4">
      <div>
        <h1 class="admin-page-title">用户管理</h1>
        <p class="admin-page-desc text-muted small mb-0">封禁/解封与重置密码（带分页）</p>
      </div>
    </header>

    <div class="d-flex justify-content-end gap-2 mb-2">
      <input class="form-control form-control-sm" style="max-width: 260px" v-model.trim="keyword" placeholder="搜索关键词（演示）" />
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
            <th>用户名</th>
            <th>邮箱</th>
            <th>角色</th>
            <th>状态</th>
            <th>注册时间</th>
            <th class="text-end">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="u in list" :key="u.id">
            <td class="fw-semibold">{{ u.username }}</td>
            <td class="text-muted small">{{ u.email }}</td>
            <td>{{ u.role }}</td>
            <td>
              <span class="badge" :class="u.banned ? 'text-bg-danger' : 'text-bg-success'">
                {{ u.banned ? '已封禁' : '正常' }}
              </span>
            </td>
            <td class="text-muted small">{{ formatDate(u.createdAt) }}</td>
            <td class="text-end">
              <div class="btn-group btn-group-sm">
                <button class="btn btn-outline-secondary" @click="banToggle(u)" :disabled="saving">
                  {{ u.banned ? '解封' : '封禁' }}
                </button>
                <button class="btn btn-outline-danger" @click="reset(u)" :disabled="saving">
                  重置密码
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
import { onMounted, ref } from 'vue'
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
interface UserDto {
  id: number
  username: string
  email: string
  role: string
  banned: boolean
  createdAt: string
}

const toast = useToastStore()
const loading = ref(false)
const saving = ref(false)

const keyword = ref('')
const page = ref(1)
const pageSize = ref(8)
const total = ref(0)
const list = ref<UserDto[]>([])

async function load() {
  loading.value = true
  try {
    const res = await api.get<ApiWrap<PageResult<UserDto>>>('/api/admin/users', {
      params: { page: page.value, pageSize: pageSize.value, keyword: keyword.value || undefined },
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

function formatDate(s?: string) {
  if (!s) return ''
  return new Date(s).toLocaleString()
}

async function banToggle(u: UserDto) {
  if (!confirm(`确定${u.banned ? '解封' : '封禁'}用户 ${u.username} 吗？`)) return
  saving.value = true
  try {
    await api.post(`/api/admin/users/${u.id}/ban`, { banned: !u.banned })
    toast.pushToast({ type: 'success', title: '操作成功', message: '状态已更新', timeoutMs: 2000 })
    await load()
  } catch (e: any) {
    toast.pushToast({ type: 'error', title: '操作失败', message: e?.response?.data?.msg ?? '请重试', timeoutMs: 3000 })
  } finally {
    saving.value = false
  }
}

async function reset(u: UserDto) {
  const pw = prompt(`为 ${u.username} 设置新密码：`, '123456')
  if (!pw) return
  saving.value = true
  try {
    await api.post(`/api/admin/users/${u.id}/reset-password`, { newPassword: pw })
    toast.pushToast({ type: 'success', title: '重置成功', message: '密码已更新为输入值', timeoutMs: 2500 })
  } catch (e: any) {
    toast.pushToast({ type: 'error', title: '重置失败', message: e?.response?.data?.msg ?? '请重试', timeoutMs: 3000 })
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>

