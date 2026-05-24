<template>
  <div class="address-edit-page">
    <div class="container">
      <nav class="breadcrumb">
        <router-link to="/address/list">收货地址</router-link>
        <span class="separator">&rsaquo;</span>
        <span>{{ isEdit ? '编辑地址' : '新增地址' }}</span>
      </nav>

      <h1 class="page-title">{{ isEdit ? '编辑地址' : '新增地址' }}</h1>

      <div class="form-card card">
        <form @submit.prevent="onSubmit" class="address-form">
          <div class="form-row">
            <div class="form-group">
              <label>收货人 <span class="required">*</span></label>
              <input
                v-model="form.receiverName"
                type="text"
                placeholder="请输入收货人姓名"
                required
              />
            </div>
            <div class="form-group">
              <label>手机号 <span class="required">*</span></label>
              <input
                v-model="form.receiverPhone"
                type="tel"
                placeholder="请输入手机号"
                required
              />
            </div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label>省份 <span class="required">*</span></label>
              <input
                v-model="form.province"
                type="text"
                placeholder="省份"
                required
              />
            </div>
            <div class="form-group">
              <label>城市 <span class="required">*</span></label>
              <input
                v-model="form.city"
                type="text"
                placeholder="城市"
                required
              />
            </div>
            <div class="form-group">
              <label>区县 <span class="required">*</span></label>
              <input
                v-model="form.district"
                type="text"
                placeholder="区县"
                required
              />
            </div>
          </div>

          <div class="form-group">
            <label>详细地址 <span class="required">*</span></label>
            <textarea
              v-model="form.detailAddress"
              placeholder="街道、楼栋、门牌号等"
              rows="3"
              required
            ></textarea>
          </div>

          <div class="form-group">
            <label class="checkbox-label">
              <input type="checkbox" v-model="form.isDefault" />
              <span>设为默认地址</span>
            </label>
          </div>

          <div class="form-actions">
            <button type="submit" class="btn btn-primary">保存地址</button>
            <router-link to="/address/list" class="btn btn-outline">取消</router-link>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { addressApi } from '@/api'

const route = useRoute()
const router = useRouter()
const isEdit = !!route.params.id

const form = ref({
  receiverName: '',
  receiverPhone: '',
  province: '',
  city: '',
  district: '',
  detailAddress: '',
  isDefault: false
})

const onSubmit = async () => {
  try {
    if (isEdit) {
      await addressApi.update(route.params.id, form.value)
    } else {
      await addressApi.create(form.value)
    }
    alert('地址保存成功')
    router.back()
  } catch (e) {
    console.error(e)
  }
}

onMounted(async () => {
  if (isEdit) {
    try {
      const res = await addressApi.getDetail(route.params.id)
      Object.assign(form.value, res)
    } catch (e) {
      console.error(e)
    }
  }
})
</script>

<style scoped>
.address-edit-page {
  padding: 4px 0 0;
}

.breadcrumb {
  margin-bottom: 4px;
  font-size: 11px;
  color: var(--text-color-lighter);
}

.breadcrumb a {
  color: var(--primary-color);
  text-decoration: none;
}

.breadcrumb a:hover {
  text-decoration: underline;
}

.breadcrumb .separator {
  margin: 0 4px;
}

.page-title {
  font-size: 16px;
  font-weight: 700;
  margin-bottom: 8px;
}

.form-card {
  width: 100%;
  padding: 14px;
}

.address-form {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.form-row {
  display: flex;
  gap: 12px;
}

.form-row .form-group {
  flex: 1;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.form-group label {
  font-size: 12px;
  font-weight: 500;
  color: var(--text-color);
}

.required {
  color: var(--danger-color);
}

.form-group input,
.form-group textarea {
  height: 32px;
  font-size: 13px;
  padding: 0 10px;
}

.form-group textarea {
  height: auto;
  resize: vertical;
  min-height: 60px;
  padding: 8px 10px;
}

.checkbox-label {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  font-size: 12px;
  user-select: none;
}

.checkbox-label input[type="checkbox"] {
  width: 14px;
  height: 14px;
  accent-color: var(--primary-color);
  cursor: pointer;
}

.form-actions {
  display: flex;
  gap: 8px;
  margin-top: 4px;
}
</style>
