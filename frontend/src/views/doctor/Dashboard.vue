<template>
  <div class="doctor-dashboard">
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card">
          <el-statistic title="孕产妇总数" :value="statistics.maternalCount" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card highlight">
          <el-statistic title="高危孕产妇" :value="statistics.highRiskCount" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <el-statistic title="儿童档案" :value="statistics.childCount" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <el-statistic title="预约总数" :value="statistics.appointmentCount" />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>高危孕产妇</span>
              <el-tag type="danger">{{ highRiskList.length }} 人</el-tag>
            </div>
          </template>
          <el-table :data="highRiskList" max-height="320">
            <el-table-column prop="name" label="姓名" width="120" />
            <el-table-column prop="expectedDueDate" label="预产期" width="140" />
            <el-table-column prop="phone" label="手机号" width="140" />
            <el-table-column prop="highRiskFactors" label="高危因素" min-width="140" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>待处理预约</span>
              <el-tag type="warning">{{ appointments.length }} 条</el-tag>
            </div>
          </template>
          <el-table :data="appointments" max-height="320">
            <el-table-column prop="serviceName" label="服务" width="160" />
            <el-table-column prop="appointmentTime" label="预约时间" width="180" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 0 ? 'warning' : row.status === 1 ? 'primary' : 'success'">
                  {{ row.status === 0 ? '待确认' : row.status === 1 ? '已确认' : '已完成' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="160">
              <template #default="{ row }">
                <el-button v-if="row.status === 0" type="primary" link @click="handleConfirm(row.id)">确认</el-button>
                <el-button v-if="row.status === 1" type="success" link @click="handleComplete(row.id)">完成</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  completeAppointment,
  confirmAppointment,
  getDoctorAppointments,
  getHighRiskMaternal,
  getStatistics
} from '@/api/doctor'

const statistics = reactive({
  maternalCount: 0,
  highRiskCount: 0,
  childCount: 0,
  appointmentCount: 0
})

const highRiskList = ref([])
const appointments = ref([])

const loadStatistics = async () => {
  const res = await getStatistics()
  if (res.code === 200) {
    Object.assign(statistics, res.data)
  }
}

const loadHighRisk = async () => {
  const res = await getHighRiskMaternal()
  if (res.code === 200) {
    highRiskList.value = res.data || []
  }
}

const loadAppointments = async () => {
  const res = await getDoctorAppointments({ page: 1, size: 20 })
  if (res.code === 200) {
    appointments.value = (res.data?.list || []).filter(item => item.status !== 2)
  }
}

const handleConfirm = async (id) => {
  const res = await confirmAppointment(id)
  if (res.code === 200) {
    ElMessage.success('预约已确认')
    loadAppointments()
  }
}

const handleComplete = async (id) => {
  const res = await completeAppointment(id)
  if (res.code === 200) {
    ElMessage.success('预约已完成')
    loadAppointments()
  }
}

onMounted(() => {
  loadStatistics()
  loadHighRisk()
  loadAppointments()
})
</script>

<style scoped>
.doctor-dashboard {
  padding: 20px;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  text-align: center;
}

.stat-card.highlight :deep(.el-statistic__number) {
  color: #f56c6c;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
