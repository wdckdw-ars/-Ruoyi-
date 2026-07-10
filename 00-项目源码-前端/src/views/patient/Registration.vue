00-项目源码-前端<template>
  <div class="registration-page">
    <PatientHeader />

    <!-- 侧边栏 + 内容区 -->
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
          <router-link to="/patient/registration" class="nav-item active">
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
        <!-- 步骤指示器 - Element Plus Steps -->
        <el-steps :active="currentStep" align-center class="reg-steps" finish-status="success">
          <el-step title="选择科室" />
          <el-step title="选择医院" />
          <el-step title="选择医生" />
          <el-step title="确认挂号" />
        </el-steps>

        <!-- Step 0: 选择科室 -->
        <div v-if="currentStep === 0" class="step-content">
          <div class="content-header">
            <h2 class="content-title">选择就诊科室</h2>
            <p class="content-subtitle">请选择您需要就诊的科室</p>
          </div>
          <div class="dept-grid">
            <div
              v-for="dept in departments"
              :key="dept.id"
              class="dept-card"
              :class="{ selected: selectedDept === dept.id }"
              @click="selectDepartment(dept)"
            >
              <div class="dept-icon" :style="{ background: deptColors[dept.id % deptColors.length] }">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M19 21V5a2 2 0 0 0-2-2H7a2 2 0 0 0-2 2v16m14 0h2m-2 0h-5m-9 0H3m2 0h5M9 7h1m-1 4h1m4-4h1m-1 4h1m-5 10v-5a1 1 0 0 1 1-1h2a1 1 0 0 1 1 1v5m-4 0h4"/>
                </svg>
              </div>
              <div class="dept-info">
                <span class="dept-name">{{ dept.departmentName }}</span>
                <span class="dept-desc">{{ dept.description || '专业医疗服务' }}</span>
              </div>
              <div class="dept-arrow">&#8250;</div>
            </div>
          </div>
          <div v-if="departments.length === 0" class="empty-state">
            <el-empty description="暂无可用科室" />
          </div>
        </div>

        <!-- Step 1: 选择医院 -->
        <div v-if="currentStep === 1" class="step-content">
          <div class="content-header-with-back">
            <div>
              <h2 class="content-title">选择就诊医院</h2>
              <p class="content-subtitle">科室：{{ selectedDeptName }}</p>
            </div>
            <el-button @click="prevStep" class="prev-btn-inline">
              <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2"><polyline points="15 18 9 12 15 6"/></svg>
              上一步
            </el-button>
          </div>
          <div class="dept-intro" v-if="selectedDeptDesc">
            <p class="dept-intro-text">{{ selectedDeptDesc }}</p>
          </div>
          <!-- 医院搜索 -->
          <div class="hospital-search-bar">
            <el-input v-model="hospitalSearch" placeholder="搜索医院名称/等级/特色科室" clearable class="hospital-search-input" @clear="hospitalSearch = ''">
              <template #prefix>
                <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="#94a3b8" stroke-width="2"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
              </template>
            </el-input>
            <el-select v-model="hospitalSearchLevel" placeholder="医院等级" clearable class="hospital-level-select">
              <el-option label="三级甲等" value="三级甲等" />
              <el-option label="三级乙等" value="三级乙等" />
              <el-option label="二级甲等" value="二级甲等" />
            </el-select>
          </div>
          <div class="hospital-grid">
            <div
              v-for="h in filteredHospitals"
              :key="h.id"
              class="hospital-card"
              :class="{ selected: selectedHospital === h.id }"
              @click="selectHospitalAndNext(h)"
            >
              <div class="hosp-card-avatar">{{ h.hospitalName?.charAt(0) }}</div>
              <div class="hosp-card-info">
                <span class="hosp-card-name">{{ h.hospitalName }}</span>
                <span class="hosp-card-level">{{ h.level }}</span>
              </div>
              <div class="hosp-card-arrow">&#8250;</div>
            </div>
          </div>
          <div v-if="filteredHospitals.length === 0" class="empty-state">
            <el-empty description="暂无匹配医院" />
          </div>
        </div>

        <!-- Step 2: 选择医生 -->
        <div v-if="currentStep === 2" class="step-content">
          <div class="content-header-with-back">
            <div>
              <h2 class="content-title">选择医生</h2>
              <p class="content-subtitle">科室：{{ selectedDeptName }} | 医院：{{ selectedHospitalName }}</p>
            </div>
            <el-button @click="prevStep" class="prev-btn-inline">
              <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2"><polyline points="15 18 9 12 15 6"/></svg>
              上一步
            </el-button>
          </div>
          <div class="doctor-grid">
            <div
              v-for="doctor in doctors"
              :key="doctor.id"
              class="doctor-card"
            >
              <div class="doctor-card-top">
                <div class="doctor-avatar">
                  <el-avatar :size="64" icon="User" />
                </div>
                <div class="doctor-meta">
                  <span class="doctor-name">{{ doctor.doctorName }}</span>
                  <span class="doctor-title">{{ doctor.title }}</span>
                  <span class="doctor-hospital">{{ doctor.hospitalName || selectedHospitalName }}</span>
                </div>
              </div>
              <div class="doctor-card-body">
                <p class="doctor-desc">{{ doctor.description || '经验丰富，医术精湛' }}</p>
              </div>
              <div class="doctor-card-footer">
                <el-button class="doctor-btn-detail" @click="showDoctorDetail(doctor)">详细信息</el-button>
                <el-button type="primary" class="doctor-btn-register" @click="selectDoctorAndNext(doctor)">预约挂号</el-button>
              </div>
            </div>
          </div>
          <div v-if="doctors.length === 0" class="empty-state">
            <el-empty description="该科室暂无医生" />
          </div>
        </div>

        <!-- Step 3: 确认挂号 -->
        <div v-if="currentStep === 3" class="step-content">
          <div class="content-header-with-back">
            <div>
              <h2 class="content-title">确认挂号信息</h2>
              <p class="content-subtitle">医生：{{ selectedDoctorName }} | 科室：{{ selectedDeptName }}</p>
            </div>
            <el-button @click="prevStep" class="prev-btn-inline">
              <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2"><polyline points="15 18 9 12 15 6"/></svg>
              上一步
            </el-button>
          </div>

          <!-- 时间段卡片（上午/下午） -->
          <div class="time-period-section">
            <h3 class="sub-title">选择就诊时间段</h3>
            <div class="period-cards">
              <div class="period-card" :class="{ selected: selectedPeriod === 'AM' }" @click="selectPeriod('AM')">
                <div class="period-icon">☀️</div>
                <div class="period-text">
                  <span class="period-label">上午</span>
                  <span class="period-time">8:00 - 12:00</span>
                </div>
                <span class="period-slots">剩余 {{ amSlots }} 号</span>
              </div>
              <div class="period-card" :class="{ selected: selectedPeriod === 'PM' }" @click="selectPeriod('PM')">
                <div class="period-icon">🌙</div>
                <div class="period-text">
                  <span class="period-label">下午</span>
                  <span class="period-time">13:00 - 16:00</span>
                </div>
                <span class="period-slots">剩余 {{ pmSlots }} 号</span>
              </div>
            </div>
          </div>

          <!-- 确认按钮 -->
          <div class="confirm-section" v-if="selectedTimeSlotId">
            <div class="selected-time-info">
              已选择：<strong>{{ selectedTimeSlotText }}</strong>
            </div>
            <el-button type="primary" size="large" class="confirm-btn" @click="confirmRegistration">确认挂号</el-button>
          </div>
        </div>
      </main>
    </div>

    <!-- 医生详情弹窗 -->
    <el-dialog v-model="showDoctorDetailDialog" :title="detailDoctor?.doctorName" width="480px" center>
      <div v-if="detailDoctor" class="doctor-detail-content">
        <div class="detail-avatar">
          <el-avatar :size="80" icon="User" />
        </div>
        <div class="detail-info">
          <div class="detail-row"><span class="dl">姓名</span><span class="dv">{{ detailDoctor.doctorName }}</span></div>
          <div class="detail-row"><span class="dl">职称</span><span class="dv">{{ detailDoctor.title }}</span></div>
          <div class="detail-row"><span class="dl">科室</span><span class="dv">{{ detailDoctor.departmentName || selectedDeptName }}</span></div>
          <div class="detail-row"><span class="dl">医院</span><span class="dv">{{ detailDoctor.hospitalName || selectedHospitalName }}</span></div>
          <div class="detail-row"><span class="dl">简介</span><span class="dv">{{ detailDoctor.description || '暂无简介' }}</span></div>
          <div class="detail-row"><span class="dl">电话</span><span class="dv">{{ detailDoctor.phone || '暂无' }}</span></div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showDoctorDetailDialog = false">关闭</el-button>
        <el-button type="primary" @click="selectDoctorAndNext(detailDoctor); showDoctorDetailDialog = false">预约挂号</el-button>
      </template>
    </el-dialog>

    <!-- 时间段选择弹窗 -->
    <el-dialog v-model="showTimeSlotsDialog" :title="'选择' + (selectedPeriod === 'AM' ? '上午' : '下午') + '具体时间'" width="420px">
      <div class="time-slot-grid">
        <div
          v-for="slot in currentPeriodSlots"
          :key="slot.key"
          class="time-slot-item"
          :class="{ selected: selectedTimeSlotId === slot.key, booked: slot.booked }"
          @click="!slot.booked && selectTimeSlot(slot)"
        >
          <span class="slot-time">{{ slot.label }}</span>
          <span class="slot-status" v-if="slot.booked">已预约</span>
          <span class="slot-status free" v-else>可预约</span>
        </div>
      </div>
      <template #footer>
        <el-button @click="showTimeSlotsDialog = false">关闭</el-button>
        <el-button type="primary" @click="showTimeSlotsDialog = false" :disabled="!selectedTimeSlotId">确定</el-button>
      </template>
    </el-dialog>

    <!-- 挂号成功通知弹窗 -->
    <el-dialog v-model="showSuccessDialog" title="挂号成功" width="420px" center :close-on-click-modal="false">
      <div class="success-dialog-content">
        <div class="success-icon-wrapper">
          <svg viewBox="0 0 80 80" width="80" height="80" fill="none">
            <circle cx="40" cy="40" r="38" fill="#ecfdf5" stroke="#10b981" stroke-width="2"/>
            <path d="M24 40l10 10 22-22" stroke="#10b981" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </div>
        <p class="success-msg">您的挂号已提交成功！</p>
        <div class="success-details">
          <div class="detail-row">
            <span class="detail-label">科室</span>
            <span class="detail-value">{{ selectedDeptName }}</span>
          </div>
          <div class="detail-row">
            <span class="detail-label">医生</span>
            <span class="detail-value">{{ selectedDoctorName }}</span>
          </div>
          <div class="detail-row">
            <span class="detail-label">就诊时间</span>
            <span class="detail-value">{{ successScheduleInfo }}</span>
          </div>
          <div class="detail-row">
            <span class="detail-label">挂号时间</span>
            <span class="detail-value">{{ successRegTime }}</span>
          </div>
        </div>
        <p class="success-tip">请提前30分钟到达医院，携带有效身份证件</p>
      </div>
      <template #footer>
        <el-button @click="resetAll">继续挂号</el-button>
        <el-button type="primary" @click="goMyRegistrations">查看我的挂号</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import PatientHeader from '../../components/PatientHeader.vue'
import axios from '../../utils/axios'

const router = useRouter()
const route = useRoute()
const currentStep = ref(0)
const departments = ref([])
const doctors = ref([])
const schedules = ref([])
const hospitals = ref([])
const hospitalSearch = ref('')
const hospitalSearchLevel = ref('')
const selectedDept = ref(null)
const selectedDeptName = ref('')
const selectedDeptDesc = ref('')
const selectedHospital = ref(null)
const selectedHospitalName = ref('')
const selectedDoctor = ref(null)
const selectedDoctorName = ref('')
const loading = ref(false)

// 医生详情弹窗
const showDoctorDetailDialog = ref(false)
const detailDoctor = ref(null)

// 时间段相关
const selectedPeriod = ref(null)
const selectedTimeSlotId = ref(null)
const selectedTimeSlotText = ref('')
const showTimeSlotsDialog = ref(false)
const registeredSlotKeys = ref([])

// 成功通知弹窗
const showSuccessDialog = ref(false)
const successScheduleInfo = ref('')
const successRegTime = ref('')

const deptColors = [
  'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
  'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
  'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
  'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)',
  'linear-gradient(135deg, #fa709a 0%, #fee140 100%)',
  'linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%)',
  'linear-gradient(135deg, #fccb90 0%, #d57eeb 100%)',
  'linear-gradient(135deg, #e0c3fc 0%, #8ec5fc 100%)'
]

// 时间段计算
const amSlots = computed(() => {
  if (schedules.value.length === 0) return 0
  const total = 8
  const booked = registeredSlotKeys.value.filter(k => k.startsWith('AM')).length
  return Math.max(0, total - booked)
})
const pmSlots = computed(() => {
  if (schedules.value.length === 0) return 0
  const total = 6
  const booked = registeredSlotKeys.value.filter(k => k.startsWith('PM')).length
  return Math.max(0, total - booked)
})

const currentPeriodSlots = computed(() => {
  if (selectedPeriod.value === 'AM') {
    return Array.from({length: 8}, (_, i) => {
      const hour = 8 + Math.floor(i / 2)
      const min = (i % 2) * 30
      const timeStr = `${String(hour).padStart(2,'0')}:${String(min).padStart(2,'0')}`
      const key = `AM-${timeStr}`
      return { key, label: `${timeStr}-${i%2===0 ? String(hour).padStart(2,'0')+':30' : String(hour+1).padStart(2,'0')+':00'}`, booked: registeredSlotKeys.value.includes(key) }
    })
  } else {
    return Array.from({length: 6}, (_, i) => {
      const hour = 13 + Math.floor(i / 2)
      const min = (i % 2) * 30
      const timeStr = `${String(hour).padStart(2,'0')}:${String(min).padStart(2,'0')}`
      const key = `PM-${timeStr}`
      const endHour = i%2===0 ? String(hour).padStart(2,'0')+':30' : String(hour+1).padStart(2,'0')+':00'
      return { key, label: `${timeStr}-${endHour}`, booked: registeredSlotKeys.value.includes(key) }
    })
  }
})

onMounted(() => {
  loadDepartments()
  loadHospitals()
})

const loadHospitals = async (departmentId) => {
  try {
    const params = {}
    if (departmentId) {
      params.departmentId = departmentId
    }
    const response = await axios.get('/hospital/hospital/list', { params })
    if (response.code === 200) {
      hospitals.value = response.data || []
      const hospitalId = route.query.hospitalId
      if (hospitalId) {
        const found = hospitals.value.find(h => String(h.id) === String(hospitalId))
        if (found) {
          selectedHospital.value = found.id
          selectedHospitalName.value = found.hospitalName
        }
      }
    }
  } catch { /* ignore */ }
}

const filteredHospitals = computed(() => {
  let list = hospitals.value
  if (hospitalSearch.value) {
    const kw = hospitalSearch.value.toLowerCase()
    list = list.filter(h =>
      (h.hospitalName && h.hospitalName.toLowerCase().includes(kw)) ||
      (h.address && h.address.toLowerCase().includes(kw)) ||
      (h.level && h.level.toLowerCase().includes(kw))
    )
  }
  if (hospitalSearchLevel.value) {
    list = list.filter(h => h.level === hospitalSearchLevel.value)
  }
  return list
})

const loadDepartments = async () => {
  try {
    const response = await axios.get('/hospital/department/active-list')
    if (response.code === 200) {
      departments.value = response.data || []
    }
  } catch (error) {
    ElMessage.error('加载科室列表失败')
  }
}

const selectDepartment = async (dept) => {
  selectedDept.value = dept.id
  selectedDeptName.value = dept.departmentName
  selectedDeptDesc.value = dept.description || ''
  // 根据所选科室加载拥有该科室的医院
  await loadHospitals(dept.id)
  currentStep.value = 1
}

const selectHospitalAndNext = async (hospital) => {
  if (!selectedDept.value) {
    ElMessage.warning('请先选择科室')
    return
  }
  selectedHospital.value = hospital.id
  selectedHospitalName.value = hospital.hospitalName
  ElMessage.success(`已选择：${hospital.hospitalName}`)
  try {
    const response = await axios.get('/hospital/doctor/list', {
      params: { hospitalId: hospital.id, departmentId: selectedDept.value }
    })
    if (response.code === 200) {
      doctors.value = response.data || []
      if (doctors.value.length === 0) {
        ElMessage.info('该医院该科室暂无医生')
      }
    }
  } catch (error) {
    console.error('加载医生失败:', error)
    ElMessage.error('加载医生列表失败：' + (error.response?.data?.message || error.message))
  }
  currentStep.value = 2
}

const selectDoctorAndNext = async (doctor) => {
  selectedDoctor.value = doctor.id
  selectedDoctorName.value = doctor.doctorName
  try {
    const response = await axios.get('/schedule/list', { params: { doctorId: doctor.id } })
    if (response.code === 200) {
      schedules.value = response.data || []
    }
  } catch (error) {
    ElMessage.error('加载排班信息失败')
  }
  await loadRegisteredSlots(doctor.id)
  currentStep.value = 3
}

const prevStep = () => {
  if (currentStep.value === 1) {
    currentStep.value = 0
    selectedDept.value = null
    selectedDeptName.value = ''
    selectedDeptDesc.value = ''
  } else if (currentStep.value === 2) {
    currentStep.value = 1
    selectedHospital.value = null
    selectedHospitalName.value = ''
    doctors.value = []
  } else if (currentStep.value === 3) {
    currentStep.value = 2
    selectedDoctor.value = null
    selectedDoctorName.value = ''
    selectedPeriod.value = null
    selectedTimeSlotId.value = null
    selectedTimeSlotText.value = ''
    schedules.value = []
  }
}

const showDoctorDetail = (doctor) => {
  detailDoctor.value = doctor
  showDoctorDetailDialog.value = true
}

const selectPeriod = (period) => {
  selectedPeriod.value = period
  selectedTimeSlotId.value = null
  selectedTimeSlotText.value = ''
  showTimeSlotsDialog.value = true
}

const selectTimeSlot = (slot) => {
  selectedTimeSlotId.value = slot.key
  selectedTimeSlotText.value = slot.label
}

const loadRegisteredSlots = async (doctorId) => {
  try {
    const response = await axios.get('/registration/registered-slots', { params: { doctorId } })
    if (response.code === 200) {
      registeredSlotKeys.value = response.data || []
    }
  } catch { /* ignore */ }
}

const confirmRegistration = async () => {
  if (!selectedTimeSlotId.value) {
    ElMessage.warning('请先选择就诊时间')
    return
  }

  try {
    await ElMessageBox.confirm(
      `确认挂号？\n科室：${selectedDeptName.value}\n医院：${selectedHospitalName.value}\n医生：${selectedDoctorName.value}\n时间：${selectedTimeSlotText.value}`,
      '确认挂号',
      { confirmButtonText: '确认', cancelButtonText: '取消', type: 'info' }
    )
  } catch { return }

  loading.value = true
  try {
    const response = await axios.post('/registration/create', {
      scheduleId: schedules.value[0]?.id || 1,
      doctorId: selectedDoctor.value,
      departmentId: selectedDept.value,
      hospitalId: selectedHospital.value,
      timeSlot: selectedTimeSlotId.value,
      patientName: localStorage.getItem('realName') || '用户'
    })
    if (response.code === 200) {
      successScheduleInfo.value = selectedTimeSlotText.value
      const now = new Date()
      successRegTime.value = `${now.getFullYear()}-${String(now.getMonth()+1).padStart(2,'0')}-${String(now.getDate()).padStart(2,'0')} ${String(now.getHours()).padStart(2,'0')}:${String(now.getMinutes()).padStart(2,'0')}`
      showSuccessDialog.value = true
    } else {
      ElMessage.error(response.message || '挂号失败')
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '挂号失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const goMyRegistrations = () => {
  showSuccessDialog.value = false
  router.push('/patient/my-registrations')
}

const resetAll = () => {
  showSuccessDialog.value = false
  currentStep.value = 0
  selectedDept.value = null
  selectedDeptName.value = ''
  selectedDeptDesc.value = ''
  selectedHospital.value = null
  selectedHospitalName.value = ''
  selectedDoctor.value = null
  selectedDoctorName.value = ''
  selectedPeriod.value = null
  selectedTimeSlotId.value = null
  selectedTimeSlotText.value = ''
  schedules.value = []
  doctors.value = []
  registeredSlotKeys.value = []
  hospitalSearch.value = ''
  hospitalSearchLevel.value = ''
  loadHospitals()
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const weekDays = ['日', '一', '二', '三', '四', '五', '六']
  const month = date.getMonth() + 1
  const day = date.getDate()
  const weekDay = weekDays[date.getDay()]
  return `${month}月${day}日 星期${weekDay}`
}
</script>

<style scoped>
.registration-page {
  height: 100vh;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  background: #f0f4ff;
}

/* ===== 内容区样式继承自统一结构 ===== */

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

/* ===== 步骤条 (Element Plus) ===== */
.reg-steps {
  margin-bottom: 28px;
  padding: 24px 32px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
}

/* ===== 内容标题 ===== */
.content-header {
  margin-bottom: 24px;
}

.content-title {
  font-size: 22px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 6px 0;
}

.content-subtitle {
  font-size: 14px;
  color: #94a3b8;
  margin: 0;
}

/* ===== 内容标题+返回按钮 ===== */
.content-header-with-back {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 24px;
}

.prev-btn-inline {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: #64748b;
  font-size: 13px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  padding: 6px 14px;
  transition: all 0.2s;
  margin-top: 4px;
}

.prev-btn-inline:hover {
  color: #1a56db;
  border-color: #1a56db;
  background: #eff6ff;
}

/* ===== 科室介绍 ===== */
.dept-intro {
  background: #f0f7ff;
  border-left: 4px solid #1a56db;
  border-radius: 8px;
  padding: 14px 18px;
  margin-bottom: 16px;
}

.dept-intro-text {
  margin: 0;
  font-size: 14px;
  color: #475569;
  line-height: 1.6;
}

/* ===== 医院搜索栏 ===== */
.hospital-search-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 14px;
}

.hospital-search-input {
  flex: 1;
  max-width: 360px;
}

.hospital-level-select {
  width: 140px;
}

/* ===== 医院卡片网格 ===== */
.hospital-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
}

.hospital-card {
  background: #fff;
  border-radius: 14px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  cursor: pointer;
  border: 2px solid transparent;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  transition: all 0.3s;
}

.hospital-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
}

.hospital-card.selected {
  border-color: #1a56db;
  background: #eff6ff;
}

.hosp-card-avatar {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  background: linear-gradient(135deg, #1a56db, #2563eb);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  font-weight: 700;
  flex-shrink: 0;
}

.hosp-card-info {
  flex: 1;
  min-width: 0;
}

.hosp-card-name {
  display: block;
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 4px;
}

.hosp-card-level {
  font-size: 13px;
  color: #1a56db;
  background: #eff6ff;
  padding: 2px 10px;
  border-radius: 10px;
  font-weight: 500;
  display: inline-block;
}

.hosp-card-arrow {
  font-size: 20px;
  color: #cbd5e1;
  flex-shrink: 0;
}

.hospital-card:hover .hosp-card-arrow {
  color: #1a56db;
}

/* ===== 成功通知弹窗 ===== */
.success-dialog-content {
  text-align: center;
  padding: 10px 0;
}

.success-icon-wrapper {
  margin-bottom: 16px;
}

.success-msg {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
  margin: 0 0 20px 0;
}

.success-details {
  background: #f8fafc;
  border-radius: 10px;
  padding: 16px 20px;
  margin-bottom: 16px;
  text-align: left;
}

.success-details .detail-row {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px solid #f1f5f9;
}

.success-details .detail-row:last-child {
  border-bottom: none;
}

.detail-label {
  font-size: 13px;
  color: #94a3b8;
}

.detail-value {
  font-size: 14px;
  font-weight: 500;
  color: #1e293b;
}

.success-tip {
  font-size: 13px;
  color: #94a3b8;
  margin: 0;
}

/* ===== 科室卡片 ===== */
.dept-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
}

.dept-card {
  background: #fff;
  border-radius: 14px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  cursor: pointer;
  border: 2px solid transparent;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  transition: all 0.3s;
}

.dept-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
}

.dept-card.selected {
  border-color: #1a56db;
  background: #eff6ff;
}

.dept-icon {
  width: 52px;
  height: 52px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.dept-icon svg {
  width: 26px;
  height: 26px;
  color: #fff;
}

.dept-info {
  flex: 1;
  min-width: 0;
}

.dept-name {
  display: block;
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 4px;
}

.dept-desc {
  display: block;
  font-size: 13px;
  color: #94a3b8;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.dept-arrow {
  font-size: 20px;
  color: #cbd5e1;
  flex-shrink: 0;
}

.dept-card:hover .dept-arrow {
  color: #1a56db;
}

/* ===== 医生卡片 ===== */
.doctor-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 20px;
}

.doctor-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  border: 2px solid transparent;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: all 0.3s;
}

.doctor-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
  border-color: #dbeafe;
}

.doctor-card-top {
  display: flex;
  align-items: center;
  gap: 16px;
}

.doctor-avatar {
  flex-shrink: 0;
}

.doctor-meta {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.doctor-name {
  font-size: 17px;
  font-weight: 700;
  color: #1e293b;
}

.doctor-title {
  font-size: 13px;
  color: #1a56db;
  font-weight: 600;
  background: #eff6ff;
  padding: 2px 10px;
  border-radius: 10px;
  display: inline-block;
  width: fit-content;
}

.doctor-hospital {
  font-size: 12px;
  color: #94a3b8;
}

.doctor-card-body {
  flex: 1;
}

.doctor-desc {
  font-size: 13px;
  color: #64748b;
  line-height: 1.6;
  margin: 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.doctor-card-footer {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
  padding-top: 8px;
  border-top: 1px solid #f1f5f9;
}

.doctor-btn-detail {
  border-radius: 8px;
  font-size: 13px;
  height: 36px;
  border: 1px solid #dbeafe;
  color: #1a56db;
  background: #fff;
  transition: all 0.2s;
}

.doctor-btn-detail:hover {
  background: #eff6ff;
  border-color: #1a56db;
}

.doctor-btn-register {
  border-radius: 8px;
  font-size: 13px;
  height: 36px;
  min-width: 88px;
  background: linear-gradient(135deg, #1a56db, #2563eb);
  border: none;
  transition: all 0.2s;
}

.doctor-btn-register:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(26, 115, 232, 0.35);
}

/* ===== 医生详情弹窗 ===== */
.doctor-detail-content {
  text-align: center;
  padding: 10px 0;
}

.detail-avatar {
  margin-bottom: 20px;
}

.detail-info {
  text-align: left;
}

.detail-row {
  display: flex;
  padding: 10px 0;
  border-bottom: 1px solid #f1f5f9;
}

.dl {
  width: 60px;
  font-size: 13px;
  color: #94a3b8;
  flex-shrink: 0;
}

.dv {
  flex: 1;
  font-size: 14px;
  color: #1e293b;
  font-weight: 500;
}

/* ===== 时间段 ===== */
.time-period-section {
  margin-bottom: 28px;
}

.sub-title {
  font-size: 15px;
  font-weight: 600;
  color: #1e293b;
  margin: 0 0 14px 0;
}

.period-cards {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.period-card {
  background: #fff;
  border-radius: 14px;
  padding: 24px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  border: 2px solid transparent;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  transition: all 0.3s;
}

.period-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
}

.period-card.selected {
  border-color: #1a56db;
  background: #eff6ff;
}

.period-icon {
  font-size: 32px;
}

.period-text {
  text-align: center;
}

.period-label {
  display: block;
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
}

.period-time {
  display: block;
  font-size: 13px;
  color: #94a3b8;
  margin-top: 2px;
}

.period-slots {
  font-size: 12px;
  color: #10b981;
  font-weight: 600;
}

/* ===== 时间格子 ===== */
.time-slot-grid {
  display: grid;
  grid-template-columns: 1fr 1fr 1fr;
  gap: 10px;
  padding: 10px 0;
}

.time-slot-item {
  background: #f8fafc;
  border-radius: 8px;
  padding: 12px 8px;
  text-align: center;
  cursor: pointer;
  border: 1px solid #e2e8f0;
  transition: all 0.2s;
}

.time-slot-item:hover:not(.booked) {
  border-color: #1a56db;
  background: #eff6ff;
}

.time-slot-item.selected {
  border-color: #1a56db;
  background: #eff6ff;
}

.time-slot-item.booked {
  background: #f1f5f9;
  cursor: not-allowed;
  opacity: 0.5;
}

.slot-time {
  display: block;
  font-size: 13px;
  font-weight: 600;
  color: #1e293b;
}

.slot-status {
  display: block;
  font-size: 11px;
  margin-top: 4px;
  color: #ef4444;
}

.slot-status.free {
  color: #10b981;
}

/* ===== 选中的时间信息 ===== */
.selected-time-info {
  text-align: center;
  margin-bottom: 16px;
  font-size: 15px;
  color: #475569;
  background: #f0f7ff;
  border-radius: 10px;
  padding: 12px;
}

/* ===== 确认按钮 ===== */
.confirm-section {
  text-align: center;
  padding: 10px 0;
}

.confirm-btn {
  min-width: 200px;
  height: 48px;
  font-size: 16px;
  border-radius: 12px;
  background: linear-gradient(135deg, #1a56db, #2563eb);
  border: none;
  transition: all 0.3s;
}

.confirm-btn:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 4px 16px rgba(26, 115, 232, 0.35);
}

/* ===== 空状态 ===== */
.empty-state {
  padding: 60px 0;
}

/* ===== 响应式 ===== */
@media (max-width: 768px) {
  .sidebar {
    display: none;
  }

  .main-content {
    padding: 16px;
  }

  .steps-bar {
    padding: 16px;
  }

  .step-line {
    width: 40px;
    margin: 0 8px;
  }

  .dept-grid,
  .doctor-grid,
  .period-cards {
    grid-template-columns: 1fr;
  }

  .schedule-card {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }

  .schedule-right {
    width: 100%;
    justify-content: space-between;
  }
}
</style>