<template>
  <div class="review-list-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">
        <i class="fas fa-clipboard-check"></i>
        商品审核
      </h2>
    </div>

    <a-card class="box-card">
      <!-- 筛选栏 -->
      <div class="filter-bar">
        <a-space :size="[16, 16]" wrap>
          <a-select
            v-model:value="filter.status"
            placeholder="审核状态"
            style="width: 150px"
            allow-clear
            @change="handleFilter"
          >
            <a-select-option value="PENDING">待审核</a-select-option>
            <a-select-option value="APPROVED">已通过</a-select-option>
            <a-select-option value="REJECTED">已驳回</a-select-option>
          </a-select>

          <a-input
            v-model:value="filter.keyword"
            placeholder="搜索商品名称"
            style="width: 200px"
            allow-clear
            @pressEnter="handleFilter"
          >
            <template #prefix>
              <i class="fas fa-search"></i>
            </template>
          </a-input>

          <a-button type="primary" @click="handleFilter">
            <template #icon>
              <i class="fas fa-search"></i>
            </template>
            搜索
          </a-button>

          <a-button @click="handleReset">
            <template #icon>
              <i class="fas fa-redo"></i>
            </template>
            重置
          </a-button>
        </a-space>
      </div>

      <!-- 商品列表 -->
      <a-table
        :columns="columns"
        :data-source="reviewList"
        :loading="loading"
        :pagination="pagination"
        :row-key="record => record.id"
        :scroll="{ x: 1400 }"
        @change="handleTableChange"
      >
        <template #bodyCell="{ column, record }">
          <!-- 商品封面 -->
          <template v-if="column.key === 'cover'">
            <img
              v-if="record.coverFilePath"
              :src="record.coverFilePath"
              alt="商品封面"
              class="product-cover"
            />
            <span v-else class="no-cover">无封面</span>
          </template>

          <!-- 商品名称 -->
          <template v-else-if="column.key === 'title'">
            <div class="product-title-cell">
              <div class="title">{{ record.title }}</div>
              <div v-if="record.subtitle" class="subtitle">{{ record.subtitle }}</div>
            </div>
          </template>

          <!-- 价格 -->
          <template v-else-if="column.key === 'price'">
            <span class="price-text">¥{{ record.price }}</span>
          </template>

          <!-- 审核状态 -->
          <template v-else-if="column.key === 'reviewStatus'">
            <a-tag :color="getStatusColor(record.reviewStatus)">
              {{ getStatusLabel(record.reviewStatus) }}
            </a-tag>
          </template>

          <!-- 提交时间 -->
          <template v-else-if="column.key === 'submitTime'">
            {{ formatDate(record.submitTime) }}
          </template>

          <!-- 操作 -->
          <template v-else-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="handleView(record)">
                <i class="fas fa-eye"></i> 查看详情
              </a-button>
              <a-button
                v-if="record.reviewStatus === 'PENDING'"
                type="primary"
                size="small"
                @click="handleReview(record)"
              >
                <i class="fas fa-check"></i> 审核
              </a-button>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getReviewProductPage } from '@/api/AdminApi'

const router = useRouter()

// 数据
const loading = ref(false)
const reviewList = ref([])

// 筛选条件
const filter = reactive({
  status: 'PENDING',
  keyword: ''
})

// 分页
const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (total) => `共 ${total} 条`
})

// 表格列
const columns = [
  {
    title: '封面',
    key: 'cover',
    width: 100,
    align: 'center'
  },
  {
    title: '商品名称',
    key: 'title',
    width: 250
  },
  {
    title: '分类',
    dataIndex: 'categoryName',
    key: 'categoryName',
    width: 120
  },
  {
    title: '价格',
    key: 'price',
    width: 100,
    align: 'right'
  },
  {
    title: '库存',
    dataIndex: 'stock',
    key: 'stock',
    width: 80,
    align: 'center'
  },
  {
    title: '审核状态',
    key: 'reviewStatus',
    width: 120,
    align: 'center'
  },
  {
    title: '提交时间',
    key: 'submitTime',
    width: 180
  },
  {
    title: '操作',
    key: 'action',
    width: 200,
    fixed: 'right'
  }
]

// 加载审核列表
const loadReviewList = () => {
  loading.value = true
  const params = {
    current: pagination.current,
    size: pagination.pageSize,
    status: filter.status,
    keyword: filter.keyword || null
  }

  getReviewProductPage(params, {
    onSuccess: (res) => {
      reviewList.value = res.records || []
      pagination.total = res.total || 0
      loading.value = false
    },
    onError: () => {
      loading.value = false
    }
  })
}

// 表格变化
const handleTableChange = (pag) => {
  pagination.current = pag.current
  pagination.pageSize = pag.pageSize
  loadReviewList()
}

// 筛选
const handleFilter = () => {
  pagination.current = 1
  loadReviewList()
}

// 重置
const handleReset = () => {
  filter.status = 'PENDING'
  filter.keyword = ''
  pagination.current = 1
  loadReviewList()
}

// 查看详情
const handleView = (record) => {
  router.push(`/admin/review/${record.id}`)
}

// 审核
const handleReview = (record) => {
  router.push(`/admin/review/${record.id}`)
}

// 工具函数
const getStatusColor = (status) => {
  const map = {
    PENDING: 'orange',
    APPROVED: 'green',
    REJECTED: 'red'
  }
  return map[status] || 'default'
}

const getStatusLabel = (status) => {
  const map = {
    PENDING: '待审核',
    APPROVED: '已通过',
    REJECTED: '已驳回'
  }
  return map[status] || status
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

onMounted(() => {
  loadReviewList()
})
</script>

<style scoped>
.review-list-page {
  padding: 24px;
  background: #faf8f3;
  min-height: 100vh;
}

.page-header {
  margin-bottom: 24px;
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

.box-card {
  box-shadow: 0 4px 12px rgba(139, 69, 19, 0.08);
  border: 1px solid #e8e8e8;
}

.filter-bar {
  margin-bottom: 16px;
  padding: 16px;
  background: rgba(139, 69, 19, 0.02);
  border-radius: 8px;
}

.product-cover {
  width: 60px;
  height: 60px;
  object-fit: cover;
  border-radius: 4px;
}

.no-cover {
  color: #999;
  font-size: 12px;
}

.product-title-cell {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.product-title-cell .title {
  font-weight: 600;
  color: #2c2c2c;
}

.product-title-cell .subtitle {
  font-size: 12px;
  color: #999;
}

.price-text {
  color: #c8332b;
  font-weight: 600;
  font-size: 16px;
}

:deep(.ant-btn-primary) {
  background: linear-gradient(135deg, #8b4513 0%, #a0522d 100%);
  border: none;
}

:deep(.ant-pagination-item-active) {
  border-color: #8b4513;
  background: #8b4513;
}

:deep(.ant-pagination-item-active a) {
  color: #fff;
}
</style>
