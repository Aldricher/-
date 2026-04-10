import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getUnreadCount } from '@hmdp/api/message'
import { initWs, destroyWs } from '@hmdp/utils/ws'
import { useUserStore } from '@hmdp/stores'

export const useMessageStore = defineStore(
  'Hmdp-Message',
  () => {
    const unreadCount = ref(0)
    const wsConnected = ref(false)
    let wsInitialized = false

    function setUnreadCount(count) {
      unreadCount.value = count
    }

    function incrementUnread() {
      unreadCount.value++
    }

    function setWsConnected(connected) {
      wsConnected.value = connected
    }

    async function fetchUnreadCount() {
      try {
        const { data } = await getUnreadCount()
        if (data.code === 1) {
          setUnreadCount(data.data || 0)
        }
      } catch (e) {
        console.error('获取未读消息数失败', e)
      }
    }

    function initWebSocket() {
      if (wsInitialized) return
      const userStore = useUserStore()
      const userId = userStore.userInfo?.id
      if (!userId) return

      wsInitialized = true
      initWs(userId, {
        onConnected: () => setWsConnected(true),
        onDisconnected: () => setWsConnected(false),
        onMessage: (msg) => {
          // 新消息推送，增加未读计数
          if (msg.type === 'new_message') {
            incrementUnread()
          }
        }
      })
    }

    function destroy() {
      destroyWs()
      wsInitialized = false
    }

    return {
      unreadCount,
      wsConnected,
      setUnreadCount,
      incrementUnread,
      setWsConnected,
      fetchUnreadCount,
      initWebSocket,
      destroy
    }
  },
  {
    persist: {
      paths: ['unreadCount']
    }
  }
)
