<template>
  <router-view />
  <AiAssistant v-if="!route.path.startsWith('/admin')" />
</template>

<script setup lang="ts">
import { onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import AiAssistant from '@hmdp/components/AiAssistant.vue'
import Cookies from 'js-cookie'
import { hideAiChat, initAiChat } from '@sky/utils/aiChat'

const route = useRoute()

function syncAiChat() {
  const hasToken = Boolean(Cookies.get('token'))
  const isAdminRoute = route.path.startsWith('/admin')
  const isLoginPage = route.path === '/admin/login'

  if (!isAdminRoute || !hasToken || isLoginPage) {
    hideAiChat()
    return
  }

  initAiChat().catch((error) => {
    console.error('AI chat init failed:', error)
  })
}

onMounted(() => {
  syncAiChat()
})

watch(
  () => route.path,
  () => {
    syncAiChat()
  }
)
</script>