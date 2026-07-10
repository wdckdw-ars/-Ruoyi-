<template>
  <AdminLayout>
    <!-- 页头标题 -->
    <div class="page-header">
      <div class="page-header-icon">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M14 2H6a2 2 0 00-2 2v16a2 2 0 002 2h12a2 2 0 002-2V8z"/>
          <polyline points="14,2 14,8 20,8"/>
          <line x1="16" y1="13" x2="8" y2="13"/>
          <line x1="16" y1="17" x2="8" y2="17"/>
        </svg>
      </div>
      <div class="page-header-text">
        <h2>挂号管理</h2>
        <p>查看和管理所有患者的挂号记录</p>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-row">
      <div class="stat-card">
        <div class="stat-icon" style="background: #eff6ff;">
          <svg viewBox="0 0 24 24" fill="none" stroke="#1a56db" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M14 2H6a2 2 0 00-2 2v16a2 2 0 002 2h12a2 2 0 002-2V8z"/>
            <polyline points="14,2 14,8 20,8"/>
          </svg>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ filteredList.length }}</span>
          <span class="stat-label">挂号总数</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: #fefce8;">
          <svg viewBox="0 0 24 24" fill="none" stroke="#ca8a04" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <circle cx="12" cy="12" r="10"/>
            <polyline points="12,6 12,12 16,14"/>
          </svg>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ filteredList.filter(r => r.status === 1).length }}</span>
          <span class="stat-label">已预约</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: #f0fdf4;">
          <svg viewBox="0 0 24 24" fill="none" stroke="#16a34a" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M22 11.08V12a10 10 0 11-5.93-9.14"/>
            <polyline points="22,4 12,14.01 9,11.01"/>
          </svg>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ filteredList.filter(r => r.status === 3).length }}</span>
          <span class="stat-label">已完成</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: #fef2f2;">
          <svg viewBox="0 0 24 24" fill="none" stroke="#dc2626" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <circle cx="12" cy="12" r="10"/>
            <line x1="15" y1="9" x2="9" y2="15"/>
            <line x1="9" y1="9" x2="15" y2="15"/>
          </svg>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ filteredList.filter(r => r.status === 4).length }}</span>
          <span class="stat-label">已取消</span>
        </div>
      </div>
    </div>

    <!-- 搜索筛选区 -->
    <div class="search-card">
      <div class="search-row">
        <el-input v-model="searchForm.patientName" placeholder="患者姓名" clearable class="search-input" />
        <el-input v-model="searchForm.doctorName" placeholder="医生姓名" clearable class="search-input" />
        <el-input v-model="searchForm.hospitalName" placeholder="医院名称" clearable class="search-input" />
        <el-select v-model="searchForm.departmentId" placeholder="选择科室" clearable class="search-select">
          <el-option v-for="d in departments" :key="d.id" :label="d.departmentName" :value="d.id" />
        </el-select>
        <el-select v-model="searchForm.doctorId" placeholder="选择医生" clearable class="search-select">
          <el-option v-for="d in doctors" :key="d.id" :label="d.doctorName" :value="d.id" />
        </el-select>
        <el-date-picker v-model="searchForm.startDate" type="date" placeholder="开始日期" value-format="YYYY-MM-DD" class="search-date" />
        <el-date-picker v-model="searchForm.endDate" type="date" placeholder="结束日期" value-format="YYYY-MM-DD" class="search-date" />
        <el-select v-model="searchForm.status" placeholder="状态" clearable class="search-select-sm">
          <el-option label="已预约" :value="1" />
          <el-option label="已签到" :value="2" />
          <el-option label="已完成" :value="3" />
          <el-option label="已取消" :value="4" />
        </el-select>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>
    </div>

    <!-- 批量操作栏 -->
    <div class="batch-bar" v-if="selectedRows.length > 0">
      <span>已选择 <strong>{{ selectedRows.length }}</strong> 条记录</span>
      <el-button type="success" size="small" @click="handleBatchComplete">批量完成</el-button>
      <el-button type="danger" size="small" @click="handleBatchDelete">批量删除</el-button>
    </div>

    <!-- 表格卡片 -->
    <div class="content-card">
      <div class="content-card-header">
        <h3>挂号记录列表</h3>
      </div>
      <el-table :data="paginatedList" stripe class="data-table" header-row-class-name="table-header-row"
        @selection-change="handleSelectionChange" ref="tableRef">
        <el-table-column type="selection" width="45" align="center" />
        <el-table-column prop="id" label="挂号ID" width="80" align="center" />
        <el-table-column prop="userId" label="用户ID" width="80" align="center" />
        <el-table-column prop="patientName" label="患者姓名" min-width="100" show-overflow-tooltip />
        <el-table-column prop="departmentName" label="科室" min-width="120" show-overflow-tooltip />
        <el-table-column prop="doctorName" label="医生" min-width="100" show-overflow-tooltip />
        <el-table-column prop="hospitalName" label="所属医院" min-width="120" show-overflow-tooltip />
        <el-table-column prop="scheduleDate" label="就诊日期" width="120" align="center" />
        <el-table-column prop="serialNumber" label="序号" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)" size="small" effect="plain" round>
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="registrationTime" label="挂号时间" min-width="160" show-overflow-tooltip />
        <el-table-column label="操作" width="160" align="center" fixed="right">
          <template #default="scope">
            <el-button v-if="scope.row.status === 1" type="success" size="small" @click="handleComplete(scope.row)">完成</el-button>
            <el-button type="danger" size="small" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="filteredList.length"
          layout="total, sizes, prev, pager, next, jumper"
          background
        />
      </div>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from '../../utils/axios'
import AdminLayout from '../../components/AdminLayout.vue'

const registrations = ref([])
const doctors = ref([])
const departments = ref([])
const selectedRows = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const tableRef = ref(null)

const searchForm = ref({
  patientName: '',
  doctorName: '',
  hospitalName: '',
  departmentId: null,
  doctorId: null,
  startDate: '',
  endDate: '',
  status: null
})

const filteredList = computed(() => {
  let list = registrations.value
  if (searchForm.value.patientName) {
    list = list.filter(r => r.patientName && r.patientName.includes(searchForm.value.patientName))
  }
  if (searchForm.value.doctorName) {
    list = list.filter(r => r.doctorName && r.doctorName.includes(searchForm.value.doctorName))
  }
  if (searchForm.value.hospitalName) {
    list = list.filter(r => r.hospitalName && r.hospitalName.includes(searchForm.value.hospitalName))
  }
  if (searchForm.value.departmentId) {
    list = list.filter(r => r.departmentId === searchForm.value.departmentId)
  }
  if (searchForm.value.doctorId) {
    list = list.filter(r => r.doctorId === searchForm.value.doctorId)
  }
  if (searchForm.value.startDate) {
    list = list.filter(r => r.scheduleDate >= searchForm.value.startDate)
  }
  if (searchForm.value.endDate) {
    list = list.filter(r => r.scheduleDate <= searchForm.value.endDate)
  }
  if (searchForm.value.status !== null && searchForm.value.status !== '') {
    list = list.filter(r => r.status === searchForm.value.status)
  }
  return list
})

const paginatedList = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredList.value.slice(start, start + pageSize.value)
})

onMounted(() => {
  loadRegistrations()
  loadDoctors()
  loadDepartments()
})

const loadRegistrations = async () => {
  try {
    const response = await axios.get('/registration/list')
    if (response.code === 200) {
      registrations.value = response.data.map(r => ({
        ...r,
        registrationTime: r.registrationTime?.replace('T', ' ') || ''
      })).sort((a, b) => a.id - b.id)
    }
  } catch {
    ElMessage.error('加载挂号记录失败')
  }
}

const loadDoctors = async () => {
  try {
    const response = await axios.get('/hospital/doctor/list')
    if (response.code === 200) doctors.value = response.data
  } catch { /* ignore */ }
}

const loadDepartments = async () => {
  try {
    const response = await axios.get('/hospital/department/list')
    if (response.code === 200) departments.value = response.data
  } catch { /* ignore */ }
}

const handleSearch = async () => {
  try {
    const params = {}
    if (searchForm.value.patientName) params.patientName = searchForm.value.patientName
    if (searchForm.value.departmentId) params.departmentId = searchForm.value.departmentId
    if (searchForm.value.doctorId) params.doctorId = searchForm.value.doctorId
    if (searchForm.value.startDate) params.startDate = searchForm.value.startDate
    if (searchForm.value.endDate) params.endDate = searchForm.value.endDate
    if (searchForm.value.status !== null && searchForm.value.status !== '') params.status = searchForm.value.status

    const response = await axios.get('/registration/search', { params })
    if (response.code === 200) {
      registrations.value = response.data.map(r => ({
        ...r,
        registrationTime: r.registrationTime?.replace('T', ' ') || ''
      })).sort((a, b) => a.id - b.id)
      currentPage.value = 1
    }
  } catch {
    ElMessage.error('搜索失败')
  }
}

const handleReset = () => {
  searchForm.value = {
    patientName: '',
    doctorName: '',
    hospitalName: '',
    departmentId: null,
    doctorId: null,
    startDate: '',
    endDate: '',
    status: null
  }
  loadRegistrations()
}

const handleSelectionChange = (rows) => {
  selectedRows.value = rows
}

const handleComplete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定将挂号记录 #${row.id} 标记为"已完成"？`, '操作确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const response = await axios.post(`/registration/complete/${row.id}`)
    if (response.code === 200) {
      ElMessage.success('已完成')
      loadRegistrations()
    }
  } catch (err) {
    if (err !== 'cancel') ElMessage.error('操作失败')
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除挂号记录 #${row.id}？此操作不可恢复。`, '删除确认', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'error'
    })
    const response = await axios.delete(`/registration/delete/${row.id}`)
    if (response.code === 200) {
      ElMessage.success('删除成功')
      loadRegistrations()
    }
  } catch (err) {
    if (err !== 'cancel') ElMessage.error('删除失败')
  }
}

const handleBatchComplete = async () => {
  try {
    await ElMessageBox.confirm(`确定将选中的 ${selectedRows.value.length} 条记录标记为"已完成"？`, '批量操作确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const ids = selectedRows.value.map(r => r.id)
    const response = await axios.post('/registration/batch/complete', { ids })
    if (response.code === 200) {
      ElMessage.success(`成功完成 ${ids.length} 条记录`)
      loadRegistrations()
    }
  } catch (err) {
    if (err !== 'cancel') ElMessage.error('批量操作失败')
  }
}

const handleBatchDelete = async () => {
  try {
    await ElMessageBox.confirm(`确定删除选中的 ${selectedRows.value.length} 条记录？此操作不可恢复。`, '批量删除确认', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'error'
    })
    const ids = selectedRows.value.map(r => r.id)
    const response = await axios.post('/registration/batch/delete', { ids })
    if (response.code === 200) {
      ElMessage.success(`成功删除 ${ids.length} 条记录`)
      loadRegistrations()
    }
  } catch (err) {
    if (err !== 'cancel') ElMessage.error('批量删除失败')
  }
}

const getStatusType = (status) => {
  switch(status) {
    case 1: return 'warning'
    case 2: return 'primary'
    case 3: return 'success'
    case 4: return 'danger'
    default: return 'info'
  }
}

const getStatusText = (status) => {
  switch(status) {
    case 1: return '已预约'
    case 2: return '已签到'
    case 3: return '已完成'
    case 4: return '已取消'
    default: return '未知'
  }
}
</script>

<style scoped>
.page-header { display: flex; align-items: center; gap: 16px; margin-bottom: 24px; }
.page-header-icon { width: 48px; height: 48px; border-radius: 14px; background: linear-gradient(135deg, #1a56db, #2563eb); display: flex; align-items: center; justify-content: center; color: #fff; flex-shrink: 0; }
.page-header-icon svg { width: 24px; height: 24px; }
.page-header-text h2 { margin: 0; font-size: 22px; font-weight: 700; color: #1e293b; }
.page-header-text p { margin: 4px 0 0; font-size: 13px; color: #94a3b8; }

.stats-row { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 16px; margin-bottom: 20px; }
.stat-card { background: #fff; border-radius: 14px; padding: 20px; display: flex; align-items: center; gap: 16px; box-shadow: 0 1px 3px rgba(0,0,0,0.04); }
.stat-card:hover { box-shadow: 0 4px 12px rgba(0,0,0,0.08); }
.stat-icon { width: 48px; height: 48px; border-radius: 12px; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.stat-icon svg { width: 22px; height: 22px; }
.stat-info { display: flex; flex-direction: column; }
.stat-value { font-size: 28px; font-weight: 700; color: #1e293b; line-height: 1.2; }
.stat-label { font-size: 13px; color: #94a3b8; margin-top: 2px; }

.search-card { background: #fff; border-radius: 14px; padding: 20px; margin-bottom: 20px; box-shadow: 0 1px 3px rgba(0,0,0,0.04); }
.search-row { display: flex; flex-wrap: wrap; gap: 12px; align-items: center; }
.search-input { width: 160px; }
.search-select { width: 150px; }
.search-select-sm { width: 110px; }
.search-date { width: 150px; }

.batch-bar { background: #eff6ff; border: 1px solid #bfdbfe; border-radius: 10px; padding: 12px 20px; margin-bottom: 16px; display: flex; align-items: center; gap: 12px; font-size: 14px; color: #1e40af; }

.content-card { background: #fff; border-radius: 16px; padding: 24px; box-shadow: 0 1px 3px rgba(0,0,0,0.04); }
.content-card-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.content-card-header h3 { margin: 0; font-size: 17px; font-weight: 600; color: #1e293b; }

.data-table { border-radius: 10px; overflow: hidden; }
:deep(.table-header-row) th { background: #f8fafc !important; color: #64748b; font-weight: 600; font-size: 13px; border-bottom: 1px solid #e8ecf1; }
:deep(.el-table__row) td { border-bottom: 1px solid #f1f5f9; }
:deep(.el-table--striped .el-table__body tr.el-table__row--striped td) { background: #fafbfc; }

.pagination-wrapper { display: flex; justify-content: flex-end; margin-top: 20px; padding-top: 16px; border-top: 1px solid #f1f5f9; }

@media (max-width: 768px) {
  .stats-row { grid-template-columns: 1fr; }
  .search-row { flex-direction: column; }
  .search-input, .search-select, .search-select-sm, .search-date { width: 100%; }
  .content-card { padding: 16px; }
}
</style>