<template>
  <div class="profile-container">
    <el-card v-if="!profile" class="empty-card">
      <el-empty description="暂无孕产妇档案">
        <el-button type="primary" @click="showCreateDialog">创建档案</el-button>
      </el-empty>
    </el-card>

    <template v-else>
      <el-card class="profile-card">
        <template #header>
          <div class="card-header">
            <span>孕产妇档案</span>
            <el-button type="primary" @click="showEditDialog">编辑档案</el-button>
          </div>
        </template>

        <el-descriptions :column="2" border>
          <el-descriptions-item label="姓名">{{ profile.name || '-' }}</el-descriptions-item>
          <el-descriptions-item label="丈夫姓名">{{ profile.husbandName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="末次月经">{{ profile.lastMenstrualPeriod || '-' }}</el-descriptions-item>
          <el-descriptions-item label="预产期">{{ profile.expectedDueDate || '-' }}</el-descriptions-item>
          <el-descriptions-item label="孕次">{{ profile.gravidity || '-' }}</el-descriptions-item>
          <el-descriptions-item label="产次">{{ profile.parity || '-' }}</el-descriptions-item>
          <el-descriptions-item label="血型">{{ profile.bloodType || '-' }}</el-descriptions-item>
          <el-descriptions-item label="高危状态">
            <el-tag :type="profile.isHighRisk ? 'danger' : 'success'">{{ profile.isHighRisk ? '高危' : '普通' }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="身高(cm)">{{ profile.height || '-' }}</el-descriptions-item>
          <el-descriptions-item label="既往病史" :span="2">{{ profile.medicalHistory || '无' }}</el-descriptions-item>
        </el-descriptions>
      </el-card>

      <!-- 快捷操作 -->
      <el-row :gutter="20" class="quick-actions">
        <el-col :span="8">
          <el-card class="action-card" shadow="hover" @click="$router.push('/maternal/checkup')">
            <el-statistic title="产检次数" :value="checkupCount" />
            <div class="action-text">查看产检记录</div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card class="action-card" shadow="hover">
            <el-statistic title="孕周" :value="currentWeek" />
            <div class="action-text">预计还有 {{ remainingDays }} 天分娩</div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card class="action-card" shadow="hover" @click="$router.push('/maternal/delivery')">
            <el-icon :size="40" color="#409eff"><Calendar /></el-icon>
            <div class="action-text">查看分娩记录</div>
          </el-card>
        </el-col>
      </el-row>
    </template>

    <!-- 创建/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑档案' : '创建档案'"
      width="600px"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="出生日期" prop="birthDate">
          <el-date-picker v-model="form.birthDate" type="date" placeholder="选择日期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="丈夫姓名" prop="husbandName">
          <el-input v-model="form.husbandName" />
        </el-form-item>
        <el-form-item label="丈夫电话" prop="husbandPhone">
          <el-input v-model="form.husbandPhone" />
        </el-form-item>
        <el-form-item label="末次月经" prop="lastMenstrualPeriod">
          <el-date-picker v-model="form.lastMenstrualPeriod" type="date" placeholder="选择日期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="孕次" prop="gravidity">
          <el-input-number v-model="form.gravidity" :min="0" />
        </el-form-item>
        <el-form-item label="产次" prop="parity">
          <el-input-number v-model="form.parity" :min="0" />
        </el-form-item>
        <el-form-item label="血型" prop="bloodType">
          <el-select v-model="form.bloodType" placeholder="请选择" style="width: 100%">
            <el-option label="A型" value="A" />
            <el-option label="B型" value="B" />
            <el-option label="AB型" value="AB" />
            <el-option label="O型" value="O" />
          </el-select>
        </el-form-item>
        <el-form-item label="过敏史" prop="allergyHistory">
          <el-input v-model="form.allergyHistory" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="既往病史" prop="medicalHistory">
          <el-input v-model="form.medicalHistory" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="loading" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Calendar } from '@element-plus/icons-vue'
import { getProfile, saveProfile } from '@/api/maternal'

const profile = ref(null)
const dialogVisible = ref(false)
const isEdit = ref(false)
const loading = ref(false)
const formRef = ref(null)
const checkupCount = ref(0)

const form = reactive({
  name: '',
  birthDate: '',
  phone: '',
  husbandName: '',
  husbandPhone: '',
  lastMenstrualPeriod: '',
  gravidity: 1,
  parity: 0,
  bloodType: '',
  allergyHistory: '',
  medicalHistory: ''
})

const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  birthDate: [{ required: true, message: '请选择出生日期', trigger: 'change' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
  lastMenstrualPeriod: [{ required: true, message: '请选择末次月经日期', trigger: 'change' }]
}

const currentWeek = computed(() => {
  if (!profile.value?.lastMenstrualPeriod) return 0
  const lmpDate = new Date(profile.value.lastMenstrualPeriod)
  const now = new Date()
  const diff = now - lmpDate
  return Math.floor(diff / (1000 * 60 * 60 * 24 * 7))
})

const remainingDays = computed(() => {
  if (!profile.value?.expectedDueDate) return 0
  const edd = new Date(profile.value.expectedDueDate)
  const now = new Date()
  const diff = edd - now
  return Math.max(0, Math.ceil(diff / (1000 * 60 * 60 * 24)))
})

const showCreateDialog = () => {
  isEdit.value = false
  Object.assign(form, {
    name: '',
    birthDate: '',
    phone: '',
    husbandName: '',
    husbandPhone: '',
    lastMenstrualPeriod: '',
    gravidity: 1,
    parity: 0,
    bloodType: '',
    allergyHistory: '',
    medicalHistory: ''
  })
  dialogVisible.value = true
}

const showEditDialog = () => {
  isEdit.value = true
  Object.assign(form, profile.value)
  dialogVisible.value = true
}

const handleSave = async () => {
  if (!formRef.value) {
    ElMessage.error('表单未初始化')
    return
  }
  
  try {
    await formRef.value.validate()
  } catch {
    return
  }

  loading.value = true
  try {
    const res = await saveProfile(form)
    if (res.code === 200) {
      profile.value = res.data
      dialogVisible.value = false
      ElMessage.success('保存成功')
      loadProfile()
    } else {
      ElMessage.error(res.message || '保存失败')
    }
  } catch (error) {
    console.error('保存档案失败:', error)
    ElMessage.error('保存失败')
  } finally {
    loading.value = false
  }
}

const loadProfile = async () => {
  try {
    const res = await getProfile()
    if (res.code === 200) {
      profile.value = res.data
    }
  } catch (error) {
    console.error('获取档案失败', error)
  }
}

onMounted(() => {
  loadProfile()
})
</script>

<style scoped>
.profile-container {
  padding: 20px;
}

.empty-card {
  margin-top: 100px;
}

.profile-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.quick-actions {
  margin-top: 20px;
}

.action-card {
  text-align: center;
  cursor: pointer;
  padding: 20px;
}

.action-text {
  margin-top: 10px;
  color: #909399;
  font-size: 14px;
}
</style>
