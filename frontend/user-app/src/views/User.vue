<template>
  <div class="user-page">
    <div class="container">
      <!-- User Profile Header -->
      <div class="profile-header">
        <div class="profile-info">
          <img :src="userAvatar" class="profile-avatar" alt="" />
          <div class="profile-details">
            <h2 class="profile-name" @click="showNicknameDialog = true" title="点击修改昵称">
              {{ userInfo.nickname || '游客' }}
              <span class="edit-icon">&#9998;</span>
            </h2>
            <div class="profile-level" v-if="userInfo.memberLevel">VIP {{ userInfo.memberLevel }}</div>
          </div>
        </div>
        <div class="profile-stats">
          <div class="stat-item">
            <div class="stat-value">{{ userInfo.points || 0 }}</div>
            <div class="stat-label">积分</div>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item">
            <div class="stat-value">{{ userInfo.balance || '0.00' }}</div>
            <div class="stat-label">余额</div>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item">
            <div class="stat-value">{{ couponCount }}</div>
            <div class="stat-label">优惠券</div>
          </div>
        </div>
      </div>

      <div class="user-layout">
        <!-- Main content -->
        <div class="user-main">
          <div class="section-card card">
            <div class="section-header">
              <h3>我的订单</h3>
              <router-link to="/order/list" class="section-link">查看全部 &rarr;</router-link>
            </div>
            <div class="order-quick-nav">
              <router-link to="/order/list?status=0" class="order-nav-item">
                <div class="order-nav-icon">&#128179;</div><span>待付款</span>
              </router-link>
              <router-link to="/order/list?status=1" class="order-nav-item">
                <div class="order-nav-icon">&#128230;</div><span>待发货</span>
              </router-link>
              <router-link to="/order/list?status=2" class="order-nav-item">
                <div class="order-nav-icon">&#128666;</div><span>待收货</span>
              </router-link>
              <router-link to="/order/list?status=3" class="order-nav-item">
                <div class="order-nav-icon">&#10004;</div><span>已完成</span>
              </router-link>
              <router-link to="/order/list?status=5" class="order-nav-item">
                <div class="order-nav-icon">&#128260;</div><span>退换货</span>
              </router-link>
            </div>
          </div>

          <div class="section-card card">
            <div class="section-header"><h3>我的服务</h3></div>
            <div class="menu-grid">
              <router-link to="/address/list" class="menu-item">
                <div class="menu-icon">&#128205;</div><span>收货地址</span>
              </router-link>
              <router-link to="/customer-service" class="menu-item">
                <div class="menu-icon">&#128172;</div><span>在线客服</span>
              </router-link>
              <a class="menu-item" href="#">
                <div class="menu-icon">&#127873;</div><span>优惠券</span>
              </a>
              <a class="menu-item" href="#">
                <div class="menu-icon">&#10067;</div><span>帮助中心</span>
              </a>
              <a class="menu-item" href="#" @click.prevent="showPasswordDialog = true">
                <div class="menu-icon">&#128274;</div><span>修改密码</span>
              </a>
            </div>
          </div>
        </div>

        <!-- 修改昵称弹窗 -->
        <div class="modal-overlay" v-if="showNicknameDialog" @click.self="showNicknameDialog = false">
          <div class="modal-content">
            <h3>修改昵称</h3>
            <div class="form-group">
              <label>新昵称</label>
              <input type="text" v-model="nicknameForm.nickname" placeholder="请输入新昵称" maxlength="20" />
            </div>
            <div class="modal-footer">
              <button class="btn btn-outline" @click="showNicknameDialog = false">取消</button>
              <button class="btn btn-primary" @click="handleChangeNickname">确定</button>
            </div>
          </div>
        </div>

        <!-- 修改密码弹窗 -->
        <div class="modal-overlay" v-if="showPasswordDialog" @click.self="showPasswordDialog = false">
          <div class="modal-content">
            <h3>修改密码</h3>
            <div class="form-group">
              <label>原密码</label>
              <input type="password" v-model="passwordForm.oldPassword" placeholder="请输入原密码" />
            </div>
            <div class="form-group">
              <label>新密码</label>
              <input type="password" v-model="passwordForm.newPassword" placeholder="请输入新密码" />
            </div>
            <div class="form-group">
              <label>确认密码</label>
              <input type="password" v-model="passwordForm.confirmPassword" placeholder="请再次输入新密码" />
            </div>
            <div class="modal-footer">
              <button class="btn btn-outline" @click="showPasswordDialog = false">取消</button>
              <button class="btn btn-primary" @click="handleChangePassword">确定</button>
            </div>
          </div>
        </div>

        <!-- Sidebar -->
        <aside class="user-sidebar">
          <div class="sidebar-card card">
            <h3>快捷入口</h3>
            <router-link to="/order/list" class="sidebar-link">我的订单</router-link>
            <router-link to="/address/list" class="sidebar-link">收货地址</router-link>
            <router-link to="/customer-service" class="sidebar-link">在线客服</router-link>
            <router-link to="/cart" class="sidebar-link">购物车</router-link>
          </div>
          <div class="sidebar-card card logout-card" v-if="userStore.isLoggedIn">
            <button class="btn btn-outline logout-btn" @click="handleLogout">退出登录</button>
          </div>
        </aside>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { userApi } from '@/api'

const router = useRouter()
const userStore = useUserStore()
const userInfo = ref({})
const couponCount = ref(0)
const showPasswordDialog = ref(false)
const showNicknameDialog = ref(false)
const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})
const nicknameForm = ref({
  nickname: ''
})

const userAvatar = computed(() =>
  userInfo.value.avatar || 'data:image/svg+xml,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"><circle cx="50" cy="35" r="18" fill="%23ccc"/><ellipse cx="50" cy="85" rx="32" ry="25" fill="%23ccc"/></svg>'
)

const handleLogout = async () => {
  if (!confirm('确定要退出登录吗？')) return
  try { await userApi.logout() } catch (e) { /* ignore */ }
  userStore.logout()
  router.push('/login')
}

const handleChangePassword = async () => {
  if (!passwordForm.value.oldPassword || !passwordForm.value.newPassword) {
    alert('请填写完整信息')
    return
  }
  if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
    alert('两次输入的密码不一致')
    return
  }
  if (passwordForm.value.newPassword.length < 6) {
    alert('新密码至少6位')
    return
  }
  try {
    await userApi.changePassword({
      oldPassword: passwordForm.value.oldPassword,
      newPassword: passwordForm.value.newPassword
    })
    alert('密码修改成功')
    showPasswordDialog.value = false
    passwordForm.value = { oldPassword: '', newPassword: '', confirmPassword: '' }
  } catch (e) {
    alert(e.message || '修改失败')
  }
}

const handleChangeNickname = async () => {
  if (!nicknameForm.value.nickname || !nicknameForm.value.nickname.trim()) {
    alert('请输入昵称')
    return
  }
  try {
    await userApi.updateUserInfo({ nickname: nicknameForm.value.nickname.trim() })
    userInfo.value.nickname = nicknameForm.value.nickname.trim()
    alert('昵称修改成功')
    showNicknameDialog.value = false
    nicknameForm.value = { nickname: '' }
  } catch (e) {
    alert(e.message || '修改失败')
  }
}

onMounted(async () => {
  if (userStore.isLoggedIn) {
    try { const res = await userApi.getUserInfo(); userInfo.value = res } catch (e) { console.error(e) }
  }
})
</script>

<style scoped>
.user-page { padding: 24px 0 48px; }
.profile-header { background: linear-gradient(135deg, #ff6b35, #ff8c42); border-radius: var(--radius-lg); padding: 32px 40px; color: white; display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; }
.profile-info { display: flex; align-items: center; gap: 16px; }
.profile-avatar { width: 64px; height: 64px; border-radius: 50%; border: 3px solid rgba(255,255,255,0.4); object-fit: cover; }
.profile-name { font-size: 20px; font-weight: 700; margin-bottom: 4px; cursor: pointer; display: inline-flex; align-items: center; gap: 8px; }
.profile-name:hover { opacity: 0.9; }
.edit-icon { font-size: 14px; opacity: 0.7; }
.profile-level { display: inline-block; padding: 3px 12px; background: rgba(255,255,255,0.25); border-radius: 16px; font-size: 12px; font-weight: 500; }
.profile-stats { display: flex; align-items: center; gap: 24px; }
.stat-item { text-align: center; }
.stat-value { font-size: 20px; font-weight: 700; margin-bottom: 3px; }
.stat-label { font-size: 12px; opacity: 0.8; }
.stat-divider { width: 1px; height: 28px; background: rgba(255,255,255,0.3); }
.user-layout { display: flex; gap: 16px; }
.user-main { flex: 1; min-width: 0; }
.section-card { padding: 16px; margin-bottom: 12px; }
.section-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.section-header h3 { font-size: 16px; font-weight: 600; }
.section-link { color: var(--primary-color); font-size: 13px; text-decoration: none; }
.section-link:hover { text-decoration: underline; }
.order-quick-nav { display: grid; grid-template-columns: repeat(5, 1fr); gap: 8px; }
.order-nav-item { display: flex; flex-direction: column; align-items: center; gap: 6px; padding: 12px; border-radius: var(--radius-sm); text-decoration: none; color: var(--text-color); transition: all 0.2s; }
.order-nav-item:hover { background: var(--primary-light); color: var(--primary-color); }
.order-nav-icon { font-size: 24px; }
.order-nav-item span { font-size: 12px; font-weight: 500; }
.menu-grid { display: grid; grid-template-columns: repeat(5, 1fr); gap: 8px; }
.menu-item { display: flex; flex-direction: column; align-items: center; gap: 6px; padding: 14px 10px; border-radius: var(--radius-sm); text-decoration: none; color: var(--text-color); transition: all 0.2s; }
.menu-item:hover { background: var(--primary-light); color: var(--primary-color); }
.menu-icon { font-size: 24px; }
.menu-item span { font-size: 12px; font-weight: 500; }
.user-sidebar { width: 240px; flex-shrink: 0; }
.sidebar-card { padding: 14px; margin-bottom: 12px; }
.sidebar-card h3 { font-size: 14px; font-weight: 600; margin-bottom: 10px; }
.sidebar-link { display: block; padding: 8px 0; color: var(--text-color); text-decoration: none; border-bottom: 1px solid var(--border-color); font-size: 13px; transition: color 0.2s; }
.sidebar-link:last-child { border-bottom: none; }
.sidebar-link:hover { color: var(--primary-color); }
.logout-btn { width: 100%; }
.modal-overlay { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0,0,0,0.5); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.modal-content { background: white; border-radius: 12px; padding: 24px; width: 320px; max-width: 90%; }
.modal-content h3 { margin: 0 0 20px; font-size: 18px; text-align: center; }
.form-group { margin-bottom: 16px; }
.form-group label { display: block; margin-bottom: 6px; font-size: 14px; color: #333; }
.form-group input { width: 100%; padding: 10px 12px; border: 1px solid #ddd; border-radius: 8px; font-size: 14px; box-sizing: border-box; }
.form-group input:focus { outline: none; border-color: var(--primary-color); }
.modal-footer { display: flex; gap: 12px; margin-top: 20px; }
.modal-footer button { flex: 1; padding: 10px; border-radius: 8px; font-size: 14px; cursor: pointer; border: none; }
.btn-primary { background: var(--primary-color); color: white; }
.btn-outline { background: white; border: 1px solid #ddd; color: #333; }
</style>
