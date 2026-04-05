<template>
  <div class="app-layout">
    <el-container class="full-height-container">
      <el-header class="custom-header route-leader-header">
        <div class="header-content">
          <div class="logo">
            <h2 class="system-title">🚌 公交安全管理系统 - 路队长</h2>
          </div>
          <div class="user-info-area">
            <el-dropdown @command="handleCommand">
              <span class="user-dropdown">
                <el-icon><User /></el-icon>
                <span class="username">{{ authStore.userName || '用户' }} ({{ authStore.userId || 'N/A' }})</span>
                <el-icon><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">我的档案</el-dropdown-item>
                  <el-dropdown-item command="password">修改密码</el-dropdown-item>
                  <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </el-header>

      <el-container class="main-container">
        <el-aside width="220px" class="custom-aside">
          <el-menu
            router
            :default-active="$route.path"
            class="sidebar-menu"
          >
            <el-menu-item index="/route-leader/dashboard">
              <el-icon><Odometer /></el-icon>
              <span>工作台</span>
            </el-menu-item>

            <el-sub-menu index="/route-leader/route-manage">
              <template #title>
                <el-icon><MapLocation /></el-icon>
                <span>线路管理</span>
              </template>
              <el-menu-item index="/route-leader/route-stations">线路站点信息</el-menu-item>
            </el-sub-menu>
            
            <el-sub-menu index="/route-leader/violation-manage">
                <template #title>
                    <el-icon><Warning /></el-icon>
                    <span>违章与记录</span>
                </template>
                <el-menu-item index="/route-leader/add-violation">违章信息录入</el-menu-item>
                <el-menu-item index="/route-leader/my-route-violations">本线路违章记录</el-menu-item>
                <el-menu-item index="/route-leader/update-violation-status">处理违章状态</el-menu-item>
                <el-menu-item index="/route-leader/my-violations">我的个人违章</el-menu-item>
            </el-sub-menu>

            <el-menu-item index="/route-leader/profile">
              <el-icon><Edit /></el-icon>
              <span>我的档案</span>
            </el-menu-item>
            
          </el-menu>
        </el-aside>
        
        <el-main class="custom-main">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User, ArrowDown, Odometer, Warning, MapLocation, Edit } from '@element-plus/icons-vue' 

const router = useRouter()
const authStore = useAuthStore()

const handleCommand = async (command: string) => {
  switch (command) {
    case 'logout':
      try {
        await ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' })
        authStore.logout() 
        ElMessage.success('已退出登录')
      } catch { /* 用户取消 */ }
      break
    case 'profile':
      router.push('/route-leader/profile') 
      break
    case 'password':
      router.push('/route-leader/update-password') 
      break
  }
}
</script>

<style scoped>
@import './layout-common.css'; 
/* 路队长专属样式 */
.route-leader-header {
  background-color: #909399; /* 浅灰色/信息色 */
}
/* 其他样式保持不变 */
</style>