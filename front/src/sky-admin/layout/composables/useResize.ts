import { onBeforeMount, onMounted, onBeforeUnmount } from 'vue'
import { useRoute } from 'vue-router'
import { watch } from 'vue'
import { useAppStore, DeviceType } from '@sky/stores/app'

const WIDTH = 992

export function useResize() {
  const appStore = useAppStore()
  const route = useRoute()

  function isMobile() {
    const rect = document.body.getBoundingClientRect()
    return rect.width - 1 < WIDTH
  }

  function resizeHandler() {
    if (!document.hidden) {
      const mobile = isMobile()
      appStore.toggleDevice(mobile ? DeviceType.Mobile : DeviceType.Desktop)
      if (mobile) appStore.closeSideBar(true)
    }
  }

  watch(
    () => route.path,
    () => {
      if (appStore.device === DeviceType.Mobile && appStore.sidebar.opened) {
        appStore.closeSideBar(false)
      }
    }
  )

  onBeforeMount(() => {
    window.addEventListener('resize', resizeHandler)
  })

  onMounted(() => {
    if (isMobile()) {
      appStore.toggleDevice(DeviceType.Mobile)
      appStore.closeSideBar(true)
    }
  })

  onBeforeUnmount(() => {
    window.removeEventListener('resize', resizeHandler)
  })

  return { appStore }
}
