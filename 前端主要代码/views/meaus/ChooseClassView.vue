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
              <n-breadcrumb-item>学生选课</n-breadcrumb-item>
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
                <div style="padding-left:24px">
                <n-space>
                <router-link to="chooselesson">  
                <n-button  class="choice-button" >
                  系统推荐选课
                </n-button>
                </router-link>

                <router-link to="/chooseclass">   
                <n-button   class="choice-button" >
                  系统推荐教学班
                </n-button>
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
              </div>
              <n-grid :cols="4" :x-gap="8" y-gap="8" style="padding-top:20px">
                <n-gi v-for="stat in statsData" :key="stat.title">
              <n-card class="stat-card" hoverable>
                <div class="stat-card-content">
                  <div>
                    <div class="stat-name">{{ stat.className }}</div>
                    <div class="stat-title">班级号:{{ stat.classId }}</div>
                    <div class="stat-title">报名人数:{{stat.signNumber}}/{{ stat.maxCapacity }}</div>
                    <div class="stat-title">任课教师:{{ stat.realName }}</div>
                  </div>
                  <n-icon :size="48" :color="stat.iconColor" class="stat-icon">
                    <component :is="stat.icon" />
                  </n-icon>
                </div>
              </n-card>
            </n-gi>
              </n-grid>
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
import {useRouter} from 'vue-router'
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
  SearchOutline,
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
  { label: '退出登录', key: 'logout'}
]


const statsData = ref([])

const fetchData=async ()=>{
  const result= await axios.get("http://localhost:8080/class")
  const apiData = result.data.data || result.data
    
    // 将 API 返回的多个数据转换为实体数组
    statsData.value = apiData.map(item => ({
      // 实体属性定义
      className: item.className ,
      classId: item.classId ,
      maxCapacity: item.maxCapacity ,
      realName: item.realName ,
      signNumber: item.signNumber,
      icon: PeopleOutline,
      iconColor: '#18a058'
    }))
}

onMounted(()=>{
  fetchData()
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

const searchData=async ()=>{
  const content = inputContent.value?.trim()
  const result= await axios.get("http://localhost:8080/searchClass",{params:{classId:content}})
  const apiData = result.data.data || result.data
    
    // 将 API 返回的多个数据转换为实体数组
    statsData.value = apiData.map(item => ({
      // 实体属性定义
      className: item.className ,
      classId: item.classId ,
      maxCapacity: item.maxCapacity ,
      realName: item.realName ,
      signNumber: item.signNumber,
      icon: PeopleOutline,
      iconColor: '#18a058'
    }))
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
