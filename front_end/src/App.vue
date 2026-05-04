<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import AppChrome from '@/components/layout/AppChrome.vue'
import ToastHost from '@/components/ui/ToastHost.vue'

const route = useRoute()
const auth = useAuthStore()

const isBlankLayout = computed(() => route.meta.layout === 'blank')
const isAdminShell = computed(() => route.matched.some((r) => r.meta.adminLayout))

onMounted(() => {
  void auth.ensureLoaded()
})
</script>

<template>
  <div class="app-root">
    <template v-if="isBlankLayout">
      <div class="layout-blank">
        <router-view />
      </div>
    </template>
    <router-view v-else-if="isAdminShell" />
    <AppChrome v-else>
      <router-view />
    </AppChrome>
    <ToastHost />
  </div>
</template>
