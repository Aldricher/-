<template>
  <div>
    <div class="logo">
      <div v-if="!isCollapse" class="sidebar-logo">
        <span class="brand-text">商家后台</span>
      </div>
      <div v-else class="sidebar-logo-mini">
        <span class="brand-mini">商家后台</span>
      </div>
    </div>
    <el-scrollbar wrap-class="scrollbar-wrapper">
      <el-menu
        :default-openeds="defOpen"
        :default-active="defAct"
        :collapse="isCollapse"
        :background-color="variables.menuBg"
        :text-color="variables.menuText"
        :active-text-color="variables.menuActiveText"
        :unique-opened="false"
        :collapse-transition="false"
        mode="vertical"
      >
        <sidebar-item
          v-for="route in routes"
          :key="route.path"
          :item="route"
          :base-path="'/admin/' + route.path"
          :is-collapse="isCollapse"
        />
      </el-menu>
    </el-scrollbar>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import { useAppStore } from '@sky/stores/app'
import SidebarItem from './SidebarItem.vue'

type MenuRoute = RouteRecordRaw & {
  path: string
  children?: MenuRoute[]
  meta?: {
    title?: string
    icon?: string
    hidden?: boolean
  }
}

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()

const defOpen = computed(() => ['/admin'])
const defAct = computed(() => route.path)
const isCollapse = computed(() => !appStore.sidebar.opened)

const routes = computed(() => {
  const allRoutes = (router.options.routes as unknown as MenuRoute[]) || []
  const menu = allRoutes.find((r) => r.path === '/admin')
  return menu ? menu.children || [] : []
})

const variables = {
  menuBg: '#001529',
  menuText: '#bfcbd9',
  menuActiveText: '#1890FF'
}
</script>

<style lang="scss" scoped>
.logo {
  text-align: center;
  background-color: #ffc100;
  padding: 15px 0 0;
  height: 60px;
  img { display: inline-block; }
  .brand-text {
    color: #fff;
    font-size: 18px;
    font-weight: 600;
    letter-spacing: 2px;
  }
  .brand-mini {
    color: #fff;
    font-size: 20px;
    font-weight: 600;
    width: 30px;
    height: 30px;
    display: inline-flex;
    align-items: center;
    justify-content: center;
    background: #1890FF;
    border-radius: 4px;
  }
}
.sidebar-logo-mini img { width: 30px; height: 30px; }
.el-scrollbar { height: 100%; background-color: rgb(52, 55, 68); }
.el-menu {
  border: none;
  height: calc(95vh - 23px);
  width: 100% !important;
  padding: 47px 15px 0;
}
</style>
