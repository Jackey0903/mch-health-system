<template>
  <div class="growth-container">
    <el-card class="chart-card">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <span>生长发育曲线</span>
            <el-select v-model="selectedChildId" placeholder="选择儿童" style="margin-left: 20px; width: 200px" @change="loadRecords">
              <el-option v-for="child in children" :key="child.id" :label="child.name" :value="child.id" />
            </el-select>
          </div>
          <el-button type="primary" size="small" @click="showAddDialog">添加记录</el-button>
        </div>
      </template>

      <div ref="chartRef" class="chart" style="height: 400px"></div>
    </el-card>

    <el-card class="record-card">
      <template #header>
        <span>生长记录列表</span>
      </template>

      <el-table :data="records" v-loading="loading" stripe>
        <el-table-column prop="recordDate" label="记录日期" width="120" />
        <el-table-column prop="ageMonths" label="月龄" width="80" />
        <el-table-column prop="height" label="身高(cm)" width="100" />
        <el-table-column prop="weight" label="体重(kg)" width="100" />
        <el-table-column prop="headCircumference" label="头围(cm)" width="100" />
        <el-table-column prop="bmi" label="BMI" width="80" />
        <el-table-column prop="developmentAssessment" label="发育评估" />
        <el-table-column label="操作" width="140">
          <template #default="{ row }">
            <el-button type="primary" link @click="showEditDialog(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加对话框 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑生长记录' : '添加生长记录'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="记录日期" prop="recordDate">
          <el-date-picker v-model="form.recordDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="身高(cm)" prop="height">
          <el-input-number v-model="form.height" :precision="1" :min="30" :max="200" />
        </el-form-item>
        <el-form-item label="体重(kg)" prop="weight">
          <el-input-number v-model="form.weight" :precision="2" :min="1" :max="100" />
        </el-form-item>
        <el-form-item label="头围(cm)" prop="headCircumference">
          <el-input-number v-model="form.headCircumference" :precision="1" :min="20" :max="60" />
        </el-form-item>
        <el-form-item label="发育评估" prop="developmentAssessment">
          <el-input v-model="form.developmentAssessment" type="textarea" :rows="2" />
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
import { ref, reactive, onMounted, nextTick, computed } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'
import { getGrowthRecords, addGrowthRecord, updateGrowthRecord, deleteGrowthRecord, getChildren } from '@/api/child'

const route = useRoute()
const chartRef = ref(null)
const children = ref([])
const selectedChildId = ref(null)
const records = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const saving = ref(false)
const formRef = ref(null)
let chart = null

const childId = computed(() => selectedChildId.value || route.query.childId)

const form = reactive({
  id: null,
  recordDate: '',
  height: null,
  weight: null,
  headCircumference: null,
  developmentAssessment: ''
})

const rules = {
  recordDate: [{ required: true, message: '请选择记录日期', trigger: 'change' }],
  height: [{ required: true, message: '请输入身高', trigger: 'blur' }],
  weight: [{ required: true, message: '请输入体重', trigger: 'blur' }]
}

const showAddDialog = () => {
  if (!childId.value) {
    ElMessage.warning('请先选择儿童')
    return
  }
  Object.assign(form, {
    id: null,
    recordDate: new Date().toISOString().split('T')[0],
    height: null,
    weight: null,
    headCircumference: null,
    developmentAssessment: ''
  })
  dialogVisible.value = true
}

const showEditDialog = (row) => {
  Object.assign(form, {
    id: row.id,
    recordDate: row.recordDate || '',
    height: row.height,
    weight: row.weight,
    headCircumference: row.headCircumference,
    developmentAssessment: row.developmentAssessment || ''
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

  if (!childId.value) {
    ElMessage.error('请先选择儿童')
    return
  }

  saving.value = true
  try {
    const payload = {
      recordDate: form.recordDate,
      height: form.height,
      weight: form.weight,
      headCircumference: form.headCircumference,
      developmentAssessment: form.developmentAssessment
    }
    const res = form.id
      ? await updateGrowthRecord(form.id, payload)
      : await addGrowthRecord(childId.value, payload)
    if (res.code === 200) {
      dialogVisible.value = false
      ElMessage.success(form.id ? '更新成功' : '添加成功')
      loadRecords()
    } else {
      ElMessage.error(res.message || '添加失败')
    }
  } catch (error) {
    console.error('添加生长记录失败:', error)
    ElMessage.error('添加失败，请检查网络')
  } finally {
    saving.value = false
  }
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定要删除这条记录吗？', '提示', { type: 'warning' })
    .then(async () => {
      const res = await deleteGrowthRecord(id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadRecords()
      }
    })
    .catch(() => {})
}

const initChart = () => {
  if (chartRef.value) {
    chart = echarts.init(chartRef.value)
  }
}

const updateChart = () => {
  if (!chart || records.value.length === 0) return

  const sortedRecords = [...records.value].sort((a, b) => new Date(a.recordDate) - new Date(b.recordDate))

  const option = {
    title: { text: '生长发育曲线' },
    tooltip: { trigger: 'axis' },
    legend: { data: ['身高', '体重'] },
    xAxis: {
      type: 'category',
      data: sortedRecords.map(r => r.recordDate)
    },
    yAxis: [
      { type: 'value', name: '身高(cm)', position: 'left' },
      { type: 'value', name: '体重(kg)', position: 'right' }
    ],
    series: [
      {
        name: '身高',
        type: 'line',
        data: sortedRecords.map(r => r.height),
        smooth: true
      },
      {
        name: '体重',
        type: 'line',
        yAxisIndex: 1,
        data: sortedRecords.map(r => r.weight),
        smooth: true
      }
    ]
  }
  chart.setOption(option)
}

const loadChildren = async () => {
  try {
    const res = await getChildren()
    if (res.code === 200 && res.data && res.data.length > 0) {
      children.value = res.data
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
    const res = await getGrowthRecords(childId.value)
    if (res.code === 200) {
      records.value = res.data || []
      await nextTick()
      updateChart()
    }
  } catch (error) {
    console.error('获取记录失败', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  initChart()
  loadRecords()
})
</script>

<style scoped>
.growth-container {
  padding: 20px;
}

.chart-card {
  margin-bottom: 20px;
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

.chart {
  width: 100%;
}
</style>
