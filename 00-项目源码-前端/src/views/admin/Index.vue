<template>
  <AdminLayout>
    <!-- 页头标题 -->
    <div class="page-header">
      <h2 class="page-title">管理控制台</h2>
      <p class="page-subtitle">今天是 {{ currentDate }}</p>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card user-card">
        <div class="stat-icon-wrapper">
          <svg class="stat-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/>
            <circle cx="9" cy="7" r="4"/>
            <path d="M23 21v-2a4 4 0 0 0-3-3.87"/>
            <path d="M16 3.13a4 4 0 0 1 0 7.75"/>
          </svg>
        </div>
        <div class="stat-info">
          <span class="stat-label">用户总数</span>
          <span class="stat-value">{{ userCount }}</span>
          <span class="stat-unit">人</span>
        </div>
      </div>

      <div class="stat-card dept-card">
        <div class="stat-icon-wrapper">
          <svg class="stat-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M19 21V5a2 2 0 0 0-2-2H7a2 2 0 0 0-2 2v16m14 0h2m-2 0h-5m-9 0H3m2 0h5M9 7h1m-1 4h1m4-4h1m-1 4h1m-5 10v-5a1 1 0 0 1 1-1h2a1 1 0 0 1 1 1v5m-4 0h4"/>
          </svg>
        </div>
        <div class="stat-info">
          <span class="stat-label">科室总数</span>
          <span class="stat-value">{{ deptCount }}</span>
          <span class="stat-unit">个</span>
        </div>
      </div>

      <div class="stat-card doctor-card">
        <div class="stat-icon-wrapper">
          <svg class="stat-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M19 21v-2a4 4 0 0 0-4-4H9a4 4 0 0 0-4 4v2"/>
            <circle cx="12" cy="7" r="4"/>
          </svg>
        </div>
        <div class="stat-info">
          <span class="stat-label">医生总数</span>
          <span class="stat-value">{{ doctorCount }}</span>
          <span class="stat-unit">人</span>
        </div>
      </div>

      <div class="stat-card reg-card">
        <div class="stat-icon-wrapper">
          <svg class="stat-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M9 5H7a2 2 0 0 0-2 2v12a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2V7a2 2 0 0 0-2-2h-2M9 5a2 2 0 0 0 2 2h2a2 2 0 0 0 2-2M9 5a2 2 0 0 1 2-2h2a2 2 0 0 1 2 2m-6 9 2 2 4-4"/>
          </svg>
        </div>
        <div class="stat-info">
          <span class="stat-label">挂号总数</span>
          <span class="stat-value">{{ regCount }}</span>
          <span class="stat-unit">条</span>
        </div>
      </div>
    </div>

    <!-- 图表统计 -->
    <div class="charts-section">
      <h3 class="section-title">数据统计</h3>
      <div class="charts-row">
        <div class="chart-card">
          <h4 class="chart-title">近七天挂号人数</h4>
          <div class="chart-container" ref="lineChartRef"></div>
        </div>
        <div class="chart-card">
          <h4 class="chart-title">热门科室 Top 5</h4>
          <div class="chart-container" ref="pieChartRef"></div>
        </div>
      </div>
    </div>

    <!-- 最近挂号记录 -->
    <div class="recent-section">
      <div class="recent-header">
        <h3 class="section-title">最近挂号记录</h3>
        <div class="recent-status">
          <span v-if="regLoading" class="loading-tag">
            <span class="loading-dot"></span> 更新中...
          </span>
          <span v-else-if="regError" class="error-tag" @click="loadRecentRegistrations()">
            加载失败，点击重试
          </span>
          <span v-else class="live-tag">
            <span class="live-dot"></span> 实时更新中
          </span>
        </div>
      </div>
      <div class="recent-table">
        <div v-if="regError && recentRegistrations.length === 0" class="empty-state">
          <svg viewBox="0 0 24 24" fill="none" stroke="#94a3b8" stroke-width="1.5" width="48" height="48">
            <circle cx="12" cy="12" r="10"/>
            <line x1="12" y1="8" x2="12" y2="12"/>
            <line x1="12" y1="16" x2="12.01" y2="16"/>
          </svg>
          <p>数据加载失败</p>
          <el-button size="small" @click="loadRecentRegistrations()">重新加载</el-button>
        </div>
        <el-table v-else :data="recentRegistrations" border :height="250" :row-class-name="getRowClassName" v-loading="regLoading && recentRegistrations.length === 0">
          <el-table-column prop="id" label="编号" width="80" />
          <el-table-column prop="patientName" label="患者姓名" min-width="120" show-overflow-tooltip />
          <el-table-column prop="departmentName" label="科室" min-width="120" show-overflow-tooltip />
          <el-table-column prop="doctorName" label="医生" min-width="120" show-overflow-tooltip />
          <el-table-column prop="hospitalName" label="医院" min-width="120" show-overflow-tooltip />
          <el-table-column prop="scheduleDate" label="就诊日期" min-width="120" />
          <el-table-column prop="registrationTime" label="挂号时间" min-width="150" show-overflow-tooltip />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag :type="getStatusType(scope.row.status)">{{ getStatusText(scope.row.status) }}</el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import axios from '../../utils/axios'
import * as echarts from 'echarts'
import AdminLayout from '../../components/AdminLayout.vue'

const router = useRouter()
const POLL_INTERVAL = 5000
const HIGHLIGHT_DURATION = 3000

const userCount = ref(0)
const deptCount = ref(0)
const doctorCount = ref(0)
const regCount = ref(0)
const recentRegistrations = ref([])
const regLoading = ref(false)
const regError = ref(false)
const newRecordIds = ref(new Set())
const lineChartRef = ref(null)
const pieChartRef = ref(null)
let pollingTimer = null
let lineChartInstance = null
let pieChartInstance = null

const currentDate = computed(() => {
  const now = new Date()
  return now.toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' })
})

onMounted(() => {
  loadStats()
  loadRecentRegistrations()
  loadCharts()
  startPolling()
})

onUnmounted(() => {
  stopPolling()
  if (lineChartInstance) {
    lineChartInstance.dispose()
    lineChartInstance = null
  }
  if (pieChartInstance) {
    pieChartInstance.dispose()
    pieChartInstance = null
  }
})

const loadStats = async () => {
  try {
    const [userRes, deptRes, doctorRes, regRes] = await Promise.all([
      axios.get('/user/list'),
      axios.get('/hospital/department/list'),
      axios.get('/hospital/doctor/list'),
      axios.get('/registration/list')
    ])
    userCount.value = userRes.data?.length || 0
    deptCount.value = deptRes.data?.length || 0
    doctorCount.value = doctorRes.data?.length || 0
    regCount.value = regRes.data?.length || 0
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

const loadCharts = async () => {
  // Line chart: 近七天挂号人数
  try {
    const weeklyRes = await axios.get('/registration/stats/weekly')
    const { dates, counts } = weeklyRes.data || {}
    if (lineChartRef.value) {
      lineChartInstance = echarts.init(lineChartRef.value)
      lineChartInstance.setOption({
        tooltip: { trigger: 'axis' },
        grid: { top: 20, right: 20, bottom: 30, left: 40 },
        xAxis: {
          type: 'category',
          data: dates || [],
          axisLine: { lineStyle: { color: '#cbd5e1' } },
          axisLabel: { color: '#64748b' }
        },
        yAxis: {
          type: 'value',
          minInterval: 1,
          axisLine: { show: false },
          axisTick: { show: false },
          axisLabel: { color: '#64748b' },
          splitLine: { lineStyle: { color: '#f1f5f9' } }
        },
        series: [{
          data: counts || [],
          type: 'line',
          smooth: true,
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(74, 105, 189, 0.3)' },
              { offset: 1, color: 'rgba(74, 105, 189, 0.02)' }
            ])
          },
          lineStyle: { color: '#4a69bd', width: 2 },
          itemStyle: { color: '#4a69bd' }
        }]
      })
    }
  } catch (error) {
    console.error('加载近七天挂号统计失败:', error)
  }

  // Pie chart: 热门科室 Top 5
  try {
    const top5Res = await axios.get('/registration/stats/dept-top5')
    const top5Data = top5Res.data || []
    if (pieChartRef.value) {
      pieChartInstance = echarts.init(pieChartRef.value)
      pieChartInstance.setOption({
        tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
        series: [{
          type: 'pie',
          radius: ['45%', '70%'],
          center: ['50%', '50%'],
          label: {
            formatter: '{b}\n{d}%',
            fontSize: 11
          },
          emphasis: {
            label: { fontSize: 14, fontWeight: 'bold' }
          },
          data: top5Data.map(item => ({
            name: item.departmentName,
            value: item.count
          })),
          itemStyle: {
            borderRadius: 4,
            borderColor: '#fff',
            borderWidth: 2
          }
        }]
      })
    }
  } catch (error) {
    console.error('加载热门科室统计失败:', error)
  }
}

const loadRecentRegistrations = async (isPolling = false) => {
  if (!isPolling) {
    regLoading.value = true
    regError.value = false
  }
  try {
    const response = await axios.get('/registration/list')
    const registrations = response.data || []
    const sorted = registrations
      .sort((a, b) => new Date(b.registrationTime || b.createdTime) - new Date(a.registrationTime || a.createdTime))
      .slice(0, 8)

    if (isPolling && recentRegistrations.value.length > 0) {
      const oldIds = new Set(recentRegistrations.value.map(r => r.id))
      const newIds = sorted.filter(r => !oldIds.has(r.id)).map(r => r.id)
      if (newIds.length > 0) {
        highlightNewRecords(newIds)
      }
    }

    recentRegistrations.value = sorted
    regCount.value = registrations.length
    regError.value = false
  } catch (error) {
    console.error('加载最近挂号记录失败:', error)
    if (!isPolling) {
      regError.value = true
    }
  } finally {
    if (!isPolling) {
      regLoading.value = false
    }
  }
}

const startPolling = () => {
  stopPolling()
  pollingTimer = setInterval(() => {
    loadRecentRegistrations(true)
  }, POLL_INTERVAL)
}

const stopPolling = () => {
  if (pollingTimer) {
    clearInterval(pollingTimer)
    pollingTimer = null
  }
}

const highlightNewRecords = (ids) => {
  ids.forEach(id => {
    newRecordIds.value = new Set([...newRecordIds.value, id])
    setTimeout(() => {
      const updated = new Set(newRecordIds.value)
      updated.delete(id)
      newRecordIds.value = updated
    }, HIGHLIGHT_DURATION)
  })
}

const getRowClassName = ({ row }) => {
  return newRecordIds.value.has(row.id) ? 'new-record-row' : ''
}

const getStatusType = (status) => {
  const types = { 1: 'warning', 2: 'primary', 3: 'success', 4: 'danger' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { 1: '已预约', 2: '已签到', 3: '已完成', 4: '已取消' }
  return texts[status] || '未知'
}
</script>

<style scoped>
.page-header {
  margin-bottom: 24px;
}

.page-title {
  margin: 0 0 8px 0;
  font-size: 24px;
  font-weight: 700;
  color: #1a1a2e;
}

.page-subtitle {
  margin: 0;
  font-size: 14px;
  color: #94a3b8;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.stat-icon-wrapper {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.user-card .stat-icon-wrapper {
  background: linear-gradient(135deg, #4a69bd, #6a89cc);
}

.dept-card .stat-icon-wrapper {
  background: linear-gradient(135deg, #56ab2f, #a8e063);
}

.doctor-card .stat-icon-wrapper {
  background: linear-gradient(135deg, #f093fb, #f5576c);
}

.reg-card .stat-icon-wrapper {
  background: linear-gradient(135deg, #4facfe, #00f2fe);
}

.stat-icon {
  width: 28px;
  height: 28px;
  color: #fff;
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-label {
  font-size: 13px;
  color: #94a3b8;
  margin-bottom: 4px;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #1a1a2e;
  line-height: 1.2;
}

.stat-unit {
  font-size: 14px;
  color: #94a3b8;
  margin-top: 2px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a2e;
  margin-bottom: 16px;
}

/* 图表区域 */
.charts-section {
  margin-bottom: 24px;
}

.charts-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.chart-card {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.chart-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.chart-title {
  font-size: 14px;
  font-weight: 600;
  color: #1a1a2e;
  margin: 0 0 12px 0;
}

.chart-container {
  width: 100%;
  height: 280px;
}

.recent-section {
  margin-bottom: 24px;
}

.recent-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.recent-header .section-title {
  margin-bottom: 0;
}

.recent-status {
  display: flex;
  align-items: center;
}

.loading-tag {
  font-size: 12px;
  color: #1a56db;
  display: flex;
  align-items: center;
  gap: 6px;
}

.loading-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #1a56db;
  animation: pulse-dot 1.2s ease-in-out infinite;
}

.live-tag {
  font-size: 12px;
  color: #16a34a;
  display: flex;
  align-items: center;
  gap: 6px;
}

.live-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #16a34a;
  animation: pulse-dot 2s ease-in-out infinite;
}

.error-tag {
  font-size: 12px;
  color: #dc2626;
  cursor: pointer;
  text-decoration: underline;
}

@keyframes pulse-dot {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.3; }
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  gap: 12px;
}

.empty-state p {
  margin: 0;
  font-size: 14px;
  color: #94a3b8;
}

.recent-table {
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

:deep(.el-table) {
  border: none;
}

:deep(.el-table th) {
  background: #f8fafc;
  font-weight: 600;
  color: #64748b;
}

:deep(.el-table td) {
  color: #333;
}

:deep(.new-record-row td) {
  background: #eff6ff !important;
  animation: highlight-fade 3s ease-out forwards;
}

@keyframes highlight-fade {
  0% { background: #dbeafe; }
  100% { background: transparent; }
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .charts-row {
    grid-template-columns: 1fr;
  }
}
</style>