<template>
  <div class="child-list-container">
    <el-card>
      <template #header>
        <span>儿童列表</span>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="姓名">
          <el-input v-model="searchForm.keyword" placeholder="儿童姓名" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="gender" label="性别" width="80">
          <template #default="{ row }">
            {{ row.gender === 1 ? '男' : '女' }}
          </template>
        </el-table-column>
        <el-table-column prop="birthDate" label="出生日期" width="120" />
        <el-table-column label="年龄" width="100">
          <template #default="{ row }">
            {{ calculateAge(row.birthDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="birthWeight" label="出生体重(kg)" width="120" />
        <el-table-column prop="bloodType" label="血型" width="80" />
        <el-table-column prop="birthHospital" label="出生医院" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewGrowth(row)">生长发育</el-button>
            <el-button type="primary" link @click="viewVaccine(row)">疫苗记录</el-button>
            <el-button type="success" link @click="openReminderDialog(row)">推送提醒</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="page"
        v-model:page-size="size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="loadData"
        @current-change="loadData"
        class="pagination"
      />
    </el-card>

    <el-dialog v-model="reminderDialogVisible" title="推送儿童健康提醒" width="520px">
      <el-form :model="reminderForm" label-width="100px">
        <el-form-item label="提醒类型">
          <el-select v-model="reminderForm.reminderType" style="width: 100%">
            <el-option label="疫苗提醒" :value="2" />
            <el-option label="健康提醒" :value="3" />
            <el-option label="系统通知" :value="4" />
            <el-option label="视频宣教" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="提醒标题">
          <el-input v-model="reminderForm.title" />
        </el-form-item>
        <el-form-item label="提醒内容">
          <el-input v-model="reminderForm.content" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item label="视频地址">
          <el-input v-model="reminderForm.videoUrl" placeholder="可选：推送儿童保健视频URL" />
        </el-form-item>
        <el-form-item v-if="reminderForm.videoUrl" label="视频预览">
          <video class="push-video" :src="reminderForm.videoUrl" controls preload="metadata"></video>
        </el-form-item>
        <el-form-item label="提醒时间">
          <el-date-picker v-model="reminderForm.reminderTime" type="datetime" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reminderDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveReminder">发送</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createChildReminder, getChildList } from '@/api/doctor'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const reminderDialogVisible = ref(false)
const currentRow = ref(null)

const searchForm = reactive({
  keyword: ''
})

const reminderForm = reactive({
  reminderType: 2,
  title: '',
  content: '',
  videoUrl: '',
  reminderTime: ''
})

const calculateAge = (birthDate) => {
  if (!birthDate) return '-'
  const birth = new Date(birthDate)
  const now = new Date()
  const years = now.getFullYear() - birth.getFullYear()
  const months = now.getMonth() - birth.getMonth()
  if (years > 0) return `${years}岁`
  return `${years * 12 + months}个月`
}

const handleSearch = () => {
  page.value = 1
  loadData()
}

const handleReset = () => {
  searchForm.keyword = ''
  page.value = 1
  loadData()
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getChildList({
      keyword: searchForm.keyword,
      page: page.value,
      size: size.value
    })
    if (res.code === 200) {
      tableData.value = res.data?.list || []
      total.value = res.data?.total || 0
    }
  } catch (error) {
    console.error('获取数据失败', error)
  } finally {
    loading.value = false
  }
}

const viewGrowth = (row) => {
  router.push(`/child/growth?childId=${row.id}`)
}

const viewVaccine = (row) => {
  router.push(`/child/vaccine?childId=${row.id}`)
}

const openReminderDialog = (row) => {
  currentRow.value = row
  Object.assign(reminderForm, {
    reminderType: 2,
    title: `${row.name}健康提醒`,
    content: '请关注儿童近期保健计划，如有接种或复查安排请按时完成。',
    videoUrl: '',
    reminderTime: ''
  })
  reminderDialogVisible.value = true
}

const saveReminder = async () => {
  if (!currentRow.value) return
  const reminderTime = reminderForm.reminderTime ? new Date(reminderForm.reminderTime) : null
  const payload = {
    reminderType: reminderForm.reminderType,
    title: reminderForm.title,
    content: reminderForm.content,
    videoUrl: reminderForm.videoUrl || null,
    reminderDate: reminderTime
      ? `${reminderTime.getFullYear()}-${String(reminderTime.getMonth() + 1).padStart(2, '0')}-${String(reminderTime.getDate()).padStart(2, '0')}`
      : new Date().toISOString().slice(0, 10),
    reminderTime: reminderTime
      ? `${reminderTime.getFullYear()}-${String(reminderTime.getMonth() + 1).padStart(2, '0')}-${String(reminderTime.getDate()).padStart(2, '0')}T${String(reminderTime.getHours()).padStart(2, '0')}:${String(reminderTime.getMinutes()).padStart(2, '0')}:${String(reminderTime.getSeconds()).padStart(2, '0')}`
      : null
  }
  const res = await createChildReminder(currentRow.value.id, payload)
  if (res.code === 200) {
    ElMessage.success('提醒已推送给家长')
    reminderDialogVisible.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.child-list-container {
  padding: 20px;
}

.search-form {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  justify-content: flex-end;
}

.push-video {
  width: 100%;
  max-height: 220px;
  background: #000;
}
</style>
