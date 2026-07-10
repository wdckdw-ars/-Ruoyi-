<template>
  <div class="admin-layout">
    <!-- ======== 顶部导航 ======== -->
    <header class="admin-header">
      <div class="header-left">
        <svg class="header-logo" viewBox="0 0 32 32" fill="none">
          <rect width="32" height="32" rx="8" fill="rgba(255,255,255,0.2)"/>
          <path d="M16 6L8 11v10l8 5 8-5V11L16 6z" fill="none" stroke="white" stroke-width="2" stroke-linejoin="round"/>
          <line x1="12" y1="14" x2="20" y2="14" stroke="white" stroke-width="2" stroke-linecap="round"/>
          <line x1="16" y1="10" x2="16" y2="18" stroke="white" stroke-width="2" stroke-linecap="round"/>
          <circle cx="16" cy="14" r="1" fill="white"/>
        </svg>
        <span class="header-title">医院自助挂号系统 - 管理后台</span>
      </div>
      <div class="header-right">
        <svg class="header-avatar" viewBox="0 0 24 24" fill="none" stroke="white" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <circle cx="12" cy="8" r="4"/>
          <path d="M4 22c0-4.4 3.6-8 8-8s8 3.6 8 8"/>
        </svg>
        <span class="header-welcome">欢迎，{{ realName }}</span>
        <button class="header-logout" @click="handleLogout">退出登录</button>
      </div>
    </header>

    <!-- ======== 内容区域 ======== -->
    <div class="admin-body">
      <!-- ======== 侧边栏 ======== -->
      <aside class="admin-sidebar">
        <nav class="sidebar-nav">
          <router-link to="/admin/index" class="sidebar-item" :class="{ active: activeMenu === 'index' }">
            <svg class="sidebar-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M3 9l9-7 9 7v11a2 2 0 01-2 2H5a2 2 0 01-2-2z"/>
              <polyline points="9,22 9,12 15,12 15,22"/>
            </svg>
            <span>首页</span>
          </router-link>
          <router-link to="/admin/users" class="sidebar-item" :class="{ active: activeMenu === 'users' }">
            <svg class="sidebar-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M17 21v-2a4 4 0 00-4-4H5a4 4 0 00-4 4v2"/>
              <circle cx="9" cy="7" r="4"/>
              <path d="M23 21v-2a4 4 0 00-3-3.87"/>
              <path d="M16 3.13a4 4 0 010 7.75"/>
            </svg>
            <span>用户管理</span>
          </router-link>
          <router-link to="/admin/hospitals" class="sidebar-item" :class="{ active: activeMenu === 'hospitals' }">
            <svg class="sidebar-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M3 21h18"/>
              <path d="M5 21V7l8-4v18"/>
              <path d="M19 21V11l-6-4"/>
              <path d="M9 9v.01"/>
              <path d="M9 12v.01"/>
              <path d="M9 15v.01"/>
              <path d="M9 18v.01"/>
            </svg>
            <span>医院管理</span>
          </router-link>
          <router-link to="/admin/departments" class="sidebar-item" :class="{ active: activeMenu === 'departments' }">
            <svg class="sidebar-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <rect x="4" y="2" width="6" height="20" rx="1"/>
              <rect x="14" y="6" width="6" height="16" rx="1"/>
              <line x1="7" y1="10" x2="7" y2="10"/>
              <line x1="7" y1="14" x2="7" y2="14"/>
              <line x1="17" y1="14" x2="17" y2="14"/>
              <line x1="17" y1="18" x2="17" y2="18"/>
            </svg>
            <span>科室管理</span>
          </router-link>
          <router-link to="/admin/doctors" class="sidebar-item" :class="{ active: activeMenu === 'doctors' }">
            <svg class="sidebar-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <circle cx="12" cy="12" r="10"/>
              <path d="M8 14s1.5 2 4 2 4-2 4-2"/>
              <line x1="9" y1="9" x2="9.01" y2="9"/>
              <line x1="15" y1="9" x2="15.01" y2="9"/>
            </svg>
            <span>医生管理</span>
          </router-link>
          <router-link to="/admin/schedules" class="sidebar-item" :class="{ active: activeMenu === 'schedules' }">
            <svg class="sidebar-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <rect x="3" y="4" width="18" height="18" rx="2" ry="2"/>
              <line x1="16" y1="2" x2="16" y2="6"/>
              <line x1="8" y1="2" x2="8" y2="6"/>
              <line x1="3" y1="10" x2="21" y2="10"/>
            </svg>
            <span>排班管理</span>
          </router-link>
          <router-link to="/admin/registrations" class="sidebar-item" :class="{ active: activeMenu === 'registrations' }">
            <svg class="sidebar-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M14 2H6a2 2 0 00-2 2v16a2 2 0 002 2h12a2 2 0 002-2V8z"/>
              <polyline points="14,2 14,8 20,8"/>
              <line x1="16" y1="13" x2="8" y2="13"/>
              <line x1="16" y1="17" x2="8" y2="17"/>
            </svg>
            <span>挂号管理</span>
          </router-link>
        </nav>
      </aside>

      <!-- ======== 主内容区 ======== -->
      <main class="admin-main">
        <slot />
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const realName = ref('')

const activeMenu = computed(() => {
  const path = route.path
  if (path.includes('/admin/users')) return 'users'
  if (path.includes('/admin/hospitals')) return 'hospitals'
  if (path.includes('/admin/departments')) return 'departments'
  if (path.includes('/admin/doctors')) return 'doctors'
  if (path.includes('/admin/schedules')) return 'schedules'
  if (path.includes('/admin/registrations')) return 'registrations'
  return 'index'
})

onMounted(() => {
  realName.value = localStorage.getItem('realName') || '管理员'
})

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(() => {
    localStorage.removeItem('token')
    localStorage.removeItem('userId')
    localStorage.removeItem('realName')
    localStorage.removeItem('username')
    localStorage.removeItem('userType')
    router.push('/login')
    ElMessage.success('已退出登录')
  }).catch(() => {})
}
</script>

<style scoped>
/* ================================================================
   CSS 变量 - 统一排版体系
   ================================================================ */
.admin-layout {
  /* 颜色系统 */
  --color-primary: #1a56db;
  --color-primary-dark: #1e40af;
  --color-primary-light: #2563eb;
  --color-bg: #f0f4ff;
  --color-white: #ffffff;
  --color-text-primary: #1e293b;
  --color-text-secondary: #64748b;
  --color-text-muted: #94a3b8;
  --color-border: #e8ecf1;
  --color-border-light: #f1f5f9;

  /* 排版系统 */
  --font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Microsoft YaHei', 'Helvetica Neue', Arial, sans-serif;
  --font-size-xs: 12px;
  --font-size-sm: 13px;
  --font-size-base: 14px;
  --font-size-md: 15px;
  --font-size-lg: 17px;
  --font-size-xl: 18px;
  --font-size-2xl: 22px;
  --font-size-3xl: 28px;
  --font-weight-normal: 400;
  --font-weight-medium: 500;
  --font-weight-semibold: 600;
  --font-weight-bold: 700;
  --line-height-tight: 1.2;
  --line-height-normal: 1.5;
  --line-height-relaxed: 1.6;
  --letter-spacing-tight: -0.01em;
  --letter-spacing-normal: 0;
  --letter-spacing-wide: 0.02em;

  /* 间距系统 */
  --spacing-xs: 4px;
  --spacing-sm: 8px;
  --spacing-md: 12px;
  --spacing-base: 16px;
  --spacing-lg: 20px;
  --spacing-xl: 24px;
  --spacing-2xl: 28px;

  /* 圆角 */
  --radius-sm: 8px;
  --radius-md: 10px;
  --radius-base: 12px;
  --radius-lg: 14px;
  --radius-xl: 16px;

  /* 阴影 */
  --shadow-sm: 0 1px 3px rgba(0, 0, 0, 0.04);
  --shadow-md: 0 2px 8px rgba(0, 0, 0, 0.06);
  --shadow-lg: 0 4px 12px rgba(0, 0, 0, 0.08);
  --shadow-xl: 0 4px 16px rgba(26, 86, 219, 0.35);
}

/* ========== 全局布局 ========== */
.admin-layout {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: var(--color-bg);
  font-family: var(--font-family);
}

/* ========== 顶部导航 ========== */
.admin-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 60px;
  min-height: 60px;
  padding: 0 var(--spacing-2xl);
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-dark) 100%);
  color: var(--color-white);
  box-shadow: 0 2px 8px rgba(26, 86, 219, 0.25);
  z-index: 100;
}

.header-left {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  min-width: 0;
  flex: 1;
}

.header-logo {
  width: 32px;
  height: 32px;
  flex-shrink: 0;
}

.header-title {
  font-size: var(--font-size-xl);
  font-weight: var(--font-weight-semibold);
  letter-spacing: var(--letter-spacing-wide);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
  margin-left: var(--spacing-base);
}

.header-avatar {
  width: 22px;
  height: 22px;
  flex-shrink: 0;
}

.header-welcome {
  font-size: var(--font-size-base);
  opacity: 0.9;
  white-space: nowrap;
}

.header-logout {
  background: rgba(255, 255, 255, 0.15);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: var(--color-white);
  padding: 6px 16px;
  border-radius: var(--radius-sm);
  font-size: var(--font-size-sm);
  cursor: pointer;
  transition: all 0.2s;
  margin-left: var(--spacing-xs);
  white-space: nowrap;
  flex-shrink: 0;
}

.header-logout:hover {
  background: rgba(255, 255, 255, 0.25);
  border-color: rgba(255, 255, 255, 0.5);
}

/* ========== 内容区域 ========== */
.admin-body {
  flex: 1;
  display: flex;
  overflow: hidden;
}

/* ========== 侧边栏 ========== */
.admin-sidebar {
  width: 220px;
  min-width: 220px;
  background: var(--color-white);
  border-right: 1px solid var(--color-border);
  overflow-y: auto;
  padding: var(--spacing-base) 0;
}

.sidebar-nav {
  display: flex;
  flex-direction: column;
  gap: 2px;
  padding: 0 var(--spacing-md);
}

.sidebar-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  padding: 11px var(--spacing-base);
  border-radius: var(--radius-md);
  color: var(--color-text-secondary);
  text-decoration: none;
  font-size: var(--font-size-base);
  font-weight: var(--font-weight-medium);
  transition: all 0.2s;
  white-space: nowrap;
}

.sidebar-item:hover {
  background: #f8fafc;
  color: var(--color-text-primary);
}

.sidebar-item.active {
  background: #eff6ff;
  color: var(--color-primary);
  font-weight: var(--font-weight-semibold);
}

.sidebar-icon {
  width: 20px;
  height: 20px;
  flex-shrink: 0;
}

/* ========== 主内容区 ========== */
.admin-main {
  flex: 1;
  overflow-y: auto;
  padding: var(--spacing-xl);
}

/* ========== 响应式 ========== */
@media (max-width: 1024px) {
  .admin-sidebar {
    width: 200px;
    min-width: 200px;
  }

  .header-title {
    font-size: var(--font-size-md);
  }
}

@media (max-width: 768px) {
  .admin-sidebar {
    width: 60px;
    min-width: 60px;
  }

  .sidebar-item span {
    display: none;
  }

  .sidebar-item {
    justify-content: center;
    padding: 11px;
  }

  .admin-main {
    padding: var(--spacing-base);
  }

  .header-title {
    font-size: var(--font-size-base);
  }

  .header-welcome {
    display: none;
  }
}

@media (max-width: 480px) {
  .admin-header {
    padding: 0 var(--spacing-md);
  }

  .header-title {
    font-size: var(--font-size-sm);
  }

  .header-logout {
    padding: 6px 10px;
    font-size: var(--font-size-xs);
  }
}
</style>
