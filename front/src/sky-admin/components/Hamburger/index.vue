<template>
  <div :class="[{'is-active': isActive}]" @click="toggleClick">
    <svg-icon name="hamburger" width="20" height="20" />
  </div>
</template>

<script setup lang="ts">
const props = withDefaults(defineProps<{
  isActive?: boolean
}>(), {
  isActive: false
})

const emit = defineEmits(['toggleClick'])

const toggleClick = () => {
  emit('toggleClick')
}
</script>

<style lang="scss" scoped>
.svg-icon {
  vertical-align: middle;
}

.is-active {
  transform: rotate(180deg);
}
</style>
