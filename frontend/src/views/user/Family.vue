<template>
  <div class="family-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>家庭成员</span>
          <el-button type="primary" @click="showAddDialog">添加成员</el-button>
        </div>
      </template>

      <el-table :data="familyMembers" v-loading="loading">
        <el-table-column prop="realName" label="姓名" />
        <el-table-column prop="gender" label="性别" width="80">
          <template #default="{ row }">
            {{ row.gender === 1 ? '男' : '女' }}
          </template>
        </el-table-column>
        <el-table-column prop="relationship" label="关系" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column prop="birthDate" label="出生日期" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="primary" link @click="editMember(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑成员' : '添加成员'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="form.realName" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="form.gender">
            <el-radio :value="1">男</el-radio>
            <el-radio :value="0">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="关系" prop="relationship">
          <el-select v-model="form.relationship" style="width: 100%">
            <el-option label="配偶" value="配偶" />
            <el-option label="子女" value="子女" />
            <el-option label="父母" value="父母" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="出生日期" prop="birthDate">
          <el-date-picker v-model="form.birthDate" type="date" style="width: 100%" />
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getFamilyMembers, addFamilyMember, updateFamilyMember, deleteFamilyMember } from '@/api/user'

const loading = ref(false)
const familyMembers = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const saving = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  realName: '',
  gender: 1,
  relationship: '',
  phone: '',
  birthDate: ''
})

const rules = {
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  relationship: [{ required: true, message: '请选择关系', trigger: 'change' }]
}

const showAddDialog = () => {
  isEdit.value = false
  Object.assign(form, { id: null, realName: '', gender: 1, relationship: '', phone: '', birthDate: '' })
  dialogVisible.value = true
}

const editMember = (row) => {
  isEdit.value = true
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleSave = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    const res = isEdit.value
      ? await updateFamilyMember(form.id, form)
      : await addFamilyMember(form)
    if (res.code === 200) {
      dialogVisible.value = false
      ElMessage.success('保存成功')
      loadFamilyMembers()
    } else {
      ElMessage.error(res.message || '保存失败')
    }
  } catch (error) {
    ElMessage.error('保存失败')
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
        loadFamilyMembers()
      }
    })
    .catch(() => {})
}

const loadFamilyMembers = async () => {
  loading.value = true
  try {
    const res = await getFamilyMembers()
    if (res.code === 200) {
      familyMembers.value = res.data || []
    }
  } catch (error) {
    console.error('获取家庭成员失败', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadFamilyMembers()
})
</script>

<style scoped>
.family-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
