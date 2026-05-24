<template>
  <div class="order-list-page">
    <div class="container">
      <h1 class="page-title">我的订单</h1>

      <!-- Tabs -->
      <div class="tabs-bar card">
        <button
          v-for="tab in tabs"
          :key="tab.value"
          :class="['tab-btn', { active: activeTab === tab.value }]"
          @click="switchTab(tab.value)"
        >
          {{ tab.label }}
        </button>
      </div>

      <!-- Order cards -->
      <div class="orders-list" v-if="orderList.length">
        <div
          v-for="order in orderList"
          :key="order.id"
          class="order-card card"
          @click="$router.push(`/order/${order.id}`)"
        >
          <div class="order-header">
            <span class="order-no">Order #{{ order.orderNo }}</span>
            <span :class="['order-status', `status-${order.status}`]">{{ getStatusText(order.status) }}</span>
          </div>

          <div class="order-items">
            <div v-for="item in order.items" :key="item.id" class="order-item">
              <img :src="item.productImage" class="item-image" :alt="item.productName" />
              <div class="item-info">
                <div class="item-name ellipsis-2">{{ item.productName }}</div>
                <div class="item-spec">{{ item.skuSpecs }}</div>
              </div>
              <div class="item-right">
                <div class="item-price">&yen;{{ item.price }}</div>
                <div class="item-quantity">x{{ item.quantity }}</div>
              </div>
            </div>
          </div>

          <div class="order-footer">
            <div class="order-total">
              {{ order.totalQuantity }}件商品，合计：<span class="price">{{ order.payAmount }}</span>
            </div>
            <div class="order-actions" @click.stop>
              <button v-if="order.status === 0" class="btn btn-sm btn-outline" @click="cancelOrder(order.id)">
                取消订单
              </button>
              <button v-if="order.status === 0" class="btn btn-sm btn-danger" @click="payOrder(order.id)">
                立即付款
              </button>
              <button v-if="order.status === 2" class="btn btn-sm btn-primary" @click="confirmReceive(order.id)">
                确认收货
              </button>
              <router-link v-if="order.status === 3" :to="`/order/${order.id}`" class="btn btn-sm btn-outline" @click.stop>
                查看详情
              </router-link>
            </div>
          </div>
        </div>
      </div>

      <!-- Empty -->
      <div v-else-if="!loading" class="empty-state card">
        <div class="empty-icon">&#128230;</div>
        <h2>暂无订单</h2>
        <p>You haven't placed any orders yet.</p>
        <router-link to="/home" class="btn btn-primary">Start Shopping</router-link>
      </div>

      <!-- Loading -->
      <div v-if="loading" class="loading-state">
        <p>加载中...</p>
      </div>

      <!-- Load more -->
      <div class="load-more" v-if="!finished && orderList.length && !loading">
        <button class="btn btn-outline" @click="loadMore">Load More</button>
      </div>
      <div class="no-more" v-if="finished && orderList.length">没有更多订单了</div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { orderApi } from '@/api'

const route = useRoute()
const activeTab = ref(route.query.status || '')
const orderList = ref([])
const loading = ref(false)
const finished = ref(false)
const page = ref(1)

const tabs = [
  { label: '全部', value: '' },
  { label: '待付款', value: '0' },
  { label: '待发货', value: '1' },
  { label: '待收货', value: '2' },
  { label: '已完成', value: '3' }
]

const getStatusText = (status) => {
  const map = { 0: '待付款', 1: '待发货', 2: '待收货', 3: '已完成', 4: '已取消', 5: '已退款' }
  return map[status] || '未知'
}

const switchTab = (value) => {
  activeTab.value = value
  page.value = 1
  finished.value = false
  orderList.value = []
  fetchOrders()
}

const fetchOrders = async () => {
  if (finished.value) return
  loading.value = true
  try {
    const res = await orderApi.getList({
      status: activeTab.value || undefined,
      pageNum: page.value,
      pageSize: 10
    })
    if (page.value === 1) {
      orderList.value = res.list || []
    } else {
      orderList.value.push(...(res.list || []))
    }
    if (orderList.value.length >= res.total) {
      finished.value = true
    }
    page.value++
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const loadMore = () => {
  fetchOrders()
}

const cancelOrder = async (orderId) => {
  if (!confirm('Are you sure you want to cancel this order?')) return
  try {
    await orderApi.cancel(orderId, 'User cancelled')
    page.value = 1
    finished.value = false
    orderList.value = []
    fetchOrders()
  } catch (e) {
    console.error(e)
  }
}

const confirmReceive = async (orderId) => {
  if (!confirm('确认已收到商品？')) return
  try {
    await orderApi.confirm(orderId)
    page.value = 1
    finished.value = false
    orderList.value = []
    fetchOrders()
  } catch (e) {
    console.error(e)
  }
}

const payOrder = (orderId) => {
  alert('支付功能即将上线')
}

onMounted(() => {
  if (route.query.status !== undefined) {
    activeTab.value = route.query.status
  }
  fetchOrders()
})
</script>

<style scoped>
.order-list-page {
  padding: 16px 0 32px;
}

.page-title {
  font-size: 22px;
  font-weight: 700;
  margin-bottom: 16px;
}

/* Tabs */
.tabs-bar {
  display: flex;
  padding: 4px;
  margin-bottom: 14px;
  gap: 2px;
}

.tab-btn {
  padding: 8px 18px;
  border: none;
  background: none;
  border-radius: var(--radius-sm);
  font-size: 13px;
  color: var(--text-color-light);
  cursor: pointer;
  transition: all 0.2s;
  font-weight: 500;
}

.tab-btn:hover {
  color: var(--text-color);
  background: var(--bg-color);
}

.tab-btn.active {
  color: var(--primary-color);
  background: var(--primary-light);
  font-weight: 600;
}

/* Orders */
.orders-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.order-card {
  padding: 14px 18px;
  cursor: pointer;
  transition: box-shadow 0.2s;
}

.order-card:hover {
  box-shadow: var(--shadow-md);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  padding-bottom: 8px;
  border-bottom: 1px solid var(--bg-color);
}

.order-no {
  font-size: 12px;
  color: var(--text-color-lighter);
}

.order-status {
  font-weight: 600;
  font-size: 13px;
}

.status-0 { color: var(--warning-color); }
.status-1 { color: #1890ff; }
.status-2 { color: var(--primary-color); }
.status-3 { color: var(--success-color); }
.status-4 { color: var(--text-color-lighter); }
.status-5 { color: var(--text-color-lighter); }

.order-items {
  margin-bottom: 10px;
}

.order-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 0;
}

.order-item + .order-item {
  border-top: 1px solid var(--bg-color);
}

.item-image {
  width: 60px;
  height: 60px;
  border-radius: var(--radius-sm);
  object-fit: cover;
  flex-shrink: 0;
}

.item-info {
  flex: 1;
  min-width: 0;
}

.item-name {
  font-size: 13px;
  margin-bottom: 3px;
}

.item-spec {
  font-size: 12px;
  color: var(--text-color-lighter);
}

.item-right {
  text-align: right;
  flex-shrink: 0;
}

.item-price {
  font-size: 13px;
  margin-bottom: 3px;
}

.item-quantity {
  font-size: 12px;
  color: var(--text-color-lighter);
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 8px;
  border-top: 1px solid var(--bg-color);
}

.order-total {
  font-size: 13px;
}

.order-total .price {
  font-size: 16px;
}

.order-actions {
  display: flex;
  gap: 8px;
}

/* Empty / Loading */
.empty-state {
  text-align: center;
  padding: 40px 32px;
}

.empty-icon {
  font-size: 40px;
  margin-bottom: 12px;
}

.empty-state h2 {
  font-size: 18px;
  margin-bottom: 6px;
}

.empty-state p {
  color: var(--text-color-lighter);
  margin-bottom: 16px;
}

.loading-state {
  text-align: center;
  padding: 32px;
  color: var(--text-color-lighter);
}

.load-more {
  text-align: center;
  padding: 16px 0;
}

.no-more {
  text-align: center;
  padding: 24px 0;
  color: var(--text-color-lighter);
  font-size: 13px;
}
</style>
