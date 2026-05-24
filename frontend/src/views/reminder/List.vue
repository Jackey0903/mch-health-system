<template>
  <div class="reminder-list-container">
    <el-card class="toolbar-card">
      <div class="toolbar">
        <div class="left">
          <el-button type="primary" @click="showCreateDialog">新建提醒</el-button>
          <el-button :disabled="unreadCount === 0" @click="handleMarkAllRead">全部已读</el-button>
        </div>
        <el-tag v-if="unreadCount > 0" type="danger">{{ unreadCount }} 条未读</el-tag>
      </div>
    </el-card>

    <el-card>
      <el-table :data="filteredList" v-loading="loading" stripe>
        <el-table-column prop="title" label="提醒标题" min-width="180" />
        <el-table-column prop="reminderType" label="类型" width="120">
          <template #default="{ row }">
            <el-tag :type="typeTag(row.reminderType)">{{ typeText(row.reminderType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="提醒内容" min-width="260">
          <template #default="{ row }">
            <div>{{ row.content }}</div>
            <el-button v-if="row.videoUrl" type="primary" link @click="openVideo(row)">播放视频</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="reminderTime" label="提醒时间" width="180" />
        <el-table-column prop="isRead" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.isRead ? 'success' : 'warning'">{{ row.isRead ? '已读' : '未读' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240">
          <template #default="{ row }">
            <el-button v-if="!row.isRead" type="primary" link @click="markAsRead(row)">标记已读</el-button>
            <el-button type="primary" link @click="showEditDialog(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && filteredList.length === 0" description="暂无提醒" />

      <el-pagination
        v-if="total > 0"
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        class="pagination"
        @size-change="loadReminderList"
        @current-change="loadReminderList"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑提醒' : '新建提醒'" width="560px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="提醒类型" prop="reminderType">
          <el-select v-model="form.reminderType" style="width: 100%">
            <el-option label="产检提醒" :value="1" />
            <el-option label="疫苗提醒" :value="2" />
            <el-option label="健康提醒" :value="3" />
            <el-option label="系统通知" :value="4" />
            <el-option label="视频宣教" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="提醒标题" prop="title">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="提醒内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="视频地址">
          <el-input v-model="form.videoUrl" placeholder="可选：填写视频URL后，家长可在提醒中心播放或打开" />
        </el-form-item>
        <el-form-item v-if="form.videoUrl" label="视频预览">
          <video class="reminder-video" :src="form.videoUrl" controls preload="metadata"></video>
        </el-form-item>
        <el-form-item label="提醒时间" prop="reminderTime">
          <el-date-picker v-model="form.reminderTime" type="datetime" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="videoDialogVisible" :title="currentVideo.title || '视频宣教'" width="720px">
      <video v-if="currentVideo.videoUrl" class="video-player" :src="currentVideo.videoUrl" controls autoplay></video>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  createReminder,
  deleteReminder,
  getReminderList,
  getUnreadCount,
  markAllRead,
  markReminderRead,
  updateReminder
} from '@/api/reminder'

const loading = ref(false)
const saving = ref(false)
const total = ref(0)
const unreadCount = ref(0)
const list = ref([])
const dialogVisible = ref(false)
const videoDialogVisible = ref(false)
const formRef = ref(null)
const currentVideo = ref({})

const query = reactive({
  page: 1,
  size: 10
})

const form = reactive({
  id: null,
  reminderType: null,
  title: '',
  content: '',
  videoUrl: '',
  reminderTime: ''
})

const rules = {
  reminderType: [{ required: true, message: '请选择提醒类型', trigger: 'change' }],
  title: [{ required: true, message: '请输入提醒标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入提醒内容', trigger: 'blur' }],
  reminderTime: [{ required: true, message: '请选择提醒时间', trigger: 'change' }]
}

const filteredList = computed(() => list.value)

const typeText = (type) => ({
  1: '产检提醒',
  2: '疫苗提醒',
  3: '健康提醒',
  4: '系统通知',
  5: '视频宣教'
}[type] || '提醒')

const typeTag = (type) => ({
  1: 'primary',
  2: 'success',
  3: 'warning',
  4: 'info',
  5: 'danger'
}[type] || 'info')

const loadReminderList = async () => {
  loading.value = true
  try {
    const res = await getReminderList({ page: query.page, size: query.size })
    if (res.code === 200) {
      list.value = res.data?.list || []
      total.value = res.data?.total || 0
    }
  } finally {
    loading.value = false
  }
}

const loadUnreadCount = async () => {
  const res = await getUnreadCount()
  unreadCount.value = res.data || 0
}

const showCreateDialog = () => {
  Object.assign(form, {
    id: null,
    reminderType: null,
    title: '',
    content: '',
    videoUrl: '',
    reminderTime: ''
  })
  dialogVisible.value = true
}

const showEditDialog = (row) => {
  Object.assign(form, {
    id: row.id,
    reminderType: row.reminderType,
    title: row.title,
    content: row.content,
    videoUrl: row.videoUrl || '',
    reminderTime: row.reminderTime || ''
  })
  dialogVisible.value = true
}

const handleSave = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    const reminderTime = new Date(form.reminderTime)
    const formattedTime = `${reminderTime.getFullYear()}-${String(reminderTime.getMonth() + 1).padStart(2, '0')}-${String(reminderTime.getDate()).padStart(2, '0')}T${String(reminderTime.getHours()).padStart(2, '0')}:${String(reminderTime.getMinutes()).padStart(2, '0')}:${String(reminderTime.getSeconds()).padStart(2, '0')}`
    const payload = {
      reminderType: form.reminderType,
      title: form.title,
      content: form.content,
      videoUrl: form.videoUrl || null,
      reminderDate: formattedTime.split('T')[0],
      reminderTime: formattedTime
    }
    const res = form.id
      ? await updateReminder(form.id, payload)
      : await createReminder(payload)
    if (res.code === 200) {
      ElMessage.success(form.id ? '更新成功' : '创建成功')
      dialogVisible.value = false
      loadReminderList()
      loadUnreadCount()
    }
  } catch {
    ElMessage.error('创建失败')
  } finally {
    saving.value = false
  }
}

const markAsRead = async (row) => {
  const res = await markReminderRead(row.id)
  if (res.code === 200) {
    row.isRead = 1
    unreadCount.value = Math.max(0, unreadCount.value - 1)
  }
}

const handleMarkAllRead = async () => {
  const res = await markAllRead()
  if (res.code === 200) {
    list.value = list.value.map(item => ({ ...item, isRead: 1 }))
    unreadCount.value = 0
    ElMessage.success('已全部标记为已读')
  }
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定删除该提醒吗？', '提示', { type: 'warning' })
    const res = await deleteReminder(id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadReminderList()
      loadUnreadCount()
    }
  } catch {
    // ignore
  }
}

const openVideo = (row) => {
  currentVideo.value = {
    title: row.title,
    videoUrl: row.videoUrl
  }
  videoDialogVisible.value = true
}

onMounted(() => {
  loadReminderList()
  loadUnreadCount()
})
</script>

<style scoped>
.reminder-list-container {
  padding: 20px;
}

.toolbar-card {
  margin-bottom: 20px;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.left {
  display: flex;
  gap: 12px;
}

.pagination {
  margin-top: 20px;
  justify-content: flex-end;
}

.reminder-video {
  width: 100%;
  max-height: 220px;
  background: #000;
}

.video-player {
  width: 100%;
  max-height: 420px;
  background: #000;
}
</style>
