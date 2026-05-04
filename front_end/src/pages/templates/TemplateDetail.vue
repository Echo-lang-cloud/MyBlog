<template>
  <div v-if="tpl" class="blog-content-sheet mt-3">
    <div class="row g-4">
    <div class="col-12 col-lg-8">
      <div class="card surface-card">
        <div class="card-body">
          <div class="d-flex flex-wrap align-items-center gap-2">
            <span class="badge rounded-pill badge-blog">{{ tpl.category }}</span>
            <span class="badge text-bg-secondary">{{ tpl.language }}</span>
          </div>
          <h2 class="blog-post-title mt-2 mb-0" style="font-size: 1.65rem">{{ tpl.name }}</h2>
          <div class="text-muted small mt-1">
            {{ tpl.description }}
          </div>

          <div class="mt-3">
            <pre class="code-block mb-0"><code>{{ tpl.codeContent }}</code></pre>
          </div>
        </div>
      </div>
    </div>

    <div class="col-12 col-lg-4">
      <div class="card surface-card h-100">
        <div class="card-body">
          <div class="fw-semibold mb-2">操作</div>
          <div class="text-muted small mb-3">可直接复制代码模板</div>
          <div class="d-flex flex-column gap-2">
            <button class="btn btn-primary" @click="copy(tpl.codeContent)">
              复制代码
            </button>
            <router-link to="/templates" class="btn btn-outline-secondary">
              返回列表
            </router-link>

            <button v-if="isAdmin && !editing" class="btn btn-outline-secondary" @click="startEdit">
              编辑模板
            </button>
          </div>

          <div v-if="isAdmin && editing" class="mt-3">
            <div class="fw-semibold small mb-2">编辑内容</div>
            <div class="row g-2">
              <div class="col-12">
                <label class="form-label small">名称</label>
                <input v-model.trim="form.name" class="form-control form-control-sm" />
              </div>
              <div class="col-12">
                <label class="form-label small">分类</label>
                <input v-model.trim="form.category" class="form-control form-control-sm" />
              </div>
              <div class="col-12">
                <label class="form-label small">语言</label>
                <input v-model.trim="form.language" class="form-control form-control-sm" />
              </div>
              <div class="col-12">
                <label class="form-label small">描述（可选）</label>
                <textarea v-model="form.description" class="form-control form-control-sm" rows="2" />
              </div>
              <div class="col-12">
                <label class="form-label small">代码内容</label>
                <textarea v-model="form.codeContent" class="form-control form-control-sm" rows="6" />
              </div>
            </div>

            <div class="d-flex gap-2 justify-content-end mt-2">
              <button class="btn btn-outline-secondary btn-sm" type="button" @click="cancelEdit" :disabled="saving">
                取消
              </button>
              <button class="btn btn-primary btn-sm" type="button" @click="saveEdit" :disabled="saving">
                <span v-if="saving">保存中...</span>
                <span v-else>保存</span>
              </button>
            </div>
          </div>

          <div class="mt-4 text-muted small">
            创建时间：{{ formatDate(tpl.createdAt) }}
          </div>
        </div>
      </div>
    </div>
    </div>
  </div>

  <div v-else class="text-muted">加载中...</div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { api } from '@/api/client'
import { useToastStore } from '@/stores/toast'
import { useAuthStore } from '@/stores/auth'

interface ApiWrap<T> {
  code: number
  msg: string
  data: T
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
const route = useRoute()
const tpl = ref<TemplateDto | null>(null)
const auth = useAuthStore()

function formatDate(s?: string) {
  if (!s) return ''
  return new Date(s).toLocaleString()
}

const isAdmin = computed(() => auth.user?.role === 'ADMIN')
const editing = ref(false)
const saving = ref(false)

const form = reactive({
  name: '',
  category: '',
  language: '',
  codeContent: '',
  description: '',
})

async function load() {
  const id = Number(route.params.id)
  const res = await api.get<ApiWrap<TemplateDto>>(`/api/templates/${id}`)
  tpl.value = res.data.data
}

function startEdit() {
  if (!tpl.value) return
  form.name = tpl.value.name
  form.category = tpl.value.category
  form.language = tpl.value.language
  form.codeContent = tpl.value.codeContent
  form.description = tpl.value.description ?? ''
  editing.value = true
}

function cancelEdit() {
  editing.value = false
  saving.value = false
}

async function copy(code: string) {
  try {
    await navigator.clipboard.writeText(code)
    toast.pushToast({ type: 'success', title: '复制成功', message: '代码已写入剪贴板', timeoutMs: 2000 })
  } catch {
    toast.pushToast({ type: 'error', title: '复制失败', message: '请手动复制', timeoutMs: 3000 })
  }
}

async function saveEdit() {
  if (!tpl.value) return
  saving.value = true
  try {
    const payload = {
      name: form.name,
      category: form.category,
      language: form.language,
      codeContent: form.codeContent,
      description: form.description || undefined,
    }
    const res = await api.put<ApiWrap<TemplateDto>>(`/api/admin/templates/${tpl.value.id}`, payload)
    tpl.value = res.data.data
    editing.value = false
    toast.pushToast({ type: 'success', title: '更新成功', message: '模板已保存', timeoutMs: 2000 })
  } catch (e: any) {
    toast.pushToast({
      type: 'error',
      title: '保存失败',
      message: e?.response?.data?.msg ?? '请重试',
      timeoutMs: 3000,
    })
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  await auth.ensureLoaded()
  await load()
})
</script>

