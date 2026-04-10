<template>
  <svg :class="svgClass" :style="{ width: width + 'px', height: height + 'px' }" aria-hidden="true">
    <use :xlink:href="iconName" />
  </svg>
</template>

<script setup lang="ts">
import { computed } from 'vue'

const props = withDefaults(defineProps<{
  name: string
  className?: string
  width?: number
  height?: number
}>(), {
  className: '',
  width: 16,
  height: 16
})

const iconName = computed(() => `#icon-${props.name}`)
const svgClass = computed(() => {
  if (props.className) {
    return `svg-icon ${props.className}`
  }
  return 'svg-icon'
})
</script>

<style scoped>
.svg-icon {
  fill: currentColor;
  overflow: hidden;
  vertical-align: middle;
}
</style>
