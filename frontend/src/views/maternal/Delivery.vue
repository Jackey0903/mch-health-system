<template>
  <div class="delivery-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>分娩记录</span>
        </div>
      </template>

      <el-table :data="records" v-loading="loading" stripe>
        <el-table-column prop="deliveryDate" label="分娩日期" width="140" />
        <el-table-column prop="deliveryType" label="分娩方式" width="120">
          <template #default="{ row }">
            {{ deliveryTypeText(row.deliveryType) }}
          </template>
        </el-table-column>
        <el-table-column prop="gestationalWeeks" label="孕周" width="100" />
        <el-table-column prop="babyGender" label="婴儿性别" width="100">
          <template #default="{ row }">
            {{ row.babyGender === 1 ? '男' : row.babyGender === 0 ? '女' : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="babyWeight" label="出生体重(g)" width="130" />
        <el-table-column prop="babyLength" label="出生身长(cm)" width="130" />
        <el-table-column prop="doctorName" label="医生" width="120" />
        <el-table-column prop="remark" label="备注" min-width="180" />
      </el-table>

      <el-empty v-if="!loading && records.length === 0" description="暂无分娩记录" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getDeliveryRecords } from '@/api/maternal'

const loading = ref(false)
const records = ref([])

const deliveryTypeText = (value) => {
  const textMap = {
    1: '顺产',
    2: '剖宫产',
    3: '助产'
  }
  return textMap[value] || '-'
}

const loadRecords = async () => {
  loading.value = true
  try {
    const res = await getDeliveryRecords()
    if (res.code === 200) {
      records.value = res.data || []
    }
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadRecords()
})
</script>

<style scoped>
.delivery-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
