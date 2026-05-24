<template>
  <div class="consultation-create-container">
    <el-card class="create-card">
      <template #header>
        <h2>发起在线咨询</h2>
      </template>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="咨询分类" prop="category">
          <el-select v-model="form.category" placeholder="请选择咨询分类" style="width: 100%">
            <el-option label="孕期保健" value="孕期保健" />
            <el-option label="产后护理" value="产后护理" />
            <el-option label="儿童保健" value="儿童保健" />
            <el-option label="疫苗接种" value="疫苗接种" />
            <el-option label="营养指导" value="营养指导" />
          </el-select>
        </el-form-item>
        <el-form-item label="咨询标题" prop="title">
          <el-input v-model="form.title" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="问题描述" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="6"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleSubmit">提交咨询</el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createConsultation } from '@/api/consultation'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  title: '',
  content: '',
  category: '',
  consultationType: 1
})

const rules = {
  category: [{ required: true, message: '请选择咨询分类', trigger: 'change' }],
  title: [
    { required: true, message: '请输入咨询标题', trigger: 'blur' },
    { min: 5, max: 50, message: '标题长度为5-50个字符', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入咨询内容', trigger: 'blur' },
    { min: 10, max: 500, message: '问题描述长度为10-500个字符', trigger: 'blur' }
  ]
}

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const res = await createConsultation(form)
    if (res.code === 200) {
      ElMessage.success('咨询提交成功')
      router.push(`/consultation/detail/${res.data.id}`)
    }
  } catch {
    ElMessage.error('提交失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.consultation-create-container {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.create-card h2 {
  margin: 0;
}
</style>
