<!-- 注册页 -->
<template>
  <div class="register-container">
    <div class="register-card">
      <div class="register-header">
        <h2 class="register-title">创建新账户</h2>
        <p class="register-subtitle">注册成为重庆理工大学二手交易平台用户</p>
      </div>

      <el-form
        ref="registerFormRef"
        :model="registerForm"
        :rules="registerRules"
        class="register-form"
        label-width="100px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="registerForm.username"
            placeholder="请输入用户名（3-50个字符）"
            size="large"
          />
        </el-form-item>

        <el-form-item label="学号/工号" prop="studentId">
          <el-input
            v-model="registerForm.studentId"
            placeholder="请输入学号/工号"
            size="large"
          />
        </el-form-item>

        <el-form-item label="密码" prop="password">
          <el-input
            v-model="registerForm.password"
            type="password"
            placeholder="请输入密码（6-20个字符）"
            size="large"
            show-password
          />
        </el-form-item>

        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="registerForm.confirmPassword"
            type="password"
            placeholder="请再次输入密码"
            size="large"
            show-password
          />
        </el-form-item>

        <el-form-item label="真实姓名" prop="realName">
          <el-input
            v-model="registerForm.realName"
            placeholder="请输入真实姓名"
            size="large"
          />
        </el-form-item>

        <el-form-item label="邮箱" prop="email">
          <el-input
            v-model="registerForm.email"
            placeholder="请输入邮箱"
            size="large"
          />
        </el-form-item>

        <el-form-item label="手机号" prop="phone">
          <el-input
            v-model="registerForm.phone"
            placeholder="请输入手机号"
            size="large"
          />
        </el-form-item>

        <el-form-item label="学院" prop="college">
          <el-select
            v-model="registerForm.college"
            placeholder="请选择学院"
            size="large"
            style="width: 100%"
          >
            <el-option
              v-for="college in colleges"
              :key="college.value"
              :label="college.label"
              :value="college.value"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="年级" prop="grade">
          <el-select
            v-model="registerForm.grade"
            placeholder="请选择年级"
            size="large"
            style="width: 100%"
          >
            <el-option
              v-for="grade in grades"
              :key="grade.value"
              :label="grade.label"
              :value="grade.value"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="用户类型" prop="userType">
          <el-radio-group v-model="registerForm.userType">
            <el-radio :label="1">学生</el-radio>
            <el-radio :label="2">教师</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item prop="agree">
          <el-checkbox v-model="registerForm.agree">
            我已阅读并同意
            <el-link type="primary" :underline="false" @click.stop.prevent="showAgreement">《用户协议》</el-link>
            和
            <el-link type="primary" :underline="false" @click.stop.prevent="showPrivacy">《隐私政策》</el-link>
          </el-checkbox>
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            size="large"
            :loading="loading"
            @click="handleRegister"
            class="register-btn"
          >
            立即注册
          </el-button>
        </el-form-item>

        <div class="register-footer">
          <span>已有账户？</span>
          <el-link type="primary" @click="goToLogin">立即登录</el-link>
        </div>
      </el-form>
    </div>
  </div>

  <el-dialog v-model="agreementVisible" title="用户协议" width="600px">
    <p>欢迎使用重庆理工大学二手交易平台。注册并使用本平台，即表示你同意遵守平台规则。</p>
    <p>1. 仅可发布合法合规的二手交易信息，不得发布违法、虚假、诈骗内容。</p>
    <p>2. 用户需对自己发布的信息真实性负责，交易风险由交易双方自行承担。</p>
    <p>3. 禁止恶意骚扰、刷屏、冒充他人等行为，平台有权对违规账号进行限制处理。</p>
    <p>4. 平台保留在法律允许范围内对规则进行更新与解释的权利。</p>
    <template #footer>
      <el-button type="primary" @click="agreementVisible = false">我已知晓</el-button>
    </template>
  </el-dialog>

  <el-dialog v-model="privacyVisible" title="隐私政策" width="600px">
    <p>平台会在提供服务所必需的范围内收集并使用你的信息，包括用户名、联系方式等。</p>
    <p>1. 你的账号信息仅用于身份识别、交易沟通与平台功能实现。</p>
    <p>2. 未经授权，平台不会向无关第三方披露你的个人信息（法律法规另有规定除外）。</p>
    <p>3. 你可以在个人中心修改部分个人资料。</p>
    <p>4. 如对隐私处理有疑问，可联系平台管理员进行反馈。</p>
    <template #footer>
      <el-button type="primary" @click="privacyVisible = false">我已知晓</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import authApi from '@/api/auth'

const router = useRouter()
const registerFormRef = ref()
const loading = ref(false)
const agreementVisible = ref(false)
const privacyVisible = ref(false)

const registerForm = reactive({
  username: '',
  studentId: '',
  password: '',
  confirmPassword: '',
  realName: '',
  email: '',
  phone: '',
  college: '',
  grade: '',
  userType: 1,
  agree: false
})

// 学院和年级选项
const colleges = [
  { value: '机械工程学院', label: '机械工程学院' },
  { value: '电气与电子工程学院', label: '电气与电子工程学院' },
  { value: '计算机科学与工程学院', label: '计算机科学与工程学院' },
  { value: '管理学院', label: '管理学院' },
  { value: '材料科学与工程学院', label: '材料科学与工程学院' },
  { value: '化学化工学院', label: '化学化工学院' },
  { value: '理学院', label: '理学院' },
  { value: '外国语学院', label: '外国语学院' },
  { value: '马克思主义学院', label: '马克思主义学院' },
  { value: '体育教学部', label: '体育教学部' }
]

const grades = [
  { value: '2024级', label: '2024级' },
  { value: '2023级', label: '2023级' },
  { value: '2022级', label: '2022级' },
  { value: '2021级', label: '2021级' },
  { value: '2020级', label: '2020级' },
  { value: '研究生', label: '研究生' },
  { value: '博士生', label: '博士生' },
  { value: '教师', label: '教师' }
]

// 验证规则
const validatePassword = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请输入密码'))
  } else if (value.length < 6 || value.length > 20) {
    callback(new Error('密码长度必须在6-20个字符之间'))
  } else if (!/^(?=.*[a-zA-Z])(?=.*\d).{6,20}$/.test(value)) {
    callback(new Error('密码必须包含字母和数字'))
  } else {
    callback()
  }
}

const validateConfirmPassword = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请再次输入密码'))
  } else if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const validateStudentId = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请输入学号/工号'))
  } else if (!/^\d{10,12}$/.test(value)) {
    callback(new Error('学号格式不正确，应为10-12位数字'))
  } else {
    callback()
  }
}

const validatePhone = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请输入手机号'))
  } else if (!/^1[3-9]\d{9}$/.test(value)) {
    callback(new Error('手机号格式不正确'))
  } else {
    callback()
  }
}

const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 50, message: '用户名长度为3-50个字符', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]{3,50}$/, message: '用户名只能包含字母、数字和下划线', trigger: 'blur' }
  ],
  studentId: [
    { required: true, validator: validateStudentId, trigger: 'blur' }
  ],
  password: [
    { required: true, validator: validatePassword, trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, validator: validateConfirmPassword, trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' },
    { min: 2, max: 10, message: '姓名长度为2-10个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ],
  phone: [
    { required: true, validator: validatePhone, trigger: 'blur' }
  ],
  college: [
    { required: true, message: '请选择学院', trigger: 'change' }
  ],
  grade: [
    { required: true, message: '请选择年级', trigger: 'change' }
  ],
  agree: [
    { required: true, message: '请同意用户协议和隐私政策', trigger: 'change' }
  ]
}

const handleRegister = async () => {
  if (!registerFormRef.value) return
  
  try {
    await registerFormRef.value.validate()
    loading.value = true
    
    await authApi.register(registerForm)
    
    ElMessage.success('注册成功！请登录')
    router.push('/login')
    
  } catch (error) {
    console.error('注册失败:', error)
    // 错误信息已经在拦截器中处理
  } finally {
    loading.value = false
  }
}

const goToLogin = () => {
  router.push('/login')
}

const showAgreement = () => {
  agreementVisible.value = true
}

const showPrivacy = () => {
  privacyVisible.value = true
}
</script>

<style scoped lang="scss">
.register-container {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #fff5eb 0%, #ffe9d6 100%);
  padding: 20px;
}

.register-card {
  width: 800px;
  background: white;
  border-radius: 14px;
  padding: 40px;
  border: 1px solid #f0d8c6;
  box-shadow: 0 12px 36px rgba(22, 32, 52, 0.08);
}

.register-header {
  text-align: center;
  margin-bottom: 40px;
  
  .register-title {
    font-size: 28px;
    color: #333;
    margin-bottom: 10px;
  }
  
  .register-subtitle {
    color: #666;
    font-size: 14px;
  }
}

.register-form {
  .el-form-item {
    margin-bottom: 24px;
    
    :deep(.el-form-item__label) {
      font-weight: 500;
    }
    
    :deep(.el-input__wrapper),
    :deep(.el-select__wrapper) {
      height: 48px;
      border-radius: 8px;
    }
  }
  
  .register-btn {
    width: 100%;
    height: 48px;
    font-size: 16px;
    border-radius: 999px;
    margin-top: 10px;
    border: none;
    background: linear-gradient(135deg, #ff7a18, #ff9647);
  }
}

.register-footer {
  text-align: center;
  margin-top: 24px;
  color: #666;
  font-size: 14px;
  
  .el-link {
    margin-left: 5px;
  }
}

@media (max-width: 992px) {
  .register-card {
    width: 100%;
    max-width: 600px;
  }
}

@media (max-width: 768px) {
  .register-card {
    padding: 20px;
  }
  
  .register-form {
    :deep(.el-form-item__label) {
      display: block;
      text-align: left;
    }
  }
}
</style>
