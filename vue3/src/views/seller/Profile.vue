<template>
  <div class="profile-container">
    <a-card class="profile-card">
      <template #title>
        <div class="card-header">
          <h2>商家个人中心</h2>
        </div>
      </template>

      <a-tabs v-model:activeKey="activeTab">
        <!-- 基本信息 Tab -->
        <a-tab-pane key="basic" tab="基本信息">
          <div class="profile-info">
            <div class="avatar-container">
              <a-avatar :size="100" :src="avatarUrl">
                {{ sellerForm.name?.charAt(0) || 'S' }}
              </a-avatar>
              <a-upload
                class="avatar-uploader"
                :action="uploadAction"
                :show-upload-list="false"
                :custom-request="customUploadAvatar"
                :before-upload="beforeAvatarUpload"
              >
                <a-button size="small" type="primary">更换头像</a-button>
              </a-upload>
            </div>

            <div class="info-form">
              <a-form
                ref="sellerFormRef"
                :model="sellerForm"
                :rules="rules"
                :label-col="{ span: 6 }"
                :wrapper-col="{ span: 18 }"
              >
                <a-form-item label="用户名" name="username">
                  <a-input v-model:value="sellerForm.username" disabled />
                </a-form-item>

                <a-form-item label="姓名" name="name">
                  <a-input v-model:value="sellerForm.name" />
                </a-form-item>

                <a-form-item label="性别" name="sex">
                  <a-radio-group v-model:value="sellerForm.sex">
                    <a-radio value="男">男</a-radio>
                    <a-radio value="女">女</a-radio>
                  </a-radio-group>
                </a-form-item>

                <a-form-item label="电子邮箱" name="email">
                  <a-input v-model:value="sellerForm.email" />
                </a-form-item>

                <a-form-item label="手机号码" name="phone">
                  <a-input v-model:value="sellerForm.phone" />
                </a-form-item>

                <a-form-item :wrapper-col="{ offset: 6, span: 18 }">
                  <a-button type="primary" @click="submitSellerInfo">
                    保存修改
                  </a-button>
                </a-form-item>
              </a-form>
            </div>
          </div>
        </a-tab-pane>

        <!-- 店铺信息 Tab -->
        <a-tab-pane key="shop" tab="店铺信息">
          <div class="shop-info-section">
            <a-form
              ref="shopFormRef"
              :model="shopForm"
              :rules="shopRules"
              :label-col="{ span: 6 }"
              :wrapper-col="{ span: 18 }"
            >
              <a-form-item label="店铺名称" name="name">
                <a-input v-model:value="shopForm.name" placeholder="请输入店铺名称" />
              </a-form-item>

              <a-form-item label="店铺简介" name="description">
                <a-textarea
                  v-model:value="shopForm.description"
                  placeholder="请输入店铺简介"
                  :rows="4"
                />
              </a-form-item>

              <a-form-item label="店铺Logo" name="logo">
                <a-upload
                  :action="uploadAction"
                  :show-upload-list="false"
                  :custom-request="customUploadLogo"
                  :before-upload="beforeLogoUpload"
                >
                  <div class="logo-upload">
                    <img v-if="shopForm.logo" :src="shopForm.logo" alt="店铺Logo" class="logo-preview" />
                    <div v-else class="logo-placeholder">
                      <i class="fas fa-image"></i>
                      <span>点击上传Logo</span>
                    </div>
                  </div>
                </a-upload>
              </a-form-item>

              <a-form-item label="联系电话" name="phone">
                <a-input v-model:value="shopForm.phone" placeholder="请输入联系电话" />
              </a-form-item>

              <a-form-item label="联系地址" name="address">
                <a-textarea
                  v-model:value="shopForm.address"
                  placeholder="请输入联系地址"
                  :rows="3"
                />
              </a-form-item>

              <a-form-item label="营业状态" name="status">
                <a-switch
                  v-model:checked="shopForm.status"
                  checked-children="营业中"
                  un-checked-children="已关闭"
                />
              </a-form-item>

              <a-form-item :wrapper-col="{ offset: 6, span: 18 }">
                <a-button type="primary" @click="submitShopInfo">
                  保存店铺信息
                </a-button>
              </a-form-item>
            </a-form>
          </div>
        </a-tab-pane>

        <!-- 修改密码 Tab -->
        <a-tab-pane key="password" tab="修改密码">
          <a-form
            ref="passwordFormRef"
            :model="passwordForm"
            :rules="passwordRules"
            :label-col="{ span: 6 }"
            :wrapper-col="{ span: 18 }"
            style="max-width: 500px; margin: 0 auto"
          >
            <a-form-item label="旧密码" name="oldPassword">
              <a-input-password
                v-model:value="passwordForm.oldPassword"
                placeholder="请输入旧密码"
              />
            </a-form-item>

            <a-form-item label="新密码" name="newPassword">
              <a-input-password
                v-model:value="passwordForm.newPassword"
                placeholder="请输入新密码"
              />
            </a-form-item>

            <a-form-item label="确认新密码" name="confirmPassword">
              <a-input-password
                v-model:value="passwordForm.confirmPassword"
                placeholder="请再次输入新密码"
              />
            </a-form-item>

            <a-form-item :wrapper-col="{ offset: 6, span: 18 }">
              <a-button type="primary" @click="submitPassword">
                修改密码
              </a-button>
            </a-form-item>
          </a-form>
        </a-tab-pane>
      </a-tabs>
    </a-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { message, Modal } from 'ant-design-vue'
import { useUserStore } from '@/store/user'
import { useSellerStore } from '@/store/seller'
import request from '@/utils/request'
import { getSellerInfo, updateSellerInfo, getShopInfo, saveShopInfo } from '@/api/SellerApi'
import { updatePassword } from '@/api/user'

const uploadAction = '#'
const userStore = useUserStore()
const sellerStore = useSellerStore()
const activeTab = ref('basic')

// 表单引用
const sellerFormRef = ref(null)
const shopFormRef = ref(null)
const passwordFormRef = ref(null)

// 商家表单数据
const sellerForm = reactive({
  id: '',
  username: '',
  name: '',
  email: '',
  phone: '',
  sex: '',
  avatar: ''
})

// 店铺表单数据
const shopForm = reactive({
  id: null,
  name: '',
  description: '',
  logo: '',
  phone: '',
  address: '',
  status: true
})

// 密码表单数据
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 头像地址
const avatarUrl = computed(() => {
  return sellerForm.avatar
})

// 表单校验规则
const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: ['blur', 'change'] }
  ],
  phone: [
    { required: false, trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: ['blur', 'change'] }
  ]
}

// 店铺表单校验规则
const shopRules = {
  name: [{ required: true, message: '请输入店铺名称', trigger: 'blur' }],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: ['blur', 'change'] }
  ]
}

// 密码表单校验规则
const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入旧密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能小于6个字符', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能小于6个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: ['blur', 'change']
    }
  ]
}

// 获取商家信息
const getSellerInfoData = async () => {
  try {
    const data = await getSellerInfo()
    sellerForm.id = data.id || ''
    sellerForm.username = data.username || ''
    sellerForm.name = data.nickname || data.name || ''
    sellerForm.email = data.email || ''
    sellerForm.phone = data.phone || ''
    sellerForm.sex = data.sex || '男'
    sellerForm.avatar = data.avatar || ''

    sellerStore.setSellerInfo(data)
  } catch (error) {
    console.error('获取商家信息失败', error)
    message.error('获取商家信息失败')
  }
}

// 获取店铺信息
const getShopInfoData = async () => {
  try {
    const data = await getShopInfo()
    if (data) {
      shopForm.id = data.id
      shopForm.name = data.name || ''
      shopForm.description = data.description || ''
      shopForm.logo = data.logo || ''
      shopForm.phone = data.phone || ''
      shopForm.address = data.address || ''
      shopForm.status = data.status !== false

      sellerStore.setShopInfo(data)
    }
  } catch (error) {
    console.error('获取店铺信息失败', error)
    // 店铺信息不存在时不显示错误
  }
}

// 上传头像前的校验
const beforeAvatarUpload = (file) => {
  const isJPG = file.type === 'image/jpeg'
  const isPNG = file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isJPG && !isPNG) {
    message.error('头像只能是 JPG 或 PNG 格式!')
    return false
  }
  if (!isLt2M) {
    message.error('头像大小不能超过 2MB!')
    return false
  }
  return true
}

// 自定义头像上传
const customUploadAvatar = async (options) => {
  try {
    const { file } = options
    const formData = new FormData()
    formData.append('file', file)
    formData.append('businessType', 'SELLER_AVATAR')
    formData.append('businessId', sellerForm.id.toString())
    formData.append('businessField', 'avatar')
    formData.append('replaceOld', 'true')

    const response = await request.post('/file/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
        Authorization: `Bearer ${userStore.token}`
      }
    })

    const avatarPath = response.filePath || response.path
    sellerForm.avatar = avatarPath

    await updateSellerInfo({ avatar: avatarPath })
    options.onSuccess(response)
    message.success('头像上传成功')
  } catch (error) {
    options.onError(error)
    message.error('头像上传失败: ' + (error.message || '未知错误'))
  }
}

// Logo上传前的校验
const beforeLogoUpload = (file) => {
  const isJPG = file.type === 'image/jpeg'
  const isPNG = file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isJPG && !isPNG) {
    message.error('Logo只能是 JPG 或 PNG 格式!')
    return false
  }
  if (!isLt2M) {
    message.error('Logo大小不能超过 2MB!')
    return false
  }
  return true
}

// 自定义Logo上传
const customUploadLogo = async (options) => {
  try {
    const { file } = options
    const formData = new FormData()
    formData.append('file', file)
    formData.append('businessType', 'SHOP_LOGO')
    formData.append('businessId', shopForm.id || 'new')
    formData.append('businessField', 'logo')
    formData.append('replaceOld', 'true')

    const response = await request.post('/file/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
        Authorization: `Bearer ${userStore.token}`
      }
    })

    const logoPath = response.filePath || response.path
    shopForm.logo = logoPath

    options.onSuccess(response)
    message.success('Logo上传成功')
  } catch (error) {
    options.onError(error)
    message.error('Logo上传失败: ' + (error.message || '未知错误'))
  }
}

// 提交商家信息
const submitSellerInfo = async () => {
  if (!sellerFormRef.value) return

  try {
    await sellerFormRef.value.validate()
    await updateSellerInfo({
      name: sellerForm.name,
      email: sellerForm.email,
      phone: sellerForm.phone,
      sex: sellerForm.sex
    })
    message.success('个人信息更新成功!')
    getSellerInfoData()
  } catch (error) {
    if (!error.errorFields) {
      message.error('保存个人信息失败: ' + (error.message || '未知错误'))
    }
  }
}

// 提交店铺信息
const submitShopInfo = async () => {
  if (!shopFormRef.value) return

  try {
    await shopFormRef.value.validate()
    await saveShopInfo(shopForm)
    message.success('店铺信息保存成功!')
    getShopInfoData()
  } catch (error) {
    if (!error.errorFields) {
      message.error('保存店铺信息失败: ' + (error.message || '未知错误'))
    }
  }
}

// 提交密码修改
const submitPassword = async () => {
  if (!passwordFormRef.value) return

  try {
    await passwordFormRef.value.validate()
    await updatePassword(sellerForm.id, {
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    }, {
      successMsg: '密码修改成功，即将跳转到登录页',
      showDefaultMsg: true
    })

    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''

    Modal.info({
      title: '密码修改成功',
      content: '为了您的账户安全，请重新登录',
      okText: '确定',
      onOk: async () => {
        await userStore.logout()
        window.location.href = '/auth/login'
      }
    })

    setTimeout(async () => {
      await userStore.logout()
      window.location.href = '/auth/login'
    }, 3000)
  } catch (error) {
    if (!error.errorFields) {
      message.error(error.message || '密码修改失败')
    }
  }
}

onMounted(() => {
  getSellerInfoData()
  getShopInfoData()
})
</script>

<style scoped>
.profile-container {
  min-height: 100vh;
  background: #faf8f3;
  padding: 32px 20px;
}

.profile-card {
  max-width: 1200px;
  margin: 0 auto;
  border-radius: 8px;
  box-shadow: 0 4px 20px rgba(139, 69, 19, 0.12);
  border: 1px solid #e8e8e8;
}

.profile-card :deep(.ant-card-head) {
  background: linear-gradient(135deg, #8b4513 0%, #a0522d 100%);
  border-bottom: 2px solid rgba(197, 165, 114, 0.3);
}

.profile-card :deep(.ant-card-head-title) {
  color: #fff;
  font-size: 24px;
  font-weight: 700;
  font-family: 'SimSun', '宋体', serif;
  letter-spacing: 3px;
}

.card-header h2 {
  margin: 0;
  color: #fff;
}

.profile-info {
  display: flex;
  flex-direction: column;
  gap: 40px;
}

@media (min-width: 768px) {
  .profile-info {
    flex-direction: row;
  }
}

.avatar-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20px;
  padding: 24px;
  background: rgba(139, 69, 19, 0.03);
  border-radius: 8px;
  border: 1px solid #e8e8e8;
}

.avatar-uploader :deep(.ant-btn-primary) {
  background: linear-gradient(135deg, #8b4513 0%, #a0522d 100%);
  border: none;
  font-weight: 600;
  letter-spacing: 2px;
}

.avatar-uploader :deep(.ant-btn-primary:hover) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(139, 69, 19, 0.4);
}

.info-form {
  flex: 1;
}

.info-form :deep(.ant-btn-primary) {
  background: linear-gradient(135deg, #8b4513 0%, #a0522d 100%);
  border: none;
  font-weight: 600;
  letter-spacing: 2px;
}

.info-form :deep(.ant-btn-primary:hover) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(139, 69, 19, 0.4);
}

.shop-info-section {
  padding: 24px 0;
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

:deep(.ant-tabs-nav) {
  margin-bottom: 28px;
}

:deep(.ant-tabs-tab) {
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 1px;
  color: #666;
}

:deep(.ant-tabs-tab:hover) {
  color: #8b4513;
}

:deep(.ant-tabs-tab-active .ant-tabs-tab-btn) {
  color: #8b4513;
}

:deep(.ant-tabs-ink-bar) {
  background: #8b4513;
}
</style>
