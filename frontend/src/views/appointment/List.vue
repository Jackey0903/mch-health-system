<template>
  <div class="appointment-container">
    <el-card class="service-card">
      <template #header>
        <span>预约服务</span>
      </template>

      <el-tabs v-model="activeCategory" @tab-change="loadServices">
        <el-tab-pane label="全部" name="" />
        <el-tab-pane label="产检服务" name="产检" />
        <el-tab-pane label="儿童保健" name="儿童保健" />
        <el-tab-pane label="产后康复" name="产后康复" />
      </el-tabs>

      <el-row :gutter="20">
        <el-col v-for="service in services" :key="service.id" :span="6">
          <el-card class="service-item" shadow="hover" @click="selectService(service)">
            <div class="service-name">{{ service.name }}</div>
            <div class="service-desc">{{ service.description || '暂无说明' }}</div>
            <div class="service-price">¥{{ service.price || 0 }}</div>
          </el-card>
        </el-col>
      </el-row>
    </el-card>

    <el-card class="my-appointments">
      <template #header>
        <span>我的预约</span>
      </template>

      <el-table :data="appointments" v-loading="loading" stripe>
        <el-table-column prop="serviceName" label="服务名称" width="160" />
        <el-table-column prop="doctorName" label="预约医生" width="130" />
        <el-table-column prop="appointmentTime" label="预约时间" width="180" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="notes" label="备注" min-width="180" />
        <el-table-column label="操作" width="220">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" type="danger" link @click="handleCancel(row.id)">取消</el-button>
            <el-button v-if="row.status === 2" type="primary" link @click="openFeedbackDialog(row)">评价</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" title="预约服务" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="服务名称">
          <span>{{ selectedService?.name }}</span>
        </el-form-item>
        <el-form-item label="预约医生" prop="doctorId">
          <el-select v-model="form.doctorId" filterable placeholder="请选择服务医生" style="width: 100%">
            <el-option
              v-for="doctor in doctors"
              :key="doctor.id"
              :label="`${doctor.realName}${doctor.phone ? '（' + doctor.phone + '）' : ''}`"
              :value="doctor.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="预约时间" prop="appointmentTime">
          <el-date-picker v-model="form.appointmentTime" type="datetime" style="width: 100%" />
        </el-form-item>
        <el-form-item label="备注" prop="notes">
          <el-input v-model="form.notes" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSubmit">确认预约</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="feedbackDialogVisible" title="服务评价" width="500px">
      <el-form :model="feedbackForm" label-width="100px">
        <el-form-item label="总体评分">
          <el-rate v-model="feedbackForm.rating" />
        </el-form-item>
        <el-form-item label="服务态度">
          <el-rate v-model="feedbackForm.attitudeRating" />
        </el-form-item>
        <el-form-item label="专业程度">
          <el-rate v-model="feedbackForm.professionalRating" />
        </el-form-item>
        <el-form-item label="环境体验">
          <el-rate v-model="feedbackForm.environmentRating" />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input v-model="feedbackForm.content" type="textarea" :rows="4" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="feedbackDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="savingFeedback" @click="submitFeedback">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  cancelAppointment,
  createAppointment,
  createAppointmentFeedback,
  getAppointments,
  getAppointmentFeedback,
  getDoctors,
  getServices,
  getServicesByCategory
} from '@/api/appointment'

const activeCategory = ref('')
const services = ref([])
const doctors = ref([])
const appointments = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const feedbackDialogVisible = ref(false)
const saving = ref(false)
const savingFeedback = ref(false)
const selectedService = ref(null)
const selectedAppointment = ref(null)
const formRef = ref(null)

const form = reactive({
  doctorId: null,
  appointmentTime: '',
  notes: ''
})

const feedbackForm = reactive({
  rating: 5,
  attitudeRating: 5,
  professionalRating: 5,
  environmentRating: 5,
  content: ''
})

const rules = {
  doctorId: [{ required: true, message: '请选择预约医生', trigger: 'change' }],
  appointmentTime: [{ required: true, message: '请选择预约时间', trigger: 'change' }]
}

const statusType = (status) => ({
  0: 'warning',
  1: 'primary',
  2: 'success',
  3: 'info'
}[status] || 'info')

const statusText = (status) => ({
  0: '待确认',
  1: '已确认',
  2: '已完成',
  3: '已取消'
}[status] || '未知')

const loadServices = async () => {
  const res = activeCategory.value ? await getServicesByCategory(activeCategory.value) : await getServices()
  services.value = res.data || []
}

const loadDoctors = async () => {
  const res = await getDoctors()
  doctors.value = res.data || []
}

const loadAppointments = async () => {
  loading.value = true
  try {
    const res = await getAppointments()
    appointments.value = res.data || []
  } finally {
    loading.value = false
  }
}

const selectService = (service) => {
  selectedService.value = service
  form.doctorId = doctors.value[0]?.id || null
  form.appointmentTime = ''
  form.notes = ''
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    const appointmentTime = new Date(form.appointmentTime)
    const formattedTime = `${appointmentTime.getFullYear()}-${String(appointmentTime.getMonth() + 1).padStart(2, '0')}-${String(appointmentTime.getDate()).padStart(2, '0')}T${String(appointmentTime.getHours()).padStart(2, '0')}:${String(appointmentTime.getMinutes()).padStart(2, '0')}:${String(appointmentTime.getSeconds()).padStart(2, '0')}`
    const payload = {
      serviceId: selectedService.value.id,
      doctorId: form.doctorId,
      appointmentTime: formattedTime,
      notes: form.notes
    }
    const res = await createAppointment(payload)
    if (res.code === 200) {
      ElMessage.success('预约成功')
      dialogVisible.value = false
      loadAppointments()
    }
  } catch {
    ElMessage.error('预约失败')
  } finally {
    saving.value = false
  }
}

const handleCancel = async (id) => {
  try {
    await ElMessageBox.confirm('确定取消该预约吗？', '提示', { type: 'warning' })
    const res = await cancelAppointment(id)
    if (res.code === 200) {
      ElMessage.success('已取消')
      loadAppointments()
    }
  } catch {
    // ignore
  }
}

const openFeedbackDialog = async (row) => {
  selectedAppointment.value = row
  Object.assign(feedbackForm, {
    rating: 5,
    attitudeRating: 5,
    professionalRating: 5,
    environmentRating: 5,
    content: ''
  })
  const res = await getAppointmentFeedback(row.id)
  if (res.code === 200 && res.data) {
    Object.assign(feedbackForm, res.data)
  }
  feedbackDialogVisible.value = true
}

const submitFeedback = async () => {
  if (!selectedAppointment.value) return
  savingFeedback.value = true
  try {
    const res = await createAppointmentFeedback(selectedAppointment.value.id, feedbackForm)
    if (res.code === 200) {
      ElMessage.success('评价成功')
      feedbackDialogVisible.value = false
    }
  } catch {
    ElMessage.error('评价失败')
  } finally {
    savingFeedback.value = false
  }
}

onMounted(() => {
  loadServices()
  loadDoctors()
  loadAppointments()
})
</script>

<style scoped>
.appointment-container {
  padding: 20px;
}

.service-card {
  margin-bottom: 20px;
}

.service-item {
  cursor: pointer;
  text-align: center;
  margin-bottom: 20px;
}

.service-name {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 8px;
}

.service-desc {
  min-height: 40px;
  color: #909399;
}

.service-price {
  color: #f56c6c;
  font-size: 18px;
  font-weight: bold;
  margin-top: 10px;
}
</style>
