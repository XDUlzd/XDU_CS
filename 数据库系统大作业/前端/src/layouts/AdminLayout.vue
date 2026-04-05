<template>
  <div class="app-layout">
    <el-container class="full-height-container">
      <el-header class="custom-header">
        <div class="header-content">
          <div class="logo">
            <h2 class="system-title">🚌 公交安全管理系统 - 管理员</h2>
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
                  <el-dropdown-item command="profile">个人信息</el-dropdown-item>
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
            <el-menu-item index="/admin/dashboard">
              <el-icon><Odometer /></el-icon>
              <span>仪表盘</span>
            </el-menu-item>

            <el-sub-menu index="/admin/basic-data">
              <template #title>
                <el-icon><Setting /></el-icon>
                <span>基础数据管理</span>
              </template>
              <el-menu-item index="/admin/add-team">新增车队</el-menu-item>
              <el-menu-item index="/admin/add-route">新增线路</el-menu-item>
              <el-menu-item index="/admin/add-station">新增站点</el-menu-item>
              <el-menu-item index="/admin/add-bus">新增车辆</el-menu-item>
              <el-menu-item index="/admin/add-route-station">线路站点关联</el-menu-item>
            </el-sub-menu>
            
            <el-sub-menu index="/admin/personnel">
                <template #title>
                    <el-icon><User /></el-icon>
                    <span>人员管理</span>
                </template>
                <el-menu-item index="/admin/add-captain">新增队长</el-menu-item>
                <el-menu-item index="/admin/add-route-leader">新增路队长</el-menu-item>
                <el-menu-item index="/admin/add-driver">新增司机</el-menu-item>
                <el-menu-item index="/admin/team-personnel-query">车队人员查询</el-menu-item>
            </el-sub-menu>

            <el-sub-menu index="/admin/violation">
                <template #title>
                    <el-icon><Warning /></el-icon>
                    <span>违章与统计</span>
                </template>
                <el-menu-item index="/admin/add-violation">增加违章信息</el-menu-item>
                <el-menu-item index="/admin/update-violation-status">处理违章状态</el-menu-item>
                <el-menu-item index="/admin/team-violation-stats">车队违章统计</el-menu-item>
            </el-sub-menu>

            <el-sub-menu index="/admin/system">
                <template #title>
                    <el-icon><Tools /></el-icon>
                    <span>系统与查询</span>
                </template>
                <el-menu-item index="/admin/route-stations-query">线路站点查询</el-menu-item>
                <el-menu-item index="/admin/reset-password">重置他人密码</el-menu-item>
            </el-sub-menu>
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
// 修正：使用我们封装好的 logout action
import { useAuthStore } from '@/stores/auth' 
import { ElMessage, ElMessageBox } from 'element-plus'
// 修正：导入所有使用的图标
import { User, ArrowDown, Odometer, Setting, Warning, Tools, Plus, Search, MapLocation, Edit } from '@element-plus/icons-vue'

const router = useRouter()
const authStore = useAuthStore()

const handleCommand = async (command: string) => {
  switch (command) {
    case 'logout':
      try {
        await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
          type: 'warning'
        })
        // 修正：调用 Pinia Store 中封装的 logout 方法
        authStore.logout() 
        ElMessage.success('已退出登录')
      } catch {
        // 用户取消
      }
      break
    case 'profile':
      // 管理员通常没有 Profile 页面，我们跳转到其 update-password 页面或自行新增 Profile 页面
      router.push('/admin/update-password') 
      break
    case 'password':
      // 修正：使用共享的修改密码路由
      router.push('/admin/update-password') 
      break
  }
}
</script>

<style scoped>
.app-layout {
  height: 100vh;
}

.full-height-container {
  height: 100%;
}

/* 顶部导航栏美化 */
.custom-header {
  background-color: #1a73e8; /* 采用更具科技感的蓝色 */
  color: white;
  display: flex;
  align-items: center;
  padding: 0 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  height: 60px; /* 统一高度 */
}

.header-content {
  width: 100%;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.system-title {
  margin: 0;
  font-size: 18px;
  font-weight: 500;
  letter-spacing: 0.5px;
}

.user-dropdown {
  color: white;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.user-dropdown:hover {
    background-color: rgba(255, 255, 255, 0.1);
}

.username {
    font-size: 14px;
}

/* 侧边栏美化 */
.custom-aside {
  background-color: #ffffff; /* 白色侧边栏，清晰 */
  border-right: 1px solid #ebeef5; /* 增加分隔线 */
}

.sidebar-menu {
  border-right: none;
  height: 100%;
  padding-top: 10px; /* 增加顶部间距 */
}

.sidebar-menu :deep(.el-menu-item),
.sidebar-menu :deep(.el-sub-menu__title) {
    height: 44px;
    line-height: 44px;
}

/* 主内容区美化 */
.custom-main {
  padding: 15px;
  background-color: #f0f2f5; /* 浅灰色背景，增加层次感 */
  overflow-y: auto; /* 允许内容滚动 */
}
</style>