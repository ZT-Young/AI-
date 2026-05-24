<template>
  <div class="cs-page">
    <header class="cs-header">
      <div class="cs-header-inner">
        <router-link to="/home" class="cs-logo">
          <span class="logo-icon">&#9733;</span>
          <span>AI智能客服</span>
        </router-link>
        <router-link to="/home" class="btn btn-outline btn-sm">返回商城</router-link>
      </div>
    </header>

    <div class="cs-body">
      <div class="chat-container">
        <div class="message-list" ref="messageListRef">
          <div class="message-item system-message" v-if="messages.length === 0">
            <div class="message-bubble">
              <p>欢迎使用AI智能客服！</p>
              <p>请问有什么可以帮助您？</p>
            </div>
          </div>

          <div
            v-for="msg in messages"
            :key="msg.id"
            :class="['message-item', msg.senderType === 1 ? 'message-right' : 'message-left']"
          >
            <div class="message-content">
              <div class="message-bubble">
                <span>{{ msg.content }}</span>
              </div>
              <div class="message-time">{{ formatTime(msg.createTime) }}</div>
            </div>
          </div>

          <div v-if="aiTyping" class="message-item message-left">
            <div class="message-content">
              <div class="message-bubble typing">
                <span class="dot"></span>
                <span class="dot"></span>
                <span class="dot"></span>
              </div>
            </div>
          </div>
        </div>

        <div class="quick-actions">
          <button class="quick-action" @click="sendQuickMessage('你好')">你好</button>
          <button class="quick-action" @click="sendQuickMessage('查询订单')">查询订单</button>
          <button class="quick-action" @click="sendQuickMessage('申请退款')">申请退款</button>
          <button class="quick-action" @click="sendQuickMessage('转人工')">转人工</button>
        </div>

        <div class="input-area">
          <input
            v-model="inputMessage"
            type="text"
            placeholder="请输入您的问题..."
            @keyup.enter="sendMessage"
          />
          <button class="send-btn" @click="sendMessage" :disabled="!inputMessage.trim()">发送</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { csApi } from '@/api'
import dayjs from 'dayjs'

const messageListRef = ref(null)
const sessionId = ref(null)
const messages = ref([])
const inputMessage = ref('')
const aiTyping = ref(false)

const formatTime = (time) => {
  return dayjs(time).format('HH:mm')
}

const scrollToBottom = () => {
  nextTick(() => {
    if (messageListRef.value) {
      messageListRef.value.scrollTop = messageListRef.value.scrollHeight
    }
  })
}

const initSession = async () => {
  try {
    const res = await csApi.createSession({})
    sessionId.value = res.id
    messages.value = res.messages || []
    scrollToBottom()
  } catch (e) {
    console.error('创建会话失败:', e)
  }
}

const sendMessage = async () => {
  if (!inputMessage.value.trim()) return

  const content = inputMessage.value.trim()
  inputMessage.value = ''

  messages.value.push({
    id: Date.now(),
    senderType: 1,
    content,
    contentType: 1,
    createTime: new Date().toISOString()
  })
  scrollToBottom()

  aiTyping.value = true

  try {
    await csApi.sendMessage({
      sessionId: sessionId.value,
      content,
      contentType: 1
    })

    setTimeout(async () => {
      aiTyping.value = false
      const sessionDetail = await csApi.getSessionDetail(sessionId.value)
      messages.value = sessionDetail.messages || []
      scrollToBottom()
    }, 500)
  } catch (e) {
    aiTyping.value = false
    console.error('发送消息失败:', e)
  }
}

const sendQuickMessage = (message) => {
  inputMessage.value = message
  sendMessage()
}

onMounted(() => {
  initSession()
})
</script>

<style scoped>
.cs-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f5f5;
}
.cs-header {
  background: white;
  border-bottom: 1px solid #eee;
  padding: 12px 16px;
}
.cs-header-inner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  max-width: 800px;
  margin: 0 auto;
}
.cs-logo {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 16px;
  font-weight: 700;
  color: #ff6b35;
  text-decoration: none;
}
.cs-body {
  flex: 1;
  display: flex;
  flex-direction: column;
  max-width: 800px;
  margin: 0 auto;
  width: 100%;
  padding: 16px;
  box-sizing: border-box;
}
.chat-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: white;
  border-radius: 12px;
  overflow: hidden;
}
.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  max-height: 500px;
}
.message-item {
  margin-bottom: 16px;
  display: flex;
}
.message-right {
  justify-content: flex-end;
}
.message-left {
  justify-content: flex-start;
}
.message-content {
  max-width: 70%;
}
.message-bubble {
  padding: 10px 14px;
  border-radius: 12px;
  font-size: 14px;
  line-height: 1.5;
}
.message-right .message-bubble {
  background: #ff6b35;
  color: white;
  border-bottom-right-radius: 4px;
}
.message-left .message-bubble {
  background: #f0f0f0;
  color: #333;
  border-bottom-left-radius: 4px;
}
.system-message .message-bubble {
  background: #e8f4fd;
  color: #1976d2;
  text-align: center;
}
.message-time {
  font-size: 11px;
  color: #999;
  margin-top: 4px;
}
.message-right .message-time {
  text-align: right;
}
.typing {
  display: flex;
  gap: 4px;
  padding: 12px 16px;
}
.dot {
  width: 8px;
  height: 8px;
  background: #999;
  border-radius: 50%;
  animation: bounce 1.4s infinite ease-in-out;
}
.dot:nth-child(1) { animation-delay: -0.32s; }
.dot:nth-child(2) { animation-delay: -0.16s; }
@keyframes bounce {
  0%, 80%, 100% { transform: scale(0); }
  40% { transform: scale(1); }
}
.quick-actions {
  display: flex;
  gap: 8px;
  padding: 12px 16px;
  border-top: 1px solid #eee;
  flex-wrap: wrap;
}
.quick-action {
  padding: 6px 12px;
  border: 1px solid #ff6b35;
  border-radius: 16px;
  background: white;
  color: #ff6b35;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
}
.quick-action:hover {
  background: #ff6b35;
  color: white;
}
.input-area {
  display: flex;
  gap: 8px;
  padding: 12px 16px;
  border-top: 1px solid #eee;
  background: white;
}
.input-area input {
  flex: 1;
  padding: 10px 14px;
  border: 1px solid #ddd;
  border-radius: 20px;
  font-size: 14px;
  outline: none;
}
.input-area input:focus {
  border-color: #ff6b35;
}
.send-btn {
  padding: 10px 20px;
  background: #ff6b35;
  color: white;
  border: none;
  border-radius: 20px;
  font-size: 14px;
  cursor: pointer;
}
.send-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}
.btn {
  padding: 6px 14px;
  border-radius: 6px;
  font-size: 13px;
  text-decoration: none;
  cursor: pointer;
}
.btn-outline {
  border: 1px solid #ddd;
  background: white;
  color: #333;
}
</style>
