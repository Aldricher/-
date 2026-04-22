<script setup>
import {
  indexQueryTypes,
  indexQueryHotBlogsScroll,
  indexAddLike,
  indexQueryBlogById
} from '@hmdp/api/user'
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import FootBar from '@hmdp/components/FootBar.vue'
import { User } from '@element-plus/icons-vue'

const router = useRouter()

const staticFeatures = [
  { id: 'ai-service', name: 'AI客服', emoji: '🤖', action: 'openAiAssistant' },
  { id: 's1', name: '外卖', emoji: '外', route: '/takeout' },
  { id: 's2', name: '酒店', emoji: '酒', route: '/hotel' },
  { id: 's3', name: '民宿', emoji: '宿', route: '/homestay' },
  { id: 's4', name: '景点', emoji: '景', route: '/attraction' },
  { id: 's5', name: '电影', emoji: '影', route: '/movie' },
  {
    id: 's6',
    name: '商铺秒杀',
    emoji: '秒',
    route: { path: '/shopList', query: { type: 1, name: '美食' } }
  }
]

const isReachBottom = ref(false)
const types = ref([])
const blogs = ref([])
const current = ref(1)

const toFeature = (feature) => {
  if (feature?.action === 'openAiAssistant') {
    window.dispatchEvent(new Event('hmdp-open-ai-assistant'))
    return
  }
  if (!feature?.route) return
  router.push(feature.route)
}

const toInfo = () => router.push('/InfoHtml')
const toBlogDetail = (blog) => router.push(`/blogDetail/${blog.id}`)
const toShopList = (id, name) => {
  router.push({
    path: '/shopList',
    query: { type: id, name }
  })
}

const queryTypes = async () => {
  try {
    const response = await indexQueryTypes()
    types.value = Array.isArray(response?.data) ? response.data : []
  } catch (error) {
    types.value = []
    console.log('query types failed:', error)
  }
}

const queryHotBlogsScroll = async () => {
  try {
    const { data } = await indexQueryHotBlogsScroll(current.value)
    const list = Array.isArray(data) ? data : []
    list.forEach((b) => {
      b.img = b && b.images ? b.images.split(',')[0] : ''
    })
    blogs.value = blogs.value.concat(list)
  } catch (error) {
    console.log('query blogs failed:', error)
  }
}

const queryBlogById = async (blog) => {
  try {
    const { data } = await indexQueryBlogById(blog.id)
    blog.liked = data.liked
    blog.isLike = data.isLike
  } catch (error) {
    console.log(error)
    blog.liked++
  }
}

const addLike = async (blog) => {
  try {
    await indexAddLike(blog.id)
    await queryBlogById(blog)
  } catch (error) {
    console.log(error)
  }
}

const onScroll = (e) => {
  const scrollTop = e.target.scrollTop
  const offsetHeight = e.target.offsetHeight
  const scrollHeight = e.target.scrollHeight
  if (scrollTop + offsetHeight >= scrollHeight - 4 && !isReachBottom.value) {
    isReachBottom.value = true
    current.value++
    queryHotBlogsScroll().finally(() => {
      isReachBottom.value = false
    })
  }
}

queryTypes()
queryHotBlogsScroll()
</script>

<template>
  <div class="index-page">
    <div class="home-shell">
      <div class="search-bar">
        <div class="brand-title">悦生活智能服务平台</div>
        <div class="city-btn">杭州</div>
        <div class="search-input">
          <el-input size="mini" placeholder="请输入商户名、地点">
            <template v-slot:prefix>
              <i class="el-input__icon el-icon-search"></i>
            </template>
          </el-input>
        </div>
        <div class="header-icon" @click="toInfo">
          <el-icon><User /></el-icon>
        </div>
      </div>

      <div class="type-list">
        <div
          class="type-box"
          v-for="f in staticFeatures"
          :key="f.id"
          @click="toFeature(f)"
        >
          <div class="type-view type-emoji">{{ f.emoji }}</div>
          <div class="type-text">{{ f.name }}</div>
        </div>
        <div
          class="type-box"
          v-for="t in types"
          :key="t.id"
          @click="toShopList(t.id, t.name)"
        >
          <div class="type-view">
            <img :src="'/imgs' + t.icon" alt="" />
          </div>
          <div class="type-text">{{ t.name }}</div>
        </div>
      </div>

      <div class="blog-section">
        <div class="section-head">热门推荐</div>
        <div class="blog-list" @scroll="onScroll">
          <div class="blog-box" v-for="b in blogs" :key="b.id">
            <div class="blog-img" @click="toBlogDetail(b)">
              <img :src="b.img" alt="" />
            </div>
            <div class="blog-title">{{ b.title }}</div>
            <div class="blog-foot">
              <div class="blog-user-icon">
                <img :src="b.icon ? b.icon : '/imgs/icons/default-icon.png'" alt="" />
              </div>
              <div class="blog-user-name">{{ b.name }}</div>
              <div class="blog-liked" @click="addLike(b)">
                <svg
                  t="1646634642977"
                  class="icon"
                  viewBox="0 0 1024 1024"
                  version="1.1"
                  xmlns="http://www.w3.org/2000/svg"
                  p-id="2187"
                  width="14"
                  height="14"
                >
                  <path
                    d="M160 944c0 8.8-7.2 16-16 16h-32c-26.5 0-48-21.5-48-48V528c0-26.5 21.5-48 48-48h32c8.8 0 16 7.2 16 16v448zM96 416c-53 0-96 43-96 96v416c0 53 43 96 96 96h96c17.7 0 32-14.3 32-32V448c0-17.7-14.3-32-32-32H96zM505.6 64c16.2 0 26.4 8.7 31 13.9 4.6 5.2 12.1 16.3 10.3 32.4l-23.5 203.4c-4.9 42.2 8.6 84.6 36.8 116.4 28.3 31.7 68.9 49.9 111.4 49.9h271.2c6.6 0 10.8 3.3 13.2 6.1s5 7.5 4 14l-48 303.4c-6.9 43.6-29.1 83.4-62.7 112C815.8 944.2 773 960 728.9 960h-317c-33.1 0-59.9-26.8-59.9-59.9v-455c0-6.1 1.7-12 5-17.1 69.5-109 106.4-234.2 107-364h41.6z m0-64h-44.9C427.2 0 400 27.2 400 60.7c0 127.1-39.1 251.2-112 355.3v484.1c0 68.4 55.5 123.9 123.9 123.9h317c122.7 0 227.2-89.3 246.3-210.5l47.9-303.4c7.8-49.4-30.4-94.1-80.4-94.1H671.6c-50.9 0-90.5-44.4-84.6-95l23.5-203.4C617.7 55 568.7 0 505.6 0z"
                    p-id="2188"
                    :fill="b.isLike ? '#ff6633' : '#82848a'"
                  ></path>
                </svg>
                {{ b.liked }}
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    <FootBar :active-btn="1"></FootBar>
  </div>
</template>

<style>
@import '@hmdp/assets/css/main.css';
@import '@hmdp/assets/css/index.css';

.el-input__inner {
  border-radius: 20px;
}
</style>
