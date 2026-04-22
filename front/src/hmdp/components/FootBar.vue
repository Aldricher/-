<script setup>
import { useRouter } from 'vue-router'
import { House, Location, ChatDotRound, User } from '@element-plus/icons-vue'
import { useMessageStore } from '@hmdp/stores'

const router = useRouter()
const messageStore = useMessageStore()

defineProps({
  activeBtn: {
    type: Number,
    default: 1
  }
})

const toPage = (i) => {
  if (i === 0) {
    router.push('/blogEdit')
  } else if (i === 4) {
    router.push('/InfoHtml')
  } else if (i === 1) {
    router.push('/')
  } else if (i === 3) {
    router.push('/message')
  }
}
</script>

<template>
  <div class="foot">
    <div
      class="foot-box"
      :class="{ active: activeBtn === 1 }"
      @click="toPage(1)"
    >
      <div class="foot-view">
        <el-icon><House /></el-icon>
      </div>
      <div class="foot-text">首页</div>
    </div>
    <div
      class="foot-box"
      :class="{ active: activeBtn === 2 }"
      @click="toPage(2)"
    >
      <div class="foot-view">
        <el-icon><Location /></el-icon>
      </div>
      <div class="foot-text">地图</div>
    </div>
    <div class="foot-box foot-add" @click="toPage(0)">
      <div class="add-btn-circle">+</div>
    </div>
    <div
      class="foot-box"
      :class="{ active: activeBtn === 3 }"
      @click="toPage(3)"
    >
      <div class="foot-view">
        <el-badge :value="messageStore.unreadCount" :max="99" :hidden="!messageStore.unreadCount">
          <el-icon><ChatDotRound /></el-icon>
        </el-badge>
      </div>
      <div class="foot-text">消息</div>
    </div>
    <div
      class="foot-box"
      :class="{ active: activeBtn === 4 }"
      @click="toPage(4)"
    >
      <div class="foot-view">
        <el-icon><User /></el-icon>
      </div>
      <div class="foot-text">我的</div>
    </div>
  </div>
</template>

<style scoped>
.foot-view :deep(.el-icon) {
  font-size: 22px;
  transition: transform 0.15s;
}

.active .foot-view :deep(.el-icon) {
  transform: scale(1.18);
}

.active .foot-text {
  position: relative;
}

.active .foot-text::after {
  content: '';
  display: block;
  width: 16px;
  height: 2px;
  background: #ff6633;
  border-radius: 1px;
  margin: 2px auto 0;
}

.foot-add {
  position: relative;
}

.add-btn-circle {
  width: 48px;
  height: 48px;
  background: #ff6633;
  border-radius: 50%;
  color: #fff;
  font-size: 28px;
  line-height: 48px;
  text-align: center;
  box-shadow: 0 2px 8px rgba(255, 102, 51, 0.4);
  margin-top: -16px;
}
</style>
