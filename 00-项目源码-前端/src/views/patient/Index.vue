<template>
  <div class="patient-container">
    <PatientHeader />

    <div class="body-layout">
      <aside class="sidebar">
        <nav class="side-nav">
          <div class="nav-item active" @click="goPage('/patient/index')">
            <svg class="nav-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V9"/>
              <polyline points="9 22 9 12 15 12 15 22"/>
            </svg>
            <span class="nav-text">首页</span>
          </div>
          <div class="nav-item" @click="goPage('/patient/registration')">
            <svg class="nav-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <rect x="3" y="4" width="18" height="18" rx="2" ry="2"/>
              <line x1="16" y1="2" x2="16" y2="6"/>
              <line x1="8" y1="2" x2="8" y2="6"/>
              <line x1="3" y1="10" x2="21" y2="10"/>
            </svg>
            <span class="nav-text">预约挂号</span>
          </div>
          <div class="nav-item" @click="goPage('/patient/my-registrations')">
            <svg class="nav-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M9 5H7a2 2 0 0 0-2 2v12a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2V7a2 2 0 0 0-2-2h-2M9 5a2 2 0 0 0 2 2h2a2 2 0 0 0 2-2M9 5a2 2 0 0 1 2-2h2a2 2 0 0 1 2 2m-6 9 2 2 4-4"/>
            </svg>
            <span class="nav-text">我的挂号</span>
          </div>
          <div class="nav-item" @click="goPage('/patient/profile')">
            <svg class="nav-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
              <circle cx="12" cy="7" r="4"/>
            </svg>
            <span class="nav-text">个人信息</span>
          </div>
        </nav>
      </aside>

      <main class="main-content">
        <div class="page-header">
          <h2 class="page-title">欢迎回来</h2>
          <p class="page-subtitle">今天是 {{ currentDate }}</p>
        </div>

        <!-- 模块A: 就诊提醒（置顶） -->
        <div class="module-section">
          <h3 class="module-title">就诊提醒</h3>
          <div v-if="upcomingRegistrations.length > 0">
            <div class="reminder-card" v-for="r in upcomingRegistrations" :key="r.id">
              <div class="rem-icon">
                <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="#1a56db" stroke-width="2"><circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/></svg>
              </div>
              <div class="rem-info">
                <p class="rem-text">{{ r.departmentName }} - {{ r.doctorName }}</p>
                <p class="rem-date">{{ r.scheduleDate }} | {{ r.hospitalName }}</p>
                <p class="rem-time">{{ r.timeSlot || '-' }}</p>
              </div>
            </div>
          </div>
          <div v-else class="empty-hint">暂无即将到来的预约</div>
        </div>

        <!-- 模块B: 常用医院 -->
        <div class="module-section">
          <h3 class="module-title">常用医院</h3>
          <div class="hospital-scroll" v-if="frequentHospitals.length > 0">
            <div class="hosp-card" v-for="h in frequentHospitals" :key="h.id" @click="router.push('/patient/registration')">
              <div class="hosp-avatar">{{ h.hospitalName?.charAt(0) }}</div>
              <span class="hosp-name">{{ h.hospitalName }}</span>
            </div>
          </div>
          <div v-else class="empty-hint">暂无数据</div>
        </div>

        <!-- 模块C: 常用科室 -->
        <div class="module-section">
          <h3 class="module-title">常用科室</h3>
          <div class="dept-tags" v-if="frequentDepts.length > 0">
            <span class="dept-tag" v-for="d in frequentDepts" :key="d.id" @click="router.push('/patient/registration')">{{ d.departmentName }}</span>
          </div>
          <div v-else class="empty-hint">暂无数据</div>
        </div>

        <!-- 模块D: 最近就诊记录 -->
        <div class="module-section">
          <h3 class="module-title">最近就诊记录</h3>
          <div class="record-list" v-if="recentRegistrations.length > 0">
            <div class="record-card" v-for="r in pagedRecentRecords" :key="r.id">
              <div class="rec-left">
                <span class="rec-dept">{{ r.departmentName }}</span>
                <span class="rec-hospital">{{ r.hospitalName }} - {{ r.doctorName }}</span>
              </div>
              <div class="rec-right">
                <span class="rec-date">{{ r.scheduleDate }}</span>
                <span class="rec-status completed">{{ getStatusText(r.status) }}</span>
              </div>
            </div>
          </div>
          <div v-else class="empty-hint">暂无已完成就诊记录</div>
          <!-- 分页 / 查看更多 -->
          <div class="record-pagination" v-if="completedRegistrations.length > 5">
            <el-pagination
              small
              layout="prev, pager, next"
              :page-size="recordPageSize"
              :total="completedRegistrations.length"
              v-model:current-page="recordCurrentPage"
              @current-change="handleRecordPageChange"
            />
          </div>
        </div>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import PatientHeader from '../../components/PatientHeader.vue'
import axios from '../../utils/axios'

const router = useRouter()
const frequentHospitals = ref([])
const frequentDepts = ref([])
const recentRegistrations = ref([])
const upcomingRegistrations = ref([])

// 就诊记录分页
const recordPageSize = ref(5)
const recordCurrentPage = ref(1)

const completedRegistrations = computed(() => {
  return recentRegistrations.value.filter(r => r.status === 3)
})

const pagedRecentRecords = computed(() => {
  const start = (recordCurrentPage.value - 1) * recordPageSize.value
  return completedRegistrations.value.slice(start, start + recordPageSize.value)
})

const handleRecordPageChange = (page) => {
  recordCurrentPage.value = page
}

const currentDate = computed(() => {
  const now = new Date()
  const options = { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' }
  return now.toLocaleDateString('zh-CN', options)
})

onMounted(() => {
  loadHomeData()
})

const loadHomeData = async () => {
  try {
    const regRes = await axios.get('/registration/list')
    if (regRes.code === 200) {
      const all = regRes.data || []
      
      // 常用医院 - unique hospitals from user's registrations
      const hospMap = {}
      all.forEach(r => {
        if (r.hospitalName && !hospMap[r.hospitalName]) {
          hospMap[r.hospitalName] = { id: r.hospitalId, hospitalName: r.hospitalName }
        }
      })
      frequentHospitals.value = Object.values(hospMap).slice(0, 6)
      
      // 常用科室 - unique departments
      const deptMap = {}
      all.forEach(r => {
        if (r.departmentName && !deptMap[r.departmentName]) {
          deptMap[r.departmentName] = { id: r.departmentId, departmentName: r.departmentName }
        }
      })
      frequentDepts.value = Object.values(deptMap).slice(0, 6)
      
      // 最近就诊 - 仅显示已完成(status=3)，按最新时间降序排列
      recentRegistrations.value = [...all].filter(r => r.status === 3).sort((a, b) => {
        const dateA = new Date(a.registrationTime || a.createdTime || 0)
        const dateB = new Date(b.registrationTime || b.createdTime || 0)
        return dateB - dateA
      })
      
      // 就诊提醒 - status=1 (已预约) and date >= today
      const today = new Date().toISOString().split('T')[0]
      upcomingRegistrations.value = all.filter(r => {
        return r.status === 1 && r.scheduleDate && r.scheduleDate >= today
      }).slice(0, 5)
    }
  } catch (error) {
    console.error('加载首页数据失败:', error)
  }
}

const getStatusClass = (status) => {
  const classes = { 1: 'pending', 3: 'completed', 4: 'cancelled' }
  return classes[status] || ''
}
const getStatusText = (status) => {
  const texts = { 1: '已预约', 3: '已完成', 4: '已取消' }
  return texts[status] || '未知'
}

const goPage = (path) => {
  router.push(path)
}
</script>

<style scoped>
.patient-container {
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
  overflow-y: auto;
}

.side-nav {
  padding: 20px 0;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 24px;
  cursor: pointer;
  transition: all 0.3s ease;
  border-left: 3px solid transparent;
}

.nav-item:hover {
  background: #f5f7fa;
}

.nav-item.active {
  background: #eff6ff;
  border-left-color: #1a56db;
}

.nav-item.active .nav-icon,
.nav-item.active .nav-text {
  color: #1a56db;
}

.nav-icon {
  width: 20px;
  height: 20px;
  color: #888;
  flex-shrink: 0;
}

.nav-text {
  font-size: 14px;
  color: #333;
}

.main-content {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
  background: #f0f4ff;
}

.page-header {
  margin-bottom: 24px;
}

.page-title {
  margin: 0 0 8px 0;
  font-size: 24px;
  font-weight: 600;
  color: #1a1a2e;
}

.page-subtitle {
  margin: 0;
  font-size: 14px;
  color: #888;
}

.module-section {
  margin-bottom: 24px;
}

.module-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a2e;
  margin-bottom: 14px;
  padding-left: 4px;
}

/* 常用医院卡片 */
.hospital-scroll {
  display: flex;
  gap: 12px;
  overflow-x: auto;
  padding: 4px 0 6px 0;
}
.hospital-scroll::-webkit-scrollbar { height: 4px; }
.hospital-scroll::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 2px; }

.hosp-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  background: #fff;
  border-radius: 14px;
  padding: 18px 24px;
  cursor: pointer;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  transition: all 0.3s;
  flex-shrink: 0;
  min-width: 110px;
}
.hosp-card:hover { transform: translateY(-2px) scale(1.03); box-shadow: 0 8px 24px rgba(26,86,219,0.15); border: 1px solid #dbeafe; }
.hosp-avatar {
  width: 52px; height: 52px; border-radius: 14px;
  background: linear-gradient(135deg, #1a56db, #2563eb);
  color: #fff; display: flex; align-items: center; justify-content: center;
  font-size: 22px; font-weight: 700;
}
.hosp-name { font-size: 13px; font-weight: 600; color: #1a1a2e; text-align: center; }

/* 常用科室标签 */
.dept-tags { display: flex; flex-wrap: wrap; gap: 10px; }
.dept-tag {
  background: #fff; border-radius: 10px; padding: 10px 20px;
  font-size: 14px; font-weight: 600; color: #1a56db; cursor: pointer;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04); border: 1px solid #e8ecf1;
  transition: all 0.3s;
}
.dept-tag:hover { transform: translateY(-2px); box-shadow: 0 4px 12px rgba(26,115,232,0.15); border-color: #1a56db; }

/* 就诊记录列表 */
.record-list { display: flex; flex-direction: column; gap: 10px; }
.record-card {
  background: #fff; border-radius: 14px; padding: 16px 20px;
  display: flex; justify-content: space-between; align-items: center;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06); transition: all 0.3s;
}
.record-card:hover { transform: translateY(-2px); box-shadow: 0 4px 16px rgba(0,0,0,0.1); }
.rec-left { display: flex; flex-direction: column; gap: 4px; }
.rec-dept { font-size: 15px; font-weight: 600; color: #1a1a2e; }
.rec-hospital { font-size: 13px; color: #64748b; }
.rec-right { display: flex; gap: 12px; align-items: center; }
.rec-date { font-size: 13px; color: #94a3b8; }
.rec-status { font-size: 12px; font-weight: 600; padding: 3px 10px; border-radius: 12px; }
.rec-status.pending { background: #fef3c7; color: #d97706; }
.rec-status.completed { background: #d1fae5; color: #059669; }
.rec-status.cancelled { background: #f1f5f9; color: #64748b; }

/* 就诊提醒 */
.reminder-card {
  display: flex; align-items: center; gap: 14px;
  background: #fff; border-radius: 14px; padding: 16px 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06); margin-bottom: 10px;
  border-left: 4px solid #1a56db; transition: all 0.3s;
}
.reminder-card:hover { transform: translateX(4px); }
.rem-icon { flex-shrink: 0; }
.rem-info p { margin: 0; }
.rem-text { font-size: 14px; font-weight: 600; color: #1a1a2e; margin-bottom: 4px; }
.rem-date { font-size: 13px; color: #64748b; margin-bottom: 2px; }
.rem-time { font-size: 12px; color: #1a56db; font-weight: 500; }

.empty-hint { text-align: center; padding: 24px; color: #94a3b8; font-size: 14px; }

/* 就诊记录分页 */
.record-pagination {
  display: flex;
  justify-content: center;
  padding: 16px 0 8px 0;
}

@media (max-width: 768px) {
  .sidebar { width: 60px; }
  .nav-text { display: none; }
  .nav-item { justify-content: center; padding: 14px; }
}
</style>