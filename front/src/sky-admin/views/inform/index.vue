<template>
  <div class="dashboard-container">
    <div class="informBox">
      <ul class="conTab">
        <li
          v-for="(item, index) in tabList"
          :key="index"
          :class="activeIndex === index ? 'active' : ''"
          @click="handleClass(index)"
        >
          <el-badge
            class="item"
            :class="ountUnread >= 10 ? 'badgeW' : ''"
            :value="ountUnread === 0 ? null : ountUnread > 99 ? '99+' : ountUnread"
            :hidden="!([1].includes(item.value) && ountUnread)"
          >
            {{ item.label }}
          </el-badge>
        </li>
      </ul>

      <el-button
        class="right-el-button"
        v-if="status === 1 && baseData.length > 0"
        @click="handleBatch"
      >
        <i class="iconfont icon-clear"></i>
        全部已读
      </el-button>
      <el-button class="right-el-button onbutton" disabled v-else>
        <i class="iconfont icon-clear"></i>
        全部已读
      </el-button>
    </div>

    <div class="container newBox" :class="{ hContainer: baseData.length }">
      <div class="informList" v-if="baseData.length > 0">
        <div v-for="(item, index) in baseData" :key="index">
          <div
            class="item"
            @mouseenter="toggleShow(item.id, index)"
            @mouseleave="mouseLeaves(index)"
          >
            <div :class="isActive ? 'titAlready' : ''">
              <div class="tit">
                <span>{{ getMessageTitle(item.type) }}</span>
                {{ item.arrNew?.[0] || item.content }}
                <span class="time">{{ item.createTime }}</span>
              </div>
              <div v-if="shopShow && showIndex === index" class="orderInfo">
                <p v-if="item.details?.orderTime || item.details?.estimatedDeliveryTime">
                  <span><label>下单时间：</label>{{ item.details?.orderTime || '-' }}</span>
                  <span><label>预计送达时间：</label>{{ item.details?.estimatedDeliveryTime || '-' }}</span>
                </p>
                <p v-if="item.details?.consignee || item.details?.phone || item.details?.address">
                  {{ item.details?.consignee || '-' }} {{ item.details?.phone || '-' }} {{ item.details?.address || '-' }}
                </p>
                <p v-if="item.details?.orderDishes">
                  <span><label>菜品：</label>{{ item.details.orderDishes }}</span>
                </p>
                <p v-if="item.details?.turnover !== undefined">
                  <span><label>营业额：</label>{{ item.details.turnover }}</span>
                  <span><label>有效订单数：</label>{{ item.details.validOrderCount }}</span>
                  <span><label>订单完成率：</label>{{ item.details.orderCompletionRate }}</span>
                </p>
                <p v-if="item.details?.newUsers !== undefined">
                  <span><label>新增用户数：</label>{{ item.details.newUsers }}</span>
                  <span><label>取消订单数：</label>{{ item.details.cancelledOrders }}</span>
                  <span><label>取消额：</label>{{ item.details.cancelledAmount }}</span>
                </p>
              </div>
            </div>
          </div>
        </div>
      </div>
      <Empty v-else :is-search="isSearch" />
      <el-pagination
        v-if="counts > 10"
        class="pageList"
        :page-sizes="[10, 20, 30, 40]"
        :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="counts"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import Empty from '@sky/components/Empty/index.vue'
import { useAppStore } from '@sky/stores/app'
import { getInformData, batchMsg, setStatus, getCountUnread } from '@sky/api/inform'

const activeIndex = ref(0)
const shopShow = ref(false)
const counts = ref<number>(0)
const page = ref<number>(1)
const pageSize = ref<number>(10)
const status = ref(1)
const baseData = ref<any[]>([])
const showIndex = ref(0)
const isSearch = ref<boolean>(false)
const isActive = ref<boolean>(false)
let hoverTimer: ReturnType<typeof setInterval> | null = null

const tabList = computed(() => [
  { label: '未读', value: 1 },
  { label: '已读', value: 2 }
])

const appStore = useAppStore()
const ountUnread = computed(() => appStore.statusNumber)

function safeParseDetails(details: any) {
  if (!details) return {}
  if (typeof details === 'object') return details
  try {
    return JSON.parse(details)
  } catch {
    return {}
  }
}

function getMessageTitle(type: number) {
  const titleMap: Record<number, string> = {
    1: '【来单提醒】',
    2: '【催单】',
  }
  return titleMap[type] || '【消息】'
}

async function getData() {
  const parent = {
    pageNum: page.value,
    pageSize: pageSize.value,
    status: status.value
  }
  const { data } = await getInformData(parent)
  if (data.code === 1) {
    counts.value = data.data.total
    baseData.value = (data.data.records || []).map((val: any) => ({
      ...val,
      arrNew: String(val.content || '').split(' '),
      details: safeParseDetails(val.details)
    }))
  } else {
    ElMessage.error(data.msg)
  }
}

async function handleBatch() {
  const ids = baseData.value.map((val) => val.id)
  const { data } = await batchMsg(ids)
  if (data.code === 1) {
    getCountUnreadData()
    getData()
  } else {
    ElMessage.error(data.msg)
  }
}

async function handleSetStatus(id: any) {
  const { data } = await setStatus(id)
  if (data.code === 1) {
    if (!isActive.value) {
      getCountUnreadData()
      getData()
    }
  } else {
    ElMessage.error(data.msg)
  }
}

async function getCountUnreadData() {
  const { data } = await getCountUnread()
  if (data.code === 1) {
    appStore.setStatusNumber(data.data)
  } else {
    ElMessage.error(data.msg)
  }
}

function handleClass(index: number) {
  activeIndex.value = index
  status.value = index === 0 ? 1 : 2
  getData()
}

function toggleShow(id: any, index: number) {
  shopShow.value = true
  showIndex.value = index
  if (hoverTimer) {
    clearInterval(hoverTimer)
    hoverTimer = null
  }
  let t = 3
  hoverTimer = setInterval(() => {
    t--
    if (t === 0) {
      if (status.value === 1) {
        isActive.value = true
        handleSetStatus(id)
      }
      clearInterval(hoverTimer!)
      hoverTimer = null
    }
  }, 1000)
}

function mouseLeaves(index: number) {
  shopShow.value = false
  showIndex.value = index
  if (hoverTimer) {
    clearInterval(hoverTimer)
    hoverTimer = null
  }
}

function handleSizeChange(val: number) {
  pageSize.value = val
  getData()
}

function handleCurrentChange(val: number) {
  page.value = val
  getData()
}

getData()
</script>

<style lang="scss" scoped>
.dashboard {
  &-container {
    margin: 30px;
    .container {
      background: #fff;
      position: relative;
      z-index: 1;
      padding: 0 30px;
      border-radius: 4px;
      height: calc(100% - 55px);
      overflow: hidden;
      &.newBox {
        .pageList {
          border-top: 1px solid #f3f4f7;
          padding: 40px;
          margin-top: 0;
        }
      }
    }
    .hContainer {
      height: auto !important;
    }
  }
}
</style>
