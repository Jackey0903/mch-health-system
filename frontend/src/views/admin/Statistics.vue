<template>
  <div class="statistics-container">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card">
          <el-statistic title="孕产妇总数" :value="statistics.maternalCount" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card danger">
          <el-statistic title="高危孕产妇" :value="statistics.highRiskCount" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <el-statistic title="儿童档案" :value="statistics.childCount" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <el-statistic title="预约总数" :value="statistics.appointmentCount" />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header><span>孕产妇状态分布</span></template>
          <div ref="maternalChartRef" style="height: 300px"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header><span>儿童年龄分布</span></template>
          <div ref="childChartRef" style="height: 300px"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { getStatistics } from '@/api/doctor'

const maternalChartRef = ref(null)
const childChartRef = ref(null)

const statistics = reactive({
  maternalCount: 0,
  highRiskCount: 0,
  childCount: 0,
  appointmentCount: 0
})

let maternalChart = null
let childChart = null

const initCharts = () => {
  if (maternalChartRef.value) {
    maternalChart = echarts.init(maternalChartRef.value)
    maternalChart.setOption({
      tooltip: { trigger: 'item' },
      legend: { bottom: '5%' },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        data: [
          { value: Math.max(statistics.maternalCount - statistics.highRiskCount, 0), name: '普通孕产妇' },
          { value: statistics.highRiskCount, name: '高危孕产妇' }
        ]
      }]
    })
  }

  if (childChartRef.value) {
    childChart = echarts.init(childChartRef.value)
    childChart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: ['孕产妇档案', '儿童档案', '预约总数'] },
      yAxis: { type: 'value' },
      series: [{
        type: 'bar',
        data: [statistics.maternalCount, statistics.childCount, statistics.appointmentCount],
        itemStyle: { color: '#409eff' }
      }]
    })
  }
}

const loadStatistics = async () => {
  try {
    const res = await getStatistics()
    if (res.code === 200) {
      Object.assign(statistics, res.data)
    }
  } catch (error) {
    console.error('获取统计失败', error)
  }
}

onMounted(async () => {
  await loadStatistics()
  await nextTick()
  initCharts()
})
</script>

<style scoped>
.statistics-container {
  padding: 20px;
}

.stat-card {
  text-align: center;
  padding: 20px;
}

.stat-card.danger :deep(.el-statistic__number) {
  color: #f56c6c;
}
</style>
