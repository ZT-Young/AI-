<template>
  <div class="config">
    <el-card>
      <template #header>
        <span>基本配置</span>
      </template>

      <el-form :model="form" label-width="120px" style="max-width: 600px">
        <el-form-item label="站点名称">
          <el-input v-model="form.siteName" />
        </el-form-item>
        <el-form-item label="站点描述">
          <el-input v-model="form.siteDesc" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="客服电话">
          <el-input v-model="form.servicePhone" />
        </el-form-item>
        <el-form-item label="客服邮箱">
          <el-input v-model="form.serviceEmail" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="save">保存</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import { ElMessage } from 'element-plus'

const form = reactive({
  siteName: 'AI智能客服电商平台',
  siteDesc: '基于AI大模型的智能客服电商平台',
  servicePhone: '400-123-4567',
  serviceEmail: 'service@example.com'
})

const save = () => { ElMessage.success('保存成功') }
</script>
