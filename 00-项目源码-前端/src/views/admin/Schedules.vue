<template>
  <AdminLayout>
    <!-- 页头标题 -->
    <div class="page-header">
      <div class="page-header-icon">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <rect x="3" y="4" width="18" height="18" rx="2" ry="2"/>
          <line x1="16" y1="2" x2="16" y2="6"/>
          <line x1="8" y1="2" x2="8" y2="6"/>
          <line x1="3" y1="10" x2="21" y2="10"/>
        </svg>
      </div>
      <div class="page-header-text">
        <h2>排班管理</h2>
        <p>管理医生排班信息，支持添加、编辑、删除操作</p>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-row">
      <div class="stat-card">
        <div class="stat-icon" style="background: #eff6ff;">
          <svg viewBox="0 0 24 24" fill="none" stroke="#1a56db" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <rect x="3" y="4" width="18" height="18" rx="2" ry="2"/>
            <line x1="16" y1="2" x2="16" y2="6"/>
            <line x1="8" y1="2" x2="8" y2="6"/>
            <line x1="3" y1="10" x2="21" y2="10"/>
          </svg>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ schedules.length }}</span>
          <span class="stat-label">排班总数</span>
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
          <span class="stat-value">{{ activeSchedules }}</span>
          <span class="stat-label">启用排班</span>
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
          <span class="stat-value">{{ disabledSchedules }}</span>
          <span class="stat-label">停用排班</span>
        </div>
      </div>
    </div>

    <!-- 筛选区域 -->
    <div class="filter-bar">
      <div class="filter-row">
        <div class="filter-item">
          <label>医院</label>
          <el-select v-model="filterHospitalId" clearable placeholder="全部医院" @change="onFilterHospitalChange">
            <el-option v-for="h in hospitalList" :key="h.id" :value="h.id" :label="h.hospitalName" />
          </el-select>
        </div>
        <div class="filter-item">
          <label>科室</label>
          <el-select v-model="filterDepartmentId" clearable placeholder="全部科室" @change="onFilterDepartmentChange">
            <el-option v-for="d in filterDepartmentOptions" :key="d.id" :value="d.id" :label="d.departmentName" />
          </el-select>
        </div>
        <div class="filter-item">
          <label>医生</label>
          <el-select v-model="filterDoctorId" clearable placeholder="全部医生" @change="onFilterDoctorChange">
            <el-option v-for="d in filterDoctorOptions" :key="d.id" :value="d.id" :label="d.doctorName" />
          </el-select>
        </div>
      </div>
    </div>

    <!-- 表格卡片 -->
    <div class="content-card">
      <div class="content-card-header">
        <h3>排班列表</h3>
        <el-button type="primary" class="btn-primary" @click="openAddModal">+ 添加排班</el-button>
      </div>
      <el-table :data="paginatedList" stripe class="data-table" header-row-class-name="table-header-row">
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column label="医生" min-width="120" show-overflow-tooltip>
          <template #default="scope">
            {{ getDoctorName(scope.row.doctorId) }}
          </template>
        </el-table-column>
        <el-table-column label="科室" min-width="140" show-overflow-tooltip>
          <template #default="scope">
            {{ getDeptName(scope.row.departmentId) }}
          </template>
        </el-table-column>
        <el-table-column label="所属医院" min-width="140" show-overflow-tooltip>
          <template #default="scope">
            {{ getHospitalName(scope.row) }}
          </template>
        </el-table-column>
        <el-table-column prop="scheduleDate" label="日期" min-width="120" show-overflow-tooltip />
        <el-table-column label="排班" width="120" align="center">
          <template #default="scope">
            <el-tag size="small" effect="plain" type="info" round>{{ getTimeSlotLabel(scope.row) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalSlots" label="总号源" width="90" align="center" />
        <el-table-column prop="availableSlots" label="剩余号源" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.availableSlots > 0 ? 'success' : 'warning'" size="small" effect="plain" round>
              {{ scope.row.availableSlots }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'" size="small" effect="plain" round>
              {{ scope.row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="170" align="center">
          <template #default="scope">
            <el-button type="primary" link size="small" @click="editSchedule(scope.row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="deleteSchedule(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          :total="filteredSchedules.length"
          layout="total, sizes, prev, pager, next, jumper"
          background
        />
      </div>
    </div>

    <!-- 对话框中 -->
    <el-dialog :title="form.id ? '编辑排班' : '添加排班'" v-model="showAddModal" width="520px" class="custom-dialog" :close-on-click-modal="false" center>
      <el-form :model="form" label-width="80px" class="dialog-form">
        <el-form-item label="医生">
          <el-select v-model="form.doctorId" style="width:100%" placeholder="请选择医生">
            <el-option v-for="doctor in doctors" :key="doctor.id" :value="doctor.id" :label="doctor.doctorName" />
          </el-select>
        </el-form-item>
        <el-form-item label="科室">
          <el-select v-model="form.departmentId" style="width:100%" placeholder="选择医生后自动填充" disabled>
            <el-option v-for="dept in departments" :key="dept.id" :value="dept.id" :label="dept.departmentName" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker v-model="form.scheduleDate" type="date" style="width:100%" placeholder="请选择日期" value-format="yyyy-MM-dd" />
        </el-form-item>
        <el-form-item label="时间段" prop="timeSlot">
          <el-select v-model="form.timeSlot" style="width:100%" placeholder="请选择时间段">
            <el-option label="上午 (08:00-12:00)" value="morning" />
            <el-option label="下午 (13:00-17:00)" value="afternoon" />
            <el-option label="全天 (08:00-17:00)" value="fullDay" />
          </el-select>
        </el-form-item>
        <el-form-item label="总号源数">
          <div class="computed-slots">
            <span class="slots-value">{{ computedTotalSlots }}</span>
            <span class="slots-hint">（根据时间段自动计算）</span>
          </div>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width:100%">
            <el-option :value="1" label="启用" />
            <el-option :value="0" label="禁用" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showAddModal = false">取消</el-button>
          <el-button type="primary" class="btn-primary" @click="saveSchedule">保存</el-button>
        </div>
      </template>
    </el-dialog>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from '../../utils/axios'
import AdminLayout from '../../components/AdminLayout.vue'

const schedules = ref([])
const doctors = ref([])
const departments = ref([])
const hospitalList = ref([])
const hospitalDeptLinks = ref([])
const showAddModal = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)

const filterHospitalId = ref(null)
const filterDepartmentId = ref(null)
const filterDoctorId = ref(null)

const form = ref({
  id: null,
  hospitalId: null,
  doctorId: null,
  departmentId: null,
  scheduleDate: '',
  timeSlot: '',
  totalSlots: 0,
  status: 1
})

// 时间段 → 号源配置
const timeSlotMap = {
  morning: { startTime: '08:00:00', endTime: '12:00:00', totalSlots: 8 },
  afternoon: { startTime: '13:00:00', endTime: '17:00:00', totalSlots: 8 },
  fullDay: { startTime: '08:00:00', endTime: '17:00:00', totalSlots: 16 }
}

const computedTotalSlots = computed(() => {
  const s = timeSlotMap[form.value.timeSlot]
  return s ? s.totalSlots : 0
})

const activeSchedules = computed(() => schedules.value.filter(s => s.status === 1).length)
const disabledSchedules = computed(() => schedules.value.filter(s => s.status === 0).length)

// 筛选科室：按选中医院过滤
const filterDepartmentOptions = computed(() => {
  if (!filterHospitalId.value) return departments.value
  const linkedDeptIds = hospitalDeptLinks.value
    .filter(link => link.hospitalId === filterHospitalId.value)
    .map(link => link.departmentId)
  return departments.value.filter(d => linkedDeptIds.includes(d.id))
})

// 筛选医生：按选中医院 + 科室过滤
const filterDoctorOptions = computed(() => {
  let list = doctors.value
  if (filterHospitalId.value) {
    list = list.filter(d => d.hospitalId === filterHospitalId.value)
  }
  if (filterDepartmentId.value) {
    list = list.filter(d => d.departmentId === filterDepartmentId.value)
  }
  return list
})

// 排班列表筛选
const filteredSchedules = computed(() => {
  let list = schedules.value
  if (filterDepartmentId.value) {
    list = list.filter(s => s.departmentId === filterDepartmentId.value)
  }
  if (filterDoctorId.value) {
    list = list.filter(s => s.doctorId === filterDoctorId.value)
  }
  if (filterHospitalId.value && !filterDoctorId.value && !filterDepartmentId.value) {
    // 仅按医院筛选：医生属于该医院的排班
    const doctorIdsInHospital = doctors.value
      .filter(d => d.hospitalId === filterHospitalId.value)
      .map(d => d.id)
    list = list.filter(s => doctorIdsInHospital.includes(s.doctorId))
  }
  return list
})

const paginatedList = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredSchedules.value.slice(start, start + pageSize.value)
})

// 筛选联动
const onFilterHospitalChange = () => {
  // 科室仅保留关联当前医院的
  if (filterDepartmentId.value) {
    const linkedDeptIds = hospitalDeptLinks.value
      .filter(link => link.hospitalId === filterHospitalId.value)
      .map(link => link.departmentId)
    if (!linkedDeptIds.includes(filterDepartmentId.value)) {
      filterDepartmentId.value = null
    }
  }
  filterDoctorId.value = null
  currentPage.value = 1
}

const onFilterDepartmentChange = () => {
  filterDoctorId.value = null
  currentPage.value = 1
}

const onFilterDoctorChange = () => {
  currentPage.value = 1
}

watch(() => form.value.doctorId, (newDoctorId) => {
  if (newDoctorId) {
    const doctor = doctors.value.find(d => d.id === newDoctorId)
    if (doctor) {
      form.value.departmentId = doctor.departmentId
      form.value.hospitalId = doctor.hospitalId
    }
  } else {
    form.value.departmentId = null
    form.value.hospitalId = null
  }
})

onMounted(() => {
  loadSchedules()
  Promise.all([loadDoctors(), loadDepartments(), loadHospitals(), loadDeptLinks()])
})

const loadSchedules = async () => {
  try {
    const response = await axios.get('/schedule/list')
    if (response.code === 200) {
      schedules.value = (response.data || []).sort((a, b) => a.id - b.id)
    }
  } catch (error) {
    console.error('加载排班列表失败:', error)
    ElMessage.error('加载排班列表失败')
  }
}

const loadDoctors = async () => {
  try {
    const response = await axios.get('/hospital/doctor/list')
    if (response.code === 200) doctors.value = (response.data || []).sort((a, b) => a.id - b.id)
  } catch { /* ignore */ }
}

const loadDepartments = async () => {
  try {
    const response = await axios.get('/hospital/department/list')
    if (response.code === 200) departments.value = (response.data || []).sort((a, b) => a.id - b.id)
  } catch { /* ignore */ }
}

const loadHospitals = async () => {
  try {
    const response = await axios.get('/hospital/hospital/list')
    if (response.code === 200) hospitalList.value = response.data
  } catch { /* ignore */ }
}

const loadDeptLinks = async () => {
  try {
    const response = await axios.get('/hospital/department/link/list')
    if (response.code === 200) hospitalDeptLinks.value = response.data || []
  } catch { /* ignore */ }
}

const getHospitalName = (schedule) => {
  const doctor = doctors.value.find(d => d.id === schedule.doctorId)
  if (!doctor) return ''
  const h = hospitalList.value.find(h => h.id === doctor.hospitalId)
  return h ? h.hospitalName : ''
}

const getDoctorName = (doctorId) => {
  const doctor = doctors.value.find(d => d.id === doctorId)
  return doctor ? doctor.doctorName : ''
}

const getDeptName = (departmentId) => {
  const dept = departments.value.find(d => d.id === departmentId)
  return dept ? dept.departmentName : ''
}

const getTimeSlotFromSchedule = (schedule) => {
  if (schedule.startTime === '08:00:00' && schedule.endTime === '12:00:00') return 'morning'
  if (schedule.startTime === '13:00:00' && schedule.endTime === '17:00:00') return 'afternoon'
  if (schedule.startTime === '08:00:00' && schedule.endTime === '17:00:00') return 'fullDay'
  return ''
}

const getTimeSlotLabel = (schedule) => {
  if (schedule.startTime === '08:00:00' && schedule.endTime === '12:00:00') return '上午'
  if (schedule.startTime === '13:00:00' && schedule.endTime === '17:00:00') return '下午'
  if (schedule.startTime === '08:00:00' && schedule.endTime === '17:00:00') return '全天'
  return '未知'
}

const openAddModal = () => {
  form.value = {
    id: null,
    hospitalId: null,
    doctorId: null,
    departmentId: null,
    scheduleDate: '',
    timeSlot: '',
    totalSlots: 0,
    status: 1
  }
  showAddModal.value = true
}

const editSchedule = (schedule) => {
  form.value = {
    ...schedule,
    timeSlot: getTimeSlotFromSchedule(schedule)
  }
  showAddModal.value = true
}

const saveSchedule = async () => {
  try {
    const slotInfo = timeSlotMap[form.value.timeSlot]
    if (!slotInfo) {
      ElMessage.warning('请选择时间段')
      return
    }

    // 从医生推导 hospitalId
    const doctor = doctors.value.find(d => d.id === form.value.doctorId)
    const hospitalId = doctor ? doctor.hospitalId : null

    const payload = {
      ...form.value,
      hospitalId,
      startTime: slotInfo.startTime,
      endTime: slotInfo.endTime,
      totalSlots: slotInfo.totalSlots
    }

    if (form.value.id) {
      // 编辑：保留现有 availableSlots
      await axios.put('/schedule/update', payload)
      ElMessage.success('排班更新成功')
    } else {
      // 新增：号源全满
      payload.availableSlots = slotInfo.totalSlots
      await axios.post('/schedule/add', payload)
      ElMessage.success('排班添加成功')
    }
    showAddModal.value = false
    loadSchedules()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  }
}

const deleteSchedule = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该排班吗？删除后将无法恢复。', '确认删除', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await axios.delete(`/schedule/delete/${id}`)
    ElMessage.success('删除成功')
    loadSchedules()
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      ElMessage.error(error.response?.data?.message || '删除失败')
    }
  }
}
</script>

<style scoped>
.page-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
}

.page-header-icon {
  width: 48px;
  height: 48px;
  border-radius: 14px;
  background: linear-gradient(135deg, #1a56db, #2563eb);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.page-header-icon svg {
  width: 24px;
  height: 24px;
}

.page-header-text h2 {
  margin: 0;
  font-size: 22px;
  font-weight: 700;
  color: #1e293b;
}

.page-header-text p {
  margin: 4px 0 0;
  font-size: 13px;
  color: #94a3b8;
}

.stats-row {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
  margin-bottom: 20px;
}

.stat-card {
  background: #fff;
  border-radius: 14px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  transition: box-shadow 0.2s;
}

.stat-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-icon svg {
  width: 22px;
  height: 22px;
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #1e293b;
  line-height: 1.2;
}

.stat-label {
  font-size: 13px;
  color: #94a3b8;
  margin-top: 2px;
}

/* 筛选条 */
.filter-bar {
  background: #fff;
  border-radius: 12px;
  padding: 16px 20px;
  margin-bottom: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
}

.filter-row {
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
  align-items: center;
}

.filter-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.filter-item label {
  font-size: 13px;
  font-weight: 600;
  color: #475569;
  white-space: nowrap;
}

.filter-item .el-select {
  width: 200px;
}

.content-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
}

.content-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.content-card-header h3 {
  margin: 0;
  font-size: 17px;
  font-weight: 600;
  color: #1e293b;
}

.data-table {
  border-radius: 10px;
  overflow: hidden;
}

:deep(.table-header-row) th {
  background: #f8fafc !important;
  color: #64748b;
  font-weight: 600;
  font-size: 13px;
  border-bottom: 1px solid #e8ecf1;
}

:deep(.el-table__row) td {
  border-bottom: 1px solid #f1f5f9;
}

:deep(.el-table--striped .el-table__body tr.el-table__row--striped td) {
  background: #fafbfc;
}

.btn-primary {
  background: linear-gradient(135deg, #1a56db, #2563eb) !important;
  border: none !important;
  border-radius: 8px !important;
  font-weight: 500;
  transition: all 0.2s;
}

.pagination-wrapper { display: flex; justify-content: flex-end; margin-top: 20px; padding-top: 16px; border-top: 1px solid #f1f5f9; }

.btn-primary:hover {
  background: linear-gradient(135deg, #1e40af, #1a56db) !important;
  box-shadow: 0 4px 12px rgba(26, 86, 219, 0.35);
}

:deep(.custom-dialog) {
  border-radius: 16px;
  overflow: hidden;
}

:deep(.custom-dialog .el-dialog__header) {
  background: linear-gradient(135deg, #1a56db, #2563eb);
  padding: 18px 24px;
  margin: 0;
}

:deep(.custom-dialog .el-dialog__title) {
  color: #fff;
  font-size: 17px;
  font-weight: 600;
}

:deep(.custom-dialog .el-dialog__headerbtn .el-dialog__close) {
  color: #fff;
}

:deep(.custom-dialog .el-dialog__body) {
  padding: 28px 24px 12px;
}

.dialog-form {
  padding: 0;
}

:deep(.dialog-form .el-form-item__label) {
  color: #64748b;
  font-weight: 500;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding-top: 8px;
}

/* 号源数展示 */
.computed-slots {
  display: flex;
  align-items: baseline;
  gap: 6px;
}
.slots-value {
  font-size: 24px;
  font-weight: 700;
  color: #1a56db;
  line-height: 1;
}
.slots-hint {
  font-size: 12px;
  color: #94a3b8;
}

@media (max-width: 768px) {
  .stats-row {
    grid-template-columns: 1fr;
  }

  .content-card {
    padding: 16px;
  }

  .filter-row {
    flex-direction: column;
    gap: 12px;
  }

  .filter-item .el-select {
    width: 100%;
  }
}
</style>