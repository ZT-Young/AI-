<template>
  <div class="order-detail-page">
    <div class="container">
      <!-- Breadcrumb -->
      <nav class="breadcrumb">
        <router-link to="/order/list">我的订单</router-link>
        <span class="separator">&rsaquo;</span>
        <span>订单详情</span>
      </nav>

      <!-- Status Banner -->
      <div :class="['status-banner', `status-${order.status}`]">
        <div class="status-icon" v-html="getStatusIcon(order.status)"></div>
        <div>
          <div class="status-text">{{ getStatusText(order.status) }}</div>
          <div class="status-desc">{{ getStatusDesc(order.status) }}</div>
        </div>
      </div>

      <div class="detail-layout">
        <div class="detail-main">
          <!-- Shipping Address -->
          <div class="section-card card">
            <div class="card-header">
              <span class="card-icon">&#128205;</span>
              <h3>收货地址</h3>
            </div>
            <div class="address-content">
              <div class="address-user">
                <strong>{{ order.receiverName }}</strong>
                <span class="address-phone">{{ order.receiverPhone }}</span>
              </div>
              <div class="address-detail">{{ order.receiverAddress }}</div>
            </div>
          </div>

          <!-- Order Items -->
          <div class="section-card card">
            <div class="card-header">
              <span class="card-icon">&#128722;</span>
              <h3>商品清单</h3>
            </div>
            <div class="order-items">
              <div
                v-for="item in order.items"
                :key="item.id"
                class="order-item"
                @click="$router.push(`/product/${item.productId}`)"
              >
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
          </div>

          <!-- Logistics -->
          <div class="section-card card" v-if="order.logistics">
            <div class="card-header">
              <span class="card-icon">&#128666;</span>
              <h3>物流信息</h3>
            </div>
            <div class="info-rows">
              <div class="info-row">
                <span class="info-label">Carrier</span>
                <span>{{ order.logistics.company }}</span>
              </div>
              <div class="info-row">
                <span class="info-label">Tracking #</span>
                <span>{{ order.logistics.trackingNo }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- Sidebar: Order Info -->
        <aside class="detail-sidebar">
          <div class="sidebar-card card">
            <h3>订单信息</h3>
            <div class="info-rows">
              <div class="info-row">
                <span class="info-label">订单号</span>
                <span class="order-no-text">{{ order.orderNo }}</span>
              </div>
              <div class="info-row">
                <span class="info-label">Placed</span>
                <span>{{ formatTime(order.createTime) }}</span>
              </div>
              <div class="info-row">
                <span class="info-label">支付方式</span>
                <span>{{ getPayTypeText(order.payType) }}</span>
              </div>
              <div class="info-row" v-if="order.payTime">
                <span class="info-label">Paid</span>
                <span>{{ formatTime(order.payTime) }}</span>
              </div>
            </div>

            <div class="price-breakdown">
              <div class="price-row">
                <span>Subtotal</span>
                <span>&yen;{{ order.totalAmount }}</span>
              </div>
              <div class="price-row">
                <span>运费</span>
                <span>{{ order.freightAmount > 0 ? `¥${order.freightAmount}` : 'Free' }}</span>
              </div>
              <div class="price-row" v-if="order.discountAmount > 0">
                <span>Discount</span>
                <span class="discount">-¥{{ order.discountAmount }}</span>
              </div>
              <div class="price-row total">
                <span>Total Paid</span>
                <span class="price total-price">{{ order.payAmount }}</span>
              </div>
            </div>

            <!-- Actions -->
            <div class="sidebar-actions" v-if="order.status === 0 || order.status === 2">
              <button v-if="order.status === 0" class="btn btn-outline" style="width:100%" @click="cancelOrder">
                取消订单
              </button>
              <button v-if="order.status === 0" class="btn btn-danger" style="width:100%" @click="payOrder">
                Pay Now
              </button>
              <button v-if="order.status === 2" class="btn btn-primary" style="width:100%" @click="confirmReceive">
                确认收货
              </button>
            </div>
          </div>
        </aside>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { orderApi } from '@/api'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()
const order = ref({})

const formatTime = (time) => time ? dayjs(time).format('YYYY-MM-DD HH:mm:ss') : '-'

const getStatusText = (status) => {
  const map = { 0: '待付款', 1: '待发货', 2: '待收货', 3: '已完成', 4: '已取消', 5: '已退款' }
  return map[status] || '未知'
}

const getStatusDesc = (status) => {
  const map = {
    0: '请尽快完成支付',
    1: '商家正在处理您的订单',
    2: '您的包裹正在配送中',
    3: '感谢您的购买！',
    4: '该订单已取消',
    5: '退款已完成'
  }
  return map[status] || ''
}

const getStatusIcon = (status) => {
  const map = { 0: '&#128179;', 1: '&#128230;', 2: '&#128666;', 3: '&#10004;', 4: '&#10060;', 5: '&#128176;' }
  return map[status] || '?'
}

const getPayTypeText = (type) => {
  const map = { 1: '微信支付', 2: '支付宝', 3: '余额支付' }
  return map[type] || '未支付'
}

const cancelOrder = async () => {
  if (!confirm('确定要取消该订单吗？')) return
  try {
    await orderApi.cancel(route.params.id, 'User cancelled')
    fetchOrder()
  } catch (e) { console.error(e) }
}

const confirmReceive = async () => {
  if (!confirm('确认已收到商品？')) return
  try {
    await orderApi.confirm(route.params.id)
    fetchOrder()
  } catch (e) { console.error(e) }
}

const payOrder = () => {
  alert('支付功能即将上线')
}

const fetchOrder = async () => {
  try {
    const res = await orderApi.getDetail(route.params.id)
    order.value = res
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  fetchOrder()
})
</script>

<style scoped>
.order-detail-page {
  padding: 16px 0 32px;
}

/* Breadcrumb */
.breadcrumb {
  margin-bottom: 12px;
  font-size: 12px;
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
  margin: 0 6px;
}

/* Status banner */
.status-banner {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 24px;
  border-radius: var(--radius-md);
  color: white;
  margin-bottom: 16px;
}

.status-banner.status-0 { background: linear-gradient(135deg, #ff9800, #ffb74d); }
.status-banner.status-1 { background: linear-gradient(135deg, #2196f3, #64b5f6); }
.status-banner.status-2 { background: linear-gradient(135deg, #ff6b35, #ff8c42); }
.status-banner.status-3 { background: linear-gradient(135deg, #4caf50, #81c784); }
.status-banner.status-4 { background: linear-gradient(135deg, #9e9e9e, #bdbdbd); }
.status-banner.status-5 { background: linear-gradient(135deg, #9e9e9e, #bdbdbd); }

.status-icon {
  font-size: 26px;
}

.status-text {
  font-size: 18px;
  font-weight: 700;
}

.status-desc {
  font-size: 13px;
  opacity: 0.85;
  margin-top: 3px;
}

/* Layout */
.detail-layout {
  display: flex;
  gap: 16px;
}

.detail-main {
  flex: 1;
  min-width: 0;
}

.detail-sidebar {
  width: 300px;
  flex-shrink: 0;
}

/* Section card */
.section-card {
  padding: 16px;
  margin-bottom: 12px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
  padding-bottom: 8px;
  border-bottom: 1px solid var(--bg-color);
}

.card-header h3 {
  font-size: 14px;
  font-weight: 600;
}

.card-icon {
  font-size: 16px;
}

/* Address */
.address-content {
  font-size: 13px;
  line-height: 1.5;
}

.address-user {
  margin-bottom: 3px;
}

.address-phone {
  margin-left: 10px;
  color: var(--text-color-lighter);
}

.address-detail {
  color: var(--text-color-light);
}

/* Order items */
.order-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 0;
  cursor: pointer;
}

.order-item + .order-item {
  border-top: 1px solid var(--bg-color);
}

.order-item:hover .item-name {
  color: var(--primary-color);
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
}

.item-quantity {
  font-size: 12px;
  color: var(--text-color-lighter);
}

/* Info rows */
.info-rows {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.info-row {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
}

.info-label {
  color: var(--text-color-lighter);
}

/* Sidebar card */
.sidebar-card {
  padding: 16px;
  position: sticky;
  top: calc(var(--header-height) + 16px);
}

.sidebar-card h3 {
  font-size: 15px;
  font-weight: 600;
  margin-bottom: 12px;
}

.order-no-text {
  font-size: 11px;
  word-break: break-all;
}

.price-breakdown {
  margin-top: 12px;
  padding-top: 10px;
  border-top: 1px solid var(--bg-color);
}

.price-row {
  display: flex;
  justify-content: space-between;
  padding: 5px 0;
  font-size: 13px;
}

.price-row.total {
  padding-top: 8px;
  margin-top: 6px;
  border-top: 1px solid var(--bg-color);
  font-size: 15px;
  font-weight: 600;
}

.total-price {
  font-size: 18px;
}

.discount {
  color: var(--success-color);
}

.sidebar-actions {
  margin-top: 14px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}
</style>
