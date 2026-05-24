<template>
  <div class="home-page">
    <div class="container">
      <section class="marketplace-hero">
        <aside class="hero-categories">
          <div class="panel-title">全部商品分类</div>
          <router-link
            v-for="category in categories"
            :key="category.id"
            :to="`/category?id=${category.id}`"
            class="category-row"
          >
            <span class="category-emoji" v-html="category.emoji"></span>
            <span>{{ category.name }}</span>
            <small>{{ category.desc }}</small>
          </router-link>
        </aside>

        <div class="hero-main">
          <div class="hero-content-row">
            <div class="hero-copy">
              <span class="hero-kicker">AI Powered Marketplace</span>
              <h1>智能推荐，让好商品更快到手</h1>
              <p>精选数码、服饰、生鲜与家居好物，结合 AI 客服、订单追踪与售后知识库，打造更省心的购物体验。</p>
              <div class="hero-actions">
                <button class="btn btn-primary btn-lg" @click="openSearch('手机')">搜索爆款</button>
                <router-link to="/category" class="btn btn-glass btn-lg">浏览分类</router-link>
              </div>
            </div>

            <div class="hero-feature-card" v-if="featuredHeroProduct">
              <span class="feature-label">今日主推</span>
              <img :src="featuredHeroProduct.mainImage" :alt="featuredHeroProduct.name" />
              <strong class="ellipsis-2">{{ featuredHeroProduct.name }}</strong>
              <div class="feature-price-row">
                <span class="price">{{ featuredHeroProduct.price }}</span>
                <router-link :to="`/product/${featuredHeroProduct.id}`">查看</router-link>
              </div>
            </div>
          </div>

          <div class="hero-stats">
            <div v-for="stat in heroStats" :key="stat.label" class="stat-card">
              <strong>{{ stat.value }}</strong>
              <span>{{ stat.label }}</span>
            </div>
          </div>
        </div>

        <aside class="ai-panel">
          <div class="ai-orb">&#129302;</div>
          <h3>AI 购物助手</h3>
          <p>告诉我你的预算、用途和偏好，我帮你筛选商品、解释参数、对比规格。</p>
          <div class="prompt-list">
            <button v-for="prompt in aiPrompts" :key="prompt" @click="openSearch(prompt)">
              {{ prompt }}
            </button>
          </div>
          <router-link to="/customer-service" class="ai-link">进入在线客服</router-link>
        </aside>
      </section>

      <section class="service-strip">
        <div v-for="service in services" :key="service.title" class="service-card">
          <span>{{ service.icon }}</span>
          <div>
            <strong>{{ service.title }}</strong>
            <p>{{ service.desc }}</p>
          </div>
        </div>
      </section>

      <section class="storefront-grid">
        <div v-for="card in storefrontCards" :key="card.title" class="storefront-card">
          <h2>{{ card.title }}</h2>
          <div class="tile-grid">
            <router-link
              v-for="item in card.items"
              :key="item.id"
              :to="`/product/${item.id}`"
              class="mini-tile"
            >
              <img :src="item.mainImage" :alt="item.name" />
              <span class="ellipsis">{{ item.shortName || item.name }}</span>
            </router-link>
          </div>
          <router-link :to="card.link" class="card-shop-link">{{ card.action }}</router-link>
        </div>
      </section>

      <section class="section-block">
        <div class="section-heading">
          <div>
            <span class="section-eyebrow">Today Deals</span>
            <h2>今日值得买</h2>
          </div>
          <router-link to="/category" class="section-more">更多优惠 &rarr;</router-link>
        </div>
        <div v-if="loading" class="loading-state">加载中...</div>
        <div v-else class="deal-scroller">
          <router-link
            v-for="product in dealProducts"
            :key="product.id"
            :to="`/product/${product.id}`"
            class="deal-card"
          >
            <img :src="product.mainImage" :alt="product.name" />
            <div class="deal-info">
              <span class="deal-tag">省 {{ discountPercent(product) }}%</span>
              <strong class="ellipsis-2">{{ product.name }}</strong>
              <div>
                <span class="price">{{ product.price }}</span>
                <small v-if="product.marketPrice">&yen;{{ product.marketPrice }}</small>
              </div>
            </div>
          </router-link>
        </div>
      </section>

      <section class="shopping-layout">
        <div class="main-products">
          <div class="section-heading">
            <div>
              <span class="section-eyebrow">Best Sellers</span>
              <h2>热销排行榜</h2>
            </div>
            <router-link to="/search?keyword=Pro" class="section-more">查看更多 &rarr;</router-link>
          </div>
          <div v-if="loading" class="loading-state">加载中...</div>
          <div v-else class="product-grid">
            <router-link
              v-for="product in hotProducts"
              :key="product.id"
              :to="`/product/${product.id}`"
              class="product-card"
            >
              <div class="product-image-wrap">
                <img :src="product.mainImage" :alt="product.name" class="product-image" />
                <span v-if="product.isHot" class="product-badge">热销</span>
              </div>
              <div class="product-info">
                <div class="shop-name">{{ product.shopName || 'AI精选店铺' }}</div>
                <h3 class="product-name ellipsis-2">{{ product.name }}</h3>
                <p class="product-subtitle ellipsis">{{ product.subtitle }}</p>
                <div class="product-rating">
                  <span>★★★★★</span>
                  <small>{{ product.sales || 0 }}+ 已售</small>
                </div>
                <div class="product-bottom">
                  <span class="product-price price">{{ product.price }}</span>
                  <span class="delivery-label">次日达</span>
                </div>
              </div>
            </router-link>
          </div>
        </div>

        <aside class="side-rail">
          <div class="rail-card dark">
            <span>AI Match</span>
            <h3>智能搭配清单</h3>
            <p>手机、耳机、电脑配件自动成套推荐。</p>
            <button @click="openSearch('耳机')">生成清单</button>
          </div>
          <div class="rail-card">
            <h3>热门搜索</h3>
            <div class="keyword-cloud">
              <button v-for="keyword in hotKeywords" :key="keyword" @click="openSearch(keyword)">
                {{ keyword }}
              </button>
            </div>
          </div>
          <div class="rail-card">
            <h3>平台保障</h3>
            <ul>
              <li>官方正品与商家资质审核</li>
              <li>7x24 小时 AI 客服响应</li>
              <li>订单、物流、售后全链路可查</li>
            </ul>
          </div>
        </aside>
      </section>

      <section class="section-block">
        <div class="section-heading">
          <div>
            <span class="section-eyebrow">New Arrivals</span>
            <h2>新品首发</h2>
          </div>
          <router-link to="/search?keyword=新品" class="section-more">发现新品 &rarr;</router-link>
        </div>
        <div class="new-grid">
          <router-link
            v-for="product in newProducts"
            :key="product.id"
            :to="`/product/${product.id}`"
            class="new-card"
          >
            <img :src="product.mainImage" :alt="product.name" />
            <div>
              <span>新品</span>
              <strong class="ellipsis-2">{{ product.name }}</strong>
              <p class="price">{{ product.price }}</p>
            </div>
          </router-link>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { productApi } from '@/api'

const router = useRouter()
const loading = ref(true)
const hotProducts = ref([])
const newProducts = ref([])
const recommendProducts = ref([])
const allProducts = ref([])

const categories = ref([
  { id: 1, name: '服装鞋包', desc: '男装 / 女装 / 鞋靴', emoji: '&#128085;' },
  { id: 2, name: '数码电器', desc: '手机 / 电脑 / 耳机', emoji: '&#128241;' },
  { id: 3, name: '美妆个护', desc: '护肤 / 彩妆 / 洗护', emoji: '&#128132;' },
  { id: 4, name: '食品生鲜', desc: '水果 / 零食 / 礼盒', emoji: '&#127822;' },
  { id: 5, name: '家居家装', desc: '床品 / 收纳 / 清洁', emoji: '&#127968;' }
])

const aiPrompts = ref(['3000元以内手机', '办公笔记本', '夏季穿搭', '送礼推荐'])
const hotKeywords = ref(['iPhone', 'Mate', 'MacBook', '夹克', '车厘子', '降噪耳机', '四件套', '精华'])

const services = ref([
  { icon: '🚚', title: '极速配送', desc: '多仓发货，核心城市次日达' },
  { icon: '🛡️', title: '正品保障', desc: '商家资质审核，售后可追溯' },
  { icon: '💬', title: 'AI客服', desc: '订单、退款、商品咨询秒级响应' },
  { icon: '🎁', title: '会员优惠', desc: '优惠券、积分和专属活动' }
])

const dealProducts = computed(() => {
  const source = recommendProducts.value.length ? recommendProducts.value : allProducts.value
  return [...source]
    .sort((a, b) => discountPercent(b) - discountPercent(a))
    .slice(0, 8)
})

const featuredHeroProduct = computed(() => {
  return hotProducts.value[0] || recommendProducts.value[0] || allProducts.value[0]
})

const productById = computed(() => {
  return allProducts.value.reduce((map, product) => {
    map[product.id] = product
    return map
  }, {})
})

const pickProducts = (ids) => {
  const picked = ids.map(id => productById.value[id]).filter(Boolean)
  if (picked.length >= 4) return picked.slice(0, 4)
  return [...picked, ...allProducts.value.filter(item => !picked.some(p => p.id === item.id))].slice(0, 4)
}

const withShortNames = (items, names) => {
  return items.map((item, index) => ({ ...item, shortName: names[index] || item.name }))
}

const storefrontCards = computed(() => [
  {
    title: '数码热卖专区',
    action: '进入数码频道',
    link: '/category?id=2',
    items: withShortNames(pickProducts([1, 2, 3, 12]), ['旗舰手机', '商务手机', '影像手机', '降噪耳机'])
  },
  {
    title: '电脑办公精选',
    action: '查看办公装备',
    link: '/category?id=10',
    items: withShortNames(pickProducts([4, 5, 12, 1]), ['轻薄笔记本', '高刷办公本', '会议耳机', '移动办公'])
  },
  {
    title: '服饰鞋包焕新',
    action: '发现穿搭灵感',
    link: '/category?id=1',
    items: withShortNames(pickProducts([6, 7, 8, 9]), ['男士夹克', '法式连衣裙', '运动鞋', '个护套装'])
  },
  {
    title: '生活好物严选',
    action: '逛生活馆',
    link: '/category?id=5',
    items: withShortNames(pickProducts([10, 11, 9, 8]), ['生鲜礼盒', '床品四件套', '护肤补水', '舒适运动'])
  }
])

const heroStats = computed(() => [
  { value: `${allProducts.value.length || 12}+`, label: '精选商品' },
  { value: `${categories.value.length}`, label: '核心频道' },
  { value: '24h', label: 'AI客服在线' }
])

const discountPercent = (product) => {
  if (!product?.marketPrice || product.marketPrice <= product.price) return 8
  return Math.max(1, Math.round((1 - product.price / product.marketPrice) * 100))
}

const openSearch = (keyword) => {
  router.push(`/search?keyword=${encodeURIComponent(keyword)}`)
}

const fetchHomeData = async () => {
  loading.value = true
  try {
    const [hotRes, newRes, recommendRes, allRes] = await Promise.all([
      productApi.getList({ isHot: 1, pageNum: 1, pageSize: 8 }),
      productApi.getList({ isNew: 1, pageNum: 1, pageSize: 6 }),
      productApi.getList({ isRecommend: 1, pageNum: 1, pageSize: 8 }),
      productApi.getList({ pageNum: 1, pageSize: 12 })
    ])
    hotProducts.value = hotRes.list || []
    newProducts.value = newRes.list || []
    recommendProducts.value = recommendRes.list || []
    allProducts.value = allRes.list || []
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

onMounted(fetchHomeData)
</script>

<style scoped>
.home-page {
  padding: 16px 0 34px;
  background:
    radial-gradient(circle at 20% 0%, rgba(255, 107, 53, 0.16), transparent 28%),
    linear-gradient(180deg, #f8fafc 0%, var(--bg-color) 42%);
}

.marketplace-hero {
  display: grid;
  grid-template-columns: 238px minmax(0, 1fr) 282px;
  gap: 16px;
  align-items: stretch;
}

.hero-categories,
.ai-panel,
.section-block,
.rail-card {
  background: rgba(255, 255, 255, 0.96);
  border: 1px solid rgba(226, 232, 240, 0.9);
  border-radius: 18px;
  box-shadow: 0 20px 60px rgba(15, 23, 42, 0.08);
}

.hero-categories {
  padding: 14px;
}

.panel-title {
  font-size: 15px;
  font-weight: 800;
  margin-bottom: 10px;
}

.category-row {
  display: grid;
  grid-template-columns: 34px 1fr;
  gap: 2px 10px;
  align-items: center;
  padding: 11px 10px;
  border-radius: 12px;
  color: #172033;
  transition: all 0.18s ease;
}

.category-row:hover {
  background: var(--primary-light);
  transform: translateX(3px);
}

.category-emoji {
  grid-row: span 2;
  width: 34px;
  height: 34px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
  background: #f1f5f9;
  font-size: 18px;
}

.category-row span:not(.category-emoji) {
  font-size: 13px;
  font-weight: 700;
}

.category-row small {
  color: var(--text-color-lighter);
  font-size: 11px;
}

.hero-main {
  min-height: 340px;
  border-radius: 24px;
  padding: 28px;
  color: white;
  background:
    radial-gradient(circle at 78% 18%, rgba(251, 191, 36, 0.42), transparent 24%),
    radial-gradient(circle at 88% 74%, rgba(45, 212, 191, 0.32), transparent 26%),
    linear-gradient(120deg, #111827 0%, #1e3a8a 58%, #0f766e 100%);
  overflow: hidden;
  position: relative;
  display: flex;
  flex-direction: column;
  gap: 18px;
  justify-content: center;
}

.hero-main::after {
  content: '';
  position: absolute;
  width: 280px;
  height: 280px;
  right: -80px;
  bottom: -100px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.16);
}

.hero-copy {
  max-width: 520px;
  position: relative;
  z-index: 1;
}

.hero-content-row {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 220px;
  gap: 22px;
  align-items: center;
  position: relative;
  z-index: 1;
}

.hero-kicker,
.section-eyebrow {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: var(--primary-color);
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.hero-kicker {
  color: #fed7aa;
  margin-bottom: 12px;
}

.hero-copy h1 {
  font-size: 38px;
  line-height: 1.12;
  font-weight: 900;
  letter-spacing: -1.2px;
  margin-bottom: 16px;
}

.hero-copy p {
  max-width: 520px;
  color: rgba(255, 255, 255, 0.86);
  font-size: 15px;
  line-height: 1.7;
  margin-bottom: 24px;
}

.hero-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.hero-feature-card {
  padding: 14px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.95);
  color: #111827;
  box-shadow: 0 18px 42px rgba(15, 23, 42, 0.24);
}

.feature-label {
  display: inline-flex;
  padding: 4px 9px;
  border-radius: 999px;
  color: #9a3412;
  background: #ffedd5;
  font-size: 11px;
  font-weight: 800;
  margin-bottom: 10px;
}

.hero-feature-card img {
  width: 100%;
  aspect-ratio: 1.18;
  object-fit: cover;
  border-radius: 12px;
  background: #f3f4f6;
  margin-bottom: 10px;
}

.hero-feature-card strong {
  display: block;
  min-height: 36px;
  color: #111827;
  font-size: 14px;
  line-height: 1.35;
}

.feature-price-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
  margin-top: 10px;
}

.feature-price-row a {
  color: #007185;
  font-weight: 800;
}

.btn-glass {
  background: rgba(255, 255, 255, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.35);
  color: white;
  backdrop-filter: blur(10px);
}

.hero-stats {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  position: relative;
  z-index: 1;
}

.stat-card {
  min-width: 132px;
  padding: 10px 13px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(12px);
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.stat-card strong {
  display: inline;
  font-size: 18px;
  margin-bottom: 0;
}

.stat-card span {
  color: rgba(255, 255, 255, 0.78);
  font-size: 12px;
}

.ai-panel {
  padding: 20px;
}

.ai-orb {
  width: 56px;
  height: 56px;
  border-radius: 18px;
  background: linear-gradient(135deg, #fff7ed, #ffedd5);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  margin-bottom: 16px;
}

.ai-panel h3,
.rail-card h3 {
  font-size: 18px;
  font-weight: 800;
  margin-bottom: 8px;
}

.ai-panel p,
.rail-card p {
  color: var(--text-color-light);
  line-height: 1.6;
}

.prompt-list,
.keyword-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 16px;
}

.prompt-list button,
.keyword-cloud button {
  border: 1px solid #fed7aa;
  background: #fff7ed;
  color: #9a3412;
  border-radius: 999px;
  padding: 7px 11px;
  font-size: 12px;
}

.ai-link {
  display: flex;
  justify-content: center;
  margin-top: 18px;
  padding: 10px;
  border-radius: 12px;
  color: white;
  font-weight: 700;
  background: var(--primary-color);
}

.service-strip {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
  margin-top: 16px;
}

.service-card {
  display: flex;
  gap: 12px;
  padding: 16px;
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  box-shadow: var(--shadow-sm);
}

.service-card > span {
  font-size: 24px;
}

.service-card strong {
  display: block;
  font-size: 14px;
  margin-bottom: 3px;
}

.service-card p {
  color: var(--text-color-lighter);
  font-size: 12px;
}

.storefront-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-top: 18px;
}

.storefront-card {
  min-height: 314px;
  padding: 18px;
  background: white;
  border: 1px solid #e5e7eb;
  border-radius: 6px;
  box-shadow: 0 2px 8px rgba(15, 23, 42, 0.06);
}

.storefront-card h2 {
  min-height: 48px;
  color: #111827;
  font-size: 20px;
  line-height: 1.2;
  font-weight: 800;
  margin-bottom: 14px;
}

.tile-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px 10px;
}

.mini-tile {
  min-width: 0;
  color: var(--text-color);
}

.mini-tile img {
  width: 100%;
  aspect-ratio: 1.18;
  object-fit: cover;
  object-position: center;
  background: #f3f4f6;
  border-radius: 3px;
  margin-bottom: 6px;
  transition: transform 0.2s ease;
}

.mini-tile:hover img {
  transform: scale(1.03);
}

.mini-tile span {
  display: block;
  color: #374151;
  font-size: 12px;
}

.card-shop-link {
  display: inline-flex;
  margin-top: 16px;
  color: #007185;
  font-size: 13px;
  font-weight: 700;
}

.card-shop-link:hover {
  color: var(--primary-color);
  text-decoration: underline;
}

.storefront-card:hover,
.product-card:hover,
.deal-card:hover,
.new-card:hover {
  transform: translateY(-3px);
  box-shadow: var(--shadow-lg);
}

.storefront-card,
.product-card,
.deal-card,
.new-card {
  transition: all 0.2s ease;
}

.section-block {
  margin-top: 18px;
  padding: 20px;
}

.section-heading {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  align-items: end;
  margin-bottom: 16px;
}

.section-heading h2 {
  font-size: 24px;
  font-weight: 900;
  letter-spacing: -0.5px;
}

.section-more {
  color: var(--primary-color);
  font-weight: 700;
}

.deal-scroller {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 14px;
}

.deal-card {
  display: grid;
  grid-template-columns: 104px 1fr;
  gap: 12px;
  padding: 12px;
  color: var(--text-color);
  border-radius: 16px;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  transition: all 0.2s ease;
}

.deal-card img {
  width: 104px;
  height: 104px;
  border-radius: 12px;
  object-fit: cover;
  background: #eef2f7;
}

.deal-info {
  min-width: 0;
}

.deal-info strong {
  display: block;
  font-size: 13px;
  line-height: 1.35;
  height: 36px;
  margin: 8px 0;
}

.deal-tag {
  display: inline-flex;
  padding: 3px 8px;
  color: #b91c1c;
  background: #fee2e2;
  border-radius: 999px;
  font-size: 11px;
  font-weight: 800;
}

.deal-info small {
  color: var(--text-color-lighter);
  text-decoration: line-through;
  margin-left: 6px;
}

.shopping-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 286px;
  gap: 16px;
  margin-top: 18px;
}

.main-products {
  min-width: 0;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.product-card {
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 18px;
  overflow: hidden;
  color: var(--text-color);
  transition: all 0.2s ease;
}

.product-image-wrap {
  position: relative;
  aspect-ratio: 1;
  overflow: hidden;
  background: #f1f5f9;
}

.product-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.product-card:hover .product-image {
  transform: scale(1.05);
}

.product-badge {
  position: absolute;
  top: 10px;
  left: 10px;
  padding: 4px 9px;
  border-radius: 999px;
  color: white;
  background: #ef4444;
  font-size: 11px;
  font-weight: 800;
}

.product-info {
  padding: 13px;
}

.shop-name {
  color: var(--primary-color);
  font-size: 11px;
  font-weight: 800;
  margin-bottom: 6px;
}

.product-name {
  height: 38px;
  font-size: 14px;
  line-height: 1.35;
  margin-bottom: 6px;
}

.product-subtitle {
  color: var(--text-color-lighter);
  font-size: 12px;
  margin-bottom: 8px;
}

.product-rating {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 6px;
  margin-bottom: 9px;
}

.product-rating span {
  color: #f59e0b;
  letter-spacing: -1px;
  font-size: 12px;
}

.product-rating small {
  color: var(--text-color-lighter);
  font-size: 11px;
}

.product-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.product-price {
  font-size: 18px;
}

.delivery-label {
  color: #047857;
  background: #d1fae5;
  border-radius: 999px;
  padding: 3px 8px;
  font-size: 11px;
  font-weight: 700;
}

.side-rail {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.rail-card {
  padding: 18px;
}

.rail-card.dark {
  color: white;
  border: none;
  background: linear-gradient(145deg, #111827, #334155);
}

.rail-card.dark span {
  display: inline-flex;
  color: #fed7aa;
  font-size: 12px;
  font-weight: 800;
  margin-bottom: 12px;
}

.rail-card.dark p {
  color: rgba(255, 255, 255, 0.72);
}

.rail-card.dark button {
  margin-top: 16px;
  width: 100%;
  border: none;
  padding: 10px;
  color: #111827;
  background: #fbbf24;
  border-radius: 12px;
  font-weight: 800;
}

.rail-card ul {
  display: grid;
  gap: 9px;
  color: var(--text-color-light);
  line-height: 1.5;
  margin-top: 10px;
}

.rail-card li::before {
  content: '✓';
  color: var(--success-color);
  font-weight: 900;
  margin-right: 8px;
}

.new-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 14px;
}

.new-card {
  display: grid;
  grid-template-columns: 132px 1fr;
  gap: 14px;
  padding: 14px;
  color: var(--text-color);
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 18px;
  transition: all 0.2s ease;
}

.new-card img {
  width: 132px;
  height: 132px;
  border-radius: 14px;
  object-fit: cover;
}

.new-card span {
  display: inline-flex;
  padding: 4px 9px;
  color: #0369a1;
  background: #e0f2fe;
  border-radius: 999px;
  font-size: 11px;
  font-weight: 800;
  margin-bottom: 12px;
}

.new-card strong {
  display: block;
  font-size: 15px;
  line-height: 1.45;
  margin-bottom: 12px;
}

.loading-state {
  text-align: center;
  padding: 42px 0;
  color: var(--text-color-lighter);
}

@media (max-width: 1100px) {
  .marketplace-hero,
  .shopping-layout {
    grid-template-columns: 1fr;
  }

  .hero-categories {
    display: grid;
    grid-template-columns: repeat(5, 1fr);
    gap: 8px;
  }

  .panel-title {
    grid-column: 1 / -1;
  }

  .ai-panel,
  .side-rail {
    display: none;
  }

  .deal-scroller,
  .product-grid,
  .storefront-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .deal-scroller,
  .product-grid {
    grid-template-columns: repeat(3, 1fr);
  }

  .hero-content-row {
    grid-template-columns: minmax(0, 1fr) 200px;
  }
}

@media (max-width: 760px) {
  .hero-categories,
  .service-strip,
  .storefront-grid,
  .deal-scroller,
  .product-grid,
  .new-grid {
    grid-template-columns: 1fr;
  }

  .hero-main {
    padding: 26px;
  }

  .hero-content-row {
    grid-template-columns: 1fr;
  }

  .hero-feature-card {
    display: none;
  }

  .hero-copy h1 {
    font-size: 30px;
  }

  .hero-stats {
    display: grid;
    grid-template-columns: 1fr;
  }

  .stat-card {
    border-radius: 14px;
  }

  .deal-card,
  .new-card {
    grid-template-columns: 96px 1fr;
  }

  .deal-card img,
  .new-card img {
    width: 96px;
    height: 96px;
  }
}
</style>
