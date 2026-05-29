<template>
  <div class="service-item-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>预约项目管理</span>
          <el-button type="primary" :icon="Plus" @click="showAddDialog">新增项目</el-button>
        </div>
      </template>

      <el-form :inline="true" class="search-form">
        <el-form-item label="关键词">
          <el-input v-model="search.keyword" placeholder="项目名称/编码/说明" clearable />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="search.category" clearable placeholder="全部" style="width: 150px">
            <el-option label="孕产保健" value="孕产保健" />
            <el-option label="儿童保健" value="儿童保健" />
            <el-option label="产后康复" value="产后康复" />
            <el-option label="疫苗接种" value="疫苗接种" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="search.status" clearable placeholder="全部" style="width: 120px">
            <el-option label="启用" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="loadData">搜索</el-button>
          <el-button :icon="Refresh" @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="name" label="项目名称" min-width="170" />
        <el-table-column prop="category" label="分类" width="120" />
        <el-table-column prop="price" label="所需金额" width="110">
          <template #default="{ row }">￥{{ row.price || 0 }}</template>
        </el-table-column>
        <el-table-column prop="duration" label="时长(分钟)" width="110" />
        <el-table-column prop="targetGroup" label="适用人群" width="110">
          <template #default="{ row }">{{ targetGroupText(row.targetGroup) }}</template>
        </el-table-column>
        <el-table-column prop="description" label="说明" min-width="220" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240">
          <template #default="{ row }">
            <el-button type="primary" link :icon="Edit" @click="showEditDialog(row)">编辑</el-button>
            <el-button type="warning" link @click="toggleStatus(row)">
              {{ row.status === 1 ? '停用' : '启用' }}
            </el-button>
            <el-button type="danger" link :icon="Delete" @click="handleDelete(row.id)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑预约项目' : '新增预约项目'" width="620px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
        <el-form-item label="项目名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="项目编码" prop="code">
          <el-input v-model="form.code" placeholder="留空自动生成" />
        </el-form-item>
        <el-form-item label="项目分类" prop="category">
          <el-select v-model="form.category" filterable allow-create style="width: 100%">
            <el-option label="孕产保健" value="孕产保健" />
            <el-option label="儿童保健" value="儿童保健" />
            <el-option label="产后康复" value="产后康复" />
            <el-option label="疫苗接种" value="疫苗接种" />
          </el-select>
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="所需金额" prop="price">
              <el-input-number v-model="form.price" :precision="2" :step="10" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="服务时长" prop="duration">
              <el-input-number v-model="form.duration" :min="0" :step="5" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="适用人群" prop="targetGroup">
              <el-select v-model="form.targetGroup" clearable style="width: 100%">
                <el-option label="孕产妇" :value="1" />
                <el-option label="儿童家长" :value="2" />
                <el-option label="全部用户" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="排序" prop="sort">
              <el-input-number v-model="form.sort" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="项目说明" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="4" />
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
import { reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete, Edit, Plus, Refresh, Search } from '@element-plus/icons-vue'
import {
  createServiceItem,
  deleteServiceItem,
  getServiceItemList,
  updateServiceItem,
  updateServiceItemStatus
} from '@/api/admin'

const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const tableData = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const formRef = ref(null)

const search = reactive({
  keyword: '',
  category: '',
  status: null
})

const form = reactive({
  id: null,
  name: '',
  code: '',
  category: '',
  description: '',
  price: 0,
  duration: 30,
  targetGroup: 3,
  status: 1,
  sort: 0
})

const rules = {
  name: [{ required: true, message: '请输入项目名称', trigger: 'blur' }],
  category: [{ required: true, message: '请选择项目分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入所需金额', trigger: 'change' }]
}

const targetGroupText = (value) => ({
  1: '孕产妇',
  2: '儿童家长',
  3: '全部用户'
}[value] || '-')

const resetForm = () => {
  Object.assign(form, {
    id: null,
    name: '',
    code: '',
    category: '',
    description: '',
    price: 0,
    duration: 30,
    targetGroup: 3,
    status: 1,
    sort: 0
  })
}

const showAddDialog = () => {
  resetForm()
  dialogVisible.value = true
}

const showEditDialog = (row) => {
  Object.assign(form, {
    id: row.id,
    name: row.name || '',
    code: row.code || '',
    category: row.category || '',
    description: row.description || '',
    price: Number(row.price || 0),
    duration: row.duration || 0,
    targetGroup: row.targetGroup ?? null,
    status: row.status ?? 1,
    sort: row.sort || 0
  })
  dialogVisible.value = true
}

const handleSave = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    const payload = { ...form }
    const res = form.id
      ? await updateServiceItem(form.id, payload)
      : await createServiceItem(payload)
    if (res.code === 200) {
      ElMessage.success('保存成功')
      dialogVisible.value = false
      loadData()
    }
  } finally {
    saving.value = false
  }
}

const toggleStatus = async (row) => {
  const nextStatus = row.status === 1 ? 0 : 1
  const res = await updateServiceItemStatus(row.id, nextStatus)
  if (res.code === 200) {
    ElMessage.success(nextStatus === 1 ? '项目已启用' : '项目已停用')
    loadData()
  }
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除该预约项目吗？', '提示', { type: 'warning' })
    .then(async () => {
      const res = await deleteServiceItem(id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadData()
      }
    })
    .catch(() => {})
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
    const res = await getServiceItemList({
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
.service-item-container {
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
</style>
