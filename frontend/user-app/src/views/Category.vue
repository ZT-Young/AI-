<template>
  <div class="category-page">
    <div class="container">
      <div class="page-title-bar">
        <h1>全部分类</h1>
      </div>

      <div class="category-layout">
        <!-- Left sidebar -->
        <aside class="category-sidebar">
          <nav class="sidebar-nav">
            <button
              v-for="(cat, index) in categories"
              :key="cat.id"
              :class="['sidebar-item', { active: activeIndex === index }]"
              @click="selectCategory(index)"
            >
              {{ cat.name }}
            </button>
          </nav>
        </aside>

        <!-- Right content -->
        <div class="category-content">
          <h2 class="content-title">{{ categories[activeIndex]?.name }}</h2>

          <!-- Sub-categories (if any) -->
          <div v-if="currentSubCategories.length" class="sub-category-grid">
            <div
              v-for="sub in currentSubCategories"
              :key="sub.id"
              :class="['sub-category-card', { active: activeSubId === sub.id }]"
              @click="selectSubCategory(sub.id)"
            >
              <div class="sub-category-icon"><span v-html="sub.emoji"></span></div>
              <span>{{ sub.name }}</span>
            </div>
          </div>

          <!-- Products -->
          <div v-if="loading" class="loading-state">加载中...</div>

          <div v-else-if="products.length" class="product-section">
            <div class="product-grid-sm">
              <router-link
                v-for="p in products"
                :key="p.id"
                :to="`/product/${p.id}`"
                class="product-card-sm"
              >
                <div class="product-img-wrap">
                  <img :src="p.mainImage" :alt="p.name" class="product-img-sm" />
                </div>
                <div class="product-info-sm">
                  <div class="product-name-sm ellipsis-2">{{ p.name }}</div>
                  <div class="product-subtitle">{{ p.subtitle }}</div>
                  <div class="product-bottom-sm">
                    <span class="product-price-sm price">{{ p.price }}</span>
                    <span class="product-sales-sm">已售{{ p.sales }}件</span>
                  </div>
                </div>
              </router-link>
            </div>
          </div>

          <div v-else class="empty-state">
            <p>该分类下暂无商品</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { productApi } from '@/api'

const route = useRoute()
const activeIndex = ref(0)
const activeSubId = ref(null)
const products = ref([])
const loading = ref(false)

const categories = ref([
  {
    id: 1, name: '服装鞋包', children: [
      { id: 6, name: '男装', emoji: '&#128085;' },
      { id: 7, name: '女装', emoji: '&#128087;' },
      { id: 8, name: '鞋靴', emoji: '&#128098;' }
    ]
  },
  {
    id: 2, name: '数码电器', children: [
      { id: 9, name: '手机', emoji: '&#128241;' },
      { id: 10, name: '电脑', emoji: '&#128187;' }
    ]
  },
  {
    id: 3, name: '美妆个护', children: []
  },
  {
    id: 4, name: '食品生鲜', children: []
  },
  {
    id: 5, name: '家居家装', children: []
  }
])

const currentSubCategories = computed(() => {
  return categories.value[activeIndex.value]?.children || []
})

const fetchProducts = async () => {
  loading.value = true
  products.value = []
  try {
    const cat = categories.value[activeIndex.value]

    if (activeSubId.value) {
      // Fetch products for selected sub-category
      const res = await productApi.getList({ categoryId: activeSubId.value, pageNum: 1, pageSize: 20 })
      products.value = res.list || []
    } else if (cat.children.length === 0) {
      // Parent category with no children: fetch by parent id
      const res = await productApi.getList({ categoryId: cat.id, pageNum: 1, pageSize: 20 })
      products.value = res.list || []
    } else {
      // Parent with children: fetch each sub-category and merge
      const allProducts = []
      for (const sub of cat.children) {
        try {
          const res = await productApi.getList({ categoryId: sub.id, pageNum: 1, pageSize: 20 })
          if (res.list) allProducts.push(...res.list)
        } catch (e) { /* skip failed */ }
      }
      products.value = allProducts
    }
  } catch (e) {
    console.error(e)
    products.value = []
  } finally {
    loading.value = false
  }
}

const selectCategory = (index) => {
  activeIndex.value = index
  activeSubId.value = null
  fetchProducts()
}

const selectSubCategory = (subId) => {
  activeSubId.value = activeSubId.value === subId ? null : subId
  fetchProducts()
}

onMounted(() => {
  const catId = route.query.id || route.query.categoryId
  if (catId) {
    const numId = parseInt(catId)
    for (let i = 0; i < categories.value.length; i++) {
      const cat = categories.value[i]
      if (cat.id === numId) { activeIndex.value = i; break }
      const sub = cat.children.find(c => c.id === numId)
      if (sub) { activeIndex.value = i; activeSubId.value = numId; break }
    }
  }
  fetchProducts()
})
</script>

<style scoped>
.category-page { padding: 16px 0 32px; }
.page-title-bar h1 { font-size: 22px; font-weight: 700; margin-bottom: 16px; }
.category-layout { display: flex; gap: 16px; min-height: 400px; }

.category-sidebar {
  width: 180px; flex-shrink: 0; background: var(--white);
  border-radius: var(--radius-md); box-shadow: var(--shadow-sm);
  padding: 6px 0; align-self: flex-start;
  position: sticky; top: calc(var(--header-height) + 16px);
}
.sidebar-nav { display: flex; flex-direction: column; }
.sidebar-item {
  display: block; padding: 10px 18px; font-size: 14px;
  color: var(--text-color); background: none; border: none;
  text-align: left; cursor: pointer; transition: all 0.2s;
  border-left: 3px solid transparent;
}
.sidebar-item:hover { background: var(--primary-light); color: var(--primary-color); }
.sidebar-item.active { background: var(--primary-light); color: var(--primary-color); font-weight: 600; border-left-color: var(--primary-color); }

.category-content { flex: 1; }
.content-title { font-size: 18px; font-weight: 600; margin-bottom: 16px; }

.sub-category-grid {
  display: grid; grid-template-columns: repeat(auto-fill, minmax(100px, 1fr));
  gap: 12px; margin-bottom: 20px;
}
.sub-category-card {
  display: flex; flex-direction: column; align-items: center; gap: 8px;
  padding: 16px 12px; background: var(--white); border-radius: var(--radius-md);
  box-shadow: var(--shadow-sm); cursor: pointer; transition: all 0.2s;
  border: 2px solid transparent;
}
.sub-category-card:hover { transform: translateY(-2px); box-shadow: var(--shadow-md); color: var(--primary-color); }
.sub-category-card.active { border-color: var(--primary-color); color: var(--primary-color); background: var(--primary-light); }
.sub-category-icon { font-size: 26px; }

.product-grid-sm { display: grid; grid-template-columns: repeat(3, 1fr); gap: 16px; }
.product-card-sm {
  background: var(--white); border-radius: var(--radius-md); overflow: hidden;
  box-shadow: var(--shadow-sm); text-decoration: none; color: var(--text-color);
  transition: all 0.2s;
}
.product-card-sm:hover { transform: translateY(-3px); box-shadow: var(--shadow-md); }
.product-img-wrap { padding-top: 100%; overflow: hidden; background: #f5f5f5; position: relative; }
.product-img-sm { position: absolute; top: 0; left: 0; width: 100%; height: 100%; object-fit: cover; transition: transform 0.3s; }
.product-card-sm:hover .product-img-sm { transform: scale(1.05); }
.product-info-sm { padding: 10px; }
.product-name-sm { font-size: 13px; font-weight: 500; margin-bottom: 4px; line-height: 1.3; height: 34px; }
.product-subtitle { font-size: 11px; color: var(--text-color-lighter); margin-bottom: 6px; }
.product-bottom-sm { display: flex; justify-content: space-between; align-items: center; }
.product-price-sm { font-size: 16px; font-weight: 700; }
.product-sales-sm { font-size: 11px; color: var(--text-color-lighter); }

.loading-state, .empty-state { text-align: center; padding: 40px 0; color: var(--text-color-lighter); font-size: 14px; }
</style>
