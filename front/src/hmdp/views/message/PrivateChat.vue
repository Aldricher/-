<script setup>
import { ref, onMounted, nextTick, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Back } from '@element-plus/icons-vue'
import { sendMessage, getMessageList, markAsRead } from '@hmdp/api/message'
import { getUser } from '@hmdp/api/user'
import { useUserStore } from '@hmdp/stores'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const targetUserId = ref(route.params.userId)
const messages = ref([])
const inputText = ref('')
const sending = ref(false)
const targetUser = ref({})
const messageListRef = ref(null)

const myUserId = computed(() => userStore.userInfo?.id)

const scrollToBottom = () => {
  nextTick(() => {
    if (messageListRef.value) {
      messageListRef.value.scrollTop = messageListRef.value.scrollHeight
    }
  })
}

const loadUser = async () => {
  try {
    const { data } = await getUser(targetUserId.value)
    targetUser.value = data?.data || {}
  } catch {}
}

const loadMessages = async () => {
  try {
    const { data } = await getMessageList({
      page: 1,
      size: 50,
      type: 1,
      targetUserId: targetUserId.value
    })
    if (data.code === 1) {
      const records = data.data?.records || data.data?.list || []
      messages.value = records.map((item) => ({
        ...item,
        isMine: item.fromUserId === myUserId.value
      }))
      scrollToBottom()
    }
  } catch {
    ElMessage.error('加载消息失败')
  }
}

const handleSend = async () => {
  const text = inputText.value.trim()
  if (!text || sending.value) return

  // 先放入本地列表
  const localMsg = {
    content: text,
    fromUserId: myUserId.value,
    createTime: new Date().toISOString(),
    isMine: true
  }
  messages.value.push(localMsg)
  inputText.value = ''
  sending.value = true
  scrollToBottom()

  try {
    const { data } = await sendMessage({
      content: text,
      toUserId: targetUserId.value,
      messageType: 1
    })
    if (data.code === 1) {
      // 替换为真实消息
      messages.value[messages.value.length - 1] = {
        ...data.data,
        isMine: true
      }
    }
  } catch (e) {
    messages.value[messages.value.length - 1].sendError = true
    ElMessage.error('发送失败')
  } finally {
    sending.value = false
  }
}

const onKeydown = (e) => {
  if (e.key === 'Enter' && !e.shiftKey) {
    e.preventDefault()
    handleSend()
  }
}

const handleBack = () => {
  router.back()
}

onMounted(() => {
  loadUser()
  loadMessages()
  // 标记最后一条消息为已读
  markAsRead(0).catch(() => {})
})
</script>

<template>
  <div class="private-chat">
    <div class="pc-header">
      <el-icon class="pc-back" @click="handleBack"><ArrowLeft /></el-icon>
      <div class="pc-user-info">
        <img
          v-if="targetUser.icon"
          :src="targetUser.icon"
          class="pc-avatar"
        />
        <span v-else class="pc-avatar-placeholder">{{ (targetUser.nickName || 'U').charAt(0) }}</span>
        <span class="pc-name">{{ targetUser.nickName || '用户' }}</span>
      </div>
    </div>

    <div class="pc-messages" ref="messageListRef">
      <div
        v-for="(msg, i) in messages"
        :key="i"
        :class="['pc-msg', { mine: msg.isMine, error: msg.sendError }]"
      >
        <div class="pc-bubble">{{ msg.content }}</div>
        <div class="pc-time">{{ msg.createTime?.substring(0, 16) || '' }}</div>
        <el-icon v-if="msg.sendError" class="pc-error-icon" @click="handleSend"><Back /></el-icon>
      </div>
      <div v-if="messages.length === 0" class="pc-empty">
        暂无消息，打个招呼吧~
      </div>
    </div>

    <div class="pc-input">
      <textarea
        v-model="inputText"
        class="pc-textarea"
        placeholder="输入消息..."
        rows="1"
        @keydown="onKeydown"
      />
      <button
        class="pc-send-btn"
        :class="{ disabled: !inputText.trim() || sending }"
        :disabled="!inputText.trim() || sending"
        @click="handleSend"
      >
        {{ sending ? '发送中...' : '发送' }}
      </button>
    </div>
  </div>
</template>

<style scoped>
.private-chat {
  min-height: 100vh;
  background: #f5f5f5;
  display: flex;
  flex-direction: column;
}
.pc-header {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  background: #fff;
  border-bottom: 1px solid #eee;
}
.pc-back {
  font-size: 20px;
  cursor: pointer;
  margin-right: 12px;
}
.pc-user-info {
  display: flex;
  align-items: center;
  gap: 8px;
}
.pc-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
}
.pc-avatar-placeholder {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: #667eea;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 600;
}
.pc-name {
  font-size: 15px;
  font-weight: 600;
}
.pc-messages {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
}
.pc-msg {
  margin-bottom: 16px;
  display: flex;
  flex-direction: column;
}
.pc-msg.mine {
  align-items: flex-end;
}
.pc-msg.error {
  background: #fff2f0;
  padding: 4px 8px;
  border-radius: 4px;
}
.pc-bubble {
  max-width: 70%;
  padding: 8px 12px;
  border-radius: 12px;
  font-size: 14px;
  line-height: 1.5;
  word-break: break-word;
}
.pc-msg.mine .pc-bubble {
  background: #667eea;
  color: #fff;
  border-bottom-right-radius: 4px;
}
.pc-msg:not(.mine) .pc-bubble {
  background: #fff;
  color: #333;
  border-bottom-left-radius: 4px;
}
.pc-time {
  font-size: 11px;
  color: #bbb;
  margin-top: 2px;
}
.pc-error-icon {
  color: #f56c6c;
  cursor: pointer;
  font-size: 14px;
}
.pc-empty {
  text-align: center;
  color: #ccc;
  padding: 40px 0;
  font-size: 14px;
}
.pc-input {
  display: flex;
  align-items: flex-end;
  padding: 10px;
  background: #fff;
  border-top: 1px solid #eee;
  gap: 8px;
}
.pc-textarea {
  flex: 1;
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 8px 12px;
  font-size: 14px;
  resize: none;
  outline: none;
  font-family: inherit;
  line-height: 1.4;
}
.pc-textarea:focus {
  border-color: #667eea;
}
.pc-send-btn {
  padding: 8px 16px;
  background: #667eea;
  color: #fff;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
  white-space: nowrap;
}
.pc-send-btn.disabled {
  background: #ccc;
  cursor: not-allowed;
}
</style>
