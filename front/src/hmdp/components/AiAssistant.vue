<script setup>
import { ref, nextTick, onMounted, onBeforeUnmount } from 'vue'
import { useUserStore } from '@hmdp/stores'
import { streamFetch } from '@/utils/stream'

const userStore = useUserStore()

const visible = ref(false)
const inputText = ref('')
const loading = ref(false)
const messageListRef = ref(null)

// 生成唯一 sessionId
const newSessionId = () => `hmdp-${Date.now()}-${Math.random().toString(36).slice(2)}`
const sessionId = ref(newSessionId())

const messages = ref([])

let cancelStream = null

const toggle = () => {
  visible.value = !visible.value
}

const openFromHome = () => {
  visible.value = true
  scrollToBottom()
}

const scrollToBottom = () => {
  nextTick(() => {
    if (messageListRef.value) {
      messageListRef.value.scrollTop = messageListRef.value.scrollHeight
    }
  })
}

const sendMessage = () => {
  const text = inputText.value.trim()
  if (!text || loading.value) return

  messages.value.push({ role: 'user', content: text })
  inputText.value = ''
  loading.value = true

  const aiMsg = { role: 'ai', content: '' }
  messages.value.push(aiMsg)
  scrollToBottom()

  const token = userStore.getToken()
  cancelStream = streamFetch(
    '/api/ai/chat',
    { message: text, sessionId: sessionId.value },
    (chunk) => {
      aiMsg.content += chunk
      scrollToBottom()
    },
    () => { loading.value = false },
    (err) => {
      aiMsg.content = '请求失败：' + err.message
      loading.value = false
    },
    token ? { Authorization: token } : {}
  )
}

const onKeydown = (e) => {
  if (e.key === 'Enter' && !e.shiftKey) {
    e.preventDefault()
    sendMessage()
  }
}

const clearHistory = () => {
  if (cancelStream) cancelStream()
  messages.value = []
  loading.value = false
  sessionId.value = newSessionId()
}

onMounted(() => {
  window.addEventListener('hmdp-open-ai-assistant', openFromHome)
})

onBeforeUnmount(() => {
  window.removeEventListener('hmdp-open-ai-assistant', openFromHome)
})
</script>

<template>
  <!-- 悬浮按钮 -->
  <div class="ai-fab" @click="toggle" title="AI 助手">
    <span class="ai-fab-icon">🤖</span>
  </div>

  <!-- 对话框 -->
  <div v-if="visible" class="ai-dialog">
    <div class="ai-dialog-header">
      <span>AI 助手</span>
      <div class="ai-header-actions">
        <span class="ai-clear" @click="clearHistory" title="清空对话">清空</span>
        <span class="ai-close" @click="visible = false">✕</span>
      </div>
    </div>

    <div class="ai-message-list" ref="messageListRef">
      <div v-if="messages.length === 0" class="ai-empty">
        你好！我是 AI 助手，可以帮你推荐美食、解答问题 😊
      </div>
      <div
        v-for="(msg, i) in messages"
        :key="i"
        :class="['ai-message', msg.role === 'user' ? 'ai-message-user' : 'ai-message-ai']"
      >
        <div class="ai-bubble">{{ msg.content }}<span v-if="msg.role === 'ai' && loading && i === messages.length - 1" class="ai-cursor">▌</span></div>
      </div>
    </div>

    <div class="ai-input-area">
      <textarea
        v-model="inputText"
        class="ai-input"
        placeholder="输入问题，Enter 发送，Shift+Enter 换行"
        rows="2"
        @keydown="onKeydown"
      />
      <button class="ai-send-btn" :disabled="loading" @click="sendMessage">发送</button>
    </div>
  </div>
</template>

<style scoped>
.ai-fab {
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
}
.ai-fab:hover { transform: scale(1.1); }
.ai-fab-icon { font-size: 22px; }

.ai-dialog {
  position: fixed;
  right: 20px;
  bottom: 140px;
  width: 340px;
  height: 480px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 8px 32px rgba(0,0,0,0.18);
  display: flex;
  flex-direction: column;
  z-index: 998;
  overflow: hidden;
}

.ai-dialog-header {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: #fff;
  padding: 12px 16px;
  font-size: 15px;
  font-weight: 600;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.ai-header-actions { display: flex; gap: 12px; align-items: center; }
.ai-clear { font-size: 12px; cursor: pointer; opacity: 0.85; }
.ai-clear:hover { opacity: 1; }
.ai-close { cursor: pointer; font-size: 16px; }

.ai-message-list {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.ai-empty { color: #aaa; font-size: 13px; text-align: center; margin-top: 40px; }

.ai-message { display: flex; }
.ai-message-user { justify-content: flex-end; }
.ai-message-ai { justify-content: flex-start; }

.ai-bubble {
  max-width: 75%;
  padding: 8px 12px;
  border-radius: 12px;
  font-size: 13px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-word;
}
.ai-message-user .ai-bubble { background: #667eea; color: #fff; border-bottom-right-radius: 4px; }
.ai-message-ai .ai-bubble { background: #f0f0f0; color: #333; border-bottom-left-radius: 4px; }
.ai-cursor { animation: blink 1s infinite; }
@keyframes blink { 0%,100%{opacity:1} 50%{opacity:0} }

.ai-input-area {
  padding: 10px;
  border-top: 1px solid #eee;
  display: flex;
  gap: 8px;
  align-items: flex-end;
}
.ai-input {
  flex: 1;
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 6px 10px;
  font-size: 13px;
  resize: none;
  outline: none;
  font-family: inherit;
}
.ai-input:focus { border-color: #667eea; }
.ai-send-btn {
  padding: 6px 14px;
  background: #667eea;
  color: #fff;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 13px;
  white-space: nowrap;
}
.ai-send-btn:disabled { background: #ccc; cursor: not-allowed; }
</style>
