<template>
  <div class="register-container gradient-bg">
    <!-- 背景装饰元素 -->
    <div class="background-decoration">
      <div class="circle circle-1"></div>
      <div class="circle circle-2"></div>
      <div class="circle circle-3"></div>
    </div>
    
    <!-- 注册卡片 -->
    <div class="register-card fade-in-up">
      <!-- 顶部标题区域 -->
      <div class="register-header">
        <div class="logo">
          <el-icon size="40" color="#67c23a">
            <UserFilled />
          </el-icon>
          <h1>用户注册</h1>
        </div>
        <p class="welcome-text">创建新账户，开启您的旅程</p>
      </div>
      
      <!-- 注册表单 -->
      <el-form 
        ref="registerFormRef" 
        :model="registerForm" 
        :rules="registerRules" 
        class="register-form"
        @keyup.enter="handleRegister"
      >
        <!-- 用户名输入 -->
        <el-form-item prop="username">
          <label class="form-label">用户名</label>
          <el-input
            v-model="registerForm.username"
            placeholder="请输入用户名（3-20个字符）"
            size="large"
            :prefix-icon="User"
            clearable
            @blur="checkUsernameAvailability"
          />
          <div v-if="usernameStatus" class="status-text" :class="usernameStatus">
            <el-icon v-if="usernameStatus === 'available'"><CircleCheck /></el-icon>
            <el-icon v-if="usernameStatus === 'taken'"><CircleClose /></el-icon>
            {{ usernameStatus === 'available' ? '用户名可用' : '用户名已存在' }}
          </div>
        </el-form-item>
        
        <!-- 邮箱输入 -->
        <el-form-item prop="email">
          <label class="form-label">邮箱地址</label>
          <el-input
            v-model="registerForm.email"
            placeholder="请输入邮箱地址"
            size="large"
            :prefix-icon="Message"
            clearable
            @blur="checkEmailAvailability"
          />
          <div v-if="emailStatus" class="status-text" :class="emailStatus">
            <el-icon v-if="emailStatus === 'available'"><CircleCheck /></el-icon>
            <el-icon v-if="emailStatus === 'taken'"><CircleClose /></el-icon>
            {{ emailStatus === 'available' ? '邮箱可用' : '邮箱已被注册' }}
          </div>
        </el-form-item>
        
        <!-- 密码输入 -->
        <el-form-item prop="password">
          <label class="form-label">密码</label>
          <el-input
            v-model="registerForm.password"
            type="password"
            placeholder="请输入密码（6-20个字符）"
            size="large"
            :prefix-icon="Lock"
            show-password
            clearable
            @input="updatePasswordStrength"
          />
          <div class="password-strength">
            <div class="strength-bar" :class="passwordStrength">
              <div class="strength-fill" :style="{ width: strengthWidth + '%' }"></div>
            </div>
            <span class="strength-text">{{ strengthText }}</span>
          </div>
        </el-form-item>
        
        <!-- 确认密码 -->
        <el-form-item prop="confirmPassword">
          <label class="form-label">确认密码</label>
          <el-input
            v-model="registerForm.confirmPassword"
            type="password"
            placeholder="请再次输入密码"
            size="large"
            :prefix-icon="Lock"
            show-password
            clearable
          />
        </el-form-item>
        
        <!-- 验证码区域 -->
        <el-form-item prop="captcha">
          <label class="form-label">验证码</label>
          <div class="captcha-container">
            <el-input
              v-model="registerForm.captcha"
              placeholder="请输入验证码"
              size="large"
              :prefix-icon="Picture"
              clearable
              style="flex: 1"
            />
            <div class="captcha-image-container" @click="refreshCaptcha">
              <img 
                v-if="captchaImage" 
                :src="captchaImage" 
                alt="验证码" 
                class="captcha-image"
                :style="{ opacity: captchaLoading ? 0.5 : 1 }"
              />
              <div v-else class="captcha-placeholder">
                <el-icon><Refresh /></el-icon>
              </div>
              <div v-if="captchaLoading" class="captcha-loading">
                <el-icon class="is-loading"><Loading /></el-icon>
              </div>
            </div>
          </div>
        </el-form-item>
        
        <!-- 用户协议 -->
        <el-form-item prop="agreement">
          <el-checkbox v-model="registerForm.agreement">
            我已阅读并同意
            <el-link type="primary" @click="showAgreement">《用户协议》</el-link>
            和
            <el-link type="primary" @click="showPrivacy">《隐私政策》</el-link>
          </el-checkbox>
        </el-form-item>
        
        <!-- 注册按钮 -->
        <el-form-item>
          <el-button
            type="success"
            size="large"
            :loading="loading"
            @click="handleRegister"
            class="register-btn"
          >
            {{ loading ? '注册中...' : '立即注册' }}
          </el-button>
        </el-form-item>
        
        <!-- 登录链接 -->
        <div class="login-link">
          <span>已有账户？</span>
          <el-link type="primary" @click="$router.push('/login')">立即登录</el-link>
        </div>
      </el-form>
    </div>
    
    <!-- 底部版权信息 -->
    <div class="footer">
      <p>&copy; 2024 用户管理系统. All rights reserved.</p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  User, 
  Lock, 
  Picture, 
  Refresh, 
  Loading,
  UserFilled,
  Message,
  CircleCheck,
  CircleClose
} from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import { authApi } from '@/api/auth'

const router = useRouter()
const authStore = useAuthStore()

// 表单引用
const registerFormRef = ref()

// 响应式数据
const registerForm = reactive({
  username: '',
  email: '',
  password: '',
  confirmPassword: '',
  captcha: '',
  agreement: false
})

const loading = ref(false)
const captchaImage = ref('')
const captchaKey = ref('')
const captchaLoading = ref(false)
const usernameStatus = ref('')
const emailStatus = ref('')

// 密码强度计算
const passwordStrength = ref('weak')
const strengthWidth = computed(() => {
  switch (passwordStrength.value) {
    case 'weak': return 33
    case 'medium': return 66
    case 'strong': return 100
    default: return 0
  }
})

const strengthText = computed(() => {
  switch (passwordStrength.value) {
    case 'weak': return '密码强度：弱'
    case 'medium': return '密码强度：中'
    case 'strong': return '密码强度：强'
    default: return '请输入密码'
  }
})

// 表单验证规则
const validateConfirmPassword = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请再次输入密码'))
  } else if (value !== registerForm.password) {
    callback(new Error('两次输入密码不一致'))
  } else {
    callback()
  }
}

const validateAgreement = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请同意用户协议'))
  } else {
    callback()
  }
}

const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]+$/, message: '只能包含字母、数字和下划线', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' },
    { pattern: /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)/, message: '必须包含大小写字母和数字', trigger: 'blur' }
  ],
  confirmPassword: [
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  captcha: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { min: 4, max: 6, message: '验证码长度为 4-6 个字符', trigger: 'blur' }
  ],
  agreement: [
    { validator: validateAgreement, trigger: 'change' }
  ]
}

// 生命周期
onMounted(() => {
  refreshCaptcha()
})

// 方法
const updatePasswordStrength = () => {
  const password = registerForm.password
  if (!password) {
    passwordStrength.value = 'weak'
    return
  }
  
  let score = 0
  
  // 长度评分
  if (password.length >= 8) score += 1
  if (password.length >= 12) score += 1
  
  // 字符类型评分
  if (/[a-z]/.test(password)) score += 1
  if (/[A-Z]/.test(password)) score += 1
  if (/\d/.test(password)) score += 1
  if (/[^a-zA-Z\d]/.test(password)) score += 1
  
  if (score <= 3) passwordStrength.value = 'weak'
  else if (score <= 5) passwordStrength.value = 'medium'
  else passwordStrength.value = 'strong'
}

const checkUsernameAvailability = async () => {
  if (!registerForm.username || registerForm.username.length < 3) {
    usernameStatus.value = ''
    return
  }
  
  // 这里应该调用API检查用户名是否可用
  // 暂时模拟检查
  setTimeout(() => {
    const takenUsernames = ['admin', 'user', 'test']
    usernameStatus.value = takenUsernames.includes(registerForm.username) ? 'taken' : 'available'
  }, 500)
}

const checkEmailAvailability = async () => {
  if (!registerForm.email) {
    emailStatus.value = ''
    return
  }
  
  // 这里应该调用API检查邮箱是否可用
  // 暂时模拟检查
  setTimeout(() => {
    const takenEmails = ['admin@example.com', 'user@example.com']
    emailStatus.value = takenEmails.includes(registerForm.email) ? 'taken' : 'available'
  }, 500)
}

const handleRegister = async () => {
  if (!registerFormRef.value) return
  
  try {
    // 表单验证
    await registerFormRef.value.validate()
    
    loading.value = true
    
    // 调用注册API
    await authStore.register({
      username: registerForm.username,
      email: registerForm.email,
      password: registerForm.password,
      confirmPassword: registerForm.confirmPassword,
      captcha: registerForm.captcha.trim()
    })
    
    ElMessage.success('注册成功！请登录')
    
    // 跳转到登录页
    router.push('/login')
    
  } catch (error) {
    // 注册失败时刷新验证码
    refreshCaptcha()
    
    if (error.response && error.response.data && error.response.data.message) {
      ElMessage.error(error.response.data.message)
    } else {
      ElMessage.error('注册失败，请重试')
    }
  } finally {
    loading.value = false
  }
}

const refreshCaptcha = async () => {
  captchaLoading.value = true
  try {
    const response = await authApi.getCaptcha()
    captchaImage.value = response.captchaImage
    captchaKey.value = response.captchaKey
  } catch (error) {
    ElMessage.error('获取验证码失败')
    captchaImage.value = ''
  } finally {
    captchaLoading.value = false
  }
}

const showAgreement = () => {
  ElMessage.info('用户协议页面正在开发中...')
}

const showPrivacy = () => {
  ElMessage.info('隐私政策页面正在开发中...')
}
</script>

<style scoped>
.register-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 20px;
  position: relative;
}

.background-decoration {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  overflow: hidden;
}

.circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  animation: float 6s ease-in-out infinite;
}

.circle-1 {
  width: 200px;
  height: 200px;
  top: 10%;
  left: 10%;
  animation-delay: 0s;
}

.circle-2 {
  width: 150px;
  height: 150px;
  top: 60%;
  right: 10%;
  animation-delay: 2s;
}

.circle-3 {
  width: 100px;
  height: 100px;
  bottom: 20%;
  left: 20%;
  animation-delay: 4s;
}

@keyframes float {
  0%, 100% { transform: translateY(0px); }
  50% { transform: translateY(-20px); }
}

.register-card {
  width: 480px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  z-index: 1;
}

.register-header {
  padding: 40px 40px 20px;
  text-align: center;
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
  color: white;
}

.logo {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  margin-bottom: 10px;
}

.logo h1 {
  font-size: 28px;
  font-weight: 600;
  margin: 0;
}

.welcome-text {
  opacity: 0.9;
  font-size: 14px;
  margin: 0;
}

.register-form {
  padding: 30px 40px;
}

.form-label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
  color: #606266;
  font-size: 14px;
}

.status-text {
  font-size: 12px;
  margin-top: 5px;
  display: flex;
  align-items: center;
  gap: 5px;
}

.status-text.available {
  color: #67c23a;
}

.status-text.taken {
  color: #f56c6c;
}

.password-strength {
  margin-top: 8px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.strength-bar {
  flex: 1;
  height: 6px;
  background: #f0f0f0;
  border-radius: 3px;
  overflow: hidden;
}

.strength-fill {
  height: 100%;
  transition: all 0.3s ease;
}

.strength-bar.weak .strength-fill {
  background: #f56c6c;
}

.strength-bar.medium .strength-fill {
  background: #e6a23c;
}

.strength-bar.strong .strength-fill {
  background: #67c23a;
}

.strength-text {
  font-size: 12px;
  color: #909399;
  min-width: 80px;
}

.captcha-container {
  display: flex;
  gap: 10px;
  align-items: center;
}

.captcha-image-container {
  position: relative;
  width: 100px;
  height: 40px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.captcha-image-container:hover {
  border-color: #c0c4cc;
}

.captcha-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 3px;
}

.captcha-placeholder {
  color: #c0c4cc;
  font-size: 20px;
}

.captcha-loading {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  color: #409eff;
}

.register-btn {
  width: 100%;
  height: 45px;
  font-size: 16px;
  font-weight: 500;
}

.login-link {
  text-align: center;
  margin-top: 20px;
  color: #909399;
  font-size: 14px;
}

.login-link a {
  margin-left: 5px;
}

.footer {
  margin-top: 30px;
  text-align: center;
  color: rgba(255, 255, 255, 0.8);
  font-size: 14px;
}

/* 响应式设计 */
@media (max-width: 520px) {
  .register-card {
    width: 95%;
    margin: 0 auto;
  }
  
  .register-header,
  .register-form {
    padding: 20px;
  }
}
</style>