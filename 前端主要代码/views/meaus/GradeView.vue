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
        <!-- Logo 区域 -->
        <div class="logo-container">
          <n-icon :size="28" class="logo-icon">
            <CubeOutline />
          </n-icon>
           <span v-if="!collapsed" class="logo-text delay-show">在线课程管理系统</span>

        </div>

        <!-- 菜单 -->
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
        <!-- 头部导航栏 -->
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
              <n-breadcrumb-item>学生成绩</n-breadcrumb-item>
            </n-breadcrumb>
          </div>
          
          <div class="header-right">
            
            <!-- 用户下拉菜单 -->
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
            <!-- 数据表格 -->
            <n-gi :span="2">
              <n-card  class="table-card">
              <div class="table-container">
                <div class="table-title"> 
                  学生成绩表
                  <span>
                    <n-input
              v-model:value="inputContent"      
              round
              placeholder="搜索:姓名/学号/教学班"
              clearable
              :style="{ width: '200px' }"
              @keyup.enter="handleSearch"
            >
              <template #prefix>
                <n-icon><SearchOutline /></n-icon>
              </template>
              </n-input>

              <span style="padding-left:24px">
               <n-radio-group v-model:value="selectedValue">
                <n-radio value="studentName">姓名</n-radio>
                <n-radio value="schoolNumber">学号</n-radio>
                <n-radio value="classId">教学班号</n-radio>
                </n-radio-group>
              </span>
              
              <span style="padding-left:250px">
                <n-dropdown :options="options"  @select="handleSelect">
                <n-button style="width:150px " size="small">{{ selectedLabel }}</n-button>
                </n-dropdown>
              </span>

                  </span>
                </div>
                <n-data-table
                  :columns="tableColumns"
                  :data="tableData"
                  :bordered="false"
                  :pagination="pagination"
                />
                </div>
              </n-card>
            </n-gi>
          </n-grid>
        </n-layout-content>

        <!-- 底部 -->
        <n-layout-footer bordered class="layout-footer">
          <span> 在线课程管理系统 | 基于 Vue 3 + Maven 构建</span>
        </n-layout-footer>
      </n-layout>
    </n-layout>
  </div>
</template>

<script setup>
import { ref, h ,onMounted} from 'vue'
import { useRouter } from 'vue-router'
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
  SearchOutline
} from '@vicons/ionicons5'
import { RouterLink } from 'vue-router'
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
      { label: () => h(RouterLink, { to: '/grade' }, { default: () => '学生成绩' }),key: 'studentgrade' }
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
      {label: () => h(RouterLink, { to: '/signin' }, { default: () => '打分' }), key: 'signin'}
    ]
  }
]

const activeMenu = ref('dashboard')
// 用户下拉菜单
const userOptions = [
  { label: '个人信息', key: 'profile' },
  { type: 'divider', key: 'divider1' },
  { label: '退出登录', key: 'logout' }
]

// 表格列配置
const tableColumns = [
  { title: '姓名', key: 'realName' },
  { title: '学号', key: 'schoolNumber' },
  { title: '教学班', key: 'className' },
  { title: '签到分', key: 'signScore', },
  { title: '作业分', key: 'homeworkScore' },
  { title: '考试分', key: 'examScore' },
  { title: '课堂互动分', key: 'activityScore' },
  { title: '总成绩', key: 'totalScore' },
]

// 表格数据
const tableData = ref([])

const fetchData=async ()=>{
  const result= await api.get("http://localhost:8080/grade")
  tableData.value=result.data.data || result.data
}

onMounted(() => {
  fetchData()
  getUserInfo()
})



const pagination = {
  pageSize: 10,
  showSizePicker: true,
  pageSizes:[10,20,30]
}

//排序
const selectedLabel = ref('排序选项')
const handleSelect = (key,option) => {
  selectedLabel.value = option.parent.label+'/'+option.label  // 更新按钮文字
  // 排序规则映射表
  const sortRules = {
    totalUP: (a, b) => (a.totalScore || 0) - (b.totalScore || 0),
    totalDown: (a, b) => (b.totalScore || 0) - (a.totalScore || 0),
    signUP: (a, b) => (a.signScore || 0) - (b.signScore || 0),
    signDown: (a, b) => (b.signScore || 0) - (a.signScore || 0),
    homeworkUP: (a, b) => (a.homeworkScore || 0) - (b.homeworkScore || 0),
    homeworkDown: (a, b) => (b.homeworkScore || 0) - (a.homeworkScore || 0),
    examUP: (a, b) => (a.examScore || 0) - (b.examScore || 0),
    examDown: (a, b) => (b.examScore || 0) - (a.examScore || 0),
    activityUP: (a, b) => (a.activityScore || 0) - (b.activityScore || 0),
    activityDown: (a, b) => (b.activityScore || 0) - (a.activityScore || 0)
  }
  
  // 获取排序函数
  const sortFunc = sortRules[key]
  
  if (sortFunc) {
    // 执行排序
    const sortedData = [...tableData.value].sort(sortFunc)
    tableData.value = sortedData
  }
}

const options = [
  {
    label: '总分',
    key: 'total',
    children:[
      {
       label:'升序',
       key:'totalUP',
       parent:{label: '总分',
    key: 'total',} 
      },
      {
       label:'降序',
       key:'totalDown' ,
       parent:{label: '总分',
    key: 'total',} 
      },
    ]
  },
  {
    label: '签到分',
    key: 'sign',
    children:[
      {
       label:'升序',
       key:'signUP' ,
       parent:{label: '签到分',
    key: 'sign',}
      },
      {
       label:'降序',
       key:'signDown' ,
       parent:{label: '签到分',
    key: 'sign',}
      },
    ]
  },
  {
    label: '作业分',
    key: 'homework',
    children:[
      {
       label:'升序',
       key:'homeworkUP' ,
       parent:{label: '作业分',
    key: 'homework',}
      },
      {
       label:'降序',
       key:'homeworkDown' ,
        parent:{label: '作业分',
    key: 'homework',}
      },
    ]
  },
  {
    label: '考试分',
    key: 'exam',
    children:[
      {
       label:'升序',
       key:'examUP' ,
       parent:{label: '考试分',
    key: 'exam',}
      },
      {
       label:'降序',
       key:'examDown' ,
       parent:{label: '考试分',
    key: 'exam',}
      },
    ]
  },
  {
    label: '课堂互动分',
    key: 'activity',
    children:[
      {
       label:'升序',
       key:'activityUP' ,
       parent:{label: '课堂互动分',
    key: 'activity',}
      },
      {
       label:'降序',
       key:'activityDown' ,
       parent:{label: '课堂互动分',
    key: 'activity',}
      },
    ]
  },
]

// 方法
const toggleCollapse = () => {
  collapsed.value = !collapsed.value
}

const handleMenuClick = (key) => {
  activeMenu.value = key
  console.log('菜单点击:', key)
}

const router=useRouter()
const handleUserAction = (key) => {
   switch (key) {
    case 'profile':
      router.push('/naive')
      break
    case 'logout':
      // 退出登录逻辑
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      router.push('/login')
      break
  }
}

const inputContent = ref('')
const selectedValue = ref('')

const searchData=async ()=>{
  const content = inputContent.value?.trim()
  const value=selectedValue.value
  const result= await api.get("http://localhost:8080/searchGrade",{params:{dataContent:content ,style:value}})
  tableData.value=result.data.data
}

const handleSearch = ()=>{
  searchData();
}

// 直接读取 localStorage 中的数据
const userInfo = ref(null)

// 读取用户信息
const getUserInfo = () => {
  const userStr = localStorage.getItem('userInfo')
  if (userStr) {
    userInfo.value = JSON.parse(userStr)
  }
  if(userInfo.value.roleType=="1"){
    userInfo.value.roleType="学生"
  }
  else if(userInfo.value.roleType=="2"){
    userInfo.value.roleType="教师"
  }
  else if(userInfo.value.roleType=="3"){
    userInfo.value.roleType="管理员"
  }
}
</script>

<style scoped>

.table-title{
  padding-left:24px;
  font-size:30px;
}

.app-container {
  height: 100vh;
  overflow: hidden;
}

.choice-button{
  color:#080808
}

.table-container {
  padding-top: 20px;
  padding-right: 24px;
  padding-bottom: 20px;
  padding-left: 24px;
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

.layout-content2 {
  padding: 0px;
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

.stat-value {
  font-size: 28px;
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

.chart-card,
.action-card,
.table-card {
  height: 100%;
}

.chart-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 48px;
  color: #999;
  text-align: center;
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
  animation-delay: 0.25s;  /* 延迟0.25秒后显示 */
  opacity: 0;  /* 初始透明 */
}

@keyframes fadeIn {
  to {
    opacity: 1;
  }
}
</style>
