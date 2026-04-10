<!--  -->
<template>
  <div class="input-auto-complete">
    <el-input
      v-model="input"
      :placeholder="placeholder"
      style="width: 250px"
      clearable
      @clear="init"
      @keyup.enter="init"
    >
      <i
        slot="prefix"
        class="el-input__icon el-icon-search"
        style="cursor: pointer"
        @click="init"
      />
    </el-input>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const props = withDefaults(defineProps<{
  data?: Array<any>
  placeholder?: string
  ObKey?: string
}>(), {
  data: () => [],
  placeholder: '',
  ObKey: 'name'
})

const emit = defineEmits(['init'])

const input = ref<any>('')

const init = () => {
  emit('init', input.value)
}
</script>

<style scoped>
.input-auto-complete {
  display: inline-block;
}
</style>
