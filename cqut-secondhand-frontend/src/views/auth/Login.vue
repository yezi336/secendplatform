<!-- 登录页（支持 redirect 回跳） -->
<template>
  <div class="login-container">
    <!-- 校园背景 -->
    <div class="campus-background">
      <div class="campus-overlay">
        <div class="campus-info">
          <h1 class="campus-title">重庆理工大学</h1>
          <p class="campus-subtitle">二手交易平台</p>
          <p class="campus-description">让闲置物品找到新主人</p>
        </div>
      </div>
    </div>

    <!-- 登录表单 -->
    <div class="login-form-container">
      <div class="login-card">
        <div class="login-header">
          <h2 class="login-title">用户登录</h2>
          <p class="login-subtitle">欢迎回来，请登录您的账户</p>
        </div>

        <el-form
          ref="loginFormRef"
          :model="loginForm"
          :rules="loginRules"
          class="login-form"
          @keyup.enter="handleLogin"
        >
          <el-form-item prop="username">
            <el-input
              v-model="loginForm.username"
              placeholder="请输入学号或手机号"
              size="large"
              :prefix-icon="User"
            />
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入密码"
              size="large"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>

          <el-form-item prop="remember">
            <el-checkbox v-model="loginForm.remember">
              记住密码
            </el-checkbox>
            <el-link class="forgot-password" type="primary" :underline="false" @click.prevent="handleForgotPassword">
              忘记密码？
            </el-link>
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              size="large"
              :loading="loading"
              @click="handleLogin"
              class="login-btn"
            >
              登录
            </el-button>
          </el-form-item>

          <div class="login-footer">
            <span>还没有账户？</span>
            <router-link to="/register" class="link-register">立即注册</router-link>
          </div>
        </el-form>
      </div>
    </div>

    <!-- 忘记密码弹窗 -->
    <el-dialog
      v-model="forgotPasswordVisible"
      title="忘记密码"
      width="420px"
      :close-on-click-modal="false"
      @close="resetForgotForm"
    >
      <el-form ref="forgotFormRef" :model="forgotForm" :rules="forgotRules" label-width="90px">
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="forgotForm.phone" placeholder="请输入注册时使用的手机号" maxlength="11" />
        </el-form-item>
        <el-form-item label="验证码" prop="code">
          <div class="code-row">
            <el-input v-model="forgotForm.code" placeholder="请输入验证码" maxlength="6" />
            <el-button
              type="primary"
              :disabled="codeCountdown > 0"
              @click="sendCode"
            >
              {{ codeCountdown > 0 ? `${codeCountdown}秒后重发` : '获取验证码' }}
            </el-button>
          </div>
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="forgotForm.newPassword" type="password" placeholder="6-20位，含字母和数字" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="forgotForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="forgotPasswordVisible = false">取消</el-button>
        <el-button type="primary" :loading="forgotSubmitting" @click="submitForgotPassword">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import authApi from '@/api/auth'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loginFormRef = ref()
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: '',
  remember: false
})

const loginRules = {
  username: [
    { required: true, message: '请输入学号或手机号', trigger: 'blur' },
    { pattern: /^\d{11}$/, message: '请输入11位学号或手机号', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20个字符', trigger: 'blur' }
  ]
}

// 页面加载时检查记住的密码
onMounted(() => {
  const savedUsername = localStorage.getItem('savedUsername')
  const savedPassword = localStorage.getItem('savedPassword')
  
  if (savedUsername) {
    loginForm.username = savedUsername
    loginForm.remember = true
  }
  if (savedPassword && loginForm.remember) {
    loginForm.password = savedPassword
  }
})

const handleLogin = async () => {
  if (!loginFormRef.value) return
  
  try {
    await loginFormRef.value.validate()
    loading.value = true
    
    // 调用登录接口
    const loginRes = await userStore.login({
      username: loginForm.username,
      password: loginForm.password
    })
    
    // 记住密码
    if (loginForm.remember) {
      localStorage.setItem('savedUsername', loginForm.username)
      localStorage.setItem('savedPassword', loginForm.password)
    } else {
      localStorage.removeItem('savedUsername')
      localStorage.removeItem('savedPassword')
    }
    
    ElMessage.success('登录成功')
    
    // 跳转到目标页面或首页
    let redirect = route.query.redirect || '/'
    if (!route.query.redirect && Number(loginRes?.userType) === 9) {
      redirect = '/admin/dashboard'
    }
    router.push(redirect)
    
  } catch (error) {
    console.error('登录失败:', error)
    // 错误信息已经在拦截器中处理
  } finally {
    loading.value = false
  }
}

const handleForgotPassword = () => {
  forgotPasswordVisible.value = true
}

// 忘记密码弹窗
const forgotPasswordVisible = ref(false)
const forgotFormRef = ref()
const forgotSubmitting = ref(false)
const codeCountdown = ref(0)
let codeTimer = null

const forgotForm = reactive({
  phone: '',
  code: '',
  newPassword: '',
  confirmPassword: ''
})

const validateNewPassword = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请输入新密码'))
  } else if (value.length < 6 || value.length > 20) {
    callback(new Error('密码长度为6-20个字符'))
  } else if (!/^(?=.*[a-zA-Z])(?=.*\d).{6,20}$/.test(value)) {
    callback(new Error('密码必须包含字母和数字'))
  } else {
    callback()
  }
}
const validateConfirm = (rule, value, callback) => {
  if (!value) callback(new Error('请再次输入新密码'))
  else if (value !== forgotForm.newPassword) callback(new Error('两次密码不一致'))
  else callback()
}

const forgotRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { min: 6, max: 6, message: '验证码为6位', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, validator: validateNewPassword, trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, validator: validateConfirm, trigger: 'blur' }
  ]
}

function resetForgotForm() {
  forgotForm.phone = ''
  forgotForm.code = ''
  forgotForm.newPassword = ''
  forgotForm.confirmPassword = ''
  forgotFormRef.value?.resetFields()
  if (codeTimer) {
    clearInterval(codeTimer)
    codeTimer = null
  }
  codeCountdown.value = 0
}

async function sendCode() {
  if (!/^1[3-9]\d{9}$/.test(forgotForm.phone)) {
    ElMessage.warning('请先输入正确的手机号')
    return
  }
  try {
    await authApi.sendResetCode(forgotForm.phone)
    ElMessage.success('验证码已发送，请查收')
    codeCountdown.value = 60
    codeTimer = setInterval(() => {
      codeCountdown.value--
      if (codeCountdown.value <= 0 && codeTimer) {
        clearInterval(codeTimer)
        codeTimer = null
      }
    }, 1000)
  } catch (e) {
    console.error(e)
  }
}

async function submitForgotPassword() {
  await forgotFormRef.value?.validate()
  forgotSubmitting.value = true
  try {
    await authApi.resetPasswordByPhone(forgotForm.phone, forgotForm.code, forgotForm.newPassword)
    ElMessage.success('密码已重置，请使用新密码登录')
    forgotPasswordVisible.value = false
    resetForgotForm()
  } catch (e) {
    console.error(e)
  } finally {
    forgotSubmitting.value = false
  }
}
</script>

<style scoped lang="scss">
.login-container {
  display: flex;
  height: 100vh;
  overflow: hidden;
  background: #f7f8fa;
}

.campus-background {
  flex: 1;
  background: linear-gradient(135deg, #fff4ea 0%, #ffe7d1 55%, #ffd4b0 100%);
  position: relative;
  
  .campus-overlay {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: linear-gradient(135deg, rgba(255, 122, 24, 0.85) 0%, rgba(255, 170, 96, 0.78) 100%);
    display: flex;
    align-items: center;
    justify-content: center;
  }
  
  .campus-info {
    text-align: center;
    color: white;
    padding: 0 20px;
    
    .campus-title {
      font-size: 48px;
      font-weight: bold;
      margin-bottom: 10px;
      text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.3);
    }
    
    .campus-subtitle {
      font-size: 32px;
      margin-bottom: 20px;
      opacity: 0.9;
    }
    
    .campus-description {
      font-size: 18px;
      opacity: 0.8;
      max-width: 500px;
      line-height: 1.6;
    }
  }
}

.login-form-container {
  width: 450px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f7f8fa;
  padding: 40px;
}

.login-card {
  width: 100%;
  background: #fff;
  border: 1px solid #f0d8c6;
  border-radius: 14px;
  padding: 28px 24px;
  box-shadow: 0 10px 30px rgba(32, 42, 61, 0.08);
  
  .login-header {
    text-align: center;
    margin-bottom: 40px;
    
    .login-title {
      font-size: 28px;
      color: #333;
      margin-bottom: 10px;
    }
    
    .login-subtitle {
      color: #666;
      font-size: 14px;
    }
  }
}

.login-form {
  .el-form-item {
    margin-bottom: 24px;
    
    :deep(.el-input__wrapper) {
      height: 48px;
      border-radius: 8px;
    }
    
    :deep(.el-checkbox) {
      margin-right: auto;
    }
    
    .forgot-password {
      float: right;
    }
  }
  
  .login-btn {
    width: 100%;
    height: 48px;
    font-size: 16px;
    border-radius: 999px;
    margin-top: 10px;
    border: none;
    background: linear-gradient(135deg, #ff7a18, #ff9647);
  }
}

.login-footer {
  text-align: center;
  margin-top: 24px;
  color: #666;
  font-size: 14px;

  .link-register {
    margin-left: 5px;
    color: var(--el-color-primary);
    text-decoration: none;
  }
  .link-register:hover {
    color: var(--el-color-primary-light-3);
  }
}

.code-row {
  display: flex;
  gap: 8px;
  width: 100%;
  .el-input { flex: 1; }
}

:deep(.el-dialog) {
  border-radius: 12px;
  border: 1px solid #f0d8c6;
}

@media (max-width: 992px) {
  .campus-background {
    display: none;
  }
  
  .login-form-container {
    width: 100%;
  }
}

@media (max-width: 768px) {
  .login-form-container {
    padding: 20px;
  }
}
</style>
