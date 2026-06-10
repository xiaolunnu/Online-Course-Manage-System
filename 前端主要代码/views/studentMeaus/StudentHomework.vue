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
              <n-breadcrumb-item>课程管理</n-breadcrumb-item>
              <n-breadcrumb-item>课程作业</n-breadcrumb-item>
            </n-breadcrumb>
          </div>
          
          <div class="header-right">
            <n-dropdown :options="userOptions" @select="handleUserAction">
              <div class="user-avatar">
                <n-avatar :size="32" round>
                  <n-icon><PersonOutline /></n-icon>
                </n-avatar>
                <span class="user-name">{{ userInfo?.realName }}/{{ userInfo?.roleType }}</span>
              </div>
            </n-dropdown>
          </div>
        </n-layout-header>

        <!-- 主要内容区域 -->
        <n-layout-content class="layout-content">
          <!-- 教学班选择 -->
          <n-card class="selection-card">
            <n-space align="center">
              <span style="font-weight: 500;">选择教学班：</span>
              <n-select
                v-model:value="selectedClassId"
                :options="classOptions"
                placeholder="请选择教学班"
                clearable
                style="width: 250px"
                @update:value="onClassChange"
              />
            </n-space>
          </n-card>

          <!-- 作业列表 -->
          <n-card title="课程作业" class="homework-card" v-if="selectedClassId">
            <n-data-table
              :columns="homeworkColumns"
              :data="currentHomeworkList"
              :loading="loading"
              :pagination="pagination"
              :bordered="true"
            />
          </n-card>
          <n-card v-else class="empty-card">
            <n-empty description="请先选择教学班" />
          </n-card>
        </n-layout-content>

        <!-- 底部 -->
        <n-layout-footer bordered class="layout-footer">
          <span>在线课程管理系统 | 基于 Vue 3 + Maven 构建</span>
        </n-layout-footer>
      </n-layout>
    </n-layout>

    <!-- 提交作业弹窗 -->
    <n-modal
      v-model:show="showSubmitModal"
      preset="card"
      :title="`提交作业 - ${currentHomework?.title}`"
      style="width: 600px; max-width: 90vw;"
      :mask-closable="false"
    >
      <n-form
        ref="submitFormRef"
        :model="submitFormData"
        :rules="submitRules"
        label-placement="left"
        label-width="100px"
      >
        <n-form-item label="作业标题">
          <n-input :value="currentHomework?.title" disabled />
        </n-form-item>
        
        <n-form-item label="作业内容" path="answerContent" required>
          <n-input
            v-model:value="submitFormData.answerContent"
            type="textarea"
            placeholder="请输入你的作答内容"
            :rows="6"
          />
        </n-form-item>
        
        <n-form-item label="附件资源" path="resourceUrl">
          <n-upload
            :action="uploadUrl"
            :headers="uploadHeaders"
            :data="uploadData"
            :max="1"
            @finish="handleUploadFinish"
            @error="handleUploadError"
          >
            <n-button>
              <template #icon>
                <n-icon><CloudUploadOutline /></n-icon>
              </template>
              上传文件
            </n-button>
          </n-upload>
          <div v-if="submitFormData.resourceUrl" style="margin-top: 8px;">
            <n-tag type="success" closable @close="removeResource">
              <n-icon><DocumentOutline /></n-icon>
              {{ getFileName(submitFormData.resourceUrl) }}
            </n-tag>
          </div>
        </n-form-item>
        
        <n-form-item label="提交时间">
          <n-input :value="formatDate(new Date())" disabled />
        </n-form-item>
      </n-form>
      
      <template #footer>
        <div style="display: flex; justify-content: flex-end; gap: 12px;">
          <n-button @click="showSubmitModal = false">取消</n-button>
          <n-button type="primary" :loading="submitting" @click="submitHomeworkAnswer">提交作业</n-button>
        </div>
      </template>
    </n-modal>

    <!-- 查看作业详情弹窗 -->
    <n-modal
      v-model:show="showViewModal"
      preset="card"
      title="作业详情"
      style="width: 500px; max-width: 90vw;"
    >
      <n-descriptions :column="1" bordered>
        <n-descriptions-item label="作业标题">{{ viewHomeworkData.title }}</n-descriptions-item>
        <n-descriptions-item label="作业内容">{{ viewHomeworkData.content }}</n-descriptions-item>
        <n-descriptions-item label="总分">{{ viewHomeworkData.totalScore }}</n-descriptions-item>
        <n-descriptions-item label="作业类型">{{ viewHomeworkData.homeworkTypeName }}</n-descriptions-item>
        <n-descriptions-item label="开始时间">{{ formatDate(viewHomeworkData.startTime) }}</n-descriptions-item>
        <n-descriptions-item label="截止时间">{{ formatDate(viewHomeworkData.endTime) }}</n-descriptions-item>
      </n-descriptions>
      <template #footer>
        <n-button @click="showViewModal = false">关闭</n-button>
      </template>
    </n-modal>
  </div>
</template>

<script setup>
import { ref, h, onMounted, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { useMessage,NButton } from 'naive-ui'
import {
  CubeOutline,
  MenuOutline,
  CloseOutline,
  PersonOutline,
  BarChartOutline,
  DocumentTextOutline,
  PeopleOutline,
  NewspaperOutline,
  CloudUploadOutline,
  DocumentOutline
} from '@vicons/ionicons5'
import { RouterLink } from 'vue-router'

const message = useMessage()
const router = useRouter()
const collapsed = ref(false)

// ========== 数据定义 ==========
const classList = ref([])           // 学生选择的教学班列表
const selectedClassId = ref(null)
// const homeworkList = ref([])        // 作业列表
const currentHomeworkList = ref([]) // 当前教学班的作业列表
const loading = ref(false)
const submitting = ref(false)

// 弹窗控制
const showSubmitModal = ref(false)
const showViewModal = ref(false)
const currentHomework = ref(null)
const submitFormRef = ref(null)

// 提交表单数据
const submitFormData = reactive({
  answerContent: '',
  resourceUrl: ''
})

// 查看作业数据
const viewHomeworkData = reactive({
  homeworkId: null,
  title: '',
  content: '',
  totalScore: 0,
  homeworkType: null,
  homeworkTypeName: '',
  startTime: null,
  endTime: null
})

// 上传配置
const uploadUrl = 'http://localhost:8080/upload'
const uploadHeaders = {}
const uploadData = {}

// 获取文件名
const getFileName = (url) => {
  if (!url) return ''
  return url.split('/').pop()
}

// 上传成功回调
const handleUploadFinish = () => {
//   try {
//     const response = JSON.parse(event.target.response)
//     if (response.code === 200) {
//       submitFormData.resourceUrl = response.data.url
//       message.success('文件上传成功')
//     } else {
//       message.error(response.message || '上传失败')
//     }
//   } catch (error) {
//     console.error('解析上传响应失败:', error)
//     message.error('上传失败')
//   }
    submitFormData.resourceUrl = "Localhost/8080/file"
    message.success('文件上传成功')
}

// 上传失败回调
const handleUploadError = () => {
  message.error('文件上传失败')
}

// 移除资源
const removeResource = () => {
  submitFormData.resourceUrl = ''
}

// 作业类型映射
// const getHomeworkTypeName = (type) => {
//   const typeMap = {
//     '个人作业': '个人作业',
//     '小组作业': '小组作业',
//     '实验报告': '实验报告',
//     '在线测验': '在线测验'
//   }
//   return typeMap[type] || type || '未知'
// }

// 获取作业状态
const getHomeworkStatus = (homework) => {
  const now = new Date()
  const endTime = new Date(homework.endTime)
  const startTime = new Date(homework.startTime)
  
  if (now < startTime) {
    return { type: 'info', text: '未开始' }
  } else if (now > endTime) {
    return { type: 'error', text: '已截止' }
  } else {
    return { type: 'success', text: '进行中' }
  }
}

// 检查作业是否可提交
const isSubmittable = (homework) => {
  const now = new Date()
  const endTime = new Date(homework.endTime)
  const startTime = new Date(homework.startTime)
  return now >= startTime && now <= endTime
}

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

// 表格列配置
const homeworkColumns = [
  { title: '作业标题', key: 'title', width: 200 },
  { title: '作业内容', key: 'content', ellipsis: { tooltip: true }, width: 250 },
  { title: '总分', key: 'totalScore', width: 80 },
  { title: '作业类型', key: 'homeworkType', width: 100,
    render: (row) => row.homeworkType
  },
  { 
    title: '状态', 
    key: 'status', 
    width: 100,
    render: (row) => {
      const status = getHomeworkStatus(row)
      return h('n-tag', { type: status.type }, { default: () => status.text })
    }
  },
  { 
    title: '截止时间', 
    key: 'endTime', 
    width: 160,
    render: (row) => formatDate(row.endTime)
  },
  {
    title: '操作',
    key: 'actions',
    width: 180,
    render: (row) => {
      const submittable = isSubmittable(row)
      return h('div', { style: 'display: flex; gap: 8px;' }, [
        h(NButton , {
          size: 'small',
          quaternary: true,
          onClick: () => viewHomework(row)
        }, { default: () => '查看' }),
        h(NButton , {
          size: 'small',
          type: 'primary',
          disabled: !submittable,
          onClick: () => openSubmitModal(row)
        }, { default: () => submittable ? '提交作业' : '已截止' })
      ])
    }
  }
]

// 分页
const pagination = {
  pageSize: 10,
  showSizePicker: true,
  pageSizes: [10, 20, 50]
}

// 提交表单验证规则
const submitRules = {
  answerContent: [
    { required: true, message: '请输入作答内容', trigger: 'blur' },
    { min: 10, message: '作答内容不能少于10个字符', trigger: 'blur' }
  ]
}

// 教学班选项
const classOptions = computed(() => {
  return classList.value.map(item => ({
    label: `${item.className} (${item.courseName})`,
    value: item.classId
  }))
})

// ========== 菜单配置 ==========
const menuOptions = [
  {
    label: () => h(RouterLink, { to: '/studentUI' }, { default: () => '个人信息' }),
    key: 'personalcenter',
    icon: () => h(BarChartOutline)
  },
  {
    label: '推荐选课与班级',
    key: 'users',
    icon: () => h(PeopleOutline),
    children: [
      { label: () => h(RouterLink, { to: '/studentchooselesson' }, { default: () => '学生选课' }), key: 'studentchoose'},
      { label: () => h(RouterLink, { to: '/studentchooseclass' }, { default: () => '学生选班' }), key: 'studentgrade' }
    ]
  },
  {
    label: () => h(RouterLink, { to: '/studentGrade' }, { default: () => '成绩' }),
    key: 'content',
    icon: () => h(DocumentTextOutline),
  },
  {
    label: () => h(RouterLink, { to: '/studenthomework' }, { default: () => '课程作业' }),
    key: 'homework',
    icon: () => h(NewspaperOutline),
  },
]

const activeMenu = ref('homework')
const userOptions = [
  { label: '个人信息', key: 'profile' },
  { type: 'divider', key: 'divider1' },
  { label: '退出登录', key: 'logout' }
]

// ========== 数据获取 ==========

// 获取学生选择的教学班
const fetchStudentClasses = async () => {
  if (!userInfo.value) return
  
  try {
    const result = await axios.get(`http://localhost:8080/studentClass`, {
      params: { userId: userInfo.value.userId }
    })
    const apiData = result.data.data || []
    classList.value = apiData.map(item => ({
      classId: item.classId,
      className: item.className,
      courseId: item.courseId,
      courseName: item.courseName,
      teacherName: item.realName,
      teacherId: item.teacherId
    }))
    
    console.log('学生教学班列表:', classList.value)
  } catch (error) {
    console.error('获取教学班失败:', error)
    message.error('获取教学班失败')
  }
}

// 获取作业列表
const fetchHomeworkList = async () => {
  if (!selectedClassId.value) return
  
  loading.value = true
  try {
    const result = await axios.get("http://localhost:8080/homeworkByClassId", {
      params: { classId: selectedClassId.value }
    })
    if (result.data && result.data.code === 200) {
      currentHomeworkList.value = result.data.data || []
      console.log('作业列表:', currentHomeworkList.value)
    } else {
      currentHomeworkList.value = []
    }
  } catch (error) {
    console.error('获取作业列表失败:', error)
    message.error('获取作业列表失败')
  } finally {
    loading.value = false
  }
}

// ========== 业务方法 ==========

// 切换教学班
const onClassChange = () => {
  if (selectedClassId.value) {
    fetchHomeworkList()
  } else {
    currentHomeworkList.value = []
  }
}

// 查看作业详情
const viewHomework = (homework) => {
  viewHomeworkData.homeworkId = homework.homeworkId
  viewHomeworkData.title = homework.title
  viewHomeworkData.content = homework.content
  viewHomeworkData.totalScore = homework.totalScore
  viewHomeworkData.homeworkTypeName = homework.homeworkType
  viewHomeworkData.startTime = homework.startTime
  viewHomeworkData.endTime = homework.endTime
  
  showViewModal.value = true
}

// 打开提交作业弹窗
const openSubmitModal = (homework) => {
  currentHomework.value = homework
  submitFormData.answerContent = ''
  submitFormData.resourceUrl = ''
  showSubmitModal.value = true
}

// 提交作业
const submitHomeworkAnswer = async () => {
  try {
    await submitFormRef.value?.validate()
    submitting.value = true
    
    const submitData = {
      homeworkId: currentHomework.value.homeworkId,
      classId: selectedClassId.value,
      studentId: userInfo.value.userId,
      answerContent: submitFormData.answerContent,
      answerFile: submitFormData.resourceUrl
    }
    
    const response = await axios.post('http://localhost:8080/homeworkSubmit', submitData)
    
    if (response.data && response.data.code === 200) {
      message.success('作业提交成功')
      showSubmitModal.value = false
      // 可以刷新作业状态或显示已提交标记
    } else {
      message.error(response.data?.message || '提交失败')
    }
  } catch (error) {
    if (error.errors) {
      message.error('请完整填写作答内容')
    } else {
      console.error('提交失败:', error)
      message.error(error.response?.data?.message || '网络错误')
    }
  } finally {
    submitting.value = false
  }
}

// ========== 用户相关 ==========
const userInfo = ref(null)

const getUserInfo = () => {
  const userStr = localStorage.getItem('userInfo')
  if (userStr) {
    userInfo.value = JSON.parse(userStr)
    console.log('当前用户信息:', userInfo.value)
  }
  if (userInfo.value?.roleType == "1") {
    userInfo.value.roleType = "学生"
  } else if (userInfo.value?.roleType == "2") {
    userInfo.value.roleType = "教师"
  } else if (userInfo.value?.roleType == "3") {
    userInfo.value.roleType = "管理员"
  }
}

// ========== 其他方法 ==========
const toggleCollapse = () => {
  collapsed.value = !collapsed.value
}

const handleMenuClick = (key) => {
  activeMenu.value = key
}

const handleUserAction = (key) => {
  switch (key) {
    case 'profile':
      router.push('/studentUI')
      break
    case 'logout':
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      router.push('/login')
      break
  }
}

// ========== 生命周期 ==========
onMounted(async () => {
  await getUserInfo()
  await fetchStudentClasses()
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
  min-height: calc(100vh - 120px);
}

.selection-card {
  margin-bottom: 20px;
}

.homework-card,
.empty-card {
  margin-top: 0;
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