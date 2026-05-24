<template>
  <div class="search-page">
    <div class="container">
      <!-- Search bar -->
      <div class="search-bar card">
        <form @submit.prevent="onSearch" class="search-form">
          <input
            v-model="keyword"
            type="text"
            placeholder="搜索商品..."
            class="search-input"
          />
          <button type="submit" class="btn btn-primary">搜索</button>
        </form>
      </div>

      <!-- Search history -->
      <div v-if="!keyword && searchHistory.length" class="suggestion-section card">
        <div class="section-header">
          <h3>搜索历史</h3>
          <button class="btn-clear" @click="clearHistory">清空</button>
        </div>
        <div class="tag-list">
          <button
            v-for="item in searchHistory"
            :key="item"
            class="tag"
            @click="onTagSearch(item)"
          >
            {{ item }}
          </button>
        </div>
      </div>

      <!-- Hot searches -->
      <div v-if="!keyword" class="suggestion-section card">
        <div class="section-header">
          <h3>热门搜索</h3>
        </div>
        <div class="tag-list">
          <button
            v-for="item in hotKeywords"
            :key="item"
            class="tag tag-hot"
            @click="onTagSearch(item)"
          >
            {{ item }}
          </button>
        </div>
      </div>

      <!-- Search results -->
      <div v-if="keyword" class="results-section">
        <div class="results-header">
          <h2>"{{ keyword }}" 的搜索结果</h2>
          <span class="results-count">找到 {{ products.length }} 件商品</span>
        </div>

        <div class="product-grid" v-if="products.length">
          <router-link
            v-for="product in products"
            :key="product.id"
            :to="`/product/${product.id}`"
            class="product-card card"
          >
            <div class="product-image-wrap">
              <img :src="product.mainImage" :alt="product.name" class="product-image" />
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

        <div class="empty-state" v-if="products.length === 0 && !loading">
          <div class="empty-icon">&#128270;</div>
          <h3>未找到相关商品</h3>
          <p>换个关键词试试吧</p>
        </div>

        <div v-if="loading" class="loading-state">加载中...</div>

        <div class="load-more" v-if="!finished && products.length && !loading">
          <button class="btn btn-outline" @click="loadMore">加载更多</button>
        </div>
        <div class="no-more" v-if="finished && products.length">没有更多商品了</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { productApi } from '@/api'

const route = useRoute()
const keyword = ref(route.query.keyword || '')
const products = ref([])
const loading = ref(false)
const finished = ref(false)
const page = ref(1)
const searchHistory = ref([])
const hotKeywords = ref(['Smartphone', 'Laptop', 'Headphones', 'T-Shirt', 'Snacks', 'Skincare'])

const onSearch = () => {
  if (!keyword.value.trim()) return
  addToHistory(keyword.value)
  page.value = 1
  finished.value = false
  products.value = []
  searchProducts()
}

const onTagSearch = (word) => {
  keyword.value = word
  onSearch()
}

const searchProducts = async () => {
  loading.value = true
  try {
    const res = await productApi.getList({
      keyword: keyword.value,
      pageNum: page.value,
      pageSize: 20,
      categoryId: route.query.categoryId || undefined
    })
    if (page.value === 1) {
      products.value = res.list || []
    } else {
      products.value.push(...(res.list || []))
    }
    if (products.value.length >= res.total) {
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
  searchProducts()
}

const addToHistory = (word) => {
  let history = JSON.parse(localStorage.getItem('searchHistory') || '[]')
  history = history.filter(h => h !== word)
  history.unshift(word)
  if (history.length > 10) history = history.slice(0, 10)
  localStorage.setItem('searchHistory', JSON.stringify(history))
  searchHistory.value = history
}

const clearHistory = () => {
  localStorage.removeItem('searchHistory')
  searchHistory.value = []
}

onMounted(() => {
  searchHistory.value = JSON.parse(localStorage.getItem('searchHistory') || '[]')
  if (keyword.value) {
    onSearch()
  }
})
</script>

<style scoped>
.search-page {
  padding: 16px 0 32px;
}

/* Search bar */
.search-bar {
  padding: 12px 16px;
  margin-bottom: 14px;
}

.search-form {
  display: flex;
  gap: 10px;
}

.search-input {
  flex: 1;
  height: 42px;
}

/* Suggestions */
.suggestion-section {
  padding: 14px 18px;
  margin-bottom: 12px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.section-header h3 {
  font-size: 14px;
  font-weight: 600;
}

.btn-clear {
  background: none;
  border: none;
  color: var(--text-color-lighter);
  font-size: 12px;
  cursor: pointer;
}

.btn-clear:hover {
  color: var(--primary-color);
}

.tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.tag {
  padding: 6px 14px;
  border: 1px solid var(--border-color);
  border-radius: 16px;
  background: white;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
}

.tag:hover {
  border-color: var(--primary-color);
  color: var(--primary-color);
}

.tag-hot {
  background: var(--primary-light);
  border-color: transparent;
  color: var(--primary-color);
}

.tag-hot:hover {
  background: #ffe0d0;
}

/* Results */
.results-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 14px;
}

.results-header h2 {
  font-size: 18px;
  font-weight: 600;
}

.results-count {
  font-size: 13px;
  color: var(--text-color-lighter);
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 14px;
}

.product-card {
  overflow: hidden;
  text-decoration: none;
  color: var(--text-color);
  transition: all 0.2s;
}

.product-card:hover {
  transform: translateY(-3px);
  box-shadow: var(--shadow-md);
}

.product-image-wrap {
  width: 100%;
  aspect-ratio: 1;
  overflow: hidden;
  background: #f9f9f9;
}

.product-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.product-card:hover .product-image {
  transform: scale(1.05);
}

.product-info {
  padding: 10px;
}

.product-name {
  font-size: 13px;
  font-weight: 500;
  line-height: 1.3;
  margin-bottom: 8px;
}

.product-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.product-price {
  font-size: 16px;
}

.product-sales {
  font-size: 11px;
  color: var(--text-color-lighter);
}

/* Empty / Loading */
.empty-state {
  text-align: center;
  padding: 40px 0;
}

.empty-icon {
  font-size: 40px;
  margin-bottom: 12px;
}

.empty-state h3 {
  font-size: 16px;
  margin-bottom: 8px;
}

.empty-state p {
  color: var(--text-color-lighter);
}

.loading-state {
  text-align: center;
  padding: 40px;
  color: var(--text-color-lighter);
}

.load-more {
  text-align: center;
  padding: 24px 0;
}

.no-more {
  text-align: center;
  padding: 24px 0;
  color: var(--text-color-lighter);
  font-size: 13px;
}
</style>
