<template>
  <div class="address-list-page">
    <div class="container">
      <div class="page-header">
        <h1 class="page-title">收货地址</h1>
        <router-link to="/address/edit" class="btn btn-primary">
          + 新增收货地址
        </router-link>
      </div>

      <div class="address-grid" v-if="addressList.length">
        <div
          v-for="addr in addressList"
          :key="addr.id"
          :class="['address-card card', { default: addr.isDefault }]"
        >
          <div class="address-header">
            <div class="address-user">
              <strong>{{ addr.name }}</strong>
              <span class="address-phone">{{ addr.tel }}</span>
            </div>
            <span v-if="addr.isDefault" class="default-badge">默认</span>
          </div>
          <div class="address-body">
            <p class="address-detail">{{ addr.address }}</p>
          </div>
          <div class="address-footer">
            <router-link :to="`/address/edit/${addr.id}`" class="btn btn-sm btn-outline">编辑</router-link>
            <button class="btn btn-sm btn-outline danger-text" @click="deleteAddress(addr.id)">删除</button>
          </div>
        </div>
      </div>

      <div v-else class="empty-state card">
        <div class="empty-icon">&#128205;</div>
        <h2>暂无收货地址</h2>
        <p>添加一个收货地址开始购物吧</p>
        <router-link to="/address/edit" class="btn btn-primary">新增地址</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { addressApi } from '@/api'

const addressList = ref([])

const fetchAddresses = async () => {
  try {
    const res = await addressApi.getList()
    addressList.value = (res || []).map(addr => ({
      id: addr.id,
      name: addr.receiverName,
      tel: addr.receiverPhone,
      address: `${addr.province}${addr.city}${addr.district}${addr.detailAddress}`,
      isDefault: addr.isDefault === true || addr.isDefault === 1
    }))
  } catch (e) {
    console.error(e)
  }
}

const deleteAddress = async (id) => {
  if (!confirm('确定要删除该地址吗？')) return
  try {
    await addressApi.delete(id)
    fetchAddresses()
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  fetchAddresses()
})
</script>

<style scoped>
.address-list-page {
  padding: 6px 0 16px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.page-title {
  font-size: 16px;
  font-weight: 700;
}

/* Grid */
.address-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 6px;
  max-width: 800px;
}

.address-card {
  padding: 8px;
  transition: box-shadow 0.2s;
}

.address-card:hover {
  box-shadow: var(--shadow-md);
}

.address-card.default {
  border: 2px solid var(--primary-color);
}

.address-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 3px;
}

.address-user strong {
  font-size: 12px;
}

.address-phone {
  margin-left: 6px;
  color: var(--text-color-lighter);
  font-size: 11px;
}

.default-badge {
  background: var(--primary-light);
  color: var(--primary-color);
  padding: 1px 6px;
  border-radius: 10px;
  font-size: 9px;
  font-weight: 500;
}

.address-body {
  margin-bottom: 4px;
}

.address-detail {
  font-size: 11px;
  color: var(--text-color-light);
  line-height: 1.3;
}

.address-footer {
  display: flex;
  gap: 4px;
  padding-top: 4px;
  border-top: 1px solid var(--bg-color);
}

.danger-text {
  color: var(--danger-color);
}

/* Empty */
.empty-state {
  text-align: center;
  padding: 12px 8px;
  max-width: 300px;
}

.empty-icon {
  font-size: 28px;
  margin-bottom: 4px;
}

.empty-state h2 {
  font-size: 13px;
  margin-bottom: 3px;
}

.empty-state p {
  color: var(--text-color-lighter);
  margin-bottom: 12px;
  font-size: 13px;
}
</style>
