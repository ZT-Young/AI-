<template>
  <div class="product-detail-page">
    <div class="container">
      <div class="product-layout">
        <!-- Left: Image gallery -->
        <div class="product-gallery">
          <div class="main-image-wrap">
            <img :src="currentImage" :alt="product.name" class="main-image" />
            <span class="product-badge" v-if="product.isHot">HOT</span>
          </div>
          <div class="thumb-list" v-if="product.images && product.images.length > 1">
            <img
              v-for="(img, idx) in product.images"
              :key="idx"
              :src="img"
              :class="['thumb-item', { active: currentImage === img }]"
              @click="currentImage = img"
              alt=""
            />
          </div>
        </div>

        <!-- Right: Product info -->
        <div class="product-info-panel">
          <h1 class="product-title">{{ product.name }}</h1>
          <p class="product-subtitle" v-if="product.subtitle">{{ product.subtitle }}</p>

          <div class="price-block">
            <span class="current-price price">{{ product.price }}</span>
            <span class="original-price" v-if="product.marketPrice">&yen;{{ product.marketPrice }}</span>
          </div>

          <div class="meta-row">
            <span>★★★★★ {{ product.sales || 0 }}+ 人已购买</span>
            <span>库存 {{ product.stock || 0 }} {{ product.unit || '件' }}</span>
          </div>

          <div class="delivery-card">
            <div>
              <strong>配送至 深圳</strong>
              <span>预计明日达，满 99 元免运费</span>
            </div>
            <router-link to="/customer-service">咨询 AI 客服</router-link>
          </div>

          <div class="spec-section" v-if="Object.keys(specMap).length">
            <h4 class="spec-label">选择规格</h4>
            <div class="spec-group" v-for="(values, name) in specMap" :key="name">
              <div class="spec-group-name">{{ name }}</div>
              <div class="spec-values">
                <button
                  v-for="value in values"
                  :key="value"
                  :class="['spec-btn', { active: selectedSpecs[name] === value }]"
                  @click="selectSpec(name, value)"
                >
                  {{ value }}
                </button>
              </div>
            </div>
          </div>

          <div class="quantity-section">
            <span class="spec-label">数量</span>
            <div class="quantity-control">
              <button class="qty-btn" @click="quantity > 1 && quantity--" :disabled="quantity <= 1">-</button>
              <input type="number" v-model.number="quantity" class="qty-input" min="1" :max="currentSku.stock || product.stock || 999" />
              <button class="qty-btn" @click="quantity++" :disabled="quantity >= (currentSku.stock || product.stock || 999)">+</button>
            </div>
          </div>

          <div class="action-buttons">
            <button class="btn btn-primary btn-lg" @click="addToCart">加入购物车</button>
            <button class="btn btn-danger btn-lg" @click="buyNow">立即购买</button>
            <router-link
              :to="{ path: '/customer-service', query: { merchantId: product.merchantId, source: 'product' } }"
              class="btn btn-outline btn-lg"
            >
              AI客服咨询
            </router-link>
          </div>

          <div class="assurance-grid">
            <span>正品保障</span>
            <span>7天无理由</span>
            <span>极速退款</span>
            <span>售后可追踪</span>
          </div>
        </div>
      </div>

      <div class="detail-layout">
        <aside class="shop-card card">
          <h3>{{ product.shopName || 'AI精选店铺' }}</h3>
          <p>店铺已完成资质审核，支持 AI 客服、订单追踪与售后处理。</p>
          <div class="shop-metrics">
            <div><strong>4.9</strong><span>综合评分</span></div>
            <div><strong>98%</strong><span>好评率</span></div>
            <div><strong>24h</strong><span>客服在线</span></div>
          </div>
          <router-link
            :to="{ path: '/customer-service', query: { merchantId: product.merchantId, source: 'shop' } }"
            class="btn btn-outline shop-btn"
          >
            联系店铺
          </router-link>
        </aside>

        <div class="detail-section card">
          <h2 class="detail-title">商品详情</h2>
          <div class="detail-content" v-html="product.detail"></div>
          <div class="detail-placeholder" v-if="!product.detail">
            <p>暂无详细描述，建议联系 AI 客服获取更多参数和购买建议。</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { productApi, cartApi } from '@/api'

const route = useRoute()
const router = useRouter()
const productId = route.params.id

const product = ref({})
const skus = ref([])
const selectedSpecs = ref({})
const quantity = ref(1)
const currentImage = ref('')

const isLoggedIn = () => {
  return !!localStorage.getItem('token')
}

const requireLogin = () => {
  if (!isLoggedIn()) {
    if (confirm('请先登录，是否前往登录页面？')) {
      router.push({ name: 'Login', query: { redirect: route.fullPath } })
    }
    return false
  }
  return true
}

const parseSpecs = (specs) => {
  if (!specs) return {}
  if (typeof specs === 'string') {
    try { return JSON.parse(specs) } catch { return {} }
  }
  return specs
}

const specMap = computed(() => {
  const map = {}
  skus.value.forEach(sku => {
    const specs = parseSpecs(sku.specs)
    Object.entries(specs).forEach(([key, value]) => {
      if (!map[key]) map[key] = new Set()
      map[key].add(value)
    })
  })
  Object.keys(map).forEach(key => {
    map[key] = Array.from(map[key])
  })
  return map
})

const currentSku = computed(() => {
  if (Object.keys(selectedSpecs.value).length === 0) return {}
  return skus.value.find(sku => {
    const specs = parseSpecs(sku.specs)
    if (!specs || Object.keys(specs).length === 0) return false
    return Object.entries(selectedSpecs.value).every(([key, value]) => specs[key] === value)
  }) || {}
})

const selectSpec = (name, value) => {
  selectedSpecs.value = { ...selectedSpecs.value, [name]: value }
}

const addToCart = async () => {
  if (!requireLogin()) return
  if (Object.keys(specMap.value).length > 0 && !currentSku.value.id) {
    alert('请选择所有规格')
    return
  }
  try {
    await cartApi.add({
      productId: product.value.id,
      skuId: currentSku.value.id || 0,
      quantity: quantity.value
    })
    alert('已加入购物车')
  } catch (e) {
    console.error(e)
  }
}

const buyNow = () => {
  if (!requireLogin()) return
  if (Object.keys(specMap.value).length > 0 && !currentSku.value.id) {
    alert('请选择所有规格')
    return
  }
  router.push({
    path: '/order/create',
    query: {
      productId: product.value.id,
      skuId: currentSku.value.id || 0,
      quantity: quantity.value
    }
  })
}

onMounted(async () => {
  try {
    const res = await productApi.getDetail(productId)
    product.value = res
    skus.value = res.skus || []
    product.value.images = res.images || [res.mainImage]
    currentImage.value = product.value.images[0] || ''
  } catch (e) {
    console.error(e)
  }
})
</script>

<style scoped>
.product-detail-page {
  padding: 16px 0 32px;
}

/* Layout */
.product-layout {
  display: flex;
  gap: 32px;
  margin-bottom: 24px;
  padding: 24px;
  background: white;
  border-radius: 18px;
  box-shadow: var(--shadow-sm);
}

/* Gallery */
.product-gallery {
  width: 420px;
  flex-shrink: 0;
}

.main-image-wrap {
  position: relative;
  width: 100%;
  aspect-ratio: 1;
  border-radius: var(--radius-md);
  overflow: hidden;
  background: #f9f9f9;
  margin-bottom: 8px;
}

.main-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-badge {
  position: absolute;
  top: 12px;
  left: 12px;
  background: var(--danger-color);
  color: white;
  padding: 4px 10px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 600;
}

.thumb-list {
  display: flex;
  gap: 8px;
  overflow-x: auto;
}

.thumb-item {
  width: 64px;
  height: 64px;
  border-radius: var(--radius-sm);
  object-fit: cover;
  cursor: pointer;
  border: 2px solid transparent;
  transition: border-color 0.2s;
  flex-shrink: 0;
}

.thumb-item.active,
.thumb-item:hover {
  border-color: var(--primary-color);
}

/* Info panel */
.product-info-panel {
  flex: 1;
}

.product-title {
  font-size: 20px;
  font-weight: 700;
  line-height: 1.4;
  margin-bottom: 6px;
}

.product-subtitle {
  color: var(--text-color-light);
  font-size: 14px;
  margin-bottom: 12px;
}

.price-block {
  background: var(--primary-light);
  padding: 12px 16px;
  border-radius: var(--radius-md);
  margin-bottom: 16px;
}

.current-price {
  font-size: 28px;
  font-weight: 700;
}

.original-price {
  font-size: 14px;
  color: var(--text-color-lighter);
  text-decoration: line-through;
  margin-left: 10px;
}

.meta-row {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  font-size: 13px;
  color: var(--text-color-lighter);
  margin-bottom: 16px;
}

.delivery-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 14px;
  margin-bottom: 16px;
  border: 1px solid #fed7aa;
  border-radius: var(--radius-md);
  background: #fff7ed;
}

.delivery-card strong,
.delivery-card span {
  display: block;
}

.delivery-card strong {
  margin-bottom: 4px;
  color: #9a3412;
}

.delivery-card span {
  color: var(--text-color-light);
  font-size: 12px;
}

.delivery-card a {
  color: var(--primary-color);
  font-weight: 700;
  white-space: nowrap;
}

/* Spec section */
.spec-section {
  margin-bottom: 16px;
}

.spec-label {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 8px;
}

.spec-group {
  margin-bottom: 12px;
}

.spec-group-name {
  font-size: 13px;
  color: var(--text-color-light);
  margin-bottom: 6px;
}

.spec-values {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.spec-btn {
  padding: 6px 16px;
  border: 1px solid var(--border-color);
  border-radius: 16px;
  background: white;
  cursor: pointer;
  font-size: 13px;
  transition: all 0.2s;
}

.spec-btn:hover {
  border-color: var(--primary-color);
  color: var(--primary-color);
}

.spec-btn.active {
  border-color: var(--primary-color);
  background: var(--primary-light);
  color: var(--primary-color);
  font-weight: 500;
}

/* Quantity */
.quantity-section {
  margin-bottom: 20px;
}

.quantity-control {
  display: inline-flex;
  align-items: center;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-sm);
  overflow: hidden;
  margin-top: 6px;
}

.qty-btn {
  width: 36px;
  height: 36px;
  border: none;
  background: var(--bg-color);
  font-size: 16px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
}

.qty-btn:hover:not(:disabled) {
  background: #e8e8e8;
}

.qty-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.qty-input {
  width: 50px;
  height: 36px;
  text-align: center;
  border: none;
  border-left: 1px solid var(--border-color);
  border-right: 1px solid var(--border-color);
  font-size: 14px;
  font-weight: 500;
  background: white;
  -moz-appearance: textfield;
}

.qty-input::-webkit-outer-spin-button,
.qty-input::-webkit-inner-spin-button {
  -webkit-appearance: none;
}

/* Actions */
.action-buttons {
  display: flex;
  gap: 10px;
  margin-bottom: 14px;
}

.action-buttons .btn {
  flex: 1;
}

.assurance-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 8px;
}

.assurance-grid span {
  padding: 8px 6px;
  border-radius: 10px;
  background: #f8fafc;
  color: #047857;
  text-align: center;
  font-size: 12px;
  font-weight: 700;
}

.detail-layout {
  display: grid;
  grid-template-columns: 260px minmax(0, 1fr);
  gap: 18px;
  align-items: start;
}

.shop-card {
  padding: 18px;
  position: sticky;
  top: 124px;
}

.shop-card h3 {
  font-size: 18px;
  margin-bottom: 8px;
}

.shop-card p {
  color: var(--text-color-light);
  line-height: 1.6;
  margin-bottom: 14px;
}

.shop-metrics {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
  margin-bottom: 14px;
}

.shop-metrics div {
  padding: 10px 6px;
  border-radius: 10px;
  background: #f8fafc;
  text-align: center;
}

.shop-metrics strong,
.shop-metrics span {
  display: block;
}

.shop-metrics strong {
  color: var(--primary-color);
  font-size: 16px;
}

.shop-metrics span {
  color: var(--text-color-lighter);
  font-size: 11px;
}

.shop-btn {
  width: 100%;
}

/* Detail section */
.detail-section {
  padding: 20px;
}

.detail-title {
  font-size: 18px;
  font-weight: 600;
  text-align: center;
  margin-bottom: 24px;
}

.detail-content {
  font-size: 15px;
  line-height: 1.8;
}

.detail-content :deep(img) {
  max-width: 100%;
  border-radius: var(--radius-sm);
}

.detail-placeholder {
  text-align: center;
  padding: 60px 0;
  color: var(--text-color-lighter);
}

@media (max-width: 900px) {
  .product-layout,
  .detail-layout {
    display: block;
  }

  .product-gallery {
    width: 100%;
    margin-bottom: 18px;
  }

  .shop-card {
    position: static;
    margin-bottom: 18px;
  }

  .assurance-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
