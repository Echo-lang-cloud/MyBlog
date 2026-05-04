<template>
  <div>
    <header class="admin-page-head mb-4">
      <div>
        <h1 class="admin-page-title">代码模版管理</h1>
        <p class="admin-page-desc text-muted small mb-0">新增/编辑常用代码模板</p>
      </div>
    </header>

    <div class="admin-panel mb-3">
      <div>
        <div class="fw-semibold mb-2">{{ editId ? '编辑模板' : '新增模板' }}</div>
        <div class="row g-3">
          <div class="col-12 col-md-6">
            <label class="form-label small">名称</label>
            <input v-model.trim="form.name" class="form-control" placeholder="例如：二分查找模板" />
          </div>
          <div class="col-12 col-md-3">
            <label class="form-label small">分类</label>
            <input v-model.trim="form.category" class="form-control" placeholder="查找/字符串/DP" />
          </div>
          <div class="col-12 col-md-3">
            <label class="form-label small">语言</label>
            <input v-model.trim="form.language" class="form-control" placeholder="java" />
          </div>
          <div class="col-12">
            <label class="form-label small">代码内容</label>
            <textarea v-model="form.codeContent" class="form-control" rows="6" placeholder="粘贴代码模板内容" />
          </div>
          <div class="col-12">
            <label class="form-label small">描述（可选）</label>
            <textarea v-model="form.description" class="form-control" rows="3" placeholder="一句话说明何时使用" />
          </div>

          <div class="col-12 d-flex justify-content-end gap-2">
            <button class="btn btn-outline-secondary" type="button" @click="resetForm">重置</button>
            <button class="btn btn-primary" :disabled="saving" @click="submit">
              <span v-if="saving">保存中...</span>
              <span v-else>{{ editId ? '更新模板' : '创建模板' }}</span>
            </button>
          </div>
        </div>
      </div>
    </div>

    <div class="d-flex justify-content-end gap-2 mb-2">
      <input class="form-control form-control-sm" style="max-width: 260px" v-model.trim="keyword" placeholder="搜索（名称/描述/代码）" />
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
            <th>名称</th>
            <th>分类</th>
            <th>语言</th>
            <th>创建时间</th>
            <th>代码摘要</th>
            <th class="text-end">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="t in list" :key="t.id">
            <td class="fw-semibold">{{ t.name }}</td>
            <td>{{ t.category }}</td>
            <td>{{ t.language }}</td>
            <td class="text-muted small">{{ formatDate(t.createdAt) }}</td>
            <td class="text-muted small" style="white-space: nowrap; overflow: hidden; text-overflow: ellipsis; max-width: 360px">
              {{ t.codeContent.slice(0, 80) }}...
            </td>
            <td class="text-end">
              <div class="btn-group btn-group-sm">
                <button class="btn btn-outline-secondary" @click="startEdit(t)">编辑</button>
                <button class="btn btn-outline-danger" @click="remove(t.id)" :disabled="saving && editId === t.id">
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
interface TemplateDto {
  id: number
  name: string
  category: string
  language: string
  description?: string
  codeContent: string
  createdAt: string
}

const toast = useToastStore()
const loading = ref(false)
const saving = ref(false)

const keyword = ref('')
const page = ref(1)
const pageSize = ref(8)
const total = ref(0)
const list = ref<TemplateDto[]>([])

const editId = ref<number | null>(null)

const form = reactive({
  name: '',
  category: '算法',
  language: 'java',
  codeContent: '',
  description: '',
})

async function load() {
  loading.value = true
  try {
    const res = await api.get<ApiWrap<PageResult<TemplateDto>>>('/api/admin/templates', {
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

function resetForm() {
  editId.value = null
  form.name = ''
  form.category = '算法'
  form.language = 'java'
  form.codeContent = ''
  form.description = ''
}

function startEdit(t: TemplateDto) {
  editId.value = t.id
  form.name = t.name
  form.category = t.category
  form.language = t.language
  form.codeContent = t.codeContent
  form.description = t.description ?? ''
}

async function submit() {
  saving.value = true
  try {
    const payload = {
      name: form.name,
      category: form.category,
      language: form.language,
      codeContent: form.codeContent,
      description: form.description,
    }
    if (editId.value) {
      await api.put(`/api/admin/templates/${editId.value}`, payload)
      toast.pushToast({ type: 'success', title: '更新成功', message: '模板已更新', timeoutMs: 2000 })
    } else {
      await api.post('/api/admin/templates', payload)
      toast.pushToast({ type: 'success', title: '创建成功', message: '模板已创建', timeoutMs: 2000 })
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
  if (!confirm('确定删除该模板吗？')) return
  saving.value = true
  try {
    await api.delete(`/api/admin/templates/${id}`)
    toast.pushToast({ type: 'success', title: '删除成功', message: '已删除模板', timeoutMs: 2000 })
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

