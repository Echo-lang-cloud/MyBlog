<template>
  <div>
    <header class="admin-page-head mb-4">
      <div>
        <h1 class="admin-page-title">文章管理</h1>
        <p class="admin-page-desc text-muted small mb-0">发布/下架与维护内容（带分页）</p>
      </div>
    </header>

    <div class="admin-panel mb-3">
      <div>
        <div class="fw-semibold mb-2">{{ editId ? '编辑文章' : '新增文章' }}</div>
        <div class="row g-3">
          <div class="col-12 col-md-6">
            <!-- 标题 -->
            <label class="form-label small">标题</label>
            <input v-model.trim="form.title" class="form-control" placeholder="请输入标题" />
          </div>

          <!-- 这里要修改，将分类做成固定的几个，做成可以选择的，有下拉框 -->
          <div class="col-12 col-md-3">
            <!-- 分类标签 -->
            <label class="form-label small">分类</label>
            <input v-model.trim="form.category" class="form-control" placeholder="学习/技巧/校内知识" />
          </div>

          <div class="col-12 col-md-3">
            <!-- 子分类标签 -->
            <label class="form-label small">子分类</label>
            <input v-model.trim="form.subCategory" class="form-control" placeholder="例如：动态规划" />
          </div>

          <div class="col-12 col-md-2 d-flex align-items-end">
            <div class="form-check">
              <input class="form-check-input" type="checkbox" id="pub" v-model="form.isPublished" />
              <label class="form-check-label" for="pub">立即发布</label>
            </div>
          </div>

          <div class="col-12">
            <!-- 【新增】Markdown 文件上传 -->
            <label class="form-label small d-flex justify-content-between">
              <span>Markdown 内容</span>
              <span class="text-muted fw-normal" style="font-size: 0.8em">
                <label class="btn btn-xs btn-outline-secondary py-0 px-2" style="font-size: 0.85rem">
                  导入 .md 文件
                  <input
                    type="file"
                    accept=".md,.txt"
                    style="display: none"
                    @change="handleFileUpload"
                  />
                </label>
              </span>
            </label>

            <textarea
              v-model="form.content"
              class="form-control"
              rows="10"
              placeholder="在此输入 Markdown 内容，或点击右上角导入文件..."
            ></textarea>
            <div class="form-text text-muted">支持标准 Markdown 语法。导入文件将覆盖当前内容。</div>
          </div>

          <!-- 【修改】按钮区域：重置改为取消/返回 -->
          <div class="col-12 d-flex justify-content-end gap-2">
            <button class="btn btn-outline-secondary" @click="cancelEdit" type="button">
              {{ editId ? '取消编辑' : '清空表单' }}
            </button>
            <button class="btn btn-primary" :disabled="saving" @click="submit">
              <span v-if="saving">保存中...</span>
              <span v-else>{{ editId ? '更新文章' : '创建文章' }}</span>
            </button>
          </div>

        </div>
      </div>
    </div>

    <div class="d-flex justify-content-end gap-2 mb-2">
      <input class="form-control form-control-sm" style="max-width: 260px" v-model.trim="keyword" placeholder="搜索（标题）" />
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
            <th>标题</th>
            <th>分类</th>
            <th>子分类</th>
            <th>发布时间</th>
            <th>热度</th>
            <th>状态</th>
            <th class="text-end">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="a in list" :key="a.id">
            <td class="fw-semibold">{{ a.title }}</td>
            <td>{{ a.category }}</td>
            <td class="text-muted">{{ a.subCategory }}</td>
            <td class="text-muted small">{{ formatDate(a.createdAt) }}</td>
            <td>{{ a.viewCount }}</td>
            <td>
              <span class="badge" :class="a.published ? 'text-bg-success' : 'text-bg-secondary'">
                {{ a.published ? '已发布' : '草稿' }}
              </span>
            </td>
            <td class="text-end">
              <div class="btn-group btn-group-sm">
                <button class="btn btn-outline-secondary" @click="startEdit(a)">编辑</button>
                <button class="btn btn-outline-danger" @click="remove(a.id)" :disabled="saving && editId === a.id">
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
interface ArticleDto {
  id: number
  title: string
  category: string
  subCategory?: string
  viewCount: number
  createdAt: string
  published: boolean
  content?: string // 确保接口定义中包含 content，如果后端列表接口不返回 content，startEdit 需要单独请求详情
}

interface ArticleCreateRequest {
  title: string
  content: string
  category: string
  subCategory: string
  isPublished: boolean
}

const toast = useToastStore()

const loading = ref(false)
const saving = ref(false)

const keyword = ref('')
const page = ref(1)
const pageSize = ref(8)
const total = ref(0)
const list = ref<ArticleDto[]>([])

const editId = ref<number | null>(null)

const form = reactive({
  title: '',
  content: '',
  category: '学习',
  subCategory: '',
  isPublished: true,
})

async function load() {
  loading.value = true
  try {
    const res = await api.get<ApiWrap<PageResult<ArticleDto>>>('/api/admin/articles', {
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

// 【修改】取消/清空逻辑
function cancelEdit() {
  editId.value = null
  form.title = ''
  form.content = ''
  form.category = '学习'
  form.subCategory = ''
  form.isPublished = true
}

// 【新增】处理文件上传
function handleFileUpload(event: Event) {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]

  if (!file) return

  if (!file.name.endsWith('.md') && !file.name.endsWith('.txt')) {
    toast.pushToast({ type: 'warning', title: '格式错误', message: '请上传 .md 或 .txt 文件', timeoutMs: 3000 })
    target.value = ''
    return
  }

  const reader = new FileReader()
  reader.onload = (e) => {
    const text = e.target?.result as string

    // 1. 填充内容
    form.content = text

    // 2. 如果标题为空，尝试使用文件名作为标题
    if (!form.title) {
      form.title = file.name.replace(/\.(md|txt)$/, '')
    }

    toast.pushToast({ type: 'success', title: '导入成功', message: '文件内容已填充', timeoutMs: 2000 })
  }

  reader.onerror = () => {
    toast.pushToast({ type: 'error', title: '读取失败', message: '无法读取文件内容', timeoutMs: 3000 })
  }

  reader.readAsText(file, 'UTF-8')
  // 清空 input 以便下次能选择相同文件
  target.value = ''
}

// 【修改】开始编辑：需要获取完整内容
// 注意：如果列表接口 /api/admin/articles 没有返回 content 字段，这里需要额外请求详情接口
// 假设列表接口已包含 content，或者你需要在这里调用 getDetail(id)
async function startEdit(a: ArticleDto) {
  editId.value = a.id
  form.title = a.title
  form.category = a.category
  form.subCategory = a.subCategory || ''
  form.isPublished = a.published

  // 如果列表数据中没有 content，你需要在这里发起一个 GET 请求获取详情
  // 例如: const detail = await api.get(`/api/admin/articles/${a.id}`); form.content = detail.data.data.content;
  // 这里假设 a.content 存在，如果不存在请取消下面注释并实现获取详情的逻辑
  form.content = a.content || ''

  // 滚动到顶部以便用户看到表单
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

async function submit() {
  if (!form.title) {
    toast.pushToast({ type: 'warning', title: '提示', message: '请输入文章标题', timeoutMs: 2000 })
    return
  }
  if (!form.content) {
    toast.pushToast({ type: 'warning', title: '提示', message: '请输入文章内容', timeoutMs: 2000 })
    return
  }

  saving.value = true
  try {
    const payload = {
      title: form.title,
      content: form.content,
      category: form.category,
      subCategory: form.subCategory,
      published: form.isPublished,
    }
    if (editId.value) {
      await api.put(`/api/admin/articles/${editId.value}`, payload)
      toast.pushToast({ type: 'success', title: '更新成功', message: '文章已更新', timeoutMs: 2000 })
    } else {
      await api.post('/api/admin/articles', payload)
      toast.pushToast({ type: 'success', title: '创建成功', message: '文章已创建', timeoutMs: 2000 })
    }
    cancelEdit() // 提交成功后重置表单
    await load()
  } catch (e: any) {
    toast.pushToast({ type: 'error', title: '保存失败', message: e?.response?.data?.msg ?? '请重试', timeoutMs: 3000 })
  } finally {
    saving.value = false
  }
}

async function remove(id: number) {
  if (!confirm('确定删除该文章吗？')) return
  saving.value = true
  try {
    await api.delete(`/api/admin/articles/${id}`)
    toast.pushToast({ type: 'success', title: '删除成功', message: '已删除该文章', timeoutMs: 2000 })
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
