<template>
  <div class="app-layout">
    <el-container class="full-height-container">
      <el-header class="custom-header driver-header">
        <div class="header-content">
          <div class="logo">
            <h2 class="system-title">🚌 公交安全管理系统 - 司机</h2>
          </div>
          <div class="user-info-area">
            <span class="user-name-display">
                <el-icon><User /></el-icon>
                <span class="username">{{ authStore.userName }} ({{ authStore.userId }})</span>
            </span>
            <el-button type="info" link @click="handleLogout" class="logout-button">
              退出登录
            </el-button>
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
            <el-menu-item index="/driver/dashboard">
              <el-icon><Odometer /></el-icon>
              <span>工作台</span>
            </el-menu-item>

            <el-menu-item index="/driver/profile">
              <el-icon><Edit /></el-icon>
              <span>我的档案</span>
            </el-menu-item>
            
            <el-menu-item index="/driver/my-violations">
              <el-icon><Warning /></el-icon>
              <span>违章记录查询</span>
            </el-menu-item>

            <el-menu-item index="/driver/route-stations">
              <el-icon><MapLocation /></el-icon>
              <span>线路站点信息</span>
            </el-menu-item>

            <el-menu-item index="/driver/update-password">
              <el-icon><Setting /></el-icon>
              <span>修改密码</span>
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
import { User, Odometer, Warning, MapLocation, Edit, Setting } from '@element-plus/icons-vue' // 导入图标

const router = useRouter()
const authStore = useAuthStore()

// 司机直接使用登出按钮，不使用下拉菜单
const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' })
    authStore.logout() 
    ElMessage.success('已退出登录')
  } catch { /* 用户取消 */ }
}
</script>

<style scoped>
@import './layout-common.css'; /* 引入通用样式 */
/* 司机专属样式 */
.driver-header {
  background-color: #67c23a; /* 成功绿色系 */
}

.user-name-display {
    color: white;
    display: flex;
    align-items: center;
    gap: 8px;
    margin-right: 15px;
}

.logout-button {
    color: white !important;
    font-size: 14px;
}
</style>