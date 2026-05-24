<template>
  <div class="login-page">
    <div class="login-bg">
      <div class="circle circle-1"></div>
      <div class="circle circle-2"></div>
      <div class="circle circle-3"></div>
    </div>

    <div class="login-content">
      <div class="logo-area">
        <div class="logo-icon">
          <span>&#9733;</span>
        </div>
        <h1 class="app-name">AI智能客服电商平台</h1>
        <p class="app-slogan">智能购物，贴心服务</p>
      </div>

      <div class="login-card">
        <div class="tab-bar">
          <div
            v-for="tab in tabs"
            :key="tab.key"
            :class="['tab-item', { active: activeTab === tab.key }]"
            @click="activeTab = tab.key"
          >
            {{ tab.label }}
          </div>
          <div class="tab-indicator" :style="{ transform: activeTab === 'password' ? 'translateX(0)' : 'translateX(100%)' }"></div>
        </div>

        <!-- Password login -->
        <form v-if="activeTab === 'password'" @submit.prevent="onPasswordLogin" class="login-form">
          <div class="form-group">
            <label>用户名</label>
            <div class="input-wrap">
              <span class="input-icon">&#128100;</span>
              <input
                v-model="form.username"
                type="text"
                placeholder="请输入用户名"
                required
              />
            </div>
          </div>
          <div class="form-group">
            <label>密码</label>
            <div class="input-wrap">
              <span class="input-icon">&#128274;</span>
              <input
                v-model="form.password"
                type="password"
                placeholder="请输入密码"
                required
              />
            </div>
          </div>
          <button type="submit" class="login-btn" :disabled="loading">
            {{ loading ? '登录中...' : '登录' }}
          </button>
        </form>

        <!-- Phone login -->
        <form v-else @submit.prevent="onPhoneLogin" class="login-form">
          <div class="form-group">
            <label>手机号</label>
            <div class="input-wrap">
              <span class="input-icon">&#128241;</span>
              <input
                v-model="phoneForm.phone"
                type="tel"
                placeholder="请输入手机号"
                maxlength="11"
                required
              />
            </div>
          </div>
          <div class="form-group">
            <label>验证码</label>
            <div class="code-row">
              <div class="input-wrap code-input">
                <span class="input-icon">&#128273;</span>
                <input
                  v-model="phoneForm.verifyCode"
                  type="text"
                  placeholder="请输入验证码"
                  maxlength="4"
                  required
                />
              </div>
              <button
                type="button"
                class="code-btn"
                :disabled="countdown > 0"
                @click="sendCode"
              >
                {{ countdown > 0 ? countdown + 's' : '获取验证码' }}
              </button>
            </div>
          </div>
          <div class="hint-text">提示：验证码为 8888</div>
          <button type="submit" class="login-btn" :disabled="loading">
            {{ loading ? '登录中...' : '登录/注册' }}
          </button>
        </form>

        <div class="login-footer">
          <span class="register-link" @click="switchToPhoneLogin">
            还没有账号？<strong>验证码快捷注册</strong>
          </span>
        </div>
      </div>

      <div class="guest-entry">
        <button class="guest-btn" @click="enterAsGuest">
          &#128694; 暂不注册，进入商城
        </button>
      </div>

      <div class="agreement">
        登录即表示同意<a href="#">《用户协议》</a>和<a href="#">《隐私政策》</a>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const loading = ref(false)
const activeTab = ref('password')
const countdown = ref(0)

const tabs = [
  { key: 'password', label: '密码登录' },
  { key: 'phone', label: '验证码登录' }
]

const form = reactive({ username: '', password: '' })
const phoneForm = reactive({ phone: '', verifyCode: '' })

const onPasswordLogin = async () => {
  loading.value = true
  try {
    await userStore.login(form)
    router.replace(route.query.redirect || '/home')
  } catch (e) {
    alert(e.message || '登录失败')
  } finally {
    loading.value = false
  }
}

const onPhoneLogin = async () => {
  if (!phoneForm.phone || phoneForm.phone.length !== 11) {
    alert('请输入正确的11位手机号')
    return
  }
  if (!phoneForm.verifyCode || phoneForm.verifyCode.length !== 4) {
    alert('请输入4位验证码')
    return
  }
  loading.value = true
  try {
    await userStore.login({ loginType: 2, phone: phoneForm.phone, verifyCode: phoneForm.verifyCode })
    router.replace(route.query.redirect || '/home')
  } catch (e) {
    alert(e.message || '登录失败')
  } finally {
    loading.value = false
  }
}

const sendCode = () => {
  if (!phoneForm.phone) {
    alert('请先输入手机号')
    return
  }
  if (phoneForm.phone.length !== 11) {
    alert('请输入正确的11位手机号')
    return
  }
  countdown.value = 60
  const t = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) clearInterval(t)
  }, 1000)
  alert('验证码已发送（测试验证码：8888）')
}

const switchToPhoneLogin = () => {
  activeTab.value = 'phone'
}

const enterAsGuest = () => {
  router.push('/home')
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
}

.login-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
}

.circle-1 {
  width: 400px;
  height: 400px;
  top: -100px;
  right: -100px;
}

.circle-2 {
  width: 300px;
  height: 300px;
  bottom: -80px;
  left: -80px;
}

.circle-3 {
  width: 200px;
  height: 200px;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
}

.login-content {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 400px;
  padding: 20px;
}

.logo-area {
  text-align: center;
  margin-bottom: 24px;
}

.logo-icon {
  width: 72px;
  height: 72px;
  margin: 0 auto 14px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 22px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36px;
  color: #fff;
  backdrop-filter: blur(10px);
}

.app-name {
  color: #fff;
  font-size: 24px;
  font-weight: bold;
  margin: 0 0 8px;
}

.app-slogan {
  color: rgba(255, 255, 255, 0.85);
  font-size: 14px;
  margin: 0;
}

.login-card {
  background: #fff;
  border-radius: 20px;
  padding: 28px 24px;
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.15);
}

.tab-bar {
  display: flex;
  position: relative;
  margin-bottom: 24px;
  background: #f0f0f5;
  border-radius: 12px;
  padding: 4px;
}

.tab-item {
  flex: 1;
  text-align: center;
  padding: 10px 0;
  font-size: 14px;
  color: #999;
  cursor: pointer;
  position: relative;
  z-index: 1;
  transition: color 0.3s;
}

.tab-item.active {
  color: #333;
  font-weight: 600;
}

.tab-indicator {
  position: absolute;
  top: 4px;
  left: 4px;
  width: calc(50% - 4px);
  height: calc(100% - 8px);
  background: #fff;
  border-radius: 10px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s ease;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-group label {
  font-size: 13px;
  font-weight: 500;
  color: #444;
}

.input-wrap {
  display: flex;
  align-items: center;
  background: #f5f6fa;
  border: 2px solid transparent;
  border-radius: 12px;
  padding: 0 14px;
  transition: all 0.2s;
}

.input-wrap:focus-within {
  border-color: #667eea;
  background: #fff;
}

.input-icon {
  font-size: 18px;
  margin-right: 10px;
  opacity: 0.6;
}

.input-wrap input {
  flex: 1;
  height: 46px;
  border: none;
  background: transparent;
  font-size: 14px;
  outline: none;
}

.code-row {
  display: flex;
  gap: 10px;
}

.code-input {
  flex: 1;
}

.code-btn {
  flex-shrink: 0;
  padding: 0 18px;
  height: 46px;
  border: none;
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: #fff;
  border-radius: 12px;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  white-space: nowrap;
  transition: opacity 0.2s;
}

.code-btn:hover {
  opacity: 0.9;
}

.code-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.hint-text {
  font-size: 12px;
  color: #999;
  text-align: right;
  margin-top: -8px;
}

.login-btn {
  width: 100%;
  height: 48px;
  margin-top: 8px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border: none;
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
}

.login-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.5);
}

.login-btn:active {
  transform: translateY(0);
}

.login-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
}

.login-footer {
  text-align: center;
  margin-top: 18px;
}

.register-link {
  font-size: 13px;
  color: #999;
  cursor: pointer;
  transition: color 0.2s;
}

.register-link:hover {
  color: #667eea;
}

.register-link strong {
  color: #667eea;
  font-weight: 600;
}

.guest-entry {
  margin-top: 20px;
  text-align: center;
}

.guest-btn {
  background: rgba(255, 255, 255, 0.15);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: #fff;
  padding: 12px 28px;
  border-radius: 12px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
  backdrop-filter: blur(5px);
}

.guest-btn:hover {
  background: rgba(255, 255, 255, 0.25);
  border-color: rgba(255, 255, 255, 0.5);
}

.agreement {
  text-align: center;
  margin-top: 16px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.7);
}

.agreement a {
  color: #fff;
  text-decoration: underline;
}
</style>
