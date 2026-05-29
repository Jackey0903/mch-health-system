<template>
  <div class="maternal-list-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>孕产妇列表</span>
          <el-button type="primary" @click="openProfileDialog()">新建孕妇档案</el-button>
        </div>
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
        <el-table-column label="绑定家长" width="100">
          <template #default="{ row }">
            <el-tag :type="row.userId ? 'success' : 'info'">{{ row.userId ? '已绑定' : '未绑定' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="460">
          <template #default="{ row }">
            <div class="operation-buttons">
              <el-button type="primary" link @click="openProfileDialog(row)">编辑档案</el-button>
              <el-button type="primary" link @click="viewCheckups(row)">查看产检记录</el-button>
              <el-button type="warning" link @click="openRiskDialog(row)">设置高危</el-button>
              <el-button type="primary" link @click="openDeliveryDialog(row)">分娩记录</el-button>
              <el-button type="success" link @click="openReminderDialog(row)">推送提醒</el-button>
              <el-button v-if="!row.userId" type="info" link @click="openBindDialog(row)">绑定家长</el-button>
              <el-button v-else type="danger" link @click="handleUnbind(row)">解绑家长</el-button>
            </div>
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

    <el-dialog v-model="profileDialogVisible" :title="profileForm.id ? '编辑孕妇档案' : '新建孕妇档案'" width="760px">
      <el-form ref="profileFormRef" :model="profileForm" :rules="profileRules" label-width="110px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="姓名" prop="name">
              <el-input v-model="profileForm.name" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="profileForm.phone" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="出生日期" prop="birthDate">
              <el-date-picker v-model="profileForm.birthDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="身份证号" prop="idCard">
              <el-input v-model="profileForm.idCard" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="末次月经" prop="lastMenstrualPeriod">
              <el-date-picker v-model="profileForm.lastMenstrualPeriod" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="血型" prop="bloodType">
              <el-select v-model="profileForm.bloodType" clearable style="width: 100%">
                <el-option label="A型" value="A" />
                <el-option label="B型" value="B" />
                <el-option label="AB型" value="AB" />
                <el-option label="O型" value="O" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="孕次" prop="gravidity">
              <el-input-number v-model="profileForm.gravidity" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="产次" prop="parity">
              <el-input-number v-model="profileForm.parity" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="流产次数" prop="abortionCount">
              <el-input-number v-model="profileForm.abortionCount" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="身高(cm)" prop="height">
              <el-input-number v-model="profileForm.height" :precision="1" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="孕前体重(kg)" prop="prePregnancyWeight">
              <el-input-number v-model="profileForm.prePregnancyWeight" :precision="1" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="丈夫姓名" prop="husbandName">
              <el-input v-model="profileForm.husbandName" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="丈夫电话" prop="husbandPhone">
              <el-input v-model="profileForm.husbandPhone" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="现住址" prop="currentAddress">
          <el-input v-model="profileForm.currentAddress" />
        </el-form-item>
        <el-form-item label="高危状态" prop="isHighRisk">
          <el-radio-group v-model="profileForm.isHighRisk">
            <el-radio :value="1">高危</el-radio>
            <el-radio :value="0">普通</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="高危因素" prop="highRiskFactors">
          <el-input v-model="profileForm.highRiskFactors" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="过敏史" prop="allergyHistory">
          <el-input v-model="profileForm.allergyHistory" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="既往病史" prop="medicalHistory">
          <el-input v-model="profileForm.medicalHistory" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="家族史" prop="familyHistory">
          <el-input v-model="profileForm.familyHistory" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="profileDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="profileSaving" @click="saveProfile">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="bindDialogVisible" title="绑定家长用户" width="460px">
      <el-form label-width="100px">
        <el-form-item label="孕妇档案">
          <span>{{ currentRow?.name || '-' }}</span>
        </el-form-item>
        <el-form-item label="家长用户">
          <el-select v-model="bindForm.userId" filterable placeholder="请选择家长用户" style="width: 100%">
            <el-option
              v-for="parent in parents"
              :key="parent.id"
              :label="`${parent.realName}${parent.phone ? '（' + parent.phone + '）' : ''}`"
              :value="parent.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="bindDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="bindSaving" @click="saveBind">保存绑定</el-button>
      </template>
    </el-dialog>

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
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  bindMaternalParent,
  createMaternalProfile,
  createMaternalReminder,
  deleteDeliveryRecord,
  getDeliveryRecords,
  getMaternalList,
  getParentUsers,
  saveDeliveryRecord,
  unbindMaternalParent,
  updateDeliveryRecord,
  updateMaternalProfile,
  updateHighRiskStatus
} from '@/api/doctor'

const router = useRouter()
const loading = ref(false)
const deliveryLoading = ref(false)
const profileSaving = ref(false)
const bindSaving = ref(false)
const tableData = ref([])
const deliveryRecords = ref([])
const parents = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const currentRow = ref(null)
const profileDialogVisible = ref(false)
const bindDialogVisible = ref(false)
const riskDialogVisible = ref(false)
const deliveryDialogVisible = ref(false)
const showDeliveryForm = ref(false)
const reminderDialogVisible = ref(false)
const profileFormRef = ref(null)

const search = reactive({
  keyword: '',
  highRisk: null
})

const riskForm = reactive({
  highRisk: 0,
  riskFactors: ''
})

const bindForm = reactive({
  userId: null
})

const profileForm = reactive({
  id: null,
  userId: null,
  name: '',
  idCard: '',
  birthDate: '',
  nationality: '',
  maritalStatus: null,
  education: '',
  occupation: '',
  phone: '',
  currentAddress: '',
  registeredAddress: '',
  husbandName: '',
  husbandPhone: '',
  lastMenstrualPeriod: '',
  gravidity: 1,
  parity: 0,
  abortionCount: 0,
  gestationalWeeks: null,
  bloodType: '',
  height: null,
  prePregnancyWeight: null,
  isHighRisk: 0,
  highRiskFactors: '',
  allergyHistory: '',
  medicalHistory: '',
  familyHistory: '',
  hospitalId: null,
  doctorId: null,
  registrationDate: '',
  status: 1,
  remark: ''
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

const profileRules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  birthDate: [{ required: true, message: '请选择出生日期', trigger: 'change' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }]
}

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

const resetProfileForm = () => {
  Object.assign(profileForm, {
    id: null,
    userId: null,
    name: '',
    idCard: '',
    birthDate: '',
    nationality: '',
    maritalStatus: null,
    education: '',
    occupation: '',
    phone: '',
    currentAddress: '',
    registeredAddress: '',
    husbandName: '',
    husbandPhone: '',
    lastMenstrualPeriod: '',
    gravidity: 1,
    parity: 0,
    abortionCount: 0,
    gestationalWeeks: null,
    bloodType: '',
    height: null,
    prePregnancyWeight: null,
    isHighRisk: 0,
    highRiskFactors: '',
    allergyHistory: '',
    medicalHistory: '',
    familyHistory: '',
    hospitalId: null,
    doctorId: null,
    registrationDate: '',
    status: 1,
    remark: ''
  })
}

const openProfileDialog = (row = null) => {
  resetProfileForm()
  if (row) {
    Object.assign(profileForm, {
      id: row.id,
      userId: row.userId,
      name: row.name || '',
      idCard: row.idCard || '',
      birthDate: row.birthDate || '',
      nationality: row.nationality || '',
      maritalStatus: row.maritalStatus ?? null,
      education: row.education || '',
      occupation: row.occupation || '',
      phone: row.phone || '',
      currentAddress: row.currentAddress || '',
      registeredAddress: row.registeredAddress || '',
      husbandName: row.husbandName || '',
      husbandPhone: row.husbandPhone || '',
      lastMenstrualPeriod: row.lastMenstrualPeriod || '',
      gravidity: row.gravidity ?? 1,
      parity: row.parity ?? 0,
      abortionCount: row.abortionCount ?? 0,
      gestationalWeeks: row.gestationalWeeks ?? null,
      bloodType: row.bloodType || '',
      height: row.height ?? null,
      prePregnancyWeight: row.prePregnancyWeight ?? null,
      isHighRisk: row.isHighRisk ?? 0,
      highRiskFactors: row.highRiskFactors || '',
      allergyHistory: row.allergyHistory || '',
      medicalHistory: row.medicalHistory || '',
      familyHistory: row.familyHistory || '',
      hospitalId: row.hospitalId ?? null,
      doctorId: row.doctorId ?? null,
      registrationDate: row.registrationDate || '',
      status: row.status ?? 1,
      remark: row.remark || ''
    })
  }
  profileDialogVisible.value = true
}

const saveProfile = async () => {
  const valid = await profileFormRef.value?.validate().catch(() => false)
  if (!valid) return

  profileSaving.value = true
  try {
    const payload = { ...profileForm }
    const res = profileForm.id
      ? await updateMaternalProfile(profileForm.id, payload)
      : await createMaternalProfile(payload)
    if (res.code === 200) {
      ElMessage.success(profileForm.id ? '孕妇档案已更新' : '孕妇档案已创建')
      profileDialogVisible.value = false
      loadData()
    }
  } finally {
    profileSaving.value = false
  }
}

const viewCheckups = (row) => {
  router.push({
    path: '/maternal/checkup',
    query: { profileId: row.id, name: row.name }
  })
}

const loadParents = async () => {
  const res = await getParentUsers()
  if (res.code === 200) {
    parents.value = res.data || []
  }
}

const openBindDialog = async (row) => {
  currentRow.value = row
  bindForm.userId = row.userId || null
  if (parents.value.length === 0) {
    await loadParents()
  }
  bindDialogVisible.value = true
}

const saveBind = async () => {
  if (!currentRow.value || !bindForm.userId) {
    ElMessage.warning('请选择家长用户')
    return
  }
  bindSaving.value = true
  try {
    const res = await bindMaternalParent(currentRow.value.id, bindForm.userId)
    if (res.code === 200) {
      ElMessage.success('家长已绑定')
      bindDialogVisible.value = false
      loadData()
    }
  } finally {
    bindSaving.value = false
  }
}

const handleUnbind = async (row) => {
  try {
    await ElMessageBox.confirm('确定解绑该孕妇档案的家长用户吗？', '提示', { type: 'warning' })
    const res = await unbindMaternalParent(row.id)
    if (res.code === 200) {
      ElMessage.success('家长已解绑')
      loadData()
    }
  } catch {
    // ignore
  }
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

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}

.operation-buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 2px 8px;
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
