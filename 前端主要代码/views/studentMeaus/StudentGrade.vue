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
              <n-breadcrumb-item>学生管理</n-breadcrumb-item>
              <n-breadcrumb-item>我的成绩</n-breadcrumb-item>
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
                :options="filteredClassOptions"
                placeholder="请选择教学班"
                clearable
                style="width: 250px"
                @update:value="onClassChange"
              />
            </n-space>
          </n-card>

          <!-- 个人成绩展示 -->
          <n-card title="我的成绩" class="score-card" v-if="selectedClassId && currentStudentScore">
            <n-descriptions :column="2" bordered>
              <n-descriptions-item label="课程名称" :span="2">
                <span style="font-weight: bold;">{{ currentCourseName }}</span>
              </n-descriptions-item>
              <n-descriptions-item label="教学班级">
                {{ currentClassName }}
              </n-descriptions-item>
              <n-descriptions-item label="任课教师">
                {{ currentTeacherName }}
              </n-descriptions-item>
              <n-descriptions-item label="学生姓名">
                {{ currentStudentScore.realName || userInfo?.realName }}
              </n-descriptions-item>
              <n-descriptions-item label="学号">
                {{ currentStudentScore.schoolNumber || '-' }}
              </n-descriptions-item>
              <n-descriptions-item label="签到分">
                <span :style="{ color: getScoreColor(currentStudentScore.signScore), fontWeight: 'bold' }">
                  {{ currentStudentScore.signScore ?? '-' }}
                </span>
              </n-descriptions-item>
              <n-descriptions-item label="作业分">
                <span :style="{ color: getScoreColor(currentStudentScore.homeworkScore), fontWeight: 'bold' }">
                  {{ currentStudentScore.homeworkScore ?? '-' }}
                </span>
              </n-descriptions-item>
              <n-descriptions-item label="互动分">
                <span :style="{ color: getScoreColor(currentStudentScore.activityScore), fontWeight: 'bold' }">
                  {{ currentStudentScore.activityScore ?? '-' }}
                </span>
              </n-descriptions-item>
              <n-descriptions-item label="考试分">
                <span :style="{ color: getScoreColor(currentStudentScore.examScore), fontWeight: 'bold' }">
                  {{ currentStudentScore.examScore ?? '-' }}
                </span>
              </n-descriptions-item>
              <n-descriptions-item label="总评成绩" :span="2">
                <span :style="{ color: getTotalScoreColor(currentStudentScore.totalScore), fontSize: '24px', fontWeight: 'bold' }">
                  {{ currentStudentScore.totalScore ?? '-' }}
                </span>
              </n-descriptions-item>
            </n-descriptions>
          </n-card>
          <n-card v-else-if="selectedClassId && !currentStudentScore" class="empty-card">
            <n-empty description="暂无成绩数据" />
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
  </div>
</template>

<script setup>
import { ref, h, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { useMessage } from 'naive-ui'
import {
  CubeOutline,
  MenuOutline,
  CloseOutline,
  PersonOutline,
  BarChartOutline,
  DocumentTextOutline,
  PeopleOutline,
  NewspaperOutline,
} from '@vicons/ionicons5'
import { RouterLink } from 'vue-router'

const message = useMessage()
const router = useRouter()
const collapsed = ref(false)

// ========== 数据定义 ==========
const classList = ref([])           // 学生选择的教学班列表
const filteredClassList = ref([])   // 教学班列表
const selectedClassId = ref(null)
const allScores = ref([])           // 所有学生的成绩数组
const currentStudentScore = ref(null) // 当前学生的成绩
const loading = ref(false)

// 当前选中的教学班信息
const currentClassName = ref('')
const currentCourseName = ref('')
const currentTeacherName = ref('')

// 获取分数颜色
const getScoreColor = (score) => {
  if (score === null || score === undefined) return '#999'
  if (score >= 90) return '#18a058'
  if (score >= 60) return '#2080f0'
  return '#d03050'
}

// 获取总评颜色
const getTotalScoreColor = (score) => {
  if (score === null || score === undefined) return '#999'
  if (score >= 90) return '#18a058'
  if (score >= 60) return '#2080f0'
  return '#d03050'
}

// 教学班选项
const filteredClassOptions = computed(() => {
  return filteredClassList.value.map(item => ({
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

const activeMenu = ref('content')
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
    
    filteredClassList.value = classList.value
    
    console.log('学生教学班列表:', filteredClassList.value)
  } catch (error) {
    console.error('获取教学班失败:', error)
    message.error('获取教学班失败')
  }
}

// 获取学生成绩（返回数组）
const fetchScores = async () => {
  if (!selectedClassId.value || !userInfo.value) return
  
  loading.value = true
  try {
    const result = await axios.get(`http://localhost:8080/searchGrade`, {
      params: { dataContent: selectedClassId.value, style: "classId" }
    })
    
    if (result.data && result.data.code === 200 && result.data.data) {
      allScores.value = result.data.data
      console.log("所有学生成绩:", allScores.value)
      
      // 筛选当前学生的成绩
      filterCurrentStudentScore()
      
      // 获取教学班信息
      const classInfo = filteredClassList.value.find(c => c.classId === selectedClassId.value)
      if (classInfo) {
        currentClassName.value = classInfo.className
        currentCourseName.value = classInfo.courseName
        currentTeacherName.value = classInfo.teacherName
      }
    } else {
      allScores.value = []
      currentStudentScore.value = null
    }
  } catch (error) {
    console.error('获取成绩失败:', error)
    allScores.value = []
    currentStudentScore.value = null
  } finally {
    loading.value = false
  }
}

// 筛选当前学生的成绩
const filterCurrentStudentScore = () => {
  if (!allScores.value.length || !userInfo.value) {
    currentStudentScore.value = null
    return
  }
  
  // 根据 userId 筛选当前学生的成绩
  // 注意：后端返回的字段可能是 studentId、userId、user_id 等，根据实际字段名调整
  const currentScore = allScores.value.find(item => {
    return item.userId === userInfo.value.userId || 
           item.studentId === userInfo.value.userId ||
           item.user_id === userInfo.value.userId
  })
  
  currentStudentScore.value = currentScore || null
  
  if (currentStudentScore.value) {
    console.log('当前学生成绩:', currentStudentScore.value)
  } else {
    console.log('未找到当前学生的成绩')
  }
}

// ========== 业务方法 ==========

// 切换教学班
const onClassChange = () => {
  if (selectedClassId.value) {
    fetchScores()
  } else {
    allScores.value = []
    currentStudentScore.value = null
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

.score-card,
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