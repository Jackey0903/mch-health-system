<template>
  <div class="home-container">
    <!-- 欢迎区域 -->
    <div class="welcome-section">
      <h1>欢迎回来，{{ userStore.userInfo?.realName || '用户' }}</h1>
      <p>今天是 {{ currentDate }}，祝您身体健康！</p>
    </div>

    <!-- 快捷功能 -->
    <div class="quick-actions">
      <el-row :gutter="20">
        <el-col :span="6" v-for="action in quickActions" :key="action.path">
          <el-card class="action-card" shadow="hover" @click="navigateTo(action.path)">
            <div class="action-icon">
              <el-icon :size="40">
                <User v-if="action.icon === 'User'" />
                <FirstAidKit v-else-if="action.icon === 'FirstAidKit'" />
                <Calendar v-else-if="action.icon === 'Calendar'" />
                <Document v-else />
              </el-icon>
            </div>
            <div class="action-title">{{ action.title }}</div>
            <div class="action-desc">{{ action.desc }}</div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 数据统计 -->
    <div class="statistics-section">
      <el-row :gutter="20">
        <el-col :span="8">
          <el-card class="stat-card">
            <div class="stat-value">{{ statistics.maternalCount }}</div>
            <div class="stat-label">孕产妇档案</div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card class="stat-card highlight">
            <div class="stat-value">{{ statistics.highRiskCount }}</div>
            <div class="stat-label">高危孕产妇</div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card class="stat-card">
            <div class="stat-value">{{ statistics.childCount }}</div>
            <div class="stat-label">儿童档案</div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 待办事项 -->
    <div class="todo-section">
      <el-card>
        <template #header>
          <div class="card-header">
            <span>待办事项</span>
          </div>
        </template>
        <el-timeline v-if="todos.length > 0">
          <el-timeline-item
            v-for="todo in todos"
            :key="todo.id"
            :timestamp="todo.time"
            placement="top"
          >
            <div class="todo-content">
              <span :class="['todo-tag', todo.type]">{{ todo.typeLabel }}</span>
              {{ todo.content }}
            </div>
          </el-timeline-item>
        </el-timeline>
        <el-empty v-else description="暂无待办事项" />
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getStatistics } from '@/api/doctor'
import {
  Document,
  Calendar,
  FirstAidKit,
  User
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const currentDate = computed(() => {
  const now = new Date()
  const weekDays = ['日', '一', '二', '三', '四', '五', '六']
  return `${now.getFullYear()}年${now.getMonth() + 1}月${now.getDate()}日 星期${weekDays[now.getDay()]}`
})

const quickActions = [
  { title: '孕产妇档案', desc: '管理孕产妇健康信息', icon: 'User', path: '/maternal/profile' },
  { title: '儿童档案', desc: '查看儿童健康档案', icon: 'FirstAidKit', path: '/child/profile' },
  { title: '预约服务', desc: '在线预约健康服务', icon: 'Calendar', path: '/appointment/list' },
  { title: '个人中心', desc: '管理个人信息', icon: 'Document', path: '/user/profile' }
]

const navigateTo = (path) => {
  router.push(path).catch(err => {
    console.error('Navigation error:', err)
  })
}

const statistics = reactive({
  maternalCount: 0,
  highRiskCount: 0,
  childCount: 0
})

const todos = ref([])

onMounted(async () => {
  // 根据角色加载数据
  const role = userStore.userInfo?.role
  if (role === 'doctor' || role === 'admin') {
    try {
      const res = await getStatistics()
      if (res.code === 200) {
        Object.assign(statistics, res.data)
      }
    } catch (error) {
      console.error('获取统计数据失败', error)
    }
  }
})
</script>

<style scoped>
.home-container {
  padding: 20px;
}

.welcome-section {
  margin-bottom: 30px;
}

.welcome-section h1 {
  font-size: 28px;
  color: #303133;
  margin-bottom: 10px;
}

.welcome-section p {
  color: #909399;
  font-size: 16px;
}

.quick-actions {
  margin-bottom: 30px;
}

.action-card {
  text-align: center;
  cursor: pointer;
  transition: transform 0.3s;
}

.action-card:hover {
  transform: translateY(-5px);
}

.action-icon {
  color: #409eff;
  margin-bottom: 15px;
}

.action-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
}

.action-desc {
  font-size: 14px;
  color: #909399;
}

.statistics-section {
  margin-bottom: 30px;
}

.stat-card {
  text-align: center;
  padding: 20px 0;
}

.stat-value {
  font-size: 36px;
  font-weight: bold;
  color: #409eff;
}

.stat-card.highlight .stat-value {
  color: #f56c6c;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 10px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.todo-content {
  display: flex;
  align-items: center;
  gap: 10px;
}

.todo-tag {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.todo-tag.checkup {
  background: #e6f7ff;
  color: #1890ff;
}

.todo-tag.vaccine {
  background: #f6ffed;
  color: #52c41a;
}

.todo-tag.reminder {
  background: #fff7e6;
  color: #fa8c16;
}
</style>
