<template>
  <div class="child-profile-container">
    <el-card class="list-card">
      <template #header>
        <div class="card-header">
          <span>儿童档案</span>
          <el-button type="primary" @click="showAddDialog">添加儿童</el-button>
        </div>
      </template>

      <el-row :gutter="20" v-if="children.length > 0">
        <el-col :span="8" v-for="child in children" :key="child.id">
          <el-card class="child-card" shadow="hover">
            <div class="child-avatar">
              <el-avatar :size="60" icon="UserFilled" />
            </div>
            <div class="child-info">
              <h3>{{ child.name }}</h3>
              <p>性别：{{ child.gender === 1 ? '男' : '女' }}</p>
              <p>出生日期：{{ child.birthDate }}</p>
              <p>年龄：{{ calculateAge(child.birthDate) }}</p>
            </div>
            <div class="child-actions">
              <el-button type="primary" size="small" @click="viewDetail(child)">查看详情</el-button>
              <el-button size="small" @click="editChild(child)">编辑</el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-empty v-else description="暂无儿童档案">
        <el-button type="primary" @click="showAddDialog">添加儿童档案</el-button>
      </el-empty>
    </el-card>

    <!-- 添加/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑儿童档案' : '添加儿童档案'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="form.gender">
            <el-radio :value="1">男</el-radio>
            <el-radio :value="0">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="出生日期" prop="birthDate">
          <el-date-picker v-model="form.birthDate" type="date" style="width: 100%" />
        </el-form-item>
        <el-form-item label="出生体重(kg)" prop="birthWeight">
          <el-input-number v-model="form.birthWeight" :precision="2" :step="0.1" />
        </el-form-item>
        <el-form-item label="出生身长(cm)" prop="birthLength">
          <el-input-number v-model="form.birthLength" :precision="1" />
        </el-form-item>
        <el-form-item label="血型" prop="bloodType">
          <el-select v-model="form.bloodType" placeholder="请选择" style="width: 100%">
            <el-option label="A型" value="A" />
            <el-option label="B型" value="B" />
            <el-option label="AB型" value="AB" />
            <el-option label="O型" value="O" />
          </el-select>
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
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getChildren, createChild, updateChild } from '@/api/child'

const router = useRouter()
const children = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const saving = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  name: '',
  gender: 1,
  birthDate: '',
  birthWeight: null,
  birthLength: null,
  bloodType: ''
})

const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  birthDate: [{ required: true, message: '请选择出生日期', trigger: 'change' }]
}

const calculateAge = (birthDate) => {
  if (!birthDate) return '-'
  const birth = new Date(birthDate)
  const now = new Date()
  const years = now.getFullYear() - birth.getFullYear()
  const months = now.getMonth() - birth.getMonth()
  if (years > 0) {
    return `${years}岁${months > 0 ? months + '个月' : ''}`
  }
  const totalMonths = years * 12 + months
  return `${totalMonths}个月`
}

const showAddDialog = () => {
  isEdit.value = false
  Object.assign(form, {
    id: null,
    name: '',
    gender: 1,
    birthDate: '',
    birthWeight: null,
    birthLength: null,
    bloodType: ''
  })
  dialogVisible.value = true
}

const editChild = (child) => {
  isEdit.value = true
  Object.assign(form, child)
  dialogVisible.value = true
}

const viewDetail = (child) => {
  router.push(`/child/growth?childId=${child.id}`)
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
    const res = isEdit.value ? await updateChild(form.id, form) : await createChild(form)
    if (res.code === 200) {
      dialogVisible.value = false
      ElMessage.success(isEdit.value ? '更新成功' : '添加成功')
      loadChildren()
    } else {
      ElMessage.error(res.message || '操作失败')
    }
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('操作失败')
  } finally {
    saving.value = false
  }
}

const loadChildren = async () => {
  try {
    const res = await getChildren()
    if (res.code === 200) {
      children.value = res.data || []
    }
  } catch (error) {
    console.error('获取儿童列表失败', error)
  }
}

onMounted(() => {
  loadChildren()
})
</script>

<style scoped>
.child-profile-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.child-card {
  text-align: center;
  margin-bottom: 20px;
}

.child-avatar {
  margin-bottom: 15px;
}

.child-info h3 {
  margin-bottom: 10px;
  color: #303133;
}

.child-info p {
  color: #909399;
  font-size: 14px;
  margin: 5px 0;
}

.child-actions {
  margin-top: 15px;
  display: flex;
  justify-content: center;
  gap: 10px;
}
</style>
