<template>
  <div class="login-container gradient-bg">
    <!-- 背景装饰元素 -->
    <div class="background-decoration">
      <div class="circle circle-1"></div>
      <div class="circle circle-2"></div>
      <div class="circle circle-3"></div>
    </div>
    
    <!-- 登录卡片 -->
    <div class="login-card fade-in-up">
      <!-- 顶部标题区域 -->
      <div class="login-header">
        <div class="logo">
          <el-icon size="40" color="#409eff">
            <UserFilled />
          </el-icon>
          <h1>用户登录</h1>
        </div>
        <p class="welcome-text">欢迎回来，请登录您的账户</p>
      </div>
      
      <!-- 登录表单 -->
      <el-form 
        ref="loginFormRef" 
        :model="loginForm" 
        :rules="loginRules" 
        class="login-form"
        @keyup.enter="handleLogin"
      >
        <!-- 用户名/邮箱输入 -->
        <el-form-item prop="username">
          <label class="form-label">用户名或邮箱</label>
          <el-input
            v-model="loginForm.username"
            placeholder="请输入用户名或邮箱"
            size="large"
            :prefix-icon="User"
            clearable
          />
        </el-form-item>
        
        <!-- 密码输入 -->
        <el-form-item prop="password">
          <label class="form-label">密码</label>
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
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
              v-model="loginForm.captcha"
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
        
        <!-- 记住我和忘记密码 -->
        <div class="login-options">
          <el-checkbox v-model="rememberMe">记住我</el-checkbox>
          <el-link type="primary" class="forgot-password" @click="handleForgotPassword">
            忘记密码？
          </el-link>
        </div>
        
        <!-- 登录按钮 -->
        <el-form-item>
          <el-button
            type="primary"
            size="large"
            :loading="loading"
            @click="handleLogin"
            class="login-btn"
          >
            {{ loading ? '登录中...' : '立即登录' }}
          </el-button>
        </el-form-item>
        
        <!-- 注册链接 -->
        <div class="register-link">
          <span>还没有账户？</span>
          <el-link type="primary" @click="$router.push('/register')">立即注册</el-link>
        </div>
      </el-form>
      
      <!-- 快速登录选项 -->
      <div class="quick-login">
        <div class="divider">
          <span>或使用以下方式登录</span>
        </div>
        <div class="social-login">
          <el-tooltip content="微信登录" placement="top">
            <el-button circle class="social-btn wechat" @click="handleWechatLogin">
              <el-icon><ChatDotRound /></el-icon>
            </el-button>
          </el-tooltip>
          <el-tooltip content="QQ登录" placement="top">
            <el-button circle class="social-btn qq" @click="handleQQLogin">
              <el-icon><ChatLineRound /></el-icon>
            </el-button>
          </el-tooltip>
          <el-tooltip content="GitHub登录" placement="top">
            <el-button circle class="social-btn github" @click="handleGithubLogin">
              <el-icon><Monitor /></el-icon>
            </el-button>
          </el-tooltip>
        </div>
      </div>
    </div>
    
    <!-- 底部版权信息 -->
    <div class="footer">
      <p>&copy; 2024 用户管理系统. All rights reserved.</p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  User, 
  Lock, 
  Picture, 
  Refresh, 
  Loading,
  UserFilled,
  ChatDotRound,
  ChatLineRound,
  Monitor
} from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import { authApi } from '@/api/auth'

const router = useRouter()
const authStore = useAuthStore()

// 表单引用
const loginFormRef = ref()

// 响应式数据
const loginForm = reactive({
  username: '',
  password: '',
  captcha: ''
})

const rememberMe = ref(false)
const loading = ref(false)
const captchaImage = ref('')
const captchaKey = ref('')
const captchaLoading = ref(false)

// 表单验证规则
const loginRules = {
  username: [
    { required: true, message: '请输入用户名或邮箱', trigger: 'blur' },
    { min: 3, max: 50, message: '长度在 3 到 50 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  captcha: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { min: 4, max: 6, message: '验证码长度为 4-6 个字符', trigger: 'blur' }
  ]
}

// 生命周期
onMounted(() => {
  // 初始化认证状态
  authStore.initializeAuth()
  
  // 如果已登录，跳转到仪表板
  if (authStore.isAuthenticated) {
    router.push('/dashboard')
  }
  
  // 获取验证码
  refreshCaptcha()
  
  // 尝试从本地存储恢复用户名
  const savedUsername = localStorage.getItem('rememberedUsername')
  if (savedUsername) {
    loginForm.username = savedUsername
    rememberMe.value = true
  }
})

// 方法
const handleLogin = async () => {
  if (!loginFormRef.value) return
  
  try {
    // 表单验证
    await loginFormRef.value.validate()
    
    loading.value = true
    
    // 调用登录API
    await authStore.login({
      ...loginForm,
      captcha: loginForm.captcha.trim()
    })
    
    // 处理记住我
    if (rememberMe.value) {
      localStorage.setItem('rememberedUsername', loginForm.username)
    } else {
      localStorage.removeItem('rememberedUsername')
    }
    
    ElMessage.success('登录成功！')
    
    // 跳转到仪表板
    router.push('/dashboard')
    
  } catch (error) {
    // 登录失败时刷新验证码
    refreshCaptcha()
    
    // 只有网络错误或无响应时才手动显示错误消息
    // 响应拦截器已处理有响应的错误，避免重复显示
    if (!error.response) {
      ElMessage.error('登录失败，请重试')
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

const handleForgotPassword = () => {
  ElMessage.info('忘记密码功能正在开发中...')
}

const handleWechatLogin = () => {
  ElMessage.info('微信登录功能正在开发中...')
}

const handleQQLogin = () => {
  ElMessage.info('QQ登录功能正在开发中...')
}

const handleGithubLogin = () => {
  ElMessage.info('GitHub登录功能正在开发中...')
}
</script>

<style scoped>
.login-container {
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

.login-card {
  width: 420px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  z-index: 1;
}

.login-header {
  padding: 40px 40px 20px;
  text-align: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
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

.login-form {
  padding: 30px 40px;
}

.form-label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
  color: #606266;
  font-size: 14px;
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

.login-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.forgot-password {
  font-size: 14px;
}

.login-btn {
  width: 100%;
  height: 45px;
  font-size: 16px;
  font-weight: 500;
}

.register-link {
  text-align: center;
  margin-top: 20px;
  color: #909399;
  font-size: 14px;
}

.register-link a {
  margin-left: 5px;
}

.quick-login {
  padding: 0 40px 30px;
}

.divider {
  position: relative;
  text-align: center;
  margin: 20px 0;
  color: #909399;
  font-size: 14px;
}

.divider::before {
  content: '';
  position: absolute;
  top: 50%;
  left: 0;
  right: 0;
  height: 1px;
  background: #dcdfe6;
  z-index: 1;
}

.divider span {
  background: white;
  padding: 0 15px;
  position: relative;
  z-index: 2;
}

.social-login {
  display: flex;
  justify-content: center;
  gap: 15px;
}

.social-btn {
  width: 44px;
  height: 44px;
  border: 1px solid #dcdfe6;
  background: white;
  transition: all 0.3s ease;
}

.social-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.social-btn.wechat:hover {
  border-color: #07c160;
  color: #07c160;
}

.social-btn.qq:hover {
  border-color: #12b7f5;
  color: #12b7f5;
}

.social-btn.github:hover {
  border-color: #333;
  color: #333;
}

.footer {
  margin-top: 30px;
  text-align: center;
  color: rgba(255, 255, 255, 0.8);
  font-size: 14px;
}

/* 响应式设计 */
@media (max-width: 480px) {
  .login-card {
    width: 95%;
    margin: 0 auto;
  }
  
  .login-header,
  .login-form {
    padding: 20px;
  }
  
  .quick-login {
    padding: 0 20px 20px;
  }
}
</style>