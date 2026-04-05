<template>
  <div class="app-layout">
    <el-container class="full-height-container">
      <el-header class="custom-header captain-header">
        <div class="header-content">
          <div class="logo">
            <h2 class="system-title">🚌 公交安全管理系统 - 队长端</h2>
          </div>
          <div class="user-info-area">
            <el-dropdown @command="handleCommand">
              <span class="user-dropdown">
                <el-icon><User /></el-icon>
                <span class="username">{{ authStore.userName }} ({{ authStore.userId }})</span>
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
            <el-menu-item index="/captain/dashboard">
              <el-icon><Odometer /></el-icon>
              <span>工作台</span>
            </el-menu-item>

            <el-sub-menu index="/captain/team-manage">
              <template #title>
                <el-icon><User /></el-icon>
                <span>车队人员管理</span>
              </template>
              <el-menu-item index="/captain/team-personnel">车队人员查询</el-menu-item>
              <el-menu-item index="/captain/route-stations">线路站点信息</el-menu-item>
            </el-sub-menu>
            
            <el-sub-menu index="/captain/violation-manage">
                <template #title>
                    <el-icon><Warning /></el-icon>
                    <span>违章管理</span>
                </template>
                <el-menu-item index="/captain/add-violation">违章信息录入</el-menu-item>
                <el-menu-item index="/captain/my-team-violations">本车队违章记录</el-menu-item>
                <el-menu-item index="/captain/update-violation-status">处理违章状态</el-menu-item>
                <el-menu-item index="/captain/team-violation-stats">车队违章统计</el-menu-item>
            </el-sub-menu>

            <el-menu-item index="/captain/profile">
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
import { User, ArrowDown, Odometer, Warning, Edit } from '@element-plus/icons-vue'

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
      router.push('/captain/profile') 
      break
    case 'password':
      router.push('/captain/update-password') 
      break
  }
}
</script>

<style scoped>
.app-layout { height: 100vh; }
.full-height-container { height: 100%; }

/* 顶部导航栏 */
.custom-header {
  color: white;
  display: flex;
  align-items: center;
  padding: 0 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  height: 60px;
}
/* 队长专属配色：橙色/琥珀色 */
.captain-header {
  background-color: #E6A23C; 
}

.header-content { width: 100%; display: flex; justify-content: space-between; align-items: center; }
.system-title { margin: 0; font-size: 18px; font-weight: 500; letter-spacing: 0.5px; }

.user-dropdown { color: white; cursor: pointer; display: flex; align-items: center; gap: 8px; padding: 8px; border-radius: 4px; }
.user-dropdown:hover { background-color: rgba(255, 255, 255, 0.1); }
.username { font-size: 14px; }

/* 侧边栏 */
.custom-aside { background-color: #ffffff; border-right: 1px solid #ebeef5; }
.sidebar-menu { border-right: none; height: 100%; padding-top: 10px; }

/* 主内容区 */
.custom-main { padding: 15px; background-color: #f0f2f5; overflow-y: auto; }
</style>