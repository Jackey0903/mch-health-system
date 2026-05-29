<template>
  <div class="layout-container">
    <el-container>
      <!-- 侧边栏 -->
      <el-aside :width="isCollapse ? '64px' : '220px'" class="sidebar">
        <div class="logo">
          <span v-if="!isCollapse">妇幼健康系统</span>
          <span v-else>妇幼</span>
        </div>
        <el-menu
          :default-active="activeMenu"
          :collapse="isCollapse"
          router
          class="sidebar-menu"
        >
          <el-menu-item v-if="!isAdmin" index="/home">
            <el-icon><HomeFilled /></el-icon>
            <span>首页</span>
          </el-menu-item>

          <el-sub-menu v-if="!isAdmin" index="user">
            <template #title>
              <el-icon><User /></el-icon>
              <span>个人中心</span>
            </template>
            <el-menu-item index="/user/profile">个人资料</el-menu-item>
            <el-menu-item index="/user/family">家庭管理</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="maternal" v-if="isParent">
            <template #title>
              <el-icon><User /></el-icon>
              <span>孕产妇管理</span>
            </template>
            <el-menu-item index="/maternal/profile">孕产妇档案</el-menu-item>
            <el-menu-item index="/maternal/checkup">产检记录</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="child" v-if="isParent">
            <template #title>
              <el-icon><FirstAidKit /></el-icon>
              <span>儿童管理</span>
            </template>
            <el-menu-item index="/child/profile">儿童档案</el-menu-item>
            <el-menu-item index="/child/growth">生长发育</el-menu-item>
            <el-menu-item index="/child/vaccine">疫苗接种</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="appointment" v-if="isParent">
            <template #title>
              <el-icon><Calendar /></el-icon>
              <span>预约管理</span>
            </template>
            <el-menu-item index="/appointment/list">预约列表</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="health" v-if="isParent">
            <template #title>
              <el-icon><Collection /></el-icon>
              <span>健康服务</span>
            </template>
            <el-menu-item index="/knowledge/list">健康知识专区</el-menu-item>
            <el-menu-item index="/consultation/list">在线咨询</el-menu-item>
            <el-menu-item index="/reminder/list">健康提醒</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="doctor" v-if="isDoctor">
            <template #title>
              <el-icon><Monitor /></el-icon>
              <span>医护工作台</span>
            </template>
            <el-menu-item index="/doctor/dashboard">工作台</el-menu-item>
            <el-menu-item index="/doctor/maternal-list">孕产妇列表</el-menu-item>
            <el-menu-item index="/doctor/child-list">儿童列表</el-menu-item>
            <el-menu-item index="/doctor/knowledge-manage">发布健康知识</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="admin" v-if="isAdmin">
            <template #title>
              <el-icon><Setting /></el-icon>
              <span>系统管理</span>
            </template>
            <el-menu-item index="/admin/user-manage">用户管理</el-menu-item>
            <el-menu-item index="/admin/role-manage">角色管理</el-menu-item>
            <el-menu-item index="/admin/content-manage">内容管理</el-menu-item>
            <el-menu-item index="/admin/service-items">预约项目管理</el-menu-item>
            <el-menu-item index="/admin/system-issues">运维故障反馈</el-menu-item>
            <el-menu-item index="/admin/statistics">数据统计</el-menu-item>
          </el-sub-menu>
        </el-menu>
      </el-aside>

      <el-container>
        <!-- 顶部栏 -->
        <el-header class="header">
          <div class="header-left">
            <el-icon class="collapse-btn" @click="isCollapse = !isCollapse">
              <Fold v-if="!isCollapse" />
              <Expand v-else />
            </el-icon>
          </div>
          <div class="header-right">
            <el-dropdown @command="handleCommand">
              <span class="user-info">
                <el-avatar :size="32" icon="UserFilled" />
                <span class="username">{{ userStore.userInfo?.realName }}</span>
                <el-icon><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>

        <!-- 主内容区 -->
        <el-main class="main">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import {
  HomeFilled,
  User,
  FirstAidKit,
  Calendar,
  Collection,
  Monitor,
  Setting,
  Fold,
  Expand,
  ArrowDown
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const isCollapse = ref(false)

const activeMenu = computed(() => route.path)

const isAdmin = computed(() => userStore.userInfo?.role === 'admin')

const isDoctor = computed(() => userStore.userInfo?.role === 'doctor')
const isParent = computed(() => userStore.userInfo?.role === 'user')

const handleCommand = (command) => {
  if (command === 'profile') {
    router.push('/user/profile')
  } else if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      userStore.logout()
      router.push('/login')
      ElMessage.success('已退出登录')
    }).catch(() => {})
  }
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

.sidebar {
  background: #304156;
  transition: width 0.3s;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 18px;
  font-weight: bold;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.sidebar-menu {
  border: none;
  background: #304156;
}

.sidebar-menu :deep(.el-menu-item),
.sidebar-menu :deep(.el-sub-menu__title) {
  color: #bfcbd9;
}

.sidebar-menu :deep(.el-menu-item:hover),
.sidebar-menu :deep(.el-sub-menu__title:hover) {
  background: #263445;
}

.sidebar-menu :deep(.el-menu-item.is-active) {
  color: #409eff;
  background: #263445;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: white;
  border-bottom: 1px solid #e6e6e6;
  padding: 0 20px;
}

.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  color: #606266;
}

.collapse-btn:hover {
  color: #409eff;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
}

.username {
  color: #606266;
}

.main {
  background: #f0f2f5;
  overflow-y: auto;
}
</style>
