<template>
  <div class="family-container">
    <div class="page-header">
      <div>
        <h2>家庭管理</h2>
        <p>统一管理当前账户绑定的孕妇档案、儿童档案和家庭联系人</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="openMaternalDialog">{{ maternalProfile ? '编辑孕妇档案' : '绑定孕妇' }}</el-button>
        <el-button type="success" @click="openChildDialog()">绑定儿童</el-button>
        <el-button @click="showAddMemberDialog">添加家庭成员</el-button>
      </div>
    </div>

    <el-row :gutter="20" class="overview-row">
      <el-col :span="10">
        <el-card class="section-card" v-loading="loading">
          <template #header>
            <div class="card-header">
              <span>已绑定孕妇</span>
              <el-tag :type="maternalProfile ? 'success' : 'info'">{{ maternalProfile ? '已绑定' : '未绑定' }}</el-tag>
            </div>
          </template>

          <el-descriptions v-if="maternalProfile" :column="1" border>
            <el-descriptions-item label="姓名">{{ maternalProfile.name || '-' }}</el-descriptions-item>
            <el-descriptions-item label="手机号">{{ maternalProfile.phone || '-' }}</el-descriptions-item>
            <el-descriptions-item label="末次月经">{{ maternalProfile.lastMenstrualPeriod || '-' }}</el-descriptions-item>
            <el-descriptions-item label="预产期">{{ maternalProfile.expectedDueDate || '-' }}</el-descriptions-item>
            <el-descriptions-item label="高危状态">
              <el-tag :type="maternalProfile.isHighRisk ? 'danger' : 'success'">
                {{ maternalProfile.isHighRisk ? '高危' : '普通' }}
              </el-tag>
            </el-descriptions-item>
          </el-descriptions>

          <el-empty v-else description="暂无绑定孕妇档案">
            <el-button type="primary" @click="openMaternalDialog">立即绑定</el-button>
          </el-empty>
        </el-card>
      </el-col>

      <el-col :span="14">
        <el-card class="section-card" v-loading="loading">
          <template #header>
            <div class="card-header">
              <span>已绑定儿童</span>
              <el-tag type="success">{{ children.length }} 人</el-tag>
            </div>
          </template>

          <el-table v-if="children.length" :data="children" stripe>
            <el-table-column prop="name" label="姓名" min-width="100" />
            <el-table-column prop="gender" label="性别" width="80">
              <template #default="{ row }">{{ row.gender === 1 ? '男' : '女' }}</template>
            </el-table-column>
            <el-table-column prop="birthDate" label="出生日期" width="120" />
            <el-table-column prop="birthWeight" label="出生体重" width="110">
              <template #default="{ row }">{{ row.birthWeight ? `${row.birthWeight}kg` : '-' }}</template>
            </el-table-column>
            <el-table-column prop="bloodType" label="血型" width="80" />
            <el-table-column label="操作" width="100">
              <template #default="{ row }">
                <el-button type="primary" link @click="openChildDialog(row)">编辑</el-button>
              </template>
            </el-table-column>
          </el-table>

          <el-empty v-else description="暂无绑定儿童档案">
            <el-button type="success" @click="openChildDialog()">立即绑定</el-button>
          </el-empty>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="section-card">
      <template #header>
        <div class="card-header">
          <span>家庭成员</span>
          <el-button type="primary" @click="showAddMemberDialog">添加成员</el-button>
        </div>
      </template>

      <el-table :data="familyMembers" v-loading="loading" stripe>
        <el-table-column prop="realName" label="姓名" />
        <el-table-column prop="gender" label="性别" width="80">
          <template #default="{ row }">
            {{ row.gender === 1 ? '男' : '女' }}
          </template>
        </el-table-column>
        <el-table-column prop="relationship" label="关系" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column prop="birthDate" label="出生日期" />
        <el-table-column prop="remark" label="备注" min-width="160" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="primary" link @click="editMember(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="memberDialogVisible" :title="isEditMember ? '编辑成员' : '添加成员'" width="500px">
      <el-form ref="memberFormRef" :model="memberForm" :rules="memberRules" label-width="100px">
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="memberForm.realName" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="memberForm.gender">
            <el-radio :value="1">男</el-radio>
            <el-radio :value="0">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="关系" prop="relationship">
          <el-select v-model="memberForm.relationship" style="width: 100%">
            <el-option label="配偶" value="配偶" />
            <el-option label="子女" value="子女" />
            <el-option label="父母" value="父母" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="memberForm.phone" />
        </el-form-item>
        <el-form-item label="出生日期" prop="birthDate">
          <el-date-picker v-model="memberForm.birthDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="memberForm.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="memberDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveMember">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="maternalDialogVisible" title="绑定孕妇档案" width="620px">
      <el-form ref="maternalFormRef" :model="maternalForm" :rules="maternalRules" label-width="110px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="maternalForm.name" />
        </el-form-item>
        <el-form-item label="出生日期" prop="birthDate">
          <el-date-picker v-model="maternalForm.birthDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="maternalForm.phone" />
        </el-form-item>
        <el-form-item label="末次月经" prop="lastMenstrualPeriod">
          <el-date-picker v-model="maternalForm.lastMenstrualPeriod" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="孕次" prop="gravidity">
              <el-input-number v-model="maternalForm.gravidity" :min="0" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="产次" prop="parity">
              <el-input-number v-model="maternalForm.parity" :min="0" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="丈夫姓名" prop="husbandName">
          <el-input v-model="maternalForm.husbandName" />
        </el-form-item>
        <el-form-item label="丈夫电话" prop="husbandPhone">
          <el-input v-model="maternalForm.husbandPhone" />
        </el-form-item>
        <el-form-item label="既往病史" prop="medicalHistory">
          <el-input v-model="maternalForm.medicalHistory" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="maternalDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveMaternal">保存绑定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="childDialogVisible" :title="childForm.id ? '编辑儿童档案' : '绑定儿童档案'" width="540px">
      <el-form ref="childFormRef" :model="childForm" :rules="childRules" label-width="110px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="childForm.name" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="childForm.gender">
            <el-radio :value="1">男</el-radio>
            <el-radio :value="0">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="出生日期" prop="birthDate">
          <el-date-picker v-model="childForm.birthDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="出生体重(kg)" prop="birthWeight">
          <el-input-number v-model="childForm.birthWeight" :precision="2" :step="0.1" />
        </el-form-item>
        <el-form-item label="出生身长(cm)" prop="birthLength">
          <el-input-number v-model="childForm.birthLength" :precision="1" />
        </el-form-item>
        <el-form-item label="血型" prop="bloodType">
          <el-select v-model="childForm.bloodType" clearable style="width: 100%">
            <el-option label="A型" value="A" />
            <el-option label="B型" value="B" />
            <el-option label="AB型" value="AB" />
            <el-option label="O型" value="O" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="childDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveChild">保存绑定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getFamilyMembers, addFamilyMember, updateFamilyMember, deleteFamilyMember } from '@/api/user'
import { getProfile, saveProfile } from '@/api/maternal'
import { getChildren, createChild, updateChild } from '@/api/child'

const loading = ref(false)
const saving = ref(false)
const familyMembers = ref([])
const maternalProfile = ref(null)
const children = ref([])

const memberDialogVisible = ref(false)
const maternalDialogVisible = ref(false)
const childDialogVisible = ref(false)
const isEditMember = ref(false)
const memberFormRef = ref(null)
const maternalFormRef = ref(null)
const childFormRef = ref(null)

const memberForm = reactive({
  id: null,
  realName: '',
  gender: 1,
  relationship: '',
  phone: '',
  birthDate: '',
  remark: ''
})

const maternalForm = reactive({
  name: '',
  birthDate: '',
  phone: '',
  husbandName: '',
  husbandPhone: '',
  lastMenstrualPeriod: '',
  gravidity: 1,
  parity: 0,
  medicalHistory: ''
})

const childForm = reactive({
  id: null,
  name: '',
  gender: 1,
  birthDate: '',
  birthWeight: null,
  birthLength: null,
  bloodType: ''
})

const memberRules = {
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  relationship: [{ required: true, message: '请选择关系', trigger: 'change' }]
}

const maternalRules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  birthDate: [{ required: true, message: '请选择出生日期', trigger: 'change' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
  lastMenstrualPeriod: [{ required: true, message: '请选择末次月经', trigger: 'change' }]
}

const childRules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  birthDate: [{ required: true, message: '请选择出生日期', trigger: 'change' }]
}

const showAddMemberDialog = () => {
  isEditMember.value = false
  Object.assign(memberForm, { id: null, realName: '', gender: 1, relationship: '', phone: '', birthDate: '', remark: '' })
  memberDialogVisible.value = true
}

const editMember = (row) => {
  isEditMember.value = true
  Object.assign(memberForm, row)
  memberDialogVisible.value = true
}

const saveMember = async () => {
  const valid = await memberFormRef.value?.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    const res = isEditMember.value
      ? await updateFamilyMember(memberForm.id, memberForm)
      : await addFamilyMember(memberForm)
    if (res.code === 200) {
      memberDialogVisible.value = false
      ElMessage.success('保存成功')
      loadFamilyOverview()
    }
  } finally {
    saving.value = false
  }
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定要删除该家庭成员吗？', '提示', { type: 'warning' })
    .then(async () => {
      const res = await deleteFamilyMember(id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadFamilyOverview()
      }
    })
    .catch(() => {})
}

const openMaternalDialog = () => {
  Object.assign(maternalForm, {
    name: maternalProfile.value?.name || '',
    birthDate: maternalProfile.value?.birthDate || '',
    phone: maternalProfile.value?.phone || '',
    husbandName: maternalProfile.value?.husbandName || '',
    husbandPhone: maternalProfile.value?.husbandPhone || '',
    lastMenstrualPeriod: maternalProfile.value?.lastMenstrualPeriod || '',
    gravidity: maternalProfile.value?.gravidity ?? 1,
    parity: maternalProfile.value?.parity ?? 0,
    medicalHistory: maternalProfile.value?.medicalHistory || ''
  })
  maternalDialogVisible.value = true
}

const saveMaternal = async () => {
  const valid = await maternalFormRef.value?.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    const payload = { ...(maternalProfile.value || {}), ...maternalForm }
    const res = await saveProfile(payload)
    if (res.code === 200) {
      maternalDialogVisible.value = false
      ElMessage.success('孕妇档案已绑定')
      loadFamilyOverview()
    }
  } finally {
    saving.value = false
  }
}

const openChildDialog = (child = null) => {
  Object.assign(childForm, {
    id: child?.id || null,
    name: child?.name || '',
    gender: child?.gender ?? 1,
    birthDate: child?.birthDate || '',
    birthWeight: child?.birthWeight || null,
    birthLength: child?.birthLength || null,
    bloodType: child?.bloodType || ''
  })
  childDialogVisible.value = true
}

const saveChild = async () => {
  const valid = await childFormRef.value?.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    const res = childForm.id ? await updateChild(childForm.id, childForm) : await createChild(childForm)
    if (res.code === 200) {
      childDialogVisible.value = false
      ElMessage.success('儿童档案已绑定')
      loadFamilyOverview()
    }
  } finally {
    saving.value = false
  }
}

const loadFamilyOverview = async () => {
  loading.value = true
  try {
    const [memberRes, maternalRes, childRes] = await Promise.all([
      getFamilyMembers(),
      getProfile(),
      getChildren()
    ])
    familyMembers.value = memberRes.data || []
    maternalProfile.value = maternalRes.data || null
    children.value = childRes.data || []
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadFamilyOverview()
})
</script>

<style scoped>
.family-container {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 20px;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0 0 6px;
}

.page-header p {
  margin: 0;
  color: #909399;
}

.header-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  justify-content: flex-end;
}

.overview-row {
  margin-bottom: 20px;
}

.section-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
