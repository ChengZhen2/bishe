<template>
  <div class="review-detail-page">
    <a-spin :spinning="loading">
      <a-card v-if="productDetail" class="review-card">
        <!-- 页面头部 -->
        <div class="page-header">
          <a-button @click="goBack">
            <template #icon>
              <i class="fas fa-arrow-left"></i>
            </template>
            返回
          </a-button>
          <h2 class="page-title">商品审核详情</h2>
          <a-tag :color="getStatusColor(productDetail.reviewStatus)" style="font-size: 14px; padding: 4px 12px;">
            {{ getStatusLabel(productDetail.reviewStatus) }}
          </a-tag>
        </div>

        <a-row :gutter="24">
          <!-- 左侧：商品信息 -->
          <a-col :xs="24" :lg="16">
            <a-card title="商品信息" class="info-card">
              <a-descriptions :column="2" bordered>
                <a-descriptions-item label="商品ID">{{ productDetail.id }}</a-descriptions-item>
                <a-descriptions-item label="商品名称">{{ productDetail.title }}</a-descriptions-item>
                <a-descriptions-item label="副标题">{{ productDetail.subtitle || '无' }}</a-descriptions-item>
                <a-descriptions-item label="分类">{{ productDetail.categoryName }}</a-descriptions-item>
                <a-descriptions-item label="价格">¥{{ productDetail.price }}</a-descriptions-item>
                <a-descriptions-item label="库存">{{ productDetail.stock }}件</a-descriptions-item>
                <a-descriptions-item label="提交时间" :span="2">
                  {{ formatDate(productDetail.submitTime) }}
                </a-descriptions-item>
              </a-descriptions>

              <!-- 商品封面 -->
              <div class="cover-section" v-if="productDetail.coverFilePath">
                <h3>商品封面</h3>
                <img :src="productDetail.coverFilePath" alt="商品封面" class="cover-image" />
              </div>

              <!-- 商品详情 -->
              <div class="detail-section" v-if="productDetail.detail">
                <h3>商品详情</h3>
                <div class="detail-content" v-html="productDetail.detail"></div>
              </div>
            </a-card>
          </a-col>

          <!-- 右侧：AI建议和审核操作 -->
          <a-col :xs="24" :lg="8">
            <!-- AI审核建议 -->
            <a-card title="AI审核建议" class="suggestion-card" :loading="aiLoading">
              <div v-if="aiSuggestion" class="ai-suggestion">
                <div class="suggestion-item">
                  <div class="suggestion-label">合规性评分：</div>
                  <a-progress
                    :percent="aiSuggestion.complianceScore"
                    :status="aiSuggestion.complianceScore >= 80 ? 'success' : 'exception'"
                  />
                </div>
                <div class="suggestion-item">
                  <div class="suggestion-label">建议：</div>
                  <div class="suggestion-content">{{ aiSuggestion.suggestion }}</div>
                </div>
                <div class="suggestion-item" v-if="aiSuggestion.risks && aiSuggestion.risks.length > 0">
                  <div class="suggestion-label">风险提示：</div>
                  <a-alert
                    v-for="(risk, index) in aiSuggestion.risks"
                    :key="index"
                    :message="risk"
                    type="warning"
                    show-icon
                    style="margin-bottom: 8px"
                  />
                </div>
              </div>
              <div v-else class="no-suggestion">
                <a-empty description="暂无AI建议" />
              </div>
            </a-card>

            <!-- 审核操作 -->
            <a-card title="审核操作" class="action-card" v-if="productDetail.reviewStatus === 'PENDING'">
              <a-form :model="reviewForm" :label-col="{ span: 6 }" :wrapper-col="{ span: 18 }">
                <a-form-item label="审核结果">
                  <a-radio-group v-model:value="reviewForm.result">
                    <a-radio value="APPROVE">通过</a-radio>
                    <a-radio value="REJECT">驳回</a-radio>
                  </a-radio-group>
                </a-form-item>
                <a-form-item label="审核意见">
                  <a-textarea
                    v-model:value="reviewForm.comment"
                    placeholder="请输入审核意见（可选）"
                    :rows="4"
                  />
                </a-form-item>
                <a-form-item>
                  <a-space>
                    <a-button type="primary" @click="handleSubmitReview" :loading="submitting">
                      <i class="fas fa-check"></i>
                      提交审核
                    </a-button>
                    <a-button @click="handleResetReview">
                      <i class="fas fa-redo"></i>
                      重置
                    </a-button>
                  </a-space>
                </a-form-item>
              </a-form>
            </a-card>

            <!-- 审核历史 -->
            <a-card title="审核历史" class="history-card">
              <a-timeline v-if="reviewHistory.length > 0">
                <a-timeline-item
                  v-for="(item, index) in reviewHistory"
                  :key="index"
                  :color="item.status === 'APPROVED' ? 'green' : item.status === 'REJECTED' ? 'red' : 'blue'"
                >
                  <div class="history-item">
                    <div class="history-status">
                      <a-tag :color="item.status === 'APPROVED' ? 'green' : item.status === 'REJECTED' ? 'red' : 'blue'">
                        {{ getStatusLabel(item.status) }}
                      </a-tag>
                      <span class="history-time">{{ formatDate(item.createTime) }}</span>
                    </div>
                    <div class="history-reviewer">审核人：{{ item.reviewerName }}</div>
                    <div class="history-comment" v-if="item.comment">{{ item.comment }}</div>
                  </div>
                </a-timeline-item>
              </a-timeline>
              <a-empty v-else description="暂无审核历史" />
            </a-card>
          </a-col>
        </a-row>
      </a-card>
    </a-spin>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { message } from 'ant-design-vue'
import {
  getReviewProductDetail,
  getAIReviewSuggestion,
  approveProduct,
  rejectProduct,
  getReviewHistory
} from '@/api/AdminApi'

const router = useRouter()
const route = useRoute()

// 数据
const loading = ref(false)
const aiLoading = ref(false)
const submitting = ref(false)
const productDetail = ref(null)
const aiSuggestion = ref(null)
const reviewHistory = ref([])

// 审核表单
const reviewForm = reactive({
  result: 'APPROVE',
  comment: ''
})

// 加载商品详情
const loadProductDetail = () => {
  loading.value = true
  const productId = route.params.id

  getReviewProductDetail(productId, {
    onSuccess: (data) => {
      productDetail.value = data
      loading.value = false
      loadAISuggestion()
      loadReviewHistory()
    },
    onError: () => {
      loading.value = false
      message.error('获取商品详情失败')
      router.back()
    }
  })
}

// 加载AI建议
const loadAISuggestion = () => {
  aiLoading.value = true
  const productId = route.params.id

  getAIReviewSuggestion(productId, {
    onSuccess: (data) => {
      aiSuggestion.value = data
      aiLoading.value = false
    },
    onError: () => {
      aiLoading.value = false
    }
  })
}

// 加载审核历史
const loadReviewHistory = () => {
  const productId = route.params.id

  getReviewHistory(productId, {
    onSuccess: (data) => {
      reviewHistory.value = data || []
    }
  })
}

// 提交审核
const handleSubmitReview = () => {
  if (!reviewForm.result) {
    message.warning('请选择审核结果')
    return
  }

  submitting.value = true
  const productId = route.params.id
  const params = {
    comment: reviewForm.comment || null
  }

  const apiCall = reviewForm.result === 'APPROVE' ? approveProduct : rejectProduct

  apiCall(productId, params, {
    successMsg: reviewForm.result === 'APPROVE' ? '审核通过' : '审核驳回',
    onSuccess: () => {
      submitting.value = false
      loadProductDetail()
      handleResetReview()
    },
    onError: () => {
      submitting.value = false
    }
  })
}

// 重置审核表单
const handleResetReview = () => {
  reviewForm.result = 'APPROVE'
  reviewForm.comment = ''
}

// 返回
const goBack = () => {
  router.back()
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
  loadProductDetail()
})
</script>

<style scoped>
.review-detail-page {
  padding: 24px;
  background: #faf8f3;
  min-height: 100vh;
}

.review-card {
  box-shadow: 0 4px 12px rgba(139, 69, 19, 0.08);
  border: 1px solid #e8e8e8;
}

.page-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 2px solid #e8e8e8;
}

.page-title {
  flex: 1;
  font-size: 24px;
  font-weight: 600;
  color: #2c2c2c;
  margin: 0;
}

.info-card,
.suggestion-card,
.action-card,
.history-card {
  margin-bottom: 24px;
  box-shadow: 0 2px 8px rgba(139, 69, 19, 0.06);
  border: 1px solid #e8e8e8;
}

.cover-section,
.detail-section {
  margin-top: 24px;
}

.cover-section h3,
.detail-section h3 {
  font-size: 16px;
  font-weight: 600;
  color: #2c2c2c;
  margin-bottom: 12px;
}

.cover-image {
  width: 100%;
  max-width: 400px;
  border-radius: 8px;
  border: 1px solid #e8e8e8;
}

.detail-content {
  padding: 16px;
  background: #fafafa;
  border-radius: 8px;
  border: 1px solid #e8e8e8;
  line-height: 1.8;
}

.ai-suggestion {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.suggestion-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.suggestion-label {
  font-weight: 600;
  color: #2c2c2c;
}

.suggestion-content {
  color: #666;
  line-height: 1.6;
}

.no-suggestion {
  text-align: center;
  padding: 20px;
}

.history-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.history-status {
  display: flex;
  align-items: center;
  gap: 12px;
}

.history-time {
  color: #999;
  font-size: 12px;
}

.history-reviewer {
  color: #666;
  font-size: 14px;
}

.history-comment {
  color: #999;
  font-size: 13px;
  padding: 8px;
  background: #fafafa;
  border-radius: 4px;
}

:deep(.ant-btn-primary) {
  background: linear-gradient(135deg, #8b4513 0%, #a0522d 100%);
  border: none;
}

:deep(.ant-descriptions-item-label) {
  font-weight: 600;
  background: rgba(139, 69, 19, 0.03);
}
</style>
