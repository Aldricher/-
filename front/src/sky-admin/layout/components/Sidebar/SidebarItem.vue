<template>
  <div>
    <div
      v-if="!item.meta || !item.meta.hidden"
      :class="['menu-wrapper', 'full-mode', { 'first-level': isFirstLevel }]"
    >
      <template v-if="theOnlyOneChild && !theOnlyOneChild.children">
        <sidebar-item-link v-if="theOnlyOneChild.meta" :to="resolvePath(theOnlyOneChild.path)">
          <el-menu-item
            :index="resolvePath(theOnlyOneChild.path)"
            :class="{ 'submenu-title-noDropdown': isFirstLevel }"
          >
            <i v-if="theOnlyOneChild.meta.icon" class="iconfont" :class="theOnlyOneChild.meta.icon" />
            <template v-if="theOnlyOneChild.meta.title" #title>
              {{ theOnlyOneChild.meta.title }}
            </template>
          </el-menu-item>
        </sidebar-item-link>
      </template>
      <el-sub-menu v-else :index="resolvePath(item.path)" teleported>
        <template #title>
          <i v-if="item.meta && item.meta.icon" class="iconfont" :class="item.meta.icon" />
          <span v-if="item.meta && item.meta.title">{{ item.meta.title }}</span>
        </template>
        <template v-if="item.children">
          <sidebar-item
            v-for="child in item.children"
            :key="child.path"
            :item="child"
            :is-collapse="isCollapse"
            :is-first-level="false"
            :base-path="resolvePath(child.path)"
            class="nest-menu"
          />
        </template>
      </el-sub-menu>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { isExternal } from '@sky/utils/validate'
import SidebarItemLink from './SidebarItemLink.vue'

const props = defineProps<{
  item: any
  isCollapse?: boolean
  isFirstLevel?: boolean
  basePath?: string
}>()

const showingChildNumber = computed(() => {
  if (!props.item.children) return 0
  return props.item.children.filter((c: any) => !c.meta?.hidden).length
})

const theOnlyOneChild = computed(() => {
  if (showingChildNumber.value > 0) return null
  if (props.item.children) {
    for (const child of props.item.children) {
      if (!child.meta || !child.meta.hidden) return child
    }
  }
  return { ...props.item, path: '' }
})

function resolvePath(routePath: string) {
  if (isExternal(routePath)) return routePath
  const base = props.basePath || ''
  if (isExternal(base)) return base
  if (!routePath) return base
  if (routePath.startsWith('/')) return routePath
  return base.replace(/\/$/, '') + '/' + routePath
}
</script>
