import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('@/components/Layout.vue'),
    redirect: '/home',
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('@/views/Home.vue')
      },
      {
        path: 'maternal/profile',
        name: 'MaternalProfile',
        component: () => import('@/views/maternal/Profile.vue')
      },
      {
        path: 'maternal/checkup',
        name: 'MaternalCheckup',
        component: () => import('@/views/maternal/Checkup.vue')
      },
      {
        path: 'maternal/delivery',
        name: 'MaternalDelivery',
        component: () => import('@/views/maternal/Delivery.vue')
      },
      {
        path: 'child/profile',
        name: 'ChildProfile',
        component: () => import('@/views/child/Profile.vue')
      },
      {
        path: 'child/growth',
        name: 'ChildGrowth',
        component: () => import('@/views/child/Growth.vue')
      },
      {
        path: 'child/vaccine',
        name: 'ChildVaccine',
        component: () => import('@/views/child/Vaccine.vue')
      },
      {
        path: 'appointment/list',
        name: 'AppointmentList',
        component: () => import('@/views/appointment/List.vue')
      },
      {
        path: 'user/profile',
        name: 'UserProfile',
        component: () => import('@/views/user/Profile.vue')
      },
      {
        path: 'user/family',
        name: 'UserFamily',
        component: () => import('@/views/user/Family.vue')
      },
      {
        path: 'doctor/dashboard',
        name: 'DoctorDashboard',
        component: () => import('@/views/doctor/Dashboard.vue')
      },
      {
        path: 'doctor/maternal-list',
        name: 'DoctorMaternalList',
        component: () => import('@/views/doctor/MaternalList.vue')
      },
      {
        path: 'doctor/child-list',
        name: 'DoctorChildList',
        component: () => import('@/views/doctor/ChildList.vue')
      },
      {
        path: 'doctor/knowledge-manage',
        name: 'DoctorKnowledgeManage',
        component: () => import('@/views/admin/ContentManage.vue')
      },
      {
        path: 'admin/user-manage',
        name: 'AdminUserManage',
        component: () => import('@/views/admin/UserManage.vue')
      },
      {
        path: 'admin/role-manage',
        name: 'AdminRoleManage',
        component: () => import('@/views/admin/RoleManage.vue')
      },
      {
        path: 'admin/content-manage',
        name: 'AdminContentManage',
        component: () => import('@/views/admin/ContentManage.vue')
      },
      {
        path: 'admin/service-items',
        name: 'AdminServiceItems',
        component: () => import('@/views/admin/ServiceItemManage.vue')
      },
      {
        path: 'admin/system-issues',
        name: 'AdminSystemIssues',
        component: () => import('@/views/admin/SystemIssueManage.vue')
      },
      {
        path: 'admin/statistics',
        name: 'AdminStatistics',
        component: () => import('@/views/admin/Statistics.vue')
      },
      {
        path: 'knowledge/list',
        name: 'KnowledgeList',
        component: () => import('@/views/knowledge/List.vue')
      },
      {
        path: 'knowledge/detail/:id',
        name: 'KnowledgeDetail',
        component: () => import('@/views/knowledge/Detail.vue')
      },
      {
        path: 'consultation/list',
        name: 'ConsultationList',
        component: () => import('@/views/consultation/List.vue')
      },
      {
        path: 'consultation/create',
        name: 'ConsultationCreate',
        component: () => import('@/views/consultation/Create.vue')
      },
      {
        path: 'consultation/detail/:id',
        name: 'ConsultationDetail',
        component: () => import('@/views/consultation/Detail.vue')
      },
      {
        path: 'reminder/list',
        name: 'ReminderList',
        component: () => import('@/views/reminder/List.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  const requiresAuth = to.meta.requiresAuth !== false
  const adminDefaultPath = '/admin/user-manage'
  const adminBlockedPrefixes = [
    '/maternal',
    '/child',
    '/appointment',
    '/knowledge',
    '/consultation',
    '/reminder',
    '/doctor'
  ]

  if (requiresAuth && !userStore.isLoggedIn) {
    next('/login')
  } else if ((to.path === '/login' || to.path === '/register') && userStore.isLoggedIn) {
    next('/home')
  } else if (userStore.userRole === 'admin' && to.path === '/home') {
    next(adminDefaultPath)
  } else if (userStore.userRole === 'admin' && adminBlockedPrefixes.some(prefix => to.path.startsWith(prefix))) {
    next(adminDefaultPath)
  } else {
    next()
  }
})

export default router
