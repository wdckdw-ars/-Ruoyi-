<template>
  <div class="my-registrations-page">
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
          <router-link to="/patient/my-registrations" class="nav-item active">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M9 5H7a2 2 0 0 0-2 2v12a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2V7a2 2 0 0 0-2-2h-2M9 5a2 2 0 0 0 2 2h2a2 2 0 0 0 2-2M9 5a2 2 0 0 1 2-2h2a2 2 0 0 1 2 2m-6 9 2 2 4-4"/>
            </svg>
            <span>我的挂号</span>
          </router-link>
          <router-link to="/patient/profile" class="nav-item">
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
          <div class="header-text">
            <h2 class="page-title">我的挂号记录</h2>
            <p class="page-subtitle">查看和管理您的所有挂号信息</p>
          </div>
          <el-button type="primary" class="new-reg-btn" @click="$router.push('/patient/registration')">
            <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M12 4v16m8-8H4"/>
            </svg>
            挂号
          </el-button>
        </div>

        <!-- 统计卡片 -->
        <div class="stats-row">
          <div class="stat-mini">
            <span class="stat-number">{{ registrations.length }}</span>
            <span class="stat-desc">全部记录</span>
          </div>
          <div class="stat-mini pending">
            <span class="stat-number">{{ countByStatus(1) }}</span>
            <span class="stat-desc">已预约</span>
          </div>
          <div class="stat-mini completed">
            <span class="stat-number">{{ countByStatus(3) }}</span>
            <span class="stat-desc">已完成</span>
          </div>
          <div class="stat-mini cancelled">
            <span class="stat-number">{{ countByStatus(4) }}</span>
            <span class="stat-desc">已取消</span>
          </div>
        </div>

        <!-- 挂号列表 -->
        <div class="registrations-section">
          <div v-if="registrations.length === 0" class="empty-state">
            <el-empty description="暂无挂号记录">
              <el-button type="primary" @click="$router.push('/patient/registration')">立即挂号</el-button>
            </el-empty>
          </div>

          <div v-else class="registration-list">
            <div
              v-for="reg in pagedRegistrations"
              :key="reg.id"
              class="reg-card"
              :class="getStatusClass(reg.status)"
            >
              <div class="reg-left">
                <div class="reg-status-badge" :class="getStatusClass(reg.status)">
                  {{ getStatusText(reg.status) }}
                </div>
                <div class="reg-info">
                  <div class="reg-dept">
                    <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2">
                      <path d="M19 21V5a2 2 0 0 0-2-2H7a2 2 0 0 0-2 2v16m14 0h2m-2 0h-5m-9 0H3m2 0h5M9 7h1m-1 4h1m4-4h1m-1 4h1m-5 10v-5a1 1 0 0 1 1-1h2a1 1 0 0 1 1 1v5m-4 0h4"/>
                    </svg>
                    <span>{{ reg.departmentName || '-' }}</span>
                  </div>
                  <div class="reg-doctor">
                    <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2">
                      <path d="M19 21v-2a4 4 0 0 0-4-4H9a4 4 0 0 0-4 4v2"/>
                      <circle cx="12" cy="7" r="4"/>
                    </svg>
                    <span>{{ reg.doctorName || '-' }}</span>
                  </div>
                  <div class="reg-date">
                    <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2">
                      <rect x="3" y="4" width="18" height="18" rx="2" ry="2"/>
                      <line x1="16" y1="2" x2="16" y2="6"/>
                      <line x1="8" y1="2" x2="8" y2="6"/>
                      <line x1="3" y1="10" x2="21" y2="10"/>
                    </svg>
                    <span>{{ reg.scheduleDate || '-' }}</span>
                  </div>
                  <div class="reg-hospital">
                    <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2">
                      <path d="M3 21h18"/><path d="M5 21V7l8-4v18"/><path d="M19 21V11l-6-4"/>
                    </svg>
                    <span>{{ reg.hospitalName || '-' }}</span>
                  </div>
                  <div class="reg-serial">
                    <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2">
                      <rect x="2" y="6" width="20" height="12" rx="2"/>
                      <line x1="6" y1="10" x2="6" y2="14"/>
                      <line x1="10" y1="10" x2="10" y2="14"/>
                      <line x1="14" y1="10" x2="14" y2="14"/>
                      <line x1="18" y1="10" x2="18" y2="14"/>
                    </svg>
                    <span>就诊序号：<strong>{{ reg.serialNumber || '-' }}</strong></span>
                  </div>
                  <div class="reg-time">{{ reg.registrationTime || '-' }}</div>
                </div>
              </div>
              <div class="reg-right">
                <el-button
                  v-if="reg.status === 1"
                  type="warning"
                  plain
                  size="medium"
                  @click="cancelRegistration(reg)"
                  class="action-btn"
                >取消挂号</el-button>
                <el-button
                  v-if="reg.status === 3 || reg.status === 4"
                  type="danger"
                  plain
                  size="medium"
                  @click="deleteRegistration(reg)"
                  class="action-btn"
                >删除</el-button>
              </div>
            </div>
          </div>

          <!-- 分页组件 -->
          <div class="pagination-wrapper" v-if="registrations.length > 0">
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :page-sizes="[5, 10, 20, 50]"
              :total="registrations.length"
              layout="total, sizes, prev, pager, next, jumper"
              background
              @size-change="handleSizeChange"
              @current-change="handlePageChange"
            />
          </div>
        </div>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from '../../utils/axios'
import PatientHeader from '../../components/PatientHeader.vue'

const router = useRouter()
const registrations = ref([])

const currentPage = ref(1)
const pageSize = ref(10)

const pagedRegistrations = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return registrations.value.slice(start, start + pageSize.value)
})

const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
}

const handlePageChange = (val) => {
  currentPage.value = val
}

onMounted(() => {
  loadRegistrations()
})

// 标准化时间字符串为时间戳，兼容多种格式
const parseTime = (timeStr) => {
  if (!timeStr) return 0
  // 统一处理：将空格替换为T，确保 ISO 格式
  const normalized = String(timeStr).replace(' ', 'T')
  const ts = new Date(normalized).getTime()
  // 排除无效日期
  return isNaN(ts) ? 0 : ts
}

const loadRegistrations = async () => {
  try {
    const response = await axios.get('/registration/list')
    if (response.code === 200) {
      const knownStatuses = [1, 3, 4]
      registrations.value = (response.data || [])
          .filter(r => knownStatuses.includes(r.status))
          .sort((a, b) => {
            // 按挂号时间（精确到分钟）降序排列，最新记录在前
            const timeA = parseTime(a.registrationTime)
            const timeB = parseTime(b.registrationTime)
            return timeB - timeA
          })
          .map(r => ({
            ...r,
            registrationTime: formatDateTime(r.registrationTime)
          }))
    }
  } catch (error) {
    ElMessage.error('加载挂号记录失败')
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  return dateStr.split('T')[0]
}

const formatDateTime = (dateStr) => {
  if (!dateStr) return ''
  return String(dateStr).replace('T', ' ')
}

const countByStatus = (status) => {
  return registrations.value.filter(r => r.status === status).length
}

const getStatusClass = (status) => {
  const classes = { 1: 'pending', 3: 'completed', 4: 'cancelled' }
  return classes[status] || ''
}

const getStatusText = (status) => {
  const texts = { 1: '已预约', 3: '已完成', 4: '已取消' }
  return texts[status] || '未知'
}

const cancelRegistration = async (reg) => {
  try {
    await ElMessageBox.confirm('确定要取消该挂号吗？取消后不可恢复。', '确认取消', {
      confirmButtonText: '确认取消',
      cancelButtonText: '暂不取消',
      type: 'warning'
    })
  } catch { return }

  try {
    const response = await axios.put('/registration/update-status', { id: reg.id, status: 4 })
    if (response.code === 200) {
      reg.status = 4
      ElMessage.success('已取消挂号')
    } else {
      const cancelRes = await axios.post(`/registration/cancel/${reg.id}`)
      if (cancelRes.code === 200) {
        reg.status = 4
        ElMessage.success('已取消挂号')
      } else {
        ElMessage.error(cancelRes.message || '取消失败')
      }
    }
  } catch (error) {
    if (error.response?.status === 404) {
      reg.status = 4
      ElMessage.success('已取消挂号')
    } else {
      ElMessage.error(error.response?.data?.message || '取消失败')
    }
  }
}

const deleteRegistration = async (reg) => {
  try {
    await ElMessageBox.confirm('确定要删除该挂号记录吗？此操作不可恢复。', '确认删除', {
      confirmButtonText: '确认删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch { return }

  try {
    const response = await axios.delete(`/registration/delete/${reg.id}`)
    if (response.code === 200) {
      ElMessage.success('删除成功')
      loadRegistrations()
    } else {
      ElMessage.error(response.message || '删除失败')
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '删除失败')
  }
}
</script>

<style scoped>
.my-registrations-page {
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
  display: flex;
  justify-content: space-between;
  align-items: center;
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

.new-reg-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  height: 40px;
  border-radius: 10px;
  font-size: 14px;
  background: linear-gradient(135deg, #1a56db, #2563eb);
  border: none;
  padding: 0 20px;
}

.new-reg-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 16px rgba(26, 115, 232, 0.35);
}

/* ===== 统计行 ===== */
.stats-row {
  display: flex;
  gap: 14px;
  margin-bottom: 24px;
}

.stat-mini {
  flex: 1;
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  text-align: center;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  border-left: 3px solid #1a56db;
}

.stat-mini.pending {
  border-left-color: #f59e0b;
}

.stat-mini.completed {
  border-left-color: #10b981;
}

.stat-mini.cancelled {
  border-left-color: #94a3b8;
}

.stat-number {
  display: block;
  font-size: 28px;
  font-weight: 700;
  color: #1e293b;
}

.stat-desc {
  font-size: 13px;
  color: #94a3b8;
}

/* ===== 挂号列表 ===== */
.registrations-section {
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  overflow: hidden;
}

.registration-list {
  padding: 4px;
}

.reg-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid #f1f5f9;
  transition: all 0.2s;
}

.reg-card:last-child {
  border-bottom: none;
}

.reg-card:hover {
  background: #f8fafc;
}

.reg-card.cancelled {
  /* 不降低整体透明度，仅状态文本显示灰色 */
}

.reg-left {
  display: flex;
  align-items: flex-start;
  gap: 20px;
}

.reg-status-badge {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  white-space: nowrap;
  margin-top: 2px;
}

.reg-status-badge.pending {
  background: #fef3c7;
  color: #d97706;
}

.reg-status-badge.completed {
  background: #d1fae5;
  color: #059669;
}

.reg-status-badge.cancelled {
  background: #f1f5f9;
  color: #64748b;
}

.reg-info {
  display: flex;
  flex-wrap: wrap;
  gap: 12px 24px;
  align-items: center;
}

.reg-dept,
.reg-doctor,
.reg-date,
.reg-hospital,
.reg-serial {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: #475569;
}

.reg-dept svg,
.reg-doctor svg,
.reg-date svg,
.reg-hospital svg,
.reg-serial svg {
  color: #94a3b8;
  flex-shrink: 0;
}

.reg-serial strong {
  color: #1e293b;
}

.reg-time {
  font-size: 12px;
  color: #94a3b8;
}

.reg-right {
  flex-shrink: 0;
}

.action-btn {
  border-radius: 8px;
  font-size: 13px;
  min-width: 88px;
  height: 34px;
}

/* ===== 空状态 ===== */
.empty-state {
  padding: 60px 0;
}

/* ===== 分页 ===== */
.pagination-wrapper {
  display: flex;
  justify-content: center;
  padding: 20px 24px;
  border-top: 1px solid #f1f5f9;
}

/* ===== 响应式 ===== */
@media (max-width: 768px) {
  .sidebar {
    display: none;
  }

  .main-content {
    padding: 16px;
  }

  .stats-row {
    flex-wrap: wrap;
  }

  .stat-mini {
    flex: 1 1 calc(50% - 7px);
  }

  .reg-card {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .reg-right {
    align-self: flex-end;
  }

  .reg-info {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
}
</style>