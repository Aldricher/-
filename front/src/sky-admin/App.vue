<template>
  <div id="app">
    <router-view />
  </div>
</template>

<script setup lang="ts">
import { onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import Cookies from 'js-cookie'
import { hideAiChat, initAiChat } from '@sky/utils/aiChat'

const route = useRoute()

function syncAiChat() {
  const hasToken = Boolean(Cookies.get('token'))
  const isLoginPage = route.path === '/admin/login'

  if (!hasToken || isLoginPage) {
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
