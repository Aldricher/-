<template>
  <div class="message-management">
    <div class="container">
      <div class="header">
        <h2>消息管理</h2>
        <el-button type="primary" @click="handleMarkAllRead">全部已读</el-button>
      </div>

      <el-table :data="messageList" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="用户" width="150">
          <template #default="{ row }">
            <div style="display: flex; align-items: center; gap: 8px">
              <img
                v-if="row.userIcon"
                :src="row.userIcon"
                style="width: 32px; height: 32px; border-radius: 50%"
              />
              <span>{{ row.userName || '未知用户' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="店铺" width="150">
          <template #default="{ row }">
            {{ row.shopName || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="content" label="消息内容" min-width="200" />
        <el-table-column label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.messageType === 1 ? 'primary' : 'success'">
              {{ row.messageType === 1 ? '私信' : '商户留言' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.isRead === 1 ? 'info' : 'warning'">
              {{ row.isRead === 1 ? '已读' : '未读' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="时间" width="160" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.isRead === 0"
              type="primary"
              size="small"
              @click="handleMarkRead(row.id)"
            >
              标记已读
            </el-button>
            <span v-else style="color: #999">已读</span>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-if="total > pageSize"
        class="pagination"
        :current-page="page"
        :page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMerchantMessages, markMessageRead, markAllRead } from '@sky/api/message'

const messageList = ref<any[]>([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)

const loadData = async () => {
  loading.value = true
  try {
    const { data } = await getMerchantMessages({
      page: page.value,
      size: pageSize.value
    })
    if (data.code === 1) {
      const records = data.data?.records || data.data?.list || []
      messageList.value = records
      total.value = data.data?.total || 0
    }
  } catch (e) {
    ElMessage.error('加载消息失败')
  } finally {
    loading.value = false
  }
}

const handleMarkRead = async (id: any) => {
  try {
    const { data } = await markMessageRead(id)
    if (data.code === 1) {
      ElMessage.success('已标记为已读')
      loadData()
    }
  } catch {
    ElMessage.error('操作失败')
  }
}

const handleMarkAllRead = async () => {
  try {
    const { data } = await markAllRead()
    if (data.code === 1) {
      ElMessage.success('全部已读')
      loadData()
    }
  } catch {
    ElMessage.error('操作失败')
  }
}

const handleSizeChange = (val: number) => {
  pageSize.value = val
  loadData()
}

const handlePageChange = (val: number) => {
  page.value = val
  loadData()
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.message-management {
  padding: 20px;

  .container {
    background: #fff;
    border-radius: 4px;
    padding: 20px;
  }

  .header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;

    h2 {
      margin: 0;
      font-size: 18px;
      font-weight: 600;
    }
  }

  .pagination {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>
