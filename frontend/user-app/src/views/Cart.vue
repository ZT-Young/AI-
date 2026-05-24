<template>
  <div class="cart-page">
    <div class="container">
      <h1 class="page-title">购物车</h1>

      <!-- Cart with items -->
      <div v-if="cartList.length" class="cart-layout">
        <div class="cart-main">
          <!-- Select All -->
          <div class="cart-toolbar card">
            <label class="checkbox-label">
              <input type="checkbox" :checked="allChecked" @change="toggleAll" />
              <span>全选 ({{ cartList.length }}件商品)</span>
            </label>
            <button class="btn btn-sm btn-outline" @click="deleteSelected" :disabled="checkedIds.length === 0">
              删除选中
            </button>
          </div>

          <!-- Cart items -->
          <div class="cart-items">
            <div v-for="item in cartList" :key="item.id" class="cart-item card">
              <label class="checkbox-label item-check">
                <input type="checkbox" :value="item.id" v-model="checkedIds" />
              </label>
              <router-link :to="`/product/${item.productId}`" class="item-image-link">
                <img :src="item.productImage" :alt="item.productName" class="item-image" />
              </router-link>
              <div class="item-info">
                <router-link :to="`/product/${item.productId}`" class="item-name ellipsis-2">
                  {{ item.productName }}
                </router-link>
                <div class="item-spec">{{ item.skuSpecs }}</div>
                <div class="item-bottom">
                  <span class="item-price price">{{ item.price }}</span>
                  <div class="quantity-control">
                    <button class="qty-btn" @click="changeQty(item, -1)" :disabled="item.quantity <= 1">-</button>
                    <input type="number" :value="item.quantity" class="qty-input" readonly />
                    <button class="qty-btn" @click="changeQty(item, 1)" :disabled="item.quantity >= item.stock">+</button>
                  </div>
                  <button class="btn-delete" @click="deleteItem(item.id)">&#128465;</button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- Sidebar summary -->
        <aside class="cart-sidebar">
          <div class="summary-card card">
            <h3 class="summary-title">订单摘要</h3>
            <div class="summary-row">
              <span>商品 ({{ totalQuantity }}件)</span>
              <span>{{ totalPrice.toFixed(2) }}</span>
            </div>
            <div class="summary-row">
              <span>运费</span>
              <span class="free-shipping">免运费</span>
            </div>
            <div class="summary-divider"></div>
            <div class="summary-row summary-total">
              <span>合计</span>
              <span class="price total-price">{{ totalPrice.toFixed(2) }}</span>
            </div>
            <button
              class="btn btn-primary btn-lg checkout-btn"
              :disabled="checkedIds.length === 0"
              @click="goCheckout"
            >
              去结算
            </button>
          </div>
        </aside>
      </div>

      <!-- Empty cart -->
      <div v-else class="empty-cart card">
        <div class="empty-icon">&#128722;</div>
        <h2>购物车是空的</h2>
        <p>去看看精选好物吧</p>
        <router-link to="/home" class="btn btn-primary">继续购物</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { cartApi } from '@/api'

const router = useRouter()
const cartList = ref([])
const checkedIds = ref([])

const allChecked = computed({
  get: () => checkedIds.value.length === cartList.value.length && cartList.value.length > 0,
  set: () => {}
})

const totalQuantity = computed(() => {
  return cartList.value
    .filter(item => checkedIds.value.includes(item.id))
    .reduce((sum, item) => sum + item.quantity, 0)
})

const totalPrice = computed(() => {
  return cartList.value
    .filter(item => checkedIds.value.includes(item.id))
    .reduce((sum, item) => sum + item.price * item.quantity, 0)
})

const toggleAll = () => {
  if (allChecked.value) {
    checkedIds.value = []
  } else {
    checkedIds.value = cartList.value.map(item => item.id)
  }
}

const fetchCartList = async () => {
  try {
    const res = await cartApi.getList()
    cartList.value = res || []
    checkedIds.value = cartList.value.map(item => item.id)
  } catch (e) {
    console.error(e)
  }
}

const changeQty = async (item, delta) => {
  const newQty = item.quantity + delta
  if (newQty < 1 || newQty > item.stock) return
  item.quantity = newQty
  try {
    await cartApi.updateQuantity(item.id, item.quantity)
  } catch (e) {
    console.error(e)
  }
}

const deleteItem = async (id) => {
  if (!confirm('确定要从购物车中移除该商品吗？')) return
  try {
    await cartApi.delete([id])
    fetchCartList()
  } catch (e) {
    console.error(e)
  }
}

const deleteSelected = async () => {
  if (!confirm(`确定要删除选中的 ${checkedIds.value.length} 件商品吗？`)) return
  try {
    await cartApi.delete(checkedIds.value)
    fetchCartList()
  } catch (e) {
    console.error(e)
  }
}

const goCheckout = () => {
  if (checkedIds.value.length === 0) return
  router.push({
    path: '/order/create',
    query: { cartIds: checkedIds.value.join(',') }
  })
}

onMounted(() => {
  fetchCartList()
})
</script>

<style scoped>
.cart-page {
  padding: 16px 0 32px;
}

.page-title {
  font-size: 22px;
  font-weight: 700;
  margin-bottom: 16px;
}

.cart-layout {
  display: flex;
  gap: 16px;
}

.cart-main {
  flex: 1;
  min-width: 0;
}

/* Toolbar */
.cart-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 16px;
  margin-bottom: 10px;
}

.checkbox-label {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-size: 13px;
  user-select: none;
}

.checkbox-label input[type="checkbox"] {
  width: 16px;
  height: 16px;
  accent-color: var(--primary-color);
  cursor: pointer;
}

/* Cart items */
.cart-item {
  display: flex;
  align-items: center;
  padding: 14px;
  margin-bottom: 10px;
  gap: 12px;
}

.item-check {
  flex-shrink: 0;
}

.item-image-link {
  flex-shrink: 0;
}

.item-image {
  width: 80px;
  height: 80px;
  border-radius: var(--radius-sm);
  object-fit: cover;
}

.item-info {
  flex: 1;
  min-width: 0;
}

.item-name {
  font-size: 14px;
  font-weight: 500;
  line-height: 1.3;
  margin-bottom: 4px;
  display: block;
  text-decoration: none;
  color: var(--text-color);
}

.item-name:hover {
  color: var(--primary-color);
}

.item-spec {
  font-size: 12px;
  color: var(--text-color-lighter);
  margin-bottom: 8px;
}

.item-bottom {
  display: flex;
  align-items: center;
  gap: 16px;
}

.item-price {
  font-size: 17px;
  font-weight: 600;
}

.quantity-control {
  display: flex;
  align-items: center;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-sm);
  overflow: hidden;
}

.qty-btn {
  width: 32px;
  height: 32px;
  border: none;
  background: var(--bg-color);
  font-size: 16px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background 0.2s;
}

.qty-btn:hover:not(:disabled) {
  background: #e8e8e8;
}

.qty-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.qty-input {
  width: 44px;
  height: 32px;
  text-align: center;
  border: none;
  border-left: 1px solid var(--border-color);
  border-right: 1px solid var(--border-color);
  font-size: 13px;
  font-weight: 500;
  background: white;
  -moz-appearance: textfield;
}

.qty-input::-webkit-outer-spin-button,
.qty-input::-webkit-inner-spin-button {
  -webkit-appearance: none;
}

.btn-delete {
  background: none;
  border: none;
  font-size: 16px;
  cursor: pointer;
  padding: 6px;
  border-radius: var(--radius-sm);
  transition: all 0.2s;
  color: var(--text-color-lighter);
}

.btn-delete:hover {
  background: #fff0f0;
  color: var(--danger-color);
}

/* Sidebar */
.cart-sidebar {
  width: 280px;
  flex-shrink: 0;
}

.summary-card {
  padding: 18px;
  position: sticky;
  top: calc(var(--header-height) + 16px);
}

.summary-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 14px;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  padding: 6px 0;
  font-size: 13px;
}

.free-shipping {
  color: var(--success-color);
  font-weight: 500;
}

.summary-divider {
  height: 1px;
  background: var(--border-color);
  margin: 8px 0;
}

.summary-total {
  font-size: 16px;
  font-weight: 700;
}

.total-price {
  font-size: 20px;
}

.checkout-btn {
  width: 100%;
  margin-top: 14px;
}

/* Empty cart */
.empty-cart {
  text-align: center;
  padding: 60px 32px;
}

.empty-icon {
  font-size: 52px;
  margin-bottom: 16px;
}

.empty-cart h2 {
  font-size: 20px;
  margin-bottom: 6px;
}

.empty-cart p {
  color: var(--text-color-lighter);
  margin-bottom: 20px;
}
</style>
