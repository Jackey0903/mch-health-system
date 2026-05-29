<template>
  <div class="sidebar-container">
    <el-menu
      :default-active="activeMenu"
      :router="true"
      background-color="#304156"
      text-color="#bfcbd9"
      active-text-color="#409EFF"
      class="sidebar-menu"
    >
      <!-- 首页 -->
      <el-menu-item v-if="!showAdminMenu" index="/home">
        <el-icon><HomeFilled /></el-icon>
        <span>首页</span>
      </el-menu-item>

      <!-- 用户模块 -->
      <el-sub-menu v-if="!showAdminMenu" index="user">
        <template #title>
          <el-icon><User /></el-icon>
          <span>个人中心</span>
        </template>
        <el-menu-item index="/user/profile">个人资料</el-menu-item>
        <el-menu-item index="/user/family">家庭管理</el-menu-item>
      </el-sub-menu>

      <!-- 孕产妇模块 -->
      <el-sub-menu v-if="showParentMenu" index="maternal">
        <template #title>
          <el-icon><Female /></el-icon>
          <span>孕产妇管理</span>
        </template>
        <el-menu-item index="/maternal/profile">档案信息</el-menu-item>
        <el-menu-item index="/maternal/checkup">产检记录</el-menu-item>
        <el-menu-item index="/maternal/delivery">分娩记录</el-menu-item>
      </el-sub-menu>

      <!-- 儿童模块 -->
      <el-sub-menu v-if="showParentMenu" index="child">
        <template #title>
          <el-icon><Coffee /></el-icon>
          <span>儿童管理</span>
        </template>
        <el-menu-item index="/child/profile">档案信息</el-menu-item>
        <el-menu-item index="/child/growth">生长发育</el-menu-item>
        <el-menu-item index="/child/vaccine">疫苗接种</el-menu-item>
      </el-sub-menu>

      <!-- 预约模块 -->
      <el-sub-menu v-if="showParentMenu" index="appointment">
        <template #title>
          <el-icon><Calendar /></el-icon>
          <span>预约管理</span>
        </template>
        <el-menu-item index="/appointment/list">预约列表</el-menu-item>
      </el-sub-menu>

      <!-- 健康服务模块 -->
      <el-sub-menu v-if="showParentMenu" index="health">
        <template #title>
          <el-icon><Collection /></el-icon>
          <span>健康服务</span>
        </template>
        <el-menu-item index="/knowledge/list">健康知识专区</el-menu-item>
        <el-menu-item index="/consultation/list">在线咨询</el-menu-item>
        <el-menu-item index="/reminder/list">健康提醒</el-menu-item>
      </el-sub-menu>

      <!-- 医护模块 - 仅医生和管理员可见 -->
      <el-sub-menu index="doctor" v-if="showDoctorMenu">
        <template #title>
          <el-icon><Stethoscope /></el-icon>
          <span>医护工作台</span>
        </template>
        <el-menu-item index="/doctor/dashboard">工作台</el-menu-item>
        <el-menu-item index="/doctor/maternal-list">孕产妇列表</el-menu-item>
        <el-menu-item index="/doctor/child-list">儿童列表</el-menu-item>
        <el-menu-item index="/doctor/knowledge-manage">发布健康知识</el-menu-item>
      </el-sub-menu>

      <!-- 管理模块 - 仅管理员可见 -->
      <el-sub-menu index="admin" v-if="showAdminMenu">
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
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { 
  HomeFilled, 
  User, 
  Female, 
  Coffee, 
  Calendar, 
  Stethoscope, 
  Setting,
  Collection
} from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)

const showDoctorMenu = computed(() => {
  const role = userStore.userRole
  return role === 'doctor'
})

const showAdminMenu = computed(() => {
  return userStore.userRole === 'admin'
})

const showParentMenu = computed(() => {
  return userStore.userRole === 'user'
})
</script>

<style scoped>
.sidebar-container {
  width: 100%;
  height: 100%;
  background-color: #304156;
}

.sidebar-menu {
  border-right: none;
  height: 100%;
}

.sidebar-menu:not(.el-menu--collapse) {
  width: 220px;
}

:deep(.el-menu-item),
:deep(.el-sub-menu__title) {
  height: 50px;
  line-height: 50px;
}

:deep(.el-menu-item:hover),
:deep(.el-sub-menu__title:hover) {
  background-color: #263445 !important;
}

:deep(.el-menu-item.is-active) {
  background-color: #263445 !important;
}
</style>
