<template>
  <!-- 后台编辑器等：仅渲染正文，不占双栏目录 -->
  <div v-if="variant === 'compact'" class="markdown-body markdown-view--compact" v-html="html"></div>

  <div v-else class="row g-4">
    <!-- 1. 左侧：文章内容 (在大屏幕上占 9 列) -->
    <article class="col-12" :class="headings.length ? 'col-lg-9' : 'col-lg-12'">
      <div class="markdown-body" v-html="html"></div>
    </article>

    <aside class="col-12 col-lg-3" v-if="headings.length">
      <div class="card shadow-sm border-0 sticky-top" style="top: 2rem; z-index: 1;">
        <div class="card-body">
          <div class="fw-semibold mb-2">目录</div>
          <div class="list-group list-group-flush">
            <a
              v-for="h in headings"
              :key="h.id"
              class="list-group-item list-group-item-action py-2"
              :href="`#${h.id}`"
              :style="{ paddingLeft: h.level === 3 ? '1.5rem' : '0.75rem' }"
            >
              <span :class="h.level === 2 ? 'fw-medium' : 'small opacity-75'">{{ h.text }}</span>
            </a>
          </div>
        </div>
      </div>
    </aside>


  </div>
</template>

<script setup lang="ts">
import MarkdownIt from 'markdown-it'
import texmath from 'markdown-it-texmath'
import hljs from 'highlight.js'
import katex from 'katex'
import 'katex/dist/katex.min.css'
import { computed } from 'vue'

const props = withDefaults(
  defineProps<{
    content: string
    /** compact：单栏正文，无目录（用于后台预览等） */
    variant?: 'default' | 'compact'
  }>(),
  { variant: 'default' },
)

function slugify(s: string) {
  return s
    .trim()
    .toLowerCase()
    .replace(/[^\w\u4e00-\u9fa5]+/g, '-')
    .replace(/(^-|-$)/g, '')
}

const headings = computed(() => {
  const tokens = md.parse(props.content || {}, {})
  const list: Array<{ id: string; level: number; text: string }> = []
  for (let i = 0; i < tokens.length; i++) {
    const t = tokens[i]
    if (t.type === 'heading_open') {
      const level = Number(t.tag.replace('h', ''))
      const inline = tokens[i + 1]
      if (inline && inline.type === 'inline') {
        const text = inline.content
        const id = slugify(text)
        list.push({ id, level, text })
      }
    }
  }
  return list.filter((h) => h.level === 2 || h.level === 3)
})

const md = new MarkdownIt({
  html: false,
  linkify: true,
  typographer: true,
  highlight: (str: string, lang: string) => {
    const language = lang && hljs.getLanguage(lang) ? lang : 'plaintext'
    try {
      const value = hljs.highlight(str, { language }).value
      return `<pre class="code-block"><code class="hljs ${language}">${value}</code></pre>`
    } catch {
      const esc = md.utils.escapeHtml(str)
      return `<pre class="code-block"><code class="hljs">${esc}</code></pre>`
    }
  },
})

md.use(texmath, {
  engine: katex,
  delimiters: 'dollars',
  katexOptions: {
    throwOnError: false,
    strict: 'ignore',
    trust: false,
  },
})

// 为标题自动加 id，便于侧边目录跳转
md.core.ruler.push('heading_id', (state: any) => {
  for (let i = 0; i < state.tokens.length; i++) {
    const t = state.tokens[i]
    if (t.type === 'heading_open') {
      const inline = state.tokens[i + 1]
      if (inline && inline.type === 'inline') {
        const text = inline.content
        t.attrSet('id', slugify(text))
      }
    }
  }
})

const html = computed(() => md.render(props.content || ''))
</script>

<style scoped>
.markdown-body pre {
  margin-top: 1rem;
  margin-bottom: 1rem;
}
.markdown-body img {
  max-width: 100%;
  height: auto;
}
</style>

