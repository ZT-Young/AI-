<template>
  <div class="coupon">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>优惠券管理</span>
          <el-button type="primary" @click="showAdd">创建优惠券</el-button>
        </div>
      </template>

      <el-table :data="tableData" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="优惠券名称" width="150" />
        <el-table-column label="类型" width="100">
          <template #default="{ row }">{{ row.type === 1 ? '满减' : '折扣' }}</template>
        </el-table-column>
        <el-table-column prop="value" label="面值" width="80" />
        <el-table-column prop="minAmount" label="使用门槛" width="100" />
        <el-table-column prop="usedCount" label="已领取" width="80" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
const tableData = ref([])
const showAdd = () => {}
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
