<template>
  <div class="pc-app">
    <!-- PC Header -->
    <header class="pc-header" v-if="!isFullscreenPage">
      <div class="header-inner container">
        <router-link to="/home" class="logo">
          <span class="logo-icon">&#9733;</span>
          <span class="logo-text">AI智能客服电商平台</span>
        </router-link>

        <nav class="main-nav">
          <router-link to="/home" class="nav-link">首页</router-link>
          <router-link to="/category" class="nav-link">全部分类</router-link>
        </nav>

        <div class="header-search" v-if="!isLoginPage">
          <input
            v-model="searchKeyword"
            type="text"
            placeholder="搜索商品..."
            @keyup.enter="goSearch"
            class="header-search-input"
          />
          <button class="header-search-btn" @click="goSearch">&#128269;</button>
        </div>

        <div class="header-actions">
          <template v-if="isLoggedIn">
            <router-link to="/cart" class="header-action-link">&#128722; 购物车</router-link>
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
          </template>
          <template v-else>
            <router-link to="/login" class="btn btn-primary btn-sm">登录</router-link>
          </template>
        </div>
      </div>
    </header>

    <!-- Page Content -->
    <main class="pc-main">
      <router-view />
    </main>

    <!-- PC Footer -->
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

    <!-- Customer Service Floating Button -->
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
const showUserMenu = ref(false)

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
  if (searchKeyword.value.trim()) {
    router.push(`/search?keyword=${encodeURIComponent(searchKeyword.value.trim())}`)
  }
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
  background: var(--white);
  border-bottom: 1px solid var(--border-color);
  position: sticky;
  top: 0;
  z-index: 100;
  box-shadow: var(--shadow-sm);
}

.header-inner {
  display: flex;
  align-items: center;
  height: var(--header-height);
  gap: 24px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 18px;
  font-weight: 700;
  color: var(--primary-color);
  white-space: nowrap;
  text-decoration: none;
}

.logo-icon { font-size: 20px; }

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
  max-width: 420px;
  position: relative;
}

.header-search-input {
  width: 100%;
  height: 36px;
  padding: 0 40px 0 14px;
  border: 1.5px solid var(--border-color);
  border-radius: 18px;
  font-size: 13px;
  outline: none;
  transition: border-color 0.2s;
  box-sizing: border-box;
}

.header-search-input:focus { border-color: var(--primary-color); }

.header-search-btn {
  position: absolute;
  right: 3px;
  top: 3px;
  width: 30px;
  height: 30px;
  border: none;
  background: var(--primary-color);
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  font-size: 14px;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-left: auto;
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
  padding: 3px 6px;
  border-radius: var(--radius-sm);
  cursor: pointer;
  transition: background 0.2s;
  font-size: 13px;
}

.header-user-trigger:hover { background: var(--bg-color); }

.header-avatar {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  object-fit: cover;
}

.arrow-down { font-size: 9px; color: var(--text-color-lighter); }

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
