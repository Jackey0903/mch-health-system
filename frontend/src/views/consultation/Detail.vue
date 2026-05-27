<template>
  <div class="consultation-detail-container" v-loading="loading">
    <el-card v-if="consultation">
      <template #header>
        <div class="card-header">
          <div>
            <h2>{{ consultation.title }}</h2>
            <div class="meta">
              <el-tag :type="statusType(consultation.status)">{{ statusText(consultation.status) }}</el-tag>
              <span>分类：{{ consultation.category || '-' }}</span>
              <span>创建时间：{{ consultation.createTime }}</span>
            </div>
          </div>
          <el-button
            v-if="!isDoctor && (consultation.status === 1 || consultation.status === 2)"
            type="danger"
            plain
            @click="handleClose"
          >
            关闭咨询
          </el-button>
        </div>
      </template>

      <el-descriptions :column="1" border>
        <el-descriptions-item label="问题描述">
          <div class="content-block">{{ consultation.content }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="医生回复">
          <div class="content-block">{{ consultation.reply || '医生暂未回复' }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="回复时间">
          {{ consultation.replyTime || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="用户评价">
          {{ consultation.evaluation || (consultation.rating ? `已评分 ${consultation.rating} 星` : '暂未评价') }}
        </el-descriptions-item>
      </el-descriptions>

      <div class="reply-box" v-if="isDoctor && consultation.status === 1">
        <h3>医生回复</h3>
        <el-input
          v-model="replyContent"
          type="textarea"
          :rows="5"
          maxlength="1000"
          show-word-limit
          placeholder="请输入回复内容"
        />
        <el-button type="primary" :loading="replying" style="margin-top: 12px" @click="submitReply">提交回复</el-button>
      </div>

      <div class="rating-box" v-if="consultation.status === 2 && !consultation.rating">
        <h3>咨询评价</h3>
        <el-rate v-model="rating" />
        <el-input
          v-model="ratingComment"
          type="textarea"
          :rows="3"
          placeholder="请输入评价内容（可选）"
          style="margin-top: 12px"
        />
        <el-button type="primary" style="margin-top: 12px" @click="submitRating">提交评价</el-button>
      </div>
    </el-card>

    <el-empty v-if="!loading && !consultation" description="咨询不存在">
      <el-button type="primary" @click="$router.push('/consultation/list')">返回列表</el-button>
    </el-empty>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { closeConsultation, getConsultationDetail, rateConsultation, replyConsultation } from '@/api/consultation'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const userStore = useUserStore()
const loading = ref(false)
const consultation = ref(null)
const rating = ref(5)
const ratingComment = ref('')
const replyContent = ref('')
const replying = ref(false)
const isDoctor = userStore.userRole === 'doctor' || userStore.userRole === 'admin'

const statusText = (status) => ({
  1: '待回复',
  2: '已回复',
  3: '已完成',
  4: '已关闭'
}[status] || '未知')

const statusType = (status) => ({
  1: 'warning',
  2: 'success',
  3: 'info',
  4: 'danger'
}[status] || 'info')

const loadDetail = async () => {
  loading.value = true
  try {
    const res = await getConsultationDetail(route.params.id)
    if (res.code === 200) {
      consultation.value = res.data
    }
  } finally {
    loading.value = false
  }
}

const handleClose = async () => {
  try {
    await ElMessageBox.confirm('关闭后将无法继续评价或跟踪，确定继续吗？', '提示', { type: 'warning' })
    const res = await closeConsultation(consultation.value.id)
    if (res.code === 200) {
      ElMessage.success('咨询已关闭')
      consultation.value.status = 4
    }
  } catch {
    // ignore
  }
}

const submitRating = async () => {
  try {
    const res = await rateConsultation(consultation.value.id, {
      rating: rating.value,
      evaluation: ratingComment.value
    })
    if (res.code === 200) {
      ElMessage.success('评价成功')
      consultation.value = res.data
    }
  } catch {
    ElMessage.error('评价失败')
  }
}

const submitReply = async () => {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  replying.value = true
  try {
    const res = await replyConsultation(consultation.value.id, { reply: replyContent.value })
    if (res.code === 200) {
      ElMessage.success('回复成功')
      consultation.value = res.data
    }
  } catch {
    ElMessage.error('回复失败')
  } finally {
    replying.value = false
  }
}

onMounted(() => {
  loadDetail()
})
</script>

<style scoped>
.consultation-detail-container {
  padding: 20px;
  max-width: 900px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  gap: 20px;
}

.card-header h2 {
  margin: 0 0 8px;
}

.meta {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  color: #909399;
}

.content-block {
  white-space: pre-wrap;
  line-height: 1.7;
}

.rating-box {
  margin-top: 24px;
}

.reply-box {
  margin-top: 24px;
}
</style>
