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
              <n-card class="table-card">
                <div style="padding-left:24px">
                <n-space>
                <router-link to="studentchooseclass">  
                <n-button class="choice-button">
                  系统推荐选班
                </n-button>
                </router-link>

                <router-link to="/studentclass">   
                <n-button class="choice-button">
                  我的教学班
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
                <n-gi v-for="stat in filteredStatsData" :key="stat.classId">
              <n-card class="stat-card" hoverable>
                <div class="stat-card-content">
                  <div>
                    <div class="stat-name">{{ stat.className }}</div>
                    <div class="stat-title">班级号:{{ stat.classId }}</div>
                    <div class="stat-title">报名人数:{{stat.signNumber}}/{{ stat.maxCapacity }}</div>
                    <div class="stat-title">任课教师:{{ stat.realName }}</div>
                    <div style="margin-top: 12px;">
                      <n-button 
                        :type="selectedClassesMap[stat.classId] ? 'default' : 'primary'"
                        size="small"
                        @click.stop="handleSelectClass(stat.classId)"
                      >
                        {{ selectedClassesMap[stat.classId] ? '已选' : '选课' }}
                      </n-button>
                    </div>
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
import { ref, h, onMounted, computed, reactive } from 'vue'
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
  SearchOutline,
  NewspaperOutline,
} from '@vicons/ionicons5'
import { RouterLink } from 'vue-router'

const message = useMessage()
const collapsed = ref(false)

// 菜单配置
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

const activeMenu = ref('dashboard')
// 用户下拉菜单
const userOptions = [
  { label: '个人信息', key: 'profile' },
  { type: 'divider', key: 'divider1' },
  { label: '退出登录', key: 'logout' }
]

const allStatsData = ref([])
const userInfo = ref(null)
const inputContent = ref('')
// 使用普通对象存储已选课程状态，格式：{ classId: true/false }
const selectedClassesMap = reactive({})

// 筛选后的数据 - 只显示当前用户院系的教学班
const filteredStatsData = computed(() => {
  if (!userInfo.value || !allStatsData.value.length) {
    return []
  }
  
  return allStatsData.value.filter(item => {
    return item.deptId === userInfo.value.deptId
  })
})

// 获取教学班数据
const fetchData = async () => {
  try {
    const result = await axios.get("http://localhost:8080/class")
    const apiData = result.data.data || result.data
    
    allStatsData.value = apiData.map(item => ({
      className: item.className,
      classId: item.classId,
      maxCapacity: item.maxCapacity,
      realName: item.realName,
      signNumber: item.signNumber,
      deptId: item.deptId,
      icon: PeopleOutline,
      iconColor: '#18a058'
    }))
    
    console.log('所有教学班数据:', allStatsData.value)
    
    // 获取用户已选课程
    await fetchUserSelectedClasses()
  } catch (error) {
    console.error('获取教学班数据失败:', error)
  }
}

// 获取用户已选课程
const fetchUserSelectedClasses = async () => {
  if (!userInfo.value) return
  
  try {
    const result = await axios.get("http://localhost:8080/studentClass", {
      params: { userId: userInfo.value.userId }
    })
    const selectedList = result.data.data || result.data || []
    
    // 清空原有状态
    Object.keys(selectedClassesMap).forEach(key => {
      delete selectedClassesMap[key]
    })
    
    // 将已选课程ID存储到对象中，值为 true
    selectedList.forEach(item => {
      const classId = item.classId || item
      selectedClassesMap[classId] = true
    })
    
    console.log('已选课程Map:', selectedClassesMap)
  } catch (error) {
    console.error('获取已选课程失败:', error)
  }
}

// 选课/退课操作
const handleSelectClass = async (classId) => {
  if (!userInfo.value) {
    message.warning('请先登录')
    return
  }
  
  const isSelected = selectedClassesMap[classId] || false
  
  try {
    if (isSelected) {
      // 退课
      await axios.get("http://localhost:8080/studentDropClass", {
        params: {
          userId: userInfo.value.userId,
          classId: classId
        }
      })
      // 更新状态为未选
      selectedClassesMap[classId] = false
      message.success('退课成功')
      
      // 更新该班级的报名人数
      const classItem = allStatsData.value.find(item => item.classId === classId)
      if (classItem) {
        classItem.signNumber = Math.max(0, classItem.signNumber - 1)
      }
    } else {
      // 选课
      await axios.get("http://localhost:8080/studentSelectClass", {
        params: {
          userId: userInfo.value.userId,
          classId: classId
        }
      })
      // 更新状态为已选
      selectedClassesMap[classId] = true
      message.success('选课成功')
      
      // 更新该班级的报名人数
      const classItem = allStatsData.value.find(item => item.classId === classId)
      if (classItem) {
        classItem.signNumber = Math.min(classItem.maxCapacity, classItem.signNumber + 1)
      }
    }
  } catch (error) {
    console.error('操作失败:', error)
    message.error(error.response?.data?.message || (isSelected ? '退课失败' : '选课失败'))
  }
}

// 搜索功能
const searchData = async () => {
  const content = inputContent.value?.trim()
  
  if (!content) {
    await fetchData()
    return
  }
  
  try {
    const result = await axios.get("http://localhost:8080/searchClass", { params: { classId: content } })
    const apiData = result.data.data || result.data
    
    allStatsData.value = apiData.map(item => ({
      className: item.className,
      classId: item.classId,
      maxCapacity: item.maxCapacity,
      realName: item.realName,
      signNumber: item.signNumber,
      deptId: item.deptId,
      icon: PeopleOutline,
      iconColor: '#18a058'
    }))
  } catch (error) {
    console.error('搜索失败:', error)
    await fetchData()
  }
}

const handleSearch = () => {
  searchData()
}

// 读取用户信息
const getUserInfo = () => {
  const userStr = localStorage.getItem('userInfo')
  if (userStr) {
    userInfo.value = JSON.parse(userStr)
    console.log('当前用户信息:', userInfo.value)
    console.log('用户院系ID:', userInfo.value.deptId)
  }
  if (userInfo.value?.roleType == "1") {
    userInfo.value.roleType = "学生"
  } else if (userInfo.value?.roleType == "2") {
    userInfo.value.roleType = "教师"
  } else if (userInfo.value?.roleType == "3") {
    userInfo.value.roleType = "管理员"
  }
}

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
      router.push('/studentUI')
      break
    case 'logout':
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      router.push('/login')
      break
  }
}

// 生命周期
onMounted(async () => {
  await getUserInfo()
  await fetchData()
})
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
  animation-delay: 0.25s;
  opacity: 0;
}

@keyframes fadeIn {
  to {
    opacity: 1;
  }
}
</style>