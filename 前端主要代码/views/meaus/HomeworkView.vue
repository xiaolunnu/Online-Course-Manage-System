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
          <!-- 教学班卡片列表 -->
          <n-grid :cols="2" :x-gap="16" y-gap="16">
            <n-gi v-for="classItem in filteredClassList" :key="classItem.classId">
              <n-card class="class-card" hoverable>
                <template #header>
                  <div class="card-header">
                    <div>
                      <n-icon class="class-icon"><DocumentTextOutline /></n-icon>
                      <span class="class-name">{{ classItem.className }}</span>
                    </div>
                    <div>
                      <n-tag type="info">班级号: {{ classItem.classId }}</n-tag>
                      <n-tag type="success" style="margin-left: 8px;">{{ classItem.courseName }}</n-tag>
                    </div>
                  </div>
                </template>
                
                <!-- 课程信息 -->
                <div class="class-info">
                  <n-descriptions :column="2" size="small" bordered>
                    <n-descriptions-item label="课程名称">{{ classItem.courseName }}</n-descriptions-item>
                    <n-descriptions-item label="任课教师">{{ classItem.realName }}</n-descriptions-item>
                    <n-descriptions-item label="班级容量">{{ classItem.maxCapacity }}人</n-descriptions-item>
                    <n-descriptions-item label="已报名人数">{{ classItem.signNumber || 0 }}人</n-descriptions-item>
                  </n-descriptions>
                </div>
                
                <!-- 作业区域 -->
                <n-divider>课程作业</n-divider>
                
                <div class="homework-header">
                  <span class="homework-count">共 {{ getHomeworksByClass(classItem.classId).length }} 个作业</span>
                  <n-button size="small" type="primary" @click="openCreateHomeworkModal(classItem.classId, classItem.className)">
                    <template #icon>
                      <n-icon><AddOutline /></n-icon>
                    </template>
                    添加作业
                  </n-button>
                </div>
                
                <!-- 作业列表 -->
                <div class="homework-list">
                  <div v-if="getHomeworksByClass(classItem.classId).length === 0" class="empty-homework">
                    暂无作业，点击"添加作业"创建
                  </div>
                  <div v-for="homework in getHomeworksByClass(classItem.classId)" :key="homework.homeworkId" class="homework-item">
                    <div class="homework-info">
                      <div class="homework-title">
                        <n-icon size="16"><DocumentOutline /></n-icon>
                        <span>{{ homework.title }}</span>
                        <n-tag :type="getHomeworkStatus(homework).type" size="small">
                          {{ getHomeworkStatus(homework).text }}
                        </n-tag>
                      </div>
                      <div class="homework-detail">
                        <span>总分: {{ homework.totalScore }}</span>
                        <span>截止: {{ formatDate(homework.endTime) }}</span>
                        <span>类型: {{ homework.homeworkType }}</span>
                      </div>
                    </div>
                    <div class="homework-actions">
                      <n-button size="tiny" quaternary @click="viewHomework(homework)">查看</n-button>
                      <n-button size="tiny" quaternary type="primary" @click="editHomework(homework, classItem.classId)">修改</n-button>
                      <n-button size="tiny" quaternary type="error" @click="deleteHomework(homework.homeworkId)">删除</n-button>
                    </div>
                  </div>
                </div>
              </n-card>
            </n-gi>
          </n-grid>
        </n-layout-content>

        <!-- 底部 -->
        <n-layout-footer bordered class="layout-footer">
          <span>在线课程管理系统 | 基于 Vue 3 + Maven 构建</span>
        </n-layout-footer>
      </n-layout>
    </n-layout>

    <!-- 创建/编辑作业弹窗 -->
    <n-modal
      v-model:show="showHomeworkModal"
      preset="card"
      :title="homeworkModalTitle"
      style="width: 600px; max-width: 90vw;"
      :mask-closable="false"
    >
      <n-form
        ref="homeworkFormRef"
        :model="homeworkFormData"
        :rules="homeworkRules"
        label-placement="left"
        label-width="100px"
      >
        <n-form-item label="作业标题" path="title" required>
          <n-input v-model:value="homeworkFormData.title" placeholder="请输入作业标题" />
        </n-form-item>
        
        <n-form-item label="作业内容" path="content" required>
          <n-input
            v-model:value="homeworkFormData.content"
            type="textarea"
            placeholder="请输入作业内容"
            :rows="4"
          />
        </n-form-item>
        
        <n-form-item label="总分" path="totalScore" required>
          <n-input-number v-model:value="homeworkFormData.totalScore" :min="0" :max="100" placeholder="总分" style="width: 100%" />
        </n-form-item>
        
        <n-form-item label="作业类型" path="homeworkType" required>
          <n-select
            v-model:value="homeworkFormData.homeworkType"
            placeholder="请选择作业类型"
            :options="homeworkTypeOptions"
          />
        </n-form-item>
        
        <n-form-item label="开始时间" path="startTime" required>
          <n-date-picker
            v-model:value="homeworkFormData.startTime"
            type="datetime"
            placeholder="请选择开始时间"
            style="width: 100%"
          />
        </n-form-item>
        
        <n-form-item label="截止时间" path="endTime" required>
          <n-date-picker
            v-model:value="homeworkFormData.endTime"
            type="datetime"
            placeholder="请选择截止时间"
            style="width: 100%"
          />
        </n-form-item>
      </n-form>
      
      <template #footer>
        <div style="display: flex; justify-content: flex-end; gap: 12px;">
          <n-button @click="closeHomeworkModal">取消</n-button>
          <n-button type="primary" :loading="homeworkSubmitting" @click="submitHomework">提交</n-button>
        </div>
      </template>
    </n-modal>

    <!-- 查看作业弹窗 -->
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
import { ref, h, onMounted, reactive, computed, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { useMessage, useDialog } from 'naive-ui'
import {
  CubeOutline,
  MenuOutline,
  CloseOutline,
  PersonOutline,
  BarChartOutline,
  DocumentTextOutline,
  PeopleOutline,
  ChatbubblesOutline,
  AddOutline,
  DocumentOutline
} from '@vicons/ionicons5'
import { RouterLink } from 'vue-router'

const message = useMessage()
const dialog = useDialog()
const router = useRouter()
const collapsed = ref(false)

// ========== 数据定义 ==========
const classList = ref([])           // 原始教学班列表
const filteredClassList = ref([])   // 筛选后的教学班列表（只显示当前教师的教学班）
const homeworkList = ref([])        // 作业列表

// ========== 作业弹窗相关 ==========
const showHomeworkModal = ref(false)
const showViewModal = ref(false)
const homeworkFormRef = ref(null)
const homeworkSubmitting = ref(false)
const isEditHomework = ref(false)
const currentHomeworkId = ref(null)
const currentClassId = ref(null)
const currentClassName = ref('')

const homeworkModalTitle = computed(() => {
  return isEditHomework.value ? '修改作业' : `添加作业 - ${currentClassName.value}`
})

const homeworkFormData = reactive({
  title: '',
  content: '',
  totalScore: 100,
  homeworkType: null,
  startTime: null,
  endTime: null,
  homeworkId:null
})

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

// 作业类型选项
const homeworkTypeOptions = [
  { label: '个人作业', value: '个人作业' },
  { label: '小组作业', value: '小组作业' },
  { label: '实验报告', value: '实验报告' },
  { label: '在线测验', value: '在线测验' }
]

// 表单验证规则
const homeworkRules = {
  title: [
    { required: true, message: '请输入作业标题', trigger: 'blur' },
    { min: 2, max: 100, message: '标题长度在2-100个字符', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入作业内容', trigger: 'blur' }
  ],
  totalScore: [
    { required: true, message: '请输入总分', trigger: 'blur' },
    { type: 'number', min: 0, max: 100, message: '总分范围0-100', trigger: 'blur' }
  ],
  homeworkType: [
    { required: true, message: '请选择作业类型', trigger: 'change' }
  ],
  startTime: [
    { required: true, message: '请选择开始时间', trigger: 'change' }
  ],
  endTime: [
    { required: true, message: '请选择截止时间', trigger: 'change' },
    {
      validator: (rule, value) => {
        if (value && homeworkFormData.startTime && value <= homeworkFormData.startTime) {
          return new Error('截止时间必须晚于开始时间')
        }
        return true
      },
      trigger: 'change'
    }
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

const activeMenu = ref('homework')
const userOptions = [
  { label: '个人信息', key: 'profile' },
  { type: 'divider', key: 'divider1' },
  { label: '退出登录', key: 'logout' }
]

// ========== 数据获取 ==========

// 获取教学班数据
const fetchClassData = async () => {
  try {
    const result = await axios.get("http://localhost:8080/class")
    const apiData = result.data.data || []
    
    classList.value = apiData.map(item => ({
      classId: item.classId,
      className: item.className,
      courseId: item.courseId,
      courseName: item.courseName,
      maxCapacity: item.maxCapacity,
      realName: item.realName,
      signNumber: item.signNumber,
      teacherId: item.teacherId
    }))
    
    console.log('原始教学班列表:', classList.value)
    
    // 筛选当前教师的教学班
    filterClassListByTeacher()
  } catch (error) {
    console.error('获取教学班数据失败:', error)
  }
}

// 筛选教学班 - 只显示当前教师创建的教学班
const filterClassListByTeacher = () => {
  if (!userInfo.value || !classList.value.length) {
    filteredClassList.value = []
    return
  }
  
  // 筛选出 teacherId 等于当前用户 userId 的教学班
  filteredClassList.value = classList.value.filter(classItem => {
    return classItem.teacherId === userInfo.value.userId
  })
  
  console.log('当前教师ID:', userInfo.value.userId)
  console.log('筛选后的教学班数量:', filteredClassList.value.length)
}

// 获取作业列表
const fetchHomeworkList = async () => {
  try {
    const result = await axios.get("http://localhost:8080/homework")
    if (result.data && result.data.code === 200) {
      homeworkList.value = result.data.data || []
      console.log('作业列表:', homeworkList.value)
    }
  } catch (error) {
    console.error('获取作业列表失败:', error)
  }
}

// 根据教学班ID获取作业列表
const getHomeworksByClass = (classId) => {
  return homeworkList.value.filter(h => h.classId === classId)
}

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

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

// ========== 作业弹窗方法 ==========

// 打开创建作业弹窗
const openCreateHomeworkModal = (classId, className) => {
  currentClassId.value = classId
  currentClassName.value = className
  isEditHomework.value = false
  currentHomeworkId.value = null
  
  // 重置表单
  homeworkFormData.title = ''
  homeworkFormData.content = ''
  homeworkFormData.totalScore = 100
  homeworkFormData.homeworkType = null
  homeworkFormData.startTime = null
  homeworkFormData.endTime = null
  homeworkFormData.homeworkId=null
  nextTick(() => {
    homeworkFormRef.value?.restoreValidation()
  })
  
  showHomeworkModal.value = true
}

// 编辑作业
const editHomework = (homework, classId) => {
  isEditHomework.value = true
  currentHomeworkId.value = homework.homeworkId
  currentClassId.value = classId
  currentClassName.value = homework.className || ''
  
  homeworkFormData.title = homework.title
  homeworkFormData.content = homework.content
  homeworkFormData.totalScore = homework.totalScore
  homeworkFormData.homeworkType = homework.homeworkType
  homeworkFormData.startTime = new Date(homework.startTime).getTime()
  homeworkFormData.endTime = new Date(homework.endTime).getTime()
  homeworkFormData.homeworkId=homework.homeworkId
  
  showHomeworkModal.value = true
}

// 查看作业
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

// 关闭作业弹窗
const closeHomeworkModal = () => {
  showHomeworkModal.value = false
}

// 提交作业
const submitHomework = async () => {
  try {
    await homeworkFormRef.value?.validate()
    homeworkSubmitting.value = true
    
    const submitData = {
      classId: currentClassId.value,
      title: homeworkFormData.title,
      content: homeworkFormData.content,
      totalScore: homeworkFormData.totalScore,
      homeworkType: homeworkFormData.homeworkType,
      startTime: new Date(homeworkFormData.startTime).toISOString(),
      endTime: new Date(homeworkFormData.endTime).toISOString(),
      homeworkId: homeworkFormData.homeworkId
    }
    
    let response
    if (isEditHomework.value) {
      submitData.homeworkId = currentHomeworkId.value
      response = await axios.post('http://localhost:8080/homeworkUpdate', submitData)
    } else {
      response = await axios.post('http://localhost:8080/homeworkCreate', submitData)
    }
    
    if (response.data && response.data.code === 200) {
      message.success(isEditHomework.value ? '修改成功' : '创建成功')
      closeHomeworkModal()
      await fetchHomeworkList()
    } else {
      message.error(response.data?.message || '操作失败')
    }
  } catch (error) {
    if (error.errors) {
      message.error('请正确填写表单')
    } else {
      console.error('提交失败:', error)
      message.error(error.response?.data?.message || '网络错误')
    }
  } finally {
    homeworkSubmitting.value = false
  }
}

// 删除作业
const deleteHomework = (homeworkId) => {
  dialog.create({
    title: '确认删除',
    content: '确定要删除这个作业吗？删除后无法恢复。',
    positiveText: '确定',
    negativeText: '取消',
    onPositiveClick: async () => {
      try {
        const response = await axios.get(`http://localhost:8080/homeworkDelete`,{params:{homeworkId:homeworkId}})
        if (response.data && response.data.code === 200) {
          message.success('删除成功')
          await fetchHomeworkList()
        } else {
          message.error(response.data?.message || '删除失败')
        }
      } catch (error) {
        console.error('删除失败:', error)
        message.error('网络错误，请稍后重试')
      }
    }
  })
}

// ========== 用户相关 ==========
const userInfo = ref(null)

const getUserInfo = () => {
  const userStr = localStorage.getItem('userInfo')
  if (userStr) {
    userInfo.value = JSON.parse(userStr)
    console.log('当前用户信息:', userInfo.value)
    
    // 获取用户信息后，重新筛选教学班
    filterClassListByTeacher()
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
      router.push('/personalcenter')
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
  // 先获取用户信息
  await getUserInfo()
  // 再获取教学班数据（内部会调用筛选）
  await fetchClassData()
  // 获取作业列表
  await fetchHomeworkList()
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
}

.class-card {
  transition: transform 0.3s, box-shadow 0.3s;
}

.class-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.class-icon {
  font-size: 20px;
  color: #18a058;
  margin-right: 8px;
  vertical-align: middle;
}

.class-name {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.class-info {
  margin-bottom: 16px;
}

.homework-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.homework-count {
  font-size: 14px;
  color: #666;
}

.homework-list {
  max-height: 400px;
  overflow-y: auto;
}

.homework-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px;
  background: #f8f9fa;
  border-radius: 8px;
  margin-bottom: 8px;
  transition: all 0.2s;
}

.homework-item:hover {
  background: #f0f2f5;
}

.homework-info {
  flex: 1;
}

.homework-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
}

.homework-title span {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.homework-detail {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: #999;
}

.homework-actions {
  display: flex;
  gap: 8px;
}

.empty-homework {
  text-align: center;
  padding: 20px;
  color: #999;
  font-size: 14px;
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