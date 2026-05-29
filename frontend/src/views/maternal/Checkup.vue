<template>
  <div class="checkup-container">
    <el-card class="list-card">
      <template #header>
        <div class="card-header">
          <div class="header-title">
            <span>产检记录</span>
            <el-tag v-if="isDoctorMode" type="primary">{{ route.query.name || '医生维护' }}</el-tag>
          </div>
          <div class="header-actions">
            <el-button v-if="isDoctorMode" @click="router.push('/doctor/maternal-list')">返回孕妇列表</el-button>
            <el-button v-if="canEdit" type="primary" @click="showAddDialog">添加记录</el-button>
          </div>
        </div>
      </template>

      <el-table :data="checkups" v-loading="loading" stripe>
        <el-table-column prop="checkupDate" label="检查日期" width="120" />
        <el-table-column prop="gestationalWeeks" label="孕周" width="80" />
        <el-table-column prop="weight" label="体重(kg)" width="100" />
        <el-table-column prop="bloodPressure" label="血压" width="120" />
        <el-table-column prop="fundalHeight" label="宫高(cm)" width="100" />
        <el-table-column prop="fetalHeartRate" label="胎心率" width="100" />
        <el-table-column prop="fetalPosition" label="胎位" width="100" />
        <el-table-column label="操作" :width="canEdit ? 190 : 90">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDetail(row)">详情</el-button>
            <el-button v-if="canEdit" type="primary" link @click="showEditDialog(row)">编辑</el-button>
            <el-button v-if="canEdit" type="danger" link @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加对话框 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑产检记录' : '添加产检记录'" width="700px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="检查日期" prop="checkupDate">
              <el-date-picker v-model="form.checkupDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="孕周" prop="gestationalWeeks">
              <el-input-number v-model="form.gestationalWeeks" :min="1" :max="42" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="体重(kg)" prop="weight">
              <el-input-number v-model="form.weight" :precision="1" :step="0.1" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="血压(mmHg)" prop="bloodPressure">
              <el-input v-model="form.bloodPressure" placeholder="如：120/80" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="宫高(cm)" prop="fundalHeight">
              <el-input-number v-model="form.fundalHeight" :precision="1" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="腹围(cm)" prop="abdominalCircumference">
              <el-input-number v-model="form.abdominalCircumference" :precision="1" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="胎心率(次/分)" prop="fetalHeartRate">
              <el-input-number v-model="form.fetalHeartRate" :min="60" :max="200" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="胎位" prop="fetalPosition">
              <el-select v-model="form.fetalPosition" style="width: 100%">
                <el-option label="头位" value="头位" />
                <el-option label="臀位" value="臀位" />
                <el-option label="横位" value="横位" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="水肿情况" prop="edema">
          <el-select v-model="form.edema" style="width: 100%">
            <el-option label="无" value="无" />
            <el-option label="轻度" value="轻度" />
            <el-option label="中度" value="中度" />
            <el-option label="重度" value="重度" />
          </el-select>
        </el-form-item>
        <el-form-item label="医生建议" prop="doctorAdvice">
          <el-input v-model="form.doctorAdvice" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="下次检查日期" prop="nextCheckupDate">
          <el-date-picker v-model="form.nextCheckupDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCheckups, addCheckup, updateCheckup, deleteCheckup } from '@/api/maternal'
import {
  addMaternalCheckup,
  deleteMaternalCheckup,
  getMaternalCheckups,
  updateMaternalCheckup
} from '@/api/doctor'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const checkups = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const saving = ref(false)
const formRef = ref(null)

const doctorMaternalId = computed(() => route.query.profileId ? Number(route.query.profileId) : null)
const isDoctorMode = computed(() => userStore.userRole === 'doctor' && !!doctorMaternalId.value)
const canEdit = computed(() => isDoctorMode.value)

const form = reactive({
  id: null,
  checkupDate: '',
  gestationalWeeks: null,
  weight: null,
  bloodPressure: '',
  fundalHeight: null,
  abdominalCircumference: null,
  fetalHeartRate: null,
  fetalPosition: '',
  edema: '',
  doctorAdvice: '',
  nextCheckupDate: ''
})

const rules = {
  checkupDate: [{ required: true, message: '请选择检查日期', trigger: 'change' }],
  gestationalWeeks: [{ required: true, message: '请输入孕周', trigger: 'change' }]
}

const showAddDialog = () => {
  if (!canEdit.value) return
  Object.assign(form, {
    id: null,
    checkupDate: new Date().toISOString().split('T')[0],
    gestationalWeeks: 1,
    weight: null,
    bloodPressure: '',
    fundalHeight: null,
    abdominalCircumference: null,
    fetalHeartRate: null,
    fetalPosition: '',
    edema: '',
    doctorAdvice: '',
    nextCheckupDate: ''
  })
  dialogVisible.value = true
}

const showEditDialog = (row) => {
  if (!canEdit.value) return
  Object.assign(form, {
    id: row.id,
    checkupDate: row.checkupDate || '',
    gestationalWeeks: row.gestationalWeeks,
    weight: row.weight,
    bloodPressure: row.bloodPressure || '',
    fundalHeight: row.fundalHeight,
    abdominalCircumference: row.abdominalCircumference,
    fetalHeartRate: row.fetalHeartRate,
    fetalPosition: row.fetalPosition || '',
    edema: '',
    doctorAdvice: row.guidance || '',
    nextCheckupDate: row.nextCheckupDate || ''
  })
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

  saving.value = true
  try {
    const payload = {
      checkupDate: form.checkupDate,
      gestationalWeeks: form.gestationalWeeks,
      weight: form.weight,
      bloodPressure: form.bloodPressure,
      fundalHeight: form.fundalHeight,
      abdominalCircumference: form.abdominalCircumference,
      fetalHeartRate: form.fetalHeartRate,
      fetalPosition: form.fetalPosition,
      guidance: form.doctorAdvice,
      nextCheckupDate: form.nextCheckupDate
    }
    const res = form.id
      ? await updateCurrentCheckup(form.id, payload)
      : await addCurrentCheckup(payload)
    if (res.code === 200) {
      dialogVisible.value = false
      ElMessage.success(form.id ? '更新成功' : '添加成功')
      loadCheckups()
    } else {
      ElMessage.error(res.message || '添加失败')
    }
  } catch (error) {
    console.error('添加产检记录失败:', error)
    ElMessage.error('添加失败')
  } finally {
    saving.value = false
  }
}

const handleDelete = (id) => {
  if (!canEdit.value) return
  ElMessageBox.confirm('确定要删除这条产检记录吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteCurrentCheckup(id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadCheckups()
      }
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

const viewDetail = (row) => {
  ElMessageBox.alert(
    `检查日期：${row.checkupDate || '-'}\n` +
    `孕周：${row.gestationalWeeks || '-'}\n` +
    `体重：${row.weight || '-'}kg\n` +
    `血压：${row.bloodPressure || '-'}\n` +
    `宫高：${row.fundalHeight || '-'}cm\n` +
    `腹围：${row.abdominalCircumference || '-'}cm\n` +
    `胎心率：${row.fetalHeartRate || '-'}次/分\n` +
    `胎位：${row.fetalPosition || '-'}\n` +
    `医生建议：${row.guidance || '-'}`,
    '产检详情',
    { confirmButtonText: '关闭' }
  )
}

const loadCheckups = async () => {
  loading.value = true
  try {
    const res = isDoctorMode.value
      ? await getMaternalCheckups(doctorMaternalId.value)
      : await getCheckups()
    if (res.code === 200) {
      checkups.value = res.data || []
    }
  } catch (error) {
    console.error('获取产检记录失败', error)
  } finally {
    loading.value = false
  }
}

const addCurrentCheckup = (payload) => (
  isDoctorMode.value ? addMaternalCheckup(doctorMaternalId.value, payload) : addCheckup(payload)
)

const updateCurrentCheckup = (id, payload) => (
  isDoctorMode.value ? updateMaternalCheckup(doctorMaternalId.value, id, payload) : updateCheckup(id, payload)
)

const deleteCurrentCheckup = (id) => (
  isDoctorMode.value ? deleteMaternalCheckup(doctorMaternalId.value, id) : deleteCheckup(id)
)

onMounted(() => {
  loadCheckups()
})
</script>

<style scoped>
.checkup-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-title,
.header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}
</style>
