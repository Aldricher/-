<template>
  <div class="dashboard-container home">
    <!-- 营业数据 -->
    <Overview :overviewData="overviewData" />
    <!-- end -->
    <!-- 订单管理 -->
    <Orderview :orderviewData="orderviewData" />
    <!-- end -->
    <div class="homeMain">
      <!-- 菜品总览 -->
      <CuisineStatistics :dishesData="dishesData" />
      <!-- end -->
      <!-- 套餐总览 -->
      <SetMealStatistics :setMealData="setMealData" />
      <!-- end -->
    </div>
    <!-- 订单信息 -->
    <!-- <OrderList
      :order-statics="orderStatics"
      @getOrderListBy3Status="getOrderListBy3Status"
    /> -->
    <!-- end -->
  </div>
</template>

<script setup lang="ts">
import { ref, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import {
  getBusinessData,
  getDataOverView,
  getOrderData,
  getOverviewDishes,
  getSetMealStatistics,
} from '@sky/api/index'
import { getOrderListBy } from '@sky/api/order'
// 组件
import Overview from './components/overview.vue'
import Orderview from './components/orderview.vue'
import CuisineStatistics from './components/cuisineStatistics.vue'
import SetMealStatistics from './components/setMealStatistics.vue'
// import OrderList from './components/orderList.vue'

const todayData = ref({} as any)
const overviewData = ref({})
const orderviewData = ref({} as any)
const flag = ref(2)
const tateData = ref([])
const dishesData = ref({} as any)
const setMealData = ref({})
const orderListData = ref([])
const counts = ref(0)
const page = ref(1)
const pageSize = ref(10)
const status = ref(2)
const orderStatics = ref({} as any)

function init() {
  nextTick(() => {
    getBusinessDataFn()
    getOrderStatisticsData()
    getOverStatisticsData()
    getSetMealStatisticsData()
  })
}

async function getBusinessDataFn() {
  try {
    const data = await getBusinessData()
    overviewData.value = data.data?.data || {}
  } catch (error) {
    console.error('获取营业数据失败:', error)
    overviewData.value = {}
  }
}

async function getOrderStatisticsData() {
  try {
    const data = await getOrderData()
    orderviewData.value = data.data?.data || {}
  } catch (error) {
    console.error('获取订单统计失败:', error)
    orderviewData.value = {}
  }
}

async function getOverStatisticsData() {
  try {
    const data = await getOverviewDishes()
    dishesData.value = data.data?.data || {}
  } catch (error) {
    console.error('获取菜品统计失败:', error)
    dishesData.value = {}
  }
}

async function getSetMealStatisticsData() {
  try {
    const data = await getSetMealStatistics()
    setMealData.value = data.data?.data || {}
  } catch (error) {
    console.error('获取套餐统计失败:', error)
    setMealData.value = {}
  }
}

function getOrderListBy3Status() {
  getOrderListBy({})
    .then((res) => {
      if (res.data.code === 1) {
        orderStatics.value = res.data.data || {}
      } else {
        ElMessage.error(res.data.msg || '获取订单列表失败')
      }
    })
    .catch((err) => {
      ElMessage.error('请求出错了：' + (err.message || '未知错误'))
    })
}

init()
</script>

<style lang="scss">
</style>
