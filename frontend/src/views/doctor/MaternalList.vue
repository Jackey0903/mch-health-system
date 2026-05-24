<template>
  <div class="maternal-list-container">
    <el-card>
      <template #header>
        <span>孕产妇列表</span>
      </template>

      <el-form :inline="true" class="search-form">
        <el-form-item label="关键词">
          <el-input v-model="search.keyword" placeholder="姓名/手机号" clearable />
        </el-form-item>
        <el-form-item label="高危">
          <el-select v-model="search.highRisk" clearable placeholder="全部">
            <el-option label="是" :value="1" />
            <el-option label="否" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="name" label="姓名" width="120" />
        <el-table-column prop="phone" label="手机号" width="140" />
        <el-table-column prop="lastMenstrualPeriod" label="末次月经" width="130" />
        <el-table-column prop="expectedDueDate" label="预产期" width="130" />
        <el-table-column prop="gravidity" label="孕次" width="80" />
        <el-table-column prop="parity" label="产次" width="80" />
        <el-table-column prop="isHighRisk" label="高危" width="100">
          <template #default="{ row }">
            <el-tag :type="row.isHighRisk ? 'danger' : 'success'">{{ row.isHighRisk ? '是' : '否' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="highRiskFactors" label="高危因素" min-width="180" />
        <el-table-column label="操作" width="260">
          <template #default="{ row }">
            <el-button type="warning" link @click="openRiskDialog(row)">设置高危</el-button>
            <el-button type="primary" link @click="openDeliveryDialog(row)">分娩记录</el-button>
            <el-button type="success" link @click="openReminderDialog(row)">推送提醒</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="page"
        v-model:page-size="size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        class="pagination"
        @size-change="loadData"
        @current-change="loadData"
      />
    </el-card>

    <el-dialog v-model="riskDialogVisible" title="设置高危状态" width="420px">
      <el-form label-width="100px">
        <el-form-item label="高危状态">
          <el-radio-group v-model="riskForm.highRisk">
            <el-radio :value="1">高危</el-radio>
            <el-radio :value="0">普通</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="高危因素">
          <el-input v-model="riskForm.riskFactors" type="textarea" :rows="4" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="riskDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveRisk">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="deliveryDialogVisible" width="900px" title="分娩记录管理">
      <div class="delivery-toolbar">
        <span>当前档案：{{ currentRow?.name }}</span>
        <el-button type="primary" @click="showDeliveryCreateForm">新增记录</el-button>
      </div>

      <el-table :data="deliveryRecords" v-loading="deliveryLoading" stripe style="margin-top: 16px">
        <el-table-column prop="deliveryDate" label="分娩日期" width="130" />
        <el-table-column prop="deliveryType" label="分娩方式" width="120">
          <template #default="{ row }">
            {{ deliveryTypeText(row.deliveryType) }}
          </template>
        </el-table-column>
        <el-table-column prop="gestationalWeeks" label="孕周" width="90" />
        <el-table-column prop="babyGender" label="婴儿性别" width="100">
          <template #default="{ row }">
            {{ row.babyGender === 1 ? '男' : row.babyGender === 0 ? '女' : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="babyWeight" label="出生体重(g)" width="120" />
        <el-table-column prop="babyLength" label="出生身长(cm)" width="120" />
        <el-table-column prop="doctorName" label="医生" width="120" />
        <el-table-column prop="remark" label="备注" min-width="140" />
        <el-table-column label="操作" width="140">
          <template #default="{ row }">
            <el-button type="primary" link @click="editDelivery(row)">编辑</el-button>
            <el-button type="danger" link @click="deleteRecord(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-form
        v-if="showDeliveryForm"
        :model="deliveryForm"
        label-width="100px"
        class="delivery-form"
      >
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="分娩日期">
              <el-date-picker v-model="deliveryForm.deliveryDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分娩方式">
              <el-select v-model="deliveryForm.deliveryType" style="width: 100%">
                <el-option label="顺产" :value="1" />
                <el-option label="剖宫产" :value="2" />
                <el-option label="助产" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="孕周">
              <el-input-number v-model="deliveryForm.gestationalWeeks" :min="20" :max="45" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="婴儿性别">
              <el-radio-group v-model="deliveryForm.babyGender">
                <el-radio :value="1">男</el-radio>
                <el-radio :value="0">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="出生体重(g)">
              <el-input-number v-model="deliveryForm.babyWeight" :min="500" :max="8000" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出生身长(cm)">
              <el-input-number v-model="deliveryForm.babyLength" :precision="1" :min="20" :max="80" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="接生医生">
          <el-input v-model="deliveryForm.doctorName" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="deliveryForm.remark" type="textarea" :rows="3" />
        </el-form-item>
        <div class="delivery-actions">
          <el-button @click="showDeliveryForm = false">取消</el-button>
          <el-button type="primary" @click="saveDelivery">保存记录</el-button>
        </div>
      </el-form>
    </el-dialog>

    <el-dialog v-model="reminderDialogVisible" title="推送健康指导" width="520px">
      <el-form :model="reminderForm" label-width="100px">
        <el-form-item label="提醒类型">
          <el-select v-model="reminderForm.reminderType" style="width: 100%">
            <el-option label="产检提醒" :value="1" />
            <el-option label="健康提醒" :value="3" />
            <el-option label="系统通知" :value="4" />
            <el-option label="视频宣教" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="提醒标题">
          <el-input v-model="reminderForm.title" />
        </el-form-item>
        <el-form-item label="提醒内容">
          <el-input v-model="reminderForm.content" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item label="视频地址">
          <el-input v-model="reminderForm.videoUrl" placeholder="可选：推送健康宣教视频URL" />
        </el-form-item>
        <el-form-item v-if="reminderForm.videoUrl" label="视频预览">
          <video class="push-video" :src="reminderForm.videoUrl" controls preload="metadata"></video>
        </el-form-item>
        <el-form-item label="提醒时间">
          <el-date-picker v-model="reminderForm.reminderTime" type="datetime" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reminderDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveReminder">发送</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  createMaternalReminder,
  deleteDeliveryRecord,
  getDeliveryRecords,
  getMaternalList,
  saveDeliveryRecord,
  updateDeliveryRecord,
  updateHighRiskStatus
} from '@/api/doctor'

const loading = ref(false)
const deliveryLoading = ref(false)
const tableData = ref([])
const deliveryRecords = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const currentRow = ref(null)
const riskDialogVisible = ref(false)
const deliveryDialogVisible = ref(false)
const showDeliveryForm = ref(false)
const reminderDialogVisible = ref(false)

const search = reactive({
  keyword: '',
  highRisk: null
})

const riskForm = reactive({
  highRisk: 0,
  riskFactors: ''
})

const deliveryForm = reactive({
  id: null,
  deliveryDate: '',
  deliveryType: 1,
  gestationalWeeks: 40,
  babyGender: 1,
  babyWeight: null,
  babyLength: null,
  doctorName: '',
  remark: ''
})

const reminderForm = reactive({
  reminderType: 3,
  title: '',
  content: '',
  videoUrl: '',
  reminderTime: ''
})

const deliveryTypeText = (value) => ({
  1: '顺产',
  2: '剖宫产',
  3: '助产'
}[value] || '-')

const loadData = async () => {
  loading.value = true
  try {
    const res = await getMaternalList({
      keyword: search.keyword,
      highRisk: search.highRisk,
      page: page.value,
      size: size.value
    })
    if (res.code === 200) {
      tableData.value = res.data?.list || []
      total.value = res.data?.total || 0
    }
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  search.keyword = ''
  search.highRisk = null
  page.value = 1
  loadData()
}

const openRiskDialog = (row) => {
  currentRow.value = row
  riskForm.highRisk = row.isHighRisk || 0
  riskForm.riskFactors = row.highRiskFactors || ''
  riskDialogVisible.value = true
}

const saveRisk = async () => {
  if (!currentRow.value) return
  const res = await updateHighRiskStatus(currentRow.value.id, {
    highRisk: riskForm.highRisk,
    riskFactors: riskForm.riskFactors
  })
  if (res.code === 200) {
    ElMessage.success('高危状态已更新')
    riskDialogVisible.value = false
    loadData()
  }
}

const openDeliveryDialog = async (row) => {
  currentRow.value = row
  showDeliveryForm.value = false
  Object.assign(deliveryForm, {
    id: null,
    deliveryDate: '',
    deliveryType: 1,
    gestationalWeeks: 40,
    babyGender: 1,
    babyWeight: null,
    babyLength: null,
    doctorName: '',
    remark: ''
  })
  deliveryDialogVisible.value = true
  await loadDeliveryRecords()
}

const showDeliveryCreateForm = () => {
  Object.assign(deliveryForm, {
    id: null,
    deliveryDate: '',
    deliveryType: 1,
    gestationalWeeks: 40,
    babyGender: 1,
    babyWeight: null,
    babyLength: null,
    doctorName: '',
    remark: ''
  })
  showDeliveryForm.value = true
}

const editDelivery = (row) => {
  Object.assign(deliveryForm, {
    id: row.id,
    deliveryDate: row.deliveryDate || '',
    deliveryType: row.deliveryType || 1,
    gestationalWeeks: row.gestationalWeeks || 40,
    babyGender: row.babyGender ?? 1,
    babyWeight: row.babyWeight,
    babyLength: row.babyLength,
    doctorName: row.doctorName || '',
    remark: row.remark || ''
  })
  showDeliveryForm.value = true
}

const openReminderDialog = (row) => {
  currentRow.value = row
  Object.assign(reminderForm, {
    reminderType: 3,
    title: `${row.name}健康指导提醒`,
    content: row.isHighRisk ? `请及时复诊并持续关注高危因素：${row.highRiskFactors || '请遵医嘱管理孕期健康。'}` : '请按时参加产检并持续关注孕期健康指标。',
    videoUrl: '',
    reminderTime: ''
  })
  reminderDialogVisible.value = true
}

const loadDeliveryRecords = async () => {
  if (!currentRow.value) return
  deliveryLoading.value = true
  try {
    const res = await getDeliveryRecords(currentRow.value.id)
    if (res.code === 200) {
      deliveryRecords.value = res.data || []
    }
  } finally {
    deliveryLoading.value = false
  }
}

const saveDelivery = async () => {
  if (!currentRow.value) return
  const payload = {
    ...deliveryForm,
    deliveryDate: deliveryForm.deliveryDate || null
  }
  const res = deliveryForm.id
    ? await updateDeliveryRecord(currentRow.value.id, deliveryForm.id, payload)
    : await saveDeliveryRecord(currentRow.value.id, payload)
  if (res.code === 200) {
    ElMessage.success(deliveryForm.id ? '分娩记录已更新' : '分娩记录已保存')
    showDeliveryForm.value = false
    loadDeliveryRecords()
  }
}

const deleteRecord = async (id) => {
  if (!currentRow.value) return
  const res = await deleteDeliveryRecord(currentRow.value.id, id)
  if (res.code === 200) {
    ElMessage.success('删除成功')
    loadDeliveryRecords()
  }
}

const saveReminder = async () => {
  if (!currentRow.value) return
  const reminderTime = reminderForm.reminderTime ? new Date(reminderForm.reminderTime) : null
  const payload = {
    reminderType: reminderForm.reminderType,
    title: reminderForm.title,
    content: reminderForm.content,
    videoUrl: reminderForm.videoUrl || null,
    reminderDate: reminderTime
      ? `${reminderTime.getFullYear()}-${String(reminderTime.getMonth() + 1).padStart(2, '0')}-${String(reminderTime.getDate()).padStart(2, '0')}`
      : new Date().toISOString().slice(0, 10),
    reminderTime: reminderTime
      ? `${reminderTime.getFullYear()}-${String(reminderTime.getMonth() + 1).padStart(2, '0')}-${String(reminderTime.getDate()).padStart(2, '0')}T${String(reminderTime.getHours()).padStart(2, '0')}:${String(reminderTime.getMinutes()).padStart(2, '0')}:${String(reminderTime.getSeconds()).padStart(2, '0')}`
      : null
  }
  const res = await createMaternalReminder(currentRow.value.id, payload)
  if (res.code === 200) {
    ElMessage.success('健康指导已推送')
    reminderDialogVisible.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.maternal-list-container {
  padding: 20px;
}

.search-form {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  justify-content: flex-end;
}

.delivery-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.delivery-form {
  margin-top: 20px;
  border-top: 1px solid #ebeef5;
  padding-top: 20px;
}

.delivery-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.push-video {
  width: 100%;
  max-height: 220px;
  background: #000;
}
</style>
