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
              <n-breadcrumb-item>课程工具</n-breadcrumb-item>
              <n-breadcrumb-item>打分</n-breadcrumb-item>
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

          <!-- 学生成绩表格 -->
          <n-card title="学生成绩" class="score-card" v-if="selectedClassId">
            <n-data-table
              :columns="scoreColumns"
              :data="scoreList"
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

    <!-- 打分弹窗 -->
    <n-modal
      v-model:show="showScoreModal"
      preset="card"
      :title="`给 ${currentStudent?.realName} 打分`"
      style="width: 450px; max-width: 90vw;"
      :mask-closable="false"
    >
      <n-form label-placement="left" label-width="100px">
        <n-form-item label="签到分">
          <n-input-number 
            v-model:value="scoreForm.signScore" 
            :min="0" 
            :max="100"
            placeholder="0-100"
            style="width: 100%"
          />
        </n-form-item>
        
        <n-form-item label="作业分">
          <n-input-number 
            v-model:value="scoreForm.homeworkScore" 
            :min="0" 
            :max="100"
            placeholder="0-100"
            style="width: 100%"
          />
        </n-form-item>
        
        <n-form-item label="互动分">
          <n-input-number 
            v-model:value="scoreForm.activityScore" 
            :min="0" 
            :max="100"
            placeholder="0-100"
            style="width: 100%"
          />
        </n-form-item>
        
        <n-form-item label="考试分">
          <n-input-number 
            v-model:value="scoreForm.examScore" 
            :min="0" 
            :max="100"
            placeholder="0-100"
            style="width: 100%"
          />
        </n-form-item>
        
        <n-form-item label="总评">
          <n-input 
            :value="totalScore" 
            disabled
            style="width: 100%; font-weight: bold;"
          />
        </n-form-item>
      </n-form>
      
      <template #footer>
        <div style="display: flex; justify-content: flex-end; gap: 12px;">
          <n-button @click="showScoreModal = false">取消</n-button>
          <n-button type="primary" :loading="submitting" @click="saveScore">保存</n-button>
        </div>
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
  ChatbubblesOutline,
} from '@vicons/ionicons5'
import { RouterLink } from 'vue-router'

const message = useMessage()
const router = useRouter()
const collapsed = ref(false)

// ========== 数据定义 ==========
const classList = ref([])           // 原始教学班列表
const filteredClassList = ref([])   // 筛选后的教学班列表
const selectedClassId = ref(null)
const scoreList = ref([])
const loading = ref(false)
const submitting = ref(false)

// 弹窗控制
const showScoreModal = ref(false)
const currentStudent = ref(null)

// 打分表单
const scoreForm = reactive({
  signScore: 0,
  homeworkScore: 0,
  activityScore: 0,
  examScore: 0
})

// 权重设置
const weights = {
  signWeight: 0.2,
  homeworkWeight: 0.3,
  activityWeight: 0.1,
  examWeight: 0.4
}

// 计算总评
const totalScore = computed(() => {
  const sign = (scoreForm.signScore || 0) * weights.signWeight
  const homework = (scoreForm.homeworkScore || 0) * weights.homeworkWeight
  const activity = (scoreForm.activityScore || 0) * weights.activityWeight
  const exam = (scoreForm.examScore || 0) * weights.examWeight
  return Math.round(sign + homework + activity + exam)
})

// 筛选后的教学班选项（只显示当前教师的教学班）
const filteredClassOptions = computed(() => {
  return filteredClassList.value.map(item => ({
    label: `${item.className} (${item.courseName})`,
    value: item.classId
  }))
})

// 表格列配置 - 操作列改为按钮
const scoreColumns = [
  { title: '学号', key: 'schoolNumber', width: 120 },
  { title: '姓名', key: 'realName', width: 100 },
  { 
    title: '签到分', 
    key: 'signScore', 
    width: 90,
    render: (row) => row.signScore ?? '-'
  },
  { 
    title: '作业分', 
    key: 'homeworkScore', 
    width: 90,
    render: (row) => row.homeworkScore ?? '-'
  },
  { 
    title: '互动分', 
    key: 'activityScore', 
    width: 90,
    render: (row) => row.activityScore ?? '-'
  },
  { 
    title: '考试分', 
    key: 'examScore', 
    width: 90,
    render: (row) => row.examScore ?? '-'
  },
  { 
    title: '总评', 
    key: 'totalScore', 
    width: 80,
    render: (row) => {
      const sign = (row.signScore || 0) * weights.signWeight
      const homework = (row.homeworkScore || 0) * weights.homeworkWeight
      const activity = (row.activityScore || 0) * weights.activityWeight
      const exam = (row.examScore || 0) * weights.examWeight
      const total = Math.round(sign + homework + activity + exam)
      return h('span', { 
        style: { 
          color: total >= 60 ? '#18a058' : '#d03050',
          fontWeight: 'bold'
        } 
      }, total)
    }
  },
  {
    title: '操作',
    key: 'actions',
    width: 100,
    render: (row) => {
      return h(NButton, {
        size: 'small',
        type: 'primary',
        onClick: () => openScoreModal(row)
      }, { default: () => '打分' })
    }
  }
]

// 分页
const pagination = {
  pageSize: 10,
  showSizePicker: true,
  pageSizes: [10, 20, 50]
}

// ========== 菜单配置 ==========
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
      { label: () => h(RouterLink, { to: '/grade' }, { default: () => '学生成绩' }), key: 'grade' }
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

const activeMenu = ref('signin')
const userOptions = [
  { label: '个人信息', key: 'profile' },
  { type: 'divider', key: 'divider1' },
  { label: '退出登录', key: 'logout' }
]

// ========== 筛选教学班 - 只显示当前教师创建的教学班 ==========
const filterClassListByTeacher = () => {
  if (!userInfo.value || !classList.value.length) {
    filteredClassList.value = []
    return
  }
  
  // 筛选出 teacherId 等于当前用户 userId 的教学班
  filteredClassList.value = classList.value.filter(item => {
    return item.teacherId === userInfo.value.userId
  })
  
  console.log('当前教师ID:', userInfo.value.userId)
  console.log('原始教学班数量:', classList.value.length)
  console.log('筛选后教学班数量:', filteredClassList.value.length)
}

// ========== 数据获取 ==========

// 获取教学班
const fetchClassData = async () => {
  try {
    const result = await axios.get("http://localhost:8080/class")
    const apiData = result.data.data || []
    classList.value = apiData.map(item => ({
      classId: item.classId,
      className: item.className,
      courseName: item.courseName,
      teacherName: item.realName,
      teacherId: item.teacherId
    }))
    
    // 筛选教学班
    filterClassListByTeacher()
    
  } catch (error) {
    console.error('获取教学班失败:', error)
  }
}

// 获取学生成绩
const fetchScoreList = async () => {
  if (!selectedClassId.value) return
  
  loading.value = true
  try {
    const result = await axios.get(`http://localhost:8080/searchGrade`,{params:{dataContent:selectedClassId.value,style:"classId"}})
    if (result.data && result.data.code === 200) {
      scoreList.value = result.data.data || []
    }
  } catch (error) {
    console.error('获取成绩失败:', error)
    message.error('获取成绩失败')
  } finally {
    loading.value = false
  }
}

// ========== 业务方法 ==========

// 切换教学班
const onClassChange = () => {
  fetchScoreList()
}

// 打开打分弹窗
const openScoreModal = (student) => {
  currentStudent.value = student
  scoreForm.signScore = student.signScore ?? 0
  scoreForm.homeworkScore = student.homeworkScore ?? 0
  scoreForm.activityScore = student.activityScore ?? 0
  scoreForm.examScore = student.examScore ?? 0
  showScoreModal.value = true
  console.log("内容为",currentStudent.value)
}

// 保存分数
const saveScore = async () => {
  submitting.value = true
  try {
    const response = await axios.post('http://localhost:8080/scoreUpdate', {
      scoreId: currentStudent.value.scoreId,
      classId: selectedClassId.value,
      studentId: currentStudent.value.studentId,
      signScore: scoreForm.signScore,
      homeworkScore: scoreForm.homeworkScore,
      activityScore: scoreForm.activityScore,
      examScore: scoreForm.examScore,
      totalScore: totalScore.value
    })
    
    if (response.data && response.data.code === 200) {
      message.success('保存成功')
      showScoreModal.value = false
      fetchScoreList()
    } else {
      message.error(response.data?.message || '保存失败')
    }
  } catch (error) {
    console.error('保存失败:', error)
    message.error('保存失败')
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