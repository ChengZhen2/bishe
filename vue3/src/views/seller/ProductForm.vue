<template>
  <a-modal
    v-model:open="visible"
    :title="isEdit ? '编辑商品' : '新增商品'"
    width="800px"
    @ok="handleSubmit"
    @cancel="handleCancel"
  >
    <a-form
      ref="formRef"
      :model="formData"
      :rules="rules"
      :label-col="{ span: 6 }"
      :wrapper-col="{ span: 18 }"
    >
      <a-form-item label="商品名称" name="title">
        <a-input v-model:value="formData.title" placeholder="请输入商品名称" />
      </a-form-item>

      <a-form-item label="副标题" name="subtitle">
        <a-input
          v-model:value="formData.subtitle"
          placeholder="请输入副标题（可选）"
        />
      </a-form-item>

      <a-form-item label="商品分类" name="categoryId">
        <a-select
          v-model:value="formData.categoryId"
          placeholder="请选择商品分类"
          :loading="categoryLoading"
        >
          <a-select-option
            v-for="category in categoryList"
            :key="category.id"
            :value="category.id"
          >
            {{ category.name }}
          </a-select-option>
        </a-select>
      </a-form-item>

      <a-form-item label="商品价格" name="price">
        <a-input-number
          v-model:value="formData.price"
          :min="0"
          :precision="2"
          placeholder="请输入商品价格"
          style="width: 100%"
        />
      </a-form-item>

      <a-form-item label="库存数量" name="stock">
        <a-input-number
          v-model:value="formData.stock"
          :min="0"
          placeholder="请输入库存数量"
          style="width: 100%"
        />
      </a-form-item>

      <a-form-item label="商品封面" name="coverFileId">
        <a-upload
          :action="uploadAction"
          :show-upload-list="false"
          :custom-request="customUploadCover"
          :before-upload="beforeUpload"
        >
          <div class="cover-upload">
            <img
              v-if="coverPreview"
              :src="coverPreview"
              alt="封面预览"
              class="cover-preview"
            />
            <div v-else class="cover-placeholder">
              <i class="fas fa-image"></i>
              <span>点击上传封面</span>
            </div>
          </div>
        </a-upload>
      </a-form-item>

      <a-form-item label="商品状态" name="status">
        <a-radio-group v-model:value="formData.status">
          <a-radio :value="0">下架</a-radio>
          <a-radio :value="1">上架</a-radio>
        </a-radio-group>
      </a-form-item>

      <a-form-item label="商品详情" name="detail">
        <a-textarea
          v-model:value="formData.detail"
          placeholder="请输入商品详情"
          :rows="6"
        />
      </a-form-item>
    </a-form>
  </a-modal>
</template>

<script setup>
import { ref, reactive, computed, watch, onMounted } from "vue";
import { message } from "ant-design-vue";
import { useUserStore } from "@/store/user";
import request from "@/utils/request";
import { getEnabledCategories } from "@/api/ShopCategoryApi";
import {
  createSellerProduct,
  updateSellerProduct,
  getSellerProductPage,
} from "@/api/SellerApi";

const props = defineProps({
  open: {
    type: Boolean,
    default: false,
  },
  productId: {
    type: [String, Number],
    default: null,
  },
});

const emit = defineEmits(["update:open", "success"]);

const userStore = useUserStore();
const uploadAction = "#";
const formRef = ref(null);
const categoryLoading = ref(false);
const categoryList = ref([]);
const coverPreview = ref("");

const isEdit = computed(() => !!props.productId);
const visible = computed({
  get: () => props.open,
  set: (val) => emit("update:open", val),
});

// 表单数据
const formData = reactive({
  title: "",
  subtitle: "",
  categoryId: null,
  price: 0,
  stock: 0,
  coverFileId: null,
  status: 1,
  detail: "",
});

// 表单校验规则
const rules = {
  title: [{ required: true, message: "请输入商品名称", trigger: "blur" }],
  categoryId: [
    { required: true, message: "请选择商品分类", trigger: "change" },
  ],
  price: [
    { required: true, message: "请输入商品价格", trigger: "blur" },
    { type: "number", min: 0.01, message: "价格必须大于0", trigger: "blur" },
  ],
  stock: [
    { required: true, message: "请输入库存数量", trigger: "blur" },
    { type: "number", min: 0, message: "库存不能小于0", trigger: "blur" },
  ],
};

// 加载分类列表
const loadCategories = () => {
  categoryLoading.value = true;
  getEnabledCategories({
    onSuccess: (res) => {
      categoryList.value = res || [];
      categoryLoading.value = false;
    },
    onError: () => {
      categoryLoading.value = false;
    },
  });
};

// 加载商品详情
const loadProductDetail = () => {
  if (!props.productId) return;

  getSellerProductPage(
    { current: 1, size: 1, id: props.productId },
    {
      onSuccess: (res) => {
        const product = res.records?.[0];
        if (product) {
          formData.title = product.title || "";
          formData.subtitle = product.subtitle || "";
          formData.categoryId = product.categoryId;
          formData.price = product.price || 0;
          formData.stock = product.stock || 0;
          formData.coverFileId = product.coverFileId;
          formData.status = product.status !== undefined ? product.status : 1;
          formData.detail = product.detail || "";

          if (product.coverFilePath) {
            coverPreview.value = product.coverFilePath;
          }
        }
      },
    }
  );
};

// 上传前校验
const beforeUpload = (file) => {
  const isJPG = file.type === "image/jpeg" || file.type === "image/png";
  const isLt2M = file.size / 1024 / 1024 < 2;

  if (!isJPG) {
    message.error("封面只能是 JPG 或 PNG 格式!");
    return false;
  }
  if (!isLt2M) {
    message.error("封面大小不能超过 2MB!");
    return false;
  }
  return true;
};

// 自定义上传
const customUploadCover = async (options) => {
  try {
    const { file } = options;
    const formData = new FormData();
    formData.append("file", file);
    formData.append("businessType", "PRODUCT_COVER");
    formData.append("businessId", props.productId || "new");
    formData.append("businessField", "cover");

    const response = await request.post("/file/upload", formData, {
      headers: {
        "Content-Type": "multipart/form-data",
        Authorization: `Bearer ${userStore.token}`,
      },
    });

    const fileId = response.fileId || response.id;
    const filePath = response.filePath || response.path;

    formData.coverFileId = fileId;
    coverPreview.value = filePath;

    options.onSuccess(response);
    message.success("封面上传成功");
  } catch (error) {
    options.onError(error);
    message.error("封面上传失败: " + (error.message || "未知错误"));
  }
};

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return;

  try {
    await formRef.value.validate();

    const params = {
      title: formData.title,
      subtitle: formData.subtitle || undefined,
      categoryId: formData.categoryId,
      price: formData.price,
      stock: formData.stock,
      status: formData.status,
      detail: formData.detail || undefined,
    };

    // 只有当coverFileId存在时才添加
    if (formData.coverFileId) {
      params.coverFileId = formData.coverFileId;
    }

    let result;
    if (isEdit.value) {
      result = await updateSellerProduct(props.productId, params, {
        successMsg: "更新成功",
        onError: (error) => {
          console.error("更新商品失败:", error);
          message.error(error.message || "更新失败");
          throw error; // 重新抛出错误，阻止后续执行
        },
      });
    } else {
      result = await createSellerProduct(params, {
        successMsg: "创建成功",
        onSuccess: (data) => {
          console.log("商品创建成功:", data);
        },
        onError: (error) => {
          console.error("创建商品失败:", error);
          message.error(error.message || "创建失败");
          throw error; // 重新抛出错误，阻止后续执行
        },
      });
    }

    // 只有在成功时才触发success事件
    if (result !== undefined) {
      emit("success");
      handleCancel();
    }
  } catch (error) {
    console.error("表单提交错误:", error);
    // 如果是业务错误，已经在onError中处理了，这里只处理验证错误
    if (error.errorFields) {
      // 表单验证错误，不需要额外提示
      return;
    }
    // 如果是API错误，已经在onError中显示了错误消息
    if (
      !error.message ||
      (!error.message.includes("创建失败") &&
        !error.message.includes("更新失败"))
    ) {
      message.error(error.message || "操作失败");
    }
  }
};

// 取消
const handleCancel = () => {
  formRef.value?.resetFields();
  coverPreview.value = "";
  Object.assign(formData, {
    title: "",
    subtitle: "",
    categoryId: null,
    price: 0,
    stock: 0,
    coverFileId: null,
    status: 1,
    detail: "",
  });
  visible.value = false;
};

// 监听打开状态
watch(
  () => props.open,
  (val) => {
    if (val) {
      if (props.productId) {
        loadProductDetail();
      } else {
        // handleCancel();
      }
    }
  }
);

onMounted(() => {
  console.log("1111", visible);
  console.log("2222", props.open);
  loadCategories();
});
</script>


<style scoped>
.cover-upload {
  width: 200px;
  height: 200px;
  border: 2px dashed #d9d9d9;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s;
  overflow: hidden;
}

.cover-upload:hover {
  border-color: #8b4513;
}

.cover-preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  color: #999;
}

.cover-placeholder i {
  font-size: 48px;
}
</style>
