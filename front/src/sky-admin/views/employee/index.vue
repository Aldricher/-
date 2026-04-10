<template>
  <div class="dashboard-container">
    <div class="container">
      <div class="tableBar">
        <label style="margin-right: 5px">员工姓名：</label>
        <el-input v-model="input" placeholder="请输入员工姓名" style="width: 15%" clearable @clear="init" @keyup.enter="initFun" />
        <el-button class="normal-btn continue" @click="init(true)">查询</el-button>
        <el-button type="primary" style="float: right" @click="addEmployeeHandle('add')">+ 添加员工</el-button>
      </div>
      <el-table :data="tableData" stripe v-if="tableData.length" class="tableBox">
        <el-table-column prop="name" label="员工姓名" />
        <el-table-column prop="username" label="账号" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column label="账号状态">
          <template #default="scope">
            <div class="tableColumn-status" :class="{ 'stop-use': String(scope.row.status) === '0' }">
              {{ String(scope.row.status) === '0' ? '禁用' : '启用' }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="updateTime" label="最后操作时间" />
        <el-table-column label="操作" width="160" align="center">
          <template #default="scope">
            <el-button type="text" size="small" class="blueBug" :class="{ 'disabled-text': scope.row.username === 'admin' }" :disabled="scope.row.username === 'admin'" @click="addEmployeeHandle(scope.row.id, scope.row.username)">修改</el-button>
            <el-button :disabled="scope.row.username === 'admin'" type="text" size="small" class="non" :class="{ 'disabled-text': scope.row.username === 'admin', blueBug: scope.row.status == '0', delBut: scope.row.status != '0' }" @click="statusHandle(scope.row)">
              {{ scope.row.status == '1' ? '禁用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <Empty v-else :is-search="isSearch" />
      <el-pagination class="pageList" :page-sizes="[10, 20, 30, 40]" :page-size="pageSize" layout="total, sizes, prev, pager, next, jumper" :total="counts" @size-change="handleSizeChange" @current-change="handleCurrentChange" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getEmployeeList, enableOrDisableEmployee } from '@sky/api/employee'
import { useUserStore } from '@sky/stores/user'
import Empty from '@sky/components/Empty/index.vue'

const router = useRouter()
const userStore = useUserStore()

const input = ref('')
const counts = ref(0)
const page = ref(1)
const pageSize = ref(10)
const tableData = ref<any[]>([])
const id = ref('')
const status = ref('')
const isSearch = ref(false)

function initFun() { page.value = 1; init() }

async function init(isSearchVal?: boolean) {
  isSearch.value = !!isSearchVal
  await getEmployeeList({ page: page.value, pageSize: pageSize.value, name: input.value || undefined })
    .then((res: any) => {
      if (String(res.data.code) === '1') {
        tableData.value = res.data.data.records
        counts.value = res.data.data.total
      }
    }).catch(err => ElMessage.error('请求出错了：' + err.message))
}

function addEmployeeHandle(st: string, username?: string) {
  if (st === 'add') {
    router.push({ path: '/admin/employee/add' })
  } else {
    if (username === 'admin') return
    router.push({ path: '/admin/employee/add', query: { id: st } })
  }
}

function statusHandle(row: any) {
  if (row.username === 'admin') return
  id.value = row.id
  status.value = row.status
  ElMessageBox.confirm('确认调整该账号的状态?', '提示', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }).then(() => {
    enableOrDisableEmployee({ id: id.value, status: !status.value ? 1 : 0 }).then(res => {
      if (String(res.status) === '200') { ElMessage.success('账号状态更改成功！'); init() }
    }).catch(err => ElMessage.error('请求出错了：' + err.message))
  })
}

function handleSizeChange(val: number) { pageSize.value = val; init() }
function handleCurrentChange(val: number) { page.value = val; init() }

init()
</script>

<style lang="scss" scoped>
.disabled-text { color: #bac0cd !important; }
</style>
