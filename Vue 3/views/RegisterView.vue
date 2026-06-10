<template>
  <div class="register-container">
    <div class="register-card">
      <div class="register-header">
        <div class="logo">
          <n-icon :size="48" class="logo-icon">
            <SchoolOutline />
          </n-icon>
        </div>
        <h1 class="title">在线课程管理系统</h1>
        <p class="subtitle">创建新账号，开始学习之旅</p>
      </div>

      <n-form
        ref="formRef"
        :model="formData"
        :rules="rules"
        label-placement="top"
        size="large"
        class="register-form"
      >
        <!-- 第一行：用户名 + 真实姓名 -->
        <n-grid :cols="2" :x-gap="16">
          <n-gi>
            <n-form-item path="username" label="用户名">
              <n-input
                v-model:value="formData.username"
                placeholder="请输入用户名"
                clearable
              >
                <template #prefix>
                  <n-icon><PersonOutline /></n-icon>
                </template>
              </n-input>
            </n-form-item>
          </n-gi>
          <n-gi>
            <n-form-item path="realName" label="真实姓名">
              <n-input
                v-model:value="formData.realName"
                placeholder="请输入真实姓名"
                clearable
              >
                <template #prefix>
                  <n-icon><PersonOutline /></n-icon>
                </template>
              </n-input>
            </n-form-item>
          </n-gi>
        </n-grid>

        <!-- 第二行：密码 + 确认密码 -->
        <n-grid :cols="2" :x-gap="16">
          <n-gi>
            <n-form-item path="password" label="密码">
              <n-input
                v-model:value="formData.password"
                type="password"
                placeholder="请输入密码"
                show-password-on="click"
                clearable
              >
                <template #prefix>
                  <n-icon><LockClosedOutline /></n-icon>
                </template>
              </n-input>
            </n-form-item>
          </n-gi>
          <n-gi>
            <n-form-item path="confirmPassword" label="确认密码">
              <n-input
                v-model:value="formData.confirmPassword"
                type="password"
                placeholder="请再次输入密码"
                show-password-on="click"
                clearable
              >
                <template #prefix>
                  <n-icon><LockClosedOutline /></n-icon>
                </template>
              </n-input>
            </n-form-item>
          </n-gi>
        </n-grid>

        <!-- 第三行：学工号 + 角色 -->
        <n-grid :cols="2" :x-gap="16">
          <n-gi>
            <n-form-item path="schoolNumber" label="学工号">
              <n-input
                v-model:value="formData.schoolNumber"
                placeholder="请输入学号或工号"
                clearable
              >
                <template #prefix>
                  <n-icon><CardOutline /></n-icon>
                </template>
              </n-input>
            </n-form-item>
          </n-gi>
          <n-gi>
            <n-form-item path="roleType" label="角色">
              <n-select
                v-model:value="formData.roleType"
                placeholder="请选择角色"
                :options="roleOptions"
              />
            </n-form-item>
          </n-gi>
        </n-grid>

        <!-- 第四行：手机号 + 邮箱 -->
        <n-grid :cols="2" :x-gap="16">
          <n-gi>
            <n-form-item path="phone" label="手机号">
              <n-input
                v-model:value="formData.phone"
                placeholder="请输入手机号"
                clearable
              >
                <template #prefix>
                  <n-icon><CallOutline /></n-icon>
                </template>
              </n-input>
            </n-form-item>
          </n-gi>
          <n-gi>
            <n-form-item path="email" label="邮箱">
              <n-input
                v-model:value="formData.email"
                placeholder="请输入邮箱"
                clearable
              >
                <template #prefix>
                  <n-icon><MailOutline /></n-icon>
                </template>
              </n-input>
            </n-form-item>
          </n-gi>
        </n-grid>

        <!-- 第五行：院系 - 改为下拉框 -->
        <n-form-item path="deptId" label="院系">
          <n-select
            v-model:value="formData.deptId"
            placeholder="请选择院系"
            :options="deptOptions"
            clearable
            filterable
          >
            <template #prefix>
              <n-icon><BusinessOutline /></n-icon>
            </template>
          </n-select>
        </n-form-item>

        <!-- 注册按钮 -->
        <n-form-item>
          <n-button
            type="primary"
            size="large"
            block
            :loading="loading"
            @click="handleRegister"
          >
            注册
          </n-button>
        </n-form-item>

        <!-- 返回登录链接 -->
        <div class="register-footer">
          <span class="login-text">
            已有账号？
            <a @click="goToLogin" class="login-link">立即登录</a>
          </span>
          <div class="copyright">© 2024 在线课程管理系统</div>
        </div>
      </n-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useMessage } from 'naive-ui'
import { 
  SchoolOutline, 
  PersonOutline, 
  LockClosedOutline,
  CardOutline,
  CallOutline,
  MailOutline,
  BusinessOutline
} from '@vicons/ionicons5'
import api from '@/utils/api'

const router = useRouter()
const message = useMessage()
const formRef = ref(null)
const loading = ref(false)

// 院系列表
const deptOptions = ref([])

// 表单数据
const formData = reactive({
  username: '',
  realName: '',
  password: '',
  confirmPassword: '',
  schoolNumber: '',
  roleType: null,
  phone: '',
  email: '',
  deptId: null  // 存储院系ID
})

// 角色选项
const roleOptions = [
  { label: '学生', value: 1 },
  { label: '教师', value: 2 },
  { label: '管理员', value: 3 }
]

// 验证规则
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度在 2-20 个字符', trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '真实姓名长度在 2-20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6-20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (rule, value) => {
        if (value !== formData.password) {
          return new Error('两次输入的密码不一致')
        }
        return true
      },
      trigger: 'blur'
    }
  ],
  schoolNumber: [
    { required: true, message: '请输入学号或工号', trigger: 'blur' },
    { min: 5, max: 20, message: '学工号长度在 5-20 个字符', trigger: 'blur' }
  ],
 
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  
}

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
    //   // 使用静态数据作为后备
    //   setStaticDeptOptions()
    // }
  } catch (error) {
    console.error('获取院系列表失败:', error)
    // 使用静态数据作为后备
    //setStaticDeptOptions()
  }
}

// 静态院系数据（后备方案）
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

// 注册
const handleRegister = async () => {
  try {
    // 表单验证
    await formRef.value?.validate()
    
    loading.value = true
    
    const response = await api.post('http://localhost:8080/register', {
      username: formData.username,
      password: formData.password,
      realName: formData.realName,
      schoolNumber: formData.schoolNumber,
      roleType: formData.roleType,
      phone: formData.phone,
      email: formData.email,
      deptId: formData.deptId  // 发送院系ID
    })
    
    if (response.data.code === 200) {
      message.success('注册成功，请登录')
      setTimeout(() => {
        router.push('/login')
      }, 1500)
    } else {
      message.error(response.data.message || '注册失败')
    }
  } catch (error) {
    if (error.errors) {
      console.error('表单验证失败:', error.errors)
    } else if (error.response?.data?.message) {
      message.error(error.response.data.message)
    } else {
      message.error('网络错误，请稍后重试')
      console.error('注册错误:', error)
    }
  } finally {
    loading.value = false
  }
}

// 跳转到登录页面
const goToLogin = () => {
  router.push('/login')
}

// 组件挂载时获取院系列表
onMounted(() => {
  fetchDeptList()
})
</script>

<style scoped>
.register-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 40px 20px;
}

.register-card {
  width: 800px;
  max-width: 100%;
  background: white;
  border-radius: 32px;
  padding: 48px 40px;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
}

.register-header {
  text-align: center;
  margin-bottom: 36px;
}

.logo {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 24px;
  margin-bottom: 20px;
}

.logo-icon {
  color: white;
}

.title {
  font-size: 24px;
  font-weight: 700;
  color: #1a1a2e;
  margin: 0 0 8px 0;
}

.subtitle {
  font-size: 14px;
  color: #666;
  margin: 0;
}

.register-form {
  margin-top: 8px;
}

.register-footer {
  text-align: center;
  margin-top: 32px;
}

.login-text {
  font-size: 14px;
  color: #666;
  display: block;
  margin-bottom: 16px;
}

.login-link {
  color: #667eea;
  cursor: pointer;
  text-decoration: none;
  margin-left: 4px;
}

.login-link:hover {
  text-decoration: underline;
}

.copyright {
  font-size: 12px;
  color: #999;
}

/* 表单项间距 */
:deep(.n-form-item) {
  margin-bottom: 20px;
}
</style>