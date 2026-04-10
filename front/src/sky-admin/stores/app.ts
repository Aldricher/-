import { defineStore } from 'pinia'
import { getSidebarStatus, setSidebarStatus } from '@sky/utils/cookies'

export enum DeviceType {
  Mobile,
  Desktop
}

export const useAppStore = defineStore('app', {
  state: () => ({
    sidebar: {
      opened: true,
      withoutAnimation: false
    },
    device: DeviceType.Desktop,
    statusNumber: 0
  }),
  actions: {
    toggleSideBar(withoutAnimation: boolean) {
      this.sidebar.opened = !this.sidebar.opened
      this.sidebar.withoutAnimation = withoutAnimation
      setSidebarStatus(this.sidebar.opened ? 'opened' : 'closed')
    },
    closeSideBar(withoutAnimation: boolean) {
      this.sidebar.opened = false
      this.sidebar.withoutAnimation = withoutAnimation
      setSidebarStatus('closed')
    },
    toggleDevice(device: DeviceType) {
      this.device = device
    },
    setStatusNumber(val: number) {
      this.statusNumber = val
    }
  }
})
