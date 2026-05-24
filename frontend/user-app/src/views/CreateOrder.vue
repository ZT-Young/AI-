<template>
  <div class="create-order-page">
    <div class="container">
      <nav class="breadcrumb">
        <router-link to="/cart">购物车</router-link>
        <span class="separator">&rsaquo;</span>
        <span>确认订单</span>
      </nav>

      <h1 class="page-title">确认订单</h1>

      <div class="order-layout">
        <div class="order-main">
          <!-- Shipping Address -->
          <div class="section-card card" @click="$router.push('/address/list')" style="cursor: pointer">
            <div class="card-header">
              <span class="card-icon">&#128205;</span>
              <h3>收货地址</h3>
            </div>
            <div v-if="address" class="address-content">
              <div class="address-user">
                <strong>{{ address.receiverName }}</strong>
                <span class="address-phone">{{ address.receiverPhone }}</span>
              </div>
              <div class="address-detail">
                {{ address.province }}{{ address.city }}{{ address.district }}{{ address.detailAddress }}
              </div>
            </div>
            <div v-else class="no-address">
              <p>请选择收货地址</p>
            </div>
            <div class="change-hint">Change &rsaquo;</div>
          </div>

          <!-- Order Items -->
          <div class="section-card card">
            <div class="card-header">
              <span class="card-icon">&#128722;</span>
              <h3>商品清单</h3>
            </div>
            <div class="order-items">
              <div v-for="item in orderItems" :key="item.id" class="order-item">
                <img :src="item.image" :alt="item.name" class="item-image" />
                <div class="item-info">
                  <div class="item-name ellipsis-2">{{ item.name }}</div>
                  <div class="item-spec">{{ item.spec }}</div>
                </div>
                <div class="item-right">
                  <div class="item-price">&yen;{{ item.price }}</div>
                  <div class="item-quantity">x{{ item.quantity }}</div>
                </div>
              </div>
            </div>
          </div>

          <!-- Buyer Note -->
          <div class="section-card card">
            <div class="card-header">
              <span class="card-icon">&#128221;</span>
              <h3>订单备注</h3>
            </div>
            <textarea
              v-model="buyerNote"
              placeholder="Optional - please coordinate with merchant first"
              rows="3"
              class="note-textarea"
            ></textarea>
          </div>
        </div>

        <!-- Sidebar: Summary -->
        <aside class="order-sidebar">
          <div class="summary-card card">
            <h3>订单摘要</h3>
            <div class="summary-rows">
              <div class="summary-row">
                <span>小计</span>
                <span>&yen;{{ goodsAmount.toFixed(2) }}</span>
              </div>
              <div class="summary-row">
                <span>运费</span>
                <span :class="{ 'free-ship': freightAmount === 0 }">
                  {{ freightAmount > 0 ? `¥${freightAmount.toFixed(2)}` : 'Free' }}
                </span>
              </div>
              <div class="summary-divider"></div>
              <div class="summary-row total">
                <span>合计</span>
                <span class="price total-price">{{ totalAmount.toFixed(2) }}</span>
              </div>
            </div>
            <button
              class="btn btn-primary btn-lg submit-btn"
              :disabled="!address"
              @click="onSubmit"
            >
              提交订单
            </button>
          </div>
        </aside>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { orderApi, productApi, addressApi, cartApi } from '@/api'

const route = useRoute()
const router = useRouter()

const address = ref(null)
const orderItems = ref([])
const buyerNote = ref('')
const freightAmount = ref(0)

const goodsAmount = computed(() => {
  return orderItems.value.reduce((sum, item) => sum + item.price * item.quantity, 0)
})

const totalAmount = computed(() => goodsAmount.value + freightAmount.value)

const onSubmit = async () => {
  if (!address.value) {
    alert('请选择收货地址')
    return
  }
  if (orderItems.value.length === 0) {
    alert('没有商品信息')
    return
  }

  try {
    const res = await orderApi.create({
      addressId: address.value.id,
      items: orderItems.value.map(item => ({
        productId: item.productId,
        skuId: item.skuId,
        quantity: item.quantity
      })),
      buyerNote: buyerNote.value,
      payType: 1
    })
    alert('下单成功！')
    router.replace(`/order/${res.id}`)
  } catch (e) {
    alert(e.message || '下单失败')
    console.error(e)
  }
}

onMounted(async () => {
  const { productId, skuId, quantity, cartIds } = route.query

  // From "buy now" - single product
  if (productId) {
    try {
      const product = await productApi.getDetail(productId)
      const sku = product.skus?.find(s => s.id == skuId) || {}
      orderItems.value = [{
        id: skuId,
        productId,
        skuId,
        name: product.name,
        image: product.mainImage,
        spec: Object.values(sku.specs || {}).join(', '),
        price: sku.price || product.price,
        quantity: parseInt(quantity) || 1
      }]
    } catch (e) {
      console.error(e)
    }
  }

  // From cart checkout - multiple items
  if (cartIds) {
    try {
      const cartList = await cartApi.getList()
      const selectedIds = cartIds.split(',').map(Number)
      const selectedItems = cartList.filter(item => selectedIds.includes(item.id))
      orderItems.value = selectedItems.map(item => ({
        id: item.id,
        productId: item.productId,
        skuId: item.skuId,
        name: item.productName,
        image: item.productImage,
        spec: item.skuSpecs || '',
        price: item.price,
        quantity: item.quantity
      }))
    } catch (e) {
      console.error(e)
    }
  }

  // Load default address
  try {
    const addresses = await addressApi.getList()
    address.value = addresses?.find(a => a.isDefault === true || a.isDefault === 1) || addresses?.[0]
  } catch (e) {
    console.error(e)
  }

  // Shipping
  freightAmount.value = goodsAmount.value >= 99 ? 0 : 10
})
</script>

<style scoped>
.create-order-page {
  padding: 16px 0 32px;
}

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

.page-title {
  font-size: 22px;
  font-weight: 700;
  margin-bottom: 16px;
}

.order-layout {
  display: flex;
  gap: 16px;
}

.order-main {
  flex: 1;
  min-width: 0;
}

.order-sidebar {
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

.no-address {
  color: var(--text-color-lighter);
}

.change-hint {
  margin-top: 8px;
  font-size: 12px;
  color: var(--text-color-lighter);
  text-align: right;
}

/* Order items */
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
}

.item-quantity {
  font-size: 12px;
  color: var(--text-color-lighter);
}

/* Note */
.note-textarea {
  width: 100%;
  resize: vertical;
  min-height: 60px;
  padding: 10px;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-sm);
  font-size: 13px;
  font-family: inherit;
}

.note-textarea:focus {
  border-color: var(--primary-color);
  outline: none;
}

/* Summary */
.summary-card {
  padding: 16px;
  position: sticky;
  top: calc(var(--header-height) + 16px);
}

.summary-card h3 {
  font-size: 15px;
  font-weight: 600;
  margin-bottom: 12px;
}

.summary-rows {
  margin-bottom: 14px;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  padding: 6px 0;
  font-size: 13px;
}

.free-ship {
  color: var(--success-color);
  font-weight: 500;
}

.summary-divider {
  height: 1px;
  background: var(--bg-color);
  margin: 6px 0;
}

.summary-row.total {
  font-size: 15px;
  font-weight: 600;
  padding-top: 8px;
}

.total-price {
  font-size: 20px;
}

.submit-btn {
  width: 100%;
}

.submit-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
</style>
