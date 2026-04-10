<template>
  <div class="dashboard-container home">
    <!-- 标题 -->
    <TitleIndex @sendTitleInd="getTitleNum" :flag="flag" :tateData="tateData" />
    <!-- end -->
    <div class="homeMain">
      <!-- 营业额统计 -->
      <TurnoverStatistics :turnoverdata="turnoverData" />
      <!-- end -->
      <!-- 用户统计 -->
      <UserStatistics :userdata="userData" />
      <!-- end -->
    </div>
    <div class="homeMain homecon">
      <!-- 订单统计 -->
      <OrderStatistics :orderdata="orderData" :overviewData="overviewData" />
      <!-- end -->
      <!-- 销量排名TOP10 -->
      <Top :top10data="top10Data" />
      <!-- end -->
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, nextTick } from 'vue'
import {
  get1stAndToday,
  past7Day,
  past30Day,
  pastWeek,
  pastMonth,
} from '@sky/utils/formValidate'
import {
  getDataOverView,
  getTurnoverStatistics,
  getUserStatistics,
  getOrderStatistics,
  getTop,
} from '@sky/api/index'
// 组件
import TitleIndex from './components/titleIndex.vue'
import TurnoverStatistics from './components/turnoverStatistics.vue'
import UserStatistics from './components/userStatistics.vue'
import OrderStatistics from './components/orderStatistics.vue'
import Top from './components/top10.vue'

const overviewData = ref({} as any)
const flag = ref(2)
const tateData = ref([] as any[])
const turnoverData = ref({} as any)
const userData = ref({} as any)
const orderData = ref({ data: {} } as any)
const top10Data = ref({} as any)

// 获取基本数据
function init(begin: any, end: any) {
  nextTick(() => {
    getTurnoverStatisticsData(begin, end)
    getUserStatisticsData(begin, end)
    getOrderStatisticsData(begin, end)
    getTopData(begin, end)
  })
}

// 获取营业额统计数据
async function getTurnoverStatisticsData(begin: any, end: any) {
  try {
    const data = await getTurnoverStatistics({ begin: begin, end: end })
    const result = data.data.data
    if (result && result.dateList && result.turnoverList) {
      turnoverData.value = {
        dateList: result.dateList.split(','),
        turnoverList: result.turnoverList.split(','),
      }
    }
  } catch (error) {
    console.error('获取营业额统计数据失败:', error)
  }
}

// 获取用户统计数据
async function getUserStatisticsData(begin: any, end: any) {
  try {
    const data = await getUserStatistics({ begin: begin, end: end })
    const result = data.data.data
    if (result && result.dateList && result.totalUserList && result.newUserList) {
      userData.value = {
        dateList: result.dateList.split(','),
        totalUserList: result.totalUserList.split(','),
        newUserList: result.newUserList.split(','),
      }
    }
  } catch (error) {
    console.error('获取用户统计数据失败:', error)
  }
}

// 获取订单统计数据
async function getOrderStatisticsData(begin: any, end: any) {
  try {
    const data = await getOrderStatistics({ begin: begin, end: end })
    const result = data.data.data
    if (result && result.dateList && result.orderCountList && result.validOrderCountList) {
      orderData.value = {
        data: {
          dateList: result.dateList.split(','),
          orderCountList: result.orderCountList.split(','),
          validOrderCountList: result.validOrderCountList.split(','),
        },
        totalOrderCount: result.totalOrderCount,
        validOrderCount: result.validOrderCount,
        orderCompletionRate: result.orderCompletionRate,
      }
    }
  } catch (error) {
    console.error('获取订单统计数据失败:', error)
  }
}

// 获取排行数据
async function getTopData(begin: any, end: any) {
  try {
    const data = await getTop({ begin: begin, end: end })
    const result = data.data.data
    if (result && result.nameList && result.numberList) {
      top10Data.value = {
        nameList: result.nameList.split(',').reverse(),
        numberList: result.numberList.split(',').reverse(),
      }
    }
  } catch (error) {
    console.error('获取销量排名数据失败:', error)
  }
}

// 获取当前选中的tab时间
function getTitleNum(data: number) {
  switch (data) {
    case 1:
      tateData.value = get1stAndToday()
      break
    case 2:
      tateData.value = past7Day()
      break
    case 3:
      tateData.value = past30Day()
      break
    case 4:
      tateData.value = pastWeek()
      break
    case 5:
      tateData.value = pastMonth()
      break
  }
  init(tateData.value[0], tateData.value[1])
}

// created
getTitleNum(2)
</script>

<style lang="scss">
</style>
