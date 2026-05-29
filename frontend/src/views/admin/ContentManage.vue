<template>
  <div class="content-manage-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>{{ pageTitle }}</span>
          <el-button type="primary" @click="showAddDialog">添加内容</el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column prop="category" label="分类" width="120" />
        <el-table-column label="视频" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.videoUrl" type="primary" size="small">视频</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="浏览量" width="100" />
        <el-table-column prop="publishStatus" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.publishStatus === 1 ? 'success' : 'info'">
              {{ row.publishStatus === 1 ? '已发布' : '草稿' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="publishTime" label="发布时间" width="180" />
        <el-table-column label="操作" width="240">
          <template #default="{ row }">
            <el-button type="info" link @click="viewContent(row)">查看</el-button>
            <el-button type="primary" link @click="editContent(row)">编辑</el-button>
            <el-button
              v-if="row.publishStatus === 0"
              type="success"
              link
              @click="handlePublish(row.id)"
            >
              发布
            </el-button>
            <el-button
              v-else
              type="warning"
              link
              @click="handleUnpublish(row.id)"
            >
              下架
            </el-button>
            <el-button type="danger" link @click="handleDelete(row.id)">删除</el-button>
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

    <!-- 编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑内容' : '添加内容'" width="700px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="form.category" style="width: 100%">
            <el-option label="孕期保健" value="孕期保健" />
            <el-option label="产后护理" value="产后护理" />
            <el-option label="儿童保健" value="儿童保健" />
            <el-option label="疫苗接种" value="疫苗接种" />
            <el-option label="营养指导" value="营养指导" />
            <el-option label="视频课程" value="视频课程" />
          </el-select>
        </el-form-item>
        <el-form-item label="目标人群" prop="targetGroup">
          <el-select v-model="form.targetGroup" clearable placeholder="请选择目标人群" style="width: 100%">
            <el-option label="孕产妇" :value="1" />
            <el-option label="儿童家长" :value="2" />
            <el-option label="全部用户" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="摘要" prop="summary">
          <el-input v-model="form.summary" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="8" />
        </el-form-item>
        <el-form-item label="封面地址" prop="coverImage">
          <div class="upload-row">
            <el-input v-model="form.coverImage" placeholder="可选：封面图片URL或上传封面" />
            <el-upload
              :auto-upload="false"
              :show-file-list="false"
              accept="image/*"
              :on-change="handleCoverUpload"
            >
              <el-button :loading="uploadingCover">上传封面</el-button>
            </el-upload>
          </div>
        </el-form-item>
        <el-form-item label="视频地址" prop="videoUrl">
          <div class="upload-row">
            <el-input v-model="form.videoUrl" placeholder="可选：视频文件URL或上传视频" />
            <el-upload
              :auto-upload="false"
              :show-file-list="false"
              accept="video/*"
              :on-change="handleVideoUpload"
            >
              <el-button :loading="uploadingVideo">上传视频</el-button>
            </el-upload>
          </div>
        </el-form-item>
        <el-form-item label="标签" prop="tags">
          <el-input v-model="form.tags" placeholder="多个标签用逗号分隔" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="知识内容详情" width="760px">
      <el-descriptions v-if="currentContent" :column="2" border>
        <el-descriptions-item label="标题" :span="2">{{ currentContent.title || '-' }}</el-descriptions-item>
        <el-descriptions-item label="分类">{{ currentContent.category || '-' }}</el-descriptions-item>
        <el-descriptions-item label="目标人群">{{ targetGroupText(currentContent.targetGroup) }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ currentContent.publishStatus === 1 ? '已发布' : '草稿' }}</el-descriptions-item>
        <el-descriptions-item label="发布时间">{{ currentContent.publishTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="摘要" :span="2">{{ currentContent.summary || '-' }}</el-descriptions-item>
        <el-descriptions-item label="标签" :span="2">{{ currentContent.tags || '-' }}</el-descriptions-item>
        <el-descriptions-item label="封面" :span="2">
          <el-image v-if="currentContent.coverImage" :src="currentContent.coverImage" class="detail-cover" fit="cover" />
          <span v-else>-</span>
        </el-descriptions-item>
        <el-descriptions-item label="视频" :span="2">
          <video v-if="currentContent.videoUrl" class="detail-video" :src="currentContent.videoUrl" controls preload="metadata"></video>
          <span v-else>-</span>
        </el-descriptions-item>
        <el-descriptions-item label="内容" :span="2">
          <div class="detail-content">{{ currentContent.content || '-' }}</div>
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getContentList,
  createContent,
  updateContent,
  publishContent,
  unpublishContent,
  deleteContent
} from '@/api/admin'
import {
  getManageContentList,
  createManageContent,
  updateManageContent,
  publishManageContent,
  unpublishManageContent,
  deleteManageContent
} from '@/api/knowledge'
import { uploadImage, uploadVideo } from '@/api/upload'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const loading = ref(false)
const tableData = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const currentContent = ref(null)
const isEdit = ref(false)
const saving = ref(false)
const uploadingCover = ref(false)
const uploadingVideo = ref(false)
const formRef = ref(null)
const isDoctorManage = computed(() => userStore.userRole === 'doctor')
const pageTitle = computed(() => isDoctorManage.value ? '发布健康知识' : '知识内容管理')

const form = reactive({
  id: null,
  title: '',
  category: '',
  targetGroup: null,
  summary: '',
  content: '',
  tags: '',
  coverImage: '',
  videoUrl: ''
})

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

const showAddDialog = () => {
  isEdit.value = false
  Object.assign(form, { id: null, title: '', category: '', targetGroup: null, summary: '', content: '', tags: '', coverImage: '', videoUrl: '' })
  dialogVisible.value = true
}

const editContent = (row) => {
  isEdit.value = true
  Object.assign(form, row)
  dialogVisible.value = true
}

const viewContent = (row) => {
  currentContent.value = row
  detailVisible.value = true
}

const targetGroupText = (value) => ({
  1: '孕产妇',
  2: '儿童家长',
  3: '全部用户'
}[value] || '-')

const handleSave = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    const res = isEdit.value
      ? await updateCurrentContent(form.id, form)
      : await createCurrentContent(form)
    if (res.code === 200) {
      dialogVisible.value = false
      ElMessage.success('保存成功')
      loadData()
    } else {
      ElMessage.error(res.message || '保存失败')
    }
  } catch (error) {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

const handlePublish = async (id) => {
  try {
    const res = await publishCurrentContent(id)
    if (res.code === 200) {
      ElMessage.success('发布成功')
      loadData()
    }
  } catch (error) {
    ElMessage.error('发布失败')
  }
}

const handleUnpublish = async (id) => {
  try {
    const res = await unpublishCurrentContent(id)
    if (res.code === 200) {
      ElMessage.success('已下架')
      loadData()
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定要删除该内容吗？', '提示', { type: 'warning' })
    .then(async () => {
      const res = await deleteCurrentContent(id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadData()
      }
    })
    .catch(() => {})
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getCurrentContentList({ page: page.value, size: size.value })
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

const getCurrentContentList = (params) => (
  isDoctorManage.value ? getManageContentList(params) : getContentList(params)
)

const createCurrentContent = (data) => (
  isDoctorManage.value ? createManageContent(data) : createContent(data)
)

const updateCurrentContent = (id, data) => (
  isDoctorManage.value ? updateManageContent(id, data) : updateContent(id, data)
)

const publishCurrentContent = (id) => (
  isDoctorManage.value ? publishManageContent(id) : publishContent(id)
)

const unpublishCurrentContent = (id) => (
  isDoctorManage.value ? unpublishManageContent(id) : unpublishContent(id)
)

const deleteCurrentContent = (id) => (
  isDoctorManage.value ? deleteManageContent(id) : deleteContent(id)
)

const handleCoverUpload = async (uploadFile) => {
  const file = uploadFile.raw
  if (!file) return
  uploadingCover.value = true
  try {
    const res = await uploadImage(file)
    if (res.code === 200) {
      form.coverImage = res.data.url
      ElMessage.success('封面上传成功')
    }
  } finally {
    uploadingCover.value = false
  }
}

const handleVideoUpload = async (uploadFile) => {
  const file = uploadFile.raw
  if (!file) return
  uploadingVideo.value = true
  try {
    const res = await uploadVideo(file)
    if (res.code === 200) {
      form.videoUrl = res.data.url
      ElMessage.success('视频上传成功')
    }
  } finally {
    uploadingVideo.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.content-manage-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination {
  margin-top: 20px;
  justify-content: flex-end;
}

.upload-row {
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  gap: 10px;
  width: 100%;
}

.detail-cover {
  width: 220px;
  height: 120px;
  border-radius: 4px;
}

.detail-video {
  width: 100%;
  max-height: 260px;
  background: #000;
}

.detail-content {
  white-space: pre-wrap;
  line-height: 1.7;
}
</style>
