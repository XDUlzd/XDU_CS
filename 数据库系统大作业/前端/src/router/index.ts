import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import { useAuthStore } from '@/stores/auth' // 假设 Pinia store 路径正确

// 定义路由数组类型
const routes: Array<RouteRecordRaw> = [
  // --- 1. 认证路由 ---
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/auth/Login.vue'),
    meta: { requiresAuth: false }
  },
  
  // --- 2. 管理员 ADMIN 路由 ---
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    meta: { requiresAuth: true, roles: ['ADMIN'] },
    redirect: '/admin/dashboard',
    children: [
      { path: 'dashboard', name: 'AdminDashboard', component: () => import('@/views/admin/Dashboard.vue') },
      
      // 个人设置 (共享组件)
      { path: 'update-password', name: 'AdminUpdatePassword', component: () => import('@/views/shared/UpdatePassword.vue') },

      // 管理员独有功能 (权限最高)
      { path: 'reset-password', name: 'AdminResetPassword', component: () => import('@/views/admin/ResetPassword.vue') },
      { path: 'add-team', name: 'AdminAddTeam', component: () => import('@/views/admin/AddTeam.vue') },
      { path: 'add-route', name: 'AdminAddRoute', component: () => import('@/views/admin/AddRoute.vue') },
      { path: 'add-driver', name: 'AdminAddDriver', component: () => import('@/views/admin/AddDriver.vue') },
      { path: 'add-station', name: 'AdminAddStation', component: () => import('@/views/admin/AddStation.vue') },
      { path: 'add-bus', name: 'AdminAddBus', component: () => import('@/views/admin/AddBus.vue') },
      { path: 'add-route-station', name: 'AdminAddRouteStation', component: () => import('@/views/admin/AddRouteStation.vue') },
      { path: 'add-captain', name: 'AdminAddCaptain', component: () => import('@/views/admin/AddCaptain.vue') },
      { path: 'add-route-leader', name: 'AdminAddRouteLeader', component: () => import('@/views/admin/AddRouteLeader.vue') },
      
      // 查询与操作
      { path: 'team-personnel-query', name: 'AdminTeamPersonnel', component: () => import('@/views/admin/TeamPersonnel.vue') },
      { path: 'route-stations-query', name: 'AdminRouteStations', component: () => import('@/views/admin/RouteStations.vue') },
      { path: 'add-violation', name: 'AdminAddViolation', component: () => import('@/views/admin/AddViolation.vue') },
      { path: 'update-violation-status', name: 'AdminUpdateViolationStatus', component: () => import('@/views/admin/UpdateViolationStatus.vue') },
      { path: 'team-violation-stats', name: 'AdminTeamViolationStats', component: () => import('@/views/admin/TeamViolationStats.vue') },
    ]
  },

  // --- 3. 队长 CAPTAIN 路由 ---
  {
    path: '/captain',
    name: 'Captain',
    component: () => import('@/layouts/CaptainLayout.vue'),
    meta: { requiresAuth: true, roles: ['CAPTAIN'] },
    redirect: '/captain/dashboard',
    children: [
      { path: 'dashboard', name: 'CaptainDashboard', component: () => import('@/views/captain/Dashboard.vue') },
      
      // 个人设置 (共享组件)
      { path: 'update-password', name: 'CaptainUpdatePassword', component: () => import('@/views/shared/UpdatePassword.vue') },

      // 队长功能
      { path: 'profile', name: 'CaptainProfile', component: () => import('@/views/captain/CaptainProfile.vue') },
      { path: 'team-personnel', name: 'CaptainTeamPersonnel', component: () => import('@/views/captain/TeamPersonnel.vue') },
      { path: 'route-stations', name: 'CaptainRouteStations', component: () => import('@/views/captain/RouteStations.vue') },
      { path: 'add-violation', name: 'CaptainAddViolation', component: () => import('@/views/captain/AddViolation.vue') },
      { path: 'update-violation-status', name: 'CaptainUpdateViolationStatus', component: () => import('@/views/captain/UpdateViolationStatus.vue') },
      { path: 'my-team-violations', name: 'CaptainMyTeamViolations', component: () => import('@/views/captain/MyTeamViolations.vue') },
      { path: 'team-violation-stats', name: 'CaptainTeamViolationStats', component: () => import('@/views/captain/TeamViolationStats.vue') },
    ]
  },

  // --- 4. 路队长 ROUTE_LEADER 路由 ---
  {
    path: '/route-leader',
    name: 'RouteLeader',
    component: () => import('@/layouts/RouteLeaderLayout.vue'),
    meta: { requiresAuth: true, roles: ['ROUTE_LEADER'] },
    redirect: '/route-leader/dashboard',
    children: [
      { path: 'dashboard', name: 'RouteLeaderDashboard', component: () => import('@/views/route-leader/Dashboard.vue') },
      
      // 个人设置 (共享组件)
      { path: 'update-password', name: 'RouteLeaderUpdatePassword', component: () => import('@/views/shared/UpdatePassword.vue') },

      // 路队长功能
      { path: 'profile', name: 'RouteLeaderProfile', component: () => import('@/views/route-leader/RouteLeaderProfile.vue') },
      { path: 'route-stations', name: 'RouteLeaderRouteStations', component: () => import('@/views/route-leader/RouteStations.vue') },
      { path: 'add-violation', name: 'RouteLeaderAddViolation', component: () => import('@/views/route-leader/AddViolation.vue') },
      { path: 'my-violations', name: 'RouteLeaderMyViolations', component: () => import('@/views/route-leader/MyViolations.vue') },
      { path: 'update-violation-status', name: 'RouteLeaderUpdateViolationStatus', component: () => import('@/views/route-leader/UpdateViolationStatus.vue') },
      { path: 'my-route-violations', name: 'RouteLeaderMyRouteViolations', component: () => import('@/views/route-leader/MyRouteViolations.vue') },
    ]
  },

  // --- 5. 司机 DRIVER 路由 ---
  {
    path: '/driver',
    name: 'Driver',
    component: () => import('@/layouts/DriverLayout.vue'),
    meta: { requiresAuth: true, roles: ['DRIVER'] },
    redirect: '/driver/dashboard',
    children: [
      { path: 'dashboard', name: 'DriverDashboard', component: () => import('@/views/driver/Dashboard.vue') },
      
      // 个人设置 (共享组件)
      { path: 'update-password', name: 'DriverUpdatePassword', component: () => import('@/views/shared/UpdatePassword.vue') },

      // 司机功能
      { path: 'profile', name: 'DriverProfile', component: () => import('@/views/driver/DriverProfile.vue') },
      { path: 'route-stations', name: 'DriverRouteStations', component: () => import('@/views/driver/RouteStations.vue') },
      { path: 'my-violations', name: 'DriverMyViolations', component: () => import('@/views/driver/MyViolations.vue') },
    ]
  },

  // --- 6. 默认/错误路由 ---
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫保持不变
router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()

  if (to.meta.requiresAuth) {
    if (!authStore.token) {
      next('/login')
      return
    }

    const requiredRoles = to.meta.roles as string[]
    if (requiredRoles && !requiredRoles.includes(authStore.role!)) {
      // 权限不足，重定向到登录页
      next('/login') 
      return
    }
  }

  // 已登录用户访问登录页的重定向逻辑
  if (to.path === '/login' && authStore.token) {
    switch (authStore.role) {
      case 'ADMIN':
        next('/admin/dashboard')
        break
      case 'CAPTAIN':
        next('/captain/dashboard')
        break
      case 'ROUTE_LEADER':
        next('/route-leader/dashboard')
        break
      case 'DRIVER':
        next('/driver/dashboard')
        break
      default:
        next('/')
    }
    return
  }

  next()
})

export default router