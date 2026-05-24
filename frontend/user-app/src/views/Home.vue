<template>
  <div class="home-page">
    <!-- Hero Banner -->
    <section class="hero-banner">
      <div class="container">
        <div class="banner-slides">
          <router-link
            v-for="banner in banners"
            :key="banner.id"
            :to="banner.link"
            class="banner-slide"
            :style="{ background: banner.bg }"
          >
            <div class="banner-content">
              <h2>{{ banner.title }}</h2>
              <p>{{ banner.subtitle }}</p>
              <span class="btn btn-white">立即选购</span>
            </div>
          </router-link>
        </div>
      </div>
    </section>

    <!-- Category Section -->
    <section class="category-section">
      <div class="container">
        <div class="section-header">
          <h2 class="section-title">商品分类</h2>
          <router-link to="/category" class="section-link">查看全部 &rarr;</router-link>
        </div>
        <div class="category-grid">
          <router-link v-for="category in categories" :key="category.id" :to="`/category?id=${category.id}`" class="category-card">
            <div class="category-icon" :style="{ background: category.color }"><span v-html="category.emoji"></span></div>
            <span class="category-name">{{ category.name }}</span>
          </router-link>
        </div>
      </div>
    </section>

    <!-- Hot Products Section -->
    <section class="products-section">
      <div class="container">
        <div class="section-header">
          <h2 class="section-title">热销商品</h2>
          <router-link to="/category" class="section-link">查看全部 &rarr;</router-link>
        </div>
        <div class="product-grid">
          <router-link v-for="product in hotProducts" :key="product.id" :to="`/product/${product.id}`" class="product-card">
            <div class="product-image-wrap">
              <img :src="product.mainImage" :alt="product.name" class="product-image" />
              <span class="product-badge" v-if="product.isHot">HOT</span>
            </div>
            <div class="product-info">
              <h3 class="product-name ellipsis-2">{{ product.name }}</h3>
              <div class="product-bottom">
                <span class="product-price price">{{ product.price }}</span>
                <span class="product-sales">已售{{ product.sales }}件</span>
              </div>
            </div>
          </router-link>
        </div>
        <div class="empty-state" v-if="hotProducts.length === 0 && !loading">
          <p>暂无商品</p>
        </div>
        <div class="loading-state" v-if="loading">
          <p>加载中...</p>
        </div>
      </div>
    </section>

    <!-- Features Section -->
    <section class="features-section">
      <div class="container">
        <div class="features-grid">
          <div class="feature-card">
            <div class="feature-icon">&#128666;</div>
            <h4>免费配送</h4>
            <p>满99元免运费</p>
          </div>
          <div class="feature-card">
            <div class="feature-icon">&#128274;</div>
            <h4>安全支付</h4>
            <p>100%安全结账</p>
          </div>
          <div class="feature-card">
            <div class="feature-icon">&#128260;</div>
            <h4>轻松退换</h4>
            <p>30天无忧退换</p>
          </div>
          <div class="feature-card">
            <div class="feature-icon">&#129302;</div>
            <h4>AI客服</h4>
            <p>7x24小时智能服务</p>
          </div>
          <div class="feature-card" @click="handleMerchantJoin">
            <div class="feature-icon">&#127970;</div>
            <h4>商家入驻</h4>
            <p>立即加入我们</p>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { productApi } from '@/api'

const router = useRouter()
const hotProducts = ref([])
const loading = ref(true)

const handleMerchantJoin = () => {
  alert('商家入驻功能即将上线，敬请期待！')
}

const banners = ref([
  { id: 1, title: '春季新品上市', subtitle: '精选潮流好物，低至7折优惠', bg: 'linear-gradient(135deg, #ff6b35, #ff8c42)', link: '/category?id=1' },
  { id: 2, title: '数码尖货', subtitle: '正品保障，品质之选', bg: 'linear-gradient(135deg, #4ecdc4, #44a08d)', link: '/category?id=2' }
])

const categories = ref([
  { id: 1, name: '服装', emoji: '&#128085;', color: '#fff3ee' },
  { id: 2, name: '数码', emoji: '&#128241;', color: '#e8f4fd' },
  { id: 3, name: '美妆', emoji: '&#128132;', color: '#fce4ec' },
  { id: 4, name: '食品', emoji: '&#127836;', color: '#fff8e1' },
  { id: 5, name: '家居', emoji: '&#127968;', color: '#e8f5e9' }
])

onMounted(async () => {
  try {
    const res = await productApi.getList({ isHot: 1, pageNum: 1, pageSize: 8 })
    hotProducts.value = res.list || []
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.hero-banner { padding: 16px 0 0; }
.banner-slides { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
.banner-slide { border-radius: var(--radius-lg); padding: 32px 32px; color: white; min-height: 160px; display: flex; align-items: center; text-decoration: none; }
.banner-content h2 { font-size: 24px; font-weight: 700; margin-bottom: 8px; }
.banner-content p { font-size: 14px; opacity: 0.9; margin-bottom: 16px; }
.btn-white { background: white; color: var(--primary-color); font-weight: 600; }
.btn-white:hover { background: #f0f0f0; }
.category-section { padding: 24px 0 0; }
.section-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.section-title { font-size: 20px; font-weight: 700; color: var(--text-color); }
.section-link { color: var(--primary-color); font-weight: 500; text-decoration: none; font-size: 13px; }
.section-link:hover { text-decoration: underline; }
.category-grid { display: grid; grid-template-columns: repeat(5, 1fr); gap: 12px; }
.category-card { background: var(--white); border-radius: var(--radius-md); padding: 20px 12px; text-align: center; text-decoration: none; color: var(--text-color); transition: all 0.2s; box-shadow: var(--shadow-sm); display: flex; flex-direction: column; align-items: center; gap: 8px; }
.category-card:hover { transform: translateY(-3px); box-shadow: var(--shadow-md); }
.category-icon { width: 52px; height: 52px; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 24px; }
.category-name { font-weight: 600; font-size: 14px; }
.products-section { padding: 24px 0; }
.product-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; }
.product-card { background: var(--white); border-radius: var(--radius-md); overflow: hidden; text-decoration: none; color: var(--text-color); transition: all 0.2s; box-shadow: var(--shadow-sm); }
.product-card:hover { transform: translateY(-3px); box-shadow: var(--shadow-md); }
.product-image-wrap { position: relative; padding-top: 100%; overflow: hidden; background: #f5f5f5; }
.product-image { position: absolute; top: 0; left: 0; width: 100%; height: 100%; object-fit: cover; transition: transform 0.3s; }
.product-card:hover .product-image { transform: scale(1.05); }
.product-badge { position: absolute; top: 8px; left: 8px; background: var(--danger-color); color: white; padding: 2px 8px; border-radius: 10px; font-size: 11px; font-weight: 600; }
.product-info { padding: 12px; }
.product-name { font-size: 13px; font-weight: 500; line-height: 1.4; margin-bottom: 6px; height: 36px; }
.product-bottom { display: flex; justify-content: space-between; align-items: center; }
.product-sales { font-size: 11px; color: var(--text-color-lighter); }
.empty-state, .loading-state { text-align: center; padding: 40px 0; color: var(--text-color-lighter); font-size: 14px; }
.features-section { padding: 0 0 16px; }
.features-grid { display: grid; grid-template-columns: repeat(5, 1fr); gap: 8px; }
.feature-card { background: var(--white); border-radius: var(--radius-sm); padding: 12px 8px; text-align: center; box-shadow: var(--shadow-sm); transition: all 0.2s; cursor: pointer; }
.feature-card:hover { transform: translateY(-1px); box-shadow: var(--shadow-md); }
.feature-icon { font-size: 22px; margin-bottom: 4px; }
.feature-card h4 { font-size: 12px; font-weight: 600; margin-bottom: 2px; }
.feature-card p { font-size: 10px; color: var(--text-color-lighter); margin: 0; }
</style>
