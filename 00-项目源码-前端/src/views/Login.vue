<template>
  <div class="login-page">
    <!-- 左侧品牌展示区 -->
    <div class="login-left">
      <div class="brand-overlay"></div>
      <div class="brand-content">
        <div class="brand-logo">
          <svg viewBox="0 0 60 60" width="60" height="60" fill="none">
            <rect x="2" y="8" width="56" height="46" rx="6" fill="white" stroke="white" stroke-width="2"/>
            <rect x="8" y="14" width="44" height="4" rx="2" fill="#1a73e8"/>
            <rect x="8" y="22" width="44" height="4" rx="2" fill="#4285f4"/>
            <rect x="8" y="30" width="30" height="4" rx="2" fill="#669df6"/>
            <circle cx="48" cy="32" r="6" fill="#ea4335"/>
            <rect x="44" y="28" width="2" height="8" rx="1" fill="white"/>
            <rect x="42" y="32" width="6" height="2" rx="1" fill="white"/>
          </svg>
        </div>
        <h1 class="brand-title">医院自助挂号系统</h1>
        <p class="brand-subtitle">Hospital Self-Service Registration System</p>
        <div class="brand-features">
          <div class="feature-item">
            <div class="feature-icon">
              <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M9 12l2 2 4-4"/>
                <circle cx="12" cy="12" r="10"/>
              </svg>
            </div>
            <span>在线预约 方便快捷</span>
          </div>
          <div class="feature-item">
            <div class="feature-icon">
              <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M9 12l2 2 4-4"/>
                <circle cx="12" cy="12" r="10"/>
              </svg>
            </div>
            <span>科室齐全 医生专业</span>
          </div>
          <div class="feature-item">
            <div class="feature-icon">
              <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M9 12l2 2 4-4"/>
                <circle cx="12" cy="12" r="10"/>
              </svg>
            </div>
            <span>实时查询 安全可靠</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧登录表单区 -->
    <div class="login-right">
      <div class="login-form-wrapper">
        <div class="form-header">
          <h2 class="form-title">欢迎登录</h2>
          <p class="form-desc">请输入您的账号信息</p>
        </div>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          class="login-form"
          @keyup.enter="handleLogin"
        >
          <el-form-item prop="username">
            <el-input
              v-model="form.username"
              placeholder="请输入用户名"
              size="large"
              :prefix-icon="User"
              clearable
            />
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              size="large"
              :prefix-icon="Lock"
              show-password
              clearable
            />
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              size="large"
              class="login-btn"
              :loading="loading"
              @click="handleLogin"
            >
              {{ loading ? '登录中...' : '登 录' }}
            </el-button>
          </el-form-item>

          <el-form-item>
            <el-button
              size="large"
              class="register-btn"
              @click="goRegister"
            >
              注 册 账 号
            </el-button>
          </el-form-item>
        </el-form>

        <div class="demo-accounts">
          <div class="demo-title">
            <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="12" r="10"/>
              <line x1="12" y1="16" x2="12" y2="12"/>
              <line x1="12" y1="8" x2="12.01" y2="8"/>
            </svg>
            <span>演示账号</span>
          </div>
          <div class="demo-list">
            <div class="demo-item" @click="fillDemo('admin', '123456')">
              <span class="demo-role">管理员</span>
              <span class="demo-cred">admin / 123456</span>
            </div>
            <div class="demo-item" @click="fillDemo('patient', '123456')">
              <span class="demo-role">患者</span>
              <span class="demo-cred">patient / 123456</span>
            </div>
          </div>
        </div>
      </div>

      <div class="login-footer">
        <p>&copy; 2024 医院自助挂号系统. All rights reserved.</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import axios from '../utils/axios'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 4, message: '密码长度不能少于4位', trigger: 'blur' }
  ]
}

const fillDemo = (username, password) => {
  form.username = username
  form.password = password
}

const handleLogin = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
  } catch {
    return
  }

  loading.value = true
  try {
    const response = await axios.post('/user/login', {
      username: form.username,
      password: form.password
    })

    if (response.code === 200) {
      localStorage.setItem('token', response.data.token)
      localStorage.setItem('userId', response.data.userId)
      localStorage.setItem('username', response.data.username)
      localStorage.setItem('realName', response.data.realName)
      localStorage.setItem('userType', response.data.userType || 'patient')

      ElMessage.success('登录成功')
      
      // 根据用户类型跳转不同页面
      const userType = response.data.userType || 'patient'
      if (userType === 'admin') {
        router.push('/admin/index')
      } else {
        router.push('/patient/index')
      }
    } else {
      ElMessage.error(response.message || '登录失败')
    }
  } catch (error) {
    const msg = error.response?.data?.message || '登录失败，请检查网络连接'
    ElMessage.error(msg)
  } finally {
    loading.value = false
  }
}

const goRegister = () => {
  router.push('/register')
}
</script>

<style scoped>
.login-page {
  display: flex;
  min-height: 100vh;
  background: #f0f4ff;
}

/* ===== 左侧品牌区 ===== */
.login-left {
  flex: 0 0 480px;
  position: relative;
  background: linear-gradient(135deg, #1a56db 0%, #1e40af 50%, #1e3a8a 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.brand-overlay {
  position: absolute;
  inset: 0;
  background:
    radial-gradient(circle at 20% 30%, rgba(96, 165, 250, 0.3) 0%, transparent 50%),
    radial-gradient(circle at 80% 70%, rgba(147, 197, 253, 0.2) 0%, transparent 50%);
}

.brand-overlay::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: repeating-linear-gradient(
    45deg,
    transparent,
    transparent 40px,
    rgba(255, 255, 255, 0.03) 40px,
    rgba(255, 255, 255, 0.03) 80px
  );
  animation: patternShift 20s linear infinite;
}

@keyframes patternShift {
  from { transform: translate(0, 0); }
  to { transform: translate(80px, 80px); }
}

.brand-content {
  position: relative;
  z-index: 1;
  text-align: center;
  color: white;
  padding: 40px;
}

.brand-logo {
  margin-bottom: 24px;
  animation: logoFloat 3s ease-in-out infinite;
}

@keyframes logoFloat {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-8px); }
}

.brand-title {
  font-size: 28px;
  font-weight: 700;
  letter-spacing: 2px;
  margin-bottom: 8px;
}

.brand-subtitle {
  font-size: 13px;
  opacity: 0.7;
  letter-spacing: 1px;
  margin-bottom: 48px;
}

.brand-features {
  display: flex;
  flex-direction: column;
  gap: 16px;
  max-width: 280px;
  margin: 0 auto;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 8px;
  backdrop-filter: blur(4px);
  transition: background 0.3s;
}

.feature-item:hover {
  background: rgba(255, 255, 255, 0.15);
}

.feature-icon {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  background: rgba(255, 255, 255, 0.15);
  border-radius: 8px;
}

.feature-item span {
  font-size: 14px;
  white-space: nowrap;
}

/* ===== 右侧表单区 ===== */
.login-right {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
}

.login-form-wrapper {
  width: 100%;
  max-width: 400px;
}

.form-header {
  text-align: center;
  margin-bottom: 32px;
}

.form-title {
  font-size: 26px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 8px 0;
}

.form-desc {
  font-size: 14px;
  color: #94a3b8;
  margin: 0;
}

.login-form {
  margin-top: 8px;
}

.login-form :deep(.el-input__wrapper) {
  border-radius: 8px;
  background: transparent !important;
  box-shadow: 0 0 0 1px #cbd5e1 !important;
  border: none;
  transition: all 0.3s;
}

.login-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #94a3b8 !important;
}

.login-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px #1a56db !important;
}

.login-form :deep(.el-input__inner) {
  background: transparent !important;
}

.login-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
  letter-spacing: 4px;
  border-radius: 8px;
  background: linear-gradient(135deg, #1a56db, #2563eb);
  border: none;
  transition: all 0.3s;
}

.login-btn:hover {
  background: linear-gradient(135deg, #1e40af, #1d4ed8);
  transform: translateY(-1px);
  box-shadow: 0 4px 16px rgba(26, 115, 232, 0.35);
}

.register-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
  letter-spacing: 4px;
  border-radius: 8px;
  border: 2px solid #e2e8f0;
  color: #64748b;
  transition: all 0.3s;
}

.register-btn:hover {
  border-color: #1a56db;
  color: #1a56db;
  background: rgba(26, 115, 232, 0.04);
}

/* ===== 演示账号区 ===== */
.demo-accounts {
  margin-top: 32px;
  padding: 20px;
  background: #f8fafc;
  border-radius: 12px;
  border: 1px solid #e2e8f0;
}

.demo-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #64748b;
  margin-bottom: 12px;
}

.demo-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.demo-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 14px;
  background: white;
  border-radius: 8px;
  border: 1px solid #e2e8f0;
  cursor: pointer;
  transition: all 0.2s;
}

.demo-item:hover {
  border-color: #1a56db;
  background: #f0f7ff;
  transform: translateX(4px);
}

.demo-role {
  font-size: 14px;
  font-weight: 600;
  color: #1e293b;
}

.demo-cred {
  font-size: 13px;
  color: #94a3b8;
  font-family: 'Courier New', monospace;
}

.login-footer {
  margin-top: 40px;
  text-align: center;
}

.login-footer p {
  font-size: 12px;
  color: #cbd5e1;
  margin: 0;
}

/* ===== 响应式 ===== */
@media (max-width: 768px) {
  .login-left {
    display: none;
  }

  .login-right {
    padding: 24px;
  }

  .login-form-wrapper {
    max-width: 100%;
  }
}
</style>