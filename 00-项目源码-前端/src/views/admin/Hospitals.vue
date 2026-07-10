<template>
  <AdminLayout>
    <div class="page-header">
      <div class="page-header-icon">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M3 21h18"/>
          <path d="M5 21V7l8-4v18"/>
          <path d="M19 21V11l-6-4"/>
          <path d="M9 9v.01"/>
          <path d="M9 12v.01"/>
          <path d="M9 15v.01"/>
          <path d="M9 18v.01"/>
        </svg>
      </div>
      <div class="page-header-text">
        <h2>医院管理</h2>
        <p>管理医院基本信息，支持多医院信息维护</p>
      </div>
    </div>

    <!-- 搜索 -->
    <div class="search-card">
      <div class="search-row">
        <el-input v-model="searchKeyword" placeholder="搜索医院名称/地址" clearable class="search-input" @clear="loadHospitals" @keyup.enter="handleSearch" />
        <el-select v-model="searchLevel" placeholder="医院等级" clearable class="search-select">
          <el-option label="三级甲等" value="三级甲等" />
          <el-option label="三级乙等" value="三级乙等" />
          <el-option label="二级甲等" value="二级甲等" />
        </el-select>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleSearchReset">重置</el-button>
      </div>
    </div>

    <!-- 表格 -->
    <div class="content-card">
      <div class="content-card-header">
        <h3>医院列表</h3>
        <el-button type="primary" class="btn-primary" @click="openAddDialog">+ 新增医院</el-button>
      </div>
      <el-table :data="paginatedList" stripe class="data-table" header-row-class-name="table-header-row">
        <el-table-column prop="id" label="ID" width="60" align="center" />
        <el-table-column prop="hospitalName" label="医院名称" min-width="140" show-overflow-tooltip />
        <el-table-column prop="level" label="等级" width="100" align="center" />
        <el-table-column prop="phone" label="电话" width="130" show-overflow-tooltip />
        <el-table-column prop="address" label="地址" min-width="180" show-overflow-tooltip />
        <el-table-column prop="region" label="地区" width="100" align="center" />
        <el-table-column label="支持科室" min-width="160" show-overflow-tooltip>
          <template #default="scope">
            {{ getDeptNames(scope.row.id) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" align="center" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          :total="filteredList.length"
          layout="total, sizes, prev, pager, next, jumper"
          background
        />
      </div>
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="showAddDialog" :title="isEditing ? '编辑医院' : '新增医院'" width="560px" destroy-on-close>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="90px">
        <el-form-item label="医院名称" prop="hospitalName">
          <el-input v-model="form.hospitalName" placeholder="请输入医院名称" />
        </el-form-item>
        <el-form-item label="医院等级" prop="level">
          <el-select v-model="form.level" placeholder="请选择等级" style="width:100%">
            <el-option label="三级甲等" value="三级甲等" />
            <el-option label="三级乙等" value="三级乙等" />
            <el-option label="二级甲等" value="二级甲等" />
            <el-option label="二级乙等" value="二级乙等" />
            <el-option label="一级医院" value="一级医院" />
          </el-select>
        </el-form-item>
        <el-form-item label="电话" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input v-model="form.address" placeholder="请输入医院地址" />
        </el-form-item>
        <el-form-item label="简介" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入医院简介" />
        </el-form-item>
        <el-form-item label="拥有科室">
          <el-checkbox-group v-model="form.departmentIds">
            <el-checkbox v-for="dept in allDepartments" :key="dept.id" :label="dept.id">
              {{ dept.departmentName }}
            </el-checkbox>
          </el-checkbox-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
  </AdminLayout>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from '../../utils/axios'
import AdminLayout from '../../components/AdminLayout.vue'

const hospitals = ref([])
const allDepartments = ref([])
const deptLinks = ref([])
const searchKeyword = ref('')
const searchLevel = ref('')
const showAddDialog = ref(false)
const isEditing = ref(false)
const submitting = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const formRef = ref(null)

const form = ref({
  id: null,
  hospitalName: '',
  level: '',
  phone: '',
  address: '',
  description: '',
  departmentIds: []
})

const rules = {
  hospitalName: [{ required: true, message: '请输入医院名称', trigger: 'blur' }],
  level: [{ required: true, message: '请选择医院等级', trigger: 'change' }],
  phone: [{ required: true, message: '请输入电话', trigger: 'blur' }],
  address: [{ required: true, message: '请输入地址', trigger: 'blur' }]
}

const filteredList = computed(() => {
  let list = hospitals.value
  if (searchKeyword.value) {
    const kw = searchKeyword.value.toLowerCase()
    list = list.filter(h =>
      (h.hospitalName && h.hospitalName.includes(kw)) ||
      (h.address && h.address.includes(kw))
    )
  }
  if (searchLevel.value) {
    list = list.filter(h => h.level === searchLevel.value)
  }
  return list
})

const paginatedList = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredList.value.slice(start, start + pageSize.value)
})

onMounted(() => { loadHospitals(); loadDepartments(); loadDeptLinks() })

const loadHospitals = async () => {
  try {
    const response = await axios.get('/hospital/hospital/list')
    if (response.code === 200) hospitals.value = response.data.sort((a, b) => a.id - b.id)
  } catch {
    ElMessage.error('加载医院列表失败')
  }
}

const loadDepartments = async () => {
  try {
    const response = await axios.get('/hospital/department/list')
    if (response.code === 200) allDepartments.value = response.data
  } catch {
    // ignore
  }
}

const loadDeptLinks = async () => {
  try {
    const response = await axios.get('/hospital/department/link/list')
    if (response.code === 200) deptLinks.value = response.data
  } catch { /* ignore */ }
}

const getDeptNames = (hospitalId) => {
  const linked = deptLinks.value.filter(l => l.hospitalId === hospitalId)
  const deptIds = linked.map(l => Number(l.departmentId))
  const names = allDepartments.value
    .filter(d => deptIds.includes(Number(d.id)))
    .map(d => d.departmentName)
  if (names.length === 0) return '—'
  if (names.length <= 3) return names.join('、')
  return names.slice(0, 3).join('、') + ` 等${names.length}个科室`
}

const handleSearch = async () => {
  try {
    const params = {}
    if (searchKeyword.value) params.keyword = searchKeyword.value
    if (searchLevel.value) params.level = searchLevel.value
    const response = await axios.get('/hospital/hospital/search', { params })
    if (response.code === 200) {
      hospitals.value = response.data
      currentPage.value = 1
    }
  } catch {
    ElMessage.error('搜索失败')
  }
}

const handleSearchReset = () => {
  searchKeyword.value = ''
  searchLevel.value = ''
  loadHospitals()
}

const handleEdit = async (row) => {
  isEditing.value = true
  const { specialties, ...rest } = row
  form.value = { ...rest, departmentIds: [] }
  // 先打开对话框，同时加载科室关联
  showAddDialog.value = true
  try {
    const response = await axios.get(`/hospital/department/link/${row.id}`)
    if (response.code === 200 && response.data) {
      // 确保 departmentIds 为数字类型，与 checkbox 的 :label 值类型一致
      form.value.departmentIds = response.data.map(d => Number(d.departmentId))
    }
  } catch {
    ElMessage.warning('加载科室关联失败，科室选择可能不完整')
  }
}

const openAddDialog = () => {
  isEditing.value = false
  form.value = {
    id: null, hospitalName: '', level: '', phone: '',
    address: '', description: '', departmentIds: []
  }
  showAddDialog.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除医院"${row.hospitalName}"？`, '删除确认', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'error'
    })
    const response = await axios.delete(`/hospital/hospital/delete/${row.id}`)
    if (response.code === 200) {
      ElMessage.success('删除成功')
      loadHospitals()
    }
  } catch (err) {
    if (err !== 'cancel') ElMessage.error('删除失败')
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  submitting.value = true
  try {
    const url = isEditing.value ? '/hospital/hospital/update' : '/hospital/hospital/add'
    const method = isEditing.value ? 'put' : 'post'
    const response = await axios[method](url, form.value)
    if (response.code === 200) {
      const hospitalId = response.data?.id || form.value.id
      // 同步科室关联（仅当有选中科室时）
      if (hospitalId) {
        // 确保 departmentIds 中的值都是数字类型
        const deptIds = (form.value.departmentIds || [])
          .map(id => typeof id === 'string' ? Number(id) : id)
          .filter(id => !isNaN(id))
        await axios.post('/hospital/department/link', {
          hospitalId: hospitalId,
          departmentIds: deptIds
        })
      }
      ElMessage.success(isEditing.value ? '编辑成功' : '新增成功')
      showAddDialog.value = false
      loadHospitals()
      loadDeptLinks()
    } else {
      ElMessage.error(response.message || '操作失败')
    }
  } catch (err) {
    const msg = err.response?.data?.message || err.response?.data?.msg || '操作失败'
    ElMessage.error(typeof msg === 'string' ? msg : '操作失败，请稍后重试')
    console.error('医院操作失败:', err.response?.data || err.message)
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.page-header { display: flex; align-items: center; gap: 16px; margin-bottom: 24px; }
.page-header-icon { width: 48px; height: 48px; border-radius: 14px; background: linear-gradient(135deg, #1a56db, #2563eb); display: flex; align-items: center; justify-content: center; color: #fff; flex-shrink: 0; }
.page-header-icon svg { width: 24px; height: 24px; }
.page-header-text h2 { margin: 0; font-size: 22px; font-weight: 700; color: #1e293b; }
.page-header-text p { margin: 4px 0 0; font-size: 13px; color: #94a3b8; }

.search-card { background: #fff; border-radius: 14px; padding: 20px; margin-bottom: 20px; box-shadow: 0 1px 3px rgba(0,0,0,0.04); }
.search-row { display: flex; flex-wrap: wrap; gap: 12px; align-items: center; }
.search-input { width: 280px; }
.search-select { width: 160px; }

.content-card { background: #fff; border-radius: 16px; padding: 24px; box-shadow: 0 1px 3px rgba(0,0,0,0.04); }
.content-card-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.content-card-header h3 { margin: 0; font-size: 17px; font-weight: 600; color: #1e293b; }

.data-table { border-radius: 10px; overflow: hidden; }
:deep(.table-header-row) th { background: #f8fafc !important; color: #64748b; font-weight: 600; font-size: 13px; border-bottom: 1px solid #e8ecf1; }
:deep(.el-table__row) td { border-bottom: 1px solid #f1f5f9; }
:deep(.el-table--striped .el-table__body tr.el-table__row--striped td) { background: #fafbfc; }

.pagination-wrapper { display: flex; justify-content: flex-end; margin-top: 20px; padding-top: 16px; border-top: 1px solid #f1f5f9; }

.btn-primary {
  background: linear-gradient(135deg, #1a56db, #2563eb) !important;
  border: none !important;
  border-radius: 8px !important;
  font-weight: 500;
  transition: all 0.2s;
}
.btn-primary:hover {
  background: linear-gradient(135deg, #1e40af, #1a56db) !important;
  box-shadow: 0 4px 12px rgba(26, 86, 219, 0.35);
}

@media (max-width: 768px) {
  .search-row { flex-direction: column; }
  .search-input, .search-select { width: 100%; }
  .content-card { padding: 16px; }
}
</style>