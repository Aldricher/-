<script setup>
import { ref, onMounted, nextTick, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Back } from '@element-plus/icons-vue'
import { sendMessage, getMessageList } from '@hmdp/api/message'
import { getShopById } from '@hmdp/api/shop'
import { useUserStore } from '@hmdp/stores'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const shopId = ref(route.params.shopId)
const messages = ref([])
const inputText = ref('')
const sending = ref(false)
const shop = ref({})
const messageListRef = ref(null)

const myUserId = computed(() => userStore.userInfo?.id)

const scrollToBottom = () => {
  nextTick(() => {
    if (messageListRef.value) {
      messageListRef.value.scrollTop = messageListRef.value.scrollHeight
    }
  })
}

const loadShop = async () => {
  try {
    const { data } = await getShopById(shopId.value)
    shop.value = data?.data || {}
  } catch {}
}

const loadMessages = async () => {
  try {
    const { data } = await getMessageList({
      page: 1,
      size: 50,
      type: 2,
      targetUserId: shopId.value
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
    ElMessage.error('加载留言失败')
  }
}

const handleSend = async () => {
  const text = inputText.value.trim()
  if (!text || sending.value) return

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
      toUserId: null,
      messageType: 2,
      shopId: shopId.value
    })
    if (data.code === 1) {
      messages.value[messages.value.length - 1] = {
        ...data.data,
        isMine: true
      }
    }
  } catch {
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

onMounted(() => {
  loadShop()
  loadMessages()
})
</script>

<template>
  <div class="shop-message">
    <div class="sm-header">
      <el-icon class="sm-back" @click="router.back()"><ArrowLeft /></el-icon>
      <div class="sm-shop-info">
        <img
          v-if="shop.images"
          :src="shop.images.split(',')[0]"
          class="sm-avatar"
        />
        <span v-else class="sm-avatar-placeholder">{{ (shop.name || '店').charAt(0) }}</span>
        <span class="sm-name">{{ shop.name || '店铺' }}</span>
      </div>
    </div>

    <div class="sm-messages" ref="messageListRef">
      <div
        v-for="(msg, i) in messages"
        :key="i"
        :class="['sm-msg', { mine: msg.isMine, error: msg.sendError }]"
      >
        <div class="sm-bubble">{{ msg.content }}</div>
        <div class="sm-time">{{ msg.createTime?.substring(0, 16) || '' }}</div>
        <el-icon v-if="msg.sendError" class="sm-error-icon" @click="handleSend"><Back /></el-icon>
      </div>
      <div v-if="messages.length === 0" class="sm-empty">
        暂无留言，向商家咨询吧~
      </div>
    </div>

    <div class="sm-input">
      <textarea
        v-model="inputText"
        class="sm-textarea"
        placeholder="输入留言..."
        rows="1"
        @keydown="onKeydown"
      />
      <button
        class="sm-send-btn"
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
.shop-message {
  min-height: 100vh;
  background: #f5f5f5;
  display: flex;
  flex-direction: column;
}
.sm-header {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  background: #fff;
  border-bottom: 1px solid #eee;
}
.sm-back {
  font-size: 20px;
  cursor: pointer;
  margin-right: 12px;
}
.sm-shop-info {
  display: flex;
  align-items: center;
  gap: 8px;
}
.sm-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
}
.sm-avatar-placeholder {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: #ff6347;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 600;
}
.sm-name {
  font-size: 15px;
  font-weight: 600;
}
.sm-messages {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
}
.sm-msg {
  margin-bottom: 16px;
  display: flex;
  flex-direction: column;
}
.sm-msg.mine {
  align-items: flex-end;
}
.sm-msg.error {
  background: #fff2f0;
  padding: 4px 8px;
  border-radius: 4px;
}
.sm-bubble {
  max-width: 70%;
  padding: 8px 12px;
  border-radius: 12px;
  font-size: 14px;
  line-height: 1.5;
  word-break: break-word;
}
.sm-msg.mine .sm-bubble {
  background: #667eea;
  color: #fff;
  border-bottom-right-radius: 4px;
}
.sm-msg:not(.mine) .sm-bubble {
  background: #fff;
  color: #333;
  border-bottom-left-radius: 4px;
}
.sm-time {
  font-size: 11px;
  color: #bbb;
  margin-top: 2px;
}
.sm-error-icon {
  color: #f56c6c;
  cursor: pointer;
  font-size: 14px;
}
.sm-empty {
  text-align: center;
  color: #ccc;
  padding: 40px 0;
  font-size: 14px;
}
.sm-input {
  display: flex;
  align-items: flex-end;
  padding: 10px;
  background: #fff;
  border-top: 1px solid #eee;
  gap: 8px;
}
.sm-textarea {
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
.sm-textarea:focus {
  border-color: #667eea;
}
.sm-send-btn {
  padding: 8px 16px;
  background: #667eea;
  color: #fff;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
  white-space: nowrap;
}
.sm-send-btn.disabled {
  background: #ccc;
  cursor: not-allowed;
}
</style>
