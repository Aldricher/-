<template>
  <div class="ai-page">
    <el-tabs v-model="activeTab" class="ai-tabs">
      <!-- Tab 1: 菜品文案生成 -->
      <el-tab-pane label="菜品文案生成" name="dish">
        <div class="ai-panel">
          <div class="ai-form">
            <el-form :model="dishForm" label-width="90px" size="default">
              <el-form-item label="菜品名称">
                <el-input v-model="dishForm.dishName" placeholder="如：红烧肉" />
              </el-form-item>
              <el-form-item label="菜品分类">
                <el-input v-model="dishForm.categoryName" placeholder="如：热菜" />
              </el-form-item>
              <el-form-item label="价格">
                <el-input v-model="dishForm.price" placeholder="如：38" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :loading="dishLoading" @click="generateDishDesc">生成文案</el-button>
                <el-button @click="copyText(dishResult)" :disabled="!dishResult">复制</el-button>
              </el-form-item>
            </el-form>
          </div>
          <div class="ai-result-box">
            <div class="ai-result-label">生成结果</div>
            <div class="ai-result-text">{{ dishResult || '点击「生成文案」开始生成...' }}<span v-if="dishLoading" class="ai-cursor">▌</span></div>
          </div>
        </div>
      </el-tab-pane>

      <!-- Tab 2: 销售分析 -->
      <el-tab-pane label="销售分析建议" name="sales">
        <div class="ai-panel">
          <div class="ai-sales-header">
            <span class="ai-hint">基于近30天订单数据，AI 给出经营建议</span>
            <el-button type="primary" :loading="salesLoading" @click="getSalesAnalysis">开始分析</el-button>
          </div>
          <div class="ai-result-box">
            <div class="ai-result-label">分析结果</div>
            <div class="ai-result-text">{{ salesResult || '点击「开始分析」获取建议...' }}<span v-if="salesLoading" class="ai-cursor">▌</span></div>
          </div>
        </div>
      </el-tab-pane>

      <!-- Tab 3: 智能问答 -->
      <el-tab-pane label="智能问答" name="chat">
        <div class="ai-panel ai-chat-panel">
          <div class="ai-message-list" ref="messageListRef">
            <div v-if="chatMessages.length === 0" class="ai-empty">你好！有什么经营问题可以问我 😊</div>
            <div
              v-for="(msg, i) in chatMessages"
              :key="i"
              :class="['ai-message', msg.role === 'user' ? 'ai-message-user' : 'ai-message-ai']"
            >
              <div class="ai-bubble">
                {{ msg.content }}<span v-if="msg.role === 'ai' && chatLoading && i === chatMessages.length - 1" class="ai-cursor">▌</span>
              </div>
            </div>
          </div>
          <div class="ai-chat-input-area">
            <el-input
              v-model="chatInput"
              placeholder="输入问题，Enter 发送"
              @keydown.enter.prevent="sendChat"
            />
            <el-button type="primary" :disabled="chatLoading" @click="sendChat">发送</el-button>
            <el-button @click="clearChat">清空</el-button>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { streamFetch } from '@/utils/stream'
import { getToken } from '@sky/utils/cookies'

const activeTab = ref('dish')

// 获取管理端 token（存储在 Cookie 中）
const getAdminToken = () => getToken() || ''

// ---- Tab1: 菜品文案 ----
const dishForm = ref({ dishName: '', categoryName: '', price: '' })
const dishResult = ref('')
const dishLoading = ref(false)

const generateDishDesc = () => {
  if (!dishForm.value.dishName) { ElMessage.warning('请输入菜品名称'); return }
  dishResult.value = ''
  dishLoading.value = true
  streamFetch(
    '/sky-api/ai/dish/desc',
    { ...dishForm.value },
    (chunk) => { dishResult.value += chunk },
    () => { dishLoading.value = false },
    (err) => { ElMessage.error('生成失败：' + err.message); dishLoading.value = false },
    { token: getAdminToken() }
  )
}

// ---- Tab2: 销售分析 ----
const salesResult = ref('')
const salesLoading = ref(false)

const getSalesAnalysis = () => {
  salesResult.value = ''
  salesLoading.value = true
  streamFetch(
    '/sky-api/ai/sales/analysis',
    null,
    (chunk) => { salesResult.value += chunk },
    () => { salesLoading.value = false },
    (err) => { ElMessage.error('分析失败：' + err.message); salesLoading.value = false },
    { token: getAdminToken() },
    'GET'
  )
}

// ---- Tab3: 智能问答 ----
const chatMessages = ref([])
const chatInput = ref('')
const chatLoading = ref(false)
const messageListRef = ref(null)
const sessionId = `admin-${Date.now()}`

const scrollToBottom = () => {
  nextTick(() => {
    if (messageListRef.value) messageListRef.value.scrollTop = messageListRef.value.scrollHeight
  })
}

const sendChat = () => {
  const text = chatInput.value.trim()
  if (!text || chatLoading.value) return
  chatMessages.value.push({ role: 'user', content: text })
  chatInput.value = ''
  chatLoading.value = true
  const aiMsg = { role: 'ai', content: '' }
  chatMessages.value.push(aiMsg)
  scrollToBottom()
  streamFetch(
    '/sky-api/ai/chat',
    { message: text, sessionId },
    (chunk) => { aiMsg.content += chunk; scrollToBottom() },
    () => { chatLoading.value = false },
    (err) => { aiMsg.content = '请求失败：' + err.message; chatLoading.value = false },
    { token: getAdminToken() }
  )
}

const clearChat = () => { chatMessages.value = []; chatLoading.value = false }

const copyText = (text) => {
  if (!text) return
  navigator.clipboard.writeText(text).then(() => ElMessage.success('已复制'))
}
</script>

<style scoped>
.ai-page { padding: 20px; height: 100%; }
.ai-tabs { height: 100%; }
.ai-panel {
  padding: 20px 0;
  display: flex;
  flex-direction: column;
  gap: 20px;
}
.ai-form { max-width: 500px; }
.ai-sales-header {
  display: flex;
  align-items: center;
  gap: 16px;
}
.ai-hint { color: #888; font-size: 13px; }
.ai-result-box {
  border: 1px solid #eee;
  border-radius: 8px;
  padding: 16px;
  min-height: 120px;
  background: #fafafa;
}
.ai-result-label { font-size: 12px; color: #aaa; margin-bottom: 8px; }
.ai-result-text {
  font-size: 14px;
  line-height: 1.8;
  white-space: pre-wrap;
  color: #333;
}
.ai-cursor { animation: blink 1s infinite; }
@keyframes blink { 0%,100%{opacity:1} 50%{opacity:0} }

.ai-chat-panel { height: 500px; }
.ai-message-list {
  flex: 1;
  overflow-y: auto;
  border: 1px solid #eee;
  border-radius: 8px;
  padding: 12px;
  display: flex;
  flex-direction: column;
  gap: 10px;
  background: #fafafa;
  min-height: 380px;
  max-height: 380px;
}
.ai-empty { color: #aaa; font-size: 13px; text-align: center; margin-top: 40px; }
.ai-message { display: flex; }
.ai-message-user { justify-content: flex-end; }
.ai-message-ai { justify-content: flex-start; }
.ai-bubble {
  max-width: 75%;
  padding: 8px 12px;
  border-radius: 10px;
  font-size: 13px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-word;
}
.ai-message-user .ai-bubble { background: #409eff; color: #fff; }
.ai-message-ai .ai-bubble { background: #f0f0f0; color: #333; }
.ai-chat-input-area {
  display: flex;
  gap: 8px;
  align-items: center;
  margin-top: 10px;
}
</style>
