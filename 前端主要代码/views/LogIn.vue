
<template>
  <div class="login-container">
    <div class="login-card">
      <div class="login-header">
        <div class="logo">
          <n-icon :size="48" class="logo-icon">
            <SchoolOutline />
          </n-icon>
        </div>
        <h1 class="title">在线课程管理系统</h1>
        <p class="subtitle">欢迎回来，请登录您的账号</p>
      </div>

      <n-form
        ref="formRef"
        :model="formData"
        :rules="rules"
        label-placement="top"
        size="large"
        class="login-form"
      >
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

        <n-form-item path="password" label="密码">
          <n-input
            v-model:value="formData.password"
            type="password"
            placeholder="请输入密码"
            show-password-on="click"
            clearable
            @keyup.enter="handleLogin"
          >
            <template #prefix>
              <n-icon><LockClosedOutline /></n-icon>
            </template>
          </n-input>
        </n-form-item>

        <n-form-item>
          <n-button
            type="primary"
            size="large"
            block
            :loading="loading"
            @click="handleLogin"
          >
            登录
          </n-button>
        </n-form-item>

        <!-- 添加注册链接 -->
        <div class="login-footer">
          <span class="register-text">
            还没有账号？
            <a @click="goToRegister" class="register-link">立即注册</a>
          </span>
          <div class="copyright">© 2024 在线课程管理系统</div>
        </div>
      </n-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useMessage } from 'naive-ui'
import { SchoolOutline, PersonOutline, LockClosedOutline } from '@vicons/ionicons5'
import api from '@/utils/api'

const router = useRouter()
const message = useMessage()
const formRef = ref(null)
const loading = ref(false)

const formData = reactive({
  username: '',
  password: ''
})

// 验证规则
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度在 2-20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 4, max: 20, message: '密码长度在 4-20 个字符', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  try {
    await formRef.value?.validate()
    
    loading.value = true
    
    const response = await api.post('http://localhost:8080/login', {
      username: formData.username,
      password: formData.password
    })
    
    if (response.data.code === 200) {
      message.success('登录成功')
      localStorage.setItem('token', response.data.data.token)
      localStorage.setItem('userInfo', JSON.stringify(response.data.data.user))
      const userInfo = ref(null)
      const userStr = localStorage.getItem('userInfo')
      if (userStr) {
        userInfo.value = JSON.parse(userStr)
      }
      if(userInfo.value.roleType=="1"){
        setTimeout(() => {
        router.push('/studentUI')
      }, 1000)
      }
      else if(userInfo.value.roleType=="2" || userInfo.value.roleType=="3"){
        setTimeout(() => {
        router.push('/naive')
      }, 1000)
      }
    } else {
      message.error(response.data.message || '登录失败')
    }
  } catch (error) {
    if (error.errors) {
      console.error('表单验证失败:', error.errors)
    } else {
      message.error('网络错误，请稍后重试')
      console.error('登录错误:', error)
    }
  } finally {
    loading.value = false
  }
}

// 跳转到注册页面
const goToRegister = () => {
  router.push('/register')
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-card {
  width: 420px;
  max-width: 90%;
  background: white;
  border-radius: 32px;
  padding: 48px 40px;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
}

.login-header {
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

.login-form {
  margin-top: 8px;
}

.login-btn {
  margin-top: 8px;
}

.login-footer {
  text-align: center;
  margin-top: 32px;
}

.register-text {
  font-size: 14px;
  color: #666;
  display: block;
  margin-bottom: 16px;
}

.register-link {
  color: #667eea;
  cursor: pointer;
  text-decoration: none;
  margin-left: 4px;
}

.register-link:hover {
  text-decoration: underline;
}

.copyright {
  font-size: 12px;
  color: #999;
}
</style>