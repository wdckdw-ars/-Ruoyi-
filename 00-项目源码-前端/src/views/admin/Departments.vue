<template>
  <AdminLayout>
    <!-- 页头标题 -->
    <div class="page-header">
      <div class="page-header-icon">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <rect x="4" y="2" width="6" height="20" rx="1"/>
          <rect x="14" y="6" width="6" height="16" rx="1"/>
        </svg>
      </div>
      <div class="page-header-text">
        <h2>科室管理</h2>
        <p>管理医院科室信息，支持添加、编辑、删除操作</p>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-row">
      <div class="stat-card">
        <div class="stat-icon" style="background: #eff6ff;">
          <svg viewBox="0 0 24 24" fill="none" stroke="#1a56db" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <rect x="4" y="2" width="6" height="20" rx="1"/>
            <rect x="14" y="6" width="6" height="16" rx="1"/>
          </svg>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ departments.length }}</span>
          <span class="stat-label">科室总数</span>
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
          <span class="stat-value">{{ activeDepts }}</span>
          <span class="stat-label">启用科室</span>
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
          <span class="stat-value">{{ disabledDepts }}</span>
          <span class="stat-label">禁用科室</span>
        </div>
      </div>
    </div>

    <!-- 表格卡片 -->
    <div class="content-card">
      <div class="content-card-header">
        <h3>科室列表</h3>
        <el-button type="primary" class="btn-primary" @click="openAddModal">+ 添加科室</el-button>
      </div>
      <div class="search-bar">
        <el-input v-model="searchKeyword" placeholder="搜索科室名称" clearable class="search-input" @focus="searchFocused = true" @blur="onSearchBlur">
          <template #prefix>
            <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="#94a3b8" stroke-width="2"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
          </template>
        </el-input>
        <div class="search-history" v-if="searchFocused && searchHistory.length > 0">
          <div class="history-header">
            <span class="history-title">最近搜索</span>
            <el-button type="danger" link size="small" @click="clearSearchHistory">清空</el-button>
          </div>
          <el-tag v-for="(tag, idx) in searchHistory" :key="idx" class="history-tag" @click="searchKeyword = tag; searchFocused = false">{{ tag }}</el-tag>
        </div>
      </div>
      <el-table :data="paginatedList" stripe class="data-table" header-row-class-name="table-header-row">
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="departmentName" label="科室名称" min-width="120" show-overflow-tooltip />
        <el-table-column prop="description" label="描述" min-width="320" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'" size="small" effect="plain" round>
              {{ scope.row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="170" align="center">
          <template #default="scope">
            <el-button type="primary" link size="small" @click="editDept(scope.row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="deleteDept(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          :total="filteredDepartments.length"
          layout="total, sizes, prev, pager, next, jumper"
          background
        />
      </div>
    </div>

    <!-- 对话框中 -->
    <el-dialog :title="form.id ? '编辑科室' : '添加科室'" v-model="showAddModal" width="520px" class="custom-dialog" :close-on-click-modal="false" center>
      <el-form :model="form" label-width="80px" class="dialog-form">
        <el-form-item label="科室名称">
          <el-input v-model="form.departmentName" placeholder="请输入科室名称" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input type="textarea" v-model="form.description" placeholder="请输入科室描述" :rows="3" />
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
          <el-button type="primary" class="btn-primary" @click="saveDept">保存</el-button>
        </div>
      </template>
    </el-dialog>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from '../../utils/axios'
import AdminLayout from '../../components/AdminLayout.vue'
import { useSearchHistory } from '../../composables/useSearchHistory'

const departments = ref([])
const showAddModal = ref(false)
const searchKeyword = ref('')
const searchFocused = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const { history: searchHistory, addToHistory, clearHistory: clearSearchHistory } = useSearchHistory('admin_departments')
const form = ref({
  id: null,
  departmentName: '',
  description: '',
  status: 1
})

const activeDepts = computed(() => departments.value.filter(d => d.status === 1).length)
const disabledDepts = computed(() => departments.value.filter(d => d.status === 0).length)

const filteredDepartments = computed(() => {
  if (!searchKeyword.value.trim()) return departments.value
  const kw = searchKeyword.value.trim().toLowerCase()
  return departments.value.filter(d =>
    d.departmentName && d.departmentName.toLowerCase().includes(kw)
  )
})

const paginatedList = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredDepartments.value.slice(start, start + pageSize.value)
})

const onSearchBlur = () => {
  setTimeout(() => { searchFocused.value = false }, 200)
}

onMounted(() => {
  loadDepartments()
})

const loadDepartments = async () => {
  const response = await axios.get('/hospital/department/list')
  if (response.code === 200) {
    departments.value = response.data.sort((a, b) => a.id - b.id)
  }
}

const openAddModal = () => {
  form.value = { id: null, departmentName: '', description: '', status: 1 }
  showAddModal.value = true
}

const editDept = (dept) => {
  form.value = { ...dept }
  showAddModal.value = true
}

const saveDept = async () => {
  try {
    if (form.value.id) {
      await axios.put('/hospital/department/update', form.value)
      ElMessage.success('科室更新成功')
    } else {
      await axios.post('/hospital/department/add', form.value)
      ElMessage.success('科室添加成功')
    }
    showAddModal.value = false
    loadDepartments()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  }
}

const deleteDept = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该科室吗？删除后将无法恢复。', '确认删除', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await axios.delete(`/hospital/department/delete/${id}`)
    ElMessage.success('删除成功')
    loadDepartments()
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

.search-bar {
  position: relative;
  margin-bottom: 16px;
}

.search-input {
  max-width: 360px;
}

.search-history {
  position: absolute;
  top: 100%;
  left: 0;
  right: 0;
  max-width: 360px;
  background: #fff;
  border: 1px solid #e8ecf1;
  border-radius: 10px;
  padding: 12px 14px;
  margin-top: 4px;
  z-index: 50;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
}

.history-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.history-title {
  font-size: 12px;
  color: #94a3b8;
  font-weight: 500;
}

.history-tag {
  margin: 4px 6px 4px 0;
  cursor: pointer;
}

.pagination-wrapper { display: flex; justify-content: flex-end; margin-top: 20px; padding-top: 16px; border-top: 1px solid #f1f5f9; }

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

@media (max-width: 768px) {
  .stats-row {
    grid-template-columns: 1fr;
  }

  .content-card {
    padding: 16px;
  }
}
</style>
