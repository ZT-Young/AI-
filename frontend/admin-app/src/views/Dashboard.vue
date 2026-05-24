<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6" v-for="stat in stats" :key="stat.title">
        <el-card shadow="hover" class="stat-card" @click="handleStatClick(stat.route)">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-title">{{ stat.title }}</div>
              <div class="stat-value">{{ stat.value }}</div>
              <div class="stat-change" :class="stat.up ? 'up' : 'down'">
                {{ stat.up ? '+' : '' }}{{ stat.change }}%
              </div>
            </div>
            <el-icon :size="40" :color="stat.color">
              <component :is="stat.icon" />
            </el-icon>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="16">
        <el-card>
          <template #header>
            <span>销售趋势</span>
          </template>
          <div ref="salesChart" style="height: 400px"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>客服数据</span>
          </template>
          <div class="cs-stats">
            <div class="cs-stat-item" v-for="item in csStats" :key="item.label">
              <span class="cs-label">{{ item.label }}</span>
              <span class="cs-value">{{ item.value }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>待处理事项</span>
          </template>
          <el-table :data="pendingItems" style="width: 100%">
            <el-table-column prop="type" label="类型" width="100" />
            <el-table-column prop="content" label="内容" />
            <el-table-column prop="count" label="数量" width="80" />
            <el-table-column label="操作" width="100">
              <template #default>
                <el-button type="primary" link>处理</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>高频问题排行</span>
          </template>
          <el-table :data="topQuestions" style="width: 100%">
            <el-table-column type="index" label="排名" width="60" />
            <el-table-column prop="question" label="问题" />
            <el-table-column prop="count" label="咨询次数" width="100" />
            <el-table-column prop="rate" label="解决率" width="80" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, markRaw } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { User, ShoppingCart, Money, ChatDotRound } from '@element-plus/icons-vue'
import api from '@/api'

const router = useRouter()
const salesChart = ref(null)
const dashboardData = ref({})

const stats = ref([
  { title: '今日用户', value: '0', change: 0, up: true, color: '#409eff', icon: markRaw(User), route: '/user/list' },
  { title: '今日订单', value: '0', change: 0, up: true, color: '#67c23a', icon: markRaw(ShoppingCart), route: '/order/list' },
  { title: '今日销售额', value: '¥0', change: 0, up: true, color: '#e6a23c', icon: markRaw(Money), route: '/order/list' },
  { title: '客服咨询', value: '0', change: 0, up: false, color: '#f56c6c', icon: markRaw(ChatDotRound), route: '/cs/stats' }
])

const handleStatClick = (route) => {
  if (route) {
    router.push(route)
  }
}

const csStats = ref([
  { label: '今日咨询量', value: '0' },
  { label: 'AI解决率', value: '0%' },
  { label: '平均响应时间', value: '0秒' },
  { label: '满意度', value: '0/5' },
  { label: '在线客服', value: '0人' },
  { label: '待处理工单', value: '0' }
])

const pendingItems = ref([
  { type: '商家审核', content: '0家商家待审核', count: 0 },
  { type: '退款申请', content: '0个退款待处理', count: 0 },
  { type: '投诉工单', content: '0个投诉待处理', count: 0 },
  { type: '商品审核', content: '0个商品待审核', count: 0 }
])

const topQuestions = ref([
  { question: '如何申请退款？', count: 0, rate: '0%' },
  { question: '物流到哪了？', count: 0, rate: '0%' },
  { question: '支持哪些支付方式？', count: 0, rate: '0%' },
  { question: '如何开发票？', count: 0, rate: '0%' },
  { question: '商品质量问题', count: 0, rate: '0%' }
])

const fetchDashboard = async () => {
  try {
    const res = await api.get('/admin/dashboard')
    if (res.code === 200) {
      dashboardData.value = res.data
      updateStats()
    }
  } catch (error) {
    console.error('Failed to fetch dashboard:', error)
  }
}

const updateStats = () => {
  const data = dashboardData.value
  stats.value[0].value = (data.todayUsers || 0).toLocaleString()
  stats.value[1].value = (data.todayOrders || 0).toLocaleString()
  stats.value[2].value = '¥' + (data.todaySales || 0).toLocaleString()
  stats.value[3].value = (data.todayCs || 0).toLocaleString()

  csStats.value[0].value = (data.todayCs || 0).toString()
  pendingItems.value[0].count = data.pendingMerchants || 0
  pendingItems.value[0].content = `${data.pendingMerchants || 0}家商家待审核`
}

onMounted(() => {
  fetchDashboard()
  initSalesChart()
})

const initSalesChart = async () => {
  const chart = echarts.init(salesChart.value)

  try {
    const res = await api.get('/admin/sales-trend')
    if (res.code === 200) {
      const { dates, salesAmount, orderCounts } = res.data
      const option = {
        tooltip: { trigger: 'axis' },
        legend: { data: ['销售额', '订单量'] },
        xAxis: { type: 'category', data: dates },
        yAxis: [
          { type: 'value', name: '销售额(元)' },
          { type: 'value', name: '订单量', position: 'right' }
        ],
        series: [
          {
            name: '销售额',
            type: 'line',
            smooth: true,
            data: salesAmount,
            itemStyle: { color: '#409eff' }
          },
          {
            name: '订单量',
            type: 'bar',
            yAxisIndex: 1,
            data: orderCounts,
            itemStyle: { color: '#67c23a' }
          }
        ]
      }
      chart.setOption(option)
    }
  } catch (error) {
    console.error('Failed to fetch sales trend:', error)
  }
}
</script>

<style scoped>
.stat-card {
  cursor: pointer;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

.stat-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-title {
  font-size: 14px;
  color: #909399;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  margin: 10px 0;
}

.stat-change {
  font-size: 12px;
}

.stat-change.up {
  color: #67c23a;
}

.stat-change.down {
  color: #f56c6c;
}

.cs-stats {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

.cs-stat-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 4px;
}

.cs-label {
  font-size: 13px;
  color: #606266;
}

.cs-value {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
}
</style>
