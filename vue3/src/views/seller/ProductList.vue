<template>
  <div class="product-list-page">
    <!-- 页面标题 -->
    <div class="scroll-header">
      <div class="scroll-header-content">
        <h1 class="scroll-header-title">商品管理</h1>
        <p class="scroll-header-subtitle">管理您的商品 · 上架下架 · 库存管理</p>
        <div class="scroll-header-seal">商品</div>
      </div>
    </div>

    <!-- 操作栏 -->
    <div class="action-bar">
      <a-space>
        <a-button type="primary" @click="handleCreate">
          <i class="fas fa-plus"></i>
          新增商品
        </a-button>
        <!-- <a-button
          :disabled="selectedRowKeys.length === 0"
          @click="handleBatchOnShelf"
        >
          <i class="fas fa-arrow-up"></i>
          批量上架
        </a-button> -->
        <!-- <a-button
          :disabled="selectedRowKeys.length === 0"
          @click="handleBatchOffShelf"
        >
          <i class="fas fa-arrow-down"></i>
          批量下架
        </a-button> -->
        <!-- <a-button
          danger
          :disabled="selectedRowKeys.length === 0"
          @click="handleBatchDelete"
        >
          <i class="fas fa-trash"></i>
          批量删除
        </a-button> -->
      </a-space>

      <a-space>
        <a-select
          v-model:value="filter.status"
          placeholder="商品状态"
          allow-clear
          style="width: 120px"
          @change="handleFilter"
        >
          <a-select-option :value="1">已上架</a-select-option>
          <a-select-option :value="0">已下架</a-select-option>
        </a-select>
        <a-input-search
          v-model:value="filter.keyword"
          placeholder="搜索商品名称"
          style="width: 200px"
          @search="handleFilter"
        />
      </a-space>
    </div>

    <!-- 商品列表 -->
    <div class="product-table">
      <a-table
        :columns="columns"
        :data-source="productList"
        :loading="loading"
        :pagination="pagination"
        :row-selection="rowSelection"
        row-key="id"
        @change="handleTableChange"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'cover'">
            <img
              v-if="record.coverFilePath"
              :src="record.coverFilePath"
              alt="商品封面"
              class="product-cover"
            />
            <span v-else class="no-cover">无封面</span>
          </template>
          <template v-else-if="column.key === 'status'">
            <a-tag :color="record.status === 1 ? 'green' : 'default'">
              {{ record.status === 1 ? "已上架" : "已下架" }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'price'">
            <span class="price-text">¥{{ record.price }}</span>
          </template>
          <template v-else-if="column.key === 'stock'">
            <a-tag
              :color="
                record.stock > 10
                  ? 'green'
                  : record.stock > 0
                  ? 'orange'
                  : 'red'
              "
            >
              {{ record.stock }}件
            </a-tag>
          </template>
          <template v-else-if="column.key === 'actions'">
            <a-space>
              <a-button size="small" @click="handleEdit(record)">编辑</a-button>
              <a-button
                size="small"
                :type="record.status === 1 ? 'default' : 'primary'"
                @click="handleToggleStatus(record)"
              >
                {{ record.status === 1 ? "下架" : "上架" }}
              </a-button>
              <a-popconfirm
                title="确定要删除这个商品吗？"
                @confirm="handleDelete(record)"
              >
                <a-button size="small" danger>删除</a-button>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </div>

    <!-- 商品表单对话框 -->
     //创建商品
    <ProductForm
      v-model:open="createVisible"
      :product-id="currentProductId"
      @success="handleFormSuccess"
      @ok="handleCreateSubmit"
      @cancel="handleCreateCancel"
    />
    //编辑商品
    <ProductForm
      v-model:open="showDetailModal"
      :product-id="currentProductId"
      @edit="handleModalEdit"
      @success="handleFormSuccess"
    />
     <ProductForm
      v-model:open="showEditModal"
      :product-id="currentProductId"
      @success="handleFormSuccess"
    />
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from "vue";
import { message, Modal } from "ant-design-vue";
import {
  getSellerProductPage,
  deleteSellerProduct,
  batchOnShelfProduct,
  batchOffShelfProduct,
  batchDeleteProduct,
} from "@/api/SellerApi";
import ProductForm from "./ProductForm.vue";
import "@/styles/scroll-header.css";
import { getProduct } from "@/api/seller";
import { getReviewProductDetail } from "@/api/AdminApi";
import { updateProduct } from "@/api/ShopProductApi";
import { updateProductStock } from "@/api/ShopProductApi";
import { useSellerStore } from '@/store/seller'
// ========== 路由和状态 ==========

const sellerStore = useSellerStore()

// ========== 响应式数据 ==========
const searchForm = reactive({
   title: "",
    subtitle: "",
    category: "",
    price: "",
    stock: "",
    status: 1,
})
// 数据
const loading = ref(false);
const productList = ref([]);
const selectedRowKeys = ref([]);
const formVisible = ref(false);
const currentProductId = ref(null);
const createVisible = ref(false);
const showEditModal = ref(false)
const showDetailModal = ref(false)

// 筛选条件
const filter = reactive({
  keyword: "",
  status: null,
});
const createFormRef = ref(null);
// 分页
const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (total) => `共 ${total} 条`,
});

// 表格列
const columns = [
  {
    title: "封面",
    key: "cover",
    width: 100,
    align: "center",
  },
  {
    title: "商品名称",
    dataIndex: "title",
    key: "title",
    ellipsis: true,
  },
  {
    title: "分类",
    dataIndex: "categoryName",
    key: "categoryName",
    width: 120,
  },
  {
    title: "价格",
    key: "price",
    dataIndex: "price",
    width: 100,
    align: "right",
  },
  {
    title: "库存",
    key: "stock",
    dataIndex: "stock",
    width: 100,
    align: "center",
  },
  {
    title: "状态",
    key: "status",
    width: 100,
    align: "center",
  },
  {
    title: "创建时间",
    dataIndex: "createTime",
    key: "createTime",
    width: 180,
  },
  {
    title: "操作",
    key: "actions",
    width: 200,
    fixed: "right",
  },
];

// 行选择配置
const rowSelection = computed(() => ({
  selectedRowKeys: selectedRowKeys.value,
  onChange: (keys) => {
    selectedRowKeys.value = keys;
  },
}));

// 加载商品列表
const loadProductList = () => {
  loading.value = true;
  const params = {
    page: pagination.page,
    pageSize: pagination.pageSize,
    title: filter.keyword || null,
    status: filter.status,
  };
  console.log("--0-------------------------", pagination);
  getSellerProductPage(params, {
    onSuccess: (res) => {
      productList.value = res.records || [];
      pagination.total = res.total || 0;
      loading.value = false;
    },
    onError: () => {
      loading.value = false;
      message.error("获取商品列表失败");
    },
  });
};

// 表格变化
const handleTableChange = (pag) => {
  pagination.page = pag.current;
  pagination.pageSize = pag.pageSize;
  loadProductList();
};

// 筛选
const handleFilter = () => {
  pagination.page = 1;
  loadProductList();
};

// 新增
const handleCreate = () => {
  // 重置表单
  Object.assign(createForm, {
    title: "",
    subtitle: "",
    category: "",
    price: "",
    stock: "",
    status: 1,
  });
  createVisible.value = true;
  console.log("------------", createVisible.value);
};
// 提交创建
const handleCreateSubmit = async () => {
  if (!createFormRef.value) return;

  try {
    await createFormRef.value.validate();
    await createProduct(
      {
        title: createForm.title,
        subtitle: createForm.subtitle,
        category: createForm.category,
        price: createForm.price,
        stock: createForm.stock,
        status: createForm.status,
      },
      {
        successMsg: "商品创建成功",
        onSuccess: () => {
          createVisible.value = false;
          loadProductList();
        },
        onError: (error) => {
          console.error("创建商品失败:", error);
          // 错误信息已经在request.js中显示，这里不需要重复显示
        },
      }
    );
  } catch (error) {
    if (!error.errorFields) {
      // 表单验证错误，不需要显示额外错误信息
      console.error("表单验证失败:", error);
    }
  }
};
// 取消创建
const handleCreateCancel = () => {
  createVisible.value = false;
  if (createFormRef.value) {
    createFormRef.value.resetFields();
  }
};

//创建商品
const createForm = reactive({
  title: "",
  category: "",
  price: "",
  stock: "",
  createTime: "",
});
// 查看详情
// const handleView = async (record) => {
//   currentUser.value = record;
//   try {
//     const data = await getReviewProductDetail(record.id);
//     currentProductId.value = data;
//     detailVisible.value = true;
//   } catch (error) {
//     message.error("获取商品详情失败");
//   }
// };

/**
 * 查看作品
 */
function handleView(product) {
  currentProductId.value = product.id
  showDetailModal.value = true
}


// 编辑
function handleEdit(product) {
  currentProductId.value = product.id
  showEditModal.value = true
}
/**
 * 对话框成功回调
 */
function handleModalSuccess() {

  fetchProductList()
}





/**
 * 获取商品列表
 */
function fetchProductList() {
  sellerStore.setLoading(true)
  
  const params = {
    ...sellerStore.searchParams,
    ...searchForm
  }
  
  // 处理日期范围
  if (dateRange.value && dateRange.value.length === 2) {
    params.startDate = dateRange.value[0]
    params.endDate = dateRange.value[1]
  }
  
  getHeritageItemPage(params, {
    onSuccess: (res) => {
      sellerStore.setProductList(res.records || [], res.total || 0)
     sellerStore.setLoading(false)
    },
    onError: (error) => {
      message.error('获取作品列表失败')
      sellerStore.setLoading(false)
    }
  })
}
/**
 * 详情对话框编辑回调
 */
function handleModalEdit(product) {
  showDetailModal.value = false
  currentProductId.value = product.id
  showEditModal.value = true
}// 提交编辑
// const handleEditSubmit = async () => {
//   if (!editFormRef.value) return;

//   try {
//     await editFormRef.value.validate();
//     await updateProduct(
//       editForm.id,
//       {
//         title: editForm.title,
//         category: editForm.category,
//         price: editForm.price,
//         stock: editForm.stock,
//         createTime: data.createTime,
//       },
//       {
//         successMsg: "更新成功",
//       }
//     );
//     editVisible.value = false;
//     loadProductList();
//   } catch (error) {
//     if (!error.errorFields) {
//       message.error("更新失败");
//     }
//   }
// };
// 删除
const handleDelete = (record) => {
  deleteSellerProduct(record.id, {
    successMsg: "删除成功",
    onSuccess: () => {
      loadProductList();
    },
  });
};

// 切换状态
const handleToggleStatus = (record) => {
  if (record.status === 1) {
    batchOffShelfProduct(record.id, {
      successMsg: "下架成功",
      onSuccess: () => {
        loadProductList();
      },
    });
  } else {
    batchOnShelfProduct(record.id, {
      successMsg: "上架成功",
      onSuccess: () => {
        loadProductList();
      },
    });
  }
};

// 批量上架
const handleBatchOnShelf = () => {
  if (selectedRowKeys.value.length === 0) {
    message.warning("请选择要上架的商品");
    return;
  }
  batchOnShelfProduct(selectedRowKeys.value, {
    successMsg: "批量上架成功",
    onSuccess: () => {
      selectedRowKeys.value = [];
      loadProductList();
    },
  });
};

// 批量下架
const handleBatchOffShelf = () => {
  if (selectedRowKeys.value.length === 0) {
    message.warning("请选择要下架的商品");
    return;
  }
  batchOffShelfProduct(selectedRowKeys.value, {
    successMsg: "批量下架成功",
    onSuccess: () => {
      selectedRowKeys.value = [];
      loadProductList();
    },
  });
};

// 批量删除
const handleBatchDelete = () => {
  if (selectedRowKeys.value.length === 0) {
    message.warning("请选择要删除的商品");
    return;
  }
  Modal.confirm({
    title: "确认删除",
    content: `确定要删除选中的 ${selectedRowKeys.value.length} 个商品吗？`,
    onOk: () => {
      batchDeleteProduct(selectedRowKeys.value, {
        successMsg: "批量删除成功",
        onSuccess: () => {
          selectedRowKeys.value = [];
          loadProductList();
        },
      });
    },
  });
};

// 表单成功回调
const handleFormSuccess = () => {
  formVisible.value = false;
  loadProductList();
};

onMounted(() => {
  loadProductList();
});
</script>

<style scoped>
.product-list-page {
  min-height: 100vh;
  background: #faf8f3;
}

.action-bar {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
}

.action-bar :deep(.ant-btn-primary) {
  background: linear-gradient(135deg, #8b4513 0%, #a0522d 100%);
  border: none;
  font-weight: 600;
  letter-spacing: 2px;
}

.action-bar :deep(.ant-btn-primary:hover) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(139, 69, 19, 0.4);
}

.product-table {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px 40px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(139, 69, 19, 0.08);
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

.price-text {
  color: #c8332b;
  font-weight: 600;
  font-size: 16px;
}

:deep(.ant-table) {
  background: transparent;
}

:deep(.ant-pagination-item-active) {
  border-color: #8b4513;
  background: #8b4513;
}

:deep(.ant-pagination-item-active a) {
  color: #fff;
}
</style>
