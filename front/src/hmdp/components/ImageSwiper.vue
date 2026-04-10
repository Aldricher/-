<script setup>
import { ref, onMounted, nextTick } from 'vue'

const props = defineProps({
  images: {
    type: Array,
    default: () => []
  }
})

const swiper = ref(null)
const _width = ref(0)
const items = ref([])
const active = ref(0)
const start = ref({ x: 0, y: 0 })
const move = ref({ x: 0, y: 0 })
const sensitivity = ref(60)
const resistance = ref(0.3)
const isMoving = ref(false)

const initSwiper = () => {
  const container = swiper.value
  if (!container) return
  items.value = container.querySelectorAll('.swiper-item')
  _width.value = container.offsetWidth || document.documentElement.offsetWidth
  setTransform()
  setTransition('none')
}

const setTransform = (offset = 0) => {
  items.value.forEach((item, i) => {
    const distance = (i - active.value) * _width.value + offset
    const transform = `translate3d(${distance}px, 0, 0)`
    item.style.webkitTransform = transform
    item.style.transform = transform
  })
}

const setTransition = (duration = 300) => {
  const transition = typeof duration === 'number' ? `${duration}ms` : duration
  items.value.forEach((item) => {
    item.style.webkitTransition = transition
    item.style.transition = transition
  })
}

const moveStart = (e) => {
  start.value.x = e.touches[0].pageX
  start.value.y = e.touches[0].pageY
  setTransition('none')
}

const moving = (e) => {
  e.preventDefault()
  e.stopPropagation()
  let distanceX = e.touches[0].pageX - start.value.x
  let distanceY = e.touches[0].pageY - start.value.y

  if (Math.abs(distanceX) > Math.abs(distanceY)) {
    isMoving.value = true
    move.value.x = start.value.x + distanceX
    move.value.y = start.value.y + distanceY

    if (
      (active.value === 0 && distanceX > 0) ||
      (active.value === items.value.length - 1 && distanceX < 0)
    ) {
      distanceX = distanceX * resistance.value
    }
    setTransform(distanceX)
  }
}

const moveEnd = (e) => {
  if (isMoving.value) {
    e.preventDefault()
    e.stopPropagation()
    const distance = move.value.x - start.value.x

    if (Math.abs(distance) > sensitivity.value) {
      if (distance < 0) {
        go(active.value + 1)
      } else {
        go(active.value - 1)
      }
    } else {
      setTransition()
      setTransform()
    }
    start.value = { x: 0, y: 0 }
    move.value = { x: 0, y: 0 }
    isMoving.value = false
  }
}

const go = (index) => {
  active.value = Math.max(0, Math.min(index, items.value.length - 1))
  setTransition()
  setTransform()
}

onMounted(async () => {
  await nextTick()
  initSwiper()
})
</script>

<template>
  <div
    class="swiper-container"
    ref="swiper"
    @touchstart="moveStart"
    @touchmove="moving"
    @touchend="moveEnd"
  >
    <div class="swiper-item" v-for="(img, i) in images" :key="i">
      <img :src="img" alt="" />
    </div>
    <div class="swiper-dots" v-if="images.length > 1">
      <span
        v-for="(_, i) in images"
        :key="i"
        :class="['dot', { active: i === active }]"
      ></span>
    </div>
  </div>
</template>

<style scoped>
.swiper-container {
  position: relative;
  width: 100%;
  height: 300px;
  overflow: hidden;
}

.swiper-item {
  position: absolute;
  width: 100%;
  height: 100%;
}

.swiper-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.swiper-dots {
  position: absolute;
  bottom: 8px;
  width: 100%;
  display: flex;
  justify-content: center;
  gap: 6px;
}

.dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.6);
}

.dot.active {
  background: #fff;
}
</style>
