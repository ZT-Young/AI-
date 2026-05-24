<template>
  <div class="category">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>分类管理</span>
          <el-button type="primary" @click="showAdd">添加分类</el-button>
        </div>
      </template>

      <el-table :data="tableData" style="width: 100%" row-key="id" default-expand-all>
        <el-table-column prop="name" label="分类名称" min-width="200" />
        <el-table-column prop="sort" label="排序" width="100" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default>
            <el-button type="primary" link>编辑</el-button>
            <el-button type="danger" link>删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const tableData = ref([
  { id: 1, name: '电子产品', sort: 1, status: 1 },
  { id: 2, name: '服装鞋帽', sort: 2, status: 1 },
  { id: 3, name: '食品饮料', sort: 3, status: 1 }
])

const showAdd = () => {}
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
