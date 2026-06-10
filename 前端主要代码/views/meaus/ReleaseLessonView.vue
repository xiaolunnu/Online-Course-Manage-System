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
                      placeholder="搜索课程:请输入课程号"
                      :style="{ width: '250px' }"
                      @keyup.enter="handleSearch"
                    >
                      <template #prefix>
                        <n-icon><SearchOutline /></n-icon>
                      </template>
                    </n-input>
                  </span>
                  <span style="padding-left: 700px;">
                    <n-button type="primary" @click="openAddCourseModal">新增课程</n-button>
                  </span>
                </div>

                <!-- 新增课程弹窗 -->
                <n-modal
                  v-model:show="showModal"
                  preset="card"
                  title="新增课程"
                  style="width: 750px; max-width: 90vw;"
                  :mask-closable="false"
                >
                  <n-form
                    ref="formRef"
                    :model="formData"
                    :rules="rules"
                    label-placement="left"
                    label-width="100px"
                  >
                    <!-- 课程基本信息 -->
                    <n-grid :cols="2" :x-gap="16">
                      <n-gi>
                        <n-form-item label="课程名称" path="courseName">
                          <n-input v-model:value="formData.courseName" placeholder="请输入课程名称" />
                        </n-form-item>
                      </n-gi>
                      <n-gi>
                        <n-form-item label="课程编号" path="courseId">
                          <n-input v-model:value="formData.courseId" placeholder="请输入课程编号" disabled/>
                        </n-form-item>
                      </n-gi>
                      <n-gi>
                        <n-form-item label="学分" path="credit">
                          <n-input-number v-model:value="formData.credit" placeholder="请输入学分" :min="0" :max="10" style="width: 100%" />
                        </n-form-item>
                      </n-gi>
                      <n-gi>
                        <n-form-item label="课时" path="classHour">
                          <n-input-number v-model:value="formData.classHour" placeholder="请输入课时" :min="0" style="width: 100%" />
                        </n-form-item>
                      </n-gi>
                    </n-grid>

                    <!-- 章节与小结区域 -->
                    <n-divider>课程章节与小结</n-divider>
                    
                    <div class="chapters-section">
                      <div v-for="(chapter, index) in formData.chapters" :key="chapter.id" class="chapter-card">
                        <div class="chapter-header">
                          <n-input 
                            v-model:value="chapter.name" 
                            placeholder="章节名称"
                            style="flex: 1; margin-right: 12px;"
                          />
                          <n-button size="small" type="error" @click="removeChapter(index)">删除章节</n-button>
                        </div>
                        
                        <div class="chapter-id-info">章节ID: {{ chapter.id }}</div>
                        
                        <div class="sections-list">
                          <div v-for="(section, sIndex) in chapter.sections" :key="section.id" class="section-item">
                            <span class="section-name">{{ section.name }}</span>
                            <span class="section-id">ID: {{ section.id }}</span>
                            <n-button size="small" quaternary type="error" @click="removeSection(index, sIndex)">删除</n-button>
                          </div>
                          <div v-if="chapter.sections.length === 0" class="empty-sections">
                            暂无小节，请添加
                          </div>
                        </div>
                        
                        <div class="add-section-area">
                          <n-input 
                            v-model:value="newSectionNames[index]" 
                            placeholder="输入小节名称"
                            size="small"
                            style="flex: 1"
                            @keyup.enter="addSection(index)"
                          />
                          <n-button size="small" type="success" @click="addSection(index)">+ 添加小结</n-button>
                        </div>
                      </div>
                      
                      <div v-if="formData.chapters.length === 0" class="empty-chapters">
                        暂无章节，点击下方按钮添加
                      </div>
                      
                      <n-button block secondary @click="addChapter" class="add-chapter-btn">
                        + 添加章节
                      </n-button>
                    </div>
                  </n-form>

                  <template #footer>
                    <n-space justify="end">
                      <n-button @click="closeModal">取消</n-button>
                      <n-button type="primary" :loading="submitting" @click="handleSubmit">提交</n-button>
                    </n-space>
                  </template>
                </n-modal>

                <!-- 修改课程弹窗 -->
<n-modal
  v-model:show="showEditModal"
  preset="card"
  title="修改课程"
  style="width: 750px; max-width: 90vw;"
  :mask-closable="false"
>
  <n-form
    ref="editFormRef"
    :model="editFormData"
    :rules="rules"
    label-placement="left"
    label-width="100px"
  >
    <n-grid :cols="2" :x-gap="16">
      <n-gi>
        <n-form-item label="课程名称" path="courseName">
          <n-input v-model:value="editFormData.courseName" placeholder="请输入课程名称" />
        </n-form-item>
      </n-gi>
      <n-gi>
        <n-form-item label="课程编号" path="courseId">
          <n-input v-model:value="editFormData.courseId" placeholder="请输入课程编号" disabled />
        </n-form-item>
      </n-gi>
      <n-gi>
        <n-form-item label="学分" path="credit">
          <n-input-number v-model:value="editFormData.credit" placeholder="请输入学分" :min="0" :max="10" style="width: 100%" />
        </n-form-item>
      </n-gi>
      <n-gi>
        <n-form-item label="课时" path="classHour">
          <n-input-number v-model:value="editFormData.classHour" placeholder="请输入课时" :min="0" style="width: 100%" />
        </n-form-item>
      </n-gi>
    </n-grid>

    <n-divider>课程章节与小结</n-divider>
    
    <div class="chapters-section">
      <div v-for="(chapter, index) in editFormData.chapters" :key="chapter.id" class="chapter-card">
        <div class="chapter-header">
          <n-input 
            v-model:value="chapter.name" 
            placeholder="章节名称"
            style="flex: 1; margin-right: 12px;"
          />
          <n-button size="small" type="error" @click="removeEditChapter(index)">删除章节</n-button>
        </div>
        
        <div class="sections-list">
          <div v-for="(section, sIndex) in chapter.sections" :key="section.id" class="section-item">
            <span class="section-name">{{ section.name }}</span>
            <n-button size="small" quaternary type="error" @click="removeEditSection(index, sIndex)">删除</n-button>
          </div>
          <div v-if="chapter.sections.length === 0" class="empty-sections">暂无小节，请添加</div>
        </div>
        
        <div class="add-section-area">
          <n-input 
            v-model:value="editNewSectionNames[index]" 
            placeholder="输入小节名称"
            size="small"
            style="flex: 1"
            @keyup.enter="addEditSection(index)"
          />
          <n-button size="small" type="success" @click="addEditSection(index)">+ 添加小结</n-button>
        </div>
      </div>
      
      <div v-if="editFormData.chapters.length === 0" class="empty-chapters">暂无章节，点击下方按钮添加</div>
      
      <n-button block secondary @click="addEditChapter" class="add-chapter-btn">+ 添加章节</n-button>
    </div>
  </n-form>

  <template #footer>
    <n-space justify="end">
      <n-button @click="closeEditModal">取消</n-button>
      <n-button type="primary" :loading="submitting" @click="handleEditSubmit">提交修改</n-button>
    </n-space>
  </template>
</n-modal>

                <!-- 课程列表展示 -->
                <n-grid :cols="1" :x-gap="8" y-gap="8" style="padding-top:20px">
                  <n-gi :span="1" v-for="stat in statsData" :key="stat.id">
                    <n-card class="stat-card" hoverable>
                      <n-collapse>
                        <n-collapse-item>
                          <template #header>
                            <div style="display: flex; justify-content: space-between; align-items: center; width: 100%;">
                              <div style="display: flex; align-items: center;">
                                <n-icon class="stat-icon"><DocumentTextOutline/></n-icon>
                                <span class="stat-text">{{ stat.name }}</span>
                                <span class="stat-text-right">课程号:{{ stat.id }}</span>
                              </div>
                              <div>
                                <n-button size="small" type="primary" @click="openEditCourseModal(stat)" style="margin-right: 8px;">
                                  修改
                                </n-button>
                                <n-button size="small" type="error" @click="handleDeleteCourse(stat.id)">
                                  删除
                                </n-button>
                              </div>
                            </div>
                          </template>
                          
                          <n-collapse-item 
                            v-for="chapter in (stat?.chapters || [])" 
                            :key="chapter.id"
                            :title="chapter.chapterName"
                          >
                            <div v-for="section in chapter.sections" :key="section.id" class="section-item">
                              <n-icon size="16"><BookOutline /></n-icon>
                              <span>{{ section.sectionName }}</span>
                            </div>
                          </n-collapse-item>
                        </n-collapse-item>
                      </n-collapse>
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
  </div>
</template>

<script setup>
import { ref, h, onMounted, reactive, nextTick } from 'vue'
import axios from 'axios'
import { useMessage, useDialog } from 'naive-ui'
import { useRouter } from 'vue-router'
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
  BookOutline
} from '@vicons/ionicons5'
import { RouterLink } from 'vue-router'

// ========== 基础状态 ==========
const collapsed = ref(false)
const message = useMessage()
const router = useRouter()
const showModal = ref(false)
const formRef = ref(null)
const submitting = ref(false)
const activeMenu = ref('dashboard')
const statsData = ref([])
const loading = ref(true)
const inputContent = ref('')
const allStatsData = ref([])      // 存储原始课程数据
const userInfo = ref(null)
const dialog = useDialog()

// ========== 弹窗表单数据 ==========
const formData = reactive({
  courseName: '',
  courseId: '',
  credit: null,
  classHour: null,
  chapters: []
})

// 临时存储每个章节的新小结名称（按索引存储）
const newSectionNames = ref({})

// 生成唯一ID
const generateId = () => {
  return Date.now() % 1000000000
}

// 添加章节
const addChapter = () => {
  formData.chapters.push({
    id: generateId(),
    name: '',
    sections: []
  })
  newSectionNames.value[formData.chapters.length - 1] = ''
}

// 删除章节
const removeChapter = (index) => {
  formData.chapters.splice(index, 1)
  const newNames = {}
  formData.chapters.forEach((_, idx) => {
    newNames[idx] = newSectionNames.value[index] || ''
  })
  newSectionNames.value = newNames
}

// 添加小结
const addSection = (chapterIndex) => {
  const sectionName = newSectionNames.value[chapterIndex]?.trim()
  if (!sectionName) {
    message.warning('请输入小结名称')
    return
  }
  formData.chapters[chapterIndex].sections.push({
    id: generateId(),
    name: sectionName
  })
  newSectionNames.value[chapterIndex] = ''
}

// 删除小结
const removeSection = (chapterIndex, sectionIndex) => {
  formData.chapters[chapterIndex].sections.splice(sectionIndex, 1)
}

// ========== 表单验证规则 ==========
const rules = {
  courseName: [
    { required: true, message: '请输入课程名称', trigger: 'blur' }
  ],
  credit: [
    { 
      required: true, 
      message: '请输入学分', 
      trigger: 'blur',
      validator: (rule, value) => {
        if (value === null || value === undefined || value === '') {
          return new Error('请输入学分')
        }
        if (typeof value === 'number' && (value < 0 || value > 10)) {
          return new Error('学分范围为 0-10')
        }
        return true
      }
    }
  ]
}

// ========== 弹窗方法 ==========
const openAddCourseModal = () => {
  formData.courseName = ''
  formData.courseId = String(generateId())
  formData.credit = null
  formData.classHour = null
  formData.chapters = []
  newSectionNames.value = {}
  nextTick(() => {
    formRef.value?.restoreValidation()
  })
  showModal.value = true
}

const closeModal = () => {
  showModal.value = false
}

const handleSubmit = async () => {
  try {
    await formRef.value?.validate()
    submitting.value = true
    
    const submitData = {
      courseName: formData.courseName,
      courseId: formData.courseId,
      credit: formData.credit,
      classHour: formData.classHour,
      userId: userInfo.value.userId,
      deptId: userInfo.value.deptId,
      chapters: formData.chapters
        .filter(ch => ch.name?.trim())
        .map(ch => ({
          id: ch.id,
          chapterName: ch.name,
          sections: ch.sections.map(s => ({ 
            id: s.id, 
            chapterName: s.name 
          }))
        }))
    }
    
    console.log('提交数据:', submitData)
    
    const response = await axios.post('http://localhost:8080/releaseLessonInsert', submitData)
    
    if (response.data.code === 200) {
      message.success('添加成功')
      closeModal()
      fetchData()
    } else {
      message.error(response.data.message || '添加失败')
    }
  } catch (error) {
    if (error.errors) {
      message.error('请完整填写表单')
    } else {
      console.error('提交失败:', error)
      message.error('网络错误，请稍后重试')
    }
  } finally {
    submitting.value = false
  }
}

// ========== 修改课程弹窗相关变量 ==========
const showEditModal = ref(false)
const editFormRef = ref(null)
const editFormData = reactive({
  courseName: '',
  courseId: '',
  credit: null,
  classHour: null,
  chapters: [],
  deleteChapters: []
})
const editNewSectionNames = ref({})
const currentEditCourseId = ref(null)

// 修改课程 - 添加章节
const addEditChapter = () => {
  editFormData.chapters.push({
    id: generateId(),
    name: '',
    sections: []
  })
  editNewSectionNames.value[editFormData.chapters.length - 1] = ''
}

// 修改课程 - 删除章节
const removeEditChapter = (index) => {
  const chapter = editFormData.chapters[index]
  if (chapter.id) {
    editFormData.deleteChapters.push(chapter.id)
  }
  editFormData.chapters.splice(index, 1)
  const newNames = {}
  editFormData.chapters.forEach((_, idx) => {
    newNames[idx] = editNewSectionNames.value[index] || ''
  })
  editNewSectionNames.value = newNames
}

// 修改课程 - 添加小结
const addEditSection = (chapterIndex) => {
  const sectionName = editNewSectionNames.value[chapterIndex]?.trim()
  if (!sectionName) {
    message.warning('请输入小结名称')
    return
  }
  editFormData.chapters[chapterIndex].sections.push({
    id: generateId(),
    name: sectionName
  })
  editNewSectionNames.value[chapterIndex] = ''
}

// 修改课程 - 删除小结
const removeEditSection = (chapterIndex, sectionIndex) => {
  const section = editFormData.chapters[chapterIndex].sections[sectionIndex]
  if (section && section.id) {
    editFormData.deleteChapters.push(section.id)
  }
  editFormData.chapters[chapterIndex].sections.splice(sectionIndex, 1)
}

// 打开修改弹窗并填充数据
const openEditCourseModal = (courseData) => {
  currentEditCourseId.value = courseData.id
  editFormData.courseName = courseData.name
  editFormData.courseId = courseData.id
  editFormData.credit = courseData.credit || null
  editFormData.classHour = courseData.classHour || null
  editFormData.chapters = (courseData.chapters || []).map(ch => ({
    id: ch.id,
    name: ch.chapterName,
    sections: (ch.sections || []).map(s => ({
      id: s.id,
      name: s.sectionName
    }))
  }))
  editNewSectionNames.value = {}
  showEditModal.value = true
}

// 关闭修改弹窗
const closeEditModal = () => {
  showEditModal.value = false
  editFormData.courseName = ''
  editFormData.courseId = ''
  editFormData.credit = null
  editFormData.classHour = null
  editFormData.chapters = []
  editNewSectionNames.value = {}
  currentEditCourseId.value = null
  nextTick(() => {
    editFormRef.value?.restoreValidation()
  })
}

// 提交修改
const handleEditSubmit = async () => {
  try {
    await editFormRef.value?.validate()
    submitting.value = true
    
    const submitData = {
      courseId: currentEditCourseId.value,
      courseName: editFormData.courseName,
      credit: editFormData.credit,
      classHour: editFormData.classHour,
      deleteChapters: editFormData.deleteChapters,
      chapters: editFormData.chapters
        .filter(ch => ch.name?.trim())
        .map(ch => ({
          id: ch.id,
          chapterName: ch.name,
          sections: ch.sections.map(s => ({ 
            id: s.id, 
            chapterName: s.name 
          }))
        }))
    }
    
    console.log('修改提交数据:', submitData)
    
    const response = await axios.post(`http://localhost:8080/editcourse`, submitData)
    
    if (response.data.code === 200) {
      message.success('修改成功')
      closeEditModal()
      fetchData()
    } else {
      message.error(response.data.message || '修改失败')
    }
  } catch (error) {
    if (error.errors) {
      message.error('请完整填写表单')
    } else {
      console.error('修改失败:', error)
      message.error('网络错误，请稍后重试')
    }
  } finally {
    submitting.value = false
  }
}

// 删除课程
const handleDeleteCourse = (courseId) => {
  dialog.create({
    title: '确认删除',
    content: `确定要删除课程吗？删除后无法恢复。`,
    positiveText: '确定',
    negativeText: '取消',
    onPositiveClick: async () => {
      try {
        const course = statsData.value.find(c => c.id === courseId)
        const deleteCourse = ref([])
        
        if (course) {
          course.chapters.forEach(chapter => {
            deleteCourse.value.push(chapter.id)
            chapter.sections.forEach(section => {
              deleteCourse.value.push(section.id)
            })
          })
        }
        
        const response = await axios.post(`http://localhost:8080/deleteCourse`, {
          courseId: courseId, 
          deletedChapterIds: deleteCourse.value
        })
        
        if (response.data.code === 200) {
          message.success('删除成功')
          fetchData()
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

// ========== 筛选课程 - 只显示当前教师创建的课程 ==========
const filterStatsDataByTeacher = () => {
  if (!userInfo.value || !allStatsData.value.length) {
    statsData.value = []
    return
  }
  
  // 筛选出 teacherId 等于当前用户 userId 的课程
  statsData.value = allStatsData.value.filter(item => {
    return item.teacherId === userInfo.value.userId
  })
  
  console.log('当前教师ID:', userInfo.value.userId)
  console.log('原始课程数量:', allStatsData.value.length)
  console.log('筛选后课程数量:', statsData.value.length)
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

const userOptions = [
  { label: '个人信息', key: 'profile' },
  { type: 'divider', key: 'divider1' },
  { label: '退出登录', key: 'logout' }
]

// ========== 数据获取 ==========
const fetchData = async () => {
  loading.value = true
  try {
    const result = await axios.get("http://localhost:8080/releaseLesson")
    const apiData = result.data.data || []
    
    allStatsData.value = apiData.map(item => ({
      name: item.courseName,
      id: item.courseId,
      credit: item.credit,
      classHour: item.classHour,
      teacherName: item.teacherName,
      teacherId: item.teacherId,
      chapters: (item.chapters || []).map(ch => ({
        id: ch.id,
        chapterName: ch.chapterName,
        sections: (ch.sections || []).map(s => ({
          id: s.id,
          sectionName: s.chapterName
        }))
      })),
      icon: PeopleOutline,
      iconColor: '#18a058'
    }))
    
    // 筛选课程
    filterStatsDataByTeacher()
    
  } catch (error) {
    console.error('获取数据失败:', error)
  } finally {
    loading.value = false
  }
}

// ========== 用户信息 ==========
const getUserInfo = () => {
  const userStr = localStorage.getItem('userInfo')
  if (userStr) {
    userInfo.value = JSON.parse(userStr)
    console.log('当前用户信息:', userInfo.value)
    
    // 获取用户信息后，重新筛选课程（如果数据已加载）
    if (allStatsData.value.length) {
      filterStatsDataByTeacher()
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

// ========== 搜索 ==========
const searchData = () => {
  const content = inputContent.value?.trim()
  if (!content) {
    statsData.value = [...allStatsData.value]
    return
  }
  statsData.value = allStatsData.value.filter(stat => 
    stat.id?.toString() === content
  )
}

const handleSearch = () => {
  searchData()
}

// ========== 其他方法 ==========
const toggleCollapse = () => {
  collapsed.value = !collapsed.value
}

const handleMenuClick = (key) => {
  activeMenu.value = key
  console.log('菜单点击:', key)
}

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

// ========== 生命周期 ==========
onMounted(async () => {
  // 先获取用户信息
  await getUserInfo()
  // 再获取课程数据（内部会调用筛选）
  await fetchData()
})
</script>

<style scoped>
/* 弹窗内样式 */
.chapters-section {
  margin-top: 8px;
  max-height: 400px;
  overflow-y: auto;
}

.chapter-card {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 16px;
  border: 1px solid #e5e9f0;
}

.chapter-header {
  display: flex;
  gap: 12px;
  align-items: center;
  margin-bottom: 8px;
}

.chapter-id-info {
  font-size: 11px;
  color: #999;
  margin-bottom: 12px;
  padding-left: 4px;
}

.sections-list {
  margin-left: 20px;
  margin-bottom: 16px;
}

.section-item {
  display: flex;
  align-items: center;
  padding: 8px 12px;
  background: white;
  border-radius: 8px;
  margin-bottom: 8px;
  border: 1px solid #e5e9f0;
}

.section-name {
  flex: 1;
  font-size: 14px;
  color: #333;
}

.section-id {
  font-size: 11px;
  color: #bbb;
  margin-right: 12px;
}

.empty-sections {
  padding: 12px;
  color: #999;
  text-align: center;
  font-size: 13px;
}

.add-section-area {
  display: flex;
  gap: 12px;
  margin-left: 20px;
  margin-top: 12px;
}

.empty-chapters {
  text-align: center;
  padding: 32px;
  color: #999;
  background: #fafafa;
  border-radius: 8px;
  margin-bottom: 16px;
}

.add-chapter-btn {
  margin-top: 8px;
}

/* 原有样式保持 */
.section-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 0 8px 24px;
  border-bottom: 1px solid #f0f0f0;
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

.stat-icon {
  opacity: 0.6;
  transition: opacity 0.3s;
  font-size: 24px;
  color: #18a058;
}

.stat-card:hover .stat-icon {
  opacity: 1;
}

.stat-text {
  font-size: 20px;
  padding-left: 10px;
  width: 200px;
}

.stat-text-right {
  text-align: right;
  flex: 1;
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