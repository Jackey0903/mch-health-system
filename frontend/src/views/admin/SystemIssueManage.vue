<template>
  <div class="issue-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>运维故障反馈</span>
          <el-button :icon="Refresh" @click="loadData">刷新</el-button>
        </div>
      </template>

      <el-form :inline="true" class="search-form">
        <el-form-item label="关键词">
          <el-input v-model="search.keyword" placeholder="标题/详情/接口" clearable />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="search.category" clearable placeholder="全部" style="width: 140px">
            <el-option label="系统故障" value="系统故障" />
            <el-option label="业务异常" value="业务异常" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="search.status" clearable placeholder="全部" style="width: 130px">
            <el-option label="待处理" :value="0" />
            <el-option label="处理中" :value="1" />
            <el-option label="已处理" :value="2" />
            <el-option label="已忽略" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="loadData">搜索</el-button>
          <el-button :icon="Refresh" @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="title" label="异常标题" min-width="220" show-overflow-tooltip />
        <el-table-column prop="category" label="类型" width="100" />
        <el-table-column prop="severity" label="级别" width="90">
          <template #default="{ row }">
            <el-tag :type="row.severity === '严重' ? 'danger' : 'warning'">{{ row.severity || '普通' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="requestUri" label="接口" min-width="190" show-overflow-tooltip />
        <el-table-column prop="status" label="处理状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="反馈时间" width="180" />
        <el-table-column label="操作" width="140">
          <template #default="{ row }">
            <el-button type="primary" link :icon="View" @click="openDetail(row)">查看</el-button>
            <el-button type="success" link :icon="Edit" @click="openHandleDialog(row)">处理</el-button>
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

    <el-dialog v-model="detailVisible" title="异常详情" width="760px">
      <el-descriptions v-if="currentIssue" :column="2" border>
        <el-descriptions-item label="标题" :span="2">{{ currentIssue.title || '-' }}</el-descriptions-item>
        <el-descriptions-item label="类型">{{ currentIssue.category || '-' }}</el-descriptions-item>
        <el-descriptions-item label="级别">{{ currentIssue.severity || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ statusText(currentIssue.status) }}</el-descriptions-item>
        <el-descriptions-item label="用户ID">{{ currentIssue.userId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="请求方式">{{ currentIssue.requestMethod || '-' }}</el-descriptions-item>
        <el-descriptions-item label="请求接口">{{ currentIssue.requestUri || '-' }}</el-descriptions-item>
        <el-descriptions-item label="异常类型" :span="2">{{ currentIssue.exceptionType || '-' }}</el-descriptions-item>
        <el-descriptions-item label="异常详情" :span="2">{{ currentIssue.detail || '-' }}</el-descriptions-item>
        <el-descriptions-item label="处理结果" :span="2">{{ currentIssue.handleResult || '-' }}</el-descriptions-item>
      </el-descriptions>
      <div v-if="currentIssue?.stackTrace" class="trace-box">
        <div class="trace-title">异常堆栈</div>
        <pre>{{ currentIssue.stackTrace }}</pre>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button type="primary" @click="openHandleDialog(currentIssue)">记录处理</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="handleVisible" title="记录处理结果" width="540px">
      <el-form :model="handleForm" label-width="100px">
        <el-form-item label="处理状态">
          <el-select v-model="handleForm.status" style="width: 100%">
            <el-option label="处理中" :value="1" />
            <el-option label="已处理" :value="2" />
            <el-option label="已忽略" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="处理结果">
          <el-input v-model="handleForm.handleResult" type="textarea" :rows="5" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveHandleResult">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Edit, Refresh, Search, View } from '@element-plus/icons-vue'
import { getSystemIssue, getSystemIssueList, handleSystemIssue } from '@/api/admin'

const loading = ref(false)
const saving = ref(false)
const tableData = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const detailVisible = ref(false)
const handleVisible = ref(false)
const currentIssue = ref(null)

const search = reactive({
  keyword: '',
  category: '',
  status: null
})

const handleForm = reactive({
  status: 2,
  handleResult: ''
})

const statusText = (status) => ({
  0: '待处理',
  1: '处理中',
  2: '已处理',
  3: '已忽略'
}[status] || '未知')

const statusType = (status) => ({
  0: 'warning',
  1: 'primary',
  2: 'success',
  3: 'info'
}[status] || 'info')

const openDetail = async (row) => {
  const res = await getSystemIssue(row.id)
  currentIssue.value = res.data
  detailVisible.value = true
}

const openHandleDialog = (row) => {
  if (!row) return
  currentIssue.value = row
  handleForm.status = row.status === 2 || row.status === 3 ? row.status : 2
  handleForm.handleResult = row.handleResult || ''
  handleVisible.value = true
}

const saveHandleResult = async () => {
  if (!currentIssue.value) return
  if (!handleForm.handleResult.trim()) {
    ElMessage.warning('请输入处理结果')
    return
  }
  saving.value = true
  try {
    const res = await handleSystemIssue(currentIssue.value.id, { ...handleForm })
    if (res.code === 200) {
      ElMessage.success('处理结果已记录')
      handleVisible.value = false
      detailVisible.value = false
      loadData()
    }
  } finally {
    saving.value = false
  }
}

const resetSearch = () => {
  search.keyword = ''
  search.category = ''
  search.status = null
  page.value = 1
  loadData()
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getSystemIssueList({
      keyword: search.keyword,
      category: search.category,
      status: search.status,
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

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.issue-container {
  padding: 20px;
}

.card-header,
.search-form {
  display: flex;
  align-items: center;
}

.card-header {
  justify-content: space-between;
}

.search-form {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  justify-content: flex-end;
}

.trace-box {
  margin-top: 18px;
}

.trace-title {
  margin-bottom: 8px;
  font-weight: 600;
  color: #606266;
}

.trace-box pre {
  max-height: 260px;
  overflow: auto;
  padding: 12px;
  background: #f5f7fa;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  white-space: pre-wrap;
  word-break: break-all;
}
</style>
