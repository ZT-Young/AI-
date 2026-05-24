<template>
  <div class="merchant-audit">
    <el-card>
      <template #header>
        <span>入驻审核</span>
      </template>

      <el-table :data="tableData" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="shopName" label="店铺名称" width="150" />
        <el-table-column prop="contactName" label="联系人" width="100" />
        <el-table-column prop="contactPhone" label="联系电话" width="130" />
        <el-table-column prop="category" label="经营类目" width="120" />
        <el-table-column prop="description" label="店铺描述" min-width="200" show-overflow-tooltip />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="success" link @click="handleAudit(row.id, 1)">通过</el-button>
            <el-button type="danger" link @click="handleAudit(row.id, 2)">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const tableData = ref([])

const fetchData = async () => {
  try {
    const res = await axios.get('/api/admin/merchants', { params: { status: 0, pageNum: 1, pageSize: 50 } })
    tableData.value = res.data.data.records
  } catch { tableData.value = [] }
}

const handleAudit = async (id, status) => {
  const text = status === 1 ? '通过' : '拒绝'
  await ElMessageBox.confirm(`确定要${text}该商家吗？`, '提示', { type: 'warning' })
  await axios.post(`/api/admin/merchants/${id}/audit`, null, { params: { status } })
  ElMessage.success(`审核${text}成功`)
  fetchData()
}

fetchData()
</script>
