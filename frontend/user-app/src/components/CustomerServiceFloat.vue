<template>
  <div v-if="showFloat" class="cs-float" @click="openCs" title="Customer Service">
    <span class="cs-float-icon">&#128172;</span>
    <span class="cs-float-text">客服</span>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const showFloat = ref(true)

const openCs = () => {
  router.push('/customer-service')
}
</script>

<style scoped>
.cs-float {
  position: fixed;
  right: 20px;
  bottom: 64px;
  width: 48px;
  height: 48px;
  background: linear-gradient(135deg, #ff6b35, #ff8c42);
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: white;
  box-shadow: 0 4px 16px rgba(255, 107, 53, 0.4);
  z-index: 999;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.cs-float:hover {
  transform: scale(1.1);
  box-shadow: 0 6px 24px rgba(255, 107, 53, 0.5);
}

.cs-float-icon {
  font-size: 18px;
  line-height: 1;
}

.cs-float-text {
  font-size: 9px;
  margin-top: 1px;
}
</style>
