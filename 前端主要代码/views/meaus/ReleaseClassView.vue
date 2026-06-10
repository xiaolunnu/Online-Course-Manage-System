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
              <n-breadcrumb-item>发布课程</n-breadcrumb-item>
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
          <n-grid :cols="2" :x-gap="16" :y-gap="16">
            <n-gi :span="2">
              <n-card class="table-card">
                <div style="padding-left:24px">
                  <n-space>
                    <router-link to="releaselesson">  
                      <n-button class="choice-button">已创建的课程</n-button>
                    </router-link>
                    <router-link to="/releaseclass">   
                      <n-button class="choice-button">已创建的教学班</n-button>
                    </router-link>
                  </n-space>
                </div>
                <br>
                <div>
                  <span style="padding-left:24px">
                    <n-input
                      v-model:value="inputContent"
                      round
                      clearable
                      placeholder="搜索教学班:请输入班级号"
                      :style="{ width: '250px' }"
                      @keyup.enter="handleSearch"
                    >
                      <template #prefix>
                        <n-icon><SearchOutline /></n-icon>
                      </template>
                    </n-input>
                  </span>
                  <span style="padding-left: 700px;">
                    <n-button type="primary" @click="openAddCourseModal">新增教学班</n-button>
                  </span>
                </div>
                
                <n-grid :cols="4" :x-gap="8" y-gap="8" style="padding-top:20px">
                  <n-gi v-for="stat in statsData" :key="stat.classId">
                    <n-card class="stat-card" hoverable>
                      <div class="stat-card-content">
                        <div>
                          <div class="stat-name">{{ stat.className }}</div>
                          <div class="stat-title">班级号:{{ stat.classId }}</div>
                          <div class="stat-title">报名人数:{{ stat.signNumber }}/{{ stat.maxCapacity }}</div>
                          <div class="stat-title">任课教师:{{ stat.realName }}</div>
                        </div>
                        <div class="container">
                          <n-icon :size="48" :color="stat.iconColor" class="stat-icon">
                            <component :is="stat.icon" />
                          </n-icon>
                          <n-button size="small" color="#C75C5C" @click="handleDeleteClass(stat.classId)">删除</n-button>
                        </div>
                      </div>
                    </n-card>
                  </n-gi>
                </n-grid>
              </n-card>
            </n-gi>
          </n-grid>
        </n-layout-content>

        <n-layout-footer bordered class="layout-footer">
          <span>在线课程管理系统 | 基于 Vue 3 + Maven 构建</span>
        </n-layout-footer>
      </n-layout>
    </n-layout>

    <!-- 新增班级弹窗 -->
    <n-modal
      v-model:show="showModal"
      preset="card"
      title="新增教学班"
      style="width: 720px; max-width: 90vw;"
      :mask-closable="false"
    >
      <n-form
        ref="formRef"
        :model="formData"
        :rules="rules"
        label-placement="left"
        label-width="100px"
        require-mark-placement="right-hanging"
      >
        <!-- 课程选择 - 改为下拉选择列表 -->
        <n-form-item label="课程" path="courseId" required>
          <div style="width: 100%">
            <n-select
              v-model:value="formData.courseId"
              :options="courseSelectOptions"
              placeholder="请选择课程"
              clearable
              filterable
              :loading="courseLoading"
              @update:value="handleCourseSelect"
            />
            <!-- 显示选中的课程编号 -->
            <div v-if="selectedCourseInfo" style="font-size: 12px; color: #18a058; margin-top: 6px;">
              已选课程编号：{{ selectedCourseInfo.courseId }}
            </div>
            <div v-else-if="formData.courseId" style="font-size: 12px; color: #999; margin-top: 6px;">
              课程编号：{{ formData.courseId }}
            </div>
          </div>
        </n-form-item>
        
        <n-form-item label="班级名称" path="className" required>
          <n-input v-model:value="formData.className" placeholder="例如：高数 A-01" />
        </n-form-item>
        
        <n-form-item label="学期" path="semester" required>
          <n-select
            v-model:value="formData.semester"
            placeholder="请选择学期"
            :options="semesterOptions"
          />
        </n-form-item>
        
        <n-form-item label="容量" path="maxCapacity" required>
          <n-input-number v-model:value="formData.maxCapacity" :min="1" :max="500" placeholder="最大人数" style="width: 100%" />
        </n-form-item>
        
        <n-form-item label="上课时间" path="classTime">
          <n-input v-model:value="formData.classTime" placeholder="例如：周一 1-2节" />
        </n-form-item>
        
        <n-form-item label="上课地点" path="classLocation">
          <n-input v-model:value="formData.classLocation" placeholder="例如：教学楼A-101" />
        </n-form-item>
        
        <n-form-item label="班级状态" path="status">
          <n-radio-group v-model:value="formData.status">
            <n-radio value="1">启用</n-radio>
            <n-radio value="2">停用</n-radio>
            <n-radio value="3">已满员</n-radio>
          </n-radio-group>
        </n-form-item>
      </n-form>
      
      <template #footer>
        <div style="display: flex; justify-content: flex-end; gap: 12px;">
          <n-button @click="closeModal">取消</n-button>
          <n-button type="primary" @click="handleSubmit" :loading="submitLoading">提交</n-button>
        </div>
      </template>
    </n-modal>
  </div>
</template>

<script setup>
import { ref, h, onMounted, computed, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import {
  CubeOutline,
  MenuOutline,
  CloseOutline,
  PersonOutline,
  BarChartOutline,
  DocumentTextOutline,
  PeopleOutline,
  ChatbubblesOutline,
  SearchOutline
} from '@vicons/ionicons5'
import { RouterLink } from 'vue-router'
import { useMessage, useDialog } from 'naive-ui'

const message = useMessage()
const dialog = useDialog()
const collapsed = ref(false)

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

const activeMenu = ref('dashboard')
const userOptions = [
  { label: '个人信息', key: 'profile' },
  { type: 'divider', key: 'divider1' },
  { label: '退出登录', key: 'logout' }
]

const statsData = ref([])
const allStatsData = ref([])
const courseListData = ref([])  // 存储课程列表

// 筛选教学班 - 只显示当前教师创建的教学班
const filterClassListByTeacher = () => {
  if (!userInfo.value || !allStatsData.value.length) {
    statsData.value = []
    return
  }
  
  // 筛选出 teacherId 等于当前用户 userId 的教学班
  statsData.value = allStatsData.value.filter(item => {
    return item.teacherId === userInfo.value.userId
  })
  
  console.log('当前教师ID:', userInfo.value.userId)
  console.log('原始教学班数量:', allStatsData.value.length)
  console.log('筛选后教学班数量:', statsData.value.length)
}

// 获取教学班数据
const fetchData = async () => {
  try {
    const result = await axios.get("http://localhost:8080/class")
    const apiData = result.data.data 
    
    allStatsData.value = apiData.map(item => ({
      className: item.className,
      classId: item.classId,
      courseId: item.courseId,
      courseName: item.courseName,
      maxCapacity: item.maxCapacity,
      realName: item.realName,
      teacherId: item.teacherId,
      signNumber: item.signNumber,
      icon: PeopleOutline,
      iconColor: '#18a058'
    }))
    
    // 筛选教学班
    filterClassListByTeacher()
    
  } catch (error) {
    console.error('获取教学班数据失败:', error)
  }
}

// ========== 数据获取 ==========
const allStatsData2 = ref([])
const fetchData2 = async () => {
  try {
    const result = await axios.get("http://localhost:8080/recommendCourse")
    const apiData = result.data.data || []
    
    allStatsData2.value = apiData.map(item => ({
      name: item.courseName,
      id: item.courseId,
    }))
    
  } catch (error) {
    console.error('获取数据失败:', error)
  } 
}

// 获取课程列表（从 allStatsData2 中提取唯一课程)
const fetchCourseList = async () => {
  try {
    // 先从 allStatsData2 中提取课程信息
    const uniqueCourses = new Map()
    allStatsData2.value.forEach(item => {
      if (item.id && !uniqueCourses.has(item.id)) {
        uniqueCourses.set(item.id, {
          courseId: item.id,
          courseName: item.name || `课程${item.id}`
        })
      }
    })
    courseListData.value = Array.from(uniqueCourses.values())
  } catch (error) {
    console.error('获取课程列表失败:', error)
    courseListData.value = []
  }
}

// 课程下拉选项（从 courseListData 生成）
const courseSelectOptions = computed(() => {
  return courseListData.value.map(course => ({
    label: `${course.courseName} `,
    value: course.courseId,
    courseName: course.courseName
  }))
})

// 选中的课程信息
const selectedCourseInfo = computed(() => {
  if (!formData.value.courseId) return null
  return courseListData.value.find(c => c.courseId === formData.value.courseId)
})

// 获取所有数据
const loadAllData = async () => {
  await fetchData()
  await fetchCourseList()
}

onMounted(() => {
  fetchData2()
  loadAllData()
  getUserInfo()
})

// 方法
const toggleCollapse = () => {
  collapsed.value = !collapsed.value
}

const handleMenuClick = (key) => {
  activeMenu.value = key
  console.log('菜单点击:', key)
}

const router = useRouter()
const handleUserAction = (key) => {
  switch (key) {
    case 'profile':
      router.push('/naive')
      break
    case 'logout':
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      router.push('/login')
      break
  }
}

const inputContent = ref('')

const searchData = () => {
  const content = inputContent.value?.trim()
  
  if (!content) {
    statsData.value = [...allStatsData.value]
    return
  }
  
  const result = allStatsData.value.filter(stat => 
    stat.classId?.toString() === content
  )
  
  statsData.value = result
}

const handleSearch = () => {
  searchData()
}

const userInfo = ref(null)

const getUserInfo = () => {
  const userStr = localStorage.getItem('userInfo')
  if (userStr) {
    userInfo.value = JSON.parse(userStr)
    console.log('当前用户信息:', userInfo.value)
    
    // 获取用户信息后，重新筛选教学班（如果数据已加载）
    if (allStatsData.value.length) {
      filterClassListByTeacher()
    }
  }
  if (userInfo.value?.roleType == "1") {
    userInfo.value.roleType = "学生"
  } else if (userInfo.value?.roleType == "2") {
    userInfo.value.roleType = "教师"
  } else if (userInfo.value?.roleType == "3") {
    userInfo.value.roleType = "管理员"
  }
}

// 删除教学班
const handleDeleteClass = (classId) => {
  dialog.create({
    title: '确认删除',
    content: '确定要删除这个教学班吗？删除后无法恢复。',
    positiveText: '确定',
    negativeText: '取消',
    onPositiveClick: async () => {
      try {
        const response = await axios.get(`http://localhost:8080/deleteClass`,{params:{classId:classId}})
        if (response.data.code === 200) {
          message.success('删除成功')
          await loadAllData()
        } else {
          message.error(response.data.message || '删除失败')
        }
      } catch (error) {
        console.error('删除失败:', error)
        message.error('网络错误，请稍后重试')
      }
    }
  })
}

// ==================== 新增班级弹窗逻辑 ====================
const showModal = ref(false)
const submitLoading = ref(false)
const formRef = ref(null)
const courseLoading = ref(false)

// 表单数据
const formData = ref({
  courseId: null,
  className: '',
  teacherId: '',
  semester: '',
  maxCapacity: 60,
  classTime: '',
  classLocation: '',
  status: '1'
})

// 表单验证规则
const rules = {
  courseId: [
    { required: true, message: '请选择课程', trigger: 'change' }
  ],
  className: [
    { required: true, message: '请输入班级名称', trigger: 'blur' },
    { min: 2, max: 50, message: '班级名称长度在2-50个字符', trigger: 'blur' }
  ],
  semester: [
    { required: true, message: '请选择学期', trigger: 'change' }
  ],
  maxCapacity: [
    { required: true, message: '请输入班级容量', trigger: 'blur' },
    { type: 'number', min: 1, max: 500, message: '容量范围在1-500之间', trigger: 'blur' }
  ]
}

// 学期选项
const semesterOptions = [
  { label: '2025-2026学年第一学期', value: '2025-2026学年第一学期' },
  { label: '2025-2026学年第二学期', value: '2025-2026学年第二学期' },
  { label: '2024-2025学年第一学期', value: '2024-2025学年第一学期' },
  { label: '2024-2025学年第二学期', value: '2024-2025学年第二学期' },
  { label: '2026春季学期', value: '2026春季学期' }
]

// 课程选择处理
const handleCourseSelect = (value) => {
  if (!value) {
    formData.value.courseId = null
  }
}

// 打开新增班级弹窗
const openAddCourseModal = () => {
  formData.value = {
    courseId: null,
    className: '',
    teacherId: userInfo.value?.userId || '',
    semester: '',
    maxCapacity: 60,
    classTime: '',
    classLocation: '',
    status: '1'
  }
  nextTick(() => {
    formRef.value?.restoreValidation()
  })
  showModal.value = true
}

// 关闭弹窗
const closeModal = () => {
  showModal.value = false
}

// 提交新增班级
const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    
    submitLoading.value = true
    const submitData = {
      courseId: formData.value.courseId,
      className: formData.value.className,
      teacherId: formData.value.teacherId,
      semester: formData.value.semester,
      maxCapacity: formData.value.maxCapacity,
      classTime: formData.value.classTime,
      classLocation: formData.value.classLocation,
      status: formData.value.status
    }
    
    const response = await axios.post('http://localhost:8080/createClass', submitData)
    
    if (response.data && response.data.code === 200) {
      message.success('教学班创建成功！')
      closeModal()
      await loadAllData()
    } else {
      message.error(response.data?.message || '创建失败，请重试')
    }
  } catch (error) {
    console.error('创建教学班失败:', error)
    message.error(error.response?.data?.message || '网络错误，请检查后端服务')
  } finally {
    submitLoading.value = false
  }
}
</script>

<style scoped>
.container {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
}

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

.stat-card {
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.stat-card-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-title {
  font-size: 14px;
  color: #999;
  margin-bottom: 8px;
}

.stat-name {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 8px;
}

.stat-trend {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
}

.stat-icon {
  opacity: 0.6;
  transition: opacity 0.3s;
}

.stat-card:hover .stat-icon {
  opacity: 1;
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

:deep(.n-input-number) {
  width: 100%;
}
</style>