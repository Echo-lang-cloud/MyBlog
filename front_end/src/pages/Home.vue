<template>
  <div>
    <header class="blog-hero text-center">
      <div class="blog-avatar mx-auto" aria-hidden="true" />
      <h1 class="blog-hero-title">MyBlog</h1>
      <p class="blog-hero-tagline text-muted">个人站 · 算法与学习笔记</p>
      <hr class="blog-hero-rule" />
      <p class="blog-welcome mb-0">欢迎来到我的个人站~</p>
      <p class="text-muted small mt-3 mx-auto col-lg-8">
        面向算法学习与校内知识沉淀：文章支持 Markdown 与目录，刷题页外链直达 OJ，模版库便于复制标准代码骨架。
      </p>
      <ul class="blog-home-links list-unstyled mb-0 mt-4">
        <li><router-link to="/articles">所有文章</router-link></li>
        <li><router-link to="/problems">刷题导航</router-link></li>
        <li><router-link to="/templates">代码模版</router-link></li>
      </ul>
    </header>

    <div class="row g-3 g-lg-4">
      <div class="col-md-4">
        <router-link to="/articles" class="blog-tile">
          <div class="text-muted small mb-1">学习</div>
          <h2 class="mb-0">文章</h2>
          <p class="small text-muted mb-0 mt-2">Markdown、代码高亮与目录导航。</p>
        </router-link>
      </div>
      <div class="col-md-4">
        <router-link to="/problems" class="blog-tile">
          <div class="text-muted small mb-1">实战</div>
          <h2 class="mb-0">刷题导航</h2>
          <p class="small text-muted mb-0 mt-2">按平台与难度筛选，跳转外链。</p>
        </router-link>
      </div>
      <div class="col-md-4">
        <router-link to="/templates" class="blog-tile">
          <div class="text-muted small mb-1">效率</div>
          <h2 class="mb-0">代码模版</h2>
          <p class="small text-muted mb-0 mt-2">常用套路集中维护，一键复制。</p>
        </router-link>
      </div>
    </div>
  </div>
</template>
