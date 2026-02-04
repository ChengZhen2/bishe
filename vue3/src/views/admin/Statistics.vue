<template>
  <div class="statistics-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">
        <i class="fas fa-chart-line"></i>
        数据监控
      </h2>
      <a-space>
        <a-range-picker
          v-model:value="dateRange"
          @change="handleDateChange"
        />
        <a-button type="primary" @click="handleExport">
          <template #icon>
            <i class="fas fa-download"></i>
          </template>
          导出数据
        </a-button>
      </a-space>
    </div>

    <!-- 数据统计卡片 -->
    <a-row :gutter="16" class="stats-row">
      <a-col :xs="24" :sm="12" :lg="6">
        <a-card class="stat-card" :loading="loading">
          <a-statistic
            title="总用户数"
            :value="statistics.totalUsers"
            :value-style="{ color: '#3f8600' }"
          >
            <template #prefix>
              <i class="fas fa-users"></i>
            </template>
          </a-statistic>
          <div class="stat-sub">今日新增: {{ statistics.todayNewUsers }}</div>
        </a-card>
      </a-col>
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
            :value-style="{ color: '#722ed1' }"
          >
            <template #prefix>
              <i class="fas fa-box"></i>
            </template>
          </a-statistic>
          <div class="stat-sub">待审核: {{ statistics.pendingReview }}</div>
        </a-card>
      </a-col>
    </a-row>

    <!-- 图表区域 -->
    <a-row :gutter="16" class="charts-row">
      <!-- 销售数据图表 -->
      <a-col :xs="24" :lg="12">
        <a-card title="销售数据趋势" :loading="loading">
          <div ref="salesChartRef" style="width: 100%; height: 350px;"></div>
        </a-card>
      </a-col>

      <!-- 用户增长图表 -->
      <a-col :xs="24" :lg="12">
        <a-card title="用户增长趋势" :loading="loading">
          <div ref="userGrowthChartRef" style="width: 100%; height: 350px;"></div>
        </a-card>
      </a-col>
    </a-row>

    <a-row :gutter="16" class="charts-row">
      <!-- 订单状态分布 -->
      <a-col :xs="24" :lg="12">
        <a-card title="订单状态分布" :loading="loading">
          <div ref="orderStatusChartRef" style="width: 100%; height: 350px;"></div>
        </a-card>
      </a-col>

      <!-- 商品分类分布 -->
      <a-col :xs="24" :lg="12">
        <a-card title="商品分类分布" :loading="loading">
          <div ref="categoryChartRef" style="width: 100%; height: 350px;"></div>
        </a-card>
      </a-col>
    </a-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import { message } from 'ant-design-vue'
import * as echarts from 'echarts'
import { getAdminStatistics, getSalesData, getUserGrowthData, exportData } from '@/api/AdminApi'

// 日期格式化辅助函数
const formatDate = (date) => {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

const subtractDays = (date, days) => {
  const result = new Date(date)
  result.setDate(result.getDate() - days)
  return result
}

// 数据
const loading = ref(false)
const dateRange = ref([
  subtractDays(new Date(), 30),
  new Date()
])

const statistics = ref({
  totalUsers: 0,
  todayNewUsers: 0,
  totalOrders: 0,
  todayOrders: 0,
  totalSales: 0,
  todaySales: 0,
  totalProducts: 0,
  pendingReview: 0
})

// 图表引用
const salesChartRef = ref(null)
const userGrowthChartRef = ref(null)
const orderStatusChartRef = ref(null)
const categoryChartRef = ref(null)

// ECharts实例
let salesChart = null
let userGrowthChart = null
let orderStatusChart = null
let categoryChart = null

// 格式化金额
const formatMoney = (value) => {
  if (!value && value !== 0) return '0.00'
  return Number(value).toFixed(2)
}

// 获取统计数据
const fetchStatistics = () => {
  loading.value = true
  const params = {
    startDate: dateRange.value[0] ? formatDate(dateRange.value[0]) : null,
    endDate: dateRange.value[1] ? formatDate(dateRange.value[1]) : null
  }

  getAdminStatistics(params, {
    onSuccess: (data) => {
      statistics.value = data
      loading.value = false
      nextTick(() => {
        initCharts()
      })
    },
    onError: () => {
      loading.value = false
      message.error('获取统计数据失败')
    }
  })
}

// 获取销售数据
const fetchSalesData = () => {
  const params = {
    startDate: dateRange.value[0] ? formatDate(dateRange.value[0]) : null,
    endDate: dateRange.value[1] ? formatDate(dateRange.value[1]) : null
  }

  getSalesData(params, {
    onSuccess: (data) => {
      initSalesChart(data)
    }
  })
}

// 获取用户增长数据
const fetchUserGrowthData = () => {
  const params = {
    startDate: dateRange.value[0] ? formatDate(dateRange.value[0]) : null,
    endDate: dateRange.value[1] ? formatDate(dateRange.value[1]) : null
  }

  getUserGrowthData(params, {
    onSuccess: (data) => {
      initUserGrowthChart(data)
    }
  })
}

// 初始化所有图表
const initCharts = () => {
  fetchSalesData()
  fetchUserGrowthData()
  initOrderStatusChart()
  initCategoryChart()
}

// 初始化销售图表
const initSalesChart = (data) => {
  if (!salesChartRef.value) return
  if (salesChart) {
    salesChart.dispose()
  }
  salesChart = echarts.init(salesChartRef.value)

  const dates = data.map(item => item.date)
  const sales = data.map(item => item.amount)
  const orders = data.map(item => item.count)

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross'
      }
    },
    legend: {
      data: ['销售额', '订单数']
    },
    xAxis: {
      type: 'category',
      data: dates
    },
    yAxis: [
      {
        type: 'value',
        name: '销售额',
        position: 'left',
        axisLabel: {
          formatter: (value) => `¥${value}`
        }
      },
      {
        type: 'value',
        name: '订单数',
        position: 'right'
      }
    ],
    series: [
      {
        name: '销售额',
        type: 'bar',
        yAxisIndex: 0,
        data: sales,
        itemStyle: {
          color: '#cf1322'
        }
      },
      {
        name: '订单数',
        type: 'line',
        yAxisIndex: 1,
        data: orders,
        itemStyle: {
          color: '#1890ff'
        }
      }
    ]
  }

  salesChart.setOption(option)
}

// 初始化用户增长图表
const initUserGrowthChart = (data) => {
  if (!userGrowthChartRef.value) return
  if (userGrowthChart) {
    userGrowthChart.dispose()
  }
  userGrowthChart = echarts.init(userGrowthChartRef.value)

  const dates = data.map(item => item.date)
  const users = data.map(item => item.count)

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
        name: '新增用户',
        type: 'line',
        data: users,
        smooth: true,
        itemStyle: {
          color: '#3f8600'
        },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(63, 134, 0, 0.3)' },
              { offset: 1, color: 'rgba(63, 134, 0, 0.1)' }
            ]
          }
        }
      }
    ]
  }

  userGrowthChart.setOption(option)
}

// 初始化订单状态分布图
const initOrderStatusChart = () => {
  if (!orderStatusChartRef.value) return
  if (orderStatusChart) {
    orderStatusChart.dispose()
  }
  orderStatusChart = echarts.init(orderStatusChartRef.value)

  // 这里应该从统计数据中获取，暂时使用示例数据
  const data = [
    { value: statistics.value.totalOrders * 0.3, name: '已完成' },
    { value: statistics.value.totalOrders * 0.2, name: '已发货' },
    { value: statistics.value.totalOrders * 0.1, name: '已支付' },
    { value: statistics.value.totalOrders * 0.4, name: '其他' }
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

// 初始化分类分布图
const initCategoryChart = () => {
  if (!categoryChartRef.value) return
  if (categoryChart) {
    categoryChart.dispose()
  }
  categoryChart = echarts.init(categoryChartRef.value)

  // 示例数据
  const data = [
    { value: 100, name: '手工艺品' },
    { value: 80, name: '文化用品' },
    { value: 60, name: '纪念品' },
    { value: 40, name: '其他' }
  ]

  const option = {
    tooltip: {
      trigger: 'item'
    },
    series: [
      {
        name: '商品分类',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: '30',
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: data
      }
    ]
  }

  categoryChart.setOption(option)
}

// 日期变化
const handleDateChange = () => {
  fetchStatistics()
}

// 导出数据
const handleExport = () => {
  const params = {
    startDate: dateRange.value[0] ? formatDate(dateRange.value[0]) : null,
    endDate: dateRange.value[1] ? formatDate(dateRange.value[1]) : null
  }

  exportData(params, {
    onSuccess: (blob) => {
      const url = window.URL.createObjectURL(blob)
      const link = document.createElement('a')
      link.href = url
      link.download = `统计数据_${formatDate(new Date())}.xlsx`
      link.click()
      window.URL.revokeObjectURL(url)
      message.success('导出成功')
    },
    onError: () => {
      message.error('导出失败')
    }
  })
}

// 窗口大小改变时重新调整图表
const handleResize = () => {
  salesChart?.resize()
  userGrowthChart?.resize()
  orderStatusChart?.resize()
  categoryChart?.resize()
}

onMounted(() => {
  fetchStatistics()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  salesChart?.dispose()
  userGrowthChart?.dispose()
  orderStatusChart?.dispose()
  categoryChart?.dispose()
})
</script>

<style scoped>
.statistics-page {
  padding: 24px;
  background: #faf8f3;
  min-height: 100vh;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  flex-wrap: wrap;
  gap: 16px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #2c2c2c;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 12px;
}

.page-title i {
  color: #8b4513;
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

:deep(.ant-btn-primary) {
  background: linear-gradient(135deg, #8b4513 0%, #a0522d 100%);
  border: none;
}
</style>
