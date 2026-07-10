<template>
  <AdminLayout>
    <!-- 页头标题 -->
    <div class="page-header">
      <div class="page-header-icon">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <circle cx="12" cy="12" r="3"/>
          <path d="M12 1v2M12 21v2M4.22 4.22l1.42 1.42M18.36 18.36l1.42 1.42M1 12h2M21 12h2M4.22 19.78l1.42-1.42M18.36 5.64l1.42-1.42"/>
        </svg>
      </div>
      <div class="page-header-text">
        <h2>系统设置</h2>
        <p>配置系统全局参数，管理系统运行基础设置</p>
      </div>
    </div>

    <!-- 设置内容区 -->
    <div class="settings-container">
      <!-- 基础设置 -->
      <div class="content-card">
        <div class="content-card-header">
          <h3>基础设置</h3>
          <el-button type="primary" class="btn-primary" @click="saveBasicSettings" :loading="saving.basic">保存设置</el-button>
        </div>
        <el-form :model="basicSettings" label-width="120px" class="settings-form">
          <el-form-item label="系统名称">
            <el-input v-model="basicSettings.systemName" placeholder="请输入系统名称" />
          </el-form-item>
          <el-form-item label="医院名称">
            <el-input v-model="basicSettings.hospitalName" placeholder="请输入医院名称" />
          </el-form-item>
          <el-form-item label="联系电话">
            <el-input v-model="basicSettings.contactPhone" placeholder="请输入联系电话" />
          </el-form-item>
          <el-form-item label="联系邮箱">
            <el-input v-model="basicSettings.contactEmail" placeholder="请输入联系邮箱" />
          </el-form-item>
          <el-form-item label="医院地址">
            <el-input v-model="basicSettings.address" type="textarea" :rows="2" placeholder="请输入医院地址" />
          </el-form-item>
        </el-form>
      </div>

      <!-- 挂号设置 -->
      <div class="content-card">
        <div class="content-card-header">
          <h3>挂号设置</h3>
          <el-button type="primary" class="btn-primary" @click="saveRegSettings" :loading="saving.reg">保存设置</el-button>
        </div>
        <el-form :model="regSettings" label-width="120px" class="settings-form">
          <el-form-item label="每日号源上限">
            <el-input-number v-model="regSettings.dailyLimit" :min="10" :max="500" :step="10" />
            <span class="form-tip">每个科室每日最大可挂号数量</span>
          </el-form-item>
          <el-form-item label="预约提前天数">
            <el-input-number v-model="regSettings.advanceDays" :min="1" :max="30" :step="1" />
            <span class="form-tip">用户最多可提前预约的天数</span>
          </el-form-item>
          <el-form-item label="挂号开始时间">
            <el-time-picker v-model="regSettings.startTime" format="HH:mm" value-format="HH:mm" placeholder="选择时间" />
          </el-form-item>
          <el-form-item label="挂号截止时间">
            <el-time-picker v-model="regSettings.endTime" format="HH:mm" value-format="HH:mm" placeholder="选择时间" />
          </el-form-item>
          <el-form-item label="爽约限制次数">
            <el-input-number v-model="regSettings.maxNoShow" :min="1" :max="10" :step="1" />
            <span class="form-tip">超过该次数将限制挂号资格</span>
          </el-form-item>
          <el-form-item label="自动取消">
            <el-switch v-model="regSettings.autoCancel" />
            <span class="form-tip">超时未就诊是否自动取消</span>
          </el-form-item>
        </el-form>
      </div>

      <!-- 通知设置 -->
      <div class="content-card">
        <div class="content-card-header">
          <h3>通知设置</h3>
          <el-button type="primary" class="btn-primary" @click="saveNotifySettings" :loading="saving.notify">保存设置</el-button>
        </div>
        <el-form :model="notifySettings" label-width="120px" class="settings-form">
          <el-form-item label="短信通知">
            <el-switch v-model="notifySettings.smsEnabled" />
            <span class="form-tip">挂号成功/取消时发送短信通知</span>
          </el-form-item>
          <el-form-item label="邮件通知">
            <el-switch v-model="notifySettings.emailEnabled" />
            <span class="form-tip">挂号成功/取消时发送邮件通知</span>
          </el-form-item>
          <el-form-item label="就诊提醒">
            <el-switch v-model="notifySettings.reminderEnabled" />
            <span class="form-tip">就诊前发送提醒通知</span>
          </el-form-item>
          <el-form-item label="提前提醒时间">
            <el-select v-model="notifySettings.reminderHours" :disabled="!notifySettings.reminderEnabled" style="width:200px">
              <el-option :value="1" label="1小时前" />
              <el-option :value="2" label="2小时前" />
              <el-option :value="6" label="6小时前" />
              <el-option :value="12" label="12小时前" />
              <el-option :value="24" label="24小时前" />
            </el-select>
          </el-form-item>
        </el-form>
      </div>

      <!-- 安全设置 -->
      <div class="content-card">
        <div class="content-card-header">
          <h3>安全设置</h3>
          <el-button type="primary" class="btn-primary" @click="saveSecuritySettings" :loading="saving.security">保存设置</el-button>
        </div>
        <el-form :model="securitySettings" label-width="120px" class="settings-form">
          <el-form-item label="密码最小长度">
            <el-input-number v-model="securitySettings.minPasswordLength" :min="6" :max="20" :step="1" />
          </el-form-item>
          <el-form-item label="登录失败锁定">
            <el-switch v-model="securitySettings.loginLockEnabled" />
          </el-form-item>
          <el-form-item label="最大登录尝试">
            <el-input-number v-model="securitySettings.maxLoginAttempts" :min="3" :max="10" :step="1" :disabled="!securitySettings.loginLockEnabled" />
          </el-form-item>
          <el-form-item label="锁定时长(分钟)">
            <el-input-number v-model="securitySettings.lockDuration" :min="5" :max="1440" :step="5" :disabled="!securitySettings.loginLockEnabled" />
          </el-form-item>
          <el-form-item label="会话超时(分钟)">
            <el-input-number v-model="securitySettings.sessionTimeout" :min="10" :max="480" :step="10" />
            <span class="form-tip">用户无操作后自动退出登录</span>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import axios from '../../utils/axios'
import AdminLayout from '../../components/AdminLayout.vue'

const saving = reactive({
  basic: false,
  reg: false,
  notify: false,
  security: false
})

const basicSettings = ref({
  systemName: '医院自助挂号系统',
  hospitalName: '',
  contactPhone: '',
  contactEmail: '',
  address: ''
})

const regSettings = ref({
  dailyLimit: 100,
  advanceDays: 7,
  startTime: '08:00',
  endTime: '17:00',
  maxNoShow: 3,
  autoCancel: true
})

const notifySettings = ref({
  smsEnabled: true,
  emailEnabled: true,
  reminderEnabled: true,
  reminderHours: 2
})

const securitySettings = ref({
  minPasswordLength: 6,
  loginLockEnabled: true,
  maxLoginAttempts: 5,
  lockDuration: 30,
  sessionTimeout: 120
})

const loadSettings = async () => {
  try {
    const res = await axios.get('/system/settings')
    if (res.code === 200 && res.data) {
      if (res.data.basic) basicSettings.value = { ...basicSettings.value, ...res.data.basic }
      if (res.data.reg) regSettings.value = { ...regSettings.value, ...res.data.reg }
      if (res.data.notify) notifySettings.value = { ...notifySettings.value, ...res.data.notify }
      if (res.data.security) securitySettings.value = { ...securitySettings.value, ...res.data.security }
    }
  } catch (e) {
    // 首次加载，使用默认值
  }
}

loadSettings()

const saveBasicSettings = async () => {
  saving.basic = true
  try {
    await axios.put('/system/settings/basic', basicSettings.value)
    ElMessage.success('基础设置保存成功')
  } catch (e) {
    ElMessage.error('保存失败')
  } finally {
    saving.basic = false
  }
}

const saveRegSettings = async () => {
  saving.reg = true
  try {
    await axios.put('/system/settings/reg', regSettings.value)
    ElMessage.success('挂号设置保存成功')
  } catch (e) {
    ElMessage.error('保存失败')
  } finally {
    saving.reg = false
  }
}

const saveNotifySettings = async () => {
  saving.notify = true
  try {
    await axios.put('/system/settings/notify', notifySettings.value)
    ElMessage.success('通知设置保存成功')
  } catch (e) {
    ElMessage.error('保存失败')
  } finally {
    saving.notify = false
  }
}

const saveSecuritySettings = async () => {
  saving.security = true
  try {
    await axios.put('/system/settings/security', securitySettings.value)
    ElMessage.success('安全设置保存成功')
  } catch (e) {
    ElMessage.error('保存失败')
  } finally {
    saving.security = false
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

.settings-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
  max-width: 900px;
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
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f1f5f9;
}

.content-card-header h3 {
  margin: 0;
  font-size: 17px;
  font-weight: 600;
  color: #1e293b;
}

.settings-form {
  padding: 0;
}

.settings-form :deep(.el-form-item) {
  margin-bottom: 20px;
}

.settings-form :deep(.el-form-item__label) {
  color: #64748b;
  font-weight: 500;
  font-size: 14px;
}

.form-tip {
  margin-left: 12px;
  font-size: 13px;
  color: #94a3b8;
  line-height: 1.5;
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

@media (max-width: 768px) {
  .content-card {
    padding: 16px;
  }

  .settings-form :deep(.el-form-item) {
    flex-direction: column;
    align-items: flex-start;
  }

  .settings-form :deep(.el-form-item__label) {
    margin-bottom: 8px;
  }

  .form-tip {
    display: block;
    margin-left: 0;
    margin-top: 6px;
  }
}
</style>
