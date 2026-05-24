<template>
  <div class="order-list">
    <el-card>
      <template #header>
        <span>订单列表</span>
      </template>

      <el-form :inline="true" class="search-form">
        <el-form-item label="状态">
          <el-select v-model="searchStatus" placeholder="全部状态" clearable>
            <el-option label="待付款" :value="0" />
            <el-option label="待发货" :value="1" />
            <el-option label="已发货" :value="2" />
            <el-option label="已完成" :value="3" />
            <el-option label="已取消" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchData">查询</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" style="width: 100%">
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="userId" label="用户ID" width="80" />
        <el-table-column prop="receiverName" label="收货人" width="100" />
        <el-table-column prop="totalAmount" label="金额" width="100">
          <template #default="{ row }">¥{{ row.totalAmount }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" width="170" />
      </el-table>

      <el-pagination
        v-model:current-page="page"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        @change="fetchData"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import axios from 'axios'

const tableData = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchStatus = ref(null)

const getStatusType = (s) => ['info', 'warning', 'primary', 'success', 'danger'][s] || 'info'
const getStatusText = (s) => ['待付款', '待发货', '已发货', '已完成', '已取消'][s] || '未知'

const fetchData = async () => {
  try {
    const params = { pageNum: page.value, pageSize: pageSize.value }
    if (searchStatus.value !== null && searchStatus.value !== '') {
      params.status = searchStatus.value
    }
    const res = await axios.get('/api/admin/orders', { params })
    tableData.value = res.data.data?.list || res.data.data?.records || []
    total.value = res.data.data?.total || 0
  } catch {
    tableData.value = []
  }
}

fetchData()
</script>

<style scoped>
.search-form {
  margin-bottom: 20px;
}
</style>
