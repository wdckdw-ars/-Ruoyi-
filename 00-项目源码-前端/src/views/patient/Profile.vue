<template>
  <div class="profile-page">
    <PatientHeader />

    <div class="body-layout">
      <aside class="sidebar">
        <nav class="side-nav">
          <router-link to="/patient/index" class="nav-item">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V9"/>
              <polyline points="9 22 9 12 15 12 15 22"/>
            </svg>
            <span>首页</span>
          </router-link>
          <router-link to="/patient/registration" class="nav-item">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <rect x="3" y="4" width="18" height="18" rx="2" ry="2"/>
              <line x1="16" y1="2" x2="16" y2="6"/>
              <line x1="8" y1="2" x2="8" y2="6"/>
              <line x1="3" y1="10" x2="21" y2="10"/>
            </svg>
            <span>预约挂号</span>
          </router-link>
          <router-link to="/patient/my-registrations" class="nav-item">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M9 5H7a2 2 0 0 0-2 2v12a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2V7a2 2 0 0 0-2-2h-2M9 5a2 2 0 0 0 2 2h2a2 2 0 0 0 2-2M9 5a2 2 0 0 1 2-2h2a2 2 0 0 1 2 2m-6 9 2 2 4-4"/>
            </svg>
            <span>我的挂号</span>
          </router-link>
          <router-link to="/patient/profile" class="nav-item active">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
              <circle cx="12" cy="7" r="4"/>
            </svg>
            <span>个人信息</span>
          </router-link>
        </nav>
      </aside>

      <main class="main-content">
        <div class="page-header">
          <h2 class="page-title">个人信息</h2>
          <p class="page-subtitle">查看和修改您的个人资料</p>
        </div>

        <div class="profile-card">
          <div class="profile-avatar-section">
            <el-avatar :size="80" icon="User" class="big-avatar" />
            <div class="avatar-text">
              <h3>{{ form.realName || username }}</h3>
              <span>{{ form.phone || '未填写手机号' }}</span>
            </div>
          </div>

          <el-form :model="form" label-width="100px" class="profile-form" :rules="rules" ref="formRef">
            <el-form-item label="用户名">
              <el-input :model-value="username" disabled />
            </el-form-item>
            <el-form-item label="真实姓名" prop="realName">
              <el-input v-model="form.realName" placeholder="请输入真实姓名" />
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="form.email" placeholder="请输入邮箱" />
            </el-form-item>
            <el-form-item label="地址">
              <el-input v-model="form.address" placeholder="请输入地址" type="textarea" :rows="2" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" class="save-btn" @click="saveProfile" :loading="saving">
                保存修改
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import axios from '../../utils/axios'
import PatientHeader from '../../components/PatientHeader.vue'

const router = useRouter()
const username = ref('')
const saving = ref(false)
const formRef = ref(null)

const form = reactive({
  realName: '',
  phone: '',
  email: '',
  address: ''
})

const rules = {
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

onMounted(() => {
  username.value = localStorage.getItem('username') || ''
  loadUserProfile()
})

const loadUserProfile = async () => {
  try {
    const response = await axios.get('/user/info')
    if (response.code === 200 && response.data) {
      const data = response.data
      form.realName = data.realName || ''
      form.phone = data.phone || ''
      form.email = data.email || ''
      form.address = data.address || ''
    } else {
      // 从 localStorage 读取作为后备
      form.realName = localStorage.getItem('realName') || ''
    }
  } catch {
    // 从 localStorage 读取作为后备
    form.realName = localStorage.getItem('realName') || ''
  }
}

const saveProfile = async () => {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }

  saving.value = true
  try {
    const userId = localStorage.getItem('userId')
    const response = await axios.put('/user/update', {
      id: Number(userId),
      realName: form.realName,
      phone: form.phone,
      email: form.email,
      address: form.address,
      username: username.value
    })
    if (response.code === 200) {
      ElMessage.success('个人信息更新成功')
      localStorage.setItem('realName', form.realName)
    } else {
      ElMessage.error(response.message || '更新失败')
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '更新失败，请稍后重试')
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.profile-page {
  height: 100vh;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  background: #f0f4ff;
}

/* ===== 布局 ===== */
.body-layout {
  display: flex;
  flex: 1;
  width: 100%;
  min-height: 0;
}

/* ===== 侧边栏 ===== */
.sidebar {
  width: 220px;
  flex-shrink: 0;
  background: #fff;
  border-right: 1px solid #e8ecf1;
  padding: 20px 0;
  overflow-y: auto;
}

.side-nav {
  display: flex;
  flex-direction: column;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 24px;
  border-radius: 0;
  color: #64748b;
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.3s;
  border-left: 3px solid transparent;
}

.nav-item svg {
  width: 20px;
  height: 20px;
  flex-shrink: 0;
  stroke: #888;
}

.nav-item:hover {
  background: #f5f7fa;
  color: #1e293b;
}

.nav-item.active,
.nav-item.router-link-exact-active {
  background: #eff6ff;
  color: #1a56db;
  border-left-color: #1a56db;
}

.nav-item.active svg,
.nav-item.router-link-exact-active svg {
  stroke: #1a56db;
}

/* ===== 主内容 ===== */
.main-content {
  flex: 1;
  padding: 28px 32px;
  overflow-y: auto;
}

.page-header {
  margin-bottom: 24px;
}

.page-title {
  font-size: 22px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 4px 0;
}

.page-subtitle {
  font-size: 14px;
  color: #94a3b8;
  margin: 0;
}

/* ===== 资料卡片 ===== */
.profile-card {
  background: #fff;
  border-radius: 16px;
  padding: 32px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
}

.profile-avatar-section {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 32px;
  padding-bottom: 24px;
  border-bottom: 1px solid #f1f5f9;
}

.big-avatar {
  background: linear-gradient(135deg, #1a56db, #2563eb);
}

.avatar-text h3 {
  margin: 0 0 4px 0;
  font-size: 20px;
  font-weight: 600;
  color: #1e293b;
}

.avatar-text span {
  font-size: 14px;
  color: #94a3b8;
}

.profile-form {
  max-width: 500px;
}

.save-btn {
  height: 42px;
  border-radius: 10px;
  padding: 0 28px;
  font-size: 15px;
  background: linear-gradient(135deg, #1a56db, #2563eb);
  border: none;
  transition: all 0.3s;
}

.save-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 16px rgba(26, 115, 232, 0.35);
}

/* ===== 响应式 ===== */
@media (max-width: 768px) {
  .sidebar {
    display: none;
  }

  .main-content {
    padding: 16px;
  }

  .profile-card {
    padding: 20px;
  }

  .profile-form {
    max-width: 100%;
  }
}
</style>