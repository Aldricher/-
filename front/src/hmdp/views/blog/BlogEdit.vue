<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowRight, Search } from '@element-plus/icons-vue'
import { useUserStore } from '@hmdp/stores'
import {
  uploadBlogImage,
  deleteBlogImage,
  queryShopsByName,
  createBlog
} from '@hmdp/api/blog'
import { ElMessage } from 'element-plus'
import { streamFetch } from '@/utils/stream'
// import { showToast } from 'vant'

const router = useRouter()
const userStore = useUserStore()

// 数据定义
const fileInput = ref(null)
const fileList = ref([]) // 文件路径列表（用于提交）
const previewList = ref([]) // 本地预览 blob URL 列表
const params = reactive({
  title: '',
  content: ''
})
const showDialog = ref(false)
const aiGenerating = ref(false)
const showAiPanel = ref(false)
const aiKeywords = ref('')

const generateByAi = () => {
  const keywords = aiKeywords.value.trim()
  if (!keywords) {
    ElMessage.warning('请输入关键词')
    return
  }
  aiGenerating.value = true
  params.content = ''
  const token = userStore.getToken()
  streamFetch(
    '/api/ai/blog/generate',
    { title: params.title, shopName: selectedShop.value?.name || '', keywords },
    (chunk) => { params.content += chunk },
    () => { aiGenerating.value = false; showAiPanel.value = false },
    (err) => { ElMessage.error('AI 生成失败：' + err.message); aiGenerating.value = false },
    token ? { Authorization: token } : {}
  )
}
const shops = ref([]) // 商户信息
const shopName = ref('') // 商户名称
const selectedShop = ref({}) // 选中的商户

// 生命周期钩子
onMounted(() => {
  checkLogin()
  queryShops()
})

// 方法定义
const checkLogin = () => {
  // 获取token
  const token = userStore.getToken()
  if (!token) {
    router.push('/login')
    return
  }

  // TODO: 查询用户信息
  // 这里可以添加获取用户信息的API调用
}

const queryShops = () => {
  queryShopsByName(shopName.value)
    .then((res) => {
      shops.value = res.data
    })
    .catch((err) => {
      ElMessage.error(err.message || '获取商户列表失败')
    })
}

const selectShop = (shop) => {
  selectedShop.value = shop
  showDialog.value = false
}

// const submitBlog = () => {
//   if (!params.title) {
//     ElMessage.warning('请输入标题')
//     return
//   }

//   if (!params.content) {
//     ElMessage.warning('请输入内容')
//     return
//   }

//   if (fileList.value.length === 0) {
//     ElMessage.warning('请上传至少一张图片')
//     return
//   }

//   if (!selectedShop.value.id) {
//     ElMessage.warning('请选择关联商户')
//     return
//   }

//   const data = {
//     ...params,
//     images: fileList.value.join(','),
//     shopId: selectedShop.value.id
//   }

//   createBlog(data)
//     .then(() => {
//       ElMessage.success('发布成功')
//       router.push('/infoHtml')
//     })
//     .catch((err) => {
//       ElMessage.error(err.message || '发布失败')
//     })
// }

const openFileDialog = () => {
  fileInput.value.click()
}

const fileSelected = (event) => {
  const file = event.target.files[0]
  if (!file) return

  const previewUrl = URL.createObjectURL(file)
  const formData = new FormData()
  formData.append('file', file)
  event.target.value = ''

  uploadBlogImage(formData)
    .then((res) => {
      console.log('上传返回:', res)
      fileList.value.push(res.data)
      previewList.value.push(previewUrl)
    })
    .catch((err) => {
      URL.revokeObjectURL(previewUrl)
      ElMessage.error(err.message || '上传图片失败')
    })
}

const deletePic = (index) => {
  const imagePath = fileList.value[index]
  deleteBlogImage(imagePath)
    .then(() => {
      URL.revokeObjectURL(previewList.value[index])
      fileList.value.splice(index, 1)
      previewList.value.splice(index, 1)
    })
    .catch((err) => {
      ElMessage.error(err.message || '删除图片失败')
    })
}

const goBack = () => {
  router.back()
}

const publishBlog = async () => {
  if (!params.title) {
    ElMessage.warning('请输入标题')
    return
  }
  if (!params.content) {
    ElMessage.warning('请输入内容')
    return
  }
  if (fileList.value.length === 0) {
    ElMessage.warning('请上传图片')
    return
  }

  try {
    const blogData = {
      title: params.title,
      content: params.content,
      images: fileList.value.join(','),
      shopId: selectedShop.value ? selectedShop.value.id : null
    }

    await createBlog(blogData)
    ElMessage.success('发布成功')
    router.push('/infoHtml')
  } catch (error) {
    console.error('发布失败', error)
    ElMessage.error('发布失败')
  }
}
</script>

<template>
  <div class="blog-edit">
    <div class="header">
      <div class="left" @click="goBack">
        <i class="iconfont icon-arrow-left"></i>
      </div>
      <div class="title">发布笔记</div>
      <div class="right" @click="publishBlog">发布</div>
    </div>

    <div class="upload-box">
      <input
        type="file"
        @change="fileSelected"
        name="file"
        ref="fileInput"
        style="display: none"
      />
      <div class="upload-btn" @click="openFileDialog">
        <i class="iconfont icon-camera"></i>
        <span>上传图片</span>
      </div>
      <div class="pic-list" v-if="previewList.length > 0">
        <div class="pic-box" v-for="(f, i) in previewList" :key="i">
          <img :src="f" alt="图片" />
          <div class="delete" @click="deletePic(i)">
            <i class="iconfont icon-close"></i>
          </div>
        </div>
      </div>
    </div>

    <div class="blog-title">
      <input type="text" v-model="params.title" placeholder="标题" />
    </div>

    <div class="blog-content">
      <textarea
        v-model="params.content"
        placeholder="分享你的美食体验..."
      ></textarea>
      <div class="ai-write-bar">
        <span class="ai-write-btn" @click="showAiPanel = !showAiPanel">🤖 AI 帮我写</span>
      </div>
      <div v-if="showAiPanel" class="ai-write-panel">
        <input
          v-model="aiKeywords"
          class="ai-keywords-input"
          placeholder="输入关键词，如：辣、招牌、环境好"
        />
        <button class="ai-gen-btn" :disabled="aiGenerating" @click="generateByAi">
          {{ aiGenerating ? '生成中...' : '生成食评' }}
        </button>
      </div>
    </div>

    <div class="divider"></div>

    <div class="blog-shop" @click="showDialog = true">
      <div class="shop-left">关联商户</div>
      <div v-if="selectedShop.name">{{ selectedShop.name }}</div>
      <div v-else>
        去选择&nbsp;<el-icon><ArrowRight /></el-icon>
      </div>
    </div>

    <div class="mask" v-show="showDialog" @click="showDialog = false"></div>

    <el-dialog
      v-model="showDialog"
      title="选择商户"
      width="90%"
      :show-close="false"
      :close-on-click-modal="false"
    >
      <div class="search-bar">
        <div class="city-select">
          杭州 <el-icon><ArrowRight /></el-icon>
        </div>
        <div class="search-input">
          <el-icon @click="queryShops"><Search /></el-icon>
          <el-input
            v-model="shopName"
            placeholder="搜索商户名称"
            @keyup.enter="queryShops"
          ></el-input>
        </div>
      </div>

      <div class="shop-list">
        <div
          v-for="s in shops"
          :key="s.id"
          class="shop-item"
          @click="selectShop(s)"
        >
          <div class="shop-name">{{ s.name }}</div>
          <div>{{ s.area }}</div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<style scoped>
@import '@hmdp/assets/css/blog-edit.css';
.ai-write-bar {
  padding: 6px 0 2px;
}
.ai-write-btn {
  font-size: 13px;
  color: #764ba2;
  cursor: pointer;
  user-select: none;
}
.ai-write-panel {
  display: flex;
  gap: 8px;
  margin-top: 6px;
}
.ai-keywords-input {
  flex: 1;
  border: 1px solid #ddd;
  border-radius: 6px;
  padding: 5px 10px;
  font-size: 13px;
  outline: none;
}
.ai-keywords-input:focus { border-color: #764ba2; }
.ai-gen-btn {
  padding: 5px 14px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: #fff;
  border: none;
  border-radius: 6px;
  font-size: 13px;
  cursor: pointer;
  white-space: nowrap;
}
.ai-gen-btn:disabled { background: #ccc; cursor: not-allowed; }
</style>
