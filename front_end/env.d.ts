/// <reference types="vite/client" />
/// <reference path="./src/types/markdown-it.d.ts" />
/// <reference path="./src/types/markdown-it-texmath.d.ts" />
/// <reference path="./src/types/bootstrap.d.ts" />

import 'vue-router'

declare module 'vue-router' {
  interface RouteMeta {
    /** 独立全屏布局（无侧栏），用于登录/注册 */
    layout?: 'blank'
    requiresAuth?: boolean
    requiresAdmin?: boolean
  }
}
