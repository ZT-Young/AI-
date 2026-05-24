<template>
  <div class="pc-app">
    <header class="pc-header" v-if="!isFullscreenPage">
      <div class="header-inner top-header container">
        <router-link to="/home" class="logo">
          <span class="logo-icon">AI</span>
          <span class="logo-text">MegaMall</span>
        </router-link>

        <button class="location-chip" @click="goSearchByKeyword('本地好物')">
          <span>&#128205;</span>
          <strong>配送至</strong>
          <em>深圳</em>
        </button>

        <div class="header-search" v-if="!isLoginPage">
          <select v-model="searchScope" class="header-search-select">
            <option value="">全部</option>
            <option value="2">数码</option>
            <option value="1">服饰</option>
            <option value="4">生鲜</option>
            <option value="5">家居</option>
          </select>
          <input
            v-model="searchKeyword"
            type="text"
            placeholder="搜索手机、电脑、服饰、生鲜..."
            @keyup.enter="goSearch"
            class="header-search-input"
          />
          <button class="header-search-btn" @click="goSearch">搜索</button>
        </div>

        <div class="header-actions">
          <template v-if="isLoggedIn">
            <div class="header-user-menu">
              <div class="header-user-trigger" @click.stop="showUserMenu = !showUserMenu">
                <img :src="userAvatar" class="header-avatar" alt="" />
                <span>{{ userDisplayName }}</span>
                <span class="arrow-down">&#9662;</span>
              </div>
              <div class="user-dropdown" v-show="showUserMenu">
                <router-link to="/user" class="dropdown-item">个人中心</router-link>
                <router-link to="/order/list" class="dropdown-item">我的订单</router-link>
                <router-link to="/address/list" class="dropdown-item">收货地址</router-link>
                <router-link to="/customer-service" class="dropdown-item">在线客服</router-link>
                <div class="dropdown-divider"></div>
                <a class="dropdown-item danger" @click="handleLogout">退出登录</a>
              </div>
            </div>
            <router-link to="/cart" class="cart-link">
              <span>&#128722;</span>
              <strong>购物车</strong>
            </router-link>
          </template>
          <template v-else>
            <router-link to="/login" class="header-login">
              <span>你好，请登录</span>
              <strong>账户与订单</strong>
            </router-link>
            <router-link to="/cart" class="cart-link">
              <span>&#128722;</span>
              <strong>购物车</strong>
            </router-link>
          </template>
        </div>
      </div>

      <div class="market-nav">
        <div class="market-nav-inner container">
          <router-link to="/category" class="all-menu">&#9776; 全部分类</router-link>
          <router-link
            v-for="item in marketNavItems"
            :key="item.label"
            :to="item.link"
            class="market-link"
          >
            {{ item.label }}
          </router-link>
          <button
            v-for="keyword in quickSearches"
            :key="keyword"
            class="quick-search"
            @click="goSearchByKeyword(keyword)"
          >
            {{ keyword }}
          </button>
        </div>
      </div>
    </header>

    <main class="pc-main">
      <router-view />
    </main>

    <footer class="pc-footer" v-if="!isFullscreenPage">
      <div class="footer-inner container">
        <div class="footer-grid">
          <div class="footer-col">
            <h4>AI智能客服电商平台</h4>
            <p class="footer-desc">基于AI大模型的智能客服系统，为您提供7x24小时贴心服务，让购物更省心。</p>
          </div>
          <div class="footer-col">
            <h4>快速链接</h4>
            <router-link to="/home">首页</router-link>
            <router-link to="/category">全部分类</router-link>
            <router-link to="/search">搜索商品</router-link>
          </div>
          <div class="footer-col">
            <h4>我的账户</h4>
            <router-link to="/user">个人中心</router-link>
            <router-link to="/order/list">我的订单</router-link>
            <router-link to="/address/list">收货地址</router-link>
          </div>
          <div class="footer-col">
            <h4>客户服务</h4>
            <router-link to="/customer-service">在线客服</router-link>
            <a href="#">帮助中心</a>
            <a href="#">服务条款</a>
          </div>
        </div>
        <div class="footer-bottom">
          <span>&copy; 2024 AI智能客服电商平台 版权所有</span>
        </div>
      </div>
    </footer>

    <CustomerServiceFloat v-if="isLoggedIn && !isFullscreenPage" />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import CustomerServiceFloat from '@/components/CustomerServiceFloat.vue'

const router = useRouter()
const userStore = useUserStore()

const searchKeyword = ref('')
const searchScope = ref('')
const showUserMenu = ref(false)
const marketNavItems = ref([
  { label: '今日优惠', link: '/search?keyword=优惠' },
  { label: '热销榜单', link: '/search?keyword=Pro' },
  { label: '数码电器', link: '/category?id=2' },
  { label: '品质生活', link: '/category?id=1' },
  { label: '食品生鲜', link: '/category?id=4' },
  { label: 'AI客服', link: '/customer-service' }
])
const quickSearches = ref(['iPhone', 'MacBook', '降噪耳机', '车厘子'])

const closeUserMenu = (e) => {
  const menu = document.querySelector('.header-user-menu')
  if (menu && !menu.contains(e.target)) showUserMenu.value = false
}

onMounted(() => document.addEventListener('click', closeUserMenu))
onUnmounted(() => document.removeEventListener('click', closeUserMenu))

const isLoggedIn = computed(() => userStore.isLoggedIn)
const userDisplayName = computed(() => userStore.userInfo?.nickname || '用户')
const userAvatar = computed(() => userStore.userInfo?.avatar || 'data:image/svg+xml,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"><circle cx="50" cy="35" r="18" fill="%23ccc"/><ellipse cx="50" cy="85" rx="32" ry="25" fill="%23ccc"/></svg>')

const isLoginPage = computed(() => router.currentRoute.value.name === 'Login')
const isFullscreenPage = computed(() => {
  const name = router.currentRoute.value.name
  return name === 'Login' || name === 'CustomerService'
})

const goSearch = () => {
  const keyword = searchKeyword.value.trim()
  const params = new URLSearchParams()
  if (keyword) params.set('keyword', keyword)
  if (searchScope.value) params.set('categoryId', searchScope.value)
  if (params.toString()) {
    router.push(`/search?${params.toString()}`)
  }
}

const goSearchByKeyword = (keyword) => {
  searchKeyword.value = keyword
  router.push(`/search?keyword=${encodeURIComponent(keyword)}`)
}

const handleLogout = async () => {
  try {
    const { userApi } = await import('@/api')
    await userApi.logout()
  } catch (e) { /* ignore */ }
  userStore.logout()
  router.push('/login')
}
</script>

<style>
html, body {
  margin: 0;
  padding: 0;
  background-color: var(--bg-color);
}
</style>

<style scoped>
.pc-app {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.pc-header {
  background: #131921;
  color: white;
  border-bottom: none;
  position: sticky;
  top: 0;
  z-index: 100;
  box-shadow: 0 10px 28px rgba(15, 23, 42, 0.2);
}

.header-inner {
  display: flex;
  align-items: center;
  min-height: 64px;
  gap: 14px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 8px;
  border: 1px solid transparent;
  border-radius: 8px;
  color: white;
  white-space: nowrap;
  text-decoration: none;
}

.logo:hover,
.location-chip:hover,
.header-login:hover,
.cart-link:hover {
  border-color: rgba(255, 255, 255, 0.45);
}

.logo-icon {
  width: 34px;
  height: 34px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
  background: linear-gradient(135deg, #ff8a3d, #ff5c1b);
  font-size: 14px;
  font-weight: 900;
}

.logo-text {
  font-size: 20px;
  font-weight: 900;
  letter-spacing: -0.5px;
}

.location-chip {
  display: grid;
  grid-template-columns: 18px 1fr;
  gap: 0 5px;
  align-items: center;
  min-width: 92px;
  padding: 7px 8px;
  border: 1px solid transparent;
  border-radius: 8px;
  color: white;
  background: transparent;
}

.location-chip span {
  grid-row: span 2;
  font-size: 16px;
}

.location-chip strong {
  color: #cbd5e1;
  font-size: 11px;
  line-height: 1;
}

.location-chip em {
  font-style: normal;
  font-size: 13px;
  font-weight: 800;
  line-height: 1.1;
}

.main-nav { display: flex; gap: 2px; }

.nav-link {
  padding: 6px 12px;
  border-radius: var(--radius-sm);
  color: var(--text-color);
  font-weight: 500;
  transition: all 0.2s;
  text-decoration: none;
  font-size: 14px;
}

.nav-link:hover,
.nav-link.router-link-active {
  color: var(--primary-color);
  background: var(--primary-light);
}

.header-search {
  flex: 1;
  max-width: none;
  position: relative;
  display: flex;
  height: 42px;
  border: 2px solid transparent;
  border-radius: 10px;
  overflow: hidden;
  background: white;
}

.header-search:focus-within {
  border-color: #ffb703;
}

.header-search-select {
  width: 98px;
  height: 100%;
  border: none;
  border-right: 1px solid #d1d5db;
  border-radius: 0;
  color: #111827;
  background: #f3f4f6;
}

.header-search-input {
  flex: 1;
  height: 100%;
  padding: 0 14px;
  border: none;
  border-radius: 0;
  font-size: 14px;
  outline: none;
  color: #111827;
}

.header-search-input:focus { border-color: transparent; }

.header-search-btn {
  width: 72px;
  height: 100%;
  border: none;
  background: #ffb703;
  color: #111827;
  border-radius: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  font-size: 13px;
  font-weight: 800;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-left: auto;
}

.header-login,
.cart-link,
.header-user-trigger {
  border: 1px solid transparent;
  border-radius: 8px;
  color: white;
}

.header-login {
  display: flex;
  flex-direction: column;
  padding: 7px 9px;
  line-height: 1.1;
}

.header-login span {
  color: #cbd5e1;
  font-size: 11px;
}

.header-login strong,
.cart-link strong {
  font-size: 13px;
}

.cart-link {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 9px;
  font-weight: 800;
}

.cart-link span {
  font-size: 22px;
}

.header-action-link {
  padding: 5px 10px;
  border-radius: var(--radius-sm);
  color: var(--text-color);
  font-weight: 500;
  transition: color 0.2s;
  text-decoration: none;
  white-space: nowrap;
  font-size: 13px;
}

.header-action-link:hover { color: var(--primary-color); }

.header-user-menu { position: relative; }

.header-user-trigger {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 7px 8px;
  cursor: pointer;
  transition: background 0.2s;
  font-size: 13px;
}

.header-user-trigger:hover { border-color: rgba(255, 255, 255, 0.45); }

.header-avatar {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  object-fit: cover;
}

.arrow-down { font-size: 9px; color: var(--text-color-lighter); }

.market-nav {
  background: #232f3e;
}

.market-nav-inner {
  min-height: 38px;
  display: flex;
  align-items: center;
  gap: 5px;
  overflow-x: auto;
}

.all-menu,
.market-link,
.quick-search {
  display: inline-flex;
  align-items: center;
  height: 30px;
  padding: 0 10px;
  border: 1px solid transparent;
  border-radius: 6px;
  color: white;
  background: transparent;
  white-space: nowrap;
  font-size: 13px;
}

.all-menu {
  font-weight: 800;
}

.quick-search {
  color: #fde68a;
}

.all-menu:hover,
.market-link:hover,
.quick-search:hover {
  border-color: rgba(255, 255, 255, 0.5);
}

.user-dropdown {
  position: absolute;
  top: 100%;
  right: 0;
  margin-top: 4px;
  background: var(--white);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-lg);
  min-width: 160px;
  padding: 6px 0;
  z-index: 200;
}

.dropdown-item {
  display: block;
  padding: 8px 16px;
  color: var(--text-color);
  font-size: 13px;
  transition: all 0.15s;
  text-decoration: none;
  cursor: pointer;
}

.dropdown-item:hover { background: var(--bg-color); color: var(--primary-color); }
.dropdown-item.danger { color: var(--danger-color); }
.dropdown-divider { height: 1px; background: var(--border-color); margin: 4px 0; }

.pc-main { flex: 1; }

.pc-footer {
  background: #2c2c2c;
  color: #ccc;
  padding: 14px 0 0;
  margin-top: 8px;
}

.footer-grid {
  display: grid;
  grid-template-columns: 2fr 1fr 1fr 1fr;
  gap: 14px;
}

.footer-col h4 { color: white; font-size: 12px; margin-bottom: 6px; }

.footer-col a {
  display: block;
  color: #aaa;
  font-size: 11px;
  margin-bottom: 4px;
  transition: color 0.2s;
  text-decoration: none;
}

.footer-col a:hover { color: var(--primary-color); }

.footer-desc { font-size: 11px; line-height: 1.3; color: #999; }

.footer-bottom {
  margin-top: 10px;
  padding: 8px 0;
  border-top: 1px solid #444;
  text-align: center;
  font-size: 10px;
  color: #777;
}
</style>
