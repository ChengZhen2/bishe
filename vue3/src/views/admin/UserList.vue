<template>
  <div class="user-list-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">
        <i class="fas fa-users"></i>
        用户管理
      </h2>
    </div>

    <a-card class="box-card">
      <!-- 搜索栏 -->
      <div class="search-bar">
        <a-space :size="[16, 16]" wrap>
          <a-input
            v-model:value="searchForm.username"
            placeholder="用户名"
            class="search-input"
            allow-clear
            @pressEnter="handleSearch"
          >
            <template #prefix>
              <i class="fas fa-user"></i>
            </template>
          </a-input>

          <a-input
            v-model:value="searchForm.email"
            placeholder="邮箱"
            class="search-input"
            allow-clear
            @pressEnter="handleSearch"
          >
            <template #prefix>
              <i class="fas fa-envelope"></i>
            </template>
          </a-input>

          <a-select
            v-model:value="searchForm.userType"
            placeholder="用户类型"
            class="search-select"
            allow-clear
            style="width: 150px"
          >
            <a-select-option value="ADMIN">管理员</a-select-option>
            <a-select-option value="USER">普通用户</a-select-option>
            <a-select-option value="SELLER">商家</a-select-option>
          </a-select>

          <a-select
            v-model:value="searchForm.status"
            placeholder="状态"
            class="search-select"
            allow-clear
            style="width: 120px"
          >
            <a-select-option value="ACTIVE">正常</a-select-option>
            <a-select-option value="INACTIVE">未激活</a-select-option>
            <a-select-option value="BANNED">已封禁</a-select-option>
          </a-select>

          <a-button type="primary" @click="handleSearch">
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

      <!-- 操作栏 -->
      <div class="action-bar">
        <a-space>
          <a-button type="primary" @click="handleCreate">
            <template #icon>
              <i class="fas fa-plus"></i>
            </template>
            新增用户
          </a-button>
          <a-button
            :disabled="selectedRowKeys.length === 0"
            @click="handleBatchEnable"
          >
            <template #icon>
              <i class="fas fa-check"></i>
            </template>
            批量启用
          </a-button>
          <a-button
            danger
            :disabled="selectedRowKeys.length === 0"
            @click="handleBatchDisable"
          >
            <template #icon>
              <i class="fas fa-ban"></i>
            </template>
            批量禁用
          </a-button>
          <a-button
            danger
            :disabled="selectedRowKeys.length === 0"
            @click="handleBatchDelete"
          >
            <template #icon>
              <i class="fas fa-trash"></i>
            </template>
            批量删除
          </a-button>
        </a-space>
      </div>

      <!-- 提示信息 -->
      <div class="table-tip" style="margin-bottom: 16px; color: #666; font-size: 12px;">
        <i class="fas fa-info-circle"></i> 提示：勾选用户后可使用批量操作功能（批量启用、批量禁用、批量删除）
      </div>

      <!-- 用户表格 -->
      <a-table
        :columns="columns"
        :data-source="userList"
        :loading="loading"
        :pagination="pagination"
        :row-selection="rowSelection"
        :row-key="record => record.id"
        :scroll="{ x: 1400 }"
        @change="handleTableChange"
      >
        <template #bodyCell="{ column, record }">
          <!-- 头像 -->
          <template v-if="column.key === 'avatar'">
            <a-avatar :src="getAvatarUrl(record.avatar)" :size="40">
              {{ record.name?.charAt(0) || record.username?.charAt(0) }}
            </a-avatar>
          </template>

          <!-- 性别 -->
          <template v-else-if="column.key === 'sex'">
            <a-tag :color="record.sex === '男' ? 'blue' : 'pink'">
              {{ record.sex || '未知' }}
            </a-tag>
          </template>

          <!-- 用户类型 -->
          <template v-else-if="column.key === 'userType'">
            <a-tag :color="getUserTypeColor(record.userType)">
              {{ getUserTypeLabel(record.userType) }}
            </a-tag>
          </template>

          <!-- 状态 -->
          <template v-else-if="column.key === 'status'">
            <a-switch
              :checked="record.status === 'ACTIVE'"
              @change="(checked) => handleStatusChange(record, checked)"
            />
          </template>

          <!-- 创建时间 -->
          <template v-else-if="column.key === 'createdAt'">
            {{ formatDate(record.createdAt) }}
          </template>

          <!-- 操作 -->
          <template v-else-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="handleView(record)">
                <i class="fas fa-eye"></i> 查看
              </a-button>
              <a-button type="link" size="small" @click="handleEdit(record)">
                <i class="fas fa-edit"></i> 编辑
              </a-button>
              <a-dropdown>
                <a-button type="link" size="small">
                  更多 <i class="fas fa-chevron-down"></i>
                </a-button>
                <template #overlay>
                  <a-menu>
                    <a-menu-item @click="handleChangeRole(record)">
                      <i class="fas fa-user-tag"></i> 修改角色
                    </a-menu-item>
                    <a-menu-item
                      v-if="record.status === 'ACTIVE'"
                      danger
                      @click="handleBan(record)"
                    >
                      <i class="fas fa-ban"></i> 封禁
                    </a-menu-item>
                    <a-menu-item
                      v-else
                      @click="handleUnban(record)"
                    >
                      <i class="fas fa-check"></i> 解封
                    </a-menu-item>
                    <a-menu-item
                      v-if="record.userType !== 'ADMIN'"
                      danger
                      @click="handleDelete(record)"
                    >
                      <i class="fas fa-trash"></i> 删除
                    </a-menu-item>
                  </a-menu>
                </template>
              </a-dropdown>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>

    <!-- 用户详情对话框 -->
    <a-modal
      v-model:open="detailVisible"
      title="用户详情"
      width="800px"
      :footer="null"
    >
      <a-descriptions :column="2" bordered v-if="currentUser">
        <a-descriptions-item label="用户ID">{{ currentUser.id }}</a-descriptions-item>
        <a-descriptions-item label="用户名">{{ currentUser.username }}</a-descriptions-item>
        <a-descriptions-item label="姓名">{{ currentUser.name || currentUser.nickname }}</a-descriptions-item>
        <a-descriptions-item label="邮箱">{{ currentUser.email }}</a-descriptions-item>
        <a-descriptions-item label="手机">{{ currentUser.phone }}</a-descriptions-item>
        <a-descriptions-item label="性别">{{ currentUser.sex || '未知' }}</a-descriptions-item>
        <a-descriptions-item label="用户类型">
          <a-tag :color="getUserTypeColor(currentUser.userType)">
            {{ getUserTypeLabel(currentUser.userType) }}
          </a-tag>
        </a-descriptions-item>
        <a-descriptions-item label="状态">
          <a-tag :color="currentUser.status === 'ACTIVE' ? 'green' : 'red'">
            {{ getStatusLabel(currentUser.status) }}
          </a-tag>
        </a-descriptions-item>
        <a-descriptions-item label="注册时间">{{ formatDate(currentUser.createdAt) }}</a-descriptions-item>
        <a-descriptions-item label="最后登录">{{ formatDate(currentUser.lastLoginTime) }}</a-descriptions-item>
      </a-descriptions>
    </a-modal>

    <!-- 编辑用户对话框 -->
    <a-modal
      v-model:open="editVisible"
      title="编辑用户"
      width="600px"
      @ok="handleEditSubmit"
    >
      <a-form
        ref="editFormRef"
        :model="editForm"
        :rules="editRules"
        :label-col="{ span: 6 }"
        :wrapper-col="{ span: 18 }"
      >
        <a-form-item label="用户名" name="username">
          <a-input v-model:value="editForm.username" disabled />
        </a-form-item>
        <a-form-item label="姓名" name="name">
          <a-input v-model:value="editForm.name" />
        </a-form-item>
        <a-form-item label="邮箱" name="email">
          <a-input v-model:value="editForm.email" />
        </a-form-item>
        <a-form-item label="手机" name="phone">
          <a-input v-model:value="editForm.phone" />
        </a-form-item>
        <a-form-item label="性别" name="sex">
          <a-radio-group v-model:value="editForm.sex">
            <a-radio value="男">男</a-radio>
            <a-radio value="女">女</a-radio>
          </a-radio-group>
        </a-form-item>
      </a-form>
    </a-modal>

    <!-- 创建用户对话框 -->
    <a-modal
      v-model:open="createVisible"
      title="新增用户"
      width="600px"
      @ok="handleCreateSubmit"
      @cancel="handleCreateCancel"
    >
      <a-form
        ref="createFormRef"
        :model="createForm"
        :rules="createRules"
        :label-col="{ span: 6 }"
        :wrapper-col="{ span: 18 }"
      >
        <a-form-item label="用户名" name="username">
          <a-input v-model:value="createForm.username" placeholder="请输入用户名" />
        </a-form-item>
        <a-form-item label="密码" name="password">
          <a-input-password v-model:value="createForm.password" placeholder="请输入密码" />
        </a-form-item>
        <a-form-item label="邮箱" name="email">
          <a-input v-model:value="createForm.email" placeholder="请输入邮箱" />
        </a-form-item>
        <a-form-item label="手机号" name="phone">
          <a-input v-model:value="createForm.phone" placeholder="请输入手机号" />
        </a-form-item>
        <a-form-item label="姓名" name="nickname">
          <a-input v-model:value="createForm.nickname" placeholder="请输入姓名" />
        </a-form-item>
        <a-form-item label="性别" name="sex">
          <a-radio-group v-model:value="createForm.sex">
            <a-radio value="男">男</a-radio>
            <a-radio value="女">女</a-radio>
          </a-radio-group>
        </a-form-item>
        <a-form-item label="用户类型" name="userType">
          <a-select v-model:value="createForm.userType" style="width: 100%">
            <a-select-option value="USER">普通用户</a-select-option>
            <a-select-option value="SELLER">商家</a-select-option>
            <a-select-option value="ADMIN">管理员</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="状态" name="status">
          <a-radio-group v-model:value="createForm.status">
            <a-radio :value="1">启用</a-radio>
            <a-radio :value="0">禁用</a-radio>
          </a-radio-group>
        </a-form-item>
      </a-form>
    </a-modal>

    <!-- 修改角色对话框 -->
    <a-modal
      v-model:open="roleVisible"
      title="修改用户角色"
      @ok="handleRoleSubmit"
    >
      <a-form :label-col="{ span: 6 }" :wrapper-col="{ span: 18 }">
        <a-form-item label="当前角色">
          <a-tag :color="getUserTypeColor(currentUser?.userType)">
            {{ getUserTypeLabel(currentUser?.userType) }}
          </a-tag>
        </a-form-item>
        <a-form-item label="新角色">
          <a-select v-model:value="newRole" style="width: 100%">
            <a-select-option value="USER">普通用户</a-select-option>
            <a-select-option value="SELLER">商家</a-select-option>
            <a-select-option value="ADMIN">管理员</a-select-option>
          </a-select>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { message, Modal } from 'ant-design-vue'
import {
  createAdminUser,
  getAdminUserPage,
  getAdminUserDetail,
  deleteAdminUser,
  updateAdminUser,
  updateUserStatus,
  updateUserRole,
  batchUpdateUserStatus,
  deleteAdminUser
} from '@/api/AdminApi'

// 数据
const loading = ref(false)
const userList = ref([])
const selectedRowKeys = ref([])
const detailVisible = ref(false)
const editVisible = ref(false)
const createVisible = ref(false)
const roleVisible = ref(false)
const currentUser = ref(null)
const newRole = ref('')

// 搜索表单
const searchForm = reactive({
  username: '',
  email: '',
  userType: null,
  status: null
})

// 创建表单
const createForm = reactive({
  username: '',
  password: '',
  email: '',
  phone: '',
  nickname: '',
  sex: '',
  userType: 'USER',
  status: 1
})

const createFormRef = ref(null)

// 创建表单校验规则
const createRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]+$/, message: '用户名只能包含字母、数字和下划线', trigger: 'blur' },
    { min: 3, max: 50, message: '用户名长度必须在3到50个字符之间', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 50, message: '密码长度必须在6到50个字符之间', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  userType: [
    { required: true, message: '请选择用户类型', trigger: 'change' }
  ]
}

// 编辑表单
const editForm = reactive({
  id: null,
  username: '',
  name: '',
  email: '',
  phone: '',
  sex: ''
})

const editFormRef = ref(null)

// 编辑表单校验规则
const editRules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ]
}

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
    title: '头像',
    key: 'avatar',
    width: 80,
    align: 'center'
  },
  {
    title: '用户名',
    dataIndex: 'username',
    key: 'username',
    width: 150
  },
  {
    title: '姓名',
    dataIndex: 'name',
    key: 'name',
    width: 120
  },
  {
    title: '邮箱',
    dataIndex: 'email',
    key: 'email',
    width: 200
  },
  {
    title: '手机',
    dataIndex: 'phone',
    key: 'phone',
    width: 120
  },
  {
    title: '性别',
    key: 'sex',
    width: 80,
    align: 'center'
  },
  {
    title: '用户类型',
    key: 'userType',
    width: 120,
    align: 'center'
  },
  {
    title: '状态',
    key: 'status',
    width: 100,
    align: 'center'
  },
  {
    title: '注册时间',
    key: 'createdAt',
    width: 180
  },
  {
    title: '操作',
    key: 'action',
    width: 200,
    fixed: 'right'
  }
]

// 行选择配置
const rowSelection = computed(() => ({
  selectedRowKeys: selectedRowKeys.value,
  onChange: (keys) => {
    selectedRowKeys.value = keys
  }
}))

// 加载用户列表
const loadUserList = () => {
  loading.value = true
  const params = {
    current: pagination.current,
    size: pagination.pageSize,
    username: searchForm.username || null,
    email: searchForm.email || null,
    userType: searchForm.userType,
    status: searchForm.status
  }

  getAdminUserPage(params, {
    onSuccess: (res) => {
      userList.value = res.records || []
      pagination.total = res.total || 0
      loading.value = false
    },
    onError: () => {
      loading.value = false
      message.error('获取用户列表失败')
    }
  })
}

// 表格变化
const handleTableChange = (pag) => {
  pagination.current = pag.current
  pagination.pageSize = pag.pageSize
  loadUserList()
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  loadUserList()
}

// 重置
const handleReset = () => {
  Object.assign(searchForm, {
    username: '',
    email: '',
    userType: null,
    status: null
  })
  pagination.current = 1
  loadUserList()
}

// 创建用户
const handleCreate = () => {
  // 重置表单
  Object.assign(createForm, {
    username: '',
    password: '',
    email: '',
    phone: '',
    nickname: '',
    sex: '',
    userType: 'USER',
    status: 1
  })
  createVisible.value = true
}

// 提交创建
const handleCreateSubmit = async () => {
  if (!createFormRef.value) return

  try {
    await createFormRef.value.validate()
    await createAdminUser({
      username: createForm.username,
      password: createForm.password,
      email: createForm.email,
      phone: createForm.phone,
      nickname: createForm.nickname,
      sex: createForm.sex,
      userType: createForm.userType,
      status: createForm.status
    }, {
      successMsg: '用户创建成功',
      onSuccess: () => {
        createVisible.value = false
        loadUserList()
      },
      onError: (error) => {
        console.error('创建用户失败:', error)
        // 错误信息已经在request.js中显示，这里不需要重复显示
      }
    })
  } catch (error) {
    if (!error.errorFields) {
      // 表单验证错误，不需要显示额外错误信息
      console.error('表单验证失败:', error)
    }
  }
}

// 取消创建
const handleCreateCancel = () => {
  createVisible.value = false
  if (createFormRef.value) {
    createFormRef.value.resetFields()
  }
}

// 查看详情
const handleView = async (record) => {
  currentUser.value = record
  try {
    const data = await getAdminUserDetail(record.id)
    currentUser.value = data
    detailVisible.value = true
  } catch (error) {
    message.error('获取用户详情失败')
  }
}

// 编辑
const handleEdit = async (record) => {
  currentUser.value = record
  try {
    const data = await getAdminUserDetail(record.id)
    Object.assign(editForm, {
      id: data.id,
      username: data.username,
      name: data.name || data.nickname,
      email: data.email,
      phone: data.phone,
      sex: data.sex || '男'
    })
    editVisible.value = true
  } catch (error) {
    message.error('获取用户信息失败')
  }
}

// 提交编辑
const handleEditSubmit = async () => {
  if (!editFormRef.value) return

  try {
    await editFormRef.value.validate()
    await updateAdminUser(editForm.id, {
      name: editForm.name,
      email: editForm.email,
      phone: editForm.phone,
      sex: editForm.sex
    }, {
      successMsg: '更新成功'
    })
    editVisible.value = false
    loadUserList()
  } catch (error) {
    if (!error.errorFields) {
      message.error('更新失败')
    }
  }
}

// 状态切换
const handleStatusChange = (record, checked) => {
  const status = checked ? 'ACTIVE' : 'INACTIVE'
  updateUserStatus(record.id, status, {
    successMsg: checked ? '已启用' : '已禁用',
    onSuccess: () => {
      loadUserList()
    }
  })
}

// 封禁
const handleBan = (record) => {
  Modal.confirm({
    title: '确认封禁',
    content: `确定要封禁用户 ${record.username} 吗？`,
    onOk: () => {
      updateUserStatus(record.id, 'BANNED', {
        successMsg: '已封禁',
        onSuccess: () => {
          loadUserList()
        }
      })
    }
  })
}

// 解封
const handleUnban = (record) => {
  updateUserStatus(record.id, 'ACTIVE', {
    successMsg: '已解封',
    onSuccess: () => {
      loadUserList()
    }
  })
}

// 删除用户
const handleDelete = (record) => {
  Modal.confirm({
    title: '确认删除',
    content: `确定要删除用户 ${record.username} 吗？此操作不可恢复！`,
    okText: '确定',
    okType: 'danger',
    cancelText: '取消',
    onOk: async () => {
      try {
        await deleteAdminUser(record.id, {
          successMsg: '删除成功',
          onSuccess: () => {
            loadUserList()
          },
          onError: (error) => {
            console.error('删除用户失败:', error)
            message.error(error.message || '删除失败')
          }
        })
      } catch (error) {
        console.error('删除用户异常:', error)
        // 错误已经在onError中处理，这里不需要重复处理
      }
    }
  })
}

// 修改角色
const handleChangeRole = (record) => {
  currentUser.value = record
  newRole.value = record.userType
  roleVisible.value = true
}

// 提交角色修改
const handleRoleSubmit = () => {
  if (!newRole.value) {
    message.warning('请选择新角色')
    return
  }
  updateUserRole(currentUser.value.id, newRole.value, {
    successMsg: '角色修改成功',
    onSuccess: () => {
      roleVisible.value = false
      loadUserList()
    }
  })
}

// 批量启用
const handleBatchEnable = () => {
  if (selectedRowKeys.value.length === 0) {
    message.warning('请选择要操作的用户')
    return
  }
  batchUpdateUserStatus(selectedRowKeys.value, 'ACTIVE', {
    successMsg: '批量启用成功',
    onSuccess: () => {
      selectedRowKeys.value = []
      loadUserList()
    }
  })
}

// 批量禁用
const handleBatchDisable = () => {
  if (selectedRowKeys.value.length === 0) {
    message.warning('请选择要操作的用户')
    return
  }
  Modal.confirm({
    title: '确认批量禁用',
    content: `确定要禁用选中的 ${selectedRowKeys.value.length} 个用户吗？`,
    onOk: () => {
      batchUpdateUserStatus(selectedRowKeys.value, 'INACTIVE', {
        successMsg: '批量禁用成功',
        onSuccess: () => {
          selectedRowKeys.value = []
          loadUserList()
        }
      })
    }
  })
}

// 批量删除
const handleBatchDelete = () => {
  if (selectedRowKeys.value.length === 0) {
    message.warning('请选择要删除的用户')
    return
  }
  
  // 检查是否包含管理员
  const selectedUsers = userList.value.filter(user => selectedRowKeys.value.includes(user.id))
  const hasAdmin = selectedUsers.some(user => user.userType === 'ADMIN')
  
  if (hasAdmin) {
    message.warning('不能删除管理员账号')
    return
  }
  
  Modal.confirm({
    title: '确认批量删除',
    content: `确定要删除选中的 ${selectedRowKeys.value.length} 个用户吗？此操作不可恢复！`,
    okText: '确定',
    okType: 'danger',
    cancelText: '取消',
    onOk: () => {
      // 逐个删除用户
      const deletePromises = selectedRowKeys.value.map(userId => 
        deleteAdminUser(userId, {
          onError: (error) => {
            console.error(`删除用户 ${userId} 失败:`, error)
          }
        })
      )
      
      Promise.all(deletePromises).then(() => {
        message.success('批量删除完成')
        selectedRowKeys.value = []
        loadUserList()
      }).catch(() => {
        message.error('部分用户删除失败，请查看控制台')
        loadUserList()
      })
    }
  })
}

// 工具函数
const getAvatarUrl = (avatar) => {
  if (!avatar) return ''
  if (avatar.startsWith('http')) return avatar
  return `/api/file/preview/${avatar}`
}

const getUserTypeLabel = (type) => {
  const map = {
    ADMIN: '管理员',
    USER: '普通用户',
    SELLER: '商家'
  }
  return map[type] || type
}

const getUserTypeColor = (type) => {
  const map = {
    ADMIN: 'red',
    USER: 'green',
    SELLER: 'blue'
  }
  return map[type] || 'default'
}

const getStatusLabel = (status) => {
  const map = {
    ACTIVE: '正常',
    INACTIVE: '未激活',
    BANNED: '已封禁'
  }
  return map[status] || status
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

onMounted(() => {
  loadUserList()
})
</script>

<style scoped>
.user-list-page {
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

.search-bar {
  margin-bottom: 16px;
  padding: 16px;
  background: rgba(139, 69, 19, 0.02);
  border-radius: 8px;
}

.action-bar {
  margin-bottom: 16px;
}

:deep(.ant-btn-primary) {
  background: linear-gradient(135deg, #8b4513 0%, #a0522d 100%);
  border: none;
}

:deep(.ant-btn-primary:hover) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(139, 69, 19, 0.4);
}

:deep(.ant-pagination-item-active) {
  border-color: #8b4513;
  background: #8b4513;
}

:deep(.ant-pagination-item-active a) {
  color: #fff;
}
</style>
