<template>
  <div v-if="article" class="article-detail-page">
    <div class="mb-3">
      <div class="d-flex flex-wrap align-items-center gap-2 justify-content-between">
        <div>
          <div class="d-flex align-items-center gap-2">
            <span class="badge rounded-pill badge-blog">{{ article.category }}</span>
            <span class="text-muted small">{{ article.subCategory }}</span>
          </div>

          <h2 class="blog-post-title mt-2 mb-0" style="font-size: 1.65rem">{{ article.title }}</h2>
          <div class="text-muted small mt-1">
            浏览量：{{ article.viewCount }} · {{ formatDate(article.createdAt) }}
          </div>
        </div>

        <div class="d-flex flex-wrap gap-2">
          <button
            type="button"
            class="btn btn-primary"
            :disabled="!isLogin || readLoading"
            @click="markRead"
          >
            <span v-if="readLoading">加载中...</span>
            <span v-else>标记为已读</span>
          </button>

          <router-link to="/articles" class="btn btn-outline-secondary">
            返回列表
          </router-link>
        </div>
      </div>
    </div>

    <div class="blog-content-sheet mt-3">
      <MarkdownView :content="article.content" />

      <!-- 评论区的功能 -->
      <div class="mt-4">

      <div class="d-flex align-items-center justify-content-between mb-2">
          <div class="fw-semibold">评论</div>

          <!-- 添加展开/收起按钮 -->
          <button type="button" class="btn btn-sm btn-ghost text-decoration-none p-0" @click="toggleComments">
            {{ isCommentsExpanded ? '收起评论' : '展开评论' }}
          </button>
      </div>

      <!-- 使用 v-if 控制整个评论区内容的显示 -->
      <div v-if="isCommentsExpanded">

        <!-- 发表评论区域 -->
        <div class="card surface-card mb-3">
          <div class="card-body">
            <div class="mb-2 small text-muted">
              {{ isLogin ? '发表你的想法' : '请先登录后发表评论' }}
            </div>

            <textarea
              class="form-control"
              v-model.trim="commentText"
              rows="3"
              :disabled="!isLogin"
              placeholder="请输入评论内容（例如：思路总结、关键边界、优化建议）"
            />

            <div class="d-flex justify-content-end mt-2">
              <button class="btn btn-primary btn-sm" :disabled="!isLogin || commentLoading || !commentText" @click="submitComment">
                <span v-if="commentLoading">提交中...</span>
                <span v-else>发布评论</span>
              </button>
            </div>
          </div>
        </div>

        <!-- 评论列表区域 -->
        <div v-if="commentsLoading" class="text-muted">加载评论中...</div>

        <!-- 展示评论 -->
        <div v-else>
          <div v-for="c in comments" :key="c.id" class="card surface-card mb-2">
            <div class="card-body">
              <div class="d-flex align-items-center justify-content-between gap-2">
                <!-- 待修改的地方，要修改为用户昵称 -->
                <div class="fw-semibold small">用户 #{{ c.userId }}</div>
                <div class="text-muted small">{{ formatDate(c.createdAt) }}</div>
              </div>
              <div class="mt-2" style="white-space: pre-wrap">
                {{ c.content }}
              </div>
            </div>
          </div>

          <!-- 评论分页 -->
          <!-- 只有当有评论时才显示分页 -->
          <Pagination
            v-if="commentTotal > 0"
            :page="commentPage"
            :page-size="commentPageSize"
            :total="commentTotal"
            @pageChange="(p) => (commentPage = p, loadComments())"
          />

          <div v-if="comments.length === 0 && !commentsLoading" class="text-muted small text-center py-3">
            暂无评论，快来抢沙发吧！
          </div>
        </div>
      </div>

      <!-- 折叠状态下显示评论总数提示 -->
      <div v-else class="text-muted small">
        共有 {{ commentTotal }} 条评论
      </div>
    </div>
    </div>
  </div>

  <div v-else class="text-muted">加载中...</div>
  
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useToastStore } from '@/stores/toast'
import { api } from '@/api/client'
import Pagination from '@/components/ui/Pagination.vue'
import MarkdownView from '@/components/markdown/MarkdownView.vue'

interface ApiWrap<T> {
  code: number
  msg: string
  data: T
}

interface ArticleDetailDto {
  id: number
  title: string
  content: string
  category: string
  subCategory?: string
  viewCount: number
  createdAt: string
}

interface CommentDto {
  id: number
  articleId: number
  userId: number
  content: string
  createdAt: string
}

interface PageResult<T> {
  items: T[]
  total: number
  page: number
  pageSize: number
}

const route = useRoute()
const auth = useAuthStore()
const toast = useToastStore()

const isLogin = computed(() => !!auth.token)

const article = ref<ArticleDetailDto | null>(null)
const readLoading = ref(false)

// 【新增】控制评论区折叠状态，默认 false 表示折叠
const isCommentsExpanded = ref(false)

const commentText = ref('')
const commentLoading = ref(false)
const commentsLoading = ref(false)
const comments = ref<CommentDto[]>([])
const commentPage = ref(1)
const commentPageSize = ref(5)
const commentTotal = ref(0)

function formatDate(s?: string) {
  if (!s) return ''
  return new Date(s).toLocaleString()
}

async function fetchArticle(id: number) {
  const res = await api.get<ApiWrap<ArticleDetailDto>>(`/api/articles/${id}`)
  article.value = res.data.data
}

// 加载评论的方法
async function loadComments() {
  if (!article.value) return
  commentsLoading.value = true
  try {
    // 向后端发送请求，获取该篇文章的评论列表
    const res = await api.get<ApiWrap<PageResult<CommentDto>>>(`/api/articles/${article.value.id}/comments`, {
      params: { page: commentPage.value, pageSize: commentPageSize.value },
    })
    comments.value = res.data.data.items
    commentTotal.value = res.data.data.total
  } finally {
    commentsLoading.value = false
  }
}

function toggleComments() {
  isCommentsExpanded.value = !isCommentsExpanded.value
  // 如果是第一次展开且还没有评论数据，则加载评论
  if (isCommentsExpanded.value && comments.value.length === 0 && !commentsLoading.value) {
    loadComments()
  }
}

// 发送阅读打卡请求，标记为已读
async function markRead() {
  if (!article.value) return
  readLoading.value = true
  try {
    await api.post(`/api/me/articles/${article.value.id}/read`)
    toast.pushToast({ type: 'success', title: '打卡成功', message: '继续加油！', timeoutMs: 2500 })
  } catch (e: any) {
    toast.pushToast({
      type: 'error',
      title: '保存失败',
      message: e?.response?.data?.msg ?? '请重试',
      timeoutMs: 3000,
    })
  } finally {
    readLoading.value = false
  }
}


async function submitComment() {
  if (!article.value) return
  commentLoading.value = true
  try {
    await api.post(`/api/articles/${article.value.id}/comments`, { content: commentText.value })
    commentText.value = ''
    toast.pushToast({ type: 'success', title: '发布成功', message: '评论已添加', timeoutMs: 2000 })
    commentPage.value = 1
    await loadComments()
  } catch (e: any) {
    toast.pushToast({
      type: 'error',
      title: '发布失败',
      message: e?.response?.data?.msg ?? '请重试',
      timeoutMs: 3000,
    })
  } finally {
    commentLoading.value = false
  }
}

onMounted(async () => {
  await auth.ensureLoaded()
  const id = Number(route.params.id)
  await fetchArticle(id)
  await loadComments()
})
</script>

