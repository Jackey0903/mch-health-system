<template>
  <div class="vaccine-container">
    <el-card class="list-card">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <span>疫苗接种记录</span>
            <el-select v-model="selectedChildId" placeholder="选择儿童" style="margin-left: 20px; width: 200px" @change="loadRecords">
              <el-option v-for="child in children" :key="child.id" :label="child.name" :value="child.id" />
            </el-select>
          </div>
          <el-button v-if="canEdit" type="primary" @click="showAddDialog">添加记录</el-button>
        </div>
      </template>

      <el-table :data="records" v-loading="loading" stripe>
        <el-table-column prop="vaccineName" label="疫苗名称" width="150" />
        <el-table-column prop="vaccineType" label="疫苗类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.vaccineType === '一类' ? 'success' : 'warning'">
              {{ row.vaccineType }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="doseNumber" label="剂次" width="100">
          <template #default="{ row }">
            第{{ row.doseNumber }}针 / 共{{ row.totalDoses }}针
          </template>
        </el-table-column>
        <el-table-column prop="vaccinationDate" label="接种日期" width="120" />
        <el-table-column prop="nextDate" label="下次接种日期" width="120" />
        <el-table-column prop="hospital" label="接种医院" />
        <el-table-column prop="reaction" label="接种反应" />
        <el-table-column v-if="canEdit" label="操作" width="140">
          <template #default="{ row }">
            <el-button type="primary" link @click="showEditDialog(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加对话框 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑接种记录' : '添加接种记录'" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="疫苗名称" prop="vaccineName">
          <el-select v-model="form.vaccineName" filterable allow-create style="width: 100%">
            <el-option v-for="vaccine in commonVaccines" :key="vaccine" :label="vaccine" :value="vaccine" />
          </el-select>
        </el-form-item>
        <el-form-item label="疫苗类型" prop="vaccineType">
          <el-radio-group v-model="form.vaccineType">
            <el-radio value="一类">一类（免费）</el-radio>
            <el-radio value="二类">二类（自费）</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="剂次" prop="doseNumber">
              <el-input-number v-model="form.doseNumber" :min="1" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="总剂次" prop="totalDoses">
              <el-input-number v-model="form.totalDoses" :min="1" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="接种日期" prop="vaccinationDate">
          <el-date-picker v-model="form.vaccinationDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="下次接种日期" prop="nextDate">
          <el-date-picker v-model="form.nextDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="接种医院" prop="hospital">
          <el-input v-model="form.hospital" />
        </el-form-item>
        <el-form-item label="疫苗批号" prop="vaccineBatch">
          <el-input v-model="form.vaccineBatch" />
        </el-form-item>
        <el-form-item label="接种反应" prop="reaction">
          <el-input v-model="form.reaction" type="textarea" :rows="2" />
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
import { getVaccineRecords, addVaccineRecord, updateVaccineRecord, deleteVaccineRecord, getChildren } from '@/api/child'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const children = ref([])
const selectedChildId = ref(null)
const records = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const saving = ref(false)
const formRef = ref(null)

const childId = computed(() => selectedChildId.value || route.query.childId)
const canEdit = computed(() => userStore.userRole === 'doctor')

const commonVaccines = [
  '乙肝疫苗', '卡介苗', '脊髓灰质炎疫苗', '百白破疫苗',
  '麻疹疫苗', '麻腮风疫苗', '乙脑疫苗', '流脑疫苗',
  '甲肝疫苗', '水痘疫苗', '流感疫苗', '肺炎疫苗'
]

const form = reactive({
  id: null,
  vaccineName: '',
  vaccineType: '一类',
  doseNumber: 1,
  totalDoses: 1,
  vaccinationDate: '',
  nextDate: '',
  hospital: '',
  vaccineBatch: '',
  reaction: ''
})

const rules = {
  vaccineName: [{ required: true, message: '请输入疫苗名称', trigger: 'blur' }],
  vaccinationDate: [{ required: true, message: '请选择接种日期', trigger: 'change' }]
}

const showAddDialog = () => {
  if (!canEdit.value) return
  if (!childId.value) {
    ElMessage.warning('请先选择儿童')
    return
  }
  Object.assign(form, {
    id: null,
    vaccineName: '',
    vaccineType: '一类',
    doseNumber: 1,
    totalDoses: 1,
    vaccinationDate: new Date().toISOString().split('T')[0],
    nextDate: '',
    hospital: '',
    vaccineBatch: '',
    reaction: ''
  })
  dialogVisible.value = true
}

const showEditDialog = (row) => {
  if (!canEdit.value) return
  Object.assign(form, {
    id: row.id,
    vaccineName: row.vaccineName || '',
    vaccineType: row.vaccineType || '一类',
    doseNumber: row.doseNumber || 1,
    totalDoses: row.totalDoses || 1,
    vaccinationDate: row.vaccinationDate || '',
    nextDate: row.nextDate || '',
    hospital: row.hospital || '',
    vaccineBatch: row.vaccineBatch || row.batchNo || '',
    reaction: row.reaction || ''
  })
  dialogVisible.value = true
}

const handleSave = async () => {
  if (!canEdit.value) return
  if (!formRef.value) {
    ElMessage.error('表单未初始化')
    return
  }
  
  try {
    await formRef.value.validate()
  } catch {
    return
  }

  if (!childId.value) {
    ElMessage.error('请先选择儿童')
    return
  }

  saving.value = true
  try {
    const payload = {
      vaccineName: form.vaccineName,
      vaccineType: form.vaccineType,
      doseNumber: form.doseNumber,
      totalDoses: form.totalDoses,
      vaccinationDate: form.vaccinationDate,
      nextDate: form.nextDate,
      hospital: form.hospital,
      vaccineBatch: form.vaccineBatch,
      batchNo: form.vaccineBatch,
      reaction: form.reaction
    }
    const res = form.id
      ? await updateVaccineRecord(form.id, payload)
      : await addVaccineRecord(childId.value, payload)
    if (res.code === 200) {
      dialogVisible.value = false
      ElMessage.success(form.id ? '更新成功' : '添加成功')
      loadRecords()
    } else {
      ElMessage.error(res.message || '添加失败')
    }
  } catch (error) {
    console.error('添加疫苗记录失败:', error)
    ElMessage.error('添加失败，请检查网络')
  } finally {
    saving.value = false
  }
}

const handleDelete = (id) => {
  if (!canEdit.value) return
  ElMessageBox.confirm('确定要删除这条接种记录吗？', '提示', { type: 'warning' })
    .then(async () => {
      const res = await deleteVaccineRecord(id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadRecords()
      }
    })
    .catch(() => {})
}

const loadChildren = async () => {
  try {
    const res = await getChildren()
    if (res.code === 200 && res.data && res.data.length > 0) {
      children.value = res.data
      // 如果URL没有childId，默认选择第一个儿童
      if (!route.query.childId) {
        selectedChildId.value = res.data[0].id
      }
    }
  } catch (error) {
    console.error('获取儿童列表失败', error)
  }
}

const loadRecords = async () => {
  if (!childId.value) {
    await loadChildren()
  }
  if (!childId.value) return

  loading.value = true
  try {
    const res = await getVaccineRecords(childId.value)
    if (res.code === 200) {
      records.value = res.data || []
    }
  } catch (error) {
    console.error('获取接种记录失败', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadRecords()
})
</script>

<style scoped>
.vaccine-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
}
</style>
