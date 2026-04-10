<template>
  <div class="dashboard-container">
    <TabChange
      :order-statics="orderStatics"
      :default-activity="activityIndex"
      @tabChange="change"
    />
    <div class="container" :class="{ hContainer: tableData.length }">
      <!-- 搜索栏-->
      <div class="tableBar">
        <label style="margin-right: 10px">订单号：</label>
        <el-input
          v-model="input"
          placeholder="请填写订单号"
          style="width: 15%"
          clearable
          @clear="init(orderStatus)"
          @keyup.enter="initFun(orderStatus)"
        />
        <label style="margin-left: 20px">手机号：</label>
        <el-input
          v-model="phone"
          placeholder="请填写手机号"
          style="width: 15%"
          clearable
          @clear="init(orderStatus)"
          @keyup.enter="initFun(orderStatus)"
        />
        <label style="margin-left: 20px">下单时间：</label>
        <el-date-picker
          v-model="valueTime"
          clearable
          value-format="YYYY-MM-DD HH:mm:ss"
          range-separator="至"
          :default-time="[new Date(2000, 1, 1, 0, 0, 0), new Date(2000, 1, 1, 23, 59, 59)]"
          type="daterange"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          style="width: 25%; margin-left: 10px"
          @clear="init(orderStatus)"
        />
        <el-button class="normal-btn continue" @click="init(orderStatus, true)">
          查询
        </el-button>
      </div>
      <el-table
        v-if="tableData.length"
        :data="tableData"
        stripe
        class="tableBox"
      >
        <el-table-column key="number" prop="number" label="订单号" />
        <el-table-column
          v-if="[2, 3, 4].includes(orderStatus)"
          key="orderDishes"
          prop="orderDishes"
          label="订单菜品"
        />
        <el-table-column
          v-if="[0].includes(orderStatus)"
          key="status"
          prop="订单状态"
          label="订单状态"
        >
          <template #default="{ row }">
            <span>{{ getOrderType(row) }}</span>
          </template>
        </el-table-column>
        <el-table-column
          v-if="[0, 5, 6].includes(orderStatus)"
          key="consignee"
          prop="consignee"
          label="用户名"
          show-overflow-tooltip
        />
        <el-table-column
          v-if="[0, 5, 6].includes(orderStatus)"
          key="phone"
          prop="phone"
          label="手机号"
        />
        <el-table-column
          v-if="[0, 2, 3, 4, 5, 6].includes(orderStatus)"
          key="address"
          prop="address"
          label="地址"
          :class-name="orderStatus === 6 ? 'address' : ''"
        />
        <el-table-column
          v-if="[0, 6].includes(orderStatus)"
          key="orderTime"
          prop="orderTime"
          label="下单时间"
          class-name="orderTime"
          min-width="110"
        />
        <el-table-column
          v-if="[6].includes(orderStatus)"
          key="cancelTime"
          prop="cancelTime"
          class-name="cancelTime"
          label="取消时间"
          min-width="110"
        />
        <el-table-column
          v-if="[6].includes(orderStatus)"
          key="cancelReason"
          prop="cancelReason"
          label="取消原因"
          class-name="cancelReason"
          :min-width="[6].includes(orderStatus) ? 80 : 'auto'"
        />
        <el-table-column
          v-if="[5].includes(orderStatus)"
          key="deliveryTime"
          prop="deliveryTime"
          label="送达时间"
        />
        <el-table-column
          v-if="[2, 3, 4].includes(orderStatus)"
          key="estimatedDeliveryTime"
          prop="estimatedDeliveryTime"
          label="预计送达时间"
          min-width="110"
        />
        <el-table-column
          v-if="[0, 2, 5].includes(orderStatus)"
          key="amount"
          prop="amount"
          label="实收金额"
          align="center"
        >
          <template #default="{ row }">
            <span>￥{{ parseFloat((row.amount ?? 0).toFixed(2)) }}</span>
          </template>
        </el-table-column>
        <el-table-column
          v-if="[2, 3, 4, 5].includes(orderStatus)"
          key="remark"
          prop="remark"
          label="备注"
          align="center"
        />
        <el-table-column
          v-if="[2, 3, 4].includes(orderStatus)"
          key="tablewareNumber"
          prop="tablewareNumber"
          label="餐具数量"
          align="center"
          min-width="80"
        />
        <el-table-column
          prop="btn"
          label="操作"
          align="center"
          :class-name="orderStatus === 0 ? 'operate' : 'otherOperate'"
          :min-width="
            [2, 3, 4].includes(orderStatus)
              ? 180
              : [0, 5, 6].includes(orderStatus)
              ? 80
              : 'auto'
          "
        >
          <template #default="{ row }">
            <div class="middle">
              <el-button
                v-if="[2].includes(row.status)"
                type="text"
                class="blueBug"
                @click="orderAccept(row)"
              >
                接单
              </el-button>
              <el-button
                v-if="[3].includes(row.status)"
                type="text"
                class="blueBug"
                @click="handleDelivery(row)"
              >
                派送
              </el-button>
              <el-button
                v-if="[4].includes(row.status)"
                type="text"
                class="blueBug"
                @click="handleComplete(row)"
              >
                完成
              </el-button>
              <el-button
                v-if="[2].includes(row.status)"
                type="text"
                class="delBut"
                @click="orderReject(row)"
              >
                拒单
              </el-button>
              <el-button
                v-if="[1, 3, 4, 5].includes(row.status)"
                type="text"
                class="delBut"
                @click="cancelOrder(row)"
              >
                取消
              </el-button>
            </div>
            <div class="after">
              <el-button
                type="text"
                class="blueBug non"
                @click="goDetail(row.id, row.status, row)"
              >
                查看
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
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

    <!-- 查看弹框部分 - 这里省略详细内容，保持原样-->
    <el-dialog
      v-model="dialogVisible"
      title="订单信息"
      width="53%"
      :before-close="handleClose"
      class="order-dialog"
    >
      <div>订单详情内容</div>
    </el-dialog>

    <!-- 拒单，取消弹框-->
    <el-dialog
      v-model="cancelDialogVisible"
      :title="cancelDialogTitle + '原因'"
      width="42%"
      :before-close="() => { cancelDialogVisible = false; cancelReason = '' }"
      class="cancelDialog"
    >
      <el-form label-width="90px">
        <el-form-item :label="cancelDialogTitle + '原因：'">
          <el-select
            v-model="cancelReason"
            :placeholder="'请选择' + cancelDialogTitle + '原因'"
          >
            <el-option
              v-for="(item, index) in cancelDialogTitle === '取消'
                ? cancelrReasonList
                : cancelOrderReasonList"
              :key="index"
              :label="item.label"
              :value="item.label"
            />
          </el-select>
        </el-form-item>
        <el-form-item v-if="cancelReason === '自定义原因'" label="原因：">
          <el-input
            v-model.trim="remark"
            type="textarea"
            :placeholder="'请填写您' + cancelDialogTitle + '的原因（最多20字内）'"
            maxlength="20"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="cancelDialogVisible = false; cancelReason = ''">取 消</el-button>
          <el-button type="primary" @click="confirmCancel">确 定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import TabChange from './tabChange.vue'
import Empty from '@sky/components/Empty/index.vue'
import {
  getOrderDetailPage,
  queryOrderDetailById,
  completeOrder,
  deliveryOrder,
  orderCancel as apiOrderCancel,
  orderReject as apiOrderReject,
  orderAccept as apiOrderAccept,
  getOrderListBy,
} from '@sky/api/order'

const route = useRoute()
const router = useRouter()

// 响应式数据
const activityIndex = ref<any>(0)
const orderStatics = ref({})
const row = ref<any>({})
const orderId = ref('')
const input = ref('')
const phone = ref('')
const valueTime = ref<any[]>([])
const dialogVisible = ref(false)
const cancelDialogVisible = ref(false)
const cancelDialogTitle = ref('')
const cancelReason = ref('')
const remark = ref('')
const counts = ref(0)
const page = ref(1)
const pageSize = ref(10)
const tableData = ref<any[]>([])
const diaForm = ref<any>({})
const isSearch = ref(false)
const orderStatus = ref(0)
const dialogOrderStatus = ref(0)

const cancelOrderReasonList = [
  { value: 1, label: '订单量较多，暂时无法接单' },
  { value: 2, label: '菜品已销售完，暂时无法接单' },
  { value: 3, label: '餐厅已打烊，暂时无法接单' },
  { value: 0, label: '自定义原因' },
]

const cancelrReasonList = [
  { value: 1, label: '订单量较多，暂时无法接单' },
  { value: 2, label: '菜品已销售完，暂时无法接单' },
  { value: 3, label: '骑手不足无法配送' },
  { value: 4, label: '客户电话取消' },
  { value: 0, label: '自定义原因' },
]

const orderList = [
  { label: '全部订单', value: 0 },
  { label: '待付款', value: 1 },
  { label: '待接单', value: 2 },
  { label: '待派送', value: 3 },
  { label: '派送中', value: 4 },
  { label: '已完成', value: 5 },
  { label: '已取消', value: 6 },
]

// 方法
function initFun(status: number) {
  page.value = 1
  init(status)
}

function change(activeIndex: number) {
  if (activeIndex === orderStatus.value) return
  init(activeIndex)
  input.value = ''
  phone.value = ''
  valueTime.value = []
  dialogOrderStatus.value = 0
  router.push('/admin/order')
}

function getOrderListBy3Status() {
  getOrderListBy({})
    .then((res) => {
      if (res.data.code === 1) {
        orderStatics.value = res.data.data
      } else {
        ElMessage.error(res.data.msg)
      }
    })
    .catch((err) => {
      ElMessage.error('请求出错了：' + err.message)
    })
}

function init(activeIndex: number = 0, isSearchParam?: boolean) {
  isSearch.value = isSearchParam || false
  const params = {
    page: page.value,
    pageSize: pageSize.value,
    number: input.value || undefined,
    phone: phone.value || undefined,
    beginTime:
      valueTime.value && valueTime.value.length > 0
        ? valueTime.value[0]
        : undefined,
    endTime:
      valueTime.value && valueTime.value.length > 0
        ? valueTime.value[1]
        : undefined,
    status: activeIndex || undefined,
  }
  getOrderDetailPage({ ...params })
    .then((res) => {
      if (res.data.code === 1) {
        tableData.value = res.data.data.records
        orderStatus.value = activeIndex
        counts.value = Number(res.data.data.total)
        getOrderListBy3Status()
      } else {
        ElMessage.error(res.data.msg)
      }
    })
    .catch((err) => {
      ElMessage.error('请求出错了：' + err.message)
    })
}

function getOrderType(rowData: any) {
  const statusMap: Record<number, string> = {
    1: '待付款',
    2: '待接单',
    3: '待派送',
    4: '派送中',
    5: '已完成',
    6: '已取消',
  }
  return statusMap[rowData.status] || '退款'
}

async function goDetail(id: any, status: number, rowData?: any) {
  diaForm.value = {}
  dialogVisible.value = true
  dialogOrderStatus.value = status
  orderId.value = id
  const { data } = await queryOrderDetailById({ orderId: id })
  diaForm.value = data.data
  row.value = rowData || { id: route.query.orderId, status: status }
}

function handleClose() {
  dialogVisible.value = false
  orderId.value = ''
}

function orderReject(rowData?: any) {
  cancelDialogVisible.value = true
  orderId.value = rowData?.id || row.value?.id
  dialogOrderStatus.value = rowData?.status || row.value?.status
  cancelDialogTitle.value = '拒绝'
  dialogVisible.value = false
  cancelReason.value = ''
}

function orderAccept(rowData?: any) {
  orderId.value = rowData?.id || row.value?.id
  dialogOrderStatus.value = rowData?.status || row.value?.status
  apiOrderAccept({ id: orderId.value })
    .then((res) => {
      if (res.data.code === 1) {
        ElMessage.success('操作成功')
        orderId.value = ''
        dialogVisible.value = false
        init(orderStatus.value)
      } else {
        ElMessage.error(res.data.msg)
      }
    })
    .catch((err) => {
      ElMessage.error('请求出错了：' + err.message)
    })
}

function cancelOrder(rowData: any) {
  cancelDialogVisible.value = true
  orderId.value = rowData.id
  dialogOrderStatus.value = rowData.status
  cancelDialogTitle.value = '取消'
  dialogVisible.value = false
  cancelReason.value = ''
}

function handleDelivery(rowData: any) {
  orderId.value = rowData.id
  deliveryOrder({ id: orderId.value })
    .then((res) => {
      if (res.data.code === 1) {
        ElMessage.success('操作成功')
        init(orderStatus.value)
      } else {
        ElMessage.error(res.data.msg)
      }
    })
    .catch((err) => {
      ElMessage.error('请求出错了：' + err.message)
    })
}

function handleComplete(rowData: any) {
  orderId.value = rowData.id
  completeOrder({ id: orderId.value })
    .then((res) => {
      if (res.data.code === 1) {
        ElMessage.success('操作成功')
        init(orderStatus.value)
      } else {
        ElMessage.error(res.data.msg)
      }
    })
    .catch((err) => {
      ElMessage.error('请求出错了：' + err.message)
    })
}

function confirmCancel() {
  if (!cancelReason.value) {
    return ElMessage.error(`请选择${cancelDialogTitle.value}原因`)
  } else if (cancelReason.value === '自定义原因' && !remark.value) {
    return ElMessage.error(`请输入${cancelDialogTitle.value}原因`)
  }

  const apiFunc = cancelDialogTitle.value === '取消' ? apiOrderCancel : apiOrderReject
  const reasonKey = cancelDialogTitle.value === '取消' ? 'cancelReason' : 'rejectionReason'

  apiFunc({
    id: orderId.value,
    [reasonKey]: cancelReason.value === '自定义原因' ? remark.value : cancelReason.value,
  })
    .then((res) => {
      if (res.data.code === 1) {
        ElMessage.success('操作成功')
        cancelDialogVisible.value = false
        orderId.value = ''
        cancelReason.value = ''
        remark.value = ''
        dialogVisible.value = false
        init(orderStatus.value)
      } else {
        ElMessage.error(res.data.msg)
      }
    })
    .catch((err) => {
      ElMessage.error('请求出错了：' + err.message)
    })
}

function handleSizeChange(val: number) {
  pageSize.value = val
  init(orderStatus.value)
}

function handleCurrentChange(val: number) {
  page.value = val
  init(orderStatus.value)
}

// 生命周期
onMounted(() => {
  init(Number(route.query.status) || 0)

  if (route.query.orderId && route.query.orderId !== 'undefined') {
    goDetail(route.query.orderId, 2)
  }
  if (route.query.status) {
    activityIndex.value = route.query.status
  }
})
</script>

<style lang="scss" scoped>
/* 保持原样*/
.dashboard-container {
  margin: 30px;
  min-height: 700px;

  .container {
    background: #fff;
    position: relative;
    z-index: 1;
    padding: 30px 28px;
    border-radius: 4px;
    height: calc(100% - 55px);

    .tableBar {
      margin-bottom: 20px;
      justify-content: space-between;
    }

    .tableBox {
      width: 100%;
      border: 1px solid #e5e4e4;
      border-bottom: 0;
    }

    .pageList {
      margin-top: 20px;
      text-align: right;
    }
  }
}

.blueBug {
  color: #409eff;
}

.delBut {
  color: #f56c6c;
}

.normal-btn {
  margin-left: 10px;
}
</style>

