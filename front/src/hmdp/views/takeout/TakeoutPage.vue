<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowLeft, ShoppingCartFull } from '@element-plus/icons-vue'
import {
  getTakeoutCategoryList,
  getTakeoutDishList,
  getTakeoutSetmealDish,
  getTakeoutSetmealList,
  getTakeoutShopStatus
} from '@hmdp/api/takeout'

const router = useRouter()
const DEFAULT_IMAGE = '/imgs/icons/default-icon.png'
const deliveryFee = 6

const DRINK_EXACT_NAME_MAP = {
  雪碧: '青柠雪碧（冰爽）',
  可乐: '经典可乐（冰爽）',
  芬达: '橙味芬达（冰爽）',
  美年达: '橙香美年达',
  王老吉: '草本凉茶',
  椰汁: '清甜椰汁',
  酸梅汤: '老北京酸梅汤'
}

const CATEGORY_ALIAS_FALLBACK = ['招牌热菜区', '时令精选区', '主厨推荐区', '经典人气区']
const SETMEAL_ALIAS_FALLBACK = ['人气组合套餐', '精选搭配套餐', '分享推荐套餐', '畅销主题套餐']

const SETMEAL_NAME_FALLBACK = ['人气双拼套餐', '经典分享套餐', '招牌畅享套餐', '家庭实惠套餐']

const ITEM_PREFIX_MAP = {
  drink: ['冰镇', '清爽', '鲜萃', '果香'],
  seafood: ['椒香', '蒜香', '鲜辣', '招牌'],
  beef: ['黑椒', '酱香', '番茄', '孜然'],
  chicken: ['香酥', '椒麻', '蜜汁', '藤椒'],
  pork: ['酱烧', '蒜香', '农家', '川香'],
  mutton: ['孜然', '红焖', '葱爆', '香辣'],
  vegetable: ['清炒', '田园', '蒜蓉', '鲜蔬'],
  tofu: ['家常', '金汤', '麻香', '嫩豆'],
  soup: ['老火', '菌菇', '番茄', '暖胃'],
  staple: ['招牌', '鲜香', '经典', '香辣'],
  dessert: ['奶香', '焦糖', '绵密', '甜心'],
  other: ['招牌', '风味', '特色', '甄选']
}

const ITEM_SUFFIX_MAP = {
  drink: ['饮品', '特调', '茶饮'],
  seafood: ['风味', '小炒', '料理'],
  beef: ['牛肉', '风味', '招牌'],
  chicken: ['鸡肉', '风味', '招牌'],
  pork: ['肉香', '风味', '招牌'],
  mutton: ['羊肉', '风味', '招牌'],
  vegetable: ['时蔬', '小炒', '风味'],
  tofu: ['豆腐', '风味', '小炒'],
  soup: ['汤', '羹', '煲'],
  staple: ['饭', '面', '主食'],
  dessert: ['甜品', '点心'],
  other: ['风味款', '招牌款', '精选款']
}

const categories = ref([])
const activeCategoryId = ref(null)
const menuItems = ref([])
const menuLoading = ref(false)
const shopStatus = ref(1)

const cartItems = ref([])
const cartVisible = ref(false)

const detailVisible = ref(false)
const detailTitle = ref('')
const detailDescription = ref('')
const detailList = ref([])
const detailLoading = ref(false)

const activeCategory = computed(() =>
  categories.value.find((item) => item.id === activeCategoryId.value)
)

const activeCategoryName = computed(() => activeCategory.value?.displayName || '创意菜单')

const cartCountMap = computed(() => {
  const map = {}
  cartItems.value.forEach((item) => {
    map[item.key] = item.count
  })
  return map
})

const totalCount = computed(() => cartItems.value.reduce((sum, item) => sum + item.count, 0))
const subtotalPrice = computed(() =>
  cartItems.value.reduce((sum, item) => sum + item.price * item.count, 0)
)
const payablePrice = computed(() => (totalCount.value > 0 ? subtotalPrice.value + deliveryFee : 0))
const canCheckout = computed(() => totalCount.value > 0 && shopStatus.value === 1)

const normalizePrice = (value) => {
  const num = Number(value)
  return Number.isFinite(num) ? num : 0
}

const formatPrice = (value) => normalizePrice(value).toFixed(2)

const resolveImage = (image) => {
  if (!image) return DEFAULT_IMAGE
  const source = String(image)
  if (/^(https?:)?\/\//.test(source) || source.startsWith('data:')) return source
  if (source.startsWith('/')) return source
  if (source.startsWith('common/download')) return `/api/${source}`
  return `/api/common/download?name=${encodeURIComponent(source)}`
}

const hashSeed = (input = '') => {
  let hash = 2166136261
  for (let i = 0; i < input.length; i++) {
    hash ^= input.charCodeAt(i)
    hash +=
      (hash << 1) + (hash << 4) + (hash << 7) + (hash << 8) + (hash << 24)
  }
  return Math.abs(hash >>> 0)
}

const pickBySeed = (seed, list) => {
  if (!list?.length) return ''
  return list[seed % list.length]
}

const inferItemKind = (raw = '', type = 1) => {
  if (type === 2) return 'setmeal'
  if (/雪碧|可乐|芬达|美年达|饮料|果汁|奶茶|咖啡|茶|啤酒|酒|汽水|苏打|酸梅汤|椰汁|豆浆|矿泉水/i.test(raw)) return 'drink'
  if (/鱼|虾|蟹|蛙|贝|海鲜|鱿|鳕|鲈/i.test(raw)) return 'seafood'
  if (/牛|肥牛|牛腩|牛排/i.test(raw)) return 'beef'
  if (/鸡|鸡腿|鸡翅|鸡排|鸡丁|鸡胸/i.test(raw)) return 'chicken'
  if (/鸭|鸭腿|鸭血/i.test(raw)) return 'pork'
  if (/猪|排骨|里脊|叉烧|肉片|肉丝|五花/i.test(raw)) return 'pork'
  if (/羊|羊排|羊肉/i.test(raw)) return 'mutton'
  if (/豆腐|豆皮|豆干|千页豆腐/i.test(raw)) return 'tofu'
  if (/汤|羹|粥|煲/i.test(raw)) return 'soup'
  if (/饭|面|粉|米线|河粉|炒饭|拌饭|盖饭|手抓饼|馒头|饺|包子/i.test(raw)) return 'staple'
  if (/甜品|蛋糕|布丁|奶冻|冰淇淋|蛋挞|糯米糍/i.test(raw)) return 'dessert'
  if (/蔬|菜|菌|木耳|花菜|西兰花|番茄|黄瓜|茄子|土豆/i.test(raw)) return 'vegetable'
  return 'other'
}

const inferCoreWord = (raw = '', kind = 'other') => {
  const coreRules = [
    { regex: /雪碧/, word: '雪碧' },
    { regex: /可乐/, word: '可乐' },
    { regex: /芬达|美年达/, word: '橙味汽水' },
    { regex: /王老吉|凉茶/, word: '凉茶' },
    { regex: /酸梅汤/, word: '酸梅汤' },
    { regex: /椰汁/, word: '椰汁' },
    { regex: /奶茶/, word: '奶茶' },
    { regex: /咖啡/, word: '咖啡' },
    { regex: /果汁/, word: '果汁' },
    { regex: /鱼|鳕|鲈|鲫|鲤|三文鱼/, word: '鲜鱼' },
    { regex: /虾/, word: '鲜虾' },
    { regex: /蟹/, word: '香蟹' },
    { regex: /蛙/, word: '牛蛙' },
    { regex: /牛|牛腩|肥牛|牛排/, word: '牛肉' },
    { regex: /鸡|鸡腿|鸡翅|鸡排|鸡丁|鸡胸/, word: '鸡肉' },
    { regex: /猪|排骨|里脊|叉烧|五花/, word: '猪肉' },
    { regex: /鸭|鸭腿|鸭血/, word: '鸭肉' },
    { regex: /羊|羊排|羊肉/, word: '羊肉' },
    { regex: /豆腐|豆皮|豆干/, word: '豆腐' },
    { regex: /汤|羹|煲|粥/, word: '暖汤' },
    { regex: /面|粉|米线|河粉/, word: '面食' },
    { regex: /饭|盖饭|炒饭|拌饭/, word: '米饭' },
    { regex: /蛋糕|布丁|奶冻|甜品|蛋挞|冰淇淋/, word: '甜品' },
    { regex: /蔬|菜|菌|花菜|西兰花|茄子|土豆|番茄/, word: '时蔬' }
  ]
  const rule = coreRules.find((it) => it.regex.test(raw))
  if (rule) return rule.word
  if (raw.length <= 6) return raw
  return kind === 'drink' ? '饮品' : '招牌菜'
}

const semanticCategoryName = (rawName = '', type = 1, index = 0) => {
  if (type === 2) {
    if (/商务|工作|白领/i.test(rawName)) return '商务高效套餐'
    if (/双人|情侣|二人/i.test(rawName)) return '双人分享套餐'
    if (/家庭|亲子|多人/i.test(rawName)) return '家庭欢聚套餐'
    if (/人气|招牌|推荐/i.test(rawName)) return '人气招牌套餐'
    if (/夜宵|晚餐|宵夜/i.test(rawName)) return '夜宵精选套餐'
    return pickBySeed(hashSeed(`${rawName}-${index}`), SETMEAL_ALIAS_FALLBACK)
  }
  if (/饮|酒|茶|汽水|果汁|咖啡/i.test(rawName)) return '清爽饮品站'
  if (/汤|羹|粥|煲/i.test(rawName)) return '暖胃汤羹坊'
  if (/主食|饭|面|粉|米线|饺|包|馍/i.test(rawName)) return '主食能量区'
  if (/鱼|虾|蛙|海鲜|蟹/i.test(rawName)) return '鲜鱼海味区'
  if (/蔬|素|菌|豆/i.test(rawName)) return '时蔬轻食区'
  if (/甜品|点心|蛋糕|冰/i.test(rawName)) return '甜点小铺'
  return pickBySeed(hashSeed(`${rawName}-${index}`), CATEGORY_ALIAS_FALLBACK)
}

const semanticSetmealName = (rawName = '', index = 0) => {
  if (/商务|工作|白领/i.test(rawName)) return '商务高效双拼套餐'
  if (/双人|情侣|二人/i.test(rawName)) return '双人分享精选套餐'
  if (/家庭|亲子|多人/i.test(rawName)) return '家庭欢聚实惠套餐'
  if (/人气|招牌|推荐/i.test(rawName)) return '人气招牌组合套餐'
  if (/夜宵|晚餐|宵夜/i.test(rawName)) return '夜宵饱腹精选套餐'
  return pickBySeed(hashSeed(`${rawName}-${index}`), SETMEAL_NAME_FALLBACK)
}

const semanticDishName = (rawName = '', type = 1, index = 0) => {
  if (!rawName) return '当日精选'
  if (type === 2) return semanticSetmealName(rawName, index)

  const exact = Object.keys(DRINK_EXACT_NAME_MAP).find((k) => rawName.includes(k))
  if (exact) return DRINK_EXACT_NAME_MAP[exact]

  const kind = inferItemKind(rawName, type)
  const coreWord = inferCoreWord(rawName, kind)
  const seed = hashSeed(`${rawName}-${index}`)
  const prefix = pickBySeed(seed, ITEM_PREFIX_MAP[kind] || ITEM_PREFIX_MAP.other)
  const suffix = pickBySeed(seed >> 1, ITEM_SUFFIX_MAP[kind] || ITEM_SUFFIX_MAP.other)

  if (kind === 'drink') return `${prefix}${coreWord}`
  if (kind === 'soup') return `${prefix}${coreWord}`
  if (kind === 'staple') {
    if (/面|粉|米线|河粉/i.test(rawName)) return `${prefix}${coreWord}面`
    if (/饭|盖饭|炒饭|拌饭/i.test(rawName)) return `${prefix}${coreWord}饭`
    return `${prefix}${coreWord}${suffix}`
  }
  if (kind === 'dessert') return `${prefix}${coreWord}${suffix}`
  return `${prefix}${coreWord}${suffix}`
}

const semanticDescription = (rawDescription = '', rawName = '', type = 1) => {
  if (rawDescription) return rawDescription

  if (type === 2) return '组合包含主菜与配菜，适合共享用餐。'

  const kind = inferItemKind(rawName, type)
  const descMap = {
    drink: '现调现供，建议加冰口感更佳。',
    seafood: '现做出餐，鲜香微辣，适合搭配主食。',
    beef: '精选牛肉制作，口感饱满，风味浓郁。',
    chicken: '嫩香鸡肉搭配特制调味，建议趁热食用。',
    pork: '经典肉香做法，咸鲜平衡，耐吃不腻。',
    mutton: '香料调味突出，口感扎实，适合重口味。',
    vegetable: '时蔬清爽低负担，适合日常搭配。',
    tofu: '豆香细腻，口感柔和，家常风味。',
    soup: '暖胃汤品，当日现熬，建议热饮。',
    staple: '主食分量充足，适合正餐补能。',
    dessert: '甜度适中，作为餐后小点更合适。',
    other: '当日现做，风味稳定，适合多数人群。'
  }
  return descMap[kind] || descMap.other
}

const mapMenuItem = (item, type, index) => ({
  id: item.id,
  type,
  sourceName: item.name || '',
  name: semanticDishName(item.name || '', type, index),
  description: semanticDescription(item.description || '', item.name || '', type),
  image: resolveImage(item.image),
  price: normalizePrice(item.price),
  flavors: Array.isArray(item.flavors) ? item.flavors : []
})

const getItemKey = (item) => `${item.type}-${item.id}`
const getItemCount = (item) => cartCountMap.value[getItemKey(item)] || 0

const loadShopStatus = async () => {
  try {
    const response = await getTakeoutShopStatus()
    shopStatus.value = Number(response?.data ?? 0)
  } catch (error) {
    console.error('load shop status failed:', error)
    shopStatus.value = 0
  }
}

const loadMenuByCategory = async (category) => {
  if (!category?.id) {
    menuItems.value = []
    return
  }

  menuLoading.value = true
  try {
    const params = { categoryId: category.id }
    const response =
      Number(category.type) === 2
        ? await getTakeoutSetmealList(params)
        : await getTakeoutDishList(params)
    const rawList = Array.isArray(response?.data) ? response.data : []
    menuItems.value = rawList.map((item, index) => mapMenuItem(item, Number(category.type), index))
  } catch (error) {
    console.error('load menu failed:', error)
    menuItems.value = []
    ElMessage.error('菜单加载失败，请确认后端服务已启动')
  } finally {
    menuLoading.value = false
  }
}

const loadCategories = async () => {
  menuLoading.value = true
  try {
    const response = await getTakeoutCategoryList()
    const list = Array.isArray(response?.data) ? response.data : []
    categories.value = list
      .filter((item) => Number(item?.status ?? 1) === 1)
      .map((item, index) => {
        const type = Number(item.type) || 1
        return {
          ...item,
          type,
          sourceName: item.name || '',
          displayName: semanticCategoryName(item.name || '', type, index),
          displayKind: type === 2 ? '套餐' : '菜品'
        }
      })

    if (!categories.value.length) {
      menuItems.value = []
      return
    }

    const first = categories.value[0]
    activeCategoryId.value = first.id
    await loadMenuByCategory(first)
  } catch (error) {
    console.error('load categories failed:', error)
    categories.value = []
    menuItems.value = []
    ElMessage.error('分类加载失败，请确认后端服务已启动')
  } finally {
    menuLoading.value = false
  }
}

const selectCategory = async (category) => {
  if (!category?.id || activeCategoryId.value === category.id) return
  activeCategoryId.value = category.id
  await loadMenuByCategory(category)
}

const increaseItem = (item) => {
  const key = getItemKey(item)
  const target = cartItems.value.find((cartItem) => cartItem.key === key)
  if (target) {
    target.count += 1
    return
  }
  cartItems.value.push({
    key,
    id: item.id,
    type: item.type,
    name: item.name,
    image: item.image,
    price: item.price,
    count: 1
  })
}

const decreaseItem = (item) => {
  const key = getItemKey(item)
  const targetIndex = cartItems.value.findIndex((cartItem) => cartItem.key === key)
  if (targetIndex === -1) return
  if (cartItems.value[targetIndex].count <= 1) {
    cartItems.value.splice(targetIndex, 1)
    return
  }
  cartItems.value[targetIndex].count -= 1
}

const clearCart = () => {
  cartItems.value = []
  cartVisible.value = false
}

const toggleCart = () => {
  if (!totalCount.value) return
  cartVisible.value = !cartVisible.value
}

const checkout = () => {
  if (shopStatus.value !== 1) {
    ElMessage.warning('当前店铺休息中，暂时无法下单')
    return
  }
  if (!totalCount.value) {
    ElMessage.warning('请先选择商品')
    return
  }
  ElMessage.success('创意菜单已启用，结算流程可继续接入业务逻辑')
}

const goHome = () => {
  router.push('/index')
}

const openSetmealDetail = async (item) => {
  detailTitle.value = item.type === 2 ? `${item.name} · 套餐明细` : `${item.name} · 菜品详情`
  detailDescription.value = item.description
  detailList.value = []
  detailVisible.value = true
  if (item.type !== 2) return

  detailLoading.value = true
  try {
    const response = await getTakeoutSetmealDish(item.id)
    const rawList = Array.isArray(response?.data) ? response.data : []
    detailList.value = rawList.map((part, index) => ({
      ...part,
      aliasName: semanticDishName(part.name || '', 1, index),
      aliasDesc: semanticDescription(part.description || '', part.name || '', 1)
    }))
  } catch (error) {
    console.error('load setmeal detail failed:', error)
    detailList.value = []
    ElMessage.error('套餐详情加载失败')
  } finally {
    detailLoading.value = false
  }
}

const onImageError = (event) => {
  if (event?.target) {
    event.target.src = DEFAULT_IMAGE
  }
}

onMounted(async () => {
  await Promise.allSettled([loadShopStatus(), loadCategories()])
})
</script>

<template>
  <div class="takeout-page">
    <div class="takeout-shell">
      <header class="takeout-header">
        <button class="back-btn" @click="goHome">
          <el-icon><ArrowLeft /></el-icon>
          返回首页
        </button>
        <div class="header-brand">
          <div class="brand-title">潮汐夜航菜单</div>
          <div class="brand-subtitle">NIGHT GLASS EDITION</div>
        </div>
        <div :class="['status-chip', shopStatus === 1 ? 'open' : 'close']">
          {{ shopStatus === 1 ? '营业中' : '休息中' }}
        </div>
      </header>

      <section class="shop-card">
        <div class="shop-main">
          <div class="shop-logo">潮</div>
          <div class="shop-info">
            <div class="shop-name">悦生活智能服务平台 · 外卖中心</div>
            <div class="shop-desc">语义重命名展示：分类和菜名更统一，但保持原品类逻辑不变</div>
            <div class="shop-meta">
              <span>配送费 ¥{{ formatPrice(deliveryFee) }}</span>
              <span>预计 12 分钟送达</span>
              <span>距你约 1.5km</span>
            </div>
          </div>
        </div>
      </section>

      <section class="content-panel">
        <aside class="category-panel">
          <div class="panel-title">分类导航</div>
          <div class="category-list">
            <button
              v-for="item in categories"
              :key="item.id"
              :class="['category-item', item.id === activeCategoryId ? 'active' : '']"
              @click="selectCategory(item)"
            >
              <span class="name">{{ item.displayName }}</span>
              <span class="kind">{{ item.displayKind }}</span>
            </button>
          </div>
        </aside>

        <main class="menu-panel">
          <div class="panel-head">
            <h2>{{ activeCategoryName }}</h2>
            <span class="menu-count">{{ menuItems.length }} 项</span>
          </div>

          <div v-if="menuLoading" class="menu-loading">
            <el-skeleton :rows="7" animated />
          </div>

          <div v-else-if="menuItems.length" class="menu-list">
            <article class="menu-item" v-for="item in menuItems" :key="`${item.type}-${item.id}`">
              <img :src="item.image" :alt="item.name" class="menu-image" @error="onImageError" />
              <div class="menu-main">
                <div class="menu-top">
                  <h3>{{ item.name }}</h3>
                  <button class="detail-link" @click="openSetmealDetail(item)">
                    {{ item.type === 2 ? '套餐详情' : '商品详情' }}
                  </button>
                </div>
                <p class="menu-desc">{{ item.description }}</p>
                <div class="menu-bottom">
                  <span class="menu-price">¥{{ formatPrice(item.price) }}</span>
                  <div class="stepper">
                    <button
                      class="stepper-btn"
                      :disabled="!getItemCount(item)"
                      @click="decreaseItem(item)"
                    >
                      -
                    </button>
                    <span class="stepper-count">{{ getItemCount(item) }}</span>
                    <button class="stepper-btn plus" @click="increaseItem(item)">+</button>
                  </div>
                </div>
              </div>
            </article>
          </div>

          <div v-else class="menu-empty">
            <el-empty description="当前分类暂无可售商品" />
          </div>
        </main>
      </section>

      <footer :class="['cart-bar', totalCount ? '' : 'disabled']">
        <div class="cart-summary" @click="toggleCart">
          <div class="cart-icon-wrap">
            <el-icon class="cart-icon"><ShoppingCartFull /></el-icon>
            <span v-if="totalCount" class="cart-badge">{{ totalCount }}</span>
          </div>
          <div class="cart-price-wrap">
            <div class="subtotal">¥{{ formatPrice(subtotalPrice) }}</div>
            <div class="tips">
              {{ totalCount ? `另需配送费 ¥${formatPrice(deliveryFee)}` : '请选择商品后再结算' }}
            </div>
          </div>
        </div>
        <div class="cart-actions">
          <button class="ghost-btn" :disabled="!totalCount" @click="clearCart">清空</button>
          <button class="primary-btn" :disabled="!canCheckout" @click="checkout">
            去结算 ¥{{ formatPrice(payablePrice) }}
          </button>
        </div>
      </footer>
    </div>

    <el-drawer v-model="cartVisible" title="购物清单" size="420px" append-to-body>
      <div v-if="cartItems.length" class="drawer-list">
        <div class="drawer-item" v-for="item in cartItems" :key="item.key">
          <img :src="item.image" :alt="item.name" @error="onImageError" />
          <div class="drawer-main">
            <div class="name">{{ item.name }}</div>
            <div class="price">¥{{ formatPrice(item.price) }}</div>
          </div>
          <div class="drawer-stepper">
            <button class="stepper-btn" @click="decreaseItem(item)">-</button>
            <span>{{ item.count }}</span>
            <button class="stepper-btn plus" @click="increaseItem(item)">+</button>
          </div>
        </div>
      </div>
      <el-empty v-else description="购物车是空的" />
    </el-drawer>

    <el-dialog v-model="detailVisible" :title="detailTitle" width="560px" append-to-body>
      <div class="detail-desc">{{ detailDescription || '暂无详细描述' }}</div>
      <div v-if="detailLoading" class="detail-loading">
        <el-skeleton :rows="5" animated />
      </div>
      <div v-else-if="detailList.length" class="detail-list">
        <div class="detail-item" v-for="(item, index) in detailList" :key="index">
          <img :src="resolveImage(item.image)" :alt="item.aliasName" @error="onImageError" />
          <div class="detail-main">
            <div class="name">{{ item.aliasName }}</div>
            <div class="desc">{{ item.aliasDesc }}</div>
            <div class="copy">x{{ item.copies || 1 }}</div>
          </div>
        </div>
      </div>
      <div v-else class="detail-empty">
        <el-empty description="暂无详情数据" />
      </div>
    </el-dialog>
  </div>
</template>

<style scoped>
.takeout-page {
  --bg-1: #050b18;
  --bg-2: #0a1328;
  --bg-3: #0f1d3b;
  --glass: rgba(18, 31, 57, 0.9);
  --surface-1: rgba(23, 39, 69, 0.9);
  --surface-2: rgba(28, 46, 80, 0.92);
  --surface-3: rgba(33, 53, 91, 0.92);
  --line: rgba(139, 186, 255, 0.46);
  --text-1: #f0f5ff;
  --text-2: #b3c4e5;
  --brand-1: #6f9cff;
  --brand-2: #5de2ff;
  --accent: #80f2d2;
  --warn: #f4cb62;
  min-height: 100vh;
  padding: 24px;
  box-sizing: border-box;
  background:
    radial-gradient(circle at 4% -12%, rgba(111, 156, 255, 0.38), transparent 30%),
    radial-gradient(circle at 102% 10%, rgba(93, 226, 255, 0.24), transparent 34%),
    linear-gradient(165deg, var(--bg-1) 0%, var(--bg-2) 50%, var(--bg-3) 100%);
}

.takeout-shell {
  max-width: 1360px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.takeout-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.back-btn {
  border: 1px solid var(--line);
  background: rgba(15, 24, 41, 0.92);
  color: var(--text-1);
  border-radius: 12px;
  padding: 9px 14px;
  font-size: 14px;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  flex-shrink: 0;
}

.header-brand {
  flex: 1;
  text-align: center;
}

.brand-title {
  font-size: 30px;
  font-weight: 700;
  color: #e8f0ff;
  letter-spacing: 1px;
  line-height: 1.06;
}

.brand-subtitle {
  margin-top: 4px;
  font-size: 11px;
  letter-spacing: 2.5px;
  color: #92b2ef;
}

.status-chip {
  min-width: 88px;
  text-align: center;
  padding: 8px 10px;
  border-radius: 999px;
  font-size: 13px;
  font-weight: 600;
  flex-shrink: 0;
}

.status-chip.open {
  background: rgba(60, 240, 180, 0.18);
  color: #9effd6;
  border: 1px solid rgba(77, 255, 191, 0.28);
}

.status-chip.close {
  background: rgba(255, 255, 255, 0.09);
  color: #d2daea;
  border: 1px solid rgba(255, 255, 255, 0.18);
}

.shop-card {
  border-radius: 18px;
  border: 1px solid var(--line);
  background: linear-gradient(150deg, rgba(39, 61, 103, 0.94) 0%, var(--surface-2) 100%);
  backdrop-filter: blur(4px);
  box-shadow:
    0 16px 38px rgba(3, 10, 24, 0.46),
    inset 0 1px 0 rgba(189, 213, 255, 0.2);
  padding: 18px;
}

.shop-main {
  display: flex;
  align-items: center;
  gap: 14px;
}

.shop-logo {
  width: 62px;
  height: 62px;
  border-radius: 14px;
  background: linear-gradient(135deg, var(--brand-1), var(--brand-2));
  color: #051127;
  font-size: 32px;
  font-weight: 700;
  display: grid;
  place-items: center;
  flex-shrink: 0;
}

.shop-name {
  font-size: 22px;
  font-weight: 700;
  color: var(--text-1);
  margin-bottom: 2px;
}

.shop-desc {
  font-size: 14px;
  color: var(--text-2);
}

.shop-meta {
  margin-top: 8px;
  display: flex;
  gap: 14px;
  flex-wrap: wrap;
  color: #adc2ea;
  font-size: 13px;
}

.content-panel {
  display: grid;
  grid-template-columns: 260px 1fr;
  gap: 16px;
  min-height: 620px;
}

.category-panel {
  border-radius: 18px;
  border: 1px solid var(--line);
  background: linear-gradient(170deg, var(--surface-1) 0%, rgba(21, 35, 62, 0.95) 100%);
  box-shadow:
    0 12px 32px rgba(3, 10, 24, 0.44),
    inset 0 1px 0 rgba(176, 202, 255, 0.18);
  padding: 14px;
  display: flex;
  flex-direction: column;
  min-height: 0;
}

.panel-title {
  font-size: 16px;
  font-weight: 600;
  color: #dce8ff;
  margin: 2px 4px 10px;
}

.category-list {
  overflow: auto;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.category-item {
  border: 1px solid rgba(146, 173, 245, 0.3);
  background: rgba(255, 255, 255, 0.08);
  border-radius: 12px;
  text-align: left;
  padding: 11px 10px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.category-item .name {
  font-size: 14px;
  color: #d7e5ff;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.category-item .kind {
  font-size: 12px;
  color: #9eb7e6;
  flex-shrink: 0;
}

.category-item.active {
  border-color: rgba(128, 242, 210, 0.58);
  background: linear-gradient(90deg, rgba(106, 159, 255, 0.25), rgba(128, 242, 210, 0.12));
}

.category-item.active .name {
  color: #f4fbff;
  font-weight: 600;
}

.menu-panel {
  border-radius: 18px;
  border: 1px solid var(--line);
  background: linear-gradient(165deg, var(--surface-3) 0%, rgba(27, 44, 77, 0.96) 100%);
  box-shadow:
    0 12px 28px rgba(3, 10, 24, 0.44),
    inset 0 1px 0 rgba(200, 221, 255, 0.2);
  padding: 16px;
  display: flex;
  flex-direction: column;
  min-height: 0;
}

.panel-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.panel-head h2 {
  margin: 0;
  font-size: 22px;
  color: #eef5ff;
}

.menu-count {
  color: #9fb9e9;
  font-size: 13px;
}

.menu-loading {
  padding: 10px;
}

.menu-list {
  overflow: auto;
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.menu-item {
  border: 1px solid rgba(167, 195, 255, 0.3);
  border-radius: 14px;
  padding: 10px;
  display: flex;
  gap: 10px;
  background: rgba(255, 255, 255, 0.09);
}

.menu-image {
  width: 92px;
  height: 92px;
  border-radius: 12px;
  object-fit: cover;
  flex-shrink: 0;
  background: #121b31;
}

.menu-main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.menu-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.menu-top h3 {
  margin: 0;
  font-size: 15px;
  color: #ebf3ff;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.detail-link {
  border: none;
  background: transparent;
  color: var(--accent);
  font-size: 12px;
  cursor: pointer;
  white-space: nowrap;
}

.menu-desc {
  margin: 7px 0 10px;
  font-size: 13px;
  color: #a8bcdf;
  line-height: 1.45;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.menu-bottom {
  margin-top: auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.menu-price {
  font-size: 19px;
  font-weight: 700;
  color: #ffd17a;
}

.stepper {
  display: inline-flex;
  align-items: center;
  gap: 7px;
}

.stepper-btn {
  width: 26px;
  height: 26px;
  border-radius: 50%;
  border: 1px solid rgba(183, 206, 255, 0.36);
  background: rgba(255, 255, 255, 0.08);
  color: #d7e7ff;
  cursor: pointer;
  font-size: 16px;
  line-height: 1;
}

.stepper-btn.plus {
  border-color: rgba(128, 242, 210, 0.58);
  color: #9bffe3;
}

.stepper-btn:disabled {
  color: #899ab9;
  border-color: rgba(132, 149, 180, 0.26);
  background: rgba(255, 255, 255, 0.03);
  cursor: not-allowed;
}

.stepper-count {
  min-width: 16px;
  text-align: center;
  font-size: 14px;
  color: #d7e7ff;
}

.menu-empty {
  padding-top: 60px;
}

.cart-bar {
  position: sticky;
  bottom: 10px;
  border-radius: 16px;
  background: linear-gradient(95deg, rgba(22, 36, 64, 0.98) 0%, rgba(38, 60, 103, 0.98) 100%);
  color: #fff;
  padding: 12px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  border: 1px solid rgba(145, 172, 246, 0.34);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.36);
  z-index: 3;
}

.cart-bar.disabled {
  opacity: 0.78;
}

.cart-summary {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}

.cart-icon-wrap {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  background: linear-gradient(145deg, #6f9cff, #80f2d2);
  color: #041024;
  display: grid;
  place-items: center;
  position: relative;
  flex-shrink: 0;
}

.cart-icon {
  font-size: 24px;
}

.cart-badge {
  position: absolute;
  top: -7px;
  right: -7px;
  min-width: 20px;
  padding: 0 5px;
  height: 20px;
  border-radius: 999px;
  background: #ff4f6b;
  color: #fff;
  font-size: 12px;
  line-height: 20px;
  text-align: center;
}

.cart-price-wrap {
  min-width: 0;
}

.subtotal {
  font-size: 22px;
  font-weight: 700;
  line-height: 1.1;
}

.tips {
  margin-top: 3px;
  color: #b5c9ee;
  font-size: 12px;
}

.cart-actions {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
}

.ghost-btn,
.primary-btn {
  border: none;
  border-radius: 10px;
  padding: 9px 14px;
  font-size: 13px;
  cursor: pointer;
  white-space: nowrap;
}

.ghost-btn {
  background: rgba(255, 255, 255, 0.16);
  color: #fff;
}

.primary-btn {
  background: linear-gradient(95deg, var(--warn) 0%, #ffb34f 100%);
  color: #3c2600;
  font-weight: 700;
}

.ghost-btn:disabled,
.primary-btn:disabled {
  opacity: 0.48;
  cursor: not-allowed;
}

.drawer-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.drawer-item {
  display: flex;
  align-items: center;
  gap: 10px;
  border: 1px solid #dce3f1;
  border-radius: 10px;
  padding: 8px;
}

.drawer-item img {
  width: 58px;
  height: 58px;
  border-radius: 8px;
  object-fit: cover;
  background: #f6f6f6;
}

.drawer-main {
  flex: 1;
  min-width: 0;
}

.drawer-main .name {
  font-size: 14px;
  color: #2f3550;
}

.drawer-main .price {
  margin-top: 3px;
  color: #3448a8;
  font-weight: 700;
}

.drawer-stepper {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.detail-desc {
  margin-bottom: 10px;
  color: #5e668a;
  font-size: 14px;
}

.detail-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  max-height: 430px;
  overflow: auto;
}

.detail-item {
  display: flex;
  gap: 10px;
  border: 1px solid #e0e6f2;
  border-radius: 10px;
  padding: 8px;
}

.detail-item img {
  width: 64px;
  height: 64px;
  border-radius: 8px;
  object-fit: cover;
  background: #f6f6f6;
}

.detail-main {
  flex: 1;
  min-width: 0;
}

.detail-main .name {
  color: #333c63;
  font-weight: 600;
}

.detail-main .desc {
  margin: 4px 0;
  color: #6b7596;
  font-size: 13px;
  line-height: 1.4;
}

.detail-main .copy {
  color: #4557b0;
  font-size: 13px;
}

@media (max-width: 1180px) {
  .menu-list {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 1024px) {
  .takeout-page {
    padding: 14px;
  }

  .content-panel {
    grid-template-columns: 1fr;
  }

  .category-panel {
    max-height: 240px;
  }

  .cart-bar {
    position: fixed;
    left: 12px;
    right: 12px;
    bottom: 12px;
  }
}

@media (max-width: 768px) {
  .brand-title {
    font-size: 22px;
    text-align: left;
  }

  .brand-subtitle {
    text-align: left;
  }

  .takeout-header {
    flex-wrap: wrap;
  }

  .status-chip {
    margin-left: auto;
  }

  .shop-name {
    font-size: 18px;
  }

  .shop-meta {
    gap: 8px;
  }

  .menu-item {
    flex-direction: column;
  }

  .menu-image {
    width: 100%;
    height: 160px;
  }

  .cart-bar {
    flex-direction: column;
    align-items: stretch;
  }

  .cart-actions {
    width: 100%;
  }

  .ghost-btn,
  .primary-btn {
    width: 100%;
  }
}
</style>
