<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { useMessageStore } from '@hmdp/stores'
import { getMessageList, markAllAsRead } from '@hmdp/api/message'
import { getUser } from '@hmdp/api/user'
import { getShopById } from '@hmdp/api/shop'
import { useUserStore } from '@hmdp/stores'

const router = useRouter()
const userStore = useUserStore()
const messageStore = useMessageStore()

const activeTab = ref(1) // 1-私信 2-商户留言
const sessionList = ref([])
const loading = ref(false)

const tabList = [
  { label: '私信', value: 1 },
  { label: '商户留言', value: 2 }
]

const loadData = async () => {
  loading.value = true
  try {
    const { data } = await getMessageList({
      page: 1,
      size: 50,
      type: activeTab.value
    })
    if (data.code === 1) {
      const records = data.data?.records || data.data?.list || []
      // 为每条会话补充对方用户/店铺信息
      sessionList.value = await Promise.all(records.map(async (item) => {
        const currentUserId = userStore.userInfo?.id
        const targetId = item.messageType === 1
          ? (item.fromUserId === currentUserId ? item.toUserId : item.fromUserId)
          : item.shopId
        let extraInfo = {}
        if (item.messageType === 1 && targetId) {
          try {
            const { data: ud } = await getUser(targetId)
            extraInfo.user = ud?.data || {}
          } catch {}
        } else if (item.messageType === 2 && item.shopId) {
          try {
            const { data: sd } = await getShopById(item.shopId)
            extraInfo.shop = sd?.data || {}
          } catch {}
        }
        return { ...item, targetId, ...extraInfo }
      }))
    }
  } catch (e) {
    ElMessage.error('加载消息列表失败')
  } finally {
    loading.value = false
  }
}

const handleTabChange = (val) => {
  activeTab.value = val
  loadData()
}

const handleAllRead = async () => {
  try {
    const { data } = await markAllAsRead({ type: activeTab.value })
    if (data.code === 1) {
      messageStore.fetchUnreadCount()
      loadData()
      ElMessage.success('全部已读')
    }
  } catch {
    ElMessage.error('操作失败')
  }
}

const goToChat = (item) => {
  if (item.messageType === 1) {
    router.push({ path: `/message/chat/${item.targetId}` })
  } else {
    router.push({ path: `/message/shop/${item.shopId}` })
  }
}

onMounted(() => {
  loadData()
})
</script>

<template>
  <div class="message-center">
    <div class="mc-header">
      <el-icon class="mc-back" @click="router.back()"><ArrowLeft /></el-icon>
      <span class="mc-title">消息中心</span>
      <span class="mc-allread" @click="handleAllRead">全部已读</span>
    </div>

    <div class="mc-tabs">
      <span
        v-for="tab in tabList"
        :key="tab.value"
        :class="['mc-tab', { active: activeTab === tab.value }]"
        @click="handleTabChange(tab.value)"
      >
        {{ tab.label }}
      </span>
    </div>

    <div class="mc-list" v-loading="loading">
      <div v-if="sessionList.length === 0" class="mc-empty">
        暂无消息
      </div>
      <div
        v-for="item in sessionList"
        :key="item.id"
        class="mc-item"
        @click="goToChat(item)"
      >
        <div class="mc-item-avatar">
          <img
            v-if="item.user?.icon"
            :src="item.user.icon"
            class="avatar-img"
          />
          <img
            v-else-if="item.shop?.images"
            :src="item.shop.images.split(',')[0]"
            class="avatar-img"
          />
          <span v-else class="avatar-placeholder">{{ (item.user?.nickName || item.shop?.name || '消').charAt(0) }}</span>
        </div>
        <div class="mc-item-content">
          <div class="mc-item-name">
            {{ item.user?.nickName || item.shop?.name || '未知用户' }}
          </div>
          <div class="mc-item-last">{{ item.content }}</div>
        </div>
        <div class="mc-item-time">
          {{ item.createTime?.substring(0, 16) || '' }}
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.message-center {
  min-height: 100vh;
  background: #f5f5f5;
}
.mc-header {
  position: sticky;
  top: 0;
  display: flex;
  align-items: center;
  padding: 12px 16px;
  background: #fff;
  z-index: 10;
}
.mc-back {
  font-size: 20px;
  cursor: pointer;
  margin-right: 12px;
}
.mc-title {
  flex: 1;
  font-size: 17px;
  font-weight: 600;
}
.mc-allread {
  font-size: 13px;
  color: #667eea;
  cursor: pointer;
}
.mc-tabs {
  display: flex;
  background: #fff;
  border-bottom: 1px solid #eee;
}
.mc-tab {
  flex: 1;
  text-align: center;
  padding: 12px 0;
  font-size: 14px;
  color: #999;
  cursor: pointer;
  position: relative;
}
.mc-tab.active {
  color: #667eea;
  font-weight: 600;
}
.mc-tab.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 30px;
  height: 2px;
  background: #667eea;
  border-radius: 1px;
}
.mc-list {
  background: #fff;
}
.mc-item {
  display: flex;
  align-items: center;
  padding: 14px 16px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
}
.mc-item:active {
  background: #f5f5f5;
}
.mc-item-avatar {
  margin-right: 12px;
  flex-shrink: 0;
}
.avatar-img {
  width: 42px;
  height: 42px;
  border-radius: 50%;
  object-fit: cover;
}
.avatar-placeholder {
  width: 42px;
  height: 42px;
  border-radius: 50%;
  background: #667eea;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  font-weight: 600;
}
.mc-item-content {
  flex: 1;
  min-width: 0;
}
.mc-item-name {
  font-size: 15px;
  font-weight: 500;
  color: #333;
  margin-bottom: 4px;
}
.mc-item-last {
  font-size: 13px;
  color: #999;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.mc-item-time {
  font-size: 12px;
  color: #bbb;
  flex-shrink: 0;
  margin-left: 8px;
}
.mc-empty {
  padding: 60px 0;
  text-align: center;
  color: #ccc;
  font-size: 14px;
}
</style>
