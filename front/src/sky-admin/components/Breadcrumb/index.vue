<template>
  <el-breadcrumb
    class="app-breadcrumb"
    separator="/"
  >
    <transition-group name="breadcrumb">
      <el-breadcrumb-item
        v-for="(item, index) in breadcrumbs"
        :key="item.path"
      >
        <span
          v-if="item.redirect === 'noredirect' || index === breadcrumbs.length-1"
          class="no-redirect"
        >{{ item.meta.title }}</span>
        <a
          v-else
          @click.prevent="handleLink(item)"
        >{{ item.meta.title }}</a>
      </el-breadcrumb-item>
    </transition-group>
  </el-breadcrumb>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import type { RouteRecordNormalized } from 'vue-router'
import pathToRegexp from 'path-to-regexp'

const route = useRoute()
const router = useRouter()

const breadcrumbs = ref<RouteRecordNormalized[]>([])

const getBreadcrumb = () => {
  let matched = route.matched.filter(
    item => item.meta && item.meta.title
  )
  // const first = matched[0]
  // if (!isDashboard(first)) {
  //   matched = [
  //     { path: '/', meta: { title: '集团管理' } } as RouteRecordNormalized
  //   ].concat(matched)
  // }
  breadcrumbs.value = matched.filter(item => {
    return item.meta && item.meta.title && item.meta.breadcrumb !== false
  })
}

const isDashboard = (route: RouteRecordNormalized) => {
  const name = route && route.meta && route.meta.title
  return name === '集团管理'
}

const pathCompile = (path: string) => {
  const { params } = route
  const toPath = pathToRegexp.compile(path)
  return toPath(params)
}

const handleLink = (item: any) => {
  const { redirect, path } = item
  if (redirect) {
    router.push(redirect as string)
    return
  }
  router.push(pathCompile(path))
}

watch(() => route.path, (newRoute) => {
  if (route.path.startsWith('/redirect/')) {
    return
  }
  getBreadcrumb()
})

getBreadcrumb()
</script>

<style lang="scss" scoped>
.el-breadcrumb__inner,
.el-breadcrumb__inner a {
  font-weight: 400 !important;
}

.app-breadcrumb.el-breadcrumb {
  display: inline-block;
  font-size: 14px;
  line-height: 50px;
  margin-left: 8px;

  .no-redirect {
    color: #97a8be;
    cursor: text;
  }
}
</style>
