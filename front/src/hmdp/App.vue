<script setup>
import AiAssistant from '@hmdp/components/AiAssistant.vue'
import MessageFab from '@hmdp/components/MessageFab.vue'
</script>

<template>
  <div>
    <router-view></router-view>
    <AiAssistant />
    <MessageFab />
  </div>
</template>

<style scoped></style>
