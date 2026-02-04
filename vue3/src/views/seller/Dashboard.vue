<template>
  <div class="dashboard">
    <!-- 欢迎卡片 -->
    <a-card class="welcome-card">
      <template #title>
        <div class="welcome-header">
          <a-avatar :size="64" :src="avatarUrl">
            {{ sellerInfo?.name?.charAt(0) || 'S' }}
          </a-avatar>
          <div class="welcome-info">
            <h2>欢迎回来, {{ sellerInfo?.name || sellerInfo?.username || '商家' }}</h2>
            <p>{{ shopName }}</p>
          </div>
        </div>
      </template>
    </a-card>

    <!-- 数据统计卡片 -->
    <a-row :gutter="16" class="stats-row">
      <a-col :xs="24" :sm="12" :lg="6">
        <a-card class="stat-card" :loading="loading">
          <a-statistic
            title="总订单数"
            :value="statistics.totalOrders"
            :value-style="{ color: '#1890ff' }"
          >
            <template #prefix>
              <i class="fas fa-shopping-cart"></i>
            </template>
          </a-statistic>
          <div class="stat-sub">今日订单: {{ statistics.todayOrders }}</div>
        </a-card>
      </a-col>
      <a-col :xs="24" :sm="12" :lg="6">
        <a-card class="stat-card" :loading="loading">
          <a-statistic
            title="总销售额"
            :value="statistics.totalSales"
            :precision="2"
            prefix="¥"
            :value-style="{ color: '#cf1322' }"
          >
            <template #prefix>
              <i class="fas fa-dollar-sign"></i>
            </template>
          </a-statistic>
          <div class="stat-sub">今日销售: ¥{{ formatMoney(statistics.todaySales) }}</div>
        </a-card>
      </a-col>
      <a-col :xs="24" :sm="12" :lg="6">
        <a-card class="stat-card" :loading="loading">
          <a-statistic
            title="商品总数"
            :value="statistics.totalProducts"
            :value-style="{ color: '#3f8600' }"
          >
            <template #prefix>
              <i class="fas fa-box"></i>
            </template>
          </a-statistic>
          <div class="stat-sub">已上架: {{ statistics.onShelfProducts }}</div>
        </a-card>
      </a-col>
      <a-col :xs="24" :sm="12" :lg="6">
        <a-card class="stat-card" :loading="loading">
          <a-statistic
            title="待发货订单"
            :value="statistics.pendingShipOrders"
            :value-style="{ color: '#722ed1' }"
          >
            <template #prefix>
              <i class="fas fa-truck"></i>
            </template>
          </a-statistic>
          <div class="stat-sub">待处理: {{ statistics.pendingShipOrders }}单</div>
        </a-card>
      </a-col>
    </a-row>

    <!-- 图表区域 -->
    <a-row :gutter="16" class="charts-row">
      <!-- 订单趋势图 -->
      <a-col :xs="24" :lg="12">
        <a-card title="近7天订单趋势" :loading="loading">
          <div ref="orderChartRef" style="width: 100%; height: 300px;"></div>
        </a-card>
      </a-col>

      <!-- 销售趋势图 -->
      <a-col :xs="24" :lg="12">
        <a-card title="近7天销售趋势" :loading="loading">
          <div ref="salesChartRef" style="width: 100%; height: 300px;"></div>
        </a-card>
      </a-col>
    </a-row>

    <a-row :gutter="16" class="charts-row">
      <!-- 订单状态分布 -->
      <a-col :xs="24" :lg="12">
        <a-card title="订单状态分布" :loading="loading">
          <div ref="orderStatusChartRef" style="width: 100%; height: 300px;"></div>
        </a-card>
      </a-col>

      <!-- 商品销售排行 -->
      <a-col :xs="24" :lg="12">
        <a-card title="商品销售排行" :loading="loading">
          <div ref="productRankChartRef" style="width: 100%; height: 300px;"></div>
        </a-card>
      </a-col>
    </a-row>
  </div>
</template>

<script setup>
import { computed, ref, onMounted, onUnmounted, nextTick } from 'vue'
import { useUserStore } from '@/store/user'
import { useSellerStore } from '@/store/seller'
import { message } from 'ant-design-vue'
import * as echarts from 'echarts'
import { getSalesStatistics, getSalesTrend } from '@/api/SellerApi'
import { API_BASE_URL } from '@/config/api'

const userStore = useUserStore()
const sellerStore = useSellerStore()

const sellerInfo = computed(() => userStore.userInfo)
const shopName = computed(() => sellerStore.shopName)
const avatarUrl = computed(() => {
  const avatar = sellerInfo.value?.avatar
  if (!avatar) return ''
  // 如果是完整URL，直接返回
  if (avatar.startsWith('http://') || avatar.startsWith('https://')) {
    return avatar
  }
  // 如果是相对路径，拼接API基础URL
  if (avatar.startsWith('/')) {
    return `${API_BASE_URL}${avatar}`
  }
  // 如果是文件路径，使用文件预览接口
  return avatar
})

// 统计数据
const loading = ref(false)
const statistics = ref({
  totalOrders: 0,
  todayOrders: 0,
  totalSales: 0,
  todaySales: 0,
  totalProducts: 0,
  onShelfProducts: 0,
  pendingShipOrders: 0,
  orderStatusDistribution: {},
  last7DaysOrders: [],
  last7DaysSales: [],
  productRank: []
})

// 图表引用
const orderChartRef = ref(null)
const salesChartRef = ref(null)
const orderStatusChartRef = ref(null)
const productRankChartRef = ref(null)

// ECharts实例
let orderChart = null
let salesChart = null
let orderStatusChart = null
let productRankChart = null

// 格式化金额
const formatMoney = (value) => {
  if (!value && value !== 0) return '0.00'
  return Number(value).toFixed(2)
}

// 获取统计数据
const fetchStatistics = () => {
  loading.value = true
  getSalesStatistics(null, {
    onSuccess: (data) => {
      statistics.value = {
        ...statistics.value,
        ...data
      }
      loading.value = false
      nextTick(() => {
        initCharts()
      })
    },
    onError: (error) => {
      console.error('获取统计数据失败:', error)
      // 如果API不存在或失败，使用默认值
      statistics.value = {
        totalOrders: 0,
        todayOrders: 0,
        totalSales: 0,
        todaySales: 0,
        totalProducts: 0,
        onShelfProducts: 0,
        pendingShipOrders: 0,
        orderStatusDistribution: {},
        last7DaysOrders: [],
        last7DaysSales: [],
        productRank: []
      }
      loading.value = false
    },
    showDefaultMsg: false // 不显示默认错误消息
  })
}

// 获取趋势数据
const fetchTrendData = () => {
  getSalesTrend({ days: 7 }, {
    onSuccess: (data) => {
      if (data && data.orders) {
        statistics.value.last7DaysOrders = data.orders
      }
      if (data && data.sales) {
        statistics.value.last7DaysSales = data.sales
      }
      nextTick(() => {
        initCharts()
      })
    },
    onError: (error) => {
      console.warn('获取趋势数据失败:', error)
      // 使用默认空数据
      statistics.value.last7DaysOrders = []
      statistics.value.last7DaysSales = []
      nextTick(() => {
        initCharts()
      })
    },
    showDefaultMsg: false // 不显示默认错误消息
  })
}

// 初始化所有图表
const initCharts = () => {
  initOrderChart()
  initSalesChart()
  initOrderStatusChart()
  initProductRankChart()
}

// 初始化订单趋势图
const initOrderChart = () => {
  if (!orderChartRef.value) return
  if (orderChart) {
    orderChart.dispose()
  }
  orderChart = echarts.init(orderChartRef.value)

  const orders = statistics.value.last7DaysOrders || []
  const dates = orders.length > 0 ? orders.map(item => item.date || item.dateStr || '') : []
  const values = orders.length > 0 ? orders.map(item => item.count || item.value || 0) : []

  const option = {
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: dates
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '订单数',
        type: 'line',
        data: values,
        smooth: true,
        itemStyle: {
          color: '#1890ff'
        },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(24, 144, 255, 0.3)' },
              { offset: 1, color: 'rgba(24, 144, 255, 0.1)' }
            ]
          }
        }
      }
    ]
  }

  orderChart.setOption(option)
}

// 初始化销售趋势图
const initSalesChart = () => {
  if (!salesChartRef.value) return
  if (salesChart) {
    salesChart.dispose()
  }
  salesChart = echarts.init(salesChartRef.value)

  const sales = statistics.value.last7DaysSales || []
  const dates = sales.length > 0 ? sales.map(item => item.date || item.dateStr || '') : []
  const values = sales.length > 0 ? sales.map(item => item.amount || item.value || 0) : []

  const option = {
    tooltip: {
      trigger: 'axis',
      formatter: (params) => {
        const param = params[0]
        return `${param.name}<br/>销售额: ¥${param.value.toFixed(2)}`
      }
    },
    xAxis: {
      type: 'category',
      data: dates
    },
    yAxis: {
      type: 'value',
      axisLabel: {
        formatter: (value) => `¥${value}`
      }
    },
    series: [
      {
        name: '销售额',
        type: 'bar',
        data: values,
        itemStyle: {
          color: '#cf1322'
        }
      }
    ]
  }

  salesChart.setOption(option)
}

// 初始化订单状态分布图
const initOrderStatusChart = () => {
  if (!orderStatusChartRef.value) return
  if (orderStatusChart) {
    orderStatusChart.dispose()
  }
  orderStatusChart = echarts.init(orderStatusChartRef.value)

  const statusMap = statistics.value.orderStatusDistribution || {}
  const data = [
    { value: statusMap.paid || 0, name: '已支付' },
    { value: statusMap.shipped || 0, name: '已发货' },
    { value: statusMap.completed || 0, name: '已完成' },
    { value: statusMap.closed || 0, name: '已关闭' }
  ]

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left'
    },
    series: [
      {
        name: '订单状态',
        type: 'pie',
        radius: '50%',
        data: data,
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }
    ]
  }

  orderStatusChart.setOption(option)
}

// 初始化商品销售排行图
const initProductRankChart = () => {
  if (!productRankChartRef.value) return
  if (productRankChart) {
    productRankChart.dispose()
  }
  productRankChart = echarts.init(productRankChartRef.value)

  const rankData = statistics.value.productRank || []
  const products = rankData.map(item => item.title)
  const sales = rankData.map(item => item.sales)

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    xAxis: {
      type: 'value'
    },
    yAxis: {
      type: 'category',
      data: products
    },
    series: [
      {
        name: '销售量',
        type: 'bar',
        data: sales,
        itemStyle: {
          color: '#722ed1'
        }
      }
    ]
  }

  productRankChart.setOption(option)
}

// 窗口大小改变时重新调整图表
const handleResize = () => {
  orderChart?.resize()
  salesChart?.resize()
  orderStatusChart?.resize()
  productRankChart?.resize()
}

onMounted(() => {
  try {
    fetchStatistics()
    fetchTrendData()
    window.addEventListener('resize', handleResize)
  } catch (error) {
    console.error('Dashboard初始化失败:', error)
    message.error('页面加载失败，请刷新重试')
  }
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  orderChart?.dispose()
  salesChart?.dispose()
  orderStatusChart?.dispose()
  productRankChart?.dispose()
})
</script>

<style scoped>
.dashboard {
  min-height: 100vh;
  background: #faf8f3;
  padding: 24px;
}

.welcome-card {
  margin-bottom: 24px;
  box-shadow: 0 4px 12px rgba(139, 69, 19, 0.08);
  border: 1px solid #e8e8e8;
}

.welcome-header {
  display: flex;
  align-items: center;
  gap: 20px;
}

.welcome-info h2 {
  margin: 0 0 8px 0;
  font-size: 24px;
  font-weight: 600;
  color: #2c2c2c;
}

.welcome-info p {
  margin: 0;
  color: #666;
  font-size: 14px;
}

.stats-row {
  margin-bottom: 24px;
}

.stat-card {
  box-shadow: 0 4px 12px rgba(139, 69, 19, 0.08);
  border: 1px solid #e8e8e8;
}

.stat-sub {
  margin-top: 8px;
  font-size: 14px;
  color: #999;
}

.charts-row {
  margin-bottom: 24px;
}

.charts-row :deep(.ant-card) {
  box-shadow: 0 4px 12px rgba(139, 69, 19, 0.08);
  border: 1px solid #e8e8e8;
}

.charts-row :deep(.ant-card-head-title) {
  font-weight: 600;
  color: #2c2c2c;
  letter-spacing: 1px;
}
</style>
