<script setup>
import { onMounted, onUnmounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ChatLineRound } from '@element-plus/icons-vue'
import { useMessageStore } from '@hmdp/stores'

const router = useRouter()
const messageStore = useMessageStore()

onMounted(() => {
  messageStore.initWebSocket()
  messageStore.fetchUnreadCount()
})

onUnmounted(() => {
  // 不要在组件卸载时销毁 WebSocket，因为全局共用
})
</script>

<template>
  <div class="message-fab" @click="router.push('/message')">
    <el-badge :value="messageStore.unreadCount" :max="99" :hidden="!messageStore.unreadCount">
      <el-icon :size="22"><ChatLineRound /></el-icon>
    </el-badge>
  </div>
</template>

<style scoped>
.message-fab {
  position: fixed;
  right: 20px;
  bottom: 80px;
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea, #764ba2);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.5);
  z-index: 999;
  transition: transform 0.2s;
  color: #fff;
}
.message-fab:hover {
  transform: scale(1.1);
}
</style>
