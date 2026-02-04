<template>
  <div class="order-list-page">
    <!-- 页面标题 -->
    <div class="scroll-header">
      <div class="scroll-header-content">
        <h1 class="scroll-header-title">订单管理</h1>
        <p class="scroll-header-subtitle">查看订单状态 · 处理订单 · 发货管理</p>
        <div class="scroll-header-seal">订单</div>
      </div>
    </div>

    <!-- 订单状态筛选 -->
    <div class="order-tabs">
      <a-radio-group v-model:value="currentStatus" button-style="solid" @change="handleStatusChange">
        <a-radio-button :value="null">全部订单</a-radio-button>
        <a-radio-button :value="1">已支付</a-radio-button>
        <a-radio-button :value="2">已发货</a-radio-button>
        <a-radio-button :value="3">已完成</a-radio-button>
        <a-radio-button :value="4">已关闭</a-radio-button>
      </a-radio-group>
    </div>

    <!-- 订单列表 -->
    <div class="order-list">
      <a-card v-for="order in orderList" :key="order.id" class="order-card">
        <div class="order-header">
          <span class="order-no">订单号: {{ order.orderNo }}</span>
          <a-tag :color="getStatusColor(order.status)">{{ order.statusName }}</a-tag>
        </div>

        <div class="order-content">
          <div class="order-product">
            <span class="product-title">{{ order.mainProductTitle }}</span>
            <span class="product-count">共{{ order.itemCount }}件商品</span>
          </div>

          <div class="order-amount">
            <span class="amount-label">实付金额:</span>
            <span class="amount-value">¥{{ order.payAmount }}</span>
          </div>

          <div class="order-actions">
            <a-button type="link" @click="viewOrderDetail(order.id)">查看详情</a-button>
            <a-button
              v-if="order.status === 1"
              type="primary"
              size="small"
              @click="handleShipOrder(order)"
            >
              发货
            </a-button>
          </div>
        </div>

        <div class="order-footer">
          <span class="order-time">下单时间: {{ formatDate(order.createTime) }}</span>
          <span v-if="order.logisticsNo" class="logistics-no">
            物流单号: {{ order.logisticsNo }}
          </span>
        </div>
      </a-card>

      <a-empty v-if="orderList.length === 0" description="暂无订单" />
    </div>

    <!-- 分页 -->
    <div class="pagination" v-if="total > 0">
      <a-pagination
        v-model:current="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        show-size-changer
        @change="loadOrderList"
      />
    </div>

    <!-- 发货对话框 -->
    <a-modal
      v-model:open="shipModalVisible"
      title="订单发货"
      @ok="handleShipSubmit"
      @cancel="handleShipCancel"
    >
      <a-form :model="shipForm" :label-col="{ span: 6 }" :wrapper-col="{ span: 18 }">
        <a-form-item label="订单号">
          <a-input :value="currentOrder?.orderNo" disabled />
        </a-form-item>
        <a-form-item
          label="物流单号"
          :rules="[{ required: true, message: '请输入物流单号' }]"
        >
          <a-input
            v-model:value="shipForm.logisticsNo"
            placeholder="请输入物流单号"
          />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { getSellerOrderPage, shipOrder } from '@/api/SellerApi'
import '@/styles/scroll-header.css'

const router = useRouter()

// 数据
const orderList = ref([])
const currentStatus = ref(null)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const shipModalVisible = ref(false)
const currentOrder = ref(null)
const shipForm = reactive({
  logisticsNo: ''
})

// 加载订单列表
const loadOrderList = () => {
  const params = {
    current: currentPage.value,
    size: pageSize.value
  }

  if (currentStatus.value !== null) {
    params.status = currentStatus.value
  }

  getSellerOrderPage(params, {
    onSuccess: (res) => {
      orderList.value = res.records || []
      total.value = res.total || 0
    }
  })
}

// 状态改变
const handleStatusChange = () => {
  currentPage.value = 1
  loadOrderList()
}

// 查看详情
const viewOrderDetail = (orderId) => {
  router.push(`/seller/orders/${orderId}`)
}

// 发货
const handleShipOrder = (order) => {
  currentOrder.value = order
  shipForm.logisticsNo = ''
  shipModalVisible.value = true
}

// 提交发货
const handleShipSubmit = () => {
  if (!shipForm.logisticsNo) {
    message.warning('请输入物流单号')
    return
  }

  shipOrder(currentOrder.value.id, shipForm.logisticsNo, {
    successMsg: '发货成功',
    onSuccess: () => {
      shipModalVisible.value = false
      loadOrderList()
    }
  })
}

// 取消发货
const handleShipCancel = () => {
  shipModalVisible.value = false
  currentOrder.value = null
  shipForm.logisticsNo = ''
}

// 获取状态颜色
const getStatusColor = (status) => {
  const colorMap = {
    0: 'orange',
    1: 'blue',
    2: 'cyan',
    3: 'green',
    4: 'default'
  }
  return colorMap[status] || 'default'
}

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

onMounted(() => {
  loadOrderList()
})
</script>


<style scoped>
.order-list-page {
  min-height: 100vh;
  background: #faf8f3;
}

.order-tabs {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px 20px;
}

.order-tabs :deep(.ant-radio-button-wrapper) {
  border-color: #e8e8e8;
  color: #666;
  font-weight: 500;
}

.order-tabs :deep(.ant-radio-button-wrapper:hover) {
  color: #8b4513;
}

.order-tabs :deep(.ant-radio-button-wrapper-checked) {
  background: linear-gradient(135deg, #8b4513 0%, #a0522d 100%);
  border-color: #8b4513;
  color: #fff;
}

.order-list {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px 40px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.order-card {
  transition: all 0.3s;
  box-shadow: 0 4px 12px rgba(139, 69, 19, 0.08);
  border: 1px solid #e8e8e8;
}

.order-card:hover {
  box-shadow: 0 8px 20px rgba(139, 69, 19, 0.15);
  transform: translateY(-2px);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 14px;
  border-bottom: 2px solid #e8e8e8;
  margin-bottom: 14px;
}

.order-no {
  font-size: 15px;
  color: #666;
  font-weight: 500;
}

.order-content {
  display: grid;
  grid-template-columns: 1fr auto auto;
  gap: 20px;
  align-items: center;
  padding: 14px 0;
}

.order-product {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.product-title {
  font-size: 17px;
  font-weight: 600;
  color: #2c2c2c;
  letter-spacing: 0.5px;
}

.product-count {
  font-size: 14px;
  color: #999;
}

.order-amount {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
}

.amount-label {
  font-size: 13px;
  color: #999;
  font-weight: 500;
}

.amount-value {
  font-size: 22px;
  font-weight: 700;
  color: #8b4513;
}

.order-actions {
  display: flex;
  gap: 10px;
}

.order-actions :deep(.ant-btn-link) {
  color: #8b4513;
}

.order-actions :deep(.ant-btn-link:hover) {
  color: #a0522d;
}

.order-actions :deep(.ant-btn-primary) {
  background: linear-gradient(135deg, #8b4513 0%, #a0522d 100%);
  border: none;
  font-weight: 500;
}

.order-actions :deep(.ant-btn-primary:hover) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(139, 69, 19, 0.4);
}

.order-footer {
  padding-top: 14px;
  border-top: 2px solid #e8e8e8;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.order-time {
  font-size: 13px;
  color: #999;
}

.logistics-no {
  font-size: 13px;
  color: #666;
  font-weight: 500;
}

.pagination {
  max-width: 1200px;
  margin: 0 auto 40px;
  padding: 0 20px;
  display: flex;
  justify-content: center;
}

.pagination :deep(.ant-pagination-item-active) {
  border-color: #8b4513;
  background: #8b4513;
}

.pagination :deep(.ant-pagination-item-active a) {
  color: #fff;
}
</style>
