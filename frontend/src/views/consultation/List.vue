<template>
  <div class="consultation-list-container">
    <div class="page-header">
      <div>
        <h2>在线咨询</h2>
        <p>查看咨询进度并跟踪医生回复</p>
      </div>
      <el-button type="primary" @click="$router.push('/consultation/create')">发起咨询</el-button>
    </div>

    <el-tabs v-model="activeTab" @tab-change="loadConsultationList">
      <el-tab-pane label="我的咨询" name="my" />
      <el-tab-pane v-if="isDoctor" label="待处理咨询" name="pending" />
      <el-tab-pane v-if="isDoctor" label="医生咨询列表" name="doctor" />
      <el-tab-pane v-if="isAdmin" label="全部咨询" name="all" />
    </el-tabs>

    <el-card>
      <el-table :data="consultationList" v-loading="loading" stripe>
        <el-table-column prop="consultationNo" label="咨询编号" min-width="180" />
        <el-table-column prop="title" label="标题" min-width="220" />
        <el-table-column prop="category" label="分类" width="140" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="replyTime" label="回复时间" width="180" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button type="primary" link @click="goToDetail(row.id)">查看详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && consultationList.length === 0" description="暂无咨询记录" />

      <el-pagination
        v-if="activeTab !== 'pending' && total > 0"
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        class="pagination"
        @size-change="loadConsultationList"
        @current-change="loadConsultationList"
      />
    </el-card>
  </div>
</template>

<script setup>
import { computed, ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  getAllConsultationList,
  getDoctorConsultationList,
  getMyConsultationList,
  getPendingConsultations
} from '@/api/consultation'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const consultationList = ref([])
const total = ref(0)
const activeTab = ref('my')
const query = reactive({
  page: 1,
  size: 10
})

const isDoctor = computed(() => userStore.userRole === 'doctor')
const isAdmin = computed(() => userStore.userRole === 'admin')

const statusText = (status) => ({
  1: '待回复',
  2: '已回复',
  3: '已完成',
  4: '已关闭'
}[status] || '未知')

const statusType = (status) => ({
  1: 'warning',
  2: 'success',
  3: 'info',
  4: 'danger'
}[status] || 'info')

const loadConsultationList = async () => {
  loading.value = true
  try {
    let res
    if (activeTab.value === 'pending') {
      res = await getPendingConsultations()
      consultationList.value = res.data || []
      total.value = consultationList.value.length
      return
    }

    const params = { page: query.page, size: query.size }
    if (activeTab.value === 'doctor') {
      res = await getDoctorConsultationList(params)
    } else if (activeTab.value === 'all') {
      res = await getAllConsultationList(params)
    } else {
      res = await getMyConsultationList(params)
    }

    consultationList.value = res.data?.list || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const goToDetail = (id) => {
  router.push(`/consultation/detail/${id}`)
}

onMounted(() => {
  loadConsultationList()
})
</script>

<style scoped>
.consultation-list-container {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0 0 6px;
}

.page-header p {
  margin: 0;
  color: #909399;
}

.pagination {
  margin-top: 20px;
  justify-content: flex-end;
}
</style>
