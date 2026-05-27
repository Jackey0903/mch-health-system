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

    <el-card class="work-card">
      <template #header>
        <div class="card-header">
          <span>待回复在线咨询</span>
          <el-tag type="warning">{{ pendingConsultations.length }} 条</el-tag>
        </div>
      </template>
      <el-table :data="pendingConsultations" max-height="320" stripe>
        <el-table-column prop="title" label="咨询标题" min-width="220" />
        <el-table-column prop="category" label="分类" width="130" />
        <el-table-column prop="content" label="问题描述" min-width="260" show-overflow-tooltip />
        <el-table-column prop="createTime" label="提交时间" width="180" />
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button type="primary" link @click="openConsultationReply(row)">回复</el-button>
            <el-button link @click="goToConsultation(row.id)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="pendingConsultations.length === 0" description="暂无待回复咨询" />
    </el-card>

    <el-card class="work-card">
      <template #header>
        <div class="card-header">
          <span>服务评价</span>
          <el-tag type="success">{{ feedbacks.length }} 条</el-tag>
        </div>
      </template>
      <el-table :data="feedbacks" max-height="320" stripe>
        <el-table-column prop="serviceName" label="服务项目" min-width="160" />
        <el-table-column prop="patientName" label="服务对象" width="120" />
        <el-table-column prop="rating" label="评分" width="140">
          <template #default="{ row }">
            <el-rate :model-value="row.rating" disabled />
          </template>
        </el-table-column>
        <el-table-column prop="content" label="评价内容" min-width="260" show-overflow-tooltip />
        <el-table-column prop="reply" label="医生回复" min-width="220" show-overflow-tooltip />
        <el-table-column label="操作" width="130">
          <template #default="{ row }">
            <el-button type="primary" link @click="openFeedbackReply(row)">{{ row.reply ? '修改回复' : '回复评价' }}</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="feedbacks.length === 0" description="暂无服务评价" />
    </el-card>

    <el-dialog v-model="consultationReplyVisible" title="回复在线咨询" width="620px">
      <el-descriptions v-if="selectedConsultation" :column="1" border class="dialog-desc">
        <el-descriptions-item label="咨询标题">{{ selectedConsultation.title }}</el-descriptions-item>
        <el-descriptions-item label="问题描述">{{ selectedConsultation.content }}</el-descriptions-item>
      </el-descriptions>
      <el-input
        v-model="consultationReply"
        type="textarea"
        :rows="5"
        maxlength="1000"
        show-word-limit
        placeholder="请输入医生回复"
      />
      <template #footer>
        <el-button @click="consultationReplyVisible = false">取消</el-button>
        <el-button type="primary" :loading="replyingConsultation" @click="submitConsultationReply">提交回复</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="feedbackReplyVisible" title="回复服务评价" width="560px">
      <el-input
        v-model="feedbackReply"
        type="textarea"
        :rows="4"
        maxlength="500"
        show-word-limit
        placeholder="请输入评价回复"
      />
      <template #footer>
        <el-button @click="feedbackReplyVisible = false">取消</el-button>
        <el-button type="primary" :loading="replyingFeedback" @click="submitFeedbackReply">提交回复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { replyAppointmentFeedback } from '@/api/appointment'
import { getPendingConsultations, replyConsultation } from '@/api/consultation'
import {
  completeAppointment,
  confirmAppointment,
  getDoctorAppointments,
  getDoctorFeedbacks,
  getHighRiskMaternal,
  getStatistics
} from '@/api/doctor'

const router = useRouter()
const statistics = reactive({
  maternalCount: 0,
  highRiskCount: 0,
  childCount: 0,
  appointmentCount: 0
})

const highRiskList = ref([])
const appointments = ref([])
const pendingConsultations = ref([])
const feedbacks = ref([])
const consultationReplyVisible = ref(false)
const feedbackReplyVisible = ref(false)
const selectedConsultation = ref(null)
const selectedFeedback = ref(null)
const consultationReply = ref('')
const feedbackReply = ref('')
const replyingConsultation = ref(false)
const replyingFeedback = ref(false)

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

const loadPendingConsultations = async () => {
  const res = await getPendingConsultations()
  if (res.code === 200) {
    pendingConsultations.value = res.data || []
  }
}

const loadFeedbacks = async () => {
  const res = await getDoctorFeedbacks()
  if (res.code === 200) {
    feedbacks.value = res.data || []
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

const openConsultationReply = (row) => {
  selectedConsultation.value = row
  consultationReply.value = row.reply || ''
  consultationReplyVisible.value = true
}

const submitConsultationReply = async () => {
  if (!selectedConsultation.value || !consultationReply.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  replyingConsultation.value = true
  try {
    const res = await replyConsultation(selectedConsultation.value.id, { reply: consultationReply.value })
    if (res.code === 200) {
      ElMessage.success('咨询已回复')
      consultationReplyVisible.value = false
      loadPendingConsultations()
    }
  } finally {
    replyingConsultation.value = false
  }
}

const goToConsultation = (id) => {
  router.push(`/consultation/detail/${id}`)
}

const openFeedbackReply = (row) => {
  selectedFeedback.value = row
  feedbackReply.value = row.reply || ''
  feedbackReplyVisible.value = true
}

const submitFeedbackReply = async () => {
  if (!selectedFeedback.value || !feedbackReply.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  replyingFeedback.value = true
  try {
    const res = await replyAppointmentFeedback(selectedFeedback.value.appointmentId, { reply: feedbackReply.value })
    if (res.code === 200) {
      ElMessage.success('评价已回复')
      feedbackReplyVisible.value = false
      loadFeedbacks()
    }
  } finally {
    replyingFeedback.value = false
  }
}

onMounted(() => {
  loadStatistics()
  loadHighRisk()
  loadAppointments()
  loadPendingConsultations()
  loadFeedbacks()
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

.work-card {
  margin-top: 20px;
}

.dialog-desc {
  margin-bottom: 16px;
}
</style>
