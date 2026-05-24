<template>
  <div class="role-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>角色管理</span>
          <el-button type="primary">添加角色</el-button>
        </div>
      </template>

      <el-table :data="roles" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="角色名称" width="150" />
        <el-table-column prop="description" label="描述" min-width="200" />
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
const roles = ref([
  { id: 1, name: '超级管理员', description: '拥有所有权限' },
  { id: 2, name: '客服主管', description: '管理客服相关功能' },
  { id: 3, name: '普通客服', description: '处理工单和咨询' }
])
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
