<template>
  <div class="system-config-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">
        <i class="fas fa-cog"></i>
        系统设置
      </h2>
    </div>

    <a-card class="box-card">
      <a-tabs v-model:activeKey="activeTab">
        <!-- 分类管理 -->
        <a-tab-pane key="category" tab="分类管理">
          <div class="category-section">
            <div class="section-header">
              <a-space>
                <a-button type="primary" @click="handleAddCategory">
                  <template #icon>
                    <i class="fas fa-plus"></i>
                  </template>
                  新增分类
                </a-button>
                <a-button @click="loadCategoryTree">
                  <template #icon>
                    <i class="fas fa-redo"></i>
                  </template>
                  刷新
                </a-button>
              </a-space>
            </div>

            <a-tree
              v-if="categoryTree.length > 0"
              :tree-data="categoryTree"
              :expanded-keys="expandedKeys"
              :selected-keys="selectedKeys"
              :replace-fields="{ children: 'children', title: 'name', key: 'id' }"
              @expand="onExpand"
              @select="onSelect"
            >
              <template #title="{ name, id }">
                <div class="tree-node">
                  <span>{{ name }}</span>
                  <a-space class="tree-actions">
                    <a-button type="link" size="small" @click.stop="handleEditCategory(id)">
                      <i class="fas fa-edit"></i>
                    </a-button>
                    <a-button type="link" size="small" danger @click.stop="handleDeleteCategory(id)">
                      <i class="fas fa-trash"></i>
                    </a-button>
                  </a-space>
                </div>
              </template>
            </a-tree>
            <a-empty v-else description="暂无分类数据" />
          </div>
        </a-tab-pane>

        <!-- 地区管理 -->
        <a-tab-pane key="region" tab="地区管理">
          <div class="region-section">
            <div class="section-header">
              <a-space>
                <a-button type="primary" @click="handleAddRegion">
                  <template #icon>
                    <i class="fas fa-plus"></i>
                  </template>
                  新增地区
                </a-button>
                <a-input-search
                  v-model:value="regionSearch"
                  placeholder="搜索地区名称"
                  style="width: 300px"
                  @search="handleRegionSearch"
                />
              </a-space>
            </div>

            <a-table
              :columns="regionColumns"
              :data-source="regionList"
              :loading="regionLoading"
              :pagination="regionPagination"
              row-key="id"
              @change="handleRegionTableChange"
            >
              <template #bodyCell="{ column, record }">
                <template v-if="column.key === 'action'">
                  <a-space>
                    <a-button type="link" size="small" @click="handleEditRegion(record)">
                      <i class="fas fa-edit"></i> 编辑
                    </a-button>
                    <a-popconfirm
                      title="确定要删除这个地区吗？"
                      @confirm="handleDeleteRegion(record.id)"
                    >
                      <a-button type="link" size="small" danger>
                        <i class="fas fa-trash"></i> 删除
                      </a-button>
                    </a-popconfirm>
                  </a-space>
                </template>
              </template>
            </a-table>
          </div>
        </a-tab-pane>

        <!-- 系统参数 -->
        <a-tab-pane key="config" tab="系统参数">
          <div class="config-section">
            <a-form
              ref="configFormRef"
              :model="configForm"
              :label-col="{ span: 6 }"
              :wrapper-col="{ span: 18 }"
            >
              <a-form-item label="系统名称">
                <a-input v-model:value="configForm.systemName" />
              </a-form-item>
              <a-form-item label="系统Logo">
                <a-upload
                  :action="uploadAction"
                  :show-upload-list="false"
                  :custom-request="customUploadLogo"
                >
                  <div class="logo-upload">
                    <img v-if="configForm.systemLogo" :src="configForm.systemLogo" alt="Logo" class="logo-preview" />
                    <div v-else class="logo-placeholder">
                      <i class="fas fa-image"></i>
                      <span>点击上传Logo</span>
                    </div>
                  </div>
                </a-upload>
              </a-form-item>
              <a-form-item label="客服电话">
                <a-input v-model:value="configForm.servicePhone" />
              </a-form-item>
              <a-form-item label="客服邮箱">
                <a-input v-model:value="configForm.serviceEmail" />
              </a-form-item>
              <a-form-item label="系统公告">
                <a-textarea
                  v-model:value="configForm.systemNotice"
                  :rows="4"
                  placeholder="请输入系统公告"
                />
              </a-form-item>
              <a-form-item :wrapper-col="{ offset: 6, span: 18 }">
                <a-button type="primary" @click="handleSaveConfig">
                  <i class="fas fa-save"></i>
                  保存配置
                </a-button>
              </a-form-item>
            </a-form>
          </div>
        </a-tab-pane>

        <!-- 操作日志 -->
        <a-tab-pane key="logs" tab="操作日志">
          <div class="logs-section">
            <div class="section-header">
              <a-space>
                <a-range-picker
                  v-model:value="logDateRange"
                  @change="handleLogDateChange"
                />
                <a-input
                  v-model:value="logSearch"
                  placeholder="搜索操作人"
                  style="width: 200px"
                  @pressEnter="handleLogSearch"
                >
                  <template #prefix>
                    <i class="fas fa-search"></i>
                  </template>
                </a-input>
                <a-button type="primary" @click="handleLogSearch">
                  搜索
                </a-button>
                <a-button @click="handleLogReset">
                  重置
                </a-button>
              </a-space>
            </div>

            <a-table
              :columns="logColumns"
              :data-source="logList"
              :loading="logLoading"
              :pagination="logPagination"
              row-key="id"
              @change="handleLogTableChange"
            >
              <template #bodyCell="{ column, record }">
                <template v-if="column.key === 'operationType'">
                  <a-tag :color="getOperationTypeColor(record.operationType)">
                    {{ record.operationType }}
                  </a-tag>
                </template>
                <template v-else-if="column.key === 'createTime'">
                  {{ formatDate(record.createTime) }}
                </template>
              </template>
            </a-table>
          </div>
        </a-tab-pane>
      </a-tabs>
    </a-card>

    <!-- 分类编辑对话框 -->
    <a-modal
      v-model:open="categoryModalVisible"
      :title="categoryModalTitle"
      @ok="handleCategorySubmit"
    >
      <a-form
        ref="categoryFormRef"
        :model="categoryForm"
        :rules="categoryRules"
        :label-col="{ span: 6 }"
        :wrapper-col="{ span: 18 }"
      >
        <a-form-item label="分类名称" name="name">
          <a-input v-model:value="categoryForm.name" placeholder="请输入分类名称" />
        </a-form-item>
        <a-form-item label="父分类" name="parentId">
          <a-tree-select
            v-model:value="categoryForm.parentId"
            :tree-data="categoryTree"
            :replace-fields="{ children: 'children', title: 'name', key: 'id', value: 'id' }"
            placeholder="请选择父分类（可选）"
            allow-clear
            tree-default-expand-all
          />
        </a-form-item>
        <a-form-item label="排序" name="sort">
          <a-input-number v-model:value="categoryForm.sort" :min="0" style="width: 100%" />
        </a-form-item>
        <a-form-item label="状态" name="status">
          <a-switch
            v-model:checked="categoryForm.status"
            checked-children="启用"
            un-checked-children="禁用"
          />
        </a-form-item>
      </a-form>
    </a-modal>

    <!-- 地区编辑对话框 -->
    <a-modal
      v-model:open="regionModalVisible"
      :title="regionModalTitle"
      @ok="handleRegionSubmit"
    >
      <a-form
        ref="regionFormRef"
        :model="regionForm"
        :rules="regionRules"
        :label-col="{ span: 6 }"
        :wrapper-col="{ span: 18 }"
      >
        <a-form-item label="地区名称" name="name">
          <a-input v-model:value="regionForm.name" placeholder="请输入地区名称" />
        </a-form-item>
        <a-form-item label="地区代码" name="code">
          <a-input v-model:value="regionForm.code" placeholder="请输入地区代码" />
        </a-form-item>
        <a-form-item label="父地区" name="parentId">
          <a-select
            v-model:value="regionForm.parentId"
            placeholder="请选择父地区（可选）"
            allow-clear
          >
            <a-select-option
              v-for="region in regionList"
              :key="region.id"
              :value="region.id"
            >
              {{ region.name }}
            </a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="排序" name="sort">
          <a-input-number v-model:value="regionForm.sort" :min="0" style="width: 100%" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { useUserStore } from '@/store/user'
import request from '@/utils/request'
import {
  getCategoryTree,
  createCategory,
  updateCategory,
  deleteCategory,
  getRegionList,
  createRegion,
  updateRegion,
  deleteRegion,
  getSystemConfig,
  updateSystemConfig,
  getOperationLogs
} from '@/api/AdminApi'

const userStore = useUserStore()
const uploadAction = '#'

// 数据
const activeTab = ref('category')
const categoryTree = ref([])
const expandedKeys = ref([])
const selectedKeys = ref([])
const categoryModalVisible = ref(false)
const categoryModalTitle = ref('新增分类')
const categoryForm = reactive({
  id: null,
  name: '',
  parentId: null,
  sort: 0,
  status: true
})
const categoryFormRef = ref(null)
const categoryRules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
}

const regionList = ref([])
const regionLoading = ref(false)
const regionSearch = ref('')
const regionModalVisible = ref(false)
const regionModalTitle = ref('新增地区')
const regionForm = reactive({
  id: null,
  name: '',
  code: '',
  parentId: null,
  sort: 0
})
const regionFormRef = ref(null)
const regionRules = {
  name: [{ required: true, message: '请输入地区名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入地区代码', trigger: 'blur' }]
}
const regionPagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0
})

const configForm = reactive({
  systemName: '',
  systemLogo: '',
  servicePhone: '',
  serviceEmail: '',
  systemNotice: ''
})
const configFormRef = ref(null)

const logList = ref([])
const logLoading = ref(false)
const logSearch = ref('')
const logDateRange = ref(null)
const logPagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0
})

// 地区表格列
const regionColumns = [
  {
    title: '地区名称',
    dataIndex: 'name',
    key: 'name'
  },
  {
    title: '地区代码',
    dataIndex: 'code',
    key: 'code'
  },
  {
    title: '排序',
    dataIndex: 'sort',
    key: 'sort',
    width: 100
  },
  {
    title: '操作',
    key: 'action',
    width: 150
  }
]

// 日志表格列
const logColumns = [
  {
    title: '操作人',
    dataIndex: 'operatorName',
    key: 'operatorName'
  },
  {
    title: '操作类型',
    key: 'operationType',
    width: 120
  },
  {
    title: '操作内容',
    dataIndex: 'content',
    key: 'content',
    ellipsis: true
  },
  {
    title: 'IP地址',
    dataIndex: 'ip',
    key: 'ip',
    width: 150
  },
  {
    title: '操作时间',
    key: 'createTime',
    width: 180
  }
]

// 加载分类树
const loadCategoryTree = () => {
  getCategoryTree({
    onSuccess: (data) => {
      categoryTree.value = data || []
      expandedKeys.value = categoryTree.value.map(item => item.id)
    }
  })
}

// 树节点展开
const onExpand = (keys) => {
  expandedKeys.value = keys
}

// 树节点选择
const onSelect = (keys) => {
  selectedKeys.value = keys
}

// 新增分类
const handleAddCategory = () => {
  categoryModalTitle.value = '新增分类'
  Object.assign(categoryForm, {
    id: null,
    name: '',
    parentId: null,
    sort: 0,
    status: true
  })
  categoryModalVisible.value = true
}

// 编辑分类
const handleEditCategory = (id) => {
  // 这里需要从树中查找节点数据
  const findNode = (nodes, targetId) => {
    for (const node of nodes) {
      if (node.id === targetId) {
        return node
      }
      if (node.children) {
        const found = findNode(node.children, targetId)
        if (found) return found
      }
    }
    return null
  }

  const node = findNode(categoryTree.value, id)
  if (node) {
    categoryModalTitle.value = '编辑分类'
    Object.assign(categoryForm, {
      id: node.id,
      name: node.name,
      parentId: node.parentId,
      sort: node.sort || 0,
      status: node.status !== false
    })
    categoryModalVisible.value = true
  }
}

// 删除分类
const handleDeleteCategory = (id) => {
  deleteCategory(id, {
    successMsg: '删除成功',
    onSuccess: () => {
      loadCategoryTree()
    }
  })
}

// 提交分类
const handleCategorySubmit = async () => {
  if (!categoryFormRef.value) return

  try {
    await categoryFormRef.value.validate()
    const params = {
      name: categoryForm.name,
      parentId: categoryForm.parentId,
      sort: categoryForm.sort,
      status: categoryForm.status ? 1 : 0
    }

    if (categoryForm.id) {
      await updateCategory(categoryForm.id, params, {
        successMsg: '更新成功'
      })
    } else {
      await createCategory(params, {
        successMsg: '创建成功'
      })
    }

    categoryModalVisible.value = false
    loadCategoryTree()
  } catch (error) {
    if (!error.errorFields) {
      message.error('操作失败')
    }
  }
}

// 加载地区列表
const loadRegionList = () => {
  regionLoading.value = true
  const params = {
    current: regionPagination.current,
    size: regionPagination.pageSize,
    name: regionSearch.value || null
  }

  getRegionList(params, {
    onSuccess: (res) => {
      regionList.value = res.records || []
      regionPagination.total = res.total || 0
      regionLoading.value = false
    },
    onError: () => {
      regionLoading.value = false
    }
  })
}

// 地区表格变化
const handleRegionTableChange = (pag) => {
  regionPagination.current = pag.current
  regionPagination.pageSize = pag.pageSize
  loadRegionList()
}

// 地区搜索
const handleRegionSearch = () => {
  regionPagination.current = 1
  loadRegionList()
}

// 新增地区
const handleAddRegion = () => {
  regionModalTitle.value = '新增地区'
  Object.assign(regionForm, {
    id: null,
    name: '',
    code: '',
    parentId: null,
    sort: 0
  })
  regionModalVisible.value = true
}

// 编辑地区
const handleEditRegion = (record) => {
  regionModalTitle.value = '编辑地区'
  Object.assign(regionForm, {
    id: record.id,
    name: record.name,
    code: record.code,
    parentId: record.parentId,
    sort: record.sort || 0
  })
  regionModalVisible.value = true
}

// 删除地区
const handleDeleteRegion = (id) => {
  deleteRegion(id, {
    successMsg: '删除成功',
    onSuccess: () => {
      loadRegionList()
    }
  })
}

// 提交地区
const handleRegionSubmit = async () => {
  if (!regionFormRef.value) return

  try {
    await regionFormRef.value.validate()
    const params = {
      name: regionForm.name,
      code: regionForm.code,
      parentId: regionForm.parentId,
      sort: regionForm.sort
    }

    if (regionForm.id) {
      await updateRegion(regionForm.id, params, {
        successMsg: '更新成功'
      })
    } else {
      await createRegion(params, {
        successMsg: '创建成功'
      })
    }

    regionModalVisible.value = false
    loadRegionList()
  } catch (error) {
    if (!error.errorFields) {
      message.error('操作失败')
    }
  }
}

// 加载系统配置
const loadSystemConfig = () => {
  getSystemConfig({
    onSuccess: (data) => {
      Object.assign(configForm, data)
    }
  })
}

// 保存系统配置
const handleSaveConfig = () => {
  updateSystemConfig(configForm, {
    successMsg: '保存成功',
    onSuccess: () => {
      loadSystemConfig()
    }
  })
}

// Logo上传
const customUploadLogo = async (options) => {
  try {
    const { file } = options
    const formData = new FormData()
    formData.append('file', file)
    formData.append('businessType', 'SYSTEM_LOGO')
    formData.append('businessId', 'system')
    formData.append('businessField', 'logo')
    formData.append('replaceOld', 'true')

    const response = await request.post('/file/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
        Authorization: `Bearer ${userStore.token}`
      }
    })

    const logoPath = response.filePath || response.path
    configForm.systemLogo = logoPath

    options.onSuccess(response)
    message.success('Logo上传成功')
  } catch (error) {
    options.onError(error)
    message.error('Logo上传失败')
  }
}

// 日期格式化辅助函数
const formatDateForApi = (date) => {
  if (!date) return null
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

// 加载操作日志
const loadLogList = () => {
  logLoading.value = true
  const params = {
    current: logPagination.current,
    size: logPagination.pageSize,
    operatorName: logSearch.value || null,
    startDate: logDateRange.value?.[0] ? formatDateForApi(logDateRange.value[0]) : null,
    endDate: logDateRange.value?.[1] ? formatDateForApi(logDateRange.value[1]) : null
  }

  getOperationLogs(params, {
    onSuccess: (res) => {
      logList.value = res.records || []
      logPagination.total = res.total || 0
      logLoading.value = false
    },
    onError: () => {
      logLoading.value = false
    }
  })
}

// 日志表格变化
const handleLogTableChange = (pag) => {
  logPagination.current = pag.current
  logPagination.pageSize = pag.pageSize
  loadLogList()
}

// 日志搜索
const handleLogSearch = () => {
  logPagination.current = 1
  loadLogList()
}

// 日志日期变化
const handleLogDateChange = () => {
  logPagination.current = 1
  loadLogList()
}

// 日志重置
const handleLogReset = () => {
  logSearch.value = ''
  logDateRange.value = null
  logPagination.current = 1
  loadLogList()
}

// 工具函数
const getOperationTypeColor = (type) => {
  const map = {
    'CREATE': 'green',
    'UPDATE': 'blue',
    'DELETE': 'red',
    'LOGIN': 'cyan',
    'LOGOUT': 'default'
  }
  return map[type] || 'default'
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

onMounted(() => {
  loadCategoryTree()
  loadRegionList()
  loadSystemConfig()
  loadLogList()
})
</script>

<style scoped>
.system-config-page {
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

.category-section,
.region-section,
.config-section,
.logs-section {
  padding: 24px 0;
}

.section-header {
  margin-bottom: 16px;
}

.tree-node {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.tree-actions {
  opacity: 0;
  transition: opacity 0.3s;
}

.tree-node:hover .tree-actions {
  opacity: 1;
}

.logo-upload {
  width: 120px;
  height: 120px;
  border: 2px dashed #d9d9d9;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s;
}

.logo-upload:hover {
  border-color: #8b4513;
}

.logo-preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 6px;
}

.logo-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  color: #999;
}

.logo-placeholder i {
  font-size: 32px;
}

:deep(.ant-btn-primary) {
  background: linear-gradient(135deg, #8b4513 0%, #a0522d 100%);
  border: none;
}

:deep(.ant-tabs-tab-active .ant-tabs-tab-btn) {
  color: #8b4513;
}

:deep(.ant-tabs-ink-bar) {
  background: #8b4513;
}
</style>
