<template>
    <div class="app-container">
    <!-- 整体布局 -->
    <n-layout has-sider class="layout-container">
      <!-- 侧边栏 -->
      <n-layout-sider
        bordered
        collapse-mode="width"
        :collapsed-width="64"
        :width="240"
        :collapsed="collapsed"
        show-trigger
        @collapse="collapsed = true"
        @expand="collapsed = false"
        class="layout-sider"
      >
        <div class="logo-container">
          <n-icon :size="28" class="logo-icon">
            <CubeOutline />
          </n-icon>
           <span v-if="!collapsed" class="logo-text delay-show">在线课程管理系统</span>
        </div>

        <n-menu
          :collapsed="collapsed"
          :collapsed-width="64"
          :options="menuOptions"
          :value="activeMenu"
          @update:value="handleMenuClick"
          class="layout-menu"
        />
      </n-layout-sider>

      <!-- 右侧内容区 -->
      <n-layout class="layout-main">
        <n-layout-header bordered class="layout-header">
          <div class="header-left">
            <n-button text @click="toggleCollapse">
              <template #icon>
                <n-icon :size="20">
                  <MenuOutline v-if="collapsed" />
                  <CloseOutline v-else />
                </n-icon>
              </template>
            </n-button>
            <n-breadcrumb class="breadcrumb">
              <n-breadcrumb-item>首页</n-breadcrumb-item>
              <n-breadcrumb-item>个人信息</n-breadcrumb-item>
            </n-breadcrumb>
          </div>
          
          <div class="header-right">
            <n-dropdown :options="userOptions" @select="handleUserAction">
              <div class="user-avatar">
                <n-avatar :size="32" round>
                  <n-icon><PersonOutline /></n-icon>
                </n-avatar>
                <span class="user-name">{{ displayUserInfo?.realName || userInfo?.realName }}/{{ displayUserInfo?.roleTypeName || userInfo?.roleTypeName }}</span>
              </div>
            </n-dropdown>
          </div>
        </n-layout-header>

        <!-- 主要内容区域 - 个人信息 -->
        <n-layout-content class="layout-content">
          <n-card title="个人信息" class="profile-card" :bordered="false">
            <template #header-extra>
              <n-space>
                <n-button v-if="!isEditing" type="primary" size="large" @click="startEdit">
                  <template #icon>
                    <n-icon><CreateOutline /></n-icon>
                  </template>
                  修改信息
                </n-button>
                <template v-else>
                  <n-button size="large" @click="cancelEdit">取消</n-button>
                  <n-button type="success" size="large" :loading="saving" @click="saveInfo">
                    <template #icon>
                      <n-icon><SaveOutline /></n-icon>
                    </template>
                    保存
                  </n-button>
                </template>
              </n-space>
            </template>

            <!-- 个人信息展示/编辑表单 -->
            <n-form
              ref="formRef"
              :model="formData"
              :rules="rules"
              label-placement="left"
              label-width="120px"
              class="profile-form"
            >
              <!-- 用户名 -->
              <n-form-item label="用户名" path="username">
                <n-input
                  v-model:value="formData.username"
                  placeholder="用户名"
                  disabled
                  size="large"
                />
              </n-form-item>

              <!-- 真实姓名 -->
              <n-form-item label="真实姓名" path="realName">
                <n-input
                  v-model:value="formData.realName"
                  placeholder="真实姓名"
                  :disabled="!isEditing"
                  size="large"
                />
              </n-form-item>

              <!-- 学工号 -->
              <n-form-item label="学工号" path="schoolNumber">
                <n-input
                  v-model:value="formData.schoolNumber"
                  placeholder="学工号"
                  disabled
                  size="large"
                />
              </n-form-item>

              <!-- 角色 -->
              <n-form-item label="角色" path="roleTypeName">
                <n-input
                  v-model:value="formData.roleTypeName"
                  placeholder="角色"
                  disabled
                  size="large"
                />
              </n-form-item>

              <!-- 院系 -->
              <n-form-item label="院系" path="deptName">
                <n-select
                  v-model:value="formData.deptId"
                  :options="deptOptions"
                  placeholder="请选择院系"
                  :disabled="!isEditing"
                  clearable
                  size="large"
                />
              </n-form-item>

              <!-- 手机号 -->
              <n-form-item label="手机号" path="phone">
                <n-input
                  v-model:value="formData.phone"
                  placeholder="手机号"
                  :disabled="!isEditing"
                  size="large"
                />
              </n-form-item>

              <!-- 邮箱 -->
              <n-form-item label="邮箱" path="email">
                <n-input
                  v-model:value="formData.email"
                  placeholder="邮箱"
                  :disabled="!isEditing"
                  size="large"
                />
              </n-form-item>

              <!-- 状态 -->
              <n-form-item label="状态" path="statusName">
                <n-input
                  v-model:value="formData.statusName"
                  placeholder="状态"
                  disabled
                  size="large"
                />
              </n-form-item>
            </n-form>
          </n-card>
        </n-layout-content>

        <n-layout-footer bordered class="layout-footer">
          <span>在线课程管理系统 | 基于 Vue 3 + Maven 构建</span>
        </n-layout-footer>
      </n-layout>
    </n-layout>
  </div>
</template>

<script setup>
import { ref, h, onMounted, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useMessage, useDialog } from 'naive-ui'
import api from '@/utils/api'
import {
  CubeOutline,
  MenuOutline,
  CloseOutline,
  PersonOutline,
  BarChartOutline,
  DocumentTextOutline,
  PeopleOutline,
  ChatbubblesOutline,
  CreateOutline,
  SaveOutline
} from '@vicons/ionicons5'
import { RouterLink } from 'vue-router'

const message = useMessage()
const dialog = useDialog()
const router = useRouter()
const collapsed = ref(false)
const isEditing = ref(false)
const saving = ref(false)
const formRef = ref(null)

// 院系列表
const deptOptions = ref([])

// 用户信息
const userInfo = ref(null)
const displayUserInfo = ref(null)

// 表单数据
const formData = reactive({
  userId: null,
  username: '',
  realName: '',
  schoolNumber: '',
  roleType: null,
  roleTypeName: '',
  deptId: null,
  deptName: '',
  phone: '',
  email: '',
  status: null,
  statusName: ''
})

// 表单验证规则
const rules = {
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '真实姓名长度在 2-20 个字符', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

// 菜单配置
const menuOptions = [
  {
    label: () => h(RouterLink, { to: '/personalcenter' }, { default: () => '个人信息' }),
    key: 'personalcenter',
    icon: () => h(BarChartOutline)
  },
  {
    label: '学生管理',
    key: 'users',
    icon: () => h(PeopleOutline),
    children: [
      { label: () => h(RouterLink, { to: '/chooselesson' }, { default: () => '学生选课' }), key: 'studentchoose'},
      { label: () => h(RouterLink, { to: '/grade' }, { default: () => '学生成绩' }), key: 'studentgrade' }
    ]
  },
  {
    label: '课程管理',
    key: 'content',
    icon: () => h(DocumentTextOutline),
    children: [
      { label: () => h(RouterLink, { to: '/releaselesson' }, { default: () => '发布课程' }), key: 'lessonrelease' },
      { label: () => h(RouterLink, { to: '/homework' }, { default: () => '课程作业' }), key: 'homework' }
    ]
  },
  {
    label: '课程工具',
    key: 'tool',
    icon: () => h(ChatbubblesOutline),
    children:[
      { label: () => h(RouterLink, { to: '/signin' }, { default: () => '打分' }), key: 'signin' }
    ]
  }
]

const activeMenu = ref('personalcenter')
const userOptions = [
  { label: '个人信息', key: 'profile' },
  { type: 'divider', key: 'divider1' },
  { label: '退出登录', key: 'logout' }
]

// 获取院系列表
const fetchDeptList = async () => {
  try {
    const response = await api.get('http://localhost:8080/department')
    if (response.data && response.data.code === 200) {
      const deptData = response.data.data || []
      deptOptions.value = deptData.map(item => ({
        label: item.dept_name || item.deptName,
        value: item.dept_id || item.deptId
      }))
    } //else {
      //setStaticDeptOptions()
    //}
  } catch (error) {
    console.error('获取院系列表失败:', error)
    //setStaticDeptOptions()
  }
}

// 静态院系数据
// const setStaticDeptOptions = () => {
//   deptOptions.value = [
//     { label: '计算机学院', value: 1 },
//     { label: '电子信息学院', value: 2 },
//     { label: '经济管理学院', value: 3 },
//     { label: '外国语学院', value: 4 },
//     { label: '理学院', value: 5 },
//     { label: '文学院', value: 6 },
//     { label: '艺术学院', value: 7 },
//     { label: '马克思主义学院', value: 8 },
//     { label: '体育学院', value: 9 },
//     { label: '法学院', value: 10 }
//   ]
// }

// 获取用户信息
const getUserInfo = async () => {
  try {
    const userStr = localStorage.getItem('userInfo')
    if (userStr) {
      const user = JSON.parse(userStr)
      userInfo.value = user
      
      formData.userId = user.userId
      formData.username = user.username || ''
      formData.realName = user.realName || ''
      formData.schoolNumber = user.schoolNumber || ''
      formData.roleType = user.roleType
      formData.deptId = user.deptId || null
      formData.phone = user.phone || ''
      formData.email = user.email || ''
      formData.status = user.status
      
      if (user.roleType == 1) {
        formData.roleTypeName = '学生'
        formData.roleType = 1
      } else if (user.roleType == 2) {
        formData.roleTypeName = '教师'
        formData.roleType = 2
      } else if (user.roleType == 3) {
        formData.roleTypeName = '管理员'
        formData.roleType = 3
      }
      
      formData.statusName = user.status == 1 ? '正常' : '禁用'
      
      displayUserInfo.value = { ...formData }
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
}

// 开始编辑
const startEdit = () => {
  editBackup.value = {
    realName: formData.realName,
    deptId: formData.deptId,
    phone: formData.phone,
    email: formData.email
  }
  isEditing.value = true
}

// 取消编辑
const cancelEdit = () => {
  formData.realName = editBackup.value.realName
  formData.deptId = editBackup.value.deptId
  formData.phone = editBackup.value.phone
  formData.email = editBackup.value.email
  isEditing.value = false
  formRef.value?.restoreValidation()
}

// 备份数据
const editBackup = ref({
  realName: '',
  deptId: null,
  phone: '',
  email: ''
})

// 保存信息
const saveInfo = async () => {
  try {
    await formRef.value?.validate()
    
    saving.value = true
    
    const submitData = {
      userId: formData.userId,
      realName: formData.realName,
      deptId: formData.deptId,
      phone: formData.phone,
      email: formData.email
    }
    
    const response = await api.post('http://localhost:8080/userUpdate', submitData)
    
    if (response.data && response.data.code === 200) {
      message.success('个人信息更新成功')
      
      const updatedUser = { ...userInfo.value }
      updatedUser.realName = formData.realName
      updatedUser.deptId = formData.deptId
      updatedUser.phone = formData.phone
      updatedUser.email = formData.email
      localStorage.setItem('userInfo', JSON.stringify(updatedUser))
      userInfo.value = updatedUser
      
      displayUserInfo.value = { ...formData }
      
      isEditing.value = false
    } else {
      message.error(response.data?.message || '更新失败')
    }
  } catch (error) {
    if (error.errors) {
      message.error('请正确填写表单')
    } else {
      console.error('保存失败:', error)
      message.error(error.response?.data?.message || '网络错误，请稍后重试')
    }
  } finally {
    saving.value = false
  }
}

// 其他方法
const toggleCollapse = () => {
  collapsed.value = !collapsed.value
}

const handleMenuClick = (key) => {
  activeMenu.value = key
}

const handleUserAction = (key) => {
  switch (key) {
    case 'profile':
      router.push('/personalcenter')
      break
    case 'logout':
      dialog.create({
        title: '确认退出',
        content: '确定要退出登录吗？',
        positiveText: '确定',
        negativeText: '取消',
        onPositiveClick: () => {
          localStorage.removeItem('token')
          localStorage.removeItem('userInfo')
          router.push('/login')
          message.success('已退出登录')
        }
      })
      break
  }
}

// 生命周期
onMounted(() => {
  getUserInfo()
  fetchDeptList()
})
</script>

<style scoped>
.app-container {
  height: 100vh;
  overflow: hidden;
}

.layout-container {
  height: 100%;
}

.layout-sider {
  background: #f5f7fa;
}

.logo-container {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 64px;
  gap: 12px;
  border-bottom: 1px solid #e5e9f0;
}

.logo-icon {
  color: #18a058;
}

.logo-text {
  font-size: 18px;
  font-weight: 600;
  background: linear-gradient(135deg, #18a058, #2080f0);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.layout-menu {
  margin-top: 16px;
}

.layout-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 24px;
  height: 64px;
  background: white;
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 24px;
}

.user-avatar {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 12px;
  border-radius: 20px;
  transition: background 0.3s;
}

.user-avatar:hover {
  background: #f5f7fa;
}

.user-name {
  font-size: 14px;
  color: #333;
}

.layout-content {
  padding: 24px;
  background: #f5f7fa;
  overflow-y: auto;
  flex: 1;
}

.profile-card {
  height: 100%;
  min-height: calc(100vh - 160px);
  display: flex;
  flex-direction: column;
}

.profile-card :deep(.n-card__content) {
  flex: 1;
}

.profile-form {
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 40px 60px;
}

.profile-form :deep(.n-form-item) {
  margin-bottom: 28px;
}

.profile-form :deep(.n-form-item-label) {
  font-size: 16px;
  font-weight: 500;
}

.profile-form :deep(.n-input) {
  font-size: 15px;
}

.profile-form :deep(.n-input .n-input__input) {
  font-size: 15px;
}

.profile-form :deep(.n-select) {
  font-size: 15px;
}

.layout-footer {
  text-align: center;
  padding: 16px;
  background: white;
  color: #999;
  font-size: 14px;
}

.delay-show {
  animation: fadeIn 0.2s ease forwards;
  animation-delay: 0.25s;
  opacity: 0;
}

@keyframes fadeIn {
  to {
    opacity: 1;
  }
}
</style>