<template>
  <div class="work-order">
    <el-card>
      <template #header>
        <span>工单管理</span>
      </template>

      <el-table :data="tableData" style="width: 100%">
        <el-table-column prop="id" label="工单号" width="100" />
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="username" label="用户" width="100" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'warning' : row.status === 1 ? 'primary' : 'success'">
              {{ row.status === 0 ? '待处理' : row.status === 1 ? '处理中' : '已完成' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="100">
          <template #default>
            <el-button type="primary" link>处理</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
const tableData = ref([])
</script>
